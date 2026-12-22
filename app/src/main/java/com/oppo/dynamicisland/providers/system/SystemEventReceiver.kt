package com.oppo.dynamicisland.providers.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothHearingAid
import android.bluetooth.BluetoothLeAudio
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.model.BluetoothIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.ConnectedEarbudsInfo
import com.oppo.dynamicisland.core.model.RingerIslandItem
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.core.util.OemCompatAdapter
import kotlin.math.abs

/**
 * Monitors OPPO A6 Pro 5G hardware/system broadcasts:
 * - Charging & 80W SuperVOOC wattage estimation
 * - Bluetooth AUDIO profile connections only (A2DP / HFP / LE Audio / Hearing Aid)
 *   + live earbuds paired state & battery percentage via ACTION_BATTERY_LEVEL_CHANGED
 * - Ring / Vibrate / Silent ringer mode changes
 * - Screen lock / unlock context
 */
class SystemEventReceiver(
    private val coordinator: IslandStateCoordinator
) : BroadcastReceiver() {

    companion object {
        const val ACTION_BT_BATTERY_LEVEL_CHANGED = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"
        const val EXTRA_BT_BATTERY_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL"

        data class ChargingMetrics(
            val batteryPct: Int,
            val isSuperVooc: Boolean,
            val isFastCharging: Boolean,
            val estimatedWatts: Float?,
            val voltageVolts: Float? = null,
            val temperatureC: Float? = null,
            val currentAmps: Float? = null
        )

        /**
         * Pure JVM-testable SuperVOOC / Fast Charging classifier supporting OPPO/ColorOS
         * dual-cell batteries, negotiated USB-PD/VOOC max current/voltage, and vendor extras.
         */
        fun classifyChargingMetrics(
            batteryPct: Int,
            pluggedType: Int,
            voltageMv: Int,
            rawCurrentNow: Int,
            rawCurrentAvg: Int = 0,
            maxChargingCurrentUa: Int = 0,
            maxChargingVoltageUv: Int = 0,
            vendorVoocHint: Boolean = false,
            temperatureTenthsC: Int = 0
        ): ChargingMetrics {
            fun rawToAmps(raw: Int): Float {
                val a = abs(raw)
                return when {
                    a > 50_000 -> a / 1_000_000f
                    a > 50 -> a / 1_000f
                    else -> 0f
                }
            }

            val currentNowA = rawToAmps(rawCurrentNow)
            val currentAvgA = rawToAmps(rawCurrentAvg)
            val absCurrentA = maxOf(currentNowA, currentAvgA)
            val voltageV = if (voltageMv in 1000..15000) voltageMv / 1000f else 0f
            val normalizedVoltageV = voltageV.takeIf { it > 0f }
            val normalizedTempC = if (temperatureTenthsC in 1..1200) temperatureTenthsC / 10f else null
            val normalizedCurrentA = absCurrentA.takeIf { it > 0.05f }?.coerceAtMost(20f)

            // OPPO dual-cell SuperVOOC devices sometimes report single-cell voltage (~4.3V)
            // while drawing high pack current (>= 3.4A) through dual series cells (~8.6V input).
            val rawMeasuredW = if (absCurrentA > 0f && voltageV > 0f) absCurrentA * voltageV else 0f
            val effectiveMeasuredW = if (voltageMv in 3300..4750 && absCurrentA >= 3.4f && vendorVoocHint) {
                (rawMeasuredW * 2f).coerceAtMost(100f)
            } else {
                rawMeasuredW
            }

            val negotiatedW = if (maxChargingCurrentUa > 0 && maxChargingVoltageUv > 0) {
                (maxChargingCurrentUa / 1_000_000f) * (maxChargingVoltageUv / 1_000_000f)
            } else {
                0f
            }

            val estimatedWatts = maxOf(effectiveMeasuredW, negotiatedW)
                .takeIf { it > 0.5f }
                ?.coerceAtMost(120f)

            val isAc = pluggedType == BatteryManager.BATTERY_PLUGGED_AC
            val isSuperVooc = vendorVoocHint ||
                (negotiatedW >= 20f) ||
                (estimatedWatts != null && estimatedWatts >= 18f) ||
                (isAc && absCurrentA >= 2.7f)
            val isFastCharging = isSuperVooc ||
                (estimatedWatts != null && estimatedWatts >= 12f) ||
                isAc

            return ChargingMetrics(
                batteryPct = batteryPct.coerceIn(0, 100),
                isSuperVooc = isSuperVooc,
                isFastCharging = isFastCharging,
                estimatedWatts = estimatedWatts,
                voltageVolts = normalizedVoltageV,
                temperatureC = normalizedTempC,
                currentAmps = normalizedCurrentA
            )
        }
    }

    private var lastRingerMode: Int? = null
    private var lastPluggedState: Boolean? = null

    private val connectedAudioProfiles = mutableMapOf<String, MutableSet<String>>()
    private val connectedDeviceMeta = mutableMapOf<String, ConnectedEarbudsInfo>()
    private val lastBluetoothAlertByKey = mutableMapOf<String, Pair<Boolean, Long>>()

    @SuppressLint("MissingPermission")
    fun seedConnectedAudioDevices(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        connectedAudioProfiles.clear()
        connectedDeviceMeta.clear()

        val hasBtPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bondedByAddr: Map<String, BluetoothDevice> = if (hasBtPerm) {
            try {
                btManager?.adapter?.bondedDevices
                    .orEmpty()
                    .mapNotNull { dev ->
                        val norm = normalizeAddress(dev.address) ?: return@mapNotNull null
                        norm to dev
                    }
                    .toMap()
            } catch (_: Exception) {
                emptyMap()
            }
        } else {
            emptyMap()
        }

        val outputs = try {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Exception) {
            emptyArray()
        }

        for (info in outputs) {
            val profileKey = audioDeviceTypeToProfileKey(info.type) ?: continue
            val addr = normalizeAddress(info.address) ?: continue
            connectedAudioProfiles.getOrPut(addr) { mutableSetOf() }.add(profileKey)
            val bonded = bondedByAddr[addr]
            if (bonded != null && !isEligibleAudioDevice(bonded, hasBtPerm, isConnectEvent = false)) {
                connectedAudioProfiles.remove(addr)
                continue
            }
            val name = bonded?.name?.takeIf { it.isNotBlank() }
                ?: info.productName?.toString()?.takeIf { it.isNotBlank() }
                ?: "Bluetooth Audio"
            val battery = bonded?.let { readBluetoothBatteryPercent(it) }
            connectedDeviceMeta[addr] = ConnectedEarbudsInfo(
                deviceName = name,
                address = addr,
                batteryPct = battery,
                isConnected = true
            )
        }

        publishEarbudsState()
    }

    private fun publishEarbudsState() {
        val active = connectedDeviceMeta.values.lastOrNull()
        coordinator.updateConnectedEarbuds(active)
    }

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                lastPluggedState = true
                if (coordinator.uiState.value.preferences.masterEnabled) {
                    emitChargingAlert(context, null)
                    // OPPO SuperVOOC MCU handshake takes 1.2s–3.5s after plug-in to ramp up from 5V/1A.
                    // Re-probe 3 times (0% idle drain, cancels instantly on unplug) and upgrade live!
                    coordinator.scheduleSuperVoocHandshakeProbe {
                        readChargingItemSnapshot(context, null)
                    }
                } else {
                    coordinator.refreshBatterySnapshotOnDemand()
                }
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                lastPluggedState = false
                coordinator.cancelSuperVoocHandshakeProbe()
                coordinator.refreshBatterySnapshotOnDemand()
                coordinator.removeItem("system_charging")
            }

            NfcAdapter.ACTION_ADAPTER_STATE_CHANGED -> {
                val nfcState = intent.getIntExtra(NfcAdapter.EXTRA_ADAPTER_STATE, NfcAdapter.STATE_OFF)
                if (nfcState == NfcAdapter.STATE_ON) {
                    coordinator.triggerWalletNfcReady()
                }
            }

            AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                val modeInt = intent.getIntExtra(
                    AudioManager.EXTRA_RINGER_MODE,
                    AudioManager.RINGER_MODE_NORMAL
                )
                if (lastRingerMode == null) {
                    lastRingerMode = modeInt
                    return
                }
                if (lastRingerMode == modeInt) return
                lastRingerMode = modeInt

                if (!coordinator.uiState.value.preferences.masterEnabled) return

                val mode = when (modeInt) {
                    AudioManager.RINGER_MODE_SILENT -> RingerModeType.SILENT
                    AudioManager.RINGER_MODE_VIBRATE -> RingerModeType.VIBRATE
                    else -> RingerModeType.NORMAL
                }
                coordinator.postTransientAlert(RingerIslandItem(mode = mode), durationMs = 2600L)
            }

            BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED -> {
                handleBluetoothAudioProfileEvent(context, intent, profileKey = "A2DP")
            }

            BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED -> {
                handleBluetoothAudioProfileEvent(context, intent, profileKey = "HFP")
            }

            BluetoothHearingAid.ACTION_CONNECTION_STATE_CHANGED -> {
                handleBluetoothAudioProfileEvent(context, intent, profileKey = "HEARING_AID")
            }

            ACTION_BT_BATTERY_LEVEL_CHANGED -> {
                handleBluetoothBatteryUpdate(context, intent)
            }

            BluetoothAdapter.ACTION_STATE_CHANGED -> {
                val btState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                if (btState == BluetoothAdapter.STATE_OFF || btState == BluetoothAdapter.STATE_TURNING_OFF) {
                    connectedAudioProfiles.clear()
                    connectedDeviceMeta.clear()
                    publishEarbudsState()
                }
            }

            Intent.ACTION_SCREEN_OFF -> {
                val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                coordinator.updateContext(locked = km?.isKeyguardLocked == true, screenOff = true)
            }

            Intent.ACTION_SCREEN_ON -> {
                val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                coordinator.refreshBatterySnapshotOnDemand()
                coordinator.updateContext(locked = km?.isKeyguardLocked == true, screenOff = false)
            }

            Intent.ACTION_USER_PRESENT -> {
                coordinator.updateContext(locked = false, screenOff = false)
                coordinator.onDeviceUnlocked()
            }

            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    intent.action == BluetoothLeAudio.ACTION_LE_AUDIO_CONNECTION_STATE_CHANGED
                ) {
                    handleBluetoothAudioProfileEvent(context, intent, profileKey = "LE_AUDIO")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleBluetoothBatteryUpdate(context: Context, intent: Intent) {
        val device: BluetoothDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        } ?: return

        val level = intent.getIntExtra(EXTRA_BT_BATTERY_LEVEL, -1).takeIf { it in 0..100 } ?: return
        val addr = normalizeAddress(device.address) ?: return
        val existing = connectedDeviceMeta[addr] ?: return
        if (existing.batteryPct != level) {
            connectedDeviceMeta[addr] = existing.copy(batteryPct = level)
            publishEarbudsState()
        }
    }

    private fun emitChargingAlert(context: Context, batteryIntent: Intent?) {
        val item = readChargingItemSnapshot(context, batteryIntent)
        coordinator.updateBatterySnapshot(item.batteryPct, true)
        coordinator.postTransientAlert(item, durationMs = 4400L)
    }

    private fun readChargingItemSnapshot(context: Context, batteryIntent: Intent?): ChargingIslandItem {
        val sticky = batteryIntent ?: context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val voltageMv = sticky?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val tempTenthsC = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val pluggedType = sticky?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val maxChgCurrentUa = sticky?.getIntExtra("max_charging_current", 0) ?: 0
        val maxChgVoltageUv = sticky?.getIntExtra("max_charging_voltage", 0) ?: 0
        val vendorVoocHint = detectOplusVoocExtras(sticky)

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val rawCurrentNow = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        val rawCurrentAvg = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE) ?: 0

        val metrics = classifyChargingMetrics(
            batteryPct = pct,
            pluggedType = pluggedType,
            voltageMv = voltageMv,
            rawCurrentNow = rawCurrentNow,
            rawCurrentAvg = rawCurrentAvg,
            maxChargingCurrentUa = maxChgCurrentUa,
            maxChargingVoltageUv = maxChgVoltageUv,
            vendorVoocHint = vendorVoocHint,
            temperatureTenthsC = tempTenthsC
        )

        return ChargingIslandItem(
            batteryPct = metrics.batteryPct,
            isSuperVooc = metrics.isSuperVooc,
            isFastCharging = metrics.isFastCharging,
            estimatedWatts = metrics.estimatedWatts,
            isPlugged = true,
            voltageVolts = metrics.voltageVolts,
            temperatureC = metrics.temperatureC,
            currentAmps = metrics.currentAmps
        )
    }

    private fun detectOplusVoocExtras(sticky: Intent?): Boolean {
        val extras = sticky?.extras ?: return false
        return try {
            for (key in extras.keySet()) {
                val lower = key.lowercase()
                val matchesKey = lower.contains("vooc") ||
                    lower.contains("fastcharge") ||
                    lower.contains("fast_chg") ||
                    lower.contains("charge_tech") ||
                    lower.contains("charger_tech") ||
                    lower.contains("charging_tech") ||
                    lower.contains("chg_type") ||
                    lower.contains("oplus_charge") ||
                    lower.contains("super") ||
                    lower.contains("warp") ||
                    lower.contains("dart")
                if (!matchesKey) continue
                @Suppress("DEPRECATION")
                val value = extras.get(key) ?: continue
                when (value) {
                    is Boolean -> if (value) return true
                    is Int -> if (value >= 1) return true
                    is Long -> if (value >= 1L) return true
                    is String -> {
                        val s = value.lowercase()
                        if (s == "true" || s.contains("vooc") || s.contains("super") || s.contains("fast") || (s.toIntOrNull() ?: 0) >= 1) {
                            return true
                        }
                    }
                }
            }
            false
        } catch (_: Exception) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleBluetoothAudioProfileEvent(
        context: Context,
        intent: Intent,
        profileKey: String
    ) {
        val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED)
        val prevState = intent.getIntExtra(BluetoothProfile.EXTRA_PREVIOUS_STATE, -1)
        if (state == prevState) return
        if (state != BluetoothProfile.STATE_CONNECTED && state != BluetoothProfile.STATE_DISCONNECTED) {
            return
        }
        val connected = state == BluetoothProfile.STATE_CONNECTED

        val device: BluetoothDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        } ?: return

        val hasBtPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!isEligibleAudioDevice(device, hasBtPerm, isConnectEvent = connected)) {
            return
        }

        val deviceKey = normalizeAddress(device.address)
            ?: (if (hasBtPerm) device.name?.trim()?.uppercase() else null)
            ?: return

        val deviceName = if (hasBtPerm) {
            device.name?.takeIf { it.isNotBlank() } ?: "Earbuds"
        } else {
            "Earbuds"
        }

        val batteryLevel = if (connected && hasBtPerm) {
            readBluetoothBatteryPercent(device)
        } else {
            null
        }

        if (connected) {
            val profiles = connectedAudioProfiles.getOrPut(deviceKey) { mutableSetOf() }
            val alreadyHadAudioProfile = profiles.isNotEmpty()
            profiles.add(profileKey)
            val prevMeta = connectedDeviceMeta[deviceKey]
            connectedDeviceMeta[deviceKey] = ConnectedEarbudsInfo(
                deviceName = deviceName,
                address = deviceKey,
                batteryPct = batteryLevel ?: prevMeta?.batteryPct,
                isConnected = true
            )
            publishEarbudsState()
            if (alreadyHadAudioProfile) return
        } else {
            val profiles = connectedAudioProfiles[deviceKey]
            if (profiles == null || profiles.isEmpty()) return
            profiles.remove(profileKey)
            if (profiles.isNotEmpty()) return
            if (isBluetoothAudioRouteStillActive(context, deviceKey)) return
            connectedAudioProfiles.remove(deviceKey)
            connectedDeviceMeta.remove(deviceKey)
            publishEarbudsState()
        }

        if (!coordinator.uiState.value.preferences.masterEnabled) return

        val now = SystemClock.elapsedRealtime()
        val prevAlert = lastBluetoothAlertByKey[deviceKey]
        if (prevAlert != null && prevAlert.first == connected && (now - prevAlert.second) < 8_000L) {
            return
        }
        lastBluetoothAlertByKey[deviceKey] = connected to now

        coordinator.postTransientAlert(
            BluetoothIslandItem(
                deviceName = deviceName,
                batteryPct = batteryLevel,
                isConnected = connected
            ),
            durationMs = 3400L
        )
    }

    @SuppressLint("MissingPermission")
    private fun isEligibleAudioDevice(
        device: BluetoothDevice,
        hasBtPerm: Boolean,
        isConnectEvent: Boolean
    ): Boolean {
        if (!hasBtPerm) return true
        if (isConnectEvent && device.bondState != BluetoothDevice.BOND_BONDED) {
            return false
        }
        val btClass = device.bluetoothClass ?: return true
        val major = btClass.majorDeviceClass

        if (major == BluetoothClass.Device.Major.PHONE ||
            major == BluetoothClass.Device.Major.COMPUTER ||
            major == BluetoothClass.Device.Major.NETWORKING ||
            major == BluetoothClass.Device.Major.IMAGING ||
            major == BluetoothClass.Device.Major.PERIPHERAL ||
            major == BluetoothClass.Device.Major.HEALTH ||
            major == BluetoothClass.Device.Major.TOY
        ) {
            return false
        }

        if (major == BluetoothClass.Device.Major.AUDIO_VIDEO ||
            btClass.hasService(BluetoothClass.Service.AUDIO) ||
            btClass.hasService(BluetoothClass.Service.RENDER)
        ) {
            return true
        }

        if (major == BluetoothClass.Device.Major.WEARABLE) {
            return false
        }

        return major == BluetoothClass.Device.Major.UNCATEGORIZED ||
            major == BluetoothClass.Device.Major.MISC
    }

    private fun isBluetoothAudioRouteStillActive(context: Context, normalizedAddress: String): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val outputs = try {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Exception) {
            return false
        }
        return outputs.any { info ->
            audioDeviceTypeToProfileKey(info.type) != null &&
                normalizeAddress(info.address) == normalizedAddress
        }
    }

    private fun audioDeviceTypeToProfileKey(type: Int): String? {
        return when (type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "A2DP"
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "HFP"
            AudioDeviceInfo.TYPE_HEARING_AID -> "HEARING_AID"
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER -> "LE_AUDIO"
            else -> null
        }
    }

    private fun normalizeAddress(raw: String?): String? {
        val clean = raw?.trim()?.uppercase() ?: return null
        if (clean.isBlank() || clean == "02:00:00:00:00:00" || clean == "00:00:00:00:00:00") return null
        return clean
    }

    private fun readBluetoothBatteryPercent(device: BluetoothDevice): Int? =
        OemCompatAdapter.readBluetoothBatteryPercent(device)
}
