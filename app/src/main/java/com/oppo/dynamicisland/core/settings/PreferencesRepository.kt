package com.oppo.dynamicisland.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppFontPreset
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.AppThemeMode
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dynamic_island_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val OVERLAY_HOST_MODE = intPreferencesKey("overlay_host_mode")
        val BANKING_AUTO_RESUME_MIN = intPreferencesKey("banking_auto_resume_min")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val APP_THEME_MODE = intPreferencesKey("app_theme_mode")
        val APP_COLOR_PACK = intPreferencesKey("app_color_pack")
        val APP_FONT_PRESET = intPreferencesKey("app_font_preset")
        val POWER_MODE = intPreferencesKey("power_mode")
        val EXPANDED_AUTO_COLLAPSE_SEC = intPreferencesKey("expanded_auto_collapse_sec")
        val ALWAYS_ON_PILL = booleanPreferencesKey("always_on_pill")
        val SHOW_NET_SPEED_IDLE = booleanPreferencesKey("show_net_speed_idle")
        val IDLE_PILL_INFO_MODE = intPreferencesKey("idle_pill_info_mode")
        val QUICK_CONTROL_SLOTS = stringPreferencesKey("quick_control_slots_csv")
        val CHARGE_LIMIT_ALERT_PCT = intPreferencesKey("charge_limit_alert_pct")
        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val WEATHER_USE_LOCATION = booleanPreferencesKey("weather_use_location")
        val WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
        val WEATHER_CITY_LAT = floatPreferencesKey("weather_city_lat")
        val WEATHER_CITY_LON = floatPreferencesKey("weather_city_lon")
        val POMODORO_FOCUS_MIN = intPreferencesKey("pomodoro_focus_min")
        val POMODORO_BREAK_MIN = intPreferencesKey("pomodoro_break_min")
        val POMODORO_FOCUS_MUTE = booleanPreferencesKey("pomodoro_focus_mute")
        val DAILY_FOCUS_SESSIONS = intPreferencesKey("daily_focus_sessions")
        val DAILY_FOCUS_MINUTES = intPreferencesKey("daily_focus_minutes")
        val DAILY_FOCUS_DATE_ISO = stringPreferencesKey("daily_focus_date_iso")
        val QUICK_STUDY_PIN = stringPreferencesKey("quick_study_pin")
        val QUICK_STUDY_PIN_ENABLED = booleanPreferencesKey("quick_study_pin_enabled")
        val CUSTOM_CALENDAR_EVENTS_JSON = stringPreferencesKey("custom_calendar_events_json")
        val CUSTOM_ALARMS_JSON = stringPreferencesKey("custom_alarms_json")
        val DEFAULT_WRITE_CALENDAR_ID = longPreferencesKey("default_write_calendar_id")
        val ALARM_SAVE_TO_SYSTEM_CLOCK = booleanPreferencesKey("alarm_save_to_system_clock")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ADAPTIVE_GLOW = booleanPreferencesKey("adaptive_glow")
        val IDLE_BORDER_COLOR_MODE = intPreferencesKey("idle_border_color_mode")
        val IDLE_BORDER_WIDTH_DP = floatPreferencesKey("idle_border_width_dp")
        val IDLE_BORDER_BRIGHTNESS = floatPreferencesKey("idle_border_brightness")
        val IDLE_BORDER_RAINBOW_ANIM = booleanPreferencesKey("idle_border_rainbow_anim")
        val AMBIENT_ALBUM_GLOW = booleanPreferencesKey("ambient_album_glow")
        val AMBIENT_GLOW_INTENSITY = floatPreferencesKey("ambient_glow_intensity")
        val MARQUEE_SPEED_DP = floatPreferencesKey("marquee_speed_dp")
        val LYRICS_TWO_LINE_MODE = booleanPreferencesKey("lyrics_two_line_mode")
        val SUPERVOOC_EFFECT = booleanPreferencesKey("supervooc_effect")
        val UNLOCK_EFFECT = booleanPreferencesKey("unlock_effect")
        val WALLET_EFFECT = booleanPreferencesKey("wallet_effect")
        val PRIVACY_INDICATORS = booleanPreferencesKey("privacy_indicators")
        val GHOST_MODE = booleanPreferencesKey("ghost_mode")
        val IOS_GESTURE_MODE = booleanPreferencesKey("ios_gesture_mode")
        val HIDE_IN_LANDSCAPE = booleanPreferencesKey("hide_in_landscape")
        val MASK_LOCKSCREEN = booleanPreferencesKey("mask_lockscreen")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFICATION_DURATION_MS = intPreferencesKey("notification_duration_ms")
        val NOTIF_ALLOWLIST_ONLY = booleanPreferencesKey("notif_allowlist_only")
        val ALLOWED_NOTIF_PKGS = stringSetPreferencesKey("allowed_notif_pkgs")
        val FLOATING_NOTIF_ENABLED = booleanPreferencesKey("floating_notif_enabled")
        val FLOATING_WINDOW_PKGS = stringSetPreferencesKey("floating_window_pkgs")
        val CALLS_ENABLED = booleanPreferencesKey("calls_enabled")
        val LIVE_ACTIVITIES_ENABLED = booleanPreferencesKey("live_activities_enabled")
        val VN_LIVE_ACTIVITIES_ENABLED = booleanPreferencesKey("vn_live_activities_enabled")
        val SMART_OTP_COPY_ENABLED = booleanPreferencesKey("smart_otp_copy_enabled")
        val BANKING_AUTOMATION_ENABLED = booleanPreferencesKey("banking_automation_enabled")
        val BANKING_AUTOMATION_TOKEN = stringPreferencesKey("banking_automation_token")
        val SPLIT_ISLAND_ENABLED = booleanPreferencesKey("split_island_enabled")
        val SUPPRESS_HEADS_UP = booleanPreferencesKey("suppress_heads_up")
        val ORIG_HEADS_UP_VAL = intPreferencesKey("orig_heads_up_val")
        val HAS_SNAPSHOT_HEADS_UP = booleanPreferencesKey("has_snapshot_heads_up")
        val HIDDEN_IN_APP_PKGS = stringSetPreferencesKey("hidden_in_app_pkgs")
        val MUTED_NOTIF_PKGS = stringSetPreferencesKey("muted_notif_pkgs")
        val SENSITIVE_NOTIF_PKGS = stringSetPreferencesKey("sensitive_notif_pkgs")
        val QUICK_LAUNCH_PKGS = stringPreferencesKey("quick_launch_pkgs_csv")
        val TORCH_STRENGTH_LEVEL = intPreferencesKey("torch_strength_level")

        // Home Screen profile keys (preserves exact v3.2.0 key names for seamless upgrade!)
        val CAL_OFFSET_X = floatPreferencesKey("cal_offset_x")
        val CAL_OFFSET_Y = floatPreferencesKey("cal_offset_y")
        val CAL_BASE_W = floatPreferencesKey("cal_base_w")
        val CAL_BASE_H = floatPreferencesKey("cal_base_h")
        val CAL_CORNER_R = floatPreferencesKey("cal_corner_r")

        val CAL_COMPACT_OFFSET_X = floatPreferencesKey("cal_compact_offset_x")
        val CAL_COMPACT_OFFSET_Y = floatPreferencesKey("cal_compact_offset_y")
        val CAL_COMPACT_W = floatPreferencesKey("cal_compact_w")
        val CAL_COMPACT_H = floatPreferencesKey("cal_compact_h")

        val CAL_TRANSIENT_OFFSET_X = floatPreferencesKey("cal_transient_offset_x")
        val CAL_TRANSIENT_OFFSET_Y = floatPreferencesKey("cal_transient_offset_y")
        val CAL_TRANSIENT_W = floatPreferencesKey("cal_transient_w")
        val CAL_TRANSIENT_H = floatPreferencesKey("cal_transient_h")

        val CAL_SYSTEM_OFFSET_X = floatPreferencesKey("cal_system_offset_x")
        val CAL_SYSTEM_OFFSET_Y = floatPreferencesKey("cal_system_offset_y")
        val CAL_SYSTEM_W = floatPreferencesKey("cal_system_w")
        val CAL_SYSTEM_H = floatPreferencesKey("cal_system_h")

        val CAL_EXPANDED_OFFSET_X = floatPreferencesKey("cal_expanded_offset_x")
        val CAL_EXPANDED_OFFSET_Y = floatPreferencesKey("cal_expanded_offset_y")
        val CAL_EXPANDED_W = floatPreferencesKey("cal_expanded_w")
        val CAL_EXPANDED_H = floatPreferencesKey("cal_expanded_h")
        val CAL_EXPANDED_CORNER_R = floatPreferencesKey("cal_expanded_corner_r")

        val CAL_SPLIT_BUBBLE_LEFT = booleanPreferencesKey("cal_split_bubble_left")
        val CAL_SPLIT_BUBBLE_SIZE = floatPreferencesKey("cal_split_bubble_size")
        val CAL_SPLIT_BUBBLE_GAP = floatPreferencesKey("cal_split_bubble_gap")

        // Lock Screen profile keys (all 6 Island types independent!)
        val CAL_LOCK_OFFSET_X = floatPreferencesKey("cal_lock_offset_x")
        val CAL_LOCK_OFFSET_Y = floatPreferencesKey("cal_lock_offset_y")
        val CAL_LOCK_BASE_W = floatPreferencesKey("cal_lock_base_w")
        val CAL_LOCK_BASE_H = floatPreferencesKey("cal_lock_base_h")
        val CAL_LOCK_CORNER_R = floatPreferencesKey("cal_lock_corner_r")

        val CAL_LOCK_COMPACT_OFFSET_X = floatPreferencesKey("cal_lock_compact_offset_x")
        val CAL_LOCK_COMPACT_OFFSET_Y = floatPreferencesKey("cal_lock_compact_offset_y")
        val CAL_LOCK_COMPACT_W = floatPreferencesKey("cal_lock_compact_w")
        val CAL_LOCK_COMPACT_H = floatPreferencesKey("cal_lock_compact_h")

        val CAL_LOCK_TRANSIENT_OFFSET_X = floatPreferencesKey("cal_lock_transient_offset_x")
        val CAL_LOCK_TRANSIENT_OFFSET_Y = floatPreferencesKey("cal_lock_transient_offset_y")
        val CAL_LOCK_TRANSIENT_W = floatPreferencesKey("cal_lock_transient_w")
        val CAL_LOCK_TRANSIENT_H = floatPreferencesKey("cal_lock_transient_h")

        val CAL_LOCK_SYSTEM_OFFSET_X = floatPreferencesKey("cal_lock_system_offset_x")
        val CAL_LOCK_SYSTEM_OFFSET_Y = floatPreferencesKey("cal_lock_system_offset_y")
        val CAL_LOCK_SYSTEM_W = floatPreferencesKey("cal_lock_system_w")
        val CAL_LOCK_SYSTEM_H = floatPreferencesKey("cal_lock_system_h")

        val CAL_LOCK_EXPANDED_OFFSET_X = floatPreferencesKey("cal_lock_expanded_offset_x")
        val CAL_LOCK_EXPANDED_OFFSET_Y = floatPreferencesKey("cal_lock_expanded_offset_y")
        val CAL_LOCK_EXPANDED_W = floatPreferencesKey("cal_lock_expanded_w")
        val CAL_LOCK_EXPANDED_H = floatPreferencesKey("cal_lock_expanded_h")
        val CAL_LOCK_EXPANDED_CORNER_R = floatPreferencesKey("cal_lock_expanded_corner_r")

        val CAL_LOCK_SPLIT_BUBBLE_LEFT = booleanPreferencesKey("cal_lock_split_bubble_left")
        val CAL_LOCK_SPLIT_BUBBLE_SIZE = floatPreferencesKey("cal_lock_split_bubble_size")
        val CAL_LOCK_SPLIT_BUBBLE_GAP = floatPreferencesKey("cal_lock_split_bubble_gap")

        val CAL_SPRING_DAMPING = floatPreferencesKey("cal_spring_damping")
        val CAL_SPRING_STIFFNESS = floatPreferencesKey("cal_spring_stiffness")

        val CAL_CUTOUT_DETECTED = booleanPreferencesKey("cal_cutout_detected")
        val CAL_CUTOUT_W_PX = intPreferencesKey("cal_cutout_w_px")
        val CAL_CUTOUT_H_PX = intPreferencesKey("cal_cutout_h_px")
        val CAL_CUTOUT_TOP_PX = intPreferencesKey("cal_cutout_top_px")
    }

    private fun readCalibration(prefs: Preferences): IslandCalibration {
        val homeOffsetX = prefs[Keys.CAL_OFFSET_X] ?: 0f
        val homeOffsetY = prefs[Keys.CAL_OFFSET_Y] ?: 10f
        val homeBaseW = prefs[Keys.CAL_BASE_W] ?: 112f
        val homeBaseH = prefs[Keys.CAL_BASE_H] ?: 32f
        val homeCornerR = prefs[Keys.CAL_CORNER_R] ?: 20f

        val homeProfile = ScreenCalibrationProfile(
            idleOffsetXDp = homeOffsetX,
            idleOffsetYDp = homeOffsetY,
            idleWidthDp = homeBaseW,
            idleHeightDp = homeBaseH,
            idleCornerRadiusDp = homeCornerR,
            compactOffsetXDp = prefs[Keys.CAL_COMPACT_OFFSET_X] ?: homeOffsetX,
            compactOffsetYDp = prefs[Keys.CAL_COMPACT_OFFSET_Y] ?: homeOffsetY,
            compactWidthDp = prefs[Keys.CAL_COMPACT_W] ?: 196f,
            compactHeightDp = prefs[Keys.CAL_COMPACT_H] ?: 36f,
            notifOffsetXDp = prefs[Keys.CAL_TRANSIENT_OFFSET_X] ?: homeOffsetX,
            notifOffsetYDp = prefs[Keys.CAL_TRANSIENT_OFFSET_Y] ?: homeOffsetY,
            notifWidthDp = prefs[Keys.CAL_TRANSIENT_W] ?: 276f,
            notifHeightDp = prefs[Keys.CAL_TRANSIENT_H] ?: 46f,
            systemOffsetXDp = prefs[Keys.CAL_SYSTEM_OFFSET_X] ?: homeOffsetX,
            systemOffsetYDp = prefs[Keys.CAL_SYSTEM_OFFSET_Y] ?: homeOffsetY,
            systemWidthDp = prefs[Keys.CAL_SYSTEM_W] ?: 216f,
            systemHeightDp = prefs[Keys.CAL_SYSTEM_H] ?: 38f,
            expandedOffsetXDp = prefs[Keys.CAL_EXPANDED_OFFSET_X] ?: homeOffsetX,
            expandedOffsetYDp = prefs[Keys.CAL_EXPANDED_OFFSET_Y] ?: homeOffsetY,
            expandedWidthDp = prefs[Keys.CAL_EXPANDED_W] ?: 334f,
            expandedHeightDp = prefs[Keys.CAL_EXPANDED_H] ?: 186f,
            expandedCornerRadiusDp = prefs[Keys.CAL_EXPANDED_CORNER_R] ?: 32f,
            splitBubbleOnLeft = prefs[Keys.CAL_SPLIT_BUBBLE_LEFT] ?: false,
            splitBubbleSizeDp = prefs[Keys.CAL_SPLIT_BUBBLE_SIZE] ?: 34f,
            splitBubbleGapDp = prefs[Keys.CAL_SPLIT_BUBBLE_GAP] ?: 8f
        )

        val lockIdleX = prefs[Keys.CAL_LOCK_OFFSET_X] ?: homeProfile.idleOffsetXDp
        val lockIdleY = prefs[Keys.CAL_LOCK_OFFSET_Y] ?: homeProfile.idleOffsetYDp

        val lockProfile = ScreenCalibrationProfile(
            idleOffsetXDp = lockIdleX,
            idleOffsetYDp = lockIdleY,
            idleWidthDp = prefs[Keys.CAL_LOCK_BASE_W] ?: homeProfile.idleWidthDp,
            idleHeightDp = prefs[Keys.CAL_LOCK_BASE_H] ?: homeProfile.idleHeightDp,
            idleCornerRadiusDp = prefs[Keys.CAL_LOCK_CORNER_R] ?: homeProfile.idleCornerRadiusDp,
            compactOffsetXDp = prefs[Keys.CAL_LOCK_COMPACT_OFFSET_X] ?: lockIdleX,
            compactOffsetYDp = prefs[Keys.CAL_LOCK_COMPACT_OFFSET_Y] ?: lockIdleY,
            compactWidthDp = prefs[Keys.CAL_LOCK_COMPACT_W] ?: homeProfile.compactWidthDp,
            compactHeightDp = prefs[Keys.CAL_LOCK_COMPACT_H] ?: homeProfile.compactHeightDp,
            notifOffsetXDp = prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_X] ?: lockIdleX,
            notifOffsetYDp = prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_Y] ?: lockIdleY,
            notifWidthDp = prefs[Keys.CAL_LOCK_TRANSIENT_W] ?: homeProfile.notifWidthDp,
            notifHeightDp = prefs[Keys.CAL_LOCK_TRANSIENT_H] ?: homeProfile.notifHeightDp,
            systemOffsetXDp = prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_X] ?: lockIdleX,
            systemOffsetYDp = prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_Y] ?: lockIdleY,
            systemWidthDp = prefs[Keys.CAL_LOCK_SYSTEM_W] ?: homeProfile.systemWidthDp,
            systemHeightDp = prefs[Keys.CAL_LOCK_SYSTEM_H] ?: homeProfile.systemHeightDp,
            expandedOffsetXDp = prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_X] ?: lockIdleX,
            expandedOffsetYDp = prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_Y] ?: lockIdleY,
            expandedWidthDp = prefs[Keys.CAL_LOCK_EXPANDED_W] ?: homeProfile.expandedWidthDp,
            expandedHeightDp = prefs[Keys.CAL_LOCK_EXPANDED_H] ?: homeProfile.expandedHeightDp,
            expandedCornerRadiusDp = prefs[Keys.CAL_LOCK_EXPANDED_CORNER_R] ?: homeProfile.expandedCornerRadiusDp,
            splitBubbleOnLeft = prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_LEFT] ?: homeProfile.splitBubbleOnLeft,
            splitBubbleSizeDp = prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_SIZE] ?: homeProfile.splitBubbleSizeDp,
            splitBubbleGapDp = prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_GAP] ?: homeProfile.splitBubbleGapDp
        )

        return IslandCalibration(
            home = homeProfile,
            lock = lockProfile,
            springDamping = prefs[Keys.CAL_SPRING_DAMPING] ?: 0.96f,
            springStiffness = prefs[Keys.CAL_SPRING_STIFFNESS] ?: 460f,
            cutoutDetected = prefs[Keys.CAL_CUTOUT_DETECTED] ?: false,
            cutoutWidthPx = prefs[Keys.CAL_CUTOUT_W_PX] ?: 0,
            cutoutHeightPx = prefs[Keys.CAL_CUTOUT_H_PX] ?: 0,
            cutoutTopPx = prefs[Keys.CAL_CUTOUT_TOP_PX] ?: 0
        )
    }

    val preferencesFlow: Flow<IslandPreferences> = context.dataStore.data.map { prefs ->
        val parsedSlots = prefs[Keys.QUICK_CONTROL_SLOTS]
            ?.split(',')
            ?.mapNotNull { QuickControlAction.fromKey(it) }
            ?.distinct()
            ?.take(4)
            ?.takeIf { it.size == 4 }
            ?: DefaultQuickControlSlots
        // Existing users upgrading from v4.2.0 or earlier already have saved keys -> skip first-launch wizard
        val existingInstallDetected = prefs[Keys.MASTER_ENABLED] != null ||
            prefs[Keys.APP_LANGUAGE] != null ||
            prefs[Keys.CAL_CUTOUT_DETECTED] == true
        val onboardingDone = prefs[Keys.ONBOARDING_COMPLETED] ?: existingInstallDetected

        IslandPreferences(
            masterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            overlayHostMode = OverlayHostMode.fromId(prefs[Keys.OVERLAY_HOST_MODE] ?: OverlayHostMode.BANKING_SAFE.id),
            bankingAutoResumeMinutes = (prefs[Keys.BANKING_AUTO_RESUME_MIN] ?: 0).coerceIn(0, 30),
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
            appThemeMode = AppThemeMode.fromId(prefs[Keys.APP_THEME_MODE] ?: AppThemeMode.DARK.id),
            appColorPack = AppColorPack.fromId(prefs[Keys.APP_COLOR_PACK] ?: AppColorPack.CATPPUCCIN.id),
            appFontPreset = AppFontPreset.fromId(prefs[Keys.APP_FONT_PRESET] ?: AppFontPreset.IBM_PLEX_SANS.id),
            powerMode = PowerMode.fromId(prefs[Keys.POWER_MODE] ?: PowerMode.ECO.id),
            expandedAutoCollapseSec = (prefs[Keys.EXPANDED_AUTO_COLLAPSE_SEC] ?: 10).coerceIn(0, 60),
            alwaysOnPill = prefs[Keys.ALWAYS_ON_PILL] ?: false,
            showNetworkSpeedOnIdlePill = prefs[Keys.SHOW_NET_SPEED_IDLE] ?: false,
            idlePillInfoMode = IdlePillInfoMode.fromId(prefs[Keys.IDLE_PILL_INFO_MODE] ?: IdlePillInfoMode.NET_AND_BATTERY.id),
            quickControlSlots = parsedSlots,
            chargeLimitAlertPct = (prefs[Keys.CHARGE_LIMIT_ALERT_PCT] ?: 0).coerceIn(0, 100),
            weatherEnabled = prefs[Keys.WEATHER_ENABLED] ?: true,
            weatherUseDeviceLocation = prefs[Keys.WEATHER_USE_LOCATION] ?: true,
            weatherCityName = prefs[Keys.WEATHER_CITY_NAME] ?: "Ho Chi Minh City",
            weatherCityLat = prefs[Keys.WEATHER_CITY_LAT] ?: 10.8231f,
            weatherCityLon = prefs[Keys.WEATHER_CITY_LON] ?: 106.6297f,
            pomodoroFocusMin = (prefs[Keys.POMODORO_FOCUS_MIN] ?: 25).coerceIn(5, 120),
            pomodoroBreakMin = (prefs[Keys.POMODORO_BREAK_MIN] ?: 5).coerceIn(1, 30),
            pomodoroFocusMuteEnabled = prefs[Keys.POMODORO_FOCUS_MUTE] ?: true,
            dailyFocusSessions = (prefs[Keys.DAILY_FOCUS_SESSIONS] ?: 0).coerceAtLeast(0),
            dailyFocusMinutes = (prefs[Keys.DAILY_FOCUS_MINUTES] ?: 0).coerceAtLeast(0),
            dailyFocusDateIso = prefs[Keys.DAILY_FOCUS_DATE_ISO] ?: "",
            quickStudyPinText = prefs[Keys.QUICK_STUDY_PIN] ?: "",
            quickStudyPinEnabled = prefs[Keys.QUICK_STUDY_PIN_ENABLED] ?: false,
            customCalendarEvents = SettingsBackupManager.decodeCustomEventsJson(prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON]),
            customAlarms = SettingsBackupManager.decodeCustomAlarmsJson(prefs[Keys.CUSTOM_ALARMS_JSON]),
            defaultWriteCalendarId = prefs[Keys.DEFAULT_WRITE_CALENDAR_ID] ?: -1L,
            alarmSaveToSystemClock = prefs[Keys.ALARM_SAVE_TO_SYSTEM_CLOCK] ?: true,
            onboardingCompleted = onboardingDone,
            adaptiveGlowEnabled = prefs[Keys.ADAPTIVE_GLOW] ?: true,
            idleBorderColorMode = (prefs[Keys.IDLE_BORDER_COLOR_MODE] ?: 0).coerceIn(-1, 9),
            idleBorderWidthDp = (prefs[Keys.IDLE_BORDER_WIDTH_DP] ?: 0.9f).coerceIn(0.5f, 2.5f),
            idleBorderBrightness = (prefs[Keys.IDLE_BORDER_BRIGHTNESS] ?: 0.45f).coerceIn(0.15f, 1.0f),
            idleBorderRainbowAnimated = prefs[Keys.IDLE_BORDER_RAINBOW_ANIM] ?: false,
            ambientAlbumGlowEnabled = prefs[Keys.AMBIENT_ALBUM_GLOW] ?: true,
            ambientGlowIntensity = (prefs[Keys.AMBIENT_GLOW_INTENSITY] ?: 1.0f).coerceIn(0.25f, 1.50f),
            marqueeSpeedDp = (prefs[Keys.MARQUEE_SPEED_DP] ?: 34f).coerceIn(18f, 60f),
            lyricsTwoLineMode = prefs[Keys.LYRICS_TWO_LINE_MODE] ?: false,
            superVoocEffectEnabled = prefs[Keys.SUPERVOOC_EFFECT] ?: true,
            unlockEffectEnabled = prefs[Keys.UNLOCK_EFFECT] ?: true,
            walletEffectEnabled = prefs[Keys.WALLET_EFFECT] ?: true,
            privacyIndicatorsEnabled = prefs[Keys.PRIVACY_INDICATORS] ?: true,
            ghostModeEnabled = prefs[Keys.GHOST_MODE] ?: false,
            iosGestureMode = prefs[Keys.IOS_GESTURE_MODE] ?: false,
            hideInLandscape = prefs[Keys.HIDE_IN_LANDSCAPE] ?: true,
            maskSensitiveOnLockscreen = prefs[Keys.MASK_LOCKSCREEN] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            notificationDurationMs = (prefs[Keys.NOTIFICATION_DURATION_MS] ?: 1000).coerceIn(1000, 8000),
            notificationAllowlistOnly = prefs[Keys.NOTIF_ALLOWLIST_ONLY] ?: true,
            allowedNotificationPackages = prefs[Keys.ALLOWED_NOTIF_PKGS] ?: DefaultAllowedNotificationPackages,
            floatingWindowNotificationsEnabled = prefs[Keys.FLOATING_NOTIF_ENABLED] ?: true,
            floatingWindowPackages = prefs[Keys.FLOATING_WINDOW_PKGS] ?: DefaultFloatingWindowPackages,
            callsEnabled = prefs[Keys.CALLS_ENABLED] ?: true,
            liveActivitiesEnabled = prefs[Keys.LIVE_ACTIVITIES_ENABLED] ?: true,
            vnLiveActivitiesEnabled = prefs[Keys.VN_LIVE_ACTIVITIES_ENABLED] ?: true,
            smartOtpCopyEnabled = prefs[Keys.SMART_OTP_COPY_ENABLED] ?: false,
            bankingAutomationEnabled = prefs[Keys.BANKING_AUTOMATION_ENABLED] ?: false,
            bankingAutomationToken = prefs[Keys.BANKING_AUTOMATION_TOKEN] ?: "",
            splitIslandEnabled = prefs[Keys.SPLIT_ISLAND_ENABLED] ?: true,
            suppressNativeHeadsUp = prefs[Keys.SUPPRESS_HEADS_UP] ?: false,
            originalHeadsUpValue = prefs[Keys.ORIG_HEADS_UP_VAL] ?: 1,
            hasSnapshotHeadsUp = prefs[Keys.HAS_SNAPSHOT_HEADS_UP] ?: false,
            hiddenInAppPackages = prefs[Keys.HIDDEN_IN_APP_PKGS] ?: emptySet(),
            mutedNotificationPackages = prefs[Keys.MUTED_NOTIF_PKGS] ?: emptySet(),
            sensitiveNotificationPackages = prefs[Keys.SENSITIVE_NOTIF_PKGS] ?: emptySet(),
            quickLaunchPackages = prefs[Keys.QUICK_LAUNCH_PKGS]
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList(),
            torchStrengthLevel = prefs[Keys.TORCH_STRENGTH_LEVEL] ?: 1,
            calibration = readCalibration(prefs)
        )
    }

    suspend fun getCurrent(): IslandPreferences = preferencesFlow.first()

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun setOverlayHostMode(mode: OverlayHostMode) {
        context.dataStore.edit { it[Keys.OVERLAY_HOST_MODE] = mode.id }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setAppThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.APP_THEME_MODE] = mode.id }
    }

    suspend fun setAppColorPack(pack: AppColorPack) {
        context.dataStore.edit { it[Keys.APP_COLOR_PACK] = pack.id }
    }

    suspend fun setAppFontPreset(preset: AppFontPreset) {
        context.dataStore.edit { it[Keys.APP_FONT_PRESET] = preset.id }
    }

    suspend fun setPomodoroDurations(focusMin: Int, breakMin: Int) {
        context.dataStore.edit {
            it[Keys.POMODORO_FOCUS_MIN] = focusMin.coerceIn(5, 120)
            it[Keys.POMODORO_BREAK_MIN] = breakMin.coerceIn(1, 30)
        }
    }

    suspend fun setPomodoroFocusMuteEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.POMODORO_FOCUS_MUTE] = enabled }
    }

    suspend fun setQuickStudyPinText(text: String) {
        context.dataStore.edit { it[Keys.QUICK_STUDY_PIN] = text.trim().take(120) }
    }

    suspend fun setQuickStudyPinEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUICK_STUDY_PIN_ENABLED] = enabled }
    }

    suspend fun upsertCustomAlarm(alarm: IslandAlarm) {
        val normalized = alarm.copy(
            label = alarm.label.trim().take(60),
            hour = alarm.hour.coerceIn(0, 23),
            minute = alarm.minute.coerceIn(0, 59),
            repeatDaysMask = alarm.repeatDaysMask and 0x7F,
            ringtoneUri = alarm.ringtoneUri.take(320),
            ringtoneTitle = alarm.ringtoneTitle.trim().take(60)
        )
        context.dataStore.edit { prefs ->
            val current = SettingsBackupManager.decodeCustomAlarmsJson(prefs[Keys.CUSTOM_ALARMS_JSON])
                .filterNot { it.id == normalized.id }
                .toMutableList()
            current.add(normalized)
            val sorted = current.sortedWith(compareBy<IslandAlarm> { it.hour }.thenBy { it.minute }).take(30)
            prefs[Keys.CUSTOM_ALARMS_JSON] = SettingsBackupManager.encodeCustomAlarmsJson(sorted)
        }
    }

    suspend fun setCustomAlarmEnabled(alarmId: Long, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val updated = SettingsBackupManager.decodeCustomAlarmsJson(prefs[Keys.CUSTOM_ALARMS_JSON])
                .map { if (it.id == alarmId) it.copy(enabled = enabled) else it }
            prefs[Keys.CUSTOM_ALARMS_JSON] = SettingsBackupManager.encodeCustomAlarmsJson(updated)
        }
    }

    suspend fun deleteCustomAlarm(alarmId: Long) {
        context.dataStore.edit { prefs ->
            val updated = SettingsBackupManager.decodeCustomAlarmsJson(prefs[Keys.CUSTOM_ALARMS_JSON])
                .filterNot { it.id == alarmId }
            prefs[Keys.CUSTOM_ALARMS_JSON] = SettingsBackupManager.encodeCustomAlarmsJson(updated)
        }
    }

    suspend fun upsertCustomCalendarEvent(event: CustomCalendarEvent) {
        val cleanTitle = event.title.trim().take(80)
        if (cleanTitle.isEmpty()) return
        val normalized = event.copy(
            title = cleanTitle,
            location = event.location.trim().take(60),
            startMinuteOfDay = event.startMinuteOfDay.coerceIn(0, 1439),
            durationMinutes = event.durationMinutes.coerceIn(5, 720),
            colorZoneIndex = event.colorZoneIndex.coerceIn(0, 7)
        )
        context.dataStore.edit { prefs ->
            val current = SettingsBackupManager.decodeCustomEventsJson(prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON])
                .filterNot { it.id == normalized.id }
                .toMutableList()
            current.add(normalized)
            val sorted = current.sortedWith(
                compareBy<CustomCalendarEvent> { it.dateEpochDay }
                    .thenBy { it.startMinuteOfDay }
            ).takeLast(60)
            prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON] = SettingsBackupManager.encodeCustomEventsJson(sorted)
        }
    }

    suspend fun deleteCustomCalendarEvent(eventId: Long) {
        context.dataStore.edit { prefs ->
            val updated = SettingsBackupManager.decodeCustomEventsJson(prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON])
                .filterNot { it.id == eventId }
            prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON] = SettingsBackupManager.encodeCustomEventsJson(updated)
        }
    }

    suspend fun setDefaultWriteCalendarId(calendarId: Long) {
        context.dataStore.edit { it[Keys.DEFAULT_WRITE_CALENDAR_ID] = calendarId }
    }

    suspend fun setAlarmSaveToSystemClock(useSystem: Boolean) {
        context.dataStore.edit { it[Keys.ALARM_SAVE_TO_SYSTEM_CLOCK] = useSystem }
    }

    suspend fun setVnLiveActivitiesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VN_LIVE_ACTIVITIES_ENABLED] = enabled }
    }

    suspend fun setSmartOtpCopyEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SMART_OTP_COPY_ENABLED] = enabled }
    }

    suspend fun setBankingAutomationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BANKING_AUTOMATION_ENABLED] = enabled
            if (enabled && prefs[Keys.BANKING_AUTOMATION_TOKEN].isNullOrBlank()) {
                val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                val rnd = java.security.SecureRandom()
                val generated = (1..8).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
                prefs[Keys.BANKING_AUTOMATION_TOKEN] = generated
            }
        }
    }

    suspend fun regenerateBankingAutomationToken() {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = java.security.SecureRandom()
        val generated = (1..8).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
        context.dataStore.edit { it[Keys.BANKING_AUTOMATION_TOKEN] = generated }
    }

    suspend fun setBankingAutoResumeMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.BANKING_AUTO_RESUME_MIN] = minutes.coerceIn(0, 30) }
    }

    suspend fun setIdlePillInfoMode(mode: IdlePillInfoMode) {
        context.dataStore.edit { it[Keys.IDLE_PILL_INFO_MODE] = mode.id }
    }

    suspend fun setQuickControlSlots(slots: List<QuickControlAction>) {
        val clean = slots.distinct().take(4)
        if (clean.size != 4) return
        context.dataStore.edit {
            it[Keys.QUICK_CONTROL_SLOTS] = clean.joinToString(",") { a -> a.key }
        }
    }

    suspend fun setChargeLimitAlertPct(pct: Int) {
        context.dataStore.edit {
            it[Keys.CHARGE_LIMIT_ALERT_PCT] = if (pct <= 0) 0 else pct.coerceIn(75, 100)
        }
    }

    suspend fun recordCompletedFocusSession(focusMinutes: Int, todayIso: String) {
        context.dataStore.edit { prefs ->
            val prevDate = prefs[Keys.DAILY_FOCUS_DATE_ISO] ?: ""
            val baseSessions = if (prevDate == todayIso) (prefs[Keys.DAILY_FOCUS_SESSIONS] ?: 0) else 0
            val baseMins = if (prevDate == todayIso) (prefs[Keys.DAILY_FOCUS_MINUTES] ?: 0) else 0
            prefs[Keys.DAILY_FOCUS_DATE_ISO] = todayIso
            prefs[Keys.DAILY_FOCUS_SESSIONS] = baseSessions + 1
            prefs[Keys.DAILY_FOCUS_MINUTES] = baseMins + focusMinutes.coerceAtLeast(1)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    /**
     * Imports a full JSON-restored IslandPreferences snapshot atomically while preserving
     * device-local display cutout geometry and Safe Restore heads-up snapshots.
     */
    suspend fun applyImportedPreferences(imported: IslandPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MASTER_ENABLED] = imported.masterEnabled
            prefs[Keys.OVERLAY_HOST_MODE] = imported.overlayHostMode.id
            prefs[Keys.BANKING_AUTO_RESUME_MIN] = imported.bankingAutoResumeMinutes.coerceIn(0, 30)
            prefs[Keys.APP_LANGUAGE] = imported.appLanguage.code
            prefs[Keys.APP_THEME_MODE] = imported.appThemeMode.id
            prefs[Keys.APP_COLOR_PACK] = imported.appColorPack.id
            prefs[Keys.APP_FONT_PRESET] = imported.appFontPreset.id
            prefs[Keys.POWER_MODE] = imported.powerMode.id
            prefs[Keys.EXPANDED_AUTO_COLLAPSE_SEC] = imported.expandedAutoCollapseSec.coerceIn(0, 60)
            prefs[Keys.ALWAYS_ON_PILL] = imported.alwaysOnPill
            prefs[Keys.SHOW_NET_SPEED_IDLE] = imported.showNetworkSpeedOnIdlePill
            prefs[Keys.IDLE_PILL_INFO_MODE] = imported.idlePillInfoMode.id
            val cleanSlots = imported.quickControlSlots.distinct().take(4)
            if (cleanSlots.size == 4) {
                prefs[Keys.QUICK_CONTROL_SLOTS] = cleanSlots.joinToString(",") { it.key }
            }
            prefs[Keys.CHARGE_LIMIT_ALERT_PCT] = if (imported.chargeLimitAlertPct <= 0) 0 else imported.chargeLimitAlertPct.coerceIn(75, 100)
            prefs[Keys.WEATHER_ENABLED] = imported.weatherEnabled
            prefs[Keys.WEATHER_USE_LOCATION] = imported.weatherUseDeviceLocation
            prefs[Keys.WEATHER_CITY_NAME] = imported.weatherCityName
            prefs[Keys.WEATHER_CITY_LAT] = imported.weatherCityLat
            prefs[Keys.WEATHER_CITY_LON] = imported.weatherCityLon
            prefs[Keys.POMODORO_FOCUS_MIN] = imported.pomodoroFocusMin.coerceIn(5, 120)
            prefs[Keys.POMODORO_BREAK_MIN] = imported.pomodoroBreakMin.coerceIn(1, 30)
            prefs[Keys.POMODORO_FOCUS_MUTE] = imported.pomodoroFocusMuteEnabled
            prefs[Keys.QUICK_STUDY_PIN] = imported.quickStudyPinText.trim().take(120)
            prefs[Keys.QUICK_STUDY_PIN_ENABLED] = imported.quickStudyPinEnabled
            prefs[Keys.CUSTOM_CALENDAR_EVENTS_JSON] = SettingsBackupManager.encodeCustomEventsJson(imported.customCalendarEvents)
            prefs[Keys.CUSTOM_ALARMS_JSON] = SettingsBackupManager.encodeCustomAlarmsJson(imported.customAlarms)
            prefs[Keys.ADAPTIVE_GLOW] = imported.adaptiveGlowEnabled
            prefs[Keys.IDLE_BORDER_COLOR_MODE] = imported.idleBorderColorMode.coerceIn(-1, 9)
            prefs[Keys.IDLE_BORDER_WIDTH_DP] = imported.idleBorderWidthDp.coerceIn(0.5f, 2.5f)
            prefs[Keys.IDLE_BORDER_BRIGHTNESS] = imported.idleBorderBrightness.coerceIn(0.15f, 1.0f)
            prefs[Keys.IDLE_BORDER_RAINBOW_ANIM] = imported.idleBorderRainbowAnimated
            prefs[Keys.AMBIENT_ALBUM_GLOW] = imported.ambientAlbumGlowEnabled
            prefs[Keys.AMBIENT_GLOW_INTENSITY] = imported.ambientGlowIntensity.coerceIn(0.25f, 1.50f)
            prefs[Keys.MARQUEE_SPEED_DP] = imported.marqueeSpeedDp.coerceIn(18f, 60f)
            prefs[Keys.LYRICS_TWO_LINE_MODE] = imported.lyricsTwoLineMode
            prefs[Keys.SUPERVOOC_EFFECT] = imported.superVoocEffectEnabled
            prefs[Keys.UNLOCK_EFFECT] = imported.unlockEffectEnabled
            prefs[Keys.WALLET_EFFECT] = imported.walletEffectEnabled
            prefs[Keys.PRIVACY_INDICATORS] = imported.privacyIndicatorsEnabled
            prefs[Keys.GHOST_MODE] = imported.ghostModeEnabled
            prefs[Keys.IOS_GESTURE_MODE] = imported.iosGestureMode
            prefs[Keys.HIDE_IN_LANDSCAPE] = imported.hideInLandscape
            prefs[Keys.MASK_LOCKSCREEN] = imported.maskSensitiveOnLockscreen
            prefs[Keys.NOTIFICATIONS_ENABLED] = imported.notificationsEnabled
            prefs[Keys.NOTIFICATION_DURATION_MS] = imported.notificationDurationMs.coerceIn(1000, 8000)
            prefs[Keys.NOTIF_ALLOWLIST_ONLY] = imported.notificationAllowlistOnly
            prefs[Keys.ALLOWED_NOTIF_PKGS] = imported.allowedNotificationPackages
            prefs[Keys.FLOATING_NOTIF_ENABLED] = imported.floatingWindowNotificationsEnabled
            prefs[Keys.FLOATING_WINDOW_PKGS] = imported.floatingWindowPackages
            prefs[Keys.CALLS_ENABLED] = imported.callsEnabled
            prefs[Keys.LIVE_ACTIVITIES_ENABLED] = imported.liveActivitiesEnabled
            prefs[Keys.SPLIT_ISLAND_ENABLED] = imported.splitIslandEnabled
            prefs[Keys.HIDDEN_IN_APP_PKGS] = imported.hiddenInAppPackages
            prefs[Keys.MUTED_NOTIF_PKGS] = imported.mutedNotificationPackages
            prefs[Keys.SENSITIVE_NOTIF_PKGS] = imported.sensitiveNotificationPackages
            prefs[Keys.QUICK_LAUNCH_PKGS] = imported.quickLaunchPackages.take(8).joinToString(",")
            prefs[Keys.TORCH_STRENGTH_LEVEL] = imported.torchStrengthLevel.coerceAtLeast(1)
            prefs[Keys.ONBOARDING_COMPLETED] = true

            val h = imported.calibration.home
            val l = imported.calibration.lock
            prefs[Keys.CAL_OFFSET_X] = h.idleOffsetXDp
            prefs[Keys.CAL_OFFSET_Y] = h.idleOffsetYDp
            prefs[Keys.CAL_BASE_W] = h.idleWidthDp
            prefs[Keys.CAL_BASE_H] = h.idleHeightDp
            prefs[Keys.CAL_CORNER_R] = h.idleCornerRadiusDp
            prefs[Keys.CAL_COMPACT_OFFSET_X] = h.compactOffsetXDp
            prefs[Keys.CAL_COMPACT_OFFSET_Y] = h.compactOffsetYDp
            prefs[Keys.CAL_COMPACT_W] = h.compactWidthDp
            prefs[Keys.CAL_COMPACT_H] = h.compactHeightDp
            prefs[Keys.CAL_TRANSIENT_OFFSET_X] = h.notifOffsetXDp
            prefs[Keys.CAL_TRANSIENT_OFFSET_Y] = h.notifOffsetYDp
            prefs[Keys.CAL_TRANSIENT_W] = h.notifWidthDp
            prefs[Keys.CAL_TRANSIENT_H] = h.notifHeightDp
            prefs[Keys.CAL_SYSTEM_OFFSET_X] = h.systemOffsetXDp
            prefs[Keys.CAL_SYSTEM_OFFSET_Y] = h.systemOffsetYDp
            prefs[Keys.CAL_SYSTEM_W] = h.systemWidthDp
            prefs[Keys.CAL_SYSTEM_H] = h.systemHeightDp
            prefs[Keys.CAL_EXPANDED_OFFSET_X] = h.expandedOffsetXDp
            prefs[Keys.CAL_EXPANDED_OFFSET_Y] = h.expandedOffsetYDp
            prefs[Keys.CAL_EXPANDED_W] = h.expandedWidthDp
            prefs[Keys.CAL_EXPANDED_H] = h.expandedHeightDp
            prefs[Keys.CAL_EXPANDED_CORNER_R] = h.expandedCornerRadiusDp
            prefs[Keys.CAL_SPLIT_BUBBLE_LEFT] = h.splitBubbleOnLeft
            prefs[Keys.CAL_SPLIT_BUBBLE_SIZE] = h.splitBubbleSizeDp
            prefs[Keys.CAL_SPLIT_BUBBLE_GAP] = h.splitBubbleGapDp

            prefs[Keys.CAL_LOCK_OFFSET_X] = l.idleOffsetXDp
            prefs[Keys.CAL_LOCK_OFFSET_Y] = l.idleOffsetYDp
            prefs[Keys.CAL_LOCK_BASE_W] = l.idleWidthDp
            prefs[Keys.CAL_LOCK_BASE_H] = l.idleHeightDp
            prefs[Keys.CAL_LOCK_CORNER_R] = l.idleCornerRadiusDp
            prefs[Keys.CAL_LOCK_COMPACT_OFFSET_X] = l.compactOffsetXDp
            prefs[Keys.CAL_LOCK_COMPACT_OFFSET_Y] = l.compactOffsetYDp
            prefs[Keys.CAL_LOCK_COMPACT_W] = l.compactWidthDp
            prefs[Keys.CAL_LOCK_COMPACT_H] = l.compactHeightDp
            prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_X] = l.notifOffsetXDp
            prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_Y] = l.notifOffsetYDp
            prefs[Keys.CAL_LOCK_TRANSIENT_W] = l.notifWidthDp
            prefs[Keys.CAL_LOCK_TRANSIENT_H] = l.notifHeightDp
            prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_X] = l.systemOffsetXDp
            prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_Y] = l.systemOffsetYDp
            prefs[Keys.CAL_LOCK_SYSTEM_W] = l.systemWidthDp
            prefs[Keys.CAL_LOCK_SYSTEM_H] = l.systemHeightDp
            prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_X] = l.expandedOffsetXDp
            prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_Y] = l.expandedOffsetYDp
            prefs[Keys.CAL_LOCK_EXPANDED_W] = l.expandedWidthDp
            prefs[Keys.CAL_LOCK_EXPANDED_H] = l.expandedHeightDp
            prefs[Keys.CAL_LOCK_EXPANDED_CORNER_R] = l.expandedCornerRadiusDp
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_LEFT] = l.splitBubbleOnLeft
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_SIZE] = l.splitBubbleSizeDp
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_GAP] = l.splitBubbleGapDp

            prefs[Keys.CAL_SPRING_DAMPING] = imported.calibration.springDamping.coerceIn(0.70f, 1.0f)
            prefs[Keys.CAL_SPRING_STIFFNESS] = imported.calibration.springStiffness.coerceIn(260f, 900f)
        }
    }

    suspend fun setWeatherEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEATHER_ENABLED] = enabled }
    }

    suspend fun setWeatherUseDeviceLocation(useLocation: Boolean) {
        context.dataStore.edit { it[Keys.WEATHER_USE_LOCATION] = useLocation }
    }

    suspend fun setWeatherCity(name: String, lat: Float, lon: Float) {
        context.dataStore.edit {
            it[Keys.WEATHER_CITY_NAME] = name
            it[Keys.WEATHER_CITY_LAT] = lat
            it[Keys.WEATHER_CITY_LON] = lon
        }
    }

    suspend fun setAmbientGlowIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.AMBIENT_GLOW_INTENSITY] = intensity.coerceIn(0.25f, 1.50f) }
    }

    suspend fun setMarqueeSpeedDp(speedDp: Float) {
        context.dataStore.edit { it[Keys.MARQUEE_SPEED_DP] = speedDp.coerceIn(18f, 60f) }
    }

    suspend fun setLyricsTwoLineMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LYRICS_TWO_LINE_MODE] = enabled }
    }

    suspend fun setNotificationAllowlistOnly(allowlistOnly: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_ALLOWLIST_ONLY] = allowlistOnly }
    }

    suspend fun toggleAllowedNotificationPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.ALLOWED_NOTIF_PKGS] ?: DefaultAllowedNotificationPackages).toMutableSet()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.ALLOWED_NOTIF_PKGS] = current
        }
    }

    suspend fun resetAllowedNotificationPackagesToDefault() {
        context.dataStore.edit { it[Keys.ALLOWED_NOTIF_PKGS] = DefaultAllowedNotificationPackages }
    }

    suspend fun setPowerMode(mode: PowerMode) {
        context.dataStore.edit { it[Keys.POWER_MODE] = mode.id }
    }

    suspend fun setExpandedAutoCollapseSec(seconds: Int) {
        context.dataStore.edit { it[Keys.EXPANDED_AUTO_COLLAPSE_SEC] = seconds.coerceIn(0, 60) }
    }

    suspend fun setAlwaysOnPill(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALWAYS_ON_PILL] = enabled }
    }

    suspend fun setShowNetworkSpeedOnIdlePill(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_NET_SPEED_IDLE] = enabled }
    }

    suspend fun setAdaptiveGlow(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADAPTIVE_GLOW] = enabled }
    }

    suspend fun setAmbientAlbumGlow(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AMBIENT_ALBUM_GLOW] = enabled }
    }

    suspend fun setSuperVoocEffect(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SUPERVOOC_EFFECT] = enabled }
    }

    suspend fun setUnlockEffectEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.UNLOCK_EFFECT] = enabled }
    }

    suspend fun setWalletEffectEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WALLET_EFFECT] = enabled }
    }

    suspend fun setPrivacyIndicatorsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_INDICATORS] = enabled }
    }

    suspend fun setGhostModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GHOST_MODE] = enabled }
    }

    suspend fun setTorchStrengthLevel(level: Int) {
        context.dataStore.edit { it[Keys.TORCH_STRENGTH_LEVEL] = level.coerceAtLeast(1) }
    }

    suspend fun toggleQuickLaunchPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.QUICK_LAUNCH_PKGS]
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableList()
                ?: mutableListOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else if (current.size < 8) {
                current.add(packageName)
            }
            prefs[Keys.QUICK_LAUNCH_PKGS] = current.joinToString(",")
        }
    }

    suspend fun setIosGestureMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IOS_GESTURE_MODE] = enabled }
    }

    suspend fun setHideInLandscape(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_IN_LANDSCAPE] = enabled }
    }

    suspend fun setMaskLockscreen(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASK_LOCKSCREEN] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setNotificationDurationMs(ms: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_DURATION_MS] = ms.coerceIn(1000, 8000) }
    }

    suspend fun setIdleBorderColorMode(mode: Int) {
        context.dataStore.edit { it[Keys.IDLE_BORDER_COLOR_MODE] = mode.coerceIn(-1, 9) }
    }

    suspend fun setIdleBorderWidthDp(widthDp: Float) {
        context.dataStore.edit { it[Keys.IDLE_BORDER_WIDTH_DP] = widthDp.coerceIn(0.5f, 2.5f) }
    }

    suspend fun setIdleBorderBrightness(brightness: Float) {
        context.dataStore.edit { it[Keys.IDLE_BORDER_BRIGHTNESS] = brightness.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setIdleBorderRainbowAnimated(animated: Boolean) {
        context.dataStore.edit { it[Keys.IDLE_BORDER_RAINBOW_ANIM] = animated }
    }

    suspend fun setFloatingWindowNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FLOATING_NOTIF_ENABLED] = enabled }
    }

    suspend fun toggleFloatingWindowPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FLOATING_WINDOW_PKGS] ?: DefaultFloatingWindowPackages).toMutableSet()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.FLOATING_WINDOW_PKGS] = current
        }
    }

    suspend fun resetFloatingWindowPackagesToDefault() {
        context.dataStore.edit { it[Keys.FLOATING_WINDOW_PKGS] = DefaultFloatingWindowPackages }
    }

    suspend fun setCallsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CALLS_ENABLED] = enabled }
    }

    suspend fun setLiveActivitiesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIVE_ACTIVITIES_ENABLED] = enabled }
    }

    suspend fun setSplitIslandEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPLIT_ISLAND_ENABLED] = enabled }
    }

    suspend fun setSuppressHeadsUp(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SUPPRESS_HEADS_UP] = enabled }
    }

    suspend fun toggleHiddenInAppPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_IN_APP_PKGS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_IN_APP_PKGS] = current
        }
    }

    suspend fun toggleMutedNotificationPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MUTED_NOTIF_PKGS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.MUTED_NOTIF_PKGS] = current
        }
    }

    suspend fun toggleSensitiveNotificationPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SENSITIVE_NOTIF_PKGS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.SENSITIVE_NOTIF_PKGS] = current
        }
    }

    suspend fun saveHeadsUpSnapshot(originalValue: Int) {
        val safeOriginal = if (originalValue > 0) originalValue else 1
        context.dataStore.edit {
            if (it[Keys.HAS_SNAPSHOT_HEADS_UP] != true || (it[Keys.ORIG_HEADS_UP_VAL] ?: 0) <= 0) {
                it[Keys.ORIG_HEADS_UP_VAL] = safeOriginal
                it[Keys.HAS_SNAPSHOT_HEADS_UP] = true
            }
        }
    }

    suspend fun clearHeadsUpSnapshot() {
        context.dataStore.edit {
            it[Keys.HAS_SNAPSHOT_HEADS_UP] = false
            it[Keys.ORIG_HEADS_UP_VAL] = 1
            it[Keys.SUPPRESS_HEADS_UP] = false
        }
    }

    suspend fun updateCalibration(transform: (IslandCalibration) -> IslandCalibration) {
        context.dataStore.edit { prefs ->
            val updated = transform(readCalibration(prefs))
            val h = updated.home
            val l = updated.lock

            // Home profile
            prefs[Keys.CAL_OFFSET_X] = h.idleOffsetXDp
            prefs[Keys.CAL_OFFSET_Y] = h.idleOffsetYDp
            prefs[Keys.CAL_BASE_W] = h.idleWidthDp
            prefs[Keys.CAL_BASE_H] = h.idleHeightDp
            prefs[Keys.CAL_CORNER_R] = h.idleCornerRadiusDp
            prefs[Keys.CAL_COMPACT_OFFSET_X] = h.compactOffsetXDp
            prefs[Keys.CAL_COMPACT_OFFSET_Y] = h.compactOffsetYDp
            prefs[Keys.CAL_COMPACT_W] = h.compactWidthDp
            prefs[Keys.CAL_COMPACT_H] = h.compactHeightDp
            prefs[Keys.CAL_TRANSIENT_OFFSET_X] = h.notifOffsetXDp
            prefs[Keys.CAL_TRANSIENT_OFFSET_Y] = h.notifOffsetYDp
            prefs[Keys.CAL_TRANSIENT_W] = h.notifWidthDp
            prefs[Keys.CAL_TRANSIENT_H] = h.notifHeightDp
            prefs[Keys.CAL_SYSTEM_OFFSET_X] = h.systemOffsetXDp
            prefs[Keys.CAL_SYSTEM_OFFSET_Y] = h.systemOffsetYDp
            prefs[Keys.CAL_SYSTEM_W] = h.systemWidthDp
            prefs[Keys.CAL_SYSTEM_H] = h.systemHeightDp
            prefs[Keys.CAL_EXPANDED_OFFSET_X] = h.expandedOffsetXDp
            prefs[Keys.CAL_EXPANDED_OFFSET_Y] = h.expandedOffsetYDp
            prefs[Keys.CAL_EXPANDED_W] = h.expandedWidthDp
            prefs[Keys.CAL_EXPANDED_H] = h.expandedHeightDp
            prefs[Keys.CAL_EXPANDED_CORNER_R] = h.expandedCornerRadiusDp
            prefs[Keys.CAL_SPLIT_BUBBLE_LEFT] = h.splitBubbleOnLeft
            prefs[Keys.CAL_SPLIT_BUBBLE_SIZE] = h.splitBubbleSizeDp
            prefs[Keys.CAL_SPLIT_BUBBLE_GAP] = h.splitBubbleGapDp

            // Lock profile
            prefs[Keys.CAL_LOCK_OFFSET_X] = l.idleOffsetXDp
            prefs[Keys.CAL_LOCK_OFFSET_Y] = l.idleOffsetYDp
            prefs[Keys.CAL_LOCK_BASE_W] = l.idleWidthDp
            prefs[Keys.CAL_LOCK_BASE_H] = l.idleHeightDp
            prefs[Keys.CAL_LOCK_CORNER_R] = l.idleCornerRadiusDp
            prefs[Keys.CAL_LOCK_COMPACT_OFFSET_X] = l.compactOffsetXDp
            prefs[Keys.CAL_LOCK_COMPACT_OFFSET_Y] = l.compactOffsetYDp
            prefs[Keys.CAL_LOCK_COMPACT_W] = l.compactWidthDp
            prefs[Keys.CAL_LOCK_COMPACT_H] = l.compactHeightDp
            prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_X] = l.notifOffsetXDp
            prefs[Keys.CAL_LOCK_TRANSIENT_OFFSET_Y] = l.notifOffsetYDp
            prefs[Keys.CAL_LOCK_TRANSIENT_W] = l.notifWidthDp
            prefs[Keys.CAL_LOCK_TRANSIENT_H] = l.notifHeightDp
            prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_X] = l.systemOffsetXDp
            prefs[Keys.CAL_LOCK_SYSTEM_OFFSET_Y] = l.systemOffsetYDp
            prefs[Keys.CAL_LOCK_SYSTEM_W] = l.systemWidthDp
            prefs[Keys.CAL_LOCK_SYSTEM_H] = l.systemHeightDp
            prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_X] = l.expandedOffsetXDp
            prefs[Keys.CAL_LOCK_EXPANDED_OFFSET_Y] = l.expandedOffsetYDp
            prefs[Keys.CAL_LOCK_EXPANDED_W] = l.expandedWidthDp
            prefs[Keys.CAL_LOCK_EXPANDED_H] = l.expandedHeightDp
            prefs[Keys.CAL_LOCK_EXPANDED_CORNER_R] = l.expandedCornerRadiusDp
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_LEFT] = l.splitBubbleOnLeft
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_SIZE] = l.splitBubbleSizeDp
            prefs[Keys.CAL_LOCK_SPLIT_BUBBLE_GAP] = l.splitBubbleGapDp

            prefs[Keys.CAL_SPRING_DAMPING] = updated.springDamping
            prefs[Keys.CAL_SPRING_STIFFNESS] = updated.springStiffness
            prefs[Keys.CAL_CUTOUT_DETECTED] = updated.cutoutDetected
            prefs[Keys.CAL_CUTOUT_W_PX] = updated.cutoutWidthPx
            prefs[Keys.CAL_CUTOUT_H_PX] = updated.cutoutHeightPx
            prefs[Keys.CAL_CUTOUT_TOP_PX] = updated.cutoutTopPx
        }
    }
}
