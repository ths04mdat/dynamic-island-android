package com.oppo.dynamicisland.core.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

enum class AppLanguage(val code: String, val displayName: String, val shortBadge: String) {
    EN_US("en-US", "English (US)", "EN"),
    VI("vi", "Tiếng Việt", "VI"),
    DE("de-DE", "Deutsch", "DE");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN_US
    }
}

enum class PriorityTier(val rank: Int) {
    P0_CALL(0),
    P1_TRANSIENT(1),
    P2_LIVE_ACTIVITY(2),
    P3_MEDIA(3),
    P4_IDLE(4)
}

enum class IslandDisplayMode {
    HIDDEN,
    ALWAYS_ON_PILL,
    COMPACT_SINGLE,
    SPLIT_DUAL,
    TRANSIENT_ALERT,
    EXPANDED
}

enum class RingerModeType {
    NORMAL,
    VIBRATE,
    SILENT
}

enum class LoopMode {
    OFF,
    ONE,
    ALL
}

enum class PowerMode(val id: Int, val label: String) {
    ECO(0, "Eco Battery"),
    BALANCED(1, "Balanced"),
    SMOOTH(2, "Smooth 120Hz");

    companion object {
        fun fromId(id: Int): PowerMode = entries.firstOrNull { it.id == id } ?: ECO
    }
}

enum class OverlayHostMode(val id: Int) {
    BANKING_SAFE(0),
    FULL_ACCESSIBILITY(1);

    companion object {
        fun fromId(id: Int): OverlayHostMode = entries.firstOrNull { it.id == id } ?: BANKING_SAFE
    }
}

enum class AppThemeMode(val id: Int) {
    DARK(0),
    LIGHT(1),
    SYSTEM(2);

    companion object {
        fun fromId(id: Int): AppThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AppColorPack(val id: Int) {
    CATPPUCCIN(0),
    PASTEL_OCEAN(1),
    ROSE_PINE(2),
    NORD_ARCTIC(3),
    MATCHA_SAGE(4),
    GRAPHITE_PRO(5);

    companion object {
        fun fromId(id: Int): AppColorPack = entries.firstOrNull { it.id == id } ?: CATPPUCCIN
    }
}

enum class IdlePillInfoMode(val id: Int) {
    NET_AND_BATTERY(0),
    WEATHER_AND_BATTERY(1),
    CLOCK_AND_BATTERY(2);

    companion object {
        fun fromId(id: Int): IdlePillInfoMode = entries.firstOrNull { it.id == id } ?: NET_AND_BATTERY
    }
}

enum class QuickControlAction(val key: String, val requiresAccessibility: Boolean = false) {
    TORCH("torch"),
    POMODORO("pomodoro"),
    TIMER_5M("timer_5m"),
    CALCULATOR("calculator"),
    ALARM("alarm"),
    BANKING_PAUSE("banking_pause"),
    SLEEP_TIMER("sleep_timer"),
    SCREENSHOT("screenshot", requiresAccessibility = true),
    LOCK_SCREEN("lock_screen", requiresAccessibility = true);

    companion object {
        fun fromKey(key: String?): QuickControlAction? =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) }
    }
}

val DefaultQuickControlSlots: List<QuickControlAction> = listOf(
    QuickControlAction.TORCH,
    QuickControlAction.POMODORO,
    QuickControlAction.CALCULATOR,
    QuickControlAction.BANKING_PAUSE
)

fun resolveEffectiveQuickControlSlots(
    configured: List<QuickControlAction>,
    accessibilityConnected: Boolean
): List<QuickControlAction> {
    val distinct = configured.distinct()
    val result = mutableListOf<QuickControlAction>()
    for (action in distinct) {
        if (result.size >= 4) break
        if (!action.requiresAccessibility || accessibilityConnected) {
            result.add(action)
        }
    }
    val fallbacks = listOf(
        QuickControlAction.TORCH,
        QuickControlAction.POMODORO,
        QuickControlAction.CALCULATOR,
        QuickControlAction.BANKING_PAUSE,
        QuickControlAction.TIMER_5M,
        QuickControlAction.SLEEP_TIMER
    )
    for (fb in fallbacks) {
        if (result.size >= 4) break
        if (fb !in result) result.add(fb)
    }
    return result.take(4)
}

