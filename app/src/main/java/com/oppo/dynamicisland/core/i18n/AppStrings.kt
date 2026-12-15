package com.oppo.dynamicisland.core.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.PowerMode

/**
 * Interface-based localization table (0 constructor args -> immune to JVM/DEX 255-register limit
 * and zero synthetic data-class overhead!).
 */
interface IslandStrings {
    // App & Tabs
    val appTitle: String
    val tabHome: String
    val tabFeatures: String
    val tabAppearance: String
    val tabSystem: String
    val topBarHome: String
    val topBarFeatures: String
    val topBarAppearance: String
    val topBarSystem: String

    // Power Modes
    val powerEco: String
    val powerBalanced: String
    val powerSmooth: String
    val powerEcoDesc: String
    val powerBalancedDesc: String
    val powerSmoothDesc: String

    // Home Tab
    val islandActive: String
    val islandDisabled: String
    val islandPausedBanking: String
    val modeBadgeBankingSafe: String
    val modeBadgeFullMode: String
    val modeBadgePaused: String
    val pauseForBankingBtn: String
    val resumeFromBankingBtn: String
    val bankingCheckBanner: String
    val heroSubtitle: String
    val missingPermsBanner: (Int) -> String
    val quickLiveActivities: String
    val timer1m: String
    val timer5m: String
    val timer15m: String
    val stopwatch: String
    val quickPanel: String
    val stopTimer: String
    val testStudio: String
    val demoSplit: String
    val demoMaps: String
    val demoDownload: String
    val demoMessage: String
    val demoCall: String
    val demoMedia: String
    val demoSuperVooc: String
    val demoUnlock: String
    val demoEarbuds: String
    val demoSilent: String
    val demoWallet: String
    val demoSending: String

    // Modules Tab
    val secBatteryPerf: String
    val secNotifCalls: String
    val notifReplyTitle: String
    val notifReplyDesc: String
    val floatingNotifTitle: String
    val floatingNotifDesc: String
    val floatingAppsTitle: String
    val floatingAppsDesc: String
    val appsCountSuffix: String
    val callsP0Title: String
    val callsP0Desc: String
    val maskLockscreenTitle: String
    val maskLockscreenDesc: String
    val appRulesTitle: String
    val appRulesDesc: String
    val secLiveMulti: String
    val liveActivitiesTitle: String
    val liveActivitiesDesc: String
    val splitIslandTitle: String
    val splitIslandDesc: String
    val quickAppsTitle: String
    val quickAppsDesc: String
    val secVisualEffects: String
    val adaptiveGlowTitle: String
    val adaptiveGlowDesc: String
    val ambientGlowTitle: String
    val ambientGlowDesc: String
    val superVoocTitle: String
    val superVoocDesc: String
    val unlockEffectTitle: String
    val unlockEffectDesc: String
    val walletEffectTitle: String
    val walletEffectDesc: String
    val privacyDotsTitle: String
    val privacyDotsDesc: String
    val ghostModeTitle: String
    val ghostModeDesc: String
    val alwaysOnPillTitle: String
    val alwaysOnPillDesc: String
    val netSpeedIdleTitle: String
    val netSpeedIdleDesc: String
    val secGesturesContext: String
    val iosGestureTitle: String
    val iosGestureOnDesc: String
    val iosGestureOffDesc: String
    val hideLandscapeTitle: String
    val hideLandscapeDesc: String
    val autoCollapseTitle: String
    val autoCollapseDesc: String
    val autoCollapseOff: String

    // Appearance Tab
    val btnCollapse: String
    val btnTestExpand: String
    val btnTestNotif: String
    val btnTestMedia: String
    val btnShowIdle: String
    val btnHideIdle: String
    val subTabMotion: String
    val cutoutDetectedLabel: (Int, Int) -> String
    val cutoutDefaultLabel: String
    val homeScreen: String
    val lockScreen: String
    val showPillWhileCalibrating: String
    val offsetX: String
    val offsetY: String
    val baseWidth: String
    val baseHeight: String
    val baseCornerRadius: String
    val lockscreenCalDesc: String
    val copyAllFromHome: String
    val copyFromIdle: String
    val secIdlePill: String
    val secCompactState: String
    val compactWidth: String
    val compactHeight: String
    val secTransientState: String
    val transientWidth: String
    val transientHeight: String
    val secSystemConfigState: String
    val systemConfigDesc: String
    val systemConfigWidth: String
    val systemConfigHeight: String
    val secExpandedState: String
    val expandedWidth: String
    val expandedHeight: String
    val expandedCornerRadius: String
    val secSplitBubble: String
    val splitBubblePosition: String
    val btnTestSplit: String
    val bubbleLeft: String
    val bubbleRight: String
    val bubbleLeftShort: String
    val bubbleRightShort: String
    val bubbleSize: String
    val bubbleGap: String
    val secSpringPresets: String
    val presetFluidSilk: String
    val presetSnappy: String
    val presetGentleElastic: String
    val springDampingLabel: String
    val springStiffnessLabel: String
    val resetAllCalibration: String

    // System Tab
    val secLanguage: String
    val languageDesc: String
    val secBankingMode: String
    val hostModeBankingSafe: String
    val hostModeFullAccess: String
    val hostModeBankingSafeDesc: String
    val hostModeFullAccessDesc: String
    val permOverlayTitle: String
    val permOverlayDesc: String
    val bankingCheckAccTitle: String
    val bankingCheckAccSafe: String
    val bankingCheckAccWarn: String
    val bankingCheckDevTitle: String
    val bankingCheckDevSafe: String
    val bankingCheckDevWarn: String
    val badgeSafe: String
    val badgeTurnOff: String
    val qsTileTipTitle: String
    val qsTileTipDesc: String
    val qsTilePausedBanking: String
    val qsTileOff: String
    val qsTileBankingSafe: String
    val qsTileFullMode: String
    val qsTileTapToEnable: String
    val bankingPauseShort: String
    val secPermissions: String
    val permRestrictedTitle: String
    val permRestrictedDesc: String
    val permAccessibilityTitle: String
    val permAccessibilityDesc: String
    val permNotifTitle: String
    val permNotifDesc: String
    val permBatteryTitle: String
    val permBatteryDesc: String
    val permBluetoothTitle: String
    val permBluetoothDesc: String
    val permBrightnessTitle: String
    val permBrightnessDesc: String
    val permCalendarTitle: String
    val permCalendarDesc: String
    val badgeDone: String
    val badgeOpen: String
    val secColorOsAdb: String
    val suppressHeadsUpTitle: String
    val headsUpStatusAdbGranted: (Int) -> String
    val headsUpStatusNeedAdb: (Int) -> String
    val fpSoundTitle: String
    val fpSoundDisabledDesc: String
    val fpSoundEnabledDesc: String
    val adbCommandsRow: String
    val adbGrantLabel: String
    val adbRestoreLabel: String
    val secSafetyUninstall: String
    val btnRestoreDefaults: String
    val btnSafeUninstall: String
    val uninstallDialogTitle: String
    val uninstallDialogBody: String
    val uninstallConfirm: String
    val cancel: String
    val done: String
    val close: String
    val defaultBtn: String

    // Dialogs
    val appRulesDialogTitle: String
    val appRulesDialogDesc: String
    val searchAppsHint: String
    val colApp: String
    val colHide: String
    val colMute: String
    val colSensitive: String
    val quickAppsDialogTitle: (Int) -> String
    val quickAppsDialogDesc: String
    val quickAppsSearchHint: String
    val floatingDialogTitle: String
    val floatingDialogDesc: String
    val floatingSearchHint: String
    val installedAppsCount: (Int) -> String
    val colFloating: String

    // Overlay & Live Content
    val pageMedia: String
    val pageCall: String
    val pageControls: String
    val pageApps: String
    val pageCalendar: String
    val editApps: String
    val torchOn: String
    val torchOff: String
    val torchBrightness: String
    val torchStepOff: String
    val screenshot: String
    val calculatorShort: String
    val timer5mShort: String
    val lockScreenBtn: String
    val grantShort: String
    val noQuickAppsTitle: String
    val noQuickAppsDesc: String
    val nowPlaying: String
    val openQuickPanelCd: String
    val islandSettingsCd: String
    val prevTrackCd: String
    val playPauseCd: String
    val nextTrackCd: String
    val shuffleCd: String
    val loopCd: String
    val muteVolumeCd: String
    val lyricsCd: String
    val lyricsLoading: String
    val lyricsNotFound: String
    val lyricsNetworkError: String
    val queueCd: String
    val queueDefaultTitle: String
    val queueEmpty: String
    val earbudsPaired: String
    val earbudsConnected: String
    val earbudsDisconnected: String
    val incomingCall: String
    val ongoingCall: String
    val tapToReturnCall: String
    val returnToCall: String
    val answerCall: String
    val declineCall: String
    val endCall: String
    val muteMic: String
    val unmuteMic: String
    val sensitiveNotifShort: String
    val sensitiveNotifLockedBody: String
    val sensitiveNotifAppLockBody: String
    val quickReply: String
    val markRead: String
    val replyInputHint: String
    val replyPresets: List<String>
    val openFloatingCd: String
    val openAppCd: String
    val timerRunning: String
    val timerPaused: String
    val pause: String
    val resume: String
    val stop: String
    val timerCountdown: String
    val timerTimeUp: String
    val timerStopwatch: String
    val timerRecorder: String
    val openGoogleMaps: String
    val navigating: String
    val downloadingFrom: (String) -> String
    val sendingFrom: (String) -> String
    val superVoocTitleShort: String
    val fastCharging: String
    val charging: String
    val approxWatts: (Int) -> String
    val batterySiC: String
    val ringerRing: String
    val ringerVibrate: String
    val ringerSilent: String
    val ringerOn: String
    val ringerMuted: String
    val walletReady: String
    val walletPaid: String
    val openWallet: String
    val offline: String
    val networkLabel: String
    val calendarTodayEmpty: String
    val calendarWeekEmpty: String
    val calendarDayTab: String
    val calendarWeekTab: String
    val calendarTodayBadge: String
    val calendarDayFree: String
    val calendarAllDay: String
    val calendarGrantTitle: String
    val calendarGrantDesc: String
    val calendarGrantBtn: String
    val calendarOpenApp: String
    val cameraActive: String
    val micActive: String
    val camAndMicActive: String

    // Toasts & System messages
    val toastCannotOpenApp: (String) -> String
    val toastNoMusicApp: String
    val toastAppNotInstalled: (String) -> String
    val toastDemoReplySent: (String) -> String
    val toastReplySent: (String) -> String
    val toastReplyUnsupported: String
    val toastBrightnessPerm: String
    val toastCopiedAdb: String
    val toastHeadsUpOff: String
    val toastHeadsUpOn: String
    val toastNeedAdb: String
    val restoreNoAdbMsg: String
    val restoreSuccessMsg: (Int) -> String
    val restoreMismatchMsg: (Int) -> String
    val restoreErrorMsg: (String) -> String
    val keepAliveChannelName: String
    val keepAliveChannelDesc: String
    val keepAliveNotifTitle: String
    val keepAliveNotifBody: String

    // v4.1.0 Theme, Weather, Allowlist Notifications, Auto-Brightness & Music Studio
    val themeDark: String
    val themeLight: String
    val themeSystem: String
    val themeModeDesc: String
    val notifAllowlistTitle: String
    val notifAllowlistOnDesc: String
    val notifAllowlistOffDesc: String
    val allowedNotifAppsTitle: String
    val allowedNotifAppsDesc: String
    val allowedNotifDialogTitle: String
    val allowedNotifDialogDesc: String
    val colAllowNotif: String
    val weatherToggleTitle: String
    val weatherToggleDesc: String
    val weatherLocationTitle: String
    val weatherLocationAutoDesc: (String) -> String
    val weatherLocationCityDesc: (String) -> String
    val weatherDialogTitle: String
    val weatherDialogDesc: String
    val weatherUseLocTitle: String
    val weatherUseLocGranted: String
    val weatherUseLocNeedPerm: String
    val weatherSearchHint: String
    val weatherSearchBtn: String
    val weatherCurrentCityLabel: (String) -> String
    val permLocationTitle: String
    val permLocationDesc: String
    val autoBrightnessCd: String
    val brightnessAutoShort: String
    val likeTrackCd: String
    val sleepTimerCd: String
    val sleepOff: String
    val sleepEndTrack: String
    val secMusicStudioVisuals: String
    val ambientGlowIntensityLabel: String
    val marqueeSpeedLabel: String
    val lyricsTwoLineTitle: String
    val lyricsTwoLineDesc: String

    // v4.2.0 Color Packs (9 Semantic Zones), IBM Plex Sans, Pomodoro + Focus Mute, Calendar Next-Week & Study Pin
    val secColorPackFont: String
    val colorPackCatppuccin: String
    val colorPackCatppuccinSub: String
    val colorPackPastelOcean: String
    val colorPackPastelOceanSub: String
    val colorPackDesc: String
    val fontIbmPlex: String
    val fontBeVietnamPro: String
    val fontSystemDefault: String
    val fontPresetDesc: String
    val studyFocusSection: String
    val pomodoroSectionLabel: String
    val pomodoroFocusMuteChip: String
    val pomodoroCustomTitle: String
    val pomodoroFocusMinLabel: String
    val pomodoroBreakMinLabel: String
    val pomodoroStartBtn: String
    val pomodoroShort: String
    val pomodoroFocusTitle: (Int) -> String
    val pomodoroBreakTitle: (Int) -> String
    val pomodoroSkipToBreak: String
    val pomodoroSkipToFocus: String
    val pomodoroFocusMuteOn: String
    val pomodoroFocusMuteOff: String
    val pomodoroMutedBadge: (Int) -> String
    val studyPinCardTitle: String
    val studyPinHint: String
    val studyPinSave: String
    val studyPinClear: String
    val studyPinDoneCd: String
    val studyPinAddCd: String
    val calendarNextWeekHeader: String
    val calendarNextWeekEmpty: String
    val calendarOngoingNow: String
    val calendarInMins: (Int) -> String
    val calendarInHoursMins: (Int, Int) -> String

