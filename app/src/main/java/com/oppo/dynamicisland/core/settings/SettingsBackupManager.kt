package com.oppo.dynamicisland.core.settings

import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppFontPreset
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.AppThemeMode
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.core.model.DefaultAllowedNotificationPackages
import com.oppo.dynamicisland.core.model.DefaultFloatingWindowPackages
import com.oppo.dynamicisland.core.model.DefaultQuickControlSlots
import com.oppo.dynamicisland.core.model.IdlePillInfoMode
import com.oppo.dynamicisland.core.model.IslandAlarm
import com.oppo.dynamicisland.core.model.IslandCalibration
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.core.model.ScreenCalibrationProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Zero-dependency JSON settings exporter & importer (Android SAF — 0 storage permissions needed).
 * Serializes all preferences, app lists, Quick Controls, and 6x2 Home/Lock calibration profiles
 * cleanly for backup, migration across phones, or sharing community presets on GitHub.
 */
object SettingsBackupManager {

    const val SCHEMA_VERSION = 1

    fun exportToJson(prefs: IslandPreferences): String {
        val root = JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("appVersion", BuildConfig.VERSION_NAME)
            put("exportedAtMs", System.currentTimeMillis())

            put("masterEnabled", prefs.masterEnabled)
            put("overlayHostMode", prefs.overlayHostMode.id)
            put("bankingAutoResumeMinutes", prefs.bankingAutoResumeMinutes)
            put("appLanguage", prefs.appLanguage.code)
            put("appThemeMode", prefs.appThemeMode.id)
            put("appColorPack", prefs.appColorPack.id)
            put("appFontPreset", prefs.appFontPreset.id)
            put("powerMode", prefs.powerMode.id)
            put("expandedAutoCollapseSec", prefs.expandedAutoCollapseSec)
            put("alwaysOnPill", prefs.alwaysOnPill)
            put("showNetworkSpeedOnIdlePill", prefs.showNetworkSpeedOnIdlePill)
            put("idlePillInfoMode", prefs.idlePillInfoMode.id)
            put("quickControlSlots", JSONArray(prefs.quickControlSlots.map { it.key }))
            put("chargeLimitAlertPct", prefs.chargeLimitAlertPct)
            put("weatherEnabled", prefs.weatherEnabled)
            put("weatherUseDeviceLocation", prefs.weatherUseDeviceLocation)
            put("weatherCityName", prefs.weatherCityName)
            put("weatherCityLat", prefs.weatherCityLat.toDouble())
            put("weatherCityLon", prefs.weatherCityLon.toDouble())
            put("pomodoroFocusMin", prefs.pomodoroFocusMin)
            put("pomodoroBreakMin", prefs.pomodoroBreakMin)
            put("pomodoroFocusMuteEnabled", prefs.pomodoroFocusMuteEnabled)
            put("quickStudyPinText", prefs.quickStudyPinText)
            put("quickStudyPinEnabled", prefs.quickStudyPinEnabled)
            put("customCalendarEvents", serializeCustomEvents(prefs.customCalendarEvents))
            put("customAlarms", serializeCustomAlarms(prefs.customAlarms))
            put("adaptiveGlowEnabled", prefs.adaptiveGlowEnabled)
            put("idleBorderColorMode", prefs.idleBorderColorMode)
            put("idleBorderWidthDp", prefs.idleBorderWidthDp.toDouble())
            put("idleBorderBrightness", prefs.idleBorderBrightness.toDouble())
            put("idleBorderRainbowAnimated", prefs.idleBorderRainbowAnimated)
            put("ambientAlbumGlowEnabled", prefs.ambientAlbumGlowEnabled)
            put("ambientGlowIntensity", prefs.ambientGlowIntensity.toDouble())
            put("marqueeSpeedDp", prefs.marqueeSpeedDp.toDouble())
            put("lyricsTwoLineMode", prefs.lyricsTwoLineMode)
            put("superVoocEffectEnabled", prefs.superVoocEffectEnabled)
            put("unlockEffectEnabled", prefs.unlockEffectEnabled)
            put("walletEffectEnabled", prefs.walletEffectEnabled)
            put("privacyIndicatorsEnabled", prefs.privacyIndicatorsEnabled)
            put("ghostModeEnabled", prefs.ghostModeEnabled)
            put("iosGestureMode", prefs.iosGestureMode)
            put("hideInLandscape", prefs.hideInLandscape)
            put("maskSensitiveOnLockscreen", prefs.maskSensitiveOnLockscreen)
            put("notificationsEnabled", prefs.notificationsEnabled)
            put("notificationDurationMs", prefs.notificationDurationMs)
            put("notificationAllowlistOnly", prefs.notificationAllowlistOnly)
            put("allowedNotificationPackages", JSONArray(prefs.allowedNotificationPackages.sorted()))
            put("floatingWindowNotificationsEnabled", prefs.floatingWindowNotificationsEnabled)
            put("floatingWindowPackages", JSONArray(prefs.floatingWindowPackages.sorted()))
            put("callsEnabled", prefs.callsEnabled)
            put("liveActivitiesEnabled", prefs.liveActivitiesEnabled)
            put("splitIslandEnabled", prefs.splitIslandEnabled)
            put("hiddenInAppPackages", JSONArray(prefs.hiddenInAppPackages.sorted()))
            put("mutedNotificationPackages", JSONArray(prefs.mutedNotificationPackages.sorted()))
            put("sensitiveNotificationPackages", JSONArray(prefs.sensitiveNotificationPackages.sorted()))
            put("quickLaunchPackages", JSONArray(prefs.quickLaunchPackages))
            put("torchStrengthLevel", prefs.torchStrengthLevel)

            put("calibration", JSONObject().apply {
                put("home", serializeProfile(prefs.calibration.home))
                put("lock", serializeProfile(prefs.calibration.lock))
                put("springDamping", prefs.calibration.springDamping.toDouble())
                put("springStiffness", prefs.calibration.springStiffness.toDouble())
            })
        }
        return root.toString(2)
    }

    fun importFromJson(jsonText: String): Result<IslandPreferences> = runCatching {
        val root = JSONObject(jsonText.trim())
        val schema = root.optInt("schemaVersion", -1)
        if (schema <= 0) {
            throw IllegalArgumentException("Missing or invalid Dynamic Island backup schemaVersion")
        }

        val defaults = IslandPreferences()
        val calObj = root.optJSONObject("calibration")
        val homeProfile = calObj?.optJSONObject("home")?.let { deserializeProfile(it, defaults.calibration.home) }
            ?: defaults.calibration.home
        val lockProfile = calObj?.optJSONObject("lock")?.let { deserializeProfile(it, defaults.calibration.lock) }
            ?: homeProfile

        val slots = root.optJSONArray("quickControlSlots")
            ?.toStringList()
            ?.mapNotNull { QuickControlAction.fromKey(it) }
            ?.distinct()
            ?.take(4)
            ?.takeIf { it.size == 4 }
            ?: DefaultQuickControlSlots

        IslandPreferences(
            masterEnabled = root.optBoolean("masterEnabled", defaults.masterEnabled),
            overlayHostMode = OverlayHostMode.fromId(root.optInt("overlayHostMode", defaults.overlayHostMode.id)),
            bankingAutoResumeMinutes = root.optInt("bankingAutoResumeMinutes", defaults.bankingAutoResumeMinutes).coerceIn(0, 30),
            appLanguage = AppLanguage.fromCode(root.optString("appLanguage", defaults.appLanguage.code)),
            appThemeMode = AppThemeMode.fromId(root.optInt("appThemeMode", defaults.appThemeMode.id)),
            appColorPack = AppColorPack.fromId(root.optInt("appColorPack", defaults.appColorPack.id)),
            appFontPreset = AppFontPreset.fromId(root.optInt("appFontPreset", defaults.appFontPreset.id)),
            powerMode = PowerMode.fromId(root.optInt("powerMode", defaults.powerMode.id)),
            expandedAutoCollapseSec = root.optInt("expandedAutoCollapseSec", defaults.expandedAutoCollapseSec).coerceIn(0, 60),
            alwaysOnPill = root.optBoolean("alwaysOnPill", defaults.alwaysOnPill),
            showNetworkSpeedOnIdlePill = root.optBoolean("showNetworkSpeedOnIdlePill", defaults.showNetworkSpeedOnIdlePill),
            idlePillInfoMode = IdlePillInfoMode.fromId(root.optInt("idlePillInfoMode", defaults.idlePillInfoMode.id)),
            quickControlSlots = slots,
            chargeLimitAlertPct = root.optInt("chargeLimitAlertPct", defaults.chargeLimitAlertPct).let {
                if (it <= 0) 0 else it.coerceIn(75, 100)
            },
            weatherEnabled = root.optBoolean("weatherEnabled", defaults.weatherEnabled),
            weatherUseDeviceLocation = root.optBoolean("weatherUseDeviceLocation", defaults.weatherUseDeviceLocation),
            weatherCityName = root.optString("weatherCityName", defaults.weatherCityName).ifBlank { defaults.weatherCityName },
            weatherCityLat = root.optDouble("weatherCityLat", defaults.weatherCityLat.toDouble()).toFloat(),
            weatherCityLon = root.optDouble("weatherCityLon", defaults.weatherCityLon.toDouble()).toFloat(),
            pomodoroFocusMin = root.optInt("pomodoroFocusMin", defaults.pomodoroFocusMin).coerceIn(5, 120),
            pomodoroBreakMin = root.optInt("pomodoroBreakMin", defaults.pomodoroBreakMin).coerceIn(1, 30),
            pomodoroFocusMuteEnabled = root.optBoolean("pomodoroFocusMuteEnabled", defaults.pomodoroFocusMuteEnabled),
            quickStudyPinText = root.optString("quickStudyPinText", "").trim().take(120),
            quickStudyPinEnabled = root.optBoolean("quickStudyPinEnabled", defaults.quickStudyPinEnabled),
            customCalendarEvents = deserializeCustomEvents(root.optJSONArray("customCalendarEvents")),
            customAlarms = deserializeCustomAlarms(root.optJSONArray("customAlarms")),
            onboardingCompleted = true,
            adaptiveGlowEnabled = root.optBoolean("adaptiveGlowEnabled", defaults.adaptiveGlowEnabled),
            idleBorderColorMode = root.optInt("idleBorderColorMode", defaults.idleBorderColorMode).coerceIn(-1, 9),
            idleBorderWidthDp = root.optDouble("idleBorderWidthDp", defaults.idleBorderWidthDp.toDouble()).toFloat().coerceIn(0.5f, 2.5f),
            idleBorderBrightness = root.optDouble("idleBorderBrightness", defaults.idleBorderBrightness.toDouble()).toFloat().coerceIn(0.15f, 1.0f),
            idleBorderRainbowAnimated = root.optBoolean("idleBorderRainbowAnimated", defaults.idleBorderRainbowAnimated),
            ambientAlbumGlowEnabled = root.optBoolean("ambientAlbumGlowEnabled", defaults.ambientAlbumGlowEnabled),
            ambientGlowIntensity = root.optDouble("ambientGlowIntensity", defaults.ambientGlowIntensity.toDouble()).toFloat().coerceIn(0.25f, 1.50f),
            marqueeSpeedDp = root.optDouble("marqueeSpeedDp", defaults.marqueeSpeedDp.toDouble()).toFloat().coerceIn(18f, 60f),
            lyricsTwoLineMode = root.optBoolean("lyricsTwoLineMode", defaults.lyricsTwoLineMode),
            superVoocEffectEnabled = root.optBoolean("superVoocEffectEnabled", defaults.superVoocEffectEnabled),
            unlockEffectEnabled = root.optBoolean("unlockEffectEnabled", defaults.unlockEffectEnabled),
            walletEffectEnabled = root.optBoolean("walletEffectEnabled", defaults.walletEffectEnabled),
            privacyIndicatorsEnabled = root.optBoolean("privacyIndicatorsEnabled", defaults.privacyIndicatorsEnabled),
            ghostModeEnabled = root.optBoolean("ghostModeEnabled", defaults.ghostModeEnabled),
            iosGestureMode = root.optBoolean("iosGestureMode", defaults.iosGestureMode),
            hideInLandscape = root.optBoolean("hideInLandscape", defaults.hideInLandscape),
            maskSensitiveOnLockscreen = root.optBoolean("maskSensitiveOnLockscreen", defaults.maskSensitiveOnLockscreen),
            notificationsEnabled = root.optBoolean("notificationsEnabled", defaults.notificationsEnabled),
            notificationDurationMs = root.optInt("notificationDurationMs", defaults.notificationDurationMs).coerceIn(1000, 8000),
            notificationAllowlistOnly = root.optBoolean("notificationAllowlistOnly", defaults.notificationAllowlistOnly),
            allowedNotificationPackages = root.optJSONArray("allowedNotificationPackages")?.toStringSet()
                ?: DefaultAllowedNotificationPackages,
            floatingWindowNotificationsEnabled = root.optBoolean("floatingWindowNotificationsEnabled", defaults.floatingWindowNotificationsEnabled),
            floatingWindowPackages = root.optJSONArray("floatingWindowPackages")?.toStringSet()
                ?: DefaultFloatingWindowPackages,
            callsEnabled = root.optBoolean("callsEnabled", defaults.callsEnabled),
            liveActivitiesEnabled = root.optBoolean("liveActivitiesEnabled", defaults.liveActivitiesEnabled),
            splitIslandEnabled = root.optBoolean("splitIslandEnabled", defaults.splitIslandEnabled),
            hiddenInAppPackages = root.optJSONArray("hiddenInAppPackages")?.toStringSet() ?: emptySet(),
            mutedNotificationPackages = root.optJSONArray("mutedNotificationPackages")?.toStringSet() ?: emptySet(),
            sensitiveNotificationPackages = root.optJSONArray("sensitiveNotificationPackages")?.toStringSet() ?: emptySet(),
            quickLaunchPackages = root.optJSONArray("quickLaunchPackages")?.toStringList()?.take(8) ?: emptyList(),
            torchStrengthLevel = root.optInt("torchStrengthLevel", defaults.torchStrengthLevel).coerceAtLeast(1),
            calibration = IslandCalibration(
                home = homeProfile,
                lock = lockProfile,
                springDamping = (calObj?.optDouble("springDamping", defaults.calibration.springDamping.toDouble())
                    ?: defaults.calibration.springDamping.toDouble()).toFloat().coerceIn(0.70f, 1.0f),
                springStiffness = (calObj?.optDouble("springStiffness", defaults.calibration.springStiffness.toDouble())
                    ?: defaults.calibration.springStiffness.toDouble()).toFloat().coerceIn(260f, 900f)
            )
        )
    }

    private fun serializeProfile(p: ScreenCalibrationProfile): JSONObject = JSONObject().apply {
        put("idleOffsetXDp", p.idleOffsetXDp.toDouble())
        put("idleOffsetYDp", p.idleOffsetYDp.toDouble())
        put("idleWidthDp", p.idleWidthDp.toDouble())
        put("idleHeightDp", p.idleHeightDp.toDouble())
        put("idleCornerRadiusDp", p.idleCornerRadiusDp.toDouble())
        put("compactOffsetXDp", p.compactOffsetXDp.toDouble())
        put("compactOffsetYDp", p.compactOffsetYDp.toDouble())
        put("compactWidthDp", p.compactWidthDp.toDouble())
        put("compactHeightDp", p.compactHeightDp.toDouble())
        put("notifOffsetXDp", p.notifOffsetXDp.toDouble())
        put("notifOffsetYDp", p.notifOffsetYDp.toDouble())
        put("notifWidthDp", p.notifWidthDp.toDouble())
        put("notifHeightDp", p.notifHeightDp.toDouble())
        put("systemOffsetXDp", p.systemOffsetXDp.toDouble())
        put("systemOffsetYDp", p.systemOffsetYDp.toDouble())
        put("systemWidthDp", p.systemWidthDp.toDouble())
        put("systemHeightDp", p.systemHeightDp.toDouble())
        put("expandedOffsetXDp", p.expandedOffsetXDp.toDouble())
        put("expandedOffsetYDp", p.expandedOffsetYDp.toDouble())
        put("expandedWidthDp", p.expandedWidthDp.toDouble())
        put("expandedHeightDp", p.expandedHeightDp.toDouble())
        put("expandedCornerRadiusDp", p.expandedCornerRadiusDp.toDouble())
        put("splitBubbleOnLeft", p.splitBubbleOnLeft)
        put("splitBubbleSizeDp", p.splitBubbleSizeDp.toDouble())
        put("splitBubbleGapDp", p.splitBubbleGapDp.toDouble())
    }

    private fun deserializeProfile(o: JSONObject, fb: ScreenCalibrationProfile): ScreenCalibrationProfile =
        ScreenCalibrationProfile(
            idleOffsetXDp = o.optDouble("idleOffsetXDp", fb.idleOffsetXDp.toDouble()).toFloat().coerceIn(-200f, 200f),
            idleOffsetYDp = o.optDouble("idleOffsetYDp", fb.idleOffsetYDp.toDouble()).toFloat().coerceIn(0f, 56f),
            idleWidthDp = o.optDouble("idleWidthDp", fb.idleWidthDp.toDouble()).toFloat().coerceIn(40f, 240f),
            idleHeightDp = o.optDouble("idleHeightDp", fb.idleHeightDp.toDouble()).toFloat().coerceIn(20f, 56f),
            idleCornerRadiusDp = o.optDouble("idleCornerRadiusDp", fb.idleCornerRadiusDp.toDouble()).toFloat().coerceIn(8f, 32f),
            compactOffsetXDp = o.optDouble("compactOffsetXDp", fb.compactOffsetXDp.toDouble()).toFloat().coerceIn(-200f, 200f),
            compactOffsetYDp = o.optDouble("compactOffsetYDp", fb.compactOffsetYDp.toDouble()).toFloat().coerceIn(0f, 56f),
            compactWidthDp = o.optDouble("compactWidthDp", fb.compactWidthDp.toDouble()).toFloat().coerceIn(84f, com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy.MAX_COMPACT_SINGLE_WIDTH_DP),
            compactHeightDp = o.optDouble("compactHeightDp", fb.compactHeightDp.toDouble()).toFloat().coerceIn(24f, 64f),
            notifOffsetXDp = o.optDouble("notifOffsetXDp", fb.notifOffsetXDp.toDouble()).toFloat().coerceIn(-200f, 200f),
            notifOffsetYDp = o.optDouble("notifOffsetYDp", fb.notifOffsetYDp.toDouble()).toFloat().coerceIn(0f, 56f),
            notifWidthDp = o.optDouble("notifWidthDp", fb.notifWidthDp.toDouble()).toFloat().coerceIn(100f, com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy.MAX_NOTIF_WIDTH_DP),
            notifHeightDp = o.optDouble("notifHeightDp", fb.notifHeightDp.toDouble()).toFloat().coerceIn(26f, 96f),
            systemOffsetXDp = o.optDouble("systemOffsetXDp", fb.systemOffsetXDp.toDouble()).toFloat().coerceIn(-200f, 200f),
            systemOffsetYDp = o.optDouble("systemOffsetYDp", fb.systemOffsetYDp.toDouble()).toFloat().coerceIn(0f, 56f),
            systemWidthDp = o.optDouble("systemWidthDp", fb.systemWidthDp.toDouble()).toFloat().coerceIn(104f, 340f),
            systemHeightDp = o.optDouble("systemHeightDp", fb.systemHeightDp.toDouble()).toFloat().coerceIn(26f, 68f),
            expandedOffsetXDp = o.optDouble("expandedOffsetXDp", fb.expandedOffsetXDp.toDouble()).toFloat().coerceIn(-200f, 200f),
            expandedOffsetYDp = o.optDouble("expandedOffsetYDp", fb.expandedOffsetYDp.toDouble()).toFloat().coerceIn(0f, 72f),
            expandedWidthDp = o.optDouble("expandedWidthDp", fb.expandedWidthDp.toDouble()).toFloat().coerceIn(
                com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy.MIN_EXPANDED_WIDTH_DP,
                com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy.MAX_EXPANDED_WIDTH_DP
            ),
            expandedHeightDp = o.optDouble("expandedHeightDp", fb.expandedHeightDp.toDouble()).toFloat().coerceIn(76f, 320f),
            expandedCornerRadiusDp = o.optDouble("expandedCornerRadiusDp", fb.expandedCornerRadiusDp.toDouble()).toFloat().coerceIn(8f, 48f),
            splitBubbleOnLeft = o.optBoolean("splitBubbleOnLeft", fb.splitBubbleOnLeft),
            splitBubbleSizeDp = o.optDouble("splitBubbleSizeDp", fb.splitBubbleSizeDp.toDouble()).toFloat().coerceIn(22f, 56f),
            splitBubbleGapDp = o.optDouble("splitBubbleGapDp", fb.splitBubbleGapDp.toDouble()).toFloat().coerceIn(0f, 28f)
        )

    private fun JSONArray.toStringList(): List<String> = buildList {
        for (i in 0 until length()) {
            val s = optString(i, "").trim()
            if (s.isNotEmpty()) add(s)
        }
    }

    private fun JSONArray.toStringSet(): Set<String> = toStringList().toSet()

    fun serializeCustomEvents(events: List<CustomCalendarEvent>): JSONArray = JSONArray().apply {
        events.take(60).forEach { ev ->
            put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title.trim().take(80))
                    put("location", ev.location.trim().take(60))
                    put("dateEpochDay", ev.dateEpochDay)
                    put("startMinuteOfDay", ev.startMinuteOfDay.coerceIn(0, 1439))
                    put("durationMinutes", ev.durationMinutes.coerceIn(5, 720))
                    put("repeat", ev.repeat.id)
                    put("colorZoneIndex", ev.colorZoneIndex.coerceIn(0, 7))
                }
            )
        }
    }

    fun deserializeCustomEvents(array: JSONArray?): List<CustomCalendarEvent> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                if (size >= 60) break
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optLong("id", 0L)
                val title = obj.optString("title", "").trim().take(80)
                val dateEpochDay = obj.optLong("dateEpochDay", Long.MIN_VALUE)
                if (id == 0L || title.isEmpty() || dateEpochDay == Long.MIN_VALUE) continue
                add(
                    CustomCalendarEvent(
                        id = id,
                        title = title,
                        location = obj.optString("location", "").trim().take(60),
                        dateEpochDay = dateEpochDay,
                        startMinuteOfDay = obj.optInt("startMinuteOfDay", 7 * 60 + 30).coerceIn(0, 1439),
                        durationMinutes = obj.optInt("durationMinutes", 90).coerceIn(5, 720),
                        repeat = CustomEventRepeat.fromId(obj.optInt("repeat", CustomEventRepeat.NONE.id)),
                        colorZoneIndex = obj.optInt("colorZoneIndex", 0).coerceIn(0, 7)
                    )
                )
            }
        }
    }

    fun encodeCustomEventsJson(events: List<CustomCalendarEvent>): String =
        serializeCustomEvents(events).toString()

    fun decodeCustomEventsJson(raw: String?): List<CustomCalendarEvent> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            deserializeCustomEvents(JSONArray(raw))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeCustomAlarms(alarms: List<IslandAlarm>): JSONArray = JSONArray().apply {
        alarms.take(30).forEach { a ->
            put(
                JSONObject().apply {
                    put("id", a.id)
                    put("label", a.label.trim().take(60))
                    put("hour", a.hour.coerceIn(0, 23))
                    put("minute", a.minute.coerceIn(0, 59))
                    put("repeatDaysMask", a.repeatDaysMask and 0x7F)
                    put("ringtoneUri", a.ringtoneUri.take(320))
                    put("ringtoneTitle", a.ringtoneTitle.trim().take(60))
                    put("vibrate", a.vibrate)
                    put("enabled", a.enabled)
                }
            )
        }
    }

    fun deserializeCustomAlarms(array: JSONArray?): List<IslandAlarm> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                if (size >= 30) break
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optLong("id", 0L)
                if (id == 0L) continue
                add(
                    IslandAlarm(
                        id = id,
                        label = obj.optString("label", "").trim().take(60),
                        hour = obj.optInt("hour", 7).coerceIn(0, 23),
                        minute = obj.optInt("minute", 0).coerceIn(0, 59),
                        repeatDaysMask = obj.optInt("repeatDaysMask", 0) and 0x7F,
                        ringtoneUri = obj.optString("ringtoneUri", "").take(320),
                        ringtoneTitle = obj.optString("ringtoneTitle", "").trim().take(60),
                        vibrate = obj.optBoolean("vibrate", true),
                        enabled = obj.optBoolean("enabled", true)
                    )
                )
            }
        }
    }

    fun encodeCustomAlarmsJson(alarms: List<IslandAlarm>): String =
        serializeCustomAlarms(alarms).toString()

    fun decodeCustomAlarmsJson(raw: String?): List<IslandAlarm> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            deserializeCustomAlarms(JSONArray(raw))
        } catch (_: Exception) {
            emptyList()
        }
    }
}