enum class AppFontPreset(val id: Int) {
    IBM_PLEX_SANS(0),
    SYSTEM_ROBOTO(1),
    BE_VIETNAM_PRO(2);

    companion object {
        fun fromId(id: Int): AppFontPreset = entries.firstOrNull { it.id == id } ?: IBM_PLEX_SANS
    }
}

enum class WeatherCondition {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    STORM,
    SNOW
}

enum class WeatherSource {
    NONE,
    WEATHER_APP_NOTIF,
    OPEN_METEO
}

@Immutable
data class WeatherSnapshot(
    val tempC: Int,
    val condition: WeatherCondition,
    val locationLabel: String = "",
    val source: WeatherSource = WeatherSource.NONE,
    val updatedAtMs: Long = 0L
)

@Immutable
data class MediaSessionSummary(
    val id: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val isPlaying: Boolean,
    val isSelected: Boolean
)

enum class SleepTimerMode(val id: Int, val durationMinutes: Int) {
    OFF(0, 0),
    END_OF_TRACK(1, 0),
    MINUTES_15(2, 15),
    MINUTES_30(3, 30),
    MINUTES_45(4, 45)
}

enum class TimerKind {
    COUNTDOWN,
    STOPWATCH,
    RECORDER,
    POMODORO_FOCUS,
    POMODORO_BREAK
}

enum class NavDirection {
    STRAIGHT,
    LEFT,
    RIGHT,
    UTURN,
    ARRIVE
}

enum class VnServiceKind {
    RIDE_HAILING,
    FOOD_DELIVERY,
    PARCEL_DELIVERY
}

@Immutable
data class ConnectedEarbudsInfo(
    val deviceName: String,
    val address: String,
    val batteryPct: Int? = null,
    val isConnected: Boolean = true
)

enum class CustomEventRepeat(val id: Int) {
    NONE(0),
    WEEKLY(1),
    DAILY(2);

    companion object {
        fun fromId(id: Int): CustomEventRepeat = entries.firstOrNull { it.id == id } ?: NONE
    }
}

/**
 * Lightweight user-created schedule entry (optimized for Exam schedules & quick reminders)
 * created directly from the Calendar panel '+' button with zero extra Android permissions.
 */
@Immutable
data class CustomCalendarEvent(
    val id: Long,
    val title: String,
    val location: String = "",
    val dateEpochDay: Long,
    val startMinuteOfDay: Int,
    val durationMinutes: Int = 90,
    val repeat: CustomEventRepeat = CustomEventRepeat.NONE,
    val colorZoneIndex: Int = 0
)

/**
 * Built-in Alarm Clock entry scheduled via AlarmManager.setAlarmClock().
 * repeatDaysMask is a 7-bit mask: bit 0 = Mon .. bit 6 = Sun (0 = One-time alarm).
 */
@Immutable
data class IslandAlarm(
    val id: Long,
    val label: String = "",
    val hour: Int,
    val minute: Int,
    val repeatDaysMask: Int = 0,
    val ringtoneUri: String = "",
    val ringtoneTitle: String = "",
    val vibrate: Boolean = true,
    val enabled: Boolean = true
)

@Immutable
data class CalendarEventEntry(
    val id: Long,
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val allDay: Boolean,
    val location: String = "",
    val color: Int = 0xFF8FD3FE.toInt(),
    val dayStartMs: Long = 0L,
    val hasExplicitEnd: Boolean = true,
    val isCustom: Boolean = false,
    val customEventId: Long = 0L,
    val customColorZone: Int = -1,
    val calendarId: Long = -1L,
    val canEdit: Boolean = false,
    val hasRecurrence: Boolean = false
)

@Immutable
data class CalendarDayAgenda(
    val dayStartMs: Long,
    val isToday: Boolean,
    val events: List<CalendarEventEntry>
)

@Immutable
data class MediaQueueTrack(
    val queueId: Long,
    val title: String,
    val artist: String,
    val isCurrent: Boolean = false
)