    // v4.3.0: 6 Color Packs, Banking Auto-Resume, 4 Quick Controls, JSON Backup, Idle Modes, Charge Alert, Daily Focus & Onboarding
    val colorPackRosePine: String
    val colorPackRosePineSub: String
    val colorPackNord: String
    val colorPackNordSub: String
    val colorPackMatcha: String
    val colorPackMatchaSub: String
    val colorPackGraphite: String
    val colorPackGraphiteSub: String
    val bankingAutoResumeTitle: String
    val bankingAutoResumeManual: String
    val bankingAutoResumeDesc: String
    val resumeFromBankingCountdown: (String) -> String
    val btnExportJson: String
    val btnImportJson: String
    val btnReopenOnboarding: String
    val toastBackupExportSuccess: String
    val toastBackupExportFail: String
    val toastBackupImportSuccess: String
    val toastBackupImportFail: String
    val chargeLimitAlertTitle: String
    val chargeLimitAlertDesc: String
    val toastChargeLimitReached: (Int) -> String
    val lyricsCacheTitle: String
    val lyricsCacheDesc: (Int, Long) -> String
    val toastLyricsCacheCleared: (Int) -> String
    val toastLyricCopied: String
    val toastSleepTimer30m: String
    val toastSleepTimerOff: String
    val sleepTileShort: String
    val quickControlsCustomizeTitle: String
    val quickControlsCustomizeDesc: String
    val quickControlsDialogTitle: (Int) -> String
    val quickControlsDialogDesc: String
    val quickControlFullModeTag: String
    val quickControlTorchDesc: String
    val quickControlPomodoroDesc: String
    val quickControlTimer5mDesc: String
    val quickControlCalcDesc: String
    val quickControlBankDesc: String
    val quickControlSleepDesc: String
    val quickControlShotDesc: String
    val quickControlLockDesc: String
    val idleModeNet: String
    val idleModeWeather: String
    val idleModeClock: String
    val dailyFocusShort: (Int, Int) -> String
    val dailyFocusBadge: (Int, Int) -> String
    val onboardingTitle: String
    val onboardingStepOf: (Int, Int) -> String
    val onboardingSkip: String
    val onboardingStep1Title: String
    val onboardingStep2Title: String
    val onboardingStep2Desc: String
    val onboardingStep3Title: String
    val onboardingStep3Desc: String
    val onboardingTryLiveBtn: String
    val onboardingBack: String
    val onboardingNext: String
    val onboardingFinish: String
    val permUsageNfcTitle: String
    val permUsageNfcDesc: String
    val walletNfcReadyTitle: String
    val walletTransitTitle: String
    val walletNfcDone: String
    val walletNfcVerified: String
    val calendarAddEventCd: String
    val calendarAddDialogTitle: String
    val calendarEditDialogTitle: String
    val calendarAddDialogSub: String
    val calendarFieldTitleLabel: String
    val calendarFieldTitleHint: String
    val calendarFieldLocationLabel: String
    val calendarFieldLocationHint: String
    val calendarFieldDateLabel: String
    val calendarDateToday: String
    val calendarDateTomorrow: String
    val calendarDatePick: String
    val calendarFieldTimeLabel: String
    val calendarTimeStartLabel: String
    val calendarTimeEndLabel: String
    val calendarFieldDurationLabel: String
    val calendarDurationShort: (Int) -> String
    val calendarFieldRepeatLabel: String
    val calendarRepeatOnce: String
    val calendarRepeatWeekly: String
    val calendarRepeatDaily: String
    val calendarFieldColorLabel: String
    val calendarSaveBtn: String
    val calendarDeleteBtn: String
    val calendarSavedListTitle: (Int) -> String
    val calendarDeleteCustomCd: String
    val toastCustomEventSaved: (String) -> String
    val toastCustomEventDeleted: String
    val closePlayerCd: String
    val quickStudyPinToggleTitle: String
    val quickStudyPinToggleDesc: String
    val alarmShort: String
    val quickControlAlarmDesc: String
    val alarmManagerTitle: String
    val alarmManagerSub: String
    val alarmAddBtn: String
    val alarmTestRingBtn: String
    val alarmLabelField: String
    val alarmLabelHint: String
    val alarmDefaultLabel: String
    val alarmDemoLabel: String
    val alarmRepeatOnce: String
    val alarmRepeatWeekdays: String
    val alarmRepeatEveryday: String
    val alarmWeekdayShorts: List<String>
    val alarmRingtoneLabel: String
    val alarmRingtoneDefault: String
    val alarmChooseRingtone: String
    val alarmVibrateLabel: String
    val alarmSaveBtn: String
    val alarmSnooze5m: String
    val alarmDismissAction: String
    val alarmSwipeToDismiss: String
    val alarmFeatureDesc: String
    val alarmActiveCountBadge: (Int) -> String
    val toastAlarmSaved: (String) -> String
    val toastAlarmDeleted: String
    val toastAlarmDismissed: String
    val toastAlarmSnoozed: (Int) -> String
    val btnCopyDiagLog: String
    val toastDiagLogCopied: (Int) -> String
    // Gate 2 (v4.5.0): Google Calendar Sync & Dual-Engine Alarm
    val calendarSyncTargetLabel: String
    val calendarSyncGoogleBadge: String
    val calendarSyncLocalBadge: String
    val calendarWritePermBanner: String
    val calendarGrantWriteBtn: String
    val calendarFallbackInsertBtn: String
    val calendarReminderLabel: String
    val calendarReminderOff: String
    val calendarReminderMins: (Int) -> String
    val calendarRecurringWarn: String
    val calendarMigrateBanner: (Int) -> String
    val calendarMigrateBtn: String
    val toastCalendarSynced: (String) -> String
    val toastCalendarUpdated: (String) -> String
    val toastCalendarDeleted: String
    val toastCalendarSyncFail: String
    val toastCalendarMigrated: (Int) -> String
    val alarmTargetSystem: String
    val alarmTargetIsland: String
    val alarmTargetSystemHint: String
    val alarmTargetIslandHint: String
    val alarmOpenNativeClockBtn: String
    val toastSystemAlarmSent: (String) -> String
    val toastSystemAlarmFail: String
    val queueUnsupportedHint: String
    // Gate 3 (v4.6.0): VN Live Activities, Smart OTP & Banking Auto-Pause Routines
    val vnLiveActivitiesTitle: String
    val vnLiveActivitiesDesc: String
    val smartOtpTitle: String
    val smartOtpDesc: String
    val otpCopyBtn: (String) -> String
    val toastOtpCopied: String
    val bankingAutoTitle: String
    val bankingAutoDesc: String
    val bankingAutoTokenLabel: String
    val bankingAutoCopySetupBtn: String
    val toastBankingAutoCopied: String

    fun powerModeLabel(mode: PowerMode): String = when (mode) {
        PowerMode.ECO -> powerEco
        PowerMode.BALANCED -> powerBalanced
        PowerMode.SMOOTH -> powerSmooth
    }
}

object EnUsStrings : IslandStrings {
    override val appTitle = "Dynamic Island"
    override val tabHome = "Home"
    override val tabFeatures = "Features"
    override val tabAppearance = "Style"
    override val tabSystem = "System"
    override val topBarHome = "Dynamic Island"
    override val topBarFeatures = "Features"
    override val topBarAppearance = "Style & Physics"
    override val topBarSystem = "System & Setup"

    override val powerEco = "Eco Battery"
    override val powerBalanced = "Balanced"
    override val powerSmooth = "Smooth 120Hz"
    override val powerEcoDesc = "Recommended: Low-FPS visualizer (~5.5fps), 3s network sampling, deep Recomposer sleep on screen off & zero idle touch wakeups."
    override val powerBalancedDesc = "Balanced: ~10.5fps visualizer, 2s network sampling, full sleep when screen is off."
    override val powerSmoothDesc = "Max smoothness: ~18fps visualizer, 1.2s network sampling (still >6x lighter than v1.x)."

    override val islandActive = "Dynamic Island is Active"
    override val islandDisabled = "Dynamic Island is Paused"
    override val islandPausedBanking = "Paused for Banking"
    override val modeBadgeBankingSafe = "Banking-Safe"
    override val modeBadgeFullMode = "Full Lockscreen"
    override val modeBadgePaused = "Banking Pause"
    override val pauseForBankingBtn = "Pause Overlay for Banking (VCB / TCB / VietinBank)"
    override val resumeFromBankingBtn = "Paused (Zero Overlay) — Tap to Resume Island"
    override val bankingCheckBanner = "Banking check: Accessibility or Developer Mode is still ON — Tap to disable"
    override val heroSubtitle = "OPPO A6 Pro 5G • Ultra Battery Saver"
    override val missingPermsBanner: (Int) -> String = { n -> "$n core permission(s) missing — Tap to finish setup" }
    override val quickLiveActivities = "Quick Live Activities"
    override val timer1m = "1 min"
    override val timer5m = "5 min"
    override val timer15m = "15 min"
    override val stopwatch = "Stopwatch"
    override val quickPanel = "Quick Panel"
    override val stopTimer = "Stop"
    override val testStudio = "Interactive Test Studio"
    override val demoSplit = "Split Dual"
    override val demoMaps = "Maps Turn"
    override val demoDownload = "Download %"
    override val demoMessage = "Message"
    override val demoCall = "Call / Meet"
    override val demoMedia = "Demo Music"
    override val demoSuperVooc = "SuperVOOC"
    override val demoUnlock = "Unlock"
    override val demoEarbuds = "Earbuds"
    override val demoSilent = "Silent"
    override val demoWallet = "Wallet Pay"
    override val demoSending = "Sending"

    override val secBatteryPerf = "Battery & Performance"
    override val secNotifCalls = "Notifications & Calls"
    override val notifReplyTitle = "Smart Notifications & Quick Reply"
    override val notifReplyDesc = "Show alerts with inline quick reply (silent channels automatically ignored)"
    override val floatingNotifTitle = "Open Alerts in Floating Window"
    override val floatingNotifDesc = "Launch Messages, Messenger, Instagram, TikTok... in ColorOS Floating Window on tap"
    override val floatingAppsTitle = "Floating Window Apps"
    override val floatingAppsDesc = "Choose which apps open as floating windows"
    override val appsCountSuffix = "apps"
    override val callsP0Title = "Calls & Meetings (Phone / Meet / Zalo)"
    override val callsP0Desc = "Interactive call controls, tap to return to call, and seamless Quick Panel switching"
    override val maskLockscreenTitle = "Hide Sensitive Content on Lock Screen"
    override val maskLockscreenDesc = "Mask message previews until unlocked with fingerprint"
    override val appRulesTitle = "Per-App Rules (Hide / Mute / App Lock)"
    override val appRulesDesc = "Hide Island in games, mute noisy apps, or always mask App-Locked sensitive alerts"
    override val secLiveMulti = "Live Activities & Multitasking"
    override val liveActivitiesTitle = "Live Activities"
    override val liveActivitiesDesc = "Timer, Stopwatch, Recorder, Google Maps & Download/Upload progress"
    override val splitIslandTitle = "Split Island Multitasking (Metaball)"
    override val splitIslandDesc = "Swipe any active Island into a floating bubble to return center to Idle"
    override val quickAppsTitle = "Quick Launch Apps"
    override val quickAppsDesc = "Swipe right in Quick Panel to launch up to 8 favorite apps"
    override val secVisualEffects = "Visual Effects & Privacy"
    override val adaptiveGlowTitle = "Adaptive Border Glow"
    override val adaptiveGlowDesc = "Subtle border tint matching album art & app accent"
    override val ambientGlowTitle = "Ambient Panel Glow (0% Extra Battery)"
    override val ambientGlowDesc = "Soft static GPU pastel aura across Media & Expanded Panels"
    override val superVoocTitle = "OPPO SuperVOOC Charging Effect"
    override val superVoocDesc = "Emerald bolt & live wattage ring when fast charging"
    override val unlockEffectTitle = "Screen Unlock Animation"
    override val unlockEffectDesc = "Compact lock-to-open morph around the camera cutout"
    override val walletEffectTitle = "Google Wallet Tap-to-Pay Effect"
    override val walletEffectDesc = "Contactless NFC payment pulse & receipt badge for Wallet cards"
    override val privacyDotsTitle = "Camera & Mic Privacy Glow Dots"
    override val privacyDotsDesc = "Show glowing green (Camera) & orange (Mic) indicator dots in real time"
    override val ghostModeTitle = "Ghost Mode (Hide in Screenshots & Recording)"
    override val ghostModeDesc = "Exclude Dynamic Island from screenshots, screen recordings & screen sharing"
    override val alwaysOnPillTitle = "Always-On Idle Pill"
    override val alwaysOnPillDesc = "Keep a sleek black pill around the camera (AMOLED anti-burn-in)"
    override val netSpeedIdleTitle = "Network Speed & Battery on Idle Pill"
    override val netSpeedIdleDesc = "Show live Wi-Fi/5G speed & battery % around the camera cutout"
    override val secGesturesContext = "Gestures & Context"
    override val iosGestureTitle = "iOS Gesture Style"
    override val iosGestureOnDesc = "On: Tap opens app (Idle opens Dynamic Island) • Hold expands panel"
    override val iosGestureOffDesc = "Off: Tap expands panel • Hold opens app (Idle opens Dynamic Island)"
    override val hideLandscapeTitle = "Auto-Hide in Landscape Games / Video"
    override val hideLandscapeDesc = "Touch-through hidden mode in landscape (incoming calls still alert)"
    override val autoCollapseTitle = "Auto-Collapse Expanded Panel"
    override val autoCollapseDesc = "Automatically closes open panels after inactivity (default 10s; stays open while Live Lyrics is active)."
    override val autoCollapseOff = "Off"

