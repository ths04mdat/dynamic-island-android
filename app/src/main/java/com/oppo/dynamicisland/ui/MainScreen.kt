package com.oppo.dynamicisland.ui

import android.content.Context
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import com.oppo.dynamicisland.ui.icons.ChalkIcons
import com.oppo.dynamicisland.ui.theme.LocalIslandDisplayFontFamily
import com.oppo.dynamicisland.ui.theme.chalkDashedBorder
import com.oppo.dynamicisland.ui.theme.chalkDustOverlay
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.oppo.dynamicisland.ui.screens.StatusDot
import com.oppo.dynamicisland.ui.screens.SystemTab
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TactileBentoCanvas
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.tactilePressClickable
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.ZoneTime
import com.oppo.dynamicisland.ui.theme.ZoneWeather
import com.oppo.dynamicisland.ui.theme.blendColor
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
    val deviceModelLabel = remember { DeviceOemProfile.deviceDisplayName }
    val versionHzBadge = remember(context) {
        "v${BuildConfig.VERSION_NAME} · ${DeviceOemProfile.getRefreshRateHz(context)}Hz"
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
        val activeTabZoneAccent = when (selectedTab) {
            0 -> ZoneSystem
            1 -> ZoneComms
            2 -> ZoneStyle
            else -> ZoneEnergy
        }
        val backdropSecondaryGlow = when (selectedTab) {
            0 -> ZoneTime
            1 -> ZoneComms
            2 -> ZoneStyle
            else -> ZoneEnergy
        }
        val islandLiveStatusColor = when {
            uiState.isBankingPaused -> ZoneBright
            uiState.serviceConnected && prefs.masterEnabled -> ZoneEnergy
            else -> OppoTextSecondary.copy(alpha = 0.5f)
        }
        val isIslandRunning = uiState.serviceConnected && prefs.masterEnabled && !uiState.isBankingPaused

        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Flat 100% opaque Tactile Bento Canvas (0 radial draws -> 0% GPU overdraw at 120Hz)
            TactileBentoCanvas()

            // 2. Main Foreground Layout (Tactile Top Header + Animated Tab Canvas)
            Column(modifier = Modifier.fillMaxSize()) {
                TactileTopHeader(
                    title = tabTitle,
                    deviceModel = deviceModelLabel,
                    versionHzBadge = versionHzBadge,
                    accent = activeTabZoneAccent,
                    isIslandRunning = isIslandRunning,
                    liveStatusColor = islandLiveStatusColor,
                    themeMode = prefs.appThemeMode,
                    appLanguage = prefs.appLanguage,
                    onSelectThemeMode = { mode -> scope.launch { prefsRepo.setAppThemeMode(mode) } },
                    onSelectLanguage = { lang -> scope.launch { prefsRepo.setAppLanguage(lang) } }
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Crossfade(
                        targetState = selectedTab,
                        animationSpec = tween(durationMillis = 190),
                        label = "mainTabCrossfade"
                    ) { tab ->
                        when (tab) {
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
                                onSetIdleBorderColorMode = { mode -> scope.launch { prefsRepo.setIdleBorderColorMode(mode) } },
                                onSetIdleBorderWidthDp = { w -> scope.launch { prefsRepo.setIdleBorderWidthDp(w) } },
                                onSetIdleBorderBrightness = { b -> scope.launch { prefsRepo.setIdleBorderBrightness(b) } },
                                onSetIdleBorderRainbowAnimated = { anim -> scope.launch { prefsRepo.setIdleBorderRainbowAnimated(anim) } },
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
                            else -> SystemTab(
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

            // 3. Floating Opaque 4-Station Chalk Dock with bottom matte fade scrim so scrolled content never clashes underneath
            val dockScrimBg = LocalIslandZoneColors.current.bg
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to dockScrimBg.copy(alpha = 0.88f),
                            1.0f to dockScrimBg
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                TactileBottomDock(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
            }
        }
    }
}

@Composable
private fun TactileTopHeader(
    title: String,
    deviceModel: String,
    versionHzBadge: String,
    accent: Color,
    isIslandRunning: Boolean,
    liveStatusColor: Color,
    themeMode: AppThemeMode,
    appLanguage: AppLanguage,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val tokens = TactileSurfaceTokens.resolve(palette, accent)
    val pillFill = tokens.cardSurface
    val capsuleShape = CircleShape

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tokens.canvasBg)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Mini-Island Emblem + Full Tab Title + Compact Version/Hz Pill (0% truncation on 360dp!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF000000))
                        .chalkDashedBorder(
                            color = accent.copy(alpha = 0.62f),
                            cornerRadius = 999.dp,
                            strokeWidth = 1.25.dp,
                            dashOn = 4.5.dp,
                            dashOff = 3.dp
                        )
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF121520))
                    )
                    StatusDot(active = isIslandRunning, activeColor = liveStatusColor)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = title,
                    fontFamily = LocalIslandDisplayFontFamily.current,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    letterSpacing = 0.25.sp,
                    color = OppoTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.zoneBadgeBg)
                    .chalkDashedBorder(
                        color = accent.copy(alpha = 0.48f),
                        cornerRadius = 999.dp,
                        strokeWidth = 1.15.dp,
                        dashOn = 4.5.dp,
                        dashOff = 3.dp
                    )
                    .padding(horizontal = 8.5.dp, vertical = 3.5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = ChalkIcons.TrainBadge,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = versionHzBadge,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Row 2: Device Model (full width) + Full Theme (3 buttons) & Language (EN|VI|DE) Capsules
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = deviceModel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(capsuleShape)
                        .background(pillFill)
                        .chalkDashedBorder(
                            color = tokens.chalkBorder,
                            cornerRadius = 999.dp,
                            strokeWidth = 1.1.dp,
                            dashOn = 4.dp,
                            dashOff = 3.dp
                        )
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple(AppThemeMode.DARK, ChalkIcons.DarkMode, s.themeDark),
                        Triple(AppThemeMode.LIGHT, ChalkIcons.LightMode, s.themeLight),
                        Triple(AppThemeMode.SYSTEM, ChalkIcons.BrightnessAuto, s.themeSystem)
                    ).forEach { (mode, icon, cd) ->
                        val selected = themeMode == mode
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) OppoEmerald else Color.Transparent)
                                .clickable(role = Role.RadioButton) { onSelectThemeMode(mode) }
                                .padding(horizontal = 6.5.dp, vertical = 5.dp),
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

                Row(
                    modifier = Modifier
                        .clip(capsuleShape)
                        .background(pillFill)
                        .chalkDashedBorder(
                            color = tokens.chalkBorder,
                            cornerRadius = 999.dp,
                            strokeWidth = 1.1.dp,
                            dashOn = 4.dp,
                            dashOff = 3.dp
                        )
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = appLanguage == lang
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) OppoEmerald else Color.Transparent)
                                .clickable(role = Role.RadioButton) { onSelectLanguage(lang) }
                                .padding(horizontal = 6.5.dp, vertical = 4.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.shortBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) OppoOnPrimary else OppoTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class DockTabSpec(
    val index: Int,
    val icon: ImageVector,
    val label: String,
    val accent: Color
)