@Immutable
data class LyricLine(
    val timeMs: Long,
    val text: String
)

@Immutable
sealed interface LyricsUiState {
    data object Idle : LyricsUiState
    data object Loading : LyricsUiState
    data class Synced(val trackKey: String, val lines: List<LyricLine>) : LyricsUiState
    data class Plain(val trackKey: String, val lines: List<String>) : LyricsUiState
    data class NotFound(val trackKey: String) : LyricsUiState
    data class NetworkError(val trackKey: String) : LyricsUiState
}

@Stable
sealed interface IslandItem {
    val id: String
    val priority: PriorityTier
    val accentColor: Int
    val sourcePackage: String?
    val timestampMs: Long
}

fun IslandItem?.isSystemConfigAlert(): Boolean =
    this is UnlockIslandItem ||
        this is ChargingIslandItem ||
        this is BluetoothIslandItem ||
        this is WalletPaymentIslandItem ||
        this is RingerIslandItem

@Stable
data class MediaIslandItem(
    override val id: String = "media_active",
    override val priority: PriorityTier = PriorityTier.P3_MEDIA,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String?,
    override val timestampMs: Long = System.currentTimeMillis(),
    val appName: String = "MEDIA",
    val ambientGlowColor: Int = 0xFF2B4A62.toInt(),
    val ambientSecondaryColor: Int = 0xFF142433.toInt(),
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val albumArt: Bitmap? = null,
    val appIcon: Bitmap? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val lastPositionUpdateMs: Long = System.currentTimeMillis(),
    val shuffleEnabled: Boolean = false,
    val loopMode: LoopMode = LoopMode.OFF,
    val hasLikeAction: Boolean = false,
    val isLiked: Boolean = false,
    val queueTitle: String = "",
    val queueTracks: List<MediaQueueTrack> = emptyList(),
    val isDemo: Boolean = false
) : IslandItem

@Immutable
data class NotificationActionSummary(
    val index: Int,
    val title: String,
    val isReply: Boolean = false,
    val isMarkRead: Boolean = false,
    val isAnswer: Boolean = false,
    val isDecline: Boolean = false
)

@Stable
data class NotificationIslandItem(
    override val id: String,
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String,
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val appName: String,
    val senderTitle: String,
    val messageText: String,
    val appIcon: Bitmap? = null,
    val avatarIcon: Bitmap? = null,
    val isSensitive: Boolean = true,
    val forceMaskAlways: Boolean = false,
    val canDirectReply: Boolean = false,
    val actions: List<NotificationActionSummary> = emptyList(),
    val isDemo: Boolean = false
) : IslandItem

@Stable
data class CallIslandItem(
    override val id: String,
    override val priority: PriorityTier = PriorityTier.P0_CALL,
    override val accentColor: Int = 0xFF8BE5B5.toInt(),
    override val sourcePackage: String,
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val appName: String,
    val callerName: String,
    val statusText: String,
    val avatarIcon: Bitmap? = null,
    val isOngoing: Boolean = false,
    val hasAnswerAction: Boolean = true,
    val hasDeclineAction: Boolean = true,
    val hasMuteAction: Boolean = false,
    val isMuted: Boolean = false,
    val startTimeMs: Long = System.currentTimeMillis(),
    val isDemo: Boolean = false
) : IslandItem

/**
 * Top-priority (P0) active ringing alarm displayed on Dynamic Island with pulsing bell/radar
 * and horizontal swipe-to-dismiss interaction.
 */
@Immutable
data class AlarmRingingIslandItem(
    override val id: String = "alarm_ringing",
    override val priority: PriorityTier = PriorityTier.P0_CALL,
    override val accentColor: Int = 0xFFFAB387.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val alarmId: Long,
    val label: String,
    val timeText: String,
    val isDemo: Boolean = false,
    val nativeNotificationKey: String? = null
) : IslandItem