    override val btnCollapse = "Collapse"
    override val btnTestExpand = "Test"
    override val btnTestNotif = "Test"
    override val btnTestMedia = "Test"
    override val btnShowIdle = "Show"
    override val btnHideIdle = "Hide"
    override val subTabMotion = "Motion"
    override val cutoutDetectedLabel: (Int, Int) -> String = { w, h -> "Detected Punch-Hole Cutout: ${w}×${h} px" }
    override val cutoutDefaultLabel = "Base cutout coordinates centered around front camera"
    override val homeScreen = "Home"
    override val lockScreen = "Lock"
    override val showPillWhileCalibrating = "Keep Idle Pill visible while calibrating"
    override val offsetX = "Horizontal Offset (X)"
    override val offsetY = "Top Margin (Offset Y)"
    override val baseWidth = "Idle Width"
    override val baseHeight = "Idle Height"
    override val baseCornerRadius = "Idle Corner Radius"
    override val lockscreenCalDesc = "Independent geometry for all 6 Island types while locked (matches ColorOS lock screen status bar)."
    override val copyAllFromHome = "Copy All 6 Layouts from Home Screen"
    override val copyFromIdle = "Sync X/Y Position with Idle"
    override val secIdlePill = "1. Idle Pill (Cutout)"
    override val secCompactState = "2. Media & Live Activities"
    override val compactWidth = "Compact Width"
    override val compactHeight = "Compact Height"
    override val secTransientState = "3. Notification Alerts"
    override val transientWidth = "Notification Width"
    override val transientHeight = "Notification Height"
    override val secSystemConfigState = "4. System Events (Charge • Wallet • Unlock)"
    override val systemConfigDesc = "Unified width, height & position for SuperVOOC Charging, Google Wallet Pay, Screen Unlock, Earbuds & Ringer."
    override val systemConfigWidth = "System Alert Width"
    override val systemConfigHeight = "System Alert Height"
    override val secExpandedState = "5. Expanded Panel (Media / Quick / Cal)"
    override val expandedWidth = "Expanded Width"
    override val expandedHeight = "Expanded Height"
    override val expandedCornerRadius = "Expanded Corner Radius"
    override val secSplitBubble = "6. Split Multitasking Bubble"
    override val splitBubblePosition = "Detached Bubble Side"
    override val btnTestSplit = "Test"
    override val bubbleLeft = "Left of Island"
    override val bubbleRight = "Right of Island"
    override val bubbleLeftShort = "Left"
    override val bubbleRightShort = "Right"
    override val bubbleSize = "Bubble Diameter"
    override val bubbleGap = "Gap to Island"
    override val secSpringPresets = "Fluid Motion Presets"
    override val presetFluidSilk = "Fluid Silk"
    override val presetSnappy = "Crisp Snappy"
    override val presetGentleElastic = "Soft Glide"
    override val springDampingLabel = "Damping (higher = silky, zero bounce)"
    override val springStiffnessLabel = "Response Speed (higher = snappier)"
    override val resetAllCalibration = "Reset All to Device Defaults"

    override val secLanguage = "App & Overlay Language"
    override val languageDesc = "Applies immediately to both Settings and the live Dynamic Island overlay."
    override val secBankingMode = "Banking-Safe Overlay Engine (v4.0)"
    override val hostModeBankingSafe = "Banking-Safe"
    override val hostModeFullAccess = "Full (Lockscreen)"
    override val hostModeBankingSafeDesc = "Recommended for VietinBank, Techcombank, Vietcombank & Green SM: runs via Display Over Other Apps with ZERO Accessibility Service. Keeps 100% Music (Lyrics, Queue, Vinyl), Floating Window, Calendar Week & Controls."
    override val hostModeFullAccessDesc = "Full Mode via Accessibility Service: adds Lockscreen Island, Screenshot & Lock buttons, and instant App Blacklist. Note: Banking apps & Green SM may block Accessibility."
    override val permOverlayTitle = "Display Over Other Apps (Banking-Safe)"
    override val permOverlayDesc = "Renders Dynamic Island around camera cutout without Accessibility Service"
    override val bankingCheckAccTitle = "Accessibility Service Status"
    override val bankingCheckAccSafe = "OFF — Safe for VCB, Techcombank, VietinBank & Green SM"
    override val bankingCheckAccWarn = "Currently ON — Tap to turn OFF automatically for Banking-Safe Mode"
    override val bankingCheckDevTitle = "Developer Mode & USB Debugging"
    override val bankingCheckDevSafe = "OFF — Environment clean for banking & Green SM"
    override val bankingCheckDevWarn = "Currently ON — Turn OFF after installing APK so banking apps launch normally"
    override val badgeSafe = "Safe"
    override val badgeTurnOff = "Turn Off"
    override val qsTileTipTitle = "ColorOS Quick Settings Tile (1-Tap Pause)"
    override val qsTileTipDesc = "Edit Control Center and add the 'Dynamic Island' tile to detach overlay completely in 1 tap before opening strict banking apps."
    override val qsTilePausedBanking = "Paused (Bank)"
    override val qsTileOff = "Off"
    override val qsTileBankingSafe = "Banking-Safe"
    override val qsTileFullMode = "Full Mode"
    override val qsTileTapToEnable = "Tap to Enable"
    override val bankingPauseShort = "Pause"
    override val secPermissions = "Permissions & ColorOS Setup"
    override val permRestrictedTitle = "1. Allow Restricted Settings"
    override val permRestrictedDesc = "App Info → top-right 3 dots → Allow restricted settings"
    override val permAccessibilityTitle = "2. Accessibility Overlay Service"
    override val permAccessibilityDesc = "Renders the 120Hz Dynamic Island over status bar & lock screen"
    override val permNotifTitle = "3. Notification & Media Access"
    override val permNotifDesc = "Reads music sessions, messages, calls, maps & Wallet payments"
    override val permBatteryTitle = "4. Unrestricted Battery & Auto-Launch"
    override val permBatteryDesc = "Prevent ColorOS RAM cleaner from stopping Dynamic Island"
    override val permBluetoothTitle = "5. Bluetooth Earbuds Info (Optional)"
    override val permBluetoothDesc = "Shows paired earbuds status & live battery % on Island"
    override val permBrightnessTitle = "6. Quick Brightness Slider (Optional)"
    override val permBrightnessDesc = "Adjust screen brightness directly from Expanded Quick Panel"
    override val permCalendarTitle = "7. Google Calendar Agenda (Optional)"
    override val permCalendarDesc = "Displays today's synced Google Calendar schedule in Expanded Panel"
    override val badgeDone = "Done"
    override val badgeOpen = "Open"
    override val secColorOsAdb = "ColorOS Tweaks & Optional ADB"
    override val suppressHeadsUpTitle = "Suppress Native ColorOS Heads-Up"
    override val headsUpStatusAdbGranted: (Int) -> String = { v -> "heads_up = $v • ADB granted" }
    override val headsUpStatusNeedAdb: (Int) -> String = { v -> "heads_up = $v • Needs 1-time ADB grant" }
    override val fpSoundTitle = "Mute ColorOS Fingerprint Unlock Sound"
    override val fpSoundDisabledDesc = "Fingerprint unlock sound is muted"
    override val fpSoundEnabledDesc = "Tap to mute (ADB) or open Sound Settings"
    override val adbCommandsRow = "ADB Grant & Restore Commands"
    override val adbGrantLabel = "1-time ADB permission command:"
    override val adbRestoreLabel = "Emergency restore command:"
    override val secSafetyUninstall = "Safety & Safe Uninstall"
    override val btnRestoreDefaults = "Restore Original ColorOS Settings"
    override val btnSafeUninstall = "Safe Uninstall (Restore & Remove APK)"
    override val uninstallDialogTitle = "Safe Uninstall?"
    override val uninstallDialogBody = "This restores ColorOS native heads-up notifications (heads_up = 1), disables Dynamic Island, and opens App Info so you can uninstall safely."
    override val uninstallConfirm = "Restore & Open Uninstall"
    override val cancel = "Cancel"
    override val done = "Done"
    override val close = "Close"
    override val defaultBtn = "Default"

    override val appRulesDialogTitle = "Per-App Rules"
    override val appRulesDialogDesc = "Hide Island in app, mute alerts, or mark App-Locked apps as Sensitive"
    override val searchAppsHint = "Search installed apps..."
    override val colApp = "App"
    override val colHide = "Hide"
    override val colMute = "Mute"
    override val colSensitive = "Lock"
    override val quickAppsDialogTitle: (Int) -> String = { count -> "Quick Launch Apps ($count/8)" }
    override val quickAppsDialogDesc = "Swipe right in Quick Panel to open these apps instantly"
    override val quickAppsSearchHint = "Search apps (Spotify, Camera, Messages...)"
    override val floatingDialogTitle = "Floating Window Apps"
    override val floatingDialogDesc = "Open in ColorOS Floating Window when tapping alerts on Island"
    override val floatingSearchHint = "Search Messages, Messenger, Instagram, TikTok..."
    override val installedAppsCount: (Int) -> String = { count -> "Installed apps ($count)" }
    override val colFloating = "Floating"

    override val pageMedia = "Music"
    override val pageCall = "Call"
    override val pageControls = "Controls"
    override val pageApps = "Apps"
    override val pageCalendar = "Calendar"
    override val editApps = "Edit"
    override val torchOn = "Torch On"
    override val torchOff = "Torch"
    override val torchBrightness = "Torch"
    override val torchStepOff = "Off"
    override val screenshot = "Shot"
    override val calculatorShort = "Calc"
    override val timer5mShort = "5m"
    override val lockScreenBtn = "Lock"
    override val grantShort = "Allow"
    override val noQuickAppsTitle = "No quick apps selected"
    override val noQuickAppsDesc = "Tap here to pick up to 8 favorite apps"
    override val nowPlaying = "Now Playing"
    override val openQuickPanelCd = "Quick Panel"
    override val islandSettingsCd = "Island Settings"
    override val prevTrackCd = "Previous"
    override val playPauseCd = "Play / Pause"
    override val nextTrackCd = "Next"
    override val shuffleCd = "Shuffle"
    override val loopCd = "Loop Mode"
    override val muteVolumeCd = "Mute / Unmute"
    override val lyricsCd = "Live Lyrics"
    override val lyricsLoading = "Finding synced lyrics..."
    override val lyricsNotFound = "No lyrics found for this track"
    override val lyricsNetworkError = "Network unavailable • Tap to retry"
    override val queueCd = "Play Queue"
    override val queueDefaultTitle = "Up Next"
    override val queueEmpty = "Queue not shared by this player"
    override val earbudsPaired = "Paired"
    override val earbudsConnected = "Connected"
    override val earbudsDisconnected = "Off"
    override val incomingCall = "Incoming call"
    override val ongoingCall = "Ongoing call"
    override val tapToReturnCall = "Tap to return to call"
    override val returnToCall = "Return to Call"
    override val answerCall = "Answer"
    override val declineCall = "Decline"
    override val endCall = "End"
    override val muteMic = "Mute"
    override val unmuteMic = "Unmuted"
    override val sensitiveNotifShort = "Sensitive"
    override val sensitiveNotifLockedBody = "Sensitive content hidden on Lock Screen."
    override val sensitiveNotifAppLockBody = "Sensitive notification hidden (App Lock protected)."
    override val quickReply = "Quick Reply"
    override val markRead = "Mark Read"
    override val replyInputHint = "Type quick reply..."
    override val replyPresets = listOf("Sounds good", "Busy right now", "Call you later")
    override val openFloatingCd = "Open Floating Window"
    override val openAppCd = "Open App"
    override val timerRunning = "Running"
    override val timerPaused = "Paused"
    override val pause = "Pause"
    override val resume = "Resume"
    override val stop = "Stop"
    override val timerCountdown = "Timer"
    override val timerTimeUp = "Time's Up!"
    override val timerStopwatch = "Stopwatch"
    override val timerRecorder = "Recording"
    override val openGoogleMaps = "Open Google Maps"
    override val navigating = "Navigating"
    override val downloadingFrom: (String) -> String = { app -> "Downloading via $app" }
    override val sendingFrom: (String) -> String = { app -> "Sending via $app" }
    override val superVoocTitleShort = "SuperVOOC"
    override val fastCharging = "Fast Charge"
    override val charging = "Charging"
    override val approxWatts: (Int) -> String = { w -> "~${w}W Fast Charge" }
    override val batterySiC = "OPPO A6 Pro 5G • Si-C Battery"
    override val ringerRing = "Ring"
    override val ringerVibrate = "Vibrate"
    override val ringerSilent = "Silent"
    override val ringerOn = "On"
    override val ringerMuted = "Muted"
    override val walletReady = "Hold near reader"
    override val walletPaid = "Paid"
    override val openWallet = "Open Wallet"
    override val offline = "Offline"
    override val networkLabel = "Net"
    override val calendarTodayEmpty = "No events scheduled for today"
    override val calendarWeekEmpty = "No events scheduled this week"
    override val calendarDayTab = "Day"
    override val calendarWeekTab = "Week"
    override val calendarTodayBadge = "Today"
    override val calendarDayFree = "No events"
    override val calendarAllDay = "All day"
    override val calendarGrantTitle = "Connect Google Calendar"
    override val calendarGrantDesc = "Allow Calendar access to view today's synced schedule right here."
    override val calendarGrantBtn = "Grant Access"
    override val calendarOpenApp = "Calendar"
    override val cameraActive = "Camera"
    override val micActive = "Mic"
    override val camAndMicActive = "Cam & Mic"

