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

    // Liquid Glass UI/UX & 9-Zone Semantic Legend
    val zoneMapTitle: String
    val zoneMapSubtitle: String
    val zoneNames: List<String>
    val zoneRoles: List<String>
    val zoneMapMediaExemptNote: String
    val telemetryHostLabel: String
    val telemetryThemeLabel: String
    val telemetryPermsLabel: String
    val telemetryReady: String
    val telemetryNeedsSetup: (Int) -> String
    val homeLivePreviewHint: String
    val permsProgressBadge: (Int, Int) -> String
    val bankingEnvReady: String
    val bankingEnvAction: String
    val notifDurationTitle: String
    val notifDurationDesc: String
    val idleBorderTitle: String
    val idleBorderOff: String
    val idleBorderRainbow: String
    val idleBorderWidthLabel: String
    val idleBorderBrightnessLabel: String
    val idleBorderRainbowAnimTitle: String
    val idleBorderRainbowAnimDesc: String

    fun powerModeLabel(mode: PowerMode): String = when (mode) {
        PowerMode.ECO -> powerEco
        PowerMode.BALANCED -> powerBalanced
        PowerMode.SMOOTH -> powerSmooth
    }
}


fun stringsFor(language: AppLanguage): IslandStrings = when (language) {
    AppLanguage.EN_US -> EnUsStrings
    AppLanguage.VI -> ViStrings
    AppLanguage.DE -> DeStrings
}

val LocalIslandStrings = staticCompositionLocalOf<IslandStrings> { EnUsStrings }
