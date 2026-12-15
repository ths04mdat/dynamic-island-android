package com.oppo.dynamicisland.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.AppThemeMode
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.core.settings.SafeSettingsManager
import com.oppo.dynamicisland.core.util.DeviceOemProfile
import com.oppo.dynamicisland.service.IslandAccessibilityService
import com.oppo.dynamicisland.service.IslandKeepAliveService
import com.oppo.dynamicisland.ui.screens.AppearanceTab
import com.oppo.dynamicisland.ui.screens.HomeTab
import com.oppo.dynamicisland.ui.screens.ModulesTab
import com.oppo.dynamicisland.ui.screens.SystemTab
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.util.PermissionChecker
import kotlinx.coroutines.launch

data class PermissionSnapshot(
    val overlay: Boolean = false,
    val accessibility: Boolean = false,
    val notification: Boolean = false,
    val battery: Boolean = false,
    val bluetooth: Boolean = false,
    val writeSettings: Boolean = false,
    val calendar: Boolean = false,
    val location: Boolean = false,
    val usageAccess: Boolean = false,
    val writeSecure: Boolean = false,
    val devModeEnabled: Boolean = false,
    val usbDebuggingEnabled: Boolean = false,
    val systemHeadsUpValue: Int = 1,
    val fingerprintSoundDisabled: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    coordinator: IslandStateCoordinator,
    prefsRepo: PreferencesRepository,
    safeSettingsManager: SafeSettingsManager,
    openQuickAppsRequest: Boolean = false,
    onConsumeQuickAppsRequest: () -> Unit = {},
    openAddCalendarRequest: Boolean = false,
    editCalendarEventId: Long = 0L,
    editSystemCalendarEventId: Long = 0L,
    calendarPermRevision: Int = 0,
    onDismissAddCalendarRequest: () -> Unit = {},
    openAlarmManagerRequest: Boolean = false,
    onOpenAlarmManagerRequest: () -> Unit = {},
    onDismissAlarmManagerRequest: () -> Unit = {},
    onRequestBluetoothPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onExportSettingsJson: () -> Unit,
    onImportSettingsJson: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val uiState by coordinator.uiState.collectAsState()
    val prefs = uiState.preferences
    val s = remember(prefs.appLanguage) { stringsFor(prefs.appLanguage) }
    val deviceSubtitle = remember(context) {
        "${DeviceOemProfile.deviceDisplayName} • ${DeviceOemProfile.getRefreshRateHz(context)}Hz • v${BuildConfig.VERSION_NAME}"
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var permSnap by remember { mutableStateOf(readPermissions(context, safeSettingsManager)) }
    var showOnboardingManually by remember { mutableStateOf(false) }

    if (openQuickAppsRequest && selectedTab != 1) {
        selectedTab = 1
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permSnap = readPermissions(context, safeSettingsManager)
                coordinator.refreshLyricsCacheStats()
                coordinator.refreshNextSystemAlarm()
                if (permSnap.calendar) {
                    coordinator.refreshCalendarToday()
                }
                val st = coordinator.uiState.value
                if (st.preferences.masterEnabled && !st.accessibilityConnected && permSnap.overlay) {
                    IslandKeepAliveService.start(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    CompositionLocalProvider(LocalIslandStrings provides s) {
        if (!prefs.onboardingCompleted || showOnboardingManually) {
            OnboardingDialog(
                prefs = prefs,
                permSnap = permSnap,
                onSelectLanguage = { lang -> scope.launch { prefsRepo.setAppLanguage(lang) } },
                onSelectColorPack = { pack -> scope.launch { prefsRepo.setAppColorPack(pack) } },
                onSelectHostMode = { mode -> scope.launch { prefsRepo.setOverlayHostMode(mode) } },
                onUpdateOffsetY = { y ->
                    scope.launch {
                        prefsRepo.updateCalibration { cal ->
                            cal.copy(
                                home = cal.home.copy(
                                    idleOffsetYDp = y,
                                    compactOffsetYDp = y,
                                    notifOffsetYDp = y,
                                    systemOffsetYDp = y,
                                    expandedOffsetYDp = y
                                )
                            )
                        }
                    }
                },
                onTestIslandNow = {
                    if (PermissionChecker.canDrawOverlays(context) && !uiState.accessibilityConnected) {
                        IslandKeepAliveService.start(context)
                    }
                    coordinator.toggleDemoMedia()
                },
                onComplete = {
                    showOnboardingManually = false
                    scope.launch { prefsRepo.setOnboardingCompleted(true) }
                }
            )
        }

        if (openAddCalendarRequest) {
            QuickCalendarEventDialog(
                appLanguage = prefs.appLanguage,
                calendarProvider = coordinator.calendarProvider,
                defaultWriteCalendarId = prefs.defaultWriteCalendarId,
                calendarPermRevision = calendarPermRevision,
                existingEvents = prefs.customCalendarEvents,
                initialEditEventId = editCalendarEventId,
                initialEditSystemEventId = editSystemCalendarEventId,
                onRequestCalendarWritePermission = onRequestCalendarPermission,
                onSaveSystemEvent = { input, sysEditId -> coordinator.saveSystemCalendarEvent(input, sysEditId) },
                onDeleteSystemEvent = { sysId -> coordinator.deleteSystemCalendarEvent(sysId) },
                onMigrateLegacyEvents = { targetCalId -> coordinator.migrateLegacyCalendarEventsToGoogle(targetCalId) },
                onSaveEvent = { ev -> coordinator.saveCustomCalendarEvent(ev) },
                onDeleteEvent = { id -> coordinator.deleteCustomCalendarEvent(id) },
                onDismiss = onDismissAddCalendarRequest
            )
        }

        if (openAlarmManagerRequest) {
            AlarmManagerDialog(
                alarms = prefs.customAlarms,
                defaultSaveToSystemClock = prefs.alarmSaveToSystemClock,
                onChangeSaveToSystemClock = { useSystem ->
                    scope.launch { prefsRepo.setAlarmSaveToSystemClock(useSystem) }
                },
                onSystemAlarmChanged = { coordinator.refreshNextSystemAlarm() },
                onSaveAlarm = { alarm -> coordinator.saveCustomAlarm(alarm) },
                onToggleAlarm = { id, enabled -> coordinator.toggleCustomAlarm(id, enabled) },
                onDeleteAlarm = { id -> coordinator.deleteCustomAlarm(id) },
                onTestRinging = { coordinator.triggerDemoAlarmRinging() },
                onDismiss = onDismissAlarmManagerRequest
            )
        }

        val tabTitle = when (selectedTab) {
            0 -> s.topBarHome
            1 -> s.topBarFeatures
            2 -> s.topBarAppearance
            else -> s.topBarSystem
        }

        Scaffold(
            containerColor = OppoBg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = tabTitle,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = deviceSubtitle,
                                fontSize = 11.sp,
                                color = OppoEmerald
                            )
                        }
                    },
                    actions = {
                        // 1-Tap Dark / Light / System Icon Toggle (matching EN | VI pill aesthetic!)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(OppoSurface)
                                .border(1.dp, OppoSurfaceVariant, RoundedCornerShape(12.dp))
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple(AppThemeMode.DARK, Icons.Rounded.DarkMode, s.themeDark),
                                Triple(AppThemeMode.LIGHT, Icons.Rounded.LightMode, s.themeLight),
                                Triple(AppThemeMode.SYSTEM, Icons.Rounded.BrightnessAuto, s.themeSystem)
                            ).forEach { (mode, icon, cd) ->
                                val selected = prefs.appThemeMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) OppoEmerald else Color.Transparent)
                                        .clickable { scope.launch { prefsRepo.setAppThemeMode(mode) } }
                                        .padding(horizontal = 6.dp, vertical = 4.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = cd,
                                        tint = if (selected) OppoOnPrimary else OppoTextSecondary,
                                        modifier = Modifier.size(13.5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // 1-Tap EN / VI / DE Quick Language Toggle in Top Bar
                        Row(
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(OppoSurface)
                                .border(1.dp, OppoSurfaceVariant, RoundedCornerShape(12.dp))
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = prefs.appLanguage == lang
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) OppoEmerald else Color.Transparent)
                                        .clickable { scope.launch { prefsRepo.setAppLanguage(lang) } }
                                        .padding(horizontal = 5.5.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.shortBadge,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) OppoOnPrimary else OppoTextSecondary
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = OppoBg)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = OppoSurface) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        label = { Text(s.tabHome, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Widgets, contentDescription = null) },
                        label = { Text(s.tabFeatures, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                        label = { Text(s.tabAppearance, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                        label = { Text(s.tabSystem, fontSize = 11.sp) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeTab(
                        uiState = uiState,
                        permSnap = permSnap,
                        coordinator = coordinator,
                        onToggleMaster = { enabled ->
                            scope.launch {
                                prefsRepo.setMasterEnabled(enabled)
                                if (enabled && !uiState.accessibilityConnected && PermissionChecker.canDrawOverlays(context)) {
                                    IslandKeepAliveService.start(context)
                                }
                            }
                        },
                        onSaveStudyPin = { text -> coordinator.saveQuickStudyPin(text) },
                        onClearStudyPin = { coordinator.clearQuickStudyPin() },
                        onUpdatePomodoroDurations = { focusMin, breakMin ->
                            scope.launch { prefsRepo.setPomodoroDurations(focusMin, breakMin) }
                        },
                        onTogglePomodoroFocusMute = { enabled ->
                            scope.launch { prefsRepo.setPomodoroFocusMuteEnabled(enabled) }
                        },
                        onGoToSystemTab = { selectedTab = 3 }
                    )
                    1 -> ModulesTab(
                        prefs = prefs,
                        uiState = uiState,
                        hasLocationPermission = permSnap.location,
                        coordinator = coordinator,
                        prefsRepo = prefsRepo,
                        openQuickAppsImmediately = openQuickAppsRequest,
                        onQuickAppsOpened = onConsumeQuickAppsRequest,
                        onOpenAlarmManager = onOpenAlarmManagerRequest,
                        onRequestLocationPermission = onRequestLocationPermission
                    )
                    2 -> AppearanceTab(
                        prefs = prefs,
                        isExpanded = uiState.isExpanded,
                        onUpdateCalibration = { transform -> scope.launch { prefsRepo.updateCalibration(transform) } },
                        onToggleAlwaysOn = { enabled -> scope.launch { prefsRepo.setAlwaysOnPill(enabled) } },
                        onSetAmbientGlowIntensity = { intensity -> scope.launch { prefsRepo.setAmbientGlowIntensity(intensity) } },
                        onSetMarqueeSpeed = { speed -> scope.launch { prefsRepo.setMarqueeSpeedDp(speed) } },
                        onSetLyricsTwoLine = { twoLine -> scope.launch { prefsRepo.setLyricsTwoLineMode(twoLine) } },
                        onToggleSizingPreview = { coordinator.toggleExpandForSizingPreview() },
                        onTestNotif = { coordinator.triggerDemoNotification() },
                        onTestMedia = { coordinator.toggleDemoMedia() },
                        onTestSplit = { coordinator.triggerDemoSplitIsland() },
                        onTestCharge = { coordinator.triggerDemoSuperVooc() },
                        onTestWallet = { coordinator.triggerDemoWalletPayment() },
                        onTestUnlock = { coordinator.onDeviceUnlocked(forceImmediate = true) },
                        onTestEarbuds = { coordinator.triggerDemoBluetooth() },
                        onTestSilent = { coordinator.triggerDemoRinger(RingerModeType.SILENT) }
                    )
                    3 -> SystemTab(
                        prefs = prefs,
                        uiState = uiState,
                        permSnap = permSnap,
                        safeSettingsManager = safeSettingsManager,
                        onSelectLanguage = { lang -> scope.launch { prefsRepo.setAppLanguage(lang) } },
                        onSelectThemeMode = { mode -> scope.launch { prefsRepo.setAppThemeMode(mode) } },
                        onSelectColorPack = { pack -> scope.launch { prefsRepo.setAppColorPack(pack) } },
                        onSelectFontPreset = { preset -> scope.launch { prefsRepo.setAppFontPreset(preset) } },
                        onSelectBankingAutoResume = { mins -> scope.launch { prefsRepo.setBankingAutoResumeMinutes(mins) } },
                        onToggleBankingAutomation = { enabled -> scope.launch { prefsRepo.setBankingAutomationEnabled(enabled) } },
                        onExportSettingsJson = onExportSettingsJson,
                        onImportSettingsJson = onImportSettingsJson,
                        onReopenOnboarding = { showOnboardingManually = true },
                        onSelectOverlayHostMode = { mode ->
                            scope.launch {
                                prefsRepo.setOverlayHostMode(mode)
                                if (mode == OverlayHostMode.BANKING_SAFE) {
                                    if (PermissionChecker.canDrawOverlays(context)) {
                                        IslandKeepAliveService.start(context)
                                    } else {
                                        PermissionChecker.openOverlayPermissionSettings(context)
                                    }
                                    if (PermissionChecker.isAccessibilityEnabled(context)) {
                                        if (!IslandAccessibilityService.requestDisableSelf()) {
                                            PermissionChecker.openAccessibilitySettings(context)
                                        }
                                    }
                                } else {
                                    if (!PermissionChecker.isAccessibilityEnabled(context)) {
                                        PermissionChecker.openAccessibilitySettings(context)
                                    }
                                }
                                permSnap = readPermissions(context, safeSettingsManager)
                            }
                        },
                        onDisableAccessibilityNow = {
                            if (!IslandAccessibilityService.requestDisableSelf()) {
                                PermissionChecker.openAccessibilitySettings(context)
                            }
                            if (PermissionChecker.canDrawOverlays(context)) {
                                IslandKeepAliveService.start(context)
                            }
                            permSnap = readPermissions(context, safeSettingsManager)
                        },
                        onRequestBluetooth = onRequestBluetoothPermission,
                        onRequestCalendar = onRequestCalendarPermission,
                        onRequestLocation = onRequestLocationPermission,
                        onRefreshPermissions = { permSnap = readPermissions(context, safeSettingsManager) }
                    )
                }
            }
        }
    }
}

private fun readPermissions(
    context: Context,
    safeSettingsManager: SafeSettingsManager
): PermissionSnapshot {
    return PermissionSnapshot(
        overlay = PermissionChecker.canDrawOverlays(context),
        accessibility = PermissionChecker.isAccessibilityEnabled(context),
        notification = PermissionChecker.isNotificationListenerEnabled(context),
        battery = PermissionChecker.isIgnoringBatteryOptimizations(context),
        bluetooth = PermissionChecker.isBluetoothConnectGranted(context),
        writeSettings = PermissionChecker.canWriteSystemSettings(context),
        calendar = PermissionChecker.isCalendarPermissionGranted(context),
        location = PermissionChecker.isCoarseLocationGranted(context),
        usageAccess = PermissionChecker.isUsageAccessGranted(context),
        writeSecure = safeSettingsManager.hasWriteSecureSettingsPermission(),
        devModeEnabled = PermissionChecker.isDeveloperOptionsEnabled(context),
        usbDebuggingEnabled = PermissionChecker.isUsbDebuggingEnabled(context),
        systemHeadsUpValue = safeSettingsManager.getCurrentSystemHeadsUpValue(),
        fingerprintSoundDisabled = safeSettingsManager.isFingerprintUnlockSoundDisabled()
    )
}