    override val toastCannotOpenApp: (String) -> String = { pkg -> "Unable to open app ($pkg)" }
    override val toastNoMusicApp = "No music app found"
    override val toastAppNotInstalled: (String) -> String = { app -> "$app is not installed" }
    override val toastDemoReplySent: (String) -> String = { text -> "Demo reply sent: \"$text\"" }
    override val toastReplySent: (String) -> String = { text -> "Sent: $text" }
    override val toastReplyUnsupported = "This app does not support inline quick reply"
    override val toastBrightnessPerm = "Enable 'Modify system settings' to control brightness on Island"
    override val toastCopiedAdb = "ADB command copied"
    override val toastHeadsUpOff = "Native ColorOS heads-up suppressed"
    override val toastHeadsUpOn = "Native ColorOS heads-up restored"
    override val toastNeedAdb = "Grant ADB permission first"
    override val restoreNoAdbMsg = "No ADB settings were modified; system defaults are intact."
    override val restoreSuccessMsg: (Int) -> String = { v -> "Restored native ColorOS heads-up (heads_up = $v)." }
    override val restoreMismatchMsg: (Int) -> String = { v -> "Restore command ran, current value reads $v." }
    override val restoreErrorMsg: (String) -> String = { err -> "Auto-restore failed: $err. Run restore_oppo_defaults.ps1." }
    override val keepAliveChannelName = "Keep Dynamic Island Active"
    override val keepAliveChannelDesc = "Keeps Dynamic Island running cleanly across ColorOS memory cleanup (silent, hidden)"
    override val keepAliveNotifTitle = "Dynamic Island Protection Active"
    override val keepAliveNotifBody = "Tap to open settings (you can hide this silent notification anytime)"

    override val themeDark = "Dark"
    override val themeLight = "Light"
    override val themeSystem = "System"
    override val themeModeDesc = "Applies to the settings app (Dynamic Island overlay stays AMOLED pure black #000000 to blend with the camera cutout)."
    override val notifAllowlistTitle = "Important / Selected Apps Only"
    override val notifAllowlistOnDesc = "Smart Filter ON: Only chosen important apps pop up on Island (reduces notification clutter)."
    override val notifAllowlistOffDesc = "All Apps Mode: Every app except muted ones can appear on Island."
    override val allowedNotifAppsTitle = "Allowed Notification Apps"
    override val allowedNotifAppsDesc = "Choose which apps can pop up on Dynamic Island (pre-loaded with essential defaults)"
    override val allowedNotifDialogTitle = "Allowed Notification Apps"
    override val allowedNotifDialogDesc = "Only checked apps will appear as notification alerts on Dynamic Island"
    override val colAllowNotif = "Allow"
    override val weatherToggleTitle = "Live Weather in Controls"
    override val weatherToggleDesc = "Shows sky icon & °C next to Network Speed & Battery (Hybrid: Weather notification + on-demand Open-Meteo)"
    override val weatherLocationTitle = "Weather City & Location"
    override val weatherLocationAutoDesc: (String) -> String = { city -> "Auto last-known location (0 GPS drain) • Fallback: $city" }
    override val weatherLocationCityDesc: (String) -> String = { city -> "City: $city (zero location permission needed)" }
    override val weatherDialogTitle = "Weather Source & City"
    override val weatherDialogDesc = "Uses passive Weather app notifications first, then on-demand Open-Meteo (45 min cache)"
    override val weatherUseLocTitle = "Auto Last-Known Location"
    override val weatherUseLocGranted = "Granted — reads passive cached network location (0% GPS drain)"
    override val weatherUseLocNeedPerm = "Optional — tap to allow Coarse Location or just pick a city below"
    override val weatherSearchHint = "Search city (e.g. Hanoi, Berlin...)"
    override val weatherSearchBtn = "Find"
    override val weatherCurrentCityLabel: (String) -> String = { city -> "Selected city: $city" }
    override val permLocationTitle = "Coarse Location (Optional — Weather)"
    override val permLocationDesc = "Optional for automatic weather city detection without waking GPS"
    override val autoBrightnessCd = "Toggle Auto Brightness"
    override val brightnessAutoShort = "AUTO"
    override val likeTrackCd = "Like / Save Track"
    override val sleepTimerCd = "Sleep Timer"
    override val sleepOff = "Off"
    override val sleepEndTrack = "End"
    override val secMusicStudioVisuals = "Music Studio Visuals"
    override val ambientGlowIntensityLabel = "Ambient Glow Intensity"
    override val marqueeSpeedLabel = "Title Marquee Speed"
    override val lyricsTwoLineTitle = "2-Line Live Lyrics Preview"
    override val lyricsTwoLineDesc = "Shows the upcoming lyric line subtly dimmed below the active line"

    override val secColorPackFont = "Color Pack & Typography"
    override val colorPackCatppuccin = "Catppuccin"
    override val colorPackCatppuccinSub = "Mocha / Latte • 9 Zones"
    override val colorPackPastelOcean = "Pastel Ocean"
    override val colorPackPastelOceanSub = "Classic v4.1 Palette"
    override val colorPackDesc = "Applies to the entire App and all non-Media Island panels. Media Panel stays dynamically colored by album artwork."
    override val fontIbmPlex = "IBM Plex Sans"
    override val fontBeVietnamPro = "Be Vietnam Pro"
    override val fontSystemDefault = "System"
    override val fontPresetDesc = "Choose IBM Plex Sans, Be Vietnam Pro (engineered for Vietnamese & Latin), or your device's System font."
    override val studyFocusSection = "Study & Deep Focus"
    override val pomodoroSectionLabel = "Pomodoro Timer"
    override val pomodoroFocusMuteChip = "Focus Mute"
    override val pomodoroCustomTitle = "Custom Pomodoro"
    override val pomodoroFocusMinLabel = "Focus duration"
    override val pomodoroBreakMinLabel = "Break duration"
    override val pomodoroStartBtn = "Start"
    override val pomodoroShort = "Pomodoro"
    override val pomodoroFocusTitle: (Int) -> String = { c -> "Focus #$c" }
    override val pomodoroBreakTitle: (Int) -> String = { c -> "Break #$c" }
    override val pomodoroSkipToBreak = "Break"
    override val pomodoroSkipToFocus = "Focus"
    override val pomodoroFocusMuteOn = "Focus Mute ON"
    override val pomodoroFocusMuteOff = "Focus Mute OFF"
    override val pomodoroMutedBadge: (Int) -> String = { n -> "Focus Mute • $n muted" }
    override val studyPinCardTitle = "Quick Study Pin"
    override val studyPinHint = "Pin a formula, room, or to-do..."
    override val studyPinSave = "Pin"
    override val studyPinClear = "Clear"
    override val studyPinDoneCd = "Complete & clear pin"
    override val studyPinAddCd = "Add Quick Study Pin"
    override val calendarNextWeekHeader = "Next Week"
    override val calendarNextWeekEmpty = "No events scheduled next week"
    override val calendarOngoingNow = "Now"
    override val calendarInMins: (Int) -> String = { m -> "in ${m}m" }
    override val calendarInHoursMins: (Int, Int) -> String = { h, m -> "in ${h}h ${m}m" }

    override val colorPackRosePine = "Rosé Pine"
    override val colorPackRosePineSub = "Dusk / Dawn • Warm"
    override val colorPackNord = "Nord Arctic"
    override val colorPackNordSub = "Polar Night / Frost"
    override val colorPackMatcha = "Matcha Sage"
    override val colorPackMatchaSub = "Botanical Focus"
    override val colorPackGraphite = "Graphite Pro"
    override val colorPackGraphiteSub = "Minimal Monochrome"
    override val bankingAutoResumeTitle = "Banking Auto-Resume Timer"
    override val bankingAutoResumeManual = "Manual"
    override val bankingAutoResumeDesc = "Automatically re-enables Dynamic Island after a banking pause so you never forget to turn it back on."
    override val resumeFromBankingCountdown: (String) -> String = { mmss -> "Paused — Auto-resumes in $mmss (Tap to resume)" }
    override val btnExportJson = "Export JSON"
    override val btnImportJson = "Import JSON"
    override val btnReopenOnboarding = "Run 3-Step Setup Wizard"
    override val toastBackupExportSuccess = "Backup JSON saved"
    override val toastBackupExportFail = "Could not export backup JSON"
    override val toastBackupImportSuccess = "Settings restored from JSON"
    override val toastBackupImportFail = "Invalid or unreadable backup JSON"
    override val chargeLimitAlertTitle = "Battery Charge Limit Alert"
    override val chargeLimitAlertDesc = "Shows a gentle Island alert when plugged in and battery reaches your chosen protection threshold (0% drain unplugged)."
    override val toastChargeLimitReached: (Int) -> String = { pct -> "Battery reached $pct% — Safe to unplug" }
    override val lyricsCacheTitle = "Offline Lyrics Cache"
    override val lyricsCacheDesc: (Int, Long) -> String = { count, kb -> "$count tracks cached • ${kb} KB (tap any active lyric line to copy)" }
    override val toastLyricsCacheCleared: (Int) -> String = { n -> "Cleared $n cached lyric tracks" }
    override val toastLyricCopied = "Lyric copied to clipboard"
    override val toastSleepTimer30m = "Sleep Timer set: 30 min"
    override val toastSleepTimerOff = "Sleep Timer turned off"
    override val sleepTileShort = "Sleep"
    override val quickControlsCustomizeTitle = "Customize 4 Quick Controls"
    override val quickControlsCustomizeDesc = "Pick your 4 favorite buttons shown at the top of Expanded Controls"
    override val quickControlsDialogTitle: (Int) -> String = { n -> "Quick Controls ($n/4)" }
    override val quickControlsDialogDesc = "Select exactly 4 actions (Full Mode actions auto-adapt in Banking-Safe)"
    override val quickControlFullModeTag = "Full Mode"
    override val quickControlTorchDesc = "Toggle rear flashlight (with multi-step brightness)"
    override val quickControlPomodoroDesc = "Start Pomodoro study focus session with Focus Mute"
    override val quickControlTimer5mDesc = "Launch instant 5-minute countdown timer"
    override val quickControlCalcDesc = "Open calculator app immediately"
    override val quickControlBankDesc = "Pause overlay cleanly before opening banking apps"
    override val quickControlSleepDesc = "Toggle 30-min music Sleep Timer with 5s fade-out"
    override val quickControlShotDesc = "Capture screen (requires Full Accessibility Mode)"
    override val quickControlLockDesc = "Lock device screen (requires Full Accessibility Mode)"
    override val idleModeNet = "Network"
    override val idleModeWeather = "Weather"
    override val idleModeClock = "Clock"
    override val dailyFocusShort: (Int, Int) -> String = { s, m -> "${s}× • ${m}m" }
    override val dailyFocusBadge: (Int, Int) -> String = { s, m -> "Today: ${s}× • ${m}m" }
    override val onboardingTitle = "Dynamic Island Setup"
    override val onboardingStepOf: (Int, Int) -> String = { cur, tot -> "Step $cur of $tot" }
    override val onboardingSkip = "Skip"
    override val onboardingStep1Title = "1. Language, Palette & Overlay Mode"
    override val onboardingStep2Title = "2. Essential Permissions"
    override val onboardingStep2Desc = "Grant these two permissions so Dynamic Island can render smoothly and read music & alerts."
    override val onboardingStep3Title = "3. Camera Cutout Alignment"
    override val onboardingStep3Desc = "Fine-tune vertical alignment around your camera cutout and test Dynamic Island live."
    override val onboardingTryLiveBtn = "Test Dynamic Island Live"
    override val onboardingBack = "Back"
    override val onboardingNext = "Next"
    override val onboardingFinish = "Get Started"
    override val permUsageNfcTitle = "8. NFC Contactless Tap Detection (Optional)"
    override val permUsageNfcDesc = "Banking-Safe Usage Access to trigger Island NFC waves on 0đ/transit Wallet taps without Accessibility"
    override val walletNfcReadyTitle = "NFC Ready"
    override val walletTransitTitle = "Contactless NFC Tap"
    override val walletNfcDone = "Tapped"
    override val walletNfcVerified = "Verified"
    override val calendarAddEventCd = "Add quick schedule"
    override val calendarAddDialogTitle = "Add Quick Schedule"
    override val calendarEditDialogTitle = "Edit Schedule"
    override val calendarAddDialogSub = "Compact 3-item card for Island Calendar (Time • Subject • Room)"
    override val calendarFieldTitleLabel = "Subject / Title *"
    override val calendarFieldTitleHint = "e.g. Calculus II Final Exam"
    override val calendarFieldLocationLabel = "Room / Location"
    override val calendarFieldLocationHint = "e.g. Room C5-204"
    override val calendarFieldDateLabel = "Date"
    override val calendarDateToday = "Today"
    override val calendarDateTomorrow = "Tomorrow"
    override val calendarDatePick = "Pick date"
    override val calendarFieldTimeLabel = "Time"
    override val calendarTimeStartLabel = "Start"
    override val calendarTimeEndLabel = "End"
    override val calendarFieldDurationLabel = "Quick Duration"
    override val calendarDurationShort: (Int) -> String = { m -> "${m}m" }
    override val calendarFieldRepeatLabel = "Repeat"
    override val calendarRepeatOnce = "Once"
    override val calendarRepeatWeekly = "Weekly"
    override val calendarRepeatDaily = "Daily"
    override val calendarFieldColorLabel = "Color (App Palette)"
    override val calendarSaveBtn = "Save"
    override val calendarDeleteBtn = "Delete"
    override val calendarSavedListTitle: (Int) -> String = { n -> "Saved custom schedules ($n)" }
    override val calendarDeleteCustomCd = "Delete schedule"
    override val toastCustomEventSaved: (String) -> String = { title -> "Saved to Calendar: $title" }
    override val toastCustomEventDeleted = "Removed custom schedule"
    override val closePlayerCd = "Close media player"
    override val quickStudyPinToggleTitle = "Quick Study Pin on Controls"
    override val quickStudyPinToggleDesc = "Show a compact 1-line note/formula bar inside Expanded Controls (off by default for cleaner sliders)"
    override val alarmShort = "Alarm"
    override val quickControlAlarmDesc = "Open built-in Alarm Clock manager (rings on Dynamic Island)"
    override val alarmManagerTitle = "Alarm Clock"
    override val alarmManagerSub = "Rings on Dynamic Island — swipe left or right to dismiss"
    override val alarmAddBtn = "New Alarm"
    override val alarmTestRingBtn = "Test Ring"
    override val alarmLabelField = "Alarm Name (Optional)"
    override val alarmLabelHint = "e.g. Morning exam, Wake up..."
    override val alarmDefaultLabel = "Alarm"
    override val alarmDemoLabel = "Demo Alarm"
    override val alarmRepeatOnce = "Once"
    override val alarmRepeatWeekdays = "Mon–Fri"
    override val alarmRepeatEveryday = "Daily"
    override val alarmWeekdayShorts = listOf("M", "T", "W", "T", "F", "S", "S")
    override val alarmRingtoneLabel = "Ringtone"
    override val alarmRingtoneDefault = "Default alarm sound"
    override val alarmChooseRingtone = "Change"
    override val alarmVibrateLabel = "Vibrate"
    override val alarmSaveBtn = "Save Alarm"
    override val alarmSnooze5m = "5m"
    override val alarmDismissAction = "Dismiss"
    override val alarmSwipeToDismiss = "Swipe left or right to dismiss"
    override val alarmFeatureDesc = "Set exact alarms with custom repeat days, ringtone, vibration & Island swipe-to-dismiss"
    override val alarmActiveCountBadge: (Int) -> String = { n -> if (n > 0) "$n ON" else "Off" }
    override val toastAlarmSaved: (String) -> String = { t -> "Alarm set for $t" }
    override val toastAlarmDeleted = "Alarm deleted"
    override val toastAlarmDismissed = "Alarm dismissed"
    override val toastAlarmSnoozed: (Int) -> String = { m -> "Snoozed for ${m}m" }
    override val btnCopyDiagLog = "Copy Diagnostic Log"
    override val toastDiagLogCopied: (Int) -> String = { n -> "Copied diagnostic log ($n entries)" }
    override val calendarSyncTargetLabel = "Save to Calendar"
    override val calendarSyncGoogleBadge = "Google Calendar"
    override val calendarSyncLocalBadge = "Local only"
    override val calendarWritePermBanner = "Grant Calendar write access to sync events directly to Google Calendar"
    override val calendarGrantWriteBtn = "Grant Write"
    override val calendarFallbackInsertBtn = "Open Google Calendar"
    override val calendarReminderLabel = "Reminder"
    override val calendarReminderOff = "Off"
    override val calendarReminderMins: (Int) -> String = { m -> if (m >= 60) "${m / 60}h" else "${m}m" }
    override val calendarRecurringWarn = "Editing or deleting updates the entire recurring series in Google Calendar"
    override val calendarMigrateBanner: (Int) -> String = { n -> "$n legacy local event(s) can be synced to Google Calendar" }
    override val calendarMigrateBtn = "Sync All"
    override val toastCalendarSynced: (String) -> String = { title -> "Synced to Google Calendar: $title" }
    override val toastCalendarUpdated: (String) -> String = { title -> "Updated in Google Calendar: $title" }
    override val toastCalendarDeleted = "Deleted from Google Calendar"
    override val toastCalendarSyncFail = "Could not write to Google Calendar"
    override val toastCalendarMigrated: (Int) -> String = { n -> "Synced $n local event(s) to Google Calendar" }
    override val alarmTargetSystem = "System Clock"
    override val alarmTargetIsland = "Island Alarm"
    override val alarmTargetSystemHint = "Creates in OPPO / Google Clock (supports power-off alarm & P0 Island mirror)"
    override val alarmTargetIslandHint = "Managed inside Island with full toggle/edit list & built-in ringing service"
    override val alarmOpenNativeClockBtn = "Open System Clock"
    override val toastSystemAlarmSent: (String) -> String = { t -> "Sent $t alarm to System Clock" }
    override val toastSystemAlarmFail = "Could not open System Clock app"
    override val queueUnsupportedHint = "This media player does not expose a live queue to Android"
    override val vnLiveActivitiesTitle = "VN Live Activities (Grab • Xanh SM • Be • Shopee)"
    override val vnLiveActivitiesDesc = "Show driver plate, ETA & delivery progress live on the Island pill and Split Bubble"
    override val smartOtpTitle = "Smart OTP 1-Tap Copy"
    override val smartOtpDesc = "Detect 4–8 digit OTP codes with a 1-tap sensitive clipboard button (hidden from keyboard history, skips App-Locked apps)"
    override val otpCopyBtn: (String) -> String = { code -> "Copy $code" }
    override val toastOtpCopied = "OTP copied (hidden from clipboard history)"
    override val bankingAutoTitle = "Banking Auto-Pause (Routines / Tasker)"
    override val bankingAutoDesc = "0% battery drain: trigger instant Island pause/resume via ColorOS Routines or MacroDroid broadcast with a local token"
    override val bankingAutoTokenLabel = "Local Token"
    override val bankingAutoCopySetupBtn = "Copy Broadcast Intent Setup"
    override val toastBankingAutoCopied = "Copied Banking Auto-Pause broadcast setup"
}