@Immutable
data class TimerIslandItem(
    override val id: String = "live_timer_internal",
    override val priority: PriorityTier = PriorityTier.P2_LIVE_ACTIVITY,
    override val accentColor: Int = 0xFFB4BEFE.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val kind: TimerKind = TimerKind.COUNTDOWN,
    val label: String = "Timer",
    val totalDurationMs: Long = 0L,
    val remainingOrElapsedMs: Long = 0L,
    val isRunning: Boolean = true,
    val isInternal: Boolean = true,
    val notificationKey: String? = null,
    val pomodoroCycle: Int = 1,
    val pomodoroFocusMin: Int = 25,
    val pomodoroBreakMin: Int = 5,
    val focusMuteActive: Boolean = false,
    val mutedNotifCount: Int = 0
) : IslandItem {
    val isPomodoro: Boolean
        get() = kind == TimerKind.POMODORO_FOCUS || kind == TimerKind.POMODORO_BREAK
}

@Immutable
data class NavigationIslandItem(
    override val id: String = "live_maps_nav",
    override val priority: PriorityTier = PriorityTier.P2_LIVE_ACTIVITY,
    override val accentColor: Int = 0xFF8BE5B5.toInt(),
    override val sourcePackage: String = "com.google.android.apps.maps",
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val instruction: String,
    val distanceText: String,
    val etaText: String,
    val direction: NavDirection = NavDirection.STRAIGHT,
    val isDemo: Boolean = false
) : IslandItem