@Composable
private fun TactileBottomDock(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val tabs = listOf(
        DockTabSpec(0, ChalkIcons.Home, s.tabHome, ZoneSystem),
        DockTabSpec(1, ChalkIcons.Widgets, s.tabFeatures, ZoneEnergy),
        DockTabSpec(2, ChalkIcons.Tune, s.tabAppearance, ZoneComms),
        DockTabSpec(3, ChalkIcons.PhoneAndroid, s.tabSystem, ZoneWeather)
    )
    val activeAccent = tabs.getOrNull(selectedTab)?.accent ?: ZoneSystem
    val dockTokens = TactileSurfaceTokens.resolve(palette, activeAccent)
    val dockCorner = 28.dp
    val dockShape = RoundedCornerShape(dockCorner)
    val railDash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(dockTokens.dockSurface)
            .chalkDustOverlay(alpha = dockTokens.chalkDustAlpha, tint = palette.textPrimary)
            .chalkDashedBorder(
                color = dockTokens.chalkBorder,
                cornerRadius = dockCorner,
                strokeWidth = 1.5.dp
            )
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        // Subtle dashed railway track connecting the 4 ToQGer stations
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 32.dp)
                .padding(top = 20.dp)
        ) {
            drawLine(
                color = palette.textPrimary.copy(alpha = 0.10f),
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = railDash
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.index
                val tabTokens = TactileSurfaceTokens.resolve(palette, tab.accent)
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) tabTokens.tileSelected else Color.Transparent,
                    animationSpec = tween(200),
                    label = "dockPill_${tab.index}"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (isSelected) tab.accent else OppoTextSecondary,
                    animationSpec = tween(200),
                    label = "dockTint_${tab.index}"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(pillBg)
                        .semantics {
                            selected = isSelected
                            contentDescription = tab.label
                        }
                        .tactilePressClickable(pressedScale = 0.95f, role = Role.Tab) { onSelectTab(tab.index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 20.dp, height = 2.5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) tab.accent else Color.Transparent)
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