object ViStrings : IslandStrings {
    override val appTitle = "Dynamic Island"
    override val tabHome = "Trang chủ"
    override val tabFeatures = "Tính năng"
    override val tabAppearance = "Hình dáng"
    override val tabSystem = "Hệ thống"
    override val topBarHome = "Dynamic Island"
    override val topBarFeatures = "Tính năng"
    override val topBarAppearance = "Hình dáng & Lò xo"
    override val topBarSystem = "Hệ thống ColorOS"

    override val powerEco = "Siêu tiết kiệm"
    override val powerBalanced = "Cân bằng"
    override val powerSmooth = "Mượt 120Hz"
    override val powerEcoDesc = "Khuyên dùng: Sóng nhạc tiết kiệm (~5.5fps), đo mạng 3 giây/lần, ngủ hoàn toàn khi tắt màn & ngắt chạm nền lúc đóng."
    override val powerBalancedDesc = "Cân bằng: Sóng nhạc ~10.5fps, đo mạng 2 giây/lần, vẫn ngủ hoàn toàn khi tắt màn hình."
    override val powerSmoothDesc = "Mượt tối đa: Sóng nhạc ~18fps, đo mạng 1.2 giây/lần (tiết kiệm hơn 6x so với v1.x)."

    override val islandActive = "Dynamic Island đang bật"
    override val islandDisabled = "Dynamic Island đang tắt"
    override val islandPausedBanking = "Đang tạm ẩn (Chế độ Bank)"
    override val modeBadgeBankingSafe = "An toàn Bank"
    override val modeBadgeFullMode = "Full Màn khóa"
    override val modeBadgePaused = "Tạm ẩn Bank"
    override val pauseForBankingBtn = "Tạm ẩn hoàn toàn để mở Ngân hàng (VCB / TCB / VietinBank)"
    override val resumeFromBankingBtn = "Đã tháo lớp phủ hoàn toàn — Chạm để bật lại Island"
    override val bankingCheckBanner = "Cảnh báo Bank: Trợ năng hoặc Tùy chọn nhà phát triển đang bật — Chạm để tắt"
    override val heroSubtitle = "OPPO A6 Pro 5G • Siêu tiết kiệm Pin"
    override val missingPermsBanner: (Int) -> String = { n -> "Còn $n quyền cốt lõi chưa bật — Chạm để thiết lập ColorOS" }
    override val quickLiveActivities = "Hoạt động trực tiếp nhanh"
    override val timer1m = "1 phút"
    override val timer5m = "5 phút"
    override val timer15m = "15 phút"
    override val stopwatch = "Bấm giờ"
    override val quickPanel = "Tiện ích nhanh"
    override val stopTimer = "Tắt giờ"
    override val testStudio = "Phòng thử nghiệm nhanh"
    override val demoSplit = "Split 2 việc"
    override val demoMaps = "Maps rẽ phải"
    override val demoDownload = "Tải file %"
    override val demoMessage = "Tin nhắn"
    override val demoCall = "Gọi / Meet"
    override val demoMedia = "Demo Nhạc"
    override val demoSuperVooc = "SuperVOOC"
    override val demoUnlock = "Mở khóa"
    override val demoEarbuds = "Tai nghe BT"
    override val demoSilent = "Im lặng"
    override val demoWallet = "Google Wallet"
    override val demoSending = "Đang gửi"

    override val secBatteryPerf = "Tối ưu Pin & Hiệu năng"
    override val secNotifCalls = "Thông báo & Cuộc gọi"
    override val notifReplyTitle = "Thông báo & Trả lời nhanh"
    override val notifReplyDesc = "Zalo, Messenger, SMS kèm trả lời trực tiếp (tự bỏ qua thông báo im lặng)"
    override val floatingNotifTitle = "Mở thông báo dạng Cửa sổ nổi (Floating)"
    override val floatingNotifDesc = "Tự mở Messages, Messenger, Instagram, TikTok... bằng Floating Window ColorOS"
    override val floatingAppsTitle = "Chọn app mở Cửa sổ nổi"
    override val floatingAppsDesc = "Tùy chọn thêm/bớt ứng dụng (Zalo, Telegram, Instagram...)"
    override val appsCountSuffix = "app"
    override val callsP0Title = "Cuộc gọi & Google Meet"
    override val callsP0Desc = "Chạm quay về cuộc gọi, nút về Menu tiện ích và thu gọn đa nhiệm mượt mà"
    override val maskLockscreenTitle = "Che nội dung ở Màn hình khóa"
    override val maskLockscreenDesc = "Ẩn chi tiết tin nhắn cho tới khi mở khóa vân tay"
    override val appRulesTitle = "Quy tắc từng ứng dụng (Ẩn / Tắt / App Lock)"
    override val appRulesDesc = "Ẩn Island trong Game, tắt thông báo hoặc che nhạy cảm cho app có App Lock"
    override val secLiveMulti = "Live Activities & Đa nhiệm"
    override val liveActivitiesTitle = "Hoạt động trực tiếp (Live Activities)"
    override val liveActivitiesDesc = "Đếm giờ, Bấm giờ, Ghi âm, Google Maps & Tiến trình tải/gửi file"
    override val splitIslandTitle = "Đa nhiệm Split Island (Metaball)"
    override val splitIslandDesc = "Vuốt trạng thái hiện tại sang bong bóng phụ để trả Island về Idle"
    override val quickAppsTitle = "App truy cập nhanh (Quick Apps)"
    override val quickAppsDesc = "Vuốt phải trong Tiện ích nhanh để mở bộ tối đa 8 app hay dùng"
    override val secVisualEffects = "Hiệu ứng & Quyền riêng tư"
    override val adaptiveGlowTitle = "Viền sáng thích ứng màu"
    override val adaptiveGlowDesc = "Đổi màu viền siêu mảnh theo ảnh bìa nhạc & màu app"
    override val ambientGlowTitle = "Ambient Panel Glow (0% hao pin thêm)"
    override val ambientGlowDesc = "Tỏa ánh nền pastel dịu mắt trên Media Panel & Expanded Panel"
    override val superVoocTitle = "Hiệu ứng sạc SuperVOOC OPPO"
    override val superVoocDesc = "Tia sét & vòng pin xanh lá khi cắm sạc nhanh"
    override val unlockEffectTitle = "Hiệu ứng mở khóa trên Island"
    override val unlockEffectDesc = "Chuyển động ổ khóa gọn đẹp né cụm camera khi mở khóa màn hình"
    override val walletEffectTitle = "Hiệu ứng thanh toán Google Wallet"
    override val walletEffectDesc = "Hiệu ứng chạm thẻ NFC & xác nhận thanh toán Google Wallet"
    override val privacyDotsTitle = "Chấm đèn phát sáng Camera & Micro"
    override val privacyDotsDesc = "Hiện chấm đèn xanh (Camera) và cam (Micro) phát sáng khi có app sử dụng"
    override val ghostModeTitle = "Chế độ Ghost (Ẩn khỏi chụp & quay màn hình)"
    override val ghostModeDesc = "Bật để ẩn Dynamic Island trên ảnh chụp màn hình, quay màn hình và chia sẻ màn hình"
    override val alwaysOnPillTitle = "Luôn hiện viên thuốc khi rảnh"
    override val alwaysOnPillDesc = "Giữ viên thuốc đen quanh camera (chống lưu ảnh AMOLED)"
    override val netSpeedIdleTitle = "Hiện tốc độ mạng & % pin khi rảnh"
    override val netSpeedIdleDesc = "Hiển thị tốc độ Wi-Fi/5G + % pin dịu mắt quanh camera trên viên thuốc nghỉ"
    override val secGesturesContext = "Cử chỉ & Ngữ cảnh"
    override val iosGestureTitle = "Chế độ cử chỉ chuẩn iOS"
    override val iosGestureOnDesc = "Đang bật: Chạm mở app (Idle mở Dynamic Island) • Giữ mở Panel"
    override val iosGestureOffDesc = "Đang tắt: Chạm mở Panel • Giữ mở app (Idle mở Dynamic Island)"
    override val hideLandscapeTitle = "Tự ẩn khi vào Game / Video xoay ngang"
    override val hideLandscapeDesc = "Tự ẩn & xuyên cảm ứng khi chơi game ngang (trừ cuộc gọi đến)"
    override val autoCollapseTitle = "Tự thu gọn Expanded Panel"
    override val autoCollapseDesc = "Tự động đóng panel mở rộng sau số giây không thao tác (mặc định 10s; không tự tắt khi đang bật Lyrics)."
    override val autoCollapseOff = "Tắt"