@Immutable
data class DownloadProgressIslandItem(
    override val id: String,
    override val priority: PriorityTier = PriorityTier.P2_LIVE_ACTIVITY,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String,
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val appName: String,
    val title: String,
    val progress: Int,
    val max: Int,
    val indeterminate: Boolean = false,
    val isUploading: Boolean = false,
    val isDemo: Boolean = false
) : IslandItem {
    val progressFraction: Float
        get() = if (max > 0) (progress.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Vietnam daily-life P2 Live Activity (Grab, Xanh SM, Be, ShopeeFood, Shopee) — v4.6.0 Gate 3.
 */
@Immutable
data class VnLiveActivityIslandItem(
    override val id: String,
    override val priority: PriorityTier = PriorityTier.P2_LIVE_ACTIVITY,
    override val accentColor: Int = 0xFF00B14F.toInt(),
    override val sourcePackage: String,
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val serviceKind: VnServiceKind,
    val providerName: String,
    val badgeText: String,
    val headline: String,
    val subline: String,
    val plateNumber: String = "",
    val etaText: String = "",
    val isDemo: Boolean = false
) : IslandItem

/**
 * Privacy-hardened P1 Smart OTP banner with 1-tap EXTRA_IS_SENSITIVE clipboard copy — v4.6.0 Gate 3.
 */
@Immutable
data class OtpIslandItem(
    override val id: String = "transient_otp",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8BE5B5.toInt(),
    override val sourcePackage: String,
    override val timestampMs: Long = System.currentTimeMillis(),
    val notificationKey: String,
    val senderLabel: String,
    val otpCode: String,
    val isDemo: Boolean = false
) : IslandItem

@Immutable
data class ChargingIslandItem(
    override val id: String = "system_charging",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8BE5B5.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val batteryPct: Int,
    val isSuperVooc: Boolean,
    val isFastCharging: Boolean,
    val estimatedWatts: Float? = null,
    val isPlugged: Boolean = true,
    val voltageVolts: Float? = null,
    val temperatureC: Float? = null,
    val currentAmps: Float? = null
) : IslandItem

@Immutable
data class BluetoothIslandItem(
    override val id: String = "system_bluetooth",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val deviceName: String,
    val batteryPct: Int? = null,
    val isConnected: Boolean = true
) : IslandItem

@Immutable
data class RingerIslandItem(
    override val id: String = "system_ringer",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFFFFCA80.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val mode: RingerModeType
) : IslandItem

@Immutable
data class WalletPaymentIslandItem(
    override val id: String = "system_wallet_pay",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String? = "com.google.android.apps.walletnfcrel",
    override val timestampMs: Long = System.currentTimeMillis(),
    val merchant: String,
    val amountText: String,
    val cardLabel: String = "Google Wallet",
    val isProcessing: Boolean = false,
    val isTransitTap: Boolean = false,
    val isDemo: Boolean = false
) : IslandItem

@Immutable
data class QuickActionsIslandItem(
    override val id: String = "quick_actions",
    override val priority: PriorityTier = PriorityTier.P4_IDLE,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis(),
    val isTorchOn: Boolean = false,
    val pageIndex: Int = 0
) : IslandItem

@Immutable
data class UnlockIslandItem(
    override val id: String = "system_unlock",
    override val priority: PriorityTier = PriorityTier.P1_TRANSIENT,
    override val accentColor: Int = 0xFF8FD3FE.toInt(),
    override val sourcePackage: String? = null,
    override val timestampMs: Long = System.currentTimeMillis()
) : IslandItem

/**
 * Full 6-type Island Geometry Profile — independently customizable for Home Screen & Lock Screen!
 * 1. Idle (Cutout Pill)
 * 2. Media & Live Activities (Compact)
 * 3. Notification Alerts (Messages / Calls)
 * 4. System Events / Config (Charging, Wallet Pay, Unlock, Earbuds, Ringer)
 * 5. Expanded Panel (Media / Controls / Apps / Calendar)
 * 6. Split Bubble (Multitasking detached bubble)
 */
@Immutable
data class ScreenCalibrationProfile(
    // 1. Idle / Cutout pill
    val idleOffsetXDp: Float = 0f,
    val idleOffsetYDp: Float = 10f,
    val idleWidthDp: Float = 112f,
    val idleHeightDp: Float = 32f,
    val idleCornerRadiusDp: Float = 20f,

    // 2. Media & Live Activities (Compact)
    val compactOffsetXDp: Float = 0f,
    val compactOffsetYDp: Float = 10f,
    val compactWidthDp: Float = 196f,
    val compactHeightDp: Float = 36f,

    // 3. Notification Alerts (Messages / Calls transient)
    val notifOffsetXDp: Float = 0f,
    val notifOffsetYDp: Float = 10f,
    val notifWidthDp: Float = 276f,
    val notifHeightDp: Float = 46f,

    // 4. System Status / Config (SuperVOOC, Wallet Pay, Unlock, Earbuds, Ringer)
    val systemOffsetXDp: Float = 0f,
    val systemOffsetYDp: Float = 10f,
    val systemWidthDp: Float = 216f,
    val systemHeightDp: Float = 38f,

    // 5. Expanded Panel (Media / Quick Panel / Calendar / Expanded Alerts)
    val expandedOffsetXDp: Float = 0f,
    val expandedOffsetYDp: Float = 10f,
    val expandedWidthDp: Float = 334f,
    val expandedHeightDp: Float = 186f,
    val expandedCornerRadiusDp: Float = 32f,

    // 6. Split Island secondary detached bubble
    val splitBubbleOnLeft: Boolean = false,
    val splitBubbleSizeDp: Float = 34f,
    val splitBubbleGapDp: Float = 8f
)

/**
 * Geometry & Fluid Motion calibration for OPPO A6 Pro 5G (1080x2372, 480dpi / 360dp wide).
 * Supports fully independent Home Screen and Lock Screen geometry across all 6 Island types.
 */
@Immutable
data class IslandCalibration(
    val home: ScreenCalibrationProfile = ScreenCalibrationProfile(),
    val lock: ScreenCalibrationProfile = ScreenCalibrationProfile(),

    // Smooth critically-damped fluid defaults (zero awkward bounce overshoot)
    val springDamping: Float = 0.96f,
    val springStiffness: Float = 460f,

    val cutoutDetected: Boolean = false,
    val cutoutWidthPx: Int = 0,
    val cutoutHeightPx: Int = 0,
    val cutoutTopPx: Int = 0
) {
    fun active(isLocked: Boolean): ScreenCalibrationProfile = if (isLocked) lock else home
}

val DefaultFloatingWindowPackages: Set<String> = setOf(
    "com.google.android.apps.messaging",
    "com.android.mms",
    "com.facebook.orca",
    "com.instagram.android",
    "com.ss.android.ugc.trill",
    "com.zhiliaoapp.musically"
)

/**
 * Curated default list of important personal/communication/work/VN daily apps
 * allowed to appear on Dynamic Island when Allowlist Mode is active (v4.1.0).
 * Note: Incoming Calls, Maps Navigation, Downloads, Wallet NFC & Media run on dedicated pipelines.
 */
val DefaultAllowedNotificationPackages: Set<String> = setOf(
    // Messaging & Social Direct Messages
    "com.zing.zalo",
    "com.facebook.orca",
    "com.google.android.apps.messaging",
    "com.android.mms",
    "org.telegram.messenger",
    "org.thunderdog.challegram",
    "com.whatsapp",
    "com.discord",
    "com.viber.voip",
    "com.instagram.android",
    "jp.naver.line.android",
    "com.instagram.barcelona",
    // Email, Study & Productivity
    "com.google.android.gm",
    "com.microsoft.office.outlook",
    "com.microsoft.teams",
    "com.Slack",
    "com.google.android.calendar",
    "com.coloros.calendar",
    // Delivery, Ride-hailing & Banking Alerts (VN)
    "com.grabtaxi.passenger",
    "xyz.be.customer",
    "com.gsm.customer",
    "com.shopee.vn",
    "com.mservice.momotransfer",
    "com.vng.zalopay",
    "com.vietinbank.ipay",
    "vn.com.techcombank.bb.app",
    "com.VCB",
    "com.mbmobile",
    "com.vnpay.bidv"
)

const val IDLE_BORDER_OFF: Int = -1
const val IDLE_BORDER_RAINBOW: Int = 9

@Immutable
data class IslandPreferences(
    val masterEnabled: Boolean = true,
    val overlayHostMode: OverlayHostMode = OverlayHostMode.BANKING_SAFE,
    val bankingAutoResumeMinutes: Int = 0,
    val appLanguage: AppLanguage = AppLanguage.EN_US,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val appColorPack: AppColorPack = AppColorPack.CATPPUCCIN,
    val appFontPreset: AppFontPreset = AppFontPreset.IBM_PLEX_SANS,
    val powerMode: PowerMode = PowerMode.ECO,
    val expandedAutoCollapseSec: Int = 10,
    val alwaysOnPill: Boolean = false,
    val showNetworkSpeedOnIdlePill: Boolean = false,
    val idlePillInfoMode: IdlePillInfoMode = IdlePillInfoMode.NET_AND_BATTERY,
    val quickControlSlots: List<QuickControlAction> = DefaultQuickControlSlots,
    val chargeLimitAlertPct: Int = 0,
    val weatherEnabled: Boolean = true,
    val weatherUseDeviceLocation: Boolean = true,
    val weatherCityName: String = "Ho Chi Minh City",
    val weatherCityLat: Float = 10.8231f,
    val weatherCityLon: Float = 106.6297f,
    val pomodoroFocusMin: Int = 25,
    val pomodoroBreakMin: Int = 5,
    val pomodoroFocusMuteEnabled: Boolean = true,
    val dailyFocusSessions: Int = 0,
    val dailyFocusMinutes: Int = 0,
    val dailyFocusDateIso: String = "",
    val quickStudyPinText: String = "",
    val quickStudyPinEnabled: Boolean = false,
    val customCalendarEvents: List<CustomCalendarEvent> = emptyList(),
    val customAlarms: List<IslandAlarm> = emptyList(),
    val defaultWriteCalendarId: Long = -1L,
    val alarmSaveToSystemClock: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val adaptiveGlowEnabled: Boolean = true,
    val idleBorderColorMode: Int = 0,
    val idleBorderWidthDp: Float = 0.9f,
    val idleBorderBrightness: Float = 0.45f,
    val idleBorderRainbowAnimated: Boolean = false,
    val ambientAlbumGlowEnabled: Boolean = true,
    val ambientGlowIntensity: Float = 1.0f,
    val marqueeSpeedDp: Float = 34f,
    val lyricsTwoLineMode: Boolean = false,
    val superVoocEffectEnabled: Boolean = true,
    val unlockEffectEnabled: Boolean = true,
    val walletEffectEnabled: Boolean = true,
    val privacyIndicatorsEnabled: Boolean = true,
    val ghostModeEnabled: Boolean = false,
    val iosGestureMode: Boolean = false,
    val hideInLandscape: Boolean = true,
    val maskSensitiveOnLockscreen: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val notificationDurationMs: Int = 1000,
    val notificationAllowlistOnly: Boolean = true,
    val allowedNotificationPackages: Set<String> = DefaultAllowedNotificationPackages,
    val floatingWindowNotificationsEnabled: Boolean = true,
    val floatingWindowPackages: Set<String> = DefaultFloatingWindowPackages,
    val callsEnabled: Boolean = true,
    val liveActivitiesEnabled: Boolean = true,
    val vnLiveActivitiesEnabled: Boolean = true,
    val smartOtpCopyEnabled: Boolean = false,
    val bankingAutomationEnabled: Boolean = false,
    val bankingAutomationToken: String = "",
    val splitIslandEnabled: Boolean = true,
    val suppressNativeHeadsUp: Boolean = false,
    val originalHeadsUpValue: Int = 1,
    val hasSnapshotHeadsUp: Boolean = false,
    val hiddenInAppPackages: Set<String> = emptySet(),
    val mutedNotificationPackages: Set<String> = emptySet(),
    val sensitiveNotificationPackages: Set<String> = emptySet(),
    val quickLaunchPackages: List<String> = emptyList(),
    val torchStrengthLevel: Int = 1,
    val calibration: IslandCalibration = IslandCalibration()
)

@Stable
data class IslandUiState(
    val displayMode: IslandDisplayMode = IslandDisplayMode.HIDDEN,
    val primaryItem: IslandItem? = null,
    val secondaryItem: IslandItem? = null,
    val isExpanded: Boolean = false,
    val isPinnedExpanded: Boolean = false,
    val isReplyInputFocused: Boolean = false,
    val isLyricsEnabled: Boolean = false,
    val isQueueOpen: Boolean = false,
    val isSleepTimerMenuOpen: Boolean = false,
    val lyricsState: LyricsUiState = LyricsUiState.Idle,
    val lyricsOffsetMs: Long = 0L,
    val sleepTimerMode: SleepTimerMode = SleepTimerMode.OFF,
    val sleepTimerRemainingMs: Long = 0L,
    val availableMediaSessions: List<MediaSessionSummary> = emptyList(),
    val panelTransitionDir: Int = 0,
    val isLocked: Boolean = false,
    val isScreenOff: Boolean = false,
    val isLandscape: Boolean = false,
    val hasActiveMedia: Boolean = false,
    val hasActiveCall: Boolean = false,
    val foregroundPackage: String? = null,
    val isTorchOn: Boolean = false,
    val torchLevel: Int = 1,
    val torchMaxLevel: Int = 1,
    val isCameraInUse: Boolean = false,
    val isMicInUse: Boolean = false,
    val connectedEarbuds: ConnectedEarbudsInfo? = null,
    val weatherSnapshot: WeatherSnapshot? = null,
    val todayCalendarEvents: List<CalendarEventEntry> = emptyList(),
    val weekCalendarDays: List<CalendarDayAgenda> = emptyList(),
    val nextWeekCalendarDays: List<CalendarDayAgenda> = emptyList(),
    val calendarWeekMode: Boolean = false,
    val calendarWeekOffset: Int = 0,
    val isFocusMuteActive: Boolean = false,
    val focusMutedNotifCount: Int = 0,
    val hasCalendarPermission: Boolean = false,
    val nextSystemAlarmTriggerMs: Long? = null,
    val batteryPct: Int = 100,
    val isCharging: Boolean = false,
    val isBankingPaused: Boolean = false,
    val bankingResumeRemainingSec: Int = 0,
    val lyricsCacheCount: Int = 0,
    val lyricsCacheBytes: Long = 0L,
    val activeOverlayHost: OverlayHostMode? = null,
    val accessibilityConnected: Boolean = false,
    val serviceConnected: Boolean = false,
    val notificationServiceConnected: Boolean = false,
    val preferences: IslandPreferences = IslandPreferences()
)
