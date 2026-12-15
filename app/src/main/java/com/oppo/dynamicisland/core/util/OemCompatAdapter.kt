package com.oppo.dynamicisland.core.util

import android.bluetooth.BluetoothDevice
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * OEM & Future-Android (ColorOS 16 / Android 16+) compatibility adapter with per-capability
 * circuit breakers (v4.6.5 Gate 4):
 * Wraps hidden/vendor APIs so if an OS upgrade restricts reflection or changes windowing modes,
 * the app degrades cleanly to standard AOSP behavior without repeated exceptions or crashes.
 */
object OemCompatAdapter {

    enum class Capability {
        OPLUS_ZOOM_WINDOW,
        BLUETOOTH_BATTERY_REFLECTION
    }

    const val COLOROS_WINDOWING_MODE_ZOOM = 100
    const val AOSP_WINDOWING_MODE_FREEFORM = 5
    const val KEY_LAUNCH_WINDOWING_MODE = "android.activity.windowingMode"

    private const val TRIP_THRESHOLD = 2

    private val failureCounts = ConcurrentHashMap<Capability, AtomicInteger>()

    fun isCircuitOpen(capability: Capability): Boolean =
        (failureCounts[capability]?.get() ?: 0) >= TRIP_THRESHOLD

    fun recordSuccess(capability: Capability) {
        failureCounts[capability]?.set(0)
    }

    fun recordFailure(capability: Capability, reason: String, error: Throwable? = null) {
        val count = failureCounts.computeIfAbsent(capability) { AtomicInteger(0) }.incrementAndGet()
        if (count == TRIP_THRESHOLD) {
            IslandLogger.warn("OemCompat", "Circuit tripped for $capability ($reason) — falling back to AOSP", error)
        } else if (count < TRIP_THRESHOLD) {
            IslandLogger.warn("OemCompat", "Compat warning for $capability ($reason)", error)
        }
    }

    fun resetAllForTest() {
        failureCounts.clear()
    }

    /**
     * Resolves the preferred floating windowing mode:
     * - Oplus / ColorOS devices use native Zoom Window (100) unless its circuit has tripped.
     * - All other OEMs (or tripped ColorOS 16+) gracefully fall back to AOSP Freeform (5).
     */
    fun resolveFloatingWindowMode(isOplus: Boolean = DeviceOemProfile.isOplusDevice): Int {
        return if (isOplus && !isCircuitOpen(Capability.OPLUS_ZOOM_WINDOW)) {
            COLOROS_WINDOWING_MODE_ZOOM
        } else {
            AOSP_WINDOWING_MODE_FREEFORM
        }
    }

    /**
     * Safely reads Bluetooth headset battery percentage via hidden getBatteryLevel() reflection,
     * automatically short-circuiting if hidden API access is restricted on future Android builds.
     */
    fun readBluetoothBatteryPercent(device: BluetoothDevice): Int? {
        if (isCircuitOpen(Capability.BLUETOOTH_BATTERY_REFLECTION)) return null
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val pct = (method.invoke(device) as? Int) ?: -1
            recordSuccess(Capability.BLUETOOTH_BATTERY_REFLECTION)
            if (pct in 0..100) pct else null
        } catch (e: Throwable) {
            recordFailure(Capability.BLUETOOTH_BATTERY_REFLECTION, "getBatteryLevel reflection failed", e)
            null
        }
    }
}