    override val btnCollapse = "Thu gọn"
    override val btnTestExpand = "Test"
    override val btnTestNotif = "Test"
    override val btnTestMedia = "Test"
    override val btnShowIdle = "Hiện"
    override val btnHideIdle = "Ẩn"
    override val subTabMotion = "Hiệu ứng"
    override val cutoutDetectedLabel: (Int, Int) -> String = { w, h -> "Camera nốt ruồi OPPO A6 Pro 5G: ${w}×${h} px" }
    override val cutoutDefaultLabel = "Tọa độ gốc ôm sát camera nốt ruồi chính giữa"
    override val homeScreen = "Màn chính"
    override val lockScreen = "Màn khóa"
    override val showPillWhileCalibrating = "Hiện viên thuốc khi căn chỉnh"
    override val offsetX = "Dịch ngang (Offset X)"
    override val offsetY = "Cách mép trên (Offset Y)"
    override val baseWidth = "Chiều rộng Idle"
    override val baseHeight = "Chiều cao Idle"
    override val baseCornerRadius = "Độ bo góc Idle"
    override val lockscreenCalDesc = "Tùy chỉnh độc lập cả 6 loại Island riêng cho Màn hình khóa (khớp thanh trạng thái ColorOS)."
    override val copyAllFromHome = "Sao chép cả 6 mục từ Màn hình chính"
    override val copyFromIdle = "Đồng bộ vị trí X/Y từ Idle"
    override val secIdlePill = "1. Viên thuốc nghỉ (Idle)"
    override val secCompactState = "2. Nhạc & Hoạt động trực tiếp"
    override val compactWidth = "Chiều rộng Media/Live"
    override val compactHeight = "Chiều cao Media/Live"
    override val secTransientState = "3. Thông báo nhanh (Notif Alerts)"
    override val transientWidth = "Chiều rộng Thông báo"
    override val transientHeight = "Chiều cao Thông báo"
    override val secSystemConfigState = "4. Trạng thái hệ thống (Sạc • Wallet • Mở khóa)"
    override val systemConfigDesc = "Đồng bộ kích thước & vị trí cho Sạc SuperVOOC, Google Wallet Pay, Mở khóa, Tai nghe BT & Chế độ chuông."
    override val systemConfigWidth = "Chiều rộng Hệ thống"
    override val systemConfigHeight = "Chiều cao Hệ thống"
    override val secExpandedState = "5. Expanded Panel (Nhạc / Tiện ích / Lịch)"
    override val expandedWidth = "Chiều rộng Mở rộng"
    override val expandedHeight = "Chiều cao Mở rộng"
    override val expandedCornerRadius = "Độ bo góc Mở rộng"
    override val secSplitBubble = "6. Bong bóng đa nhiệm (Split)"
    override val splitBubblePosition = "Vị trí bong bóng phụ"
    override val btnTestSplit = "Test"
    override val bubbleLeft = "Bên trái Island"
    override val bubbleRight = "Bên phải Island"
    override val bubbleLeftShort = "Trái"
    override val bubbleRightShort = "Phải"
    override val bubbleSize = "Kích thước bong bóng"
    override val bubbleGap = "Khoảng cách tới Island"
    override val secSpringPresets = "Preset chuyển động mượt"
    override val presetFluidSilk = "Mượt êm (Silk)"
    override val presetSnappy = "Gọn dứt khoát"
    override val presetGentleElastic = "Êm nhẹ"
    override val springDampingLabel = "Độ êm / Chống nảy (cao = mượt không nảy)"
    override val springStiffnessLabel = "Tốc độ phản hồi (cao = bung/thu nhanh)"
    override val resetAllCalibration = "Đặt lại toàn bộ về chuẩn thiết bị"

    override val secLanguage = "Ngôn ngữ Ứng dụng & Island"
    override val languageDesc = "Đổi ngôn ngữ tức thì cho cả phần Cài đặt lẫn lớp phủ Dynamic Island."
    override val secBankingMode = "Chế độ An toàn Ngân hàng (v4.0)"
    override val hostModeBankingSafe = "An toàn Bank"
    override val hostModeFullAccess = "Full (Màn khóa)"
    override val hostModeBankingSafeDesc = "Khuyên dùng cho VietinBank, Techcombank, Vietcombank & Green SM: chạy bằng quyền Hiển thị trên ứng dụng khác, KHÔNG cần bật Trợ năng. Giữ trọn 100% Nghe nhạc (Lyrics, Queue, Đĩa xoay), Cửa sổ nổi, Lịch tuần & Controls."
    override val hostModeFullAccessDesc = "Chế độ Full dùng Trợ năng: thêm Island trên Màn hình khóa, nút Chụp MH / Khóa máy và tự ẩn theo từng app. Lưu ý: App ngân hàng & Green SM có thể chặn khi bật Trợ năng."
    override val permOverlayTitle = "Hiển thị trên ứng dụng khác (An toàn Bank)"
    override val permOverlayDesc = "Vẽ Dynamic Island quanh nốt ruồi mà không cần Dịch vụ Trợ năng"
    override val bankingCheckAccTitle = "Trạng thái Dịch vụ Trợ năng"
    override val bankingCheckAccSafe = "Đang TẮT — An toàn cho VCB, Techcombank, VietinBank & Green SM"
    override val bankingCheckAccWarn = "Đang BẬT — Chạm để tắt tự động ngay về chế độ An toàn Bank"
    override val bankingCheckDevTitle = "Tùy chọn nhà phát triển & Gỡ lỗi USB"
    override val bankingCheckDevSafe = "Đang TẮT — Môi trường sạch cho app ngân hàng & Green SM"
    override val bankingCheckDevWarn = "Đang BẬT — Hãy tắt sau khi cài xong APK để vào ngân hàng bình thường"
    override val badgeSafe = "An toàn"
    override val badgeTurnOff = "Tắt ngay"
    override val qsTileTipTitle = "Ô Điều khiển nhanh ColorOS (Tạm ẩn 1 chạm)"
    override val qsTileTipDesc = "Thêm ô 'Dynamic Island' vào thanh kéo xuống ColorOS để tháo hoàn toàn lớp phủ trong 1 chạm trước khi mở app ngân hàng."
    override val qsTilePausedBanking = "Tạm ẩn (Bank)"
    override val qsTileOff = "Đã tắt"
    override val qsTileBankingSafe = "An toàn Bank"
    override val qsTileFullMode = "Full Mode"
    override val qsTileTapToEnable = "Chạm để bật"
    override val bankingPauseShort = "Tạm ẩn"
    override val secPermissions = "Quyền & Thiết lập ColorOS (OPPO A6 Pro 5G)"
    override val permRestrictedTitle = "1. Mở cài đặt bị hạn chế"
    override val permRestrictedDesc = "Thông tin ứng dụng → 3 chấm góc phải → Cho phép"
    override val permAccessibilityTitle = "2. Dịch vụ Trợ năng (Overlay)"
    override val permAccessibilityDesc = "Hiển thị lớp phủ 120Hz trên nốt ruồi & màn hình khóa"
    override val permNotifTitle = "3. Quyền Thông báo & Media"
    override val permNotifDesc = "Đọc Zalo, Messenger, Cuộc gọi, Google Wallet, Maps & Nhạc"
    override val permBatteryTitle = "4. Chống tắt nền ColorOS"
    override val permBatteryDesc = "Bỏ tối ưu pin + bật Tự khởi chạy & Khóa đa nhiệm"
    override val permBluetoothTitle = "5. Quyền Bluetooth tai nghe (Tùy chọn)"
    override val permBluetoothDesc = "Đọc trạng thái ghép đôi & % pin tai nghe OPPO Enco / AirPods"
    override val permBrightnessTitle = "6. Chỉnh độ sáng nhanh (Tùy chọn)"
    override val permBrightnessDesc = "Kéo thanh trượt Độ sáng ngay trong Tiện ích nhanh"
    override val permCalendarTitle = "7. Lịch trình Google Calendar (Tùy chọn)"
    override val permCalendarDesc = "Hiển thị thời gian biểu hôm nay ngay trên trang Lịch của Expanded Panel"
    override val badgeDone = "Xong"
    override val badgeOpen = "Mở"
    override val secColorOsAdb = "Tối ưu ColorOS & ADB (Tùy chọn)"
    override val suppressHeadsUpTitle = "Tắt thông báo nổi gốc ColorOS"
    override val headsUpStatusAdbGranted: (Int) -> String = { v -> "Trạng thái heads_up = $v • Đã cấp ADB" }
    override val headsUpStatusNeedAdb: (Int) -> String = { v -> "Trạng thái heads_up = $v • Cần cấp ADB 1 lần" }
    override val fpSoundTitle = "Tắt âm mở khóa vân tay ColorOS"
    override val fpSoundDisabledDesc = "Đã tắt âm mở khóa vân tay"
    override val fpSoundEnabledDesc = "Chạm để tắt (ADB) hoặc mở Cài đặt Âm thanh"
    override val adbCommandsRow = "Lệnh ADB cấp quyền & khôi phục"
    override val adbGrantLabel = "Cấp quyền ADB 1 lần:"
    override val adbRestoreLabel = "Khôi phục dự phòng:"
    override val secSafetyUninstall = "An toàn & Gỡ cài đặt"
    override val btnRestoreDefaults = "Khôi phục nguyên trạng cài đặt gốc"
    override val btnSafeUninstall = "Gỡ cài đặt an toàn (Khôi phục & Gỡ APK)"
    override val uninstallDialogTitle = "Gỡ cài đặt an toàn?"
    override val uninstallDialogBody = "Ứng dụng sẽ khôi phục toàn bộ cài đặt thông báo nổi gốc của ColorOS (heads_up = 1) về nguyên trạng ban đầu, tắt Dynamic Island, rồi mở trang Thông tin ứng dụng để bạn bấm Gỡ cài đặt."
    override val uninstallConfirm = "Khôi phục & Mở gỡ APK"
    override val cancel = "Hủy"
    override val done = "Xong"
    override val close = "Đóng"
    override val defaultBtn = "Mặc định"

    override val appRulesDialogTitle = "Quy tắc từng ứng dụng"
    override val appRulesDialogDesc = "Ẩn Island khi mở app, tắt thông báo, hoặc che nhạy cảm (App Lock)"
    override val searchAppsHint = "Tìm tên ứng dụng..."
    override val colApp = "Ứng dụng"
    override val colHide = "Ẩn"
    override val colMute = "Tắt TB"
    override val colSensitive = "Khóa"
    override val quickAppsDialogTitle: (Int) -> String = { count -> "App truy cập nhanh ($count/8)" }
    override val quickAppsDialogDesc = "Vuốt phải trong Tiện ích nhanh trên Island để mở ngay các app này"
    override val quickAppsSearchHint = "Tìm ứng dụng (Zalo, Spotify, Camera...)"
    override val floatingDialogTitle = "Ứng dụng mở Cửa sổ nổi"
    override val floatingDialogDesc = "Mở bằng Floating Window của ColorOS khi chạm thông báo từ Island"
    override val floatingSearchHint = "Tìm Messages, Messenger, Instagram, TikTok..."
    override val installedAppsCount: (Int) -> String = { count -> "Ứng dụng đã cài ($count)" }
    override val colFloating = "Nổi"

    override val pageMedia = "Nhạc"
    override val pageCall = "Gọi"
    override val pageControls = "Tiện ích"
    override val pageApps = "App"
    override val pageCalendar = "Lịch"
    override val editApps = "Sửa"
    override val torchOn = "Đèn: Bật"
    override val torchOff = "Đèn pin"
    override val torchBrightness = "Đèn pin"
    override val torchStepOff = "Tắt"
    override val screenshot = "Chụp MH"
    override val calculatorShort = "Máy tính"
    override val timer5mShort = "Hẹn 5p"
    override val lockScreenBtn = "Khóa máy"
    override val grantShort = "Cấp"
    override val noQuickAppsTitle = "Chưa thêm ứng dụng hay dùng"
    override val noQuickAppsDesc = "Chạm vào đây để chọn tối đa 8 app mở nhanh"
    override val nowPlaying = "Đang phát nhạc"
    override val openQuickPanelCd = "Về Quick Panel chính"
    override val islandSettingsCd = "Cài đặt Island"
    override val prevTrackCd = "Bài trước"
    override val playPauseCd = "Phát / Tạm dừng"
    override val nextTrackCd = "Bài tiếp"
    override val shuffleCd = "Trộn bài"
    override val loopCd = "Chế độ lặp"
    override val muteVolumeCd = "Tắt/Bật tiếng"
    override val lyricsCd = "Lời bài hát"
    override val lyricsLoading = "Đang tìm lời đồng bộ..."
    override val lyricsNotFound = "Không tìm thấy lời cho bài này"
    override val lyricsNetworkError = "Mất kết nối mạng • Chạm để thử lại"
    override val queueCd = "Danh sách chờ"
    override val queueDefaultTitle = "Tiếp theo"
    override val queueEmpty = "Ứng dụng này không chia sẻ danh sách chờ"
    override val earbudsPaired = "Đã ghép"
    override val earbudsConnected = "Đã nối"
    override val earbudsDisconnected = "Ngắt"
    override val incomingCall = "Cuộc gọi đến"
    override val ongoingCall = "Đang gọi"
    override val tapToReturnCall = "Chạm để quay lại cuộc gọi"
    override val returnToCall = "Quay lại cuộc gọi"
    override val answerCall = "Nghe máy"
    override val declineCall = "Từ chối"
    override val endCall = "Kết thúc"
    override val muteMic = "Tắt mic"
    override val unmuteMic = "Bật mic"
    override val sensitiveNotifShort = "Nhạy cảm"
    override val sensitiveNotifLockedBody = "Nội dung nhạy cảm đang được che ở Màn hình khóa."
    override val sensitiveNotifAppLockBody = "Thông báo nhạy cảm đã được che (App Lock)."
    override val quickReply = "Trả lời nhanh"
    override val markRead = "Đã đọc"
    override val replyInputHint = "Nhập trả lời nhanh..."
    override val replyPresets = listOf("OK nhé", "Đang bận", "Lát gọi lại")
    override val openFloatingCd = "Mở dạng Cửa sổ nổi"
    override val openAppCd = "Mở ứng dụng"
    override val timerRunning = "Đang chạy"
    override val timerPaused = "Đã tạm dừng"
    override val pause = "Tạm dừng"
    override val resume = "Tiếp tục"
    override val stop = "Dừng"
    override val timerCountdown = "Đếm ngược"
    override val timerTimeUp = "Hết giờ!"
    override val timerStopwatch = "Bấm giờ"
    override val timerRecorder = "Ghi âm"
    override val openGoogleMaps = "Mở Google Maps"
    override val navigating = "Đang dẫn đường"
    override val downloadingFrom: (String) -> String = { app -> "Đang tải từ $app" }
    override val sendingFrom: (String) -> String = { app -> "Đang gửi qua $app" }
    override val superVoocTitleShort = "SuperVOOC"
    override val fastCharging = "Sạc nhanh"
    override val charging = "Đang sạc"
    override val approxWatts: (Int) -> String = { w -> "Công suất ~${w}W" }
    override val batterySiC = "OPPO A6 Pro 5G • Pin Si-C"
    override val ringerRing = "Chuông"
    override val ringerVibrate = "Rung"
    override val ringerSilent = "Im lặng"
    override val ringerOn = "Bật"
    override val ringerMuted = "Tắt âm"
    override val walletReady = "Đưa gần máy POS"
    override val walletPaid = "Đã thanh toán"
    override val openWallet = "Mở Wallet"
    override val offline = "Ngoại tuyến"
    override val networkLabel = "Mạng"
    override val calendarTodayEmpty = "Hôm nay không có lịch trình nào"
    override val calendarWeekEmpty = "Tuần này không có lịch trình nào"
    override val calendarDayTab = "Ngày"
    override val calendarWeekTab = "Tuần"
    override val calendarTodayBadge = "Hôm nay"
    override val calendarDayFree = "Trống"
    override val calendarAllDay = "Cả ngày"
    override val calendarGrantTitle = "Liên kết Google Calendar"
    override val calendarGrantDesc = "Cấp quyền Lịch để xem thời gian biểu hôm nay trực tiếp trên Island."
    override val calendarGrantBtn = "Cấp quyền Lịch"
    override val calendarOpenApp = "Mở Lịch"
    override val cameraActive = "Camera"
    override val micActive = "Micro"
    override val camAndMicActive = "Cam & Mic"

    override val toastCannotOpenApp: (String) -> String = { pkg -> "Không thể mở ứng dụng ($pkg)" }
    override val toastNoMusicApp = "Không tìm thấy ứng dụng nhạc"
    override val toastAppNotInstalled: (String) -> String = { app -> "Chưa cài $app" }
    override val toastDemoReplySent: (String) -> String = { text -> "Đã gửi trả lời thử: \"$text\"" }
    override val toastReplySent: (String) -> String = { text -> "Đã gửi: $text" }
    override val toastReplyUnsupported = "Ứng dụng này không hỗ trợ trả lời trực tiếp"
    override val toastBrightnessPerm = "Hãy bật 'Cho phép sửa đổi cài đặt hệ thống' để chỉnh độ sáng trên Island"
    override val toastCopiedAdb = "Đã sao chép lệnh ADB"
    override val toastHeadsUpOff = "Đã tắt banner gốc ColorOS"
    override val toastHeadsUpOn = "Đã khôi phục banner gốc ColorOS"
    override val toastNeedAdb = "Cần cấp quyền ADB trước"
    override val restoreNoAdbMsg = "Chưa bật quyền ADB nâng cao nên không có cài đặt hệ thống nào bị thay đổi."
    override val restoreSuccessMsg: (Int) -> String = { v -> "Đã khôi phục nguyên trạng thông báo nổi ColorOS (heads_up = $v)." }
    override val restoreMismatchMsg: (Int) -> String = { v -> "Đã gửi lệnh khôi phục nhưng giá trị đọc lại là $v." }
    override val restoreErrorMsg: (String) -> String = { err -> "Không thể khôi phục tự động: $err. Hãy chạy script restore_oppo_defaults.ps1." }
    override val keepAliveChannelName = "Giữ Dynamic Island hoạt động"
    override val keepAliveChannelDesc = "Giữ Dynamic Island ổn định khi giải phóng bộ nhớ trên ColorOS (im lặng, ẩn khỏi thanh trạng thái)"
    override val keepAliveNotifTitle = "Dynamic Island đang bảo vệ nền"
    override val keepAliveNotifBody = "Chạm để mở cài đặt (có thể ẩn thông báo này trong Cài đặt thông báo)"

    override val themeDark = "Tối"
    override val themeLight = "Sáng"
    override val themeSystem = "Hệ thống"
    override val themeModeDesc = "Áp dụng cho giao diện ứng dụng cài đặt (lớp phủ Dynamic Island luôn giữ nền đen AMOLED #000000 hòa khớp lỗ camera)."
    override val notifAllowlistTitle = "Chỉ hiện thông báo App quan trọng / đã chọn"
    override val notifAllowlistOnDesc = "Đang lọc thông minh: Chỉ các ứng dụng được chọn mới hiện trên Island để tránh làm phiền."
    override val notifAllowlistOffDesc = "Chế độ tất cả app: Mọi ứng dụng (trừ app bị tắt) đều có thể hiện trên Island."
    override val allowedNotifAppsTitle = "Chọn app được phép hiện thông báo"
    override val allowedNotifAppsDesc = "Tùy chọn danh sách app ưu tiên hiển thị trên Island (đã chọn sẵn bộ mặc định)"
    override val allowedNotifDialogTitle = "App được hiện thông báo Island"
    override val allowedNotifDialogDesc = "Chỉ những ứng dụng được tick mới hiển thị popup thông báo trên Dynamic Island"
    override val colAllowNotif = "Cho phép"
    override val weatherToggleTitle = "Thời tiết trực tiếp trên Controls"
    override val weatherToggleDesc = "Hiện icon thời tiết & độ °C kế bên tốc độ mạng và % pin (Lai: Thông báo Weather + Open-Meteo)"
    override val weatherLocationTitle = "Vị trí & Thành phố Thời tiết"
    override val weatherLocationAutoDesc: (String) -> String = { city -> "Vị trí thụ động (0 bật GPS) • Dự phòng: $city" }
    override val weatherLocationCityDesc: (String) -> String = { city -> "Thành phố: $city (không cần quyền Vị trí)" }
    override val weatherDialogTitle = "Nguồn Thời tiết & Thành phố"
    override val weatherDialogDesc = "Ưu tiên đọc thụ động từ app Weather trên máy, dự phòng Open-Meteo (cache 45 phút)"
    override val weatherUseLocTitle = "Tự lấy vị trí gần nhất (Thụ động)"
    override val weatherUseLocGranted = "Đã cấp quyền — chỉ đọc vị trí mạng lưu sẵn (0% hao pin GPS)"
    override val weatherUseLocNeedPerm = "Tùy chọn — bật để xin quyền vị trí gần đúng hoặc chọn thành phố bên dưới"
    override val weatherSearchHint = "Tìm thành phố (VD: Hà Nội, Berlin...)"
    override val weatherSearchBtn = "Tìm"
    override val weatherCurrentCityLabel: (String) -> String = { city -> "Thành phố đang chọn: $city" }
    override val permLocationTitle = "Vị trí gần đúng (Tùy chọn — Thời tiết)"
    override val permLocationDesc = "Tùy chọn để tự nhận diện thời tiết khu vực mà không kích hoạt chip GPS"
    override val autoBrightnessCd = "Bật/Tắt Độ sáng tự động"
    override val brightnessAutoShort = "AUTO"
    override val likeTrackCd = "Thích / Lưu bài hát"
    override val sleepTimerCd = "Hẹn giờ tắt nhạc"
    override val sleepOff = "Tắt"
    override val sleepEndTrack = "Hết bài"
    override val secMusicStudioVisuals = "Hiệu ứng Music Studio"
    override val ambientGlowIntensityLabel = "Độ sáng Ambient Glow"
    override val marqueeSpeedLabel = "Tốc độ chạy chữ Marquee"
    override val lyricsTwoLineTitle = "Chế độ Lyrics 2 dòng"
    override val lyricsTwoLineDesc = "Hiển thị thêm dòng lời kế tiếp mờ nhẹ bên dưới dòng đang hát"

    override val secColorPackFont = "Bảng màu & Phông chữ"
    override val colorPackCatppuccin = "Catppuccin"
    override val colorPackCatppuccinSub = "Mocha / Latte • 9 vùng màu"
    override val colorPackPastelOcean = "Pastel Ocean"
    override val colorPackPastelOceanSub = "Bảng màu cổ điển v4.1"
    override val colorPackDesc = "Áp dụng cho toàn bộ App và các panel Island (trừ panel nhạc luôn lấy màu động theo ảnh bìa album)."
    override val fontIbmPlex = "IBM Plex Sans"
    override val fontBeVietnamPro = "Be Vietnam Pro"
    override val fontSystemDefault = "System"
    override val fontPresetDesc = "Hỗ trợ IBM Plex Sans, Be Vietnam Pro (tối ưu dấu tầng tiếng Việt & Latin) hoặc phông System của máy."
    override val studyFocusSection = "Học tập & Tập trung sâu"
    override val pomodoroSectionLabel = "Đồng hồ Pomodoro"
    override val pomodoroFocusMuteChip = "Chặn popup"
    override val pomodoroCustomTitle = "Tùy chỉnh Pomodoro"
    override val pomodoroFocusMinLabel = "Thời lượng tập trung"
    override val pomodoroBreakMinLabel = "Thời lượng nghỉ ngắn"
    override val pomodoroStartBtn = "Bắt đầu"
    override val pomodoroShort = "Pomodoro"
    override val pomodoroFocusTitle: (Int) -> String = { c -> "Tập trung #$c" }
    override val pomodoroBreakTitle: (Int) -> String = { c -> "Nghỉ ngắn #$c" }
    override val pomodoroSkipToBreak = "Nghỉ"
    override val pomodoroSkipToFocus = "Học tiếp"
    override val pomodoroFocusMuteOn = "Focus Mute BẬT"
    override val pomodoroFocusMuteOff = "Focus Mute TẮT"
    override val pomodoroMutedBadge: (Int) -> String = { n -> "Focus Mute • Đã chặn $n" }
    override val studyPinCardTitle = "Ghim nhanh ghi chú"
    override val studyPinHint = "Ghim công thức, phòng học, việc cần làm..."
    override val studyPinSave = "Ghim"
    override val studyPinClear = "Xóa"
    override val studyPinDoneCd = "Xong & xóa ghi chú"
    override val studyPinAddCd = "Thêm ghi chú ghim"
    override val calendarNextWeekHeader = "Tuần tới"
    override val calendarNextWeekEmpty = "Tuần tới không có lịch trình nào"
    override val calendarOngoingNow = "Đang học"
    override val calendarInMins: (Int) -> String = { m -> "sau ${m}p" }
    override val calendarInHoursMins: (Int, Int) -> String = { h, m -> "sau ${h}g ${m}p" }

    override val colorPackRosePine = "Rosé Pine"
    override val colorPackRosePineSub = "Dusk / Dawn • Ấm dịu"
    override val colorPackNord = "Nord Arctic"
    override val colorPackNordSub = "Bắc Âu tối giản"
    override val colorPackMatcha = "Matcha Sage"
    override val colorPackMatchaSub = "Xanh trà học tập"
    override val colorPackGraphite = "Graphite Pro"
    override val colorPackGraphiteSub = "Đơn sắc tối giản"
    override val bankingAutoResumeTitle = "Tự bật lại sau Tạm ẩn Ngân hàng"
    override val bankingAutoResumeManual = "Thủ công"
    override val bankingAutoResumeDesc = "Tự động gắn lại Dynamic Island sau số phút đã chọn khi tạm ẩn mở ngân hàng để không quên bật lại."
    override val resumeFromBankingCountdown: (String) -> String = { mmss -> "Đang tạm ẩn — Tự bật lại sau $mmss (Chạm để bật)" }
    override val btnExportJson = "Xuất JSON"
    override val btnImportJson = "Nhập JSON"
    override val btnReopenOnboarding = "Mở lại Hướng dẫn thiết lập 3 bước"
    override val toastBackupExportSuccess = "Đã xuất tệp sao lưu JSON"
    override val toastBackupExportFail = "Không thể xuất tệp sao lưu JSON"
    override val toastBackupImportSuccess = "Đã khôi phục toàn bộ cấu hình từ JSON"
    override val toastBackupImportFail = "Tệp JSON không hợp lệ hoặc không đọc được"
    override val chargeLimitAlertTitle = "Cảnh báo ngưỡng sạc bảo vệ Pin"
    override val chargeLimitAlertDesc = "Báo nhẹ trên Island khi đang cắm sạc đạt ngưỡng pin chọn để rút sạc bảo vệ pin (0% chạy nền khi rút sạc)."
    override val toastChargeLimitReached: (Int) -> String = { pct -> "Pin đã đạt $pct% — Có thể rút sạc bảo vệ pin" }
    override val lyricsCacheTitle = "Bộ nhớ đệm Lyrics Offline"
    override val lyricsCacheDesc: (Int, Long) -> String = { count, kb -> "Đã lưu $count bài • ${kb} KB (chạm vào câu hát đang chạy để chép)" }
    override val toastLyricsCacheCleared: (Int) -> String = { n -> "Đã xóa bộ nhớ đệm $n bài hát" }
    override val toastLyricCopied = "Đã sao chép câu hát"
    override val toastSleepTimer30m = "Đã hẹn tắt nhạc sau 30 phút"
    override val toastSleepTimerOff = "Đã tắt hẹn giờ tắt nhạc"
    override val sleepTileShort = "Hẹn ngủ"
    override val quickControlsCustomizeTitle = "Tùy biến 4 nút Quick Controls"
    override val quickControlsCustomizeDesc = "Chọn 4 tiện ích yêu thích nhất hiển thị ở hàng đầu trang Tiện ích"
    override val quickControlsDialogTitle: (Int) -> String = { n -> "Nút Tiện ích nhanh ($n/4)" }
    override val quickControlsDialogDesc = "Chọn đúng 4 hành động (nút Full Mode tự thích ứng khi chạy An toàn Bank)"
    override val quickControlFullModeTag = "Full Mode"
    override val quickControlTorchDesc = "Bật/tắt đèn pin sau (hỗ trợ chỉnh nhiều nấc sáng)"
    override val quickControlPomodoroDesc = "Bắt đầu phiên tập trung Pomodoro kèm Focus Mute"
    override val quickControlTimer5mDesc = "Chạy ngay bộ đếm ngược nhanh 5 phút"
    override val quickControlCalcDesc = "Mở nhanh ứng dụng Máy tính"
    override val quickControlBankDesc = "Tháo hoàn toàn lớp phủ trước khi mở app Ngân hàng"
    override val quickControlSleepDesc = "Bật/tắt hẹn giờ tắt nhạc 30 phút kèm nhỏ dần 5s"
    override val quickControlShotDesc = "Chụp ảnh màn hình (cần chế độ Full Trợ năng)"
    override val quickControlLockDesc = "Khóa màn hình ngay (cần chế độ Full Trợ năng)"
    override val idleModeNet = "Tốc độ mạng"
    override val idleModeWeather = "Thời tiết"
    override val idleModeClock = "Đồng hồ"
    override val dailyFocusShort: (Int, Int) -> String = { s, m -> "${s} phiên • ${m}p" }
    override val dailyFocusBadge: (Int, Int) -> String = { s, m -> "Hôm nay: ${s} phiên • ${m}p" }
    override val onboardingTitle = "Thiết lập Dynamic Island"
    override val onboardingStepOf: (Int, Int) -> String = { cur, tot -> "Bước $cur / $tot" }
    override val onboardingSkip = "Bỏ qua"
    override val onboardingStep1Title = "1. Ngôn ngữ, Bảng màu & Chế độ lớp phủ"
    override val onboardingStep2Title = "2. Cấp 2 quyền cốt lõi"
    override val onboardingStep2Desc = "Cấp 2 quyền bên dưới để Dynamic Island hiển thị mượt mà và đọc nhạc, thông báo."
    override val onboardingStep3Title = "3. Căn chỉnh lỗ Camera & Trải nghiệm"
    override val onboardingStep3Desc = "Kéo nhẹ khoảng cách mép trên khớp lỗ camera rồi bấm thử Dynamic Island trực tiếp."
    override val onboardingTryLiveBtn = "Thử Dynamic Island ngay"
    override val onboardingBack = "Quay lại"
    override val onboardingNext = "Tiếp tục"
    override val onboardingFinish = "Bắt đầu dùng"
    override val permUsageNfcTitle = "8. Bắt hiệu ứng quét NFC không biên lai (Tùy chọn)"
    override val permUsageNfcDesc = "Quyền Usage Access (100% An toàn Bank) giúp kích hoạt sóng NFC trên Island khi quét thẻ Visa xe buýt T10 (0đ)"
    override val walletNfcReadyTitle = "NFC sẵn sàng"
    override val walletTransitTitle = "Quét thẻ NFC • Visa"
    override val walletNfcDone = "Đã quét"
    override val walletNfcVerified = "Đã xác thực"
    override val calendarAddEventCd = "Thêm lịch nhanh"
    override val calendarAddDialogTitle = "Thêm lịch nhanh (Lịch thi)"
    override val calendarEditDialogTitle = "Chỉnh sửa lịch"
    override val calendarAddDialogSub = "Hiển thị gọn 3 nội dung trên Island: Giờ • Tên môn • Phòng thi"
    override val calendarFieldTitleLabel = "Tên môn / Tiêu đề *"
    override val calendarFieldTitleHint = "VD: Thi Giải tích 2, Kinh tế vĩ mô..."
    override val calendarFieldLocationLabel = "Phòng thi / Địa điểm"
    override val calendarFieldLocationHint = "VD: C5-204, Hội trường A..."
    override val calendarFieldDateLabel = "Ngày"
    override val calendarDateToday = "Hôm nay"
    override val calendarDateTomorrow = "Ngày mai"
    override val calendarDatePick = "Chọn ngày"
    override val calendarFieldTimeLabel = "Thời gian"
    override val calendarTimeStartLabel = "Bắt đầu"
    override val calendarTimeEndLabel = "Kết thúc"
    override val calendarFieldDurationLabel = "Thời lượng nhanh"
    override val calendarDurationShort: (Int) -> String = { m -> "${m}p" }
    override val calendarFieldRepeatLabel = "Lặp lại"
    override val calendarRepeatOnce = "1 lần"
    override val calendarRepeatWeekly = "Hàng tuần"
    override val calendarRepeatDaily = "Hàng ngày"
    override val calendarFieldColorLabel = "Màu sắc (Bộ màu app)"
    override val calendarSaveBtn = "Lưu lịch"
    override val calendarDeleteBtn = "Xóa"
    override val calendarSavedListTitle: (Int) -> String = { n -> "Lịch đã thêm ($n)" }
    override val calendarDeleteCustomCd = "Xóa lịch này"
    override val toastCustomEventSaved: (String) -> String = { title -> "Đã lưu vào Lịch: $title" }
    override val toastCustomEventDeleted = "Đã xóa lịch tùy chỉnh"
    override val closePlayerCd = "Đóng trình phát nhạc"
    override val quickStudyPinToggleTitle = "Thanh ghim Quick Study ở Controls"
    override val quickStudyPinToggleDesc = "Hiển thị thanh ghi chú 1 dòng trên trang Controls (tắt mặc định để thanh âm lượng & độ sáng cân đối)"
    override val alarmShort = "Báo thức"
    override val quickControlAlarmDesc = "Mở trình cài Báo thức tích hợp (reo trực tiếp trên Dynamic Island)"
    override val alarmManagerTitle = "Báo thức"
    override val alarmManagerSub = "Hiệu ứng reo trên Dynamic Island — vuốt trái/phải để tắt"
    override val alarmAddBtn = "Thêm báo thức"
    override val alarmTestRingBtn = "Thử reo"
    override val alarmLabelField = "Tên báo thức (Tùy chọn)"
    override val alarmLabelHint = "VD: Dậy đi thi, Học bài..."
    override val alarmDefaultLabel = "Báo thức"
    override val alarmDemoLabel = "Báo thức mẫu"
    override val alarmRepeatOnce = "1 lần"
    override val alarmRepeatWeekdays = "T2–T6"
    override val alarmRepeatEveryday = "Hàng ngày"
    override val alarmWeekdayShorts = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    override val alarmRingtoneLabel = "Nhạc chuông"
    override val alarmRingtoneDefault = "Nhạc chuông báo thức mặc định"
    override val alarmChooseRingtone = "Chọn"
    override val alarmVibrateLabel = "Rung khi báo thức"
    override val alarmSaveBtn = "Lưu báo thức"
    override val alarmSnooze5m = "+5p"
    override val alarmDismissAction = "Tắt"
    override val alarmSwipeToDismiss = "Vuốt trái hoặc phải để tắt"
    override val alarmFeatureDesc = "Cài báo thức chính xác theo thứ, nhạc chuông, rung & hiệu ứng reo vuốt tắt trên Island"
    override val alarmActiveCountBadge: (Int) -> String = { n -> if (n > 0) "$n bật" else "Tắt" }
    override val toastAlarmSaved: (String) -> String = { t -> "Đã đặt báo thức lúc $t" }
    override val toastAlarmDeleted = "Đã xóa báo thức"
    override val toastAlarmDismissed = "Đã tắt báo thức"
    override val toastAlarmSnoozed: (Int) -> String = { m -> "Báo lại sau ${m} phút" }
    override val btnCopyDiagLog = "Sao chép nhật ký lỗi (ẩn dữ liệu riêng)"
    override val toastDiagLogCopied: (Int) -> String = { n -> "Đã sao chép nhật ký chẩn đoán ($n mục)" }
    override val calendarSyncTargetLabel = "Lưu vào Lịch"
    override val calendarSyncGoogleBadge = "Google Calendar"
    override val calendarSyncLocalBadge = "Chỉ lưu cục bộ"
    override val calendarWritePermBanner = "Cấp quyền ghi Lịch để đồng bộ trực tiếp sự kiện lên Google Calendar"
    override val calendarGrantWriteBtn = "Cấp quyền ghi"
    override val calendarFallbackInsertBtn = "Mở Google Calendar"
    override val calendarReminderLabel = "Nhắc trước"
    override val calendarReminderOff = "Tắt"
    override val calendarReminderMins: (Int) -> String = { m -> if (m >= 60) "${m / 60}g" else "${m}p" }
    override val calendarRecurringWarn = "Sửa hoặc xóa sẽ áp dụng cho cả chuỗi sự kiện lặp trên Google Calendar"
    override val calendarMigrateBanner: (Int) -> String = { n -> "Có $n lịch cục bộ cũ — đồng bộ lên Google Calendar ngay" }
    override val calendarMigrateBtn = "Đồng bộ hết"
    override val toastCalendarSynced: (String) -> String = { title -> "Đã lưu lên Google Calendar: $title" }
    override val toastCalendarUpdated: (String) -> String = { title -> "Đã cập nhật Google Calendar: $title" }
    override val toastCalendarDeleted = "Đã xóa khỏi Google Calendar"
    override val toastCalendarSyncFail = "Không thể ghi vào Google Calendar"
    override val toastCalendarMigrated: (Int) -> String = { n -> "Đã đồng bộ $n lịch cũ lên Google Calendar" }
    override val alarmTargetSystem = "Đồng hồ hệ thống"
    override val alarmTargetIsland = "Báo thức Island"
    override val alarmTargetSystemHint = "Tạo thẳng vào Đồng hồ OPPO (hỗ trợ báo thức tắt nguồn & hiệu ứng P0 trên Island)"
    override val alarmTargetIslandHint = "Quản lý danh sách bật/tắt/sửa ngay trong Island với dịch vụ reo tích hợp"
    override val alarmOpenNativeClockBtn = "Mở Đồng hồ gốc"
    override val toastSystemAlarmSent: (String) -> String = { t -> "Đã đặt báo thức $t vào Đồng hồ hệ thống" }
    override val toastSystemAlarmFail = "Không tìm thấy ứng dụng Đồng hồ hệ thống"
    override val queueUnsupportedHint = "Ứng dụng nhạc này không xuất danh sách chờ lên hệ thống"
    override val vnLiveActivitiesTitle = "Live Activities VN (Grab • Xanh SM • Be • Shopee)"
    override val vnLiveActivitiesDesc = "Hiển thị biển số xe, thời gian tới (ETA) & trạng thái giao hàng ngay trên viên thuốc P2 và Split Bubble"
    override val smartOtpTitle = "Chép nhanh mã OTP 1 chạm"
    override val smartOtpDesc = "Tự bắt mã OTP 4–8 số để sao chép 1 chạm (ẩn khỏi lịch sử bàn phím Android 13+, bỏ qua app đang khóa App-Lock)"
    override val otpCopyBtn: (String) -> String = { code -> "Chép $code" }
    override val toastOtpCopied = "Đã sao chép OTP (ẩn khỏi lịch sử clipboard)"
    override val bankingAutoTitle = "Tự ẩn Bank qua ColorOS Routines / Tasker"
    override val bankingAutoDesc = "0% hao pin nền: tự động tháo lớp phủ khi mở app Ngân hàng bằng Broadcast có mã bảo vệ cục bộ"
    override val bankingAutoTokenLabel = "Mã bảo vệ cục bộ"
    override val bankingAutoCopySetupBtn = "Sao chép cấu hình Broadcast"
    override val toastBankingAutoCopied = "Đã sao chép hướng dẫn Broadcast Banking Auto-Pause"
}

fun stringsFor(language: AppLanguage): IslandStrings = when (language) {
    AppLanguage.EN_US -> EnUsStrings
    AppLanguage.VI -> ViStrings
    AppLanguage.DE -> DeStrings
}

val LocalIslandStrings = staticCompositionLocalOf<IslandStrings> { EnUsStrings }
