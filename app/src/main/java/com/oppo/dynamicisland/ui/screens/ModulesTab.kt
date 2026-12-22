package com.oppo.dynamicisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AppBlocking
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.IdlePillInfoMode
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.IslandUiState
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.ui.AllowedNotifAppsPickerDialog
import com.oppo.dynamicisland.ui.AppBlacklistDialog
import com.oppo.dynamicisland.ui.FloatingAppsPickerDialog
import com.oppo.dynamicisland.ui.QuickAppsPickerDialog
import com.oppo.dynamicisland.ui.QuickControlsPickerDialog
import com.oppo.dynamicisland.ui.WeatherCityPickerDialog
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LiquidGlassZoneBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneAudio
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.ZoneTime
import com.oppo.dynamicisland.ui.theme.ZoneWeather
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ModulesTab(
    prefs: IslandPreferences,
    uiState: IslandUiState,
    hasLocationPermission: Boolean,
    coordinator: IslandStateCoordinator,
    prefsRepo: PreferencesRepository,
    openQuickAppsImmediately: Boolean = false,
    onQuickAppsOpened: () -> Unit = {},
    onOpenAlarmManager: () -> Unit = {},
    onRequestLocationPermission: () -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val scope = rememberCoroutineScope()
    var showBlacklistDialog by remember { mutableStateOf(false) }
    var showAllowedNotifDialog by remember { mutableStateOf(false) }
    var showFloatingAppsDialog by remember { mutableStateOf(false) }
    var showWeatherDialog by remember { mutableStateOf(false) }
    var showQuickControlsDialog by remember { mutableStateOf(false) }
    var showQuickAppsDialog by remember { mutableStateOf(openQuickAppsImmediately) }

    LaunchedEffect(Unit) {
        coordinator.refreshLyricsCacheStats()
    }

    if (showQuickControlsDialog) {
        QuickControlsPickerDialog(
            selectedSlots = prefs.quickControlSlots,
            isAccessibilityActive = uiState.accessibilityConnected,
            onSaveSlots = { slots -> scope.launch { prefsRepo.setQuickControlSlots(slots) } },
            onDismiss = { showQuickControlsDialog = false }
        )
    }

    if (openQuickAppsImmediately && !showQuickAppsDialog) {
        showQuickAppsDialog = true
        onQuickAppsOpened()
    }

    if (showQuickAppsDialog) {
        QuickAppsPickerDialog(
            selectedPackages = prefs.quickLaunchPackages,
            onTogglePackage = { pkg -> scope.launch { prefsRepo.toggleQuickLaunchPackage(pkg) } },
            onDismiss = {
                showQuickAppsDialog = false
                onQuickAppsOpened()
            }
        )
    }

    if (showBlacklistDialog) {
        AppBlacklistDialog(
            hiddenInAppPackages = prefs.hiddenInAppPackages,
            mutedNotificationPackages = prefs.mutedNotificationPackages,
            sensitiveNotificationPackages = prefs.sensitiveNotificationPackages,
            onToggleHideInApp = { pkg -> scope.launch { prefsRepo.toggleHiddenInAppPackage(pkg) } },
            onToggleMuteNotif = { pkg -> scope.launch { prefsRepo.toggleMutedNotificationPackage(pkg) } },
            onToggleSensitiveNotif = { pkg -> scope.launch { prefsRepo.toggleSensitiveNotificationPackage(pkg) } },
            onDismiss = { showBlacklistDialog = false }
        )
    }

    if (showAllowedNotifDialog) {
        AllowedNotifAppsPickerDialog(
            selectedPackages = prefs.allowedNotificationPackages,
            onTogglePackage = { pkg -> scope.launch { prefsRepo.toggleAllowedNotificationPackage(pkg) } },
            onResetDefault = { scope.launch { prefsRepo.resetAllowedNotificationPackagesToDefault() } },
            onDismiss = { showAllowedNotifDialog = false }
        )
    }

    if (showFloatingAppsDialog) {
        FloatingAppsPickerDialog(
            selectedPackages = prefs.floatingWindowPackages,
            onTogglePackage = { pkg -> scope.launch { prefsRepo.toggleFloatingWindowPackage(pkg) } },
            onResetDefault = { scope.launch { prefsRepo.resetFloatingWindowPackagesToDefault() } },
            onDismiss = { showFloatingAppsDialog = false }
        )
    }

    if (showWeatherDialog) {
        WeatherCityPickerDialog(
            currentCityName = prefs.weatherCityName,
            useDeviceLocation = prefs.weatherUseDeviceLocation,
            hasLocationPermission = hasLocationPermission,
            weatherProvider = coordinator.weatherProvider,
            onToggleUseLocation = { useLoc ->
                scope.launch {
                    prefsRepo.setWeatherUseDeviceLocation(useLoc)
                    coordinator.refreshWeatherOnDemand(force = true)
                }
            },
            onRequestLocationPermission = onRequestLocationPermission,
            onSelectCity = { name, lat, lon ->
                scope.launch {
                    prefsRepo.setWeatherCity(name, lat, lon)
                    coordinator.refreshWeatherOnDemand(force = true)
                }
            },
            onDismiss = { showWeatherDialog = false }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = FloatingDockBottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Battery & Performance (Zone 6 Energy + Zone 2 Audio Cache)
        item {
            SectionLabel(
                text = s.secBatteryPerf,
                zoneColor = ZoneEnergy,
                trailing = {
                    LiquidGlassZoneBadge(
                        text = s.powerModeLabel(prefs.powerMode),
                        tint = ZoneEnergy
                    )
                }
            )
            SettingsGroupCard(zoneAccent = ZoneEnergy) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(s.powerEco, s.powerBalanced, s.powerSmooth),
                        selectedIndex = prefs.powerMode.id,
                        activeColor = ZoneEnergy,
                        onSelect = { idx ->
                            scope.launch { prefsRepo.setPowerMode(PowerMode.fromId(idx)) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (prefs.powerMode) {
                            PowerMode.ECO -> s.powerEcoDesc
                            PowerMode.BALANCED -> s.powerBalancedDesc
                            PowerMode.SMOOTH -> s.powerSmoothDesc
                        },
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = OppoTextSecondary
                    )
                }
                GroupDivider()
                // Battery Protection Charge Limit Alert (Zone 6 Energy)
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.BatteryChargingFull,
                            tint = ZoneEnergy,
                            size = 32.dp,
                            iconSize = 17.dp,
                            cornerRadius = 10.dp
                        )
                        Text(
                            text = s.chargeLimitAlertTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OppoTextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0, 80, 85, 90, 95, 100).forEach { pct ->
                            val selected = prefs.chargeLimitAlertPct == pct
                            val chipShape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(chipShape)
                                    .background(
                                        if (selected) ZoneEnergy
                                        else liquidGlassTileFill(palette, ZoneEnergy, selected = false)
                                    )
                                    .border(
                                        width = 0.75.dp,
                                        color = if (selected) Color.White.copy(alpha = 0.32f) else ZoneEnergy.copy(alpha = 0.22f),
                                        shape = chipShape
                                    )
                                    .clickable(role = Role.RadioButton) {
                                        scope.launch { prefsRepo.setChargeLimitAlertPct(pct) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (pct == 0) s.autoCollapseOff else "$pct%",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                    color = if (selected) OppoOnPrimary else OppoTextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = s.chargeLimitAlertDesc,
                        fontSize = 11.sp,
                        lineHeight = 14.5.sp,
                        color = OppoTextSecondary
                    )
                }
                GroupDivider()
                val cacheKb = ((uiState.lyricsCacheBytes + 1023L) / 1024L).coerceAtLeast(if (uiState.lyricsCacheCount > 0) 1L else 0L)
                SettingActionRow(
                    icon = Icons.Rounded.CleaningServices,
                    iconTint = ZoneAudio,
                    title = s.lyricsCacheTitle,
                    subtitle = s.lyricsCacheDesc(uiState.lyricsCacheCount, cacheKb),
                    trailingBadge = s.studyPinClear,
                    onClick = { coordinator.clearLyricsDiskCache() }
                )
            }
        }

        // 2. Notifications, Calls & Privacy (Zone 5 Comms)
        item {
            SectionLabel(text = s.secNotifCalls, zoneColor = ZoneComms)
            SettingsGroupCard(zoneAccent = ZoneComms) {
                SettingSwitchRow(
                    icon = Icons.Rounded.MarkChatUnread,
                    iconTint = ZoneComms,
                    title = s.notifReplyTitle,
                    subtitle = s.notifReplyDesc,
                    checked = prefs.notificationsEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setNotificationsEnabled(it) } }
                )
                GroupDivider()
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.Timer,
                            tint = ZoneComms,
                            size = 28.dp,
                            iconSize = 15.dp,
                            cornerRadius = 9.dp
                        )
                        Text(s.notifDurationTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                    }
                    val durationOptions = listOf(1000, 2000, 3000, 4500)
                    val selectedDurIdx = durationOptions.indexOf(prefs.notificationDurationMs).let {
                        if (it >= 0) it else durationOptions.indices.minByOrNull { idx ->
                            kotlin.math.abs(durationOptions[idx] - prefs.notificationDurationMs)
                        } ?: 0
                    }
                    SegmentedPillBar(
                        options = listOf("1s", "2s", "3s", "4.5s"),
                        selectedIndex = selectedDurIdx,
                        activeColor = ZoneComms,
                        onSelect = { idx -> scope.launch { prefsRepo.setNotificationDurationMs(durationOptions[idx]) } }
                    )
                    Text(s.notifDurationDesc, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.5.sp)
                }
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.FilterList,
                    iconTint = ZoneComms,
                    title = s.notifAllowlistTitle,
                    subtitle = if (prefs.notificationAllowlistOnly) s.notifAllowlistOnDesc else s.notifAllowlistOffDesc,
                    checked = prefs.notificationAllowlistOnly,
                    enabled = prefs.notificationsEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setNotificationAllowlistOnly(it) } }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = ZoneComms,
                    title = s.allowedNotifAppsTitle,
                    subtitle = s.allowedNotifAppsDesc,
                    trailingBadge = "${prefs.allowedNotificationPackages.size} ${s.appsCountSuffix}",
                    onClick = { showAllowedNotifDialog = true }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    iconTint = ZoneComms,
                    title = s.floatingNotifTitle,
                    subtitle = s.floatingNotifDesc,
                    checked = prefs.floatingWindowNotificationsEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setFloatingWindowNotificationsEnabled(it) } }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.Apps,
                    iconTint = ZoneComms,
                    title = s.floatingAppsTitle,
                    subtitle = s.floatingAppsDesc,
                    trailingBadge = "${prefs.floatingWindowPackages.size} ${s.appsCountSuffix}",
                    onClick = { showFloatingAppsDialog = true }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Call,
                    iconTint = ZoneEnergy,
                    title = s.callsP0Title,
                    subtitle = s.callsP0Desc,
                    checked = prefs.callsEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setCallsEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Lock,
                    iconTint = ZoneBright,
                    title = s.maskLockscreenTitle,
                    subtitle = s.maskLockscreenDesc,
                    checked = prefs.maskSensitiveOnLockscreen,
                    onCheckedChange = { scope.launch { prefsRepo.setMaskLockscreen(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Password,
                    iconTint = ZoneEnergy,
                    title = s.smartOtpTitle,
                    subtitle = s.smartOtpDesc,
                    checked = prefs.smartOtpCopyEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setSmartOtpCopyEnabled(it) } }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.AppBlocking,
                    iconTint = ZoneDanger,
                    title = s.appRulesTitle,
                    subtitle = s.appRulesDesc,
                    trailingBadge = "${prefs.hiddenInAppPackages.size}•${prefs.mutedNotificationPackages.size}•${prefs.sensitiveNotificationPackages.size}",
                    onClick = { showBlacklistDialog = true }
                )
            }
        }

        // 3. Live Activities, VN Daily & Study Utilities (Zone 4 Time + Zone 8 Weather)
        item {
            SectionLabel(text = s.secLiveMulti, zoneColor = ZoneTime)
            SettingsGroupCard(zoneAccent = ZoneTime) {
                SettingSwitchRow(
                    icon = Icons.Rounded.Timer,
                    iconTint = ZoneTime,
                    title = s.liveActivitiesTitle,
                    subtitle = s.liveActivitiesDesc,
                    checked = prefs.liveActivitiesEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setLiveActivitiesEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.DirectionsCar,
                    iconTint = ZoneEnergy,
                    title = s.vnLiveActivitiesTitle,
                    subtitle = s.vnLiveActivitiesDesc,
                    checked = prefs.vnLiveActivitiesEnabled,
                    enabled = prefs.liveActivitiesEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setVnLiveActivitiesEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Layers,
                    iconTint = ZoneStyle,
                    title = s.splitIslandTitle,
                    subtitle = s.splitIslandDesc,
                    checked = prefs.splitIslandEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setSplitIslandEnabled(it) } }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.Apps,
                    iconTint = ZoneTime,
                    title = s.quickAppsTitle,
                    subtitle = s.quickAppsDesc,
                    trailingBadge = "${prefs.quickLaunchPackages.size} / 8",
                    onClick = { showQuickAppsDialog = true }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.DashboardCustomize,
                    iconTint = ZoneTime,
                    title = s.quickControlsCustomizeTitle,
                    subtitle = s.quickControlsCustomizeDesc,
                    trailingBadge = "4 / 9",
                    onClick = { showQuickControlsDialog = true }
                )
                GroupDivider()
                SettingActionRow(
                    icon = Icons.Rounded.Alarm,
                    iconTint = ZoneWeather,
                    title = s.alarmManagerTitle,
                    subtitle = s.alarmFeatureDesc,
                    trailingBadge = s.alarmActiveCountBadge(prefs.customAlarms.count { it.enabled }),
                    onClick = onOpenAlarmManager
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.PushPin,
                    iconTint = ZoneTime,
                    title = s.quickStudyPinToggleTitle,
                    subtitle = s.quickStudyPinToggleDesc,
                    checked = prefs.quickStudyPinEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setQuickStudyPinEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.WbSunny,
                    iconTint = ZoneWeather,
                    title = s.weatherToggleTitle,
                    subtitle = s.weatherToggleDesc,
                    checked = prefs.weatherEnabled,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            prefsRepo.setWeatherEnabled(enabled)
                            if (enabled) coordinator.refreshWeatherOnDemand(force = false)
                        }
                    }
                )
                GroupDivider()
                val weatherBadge = uiState.weatherSnapshot?.let { "${it.tempC}°C" } ?: prefs.weatherCityName.take(12)
                SettingActionRow(
                    icon = Icons.Rounded.LocationOn,
                    iconTint = ZoneWeather,
                    title = s.weatherLocationTitle,
                    subtitle = if (prefs.weatherUseDeviceLocation && hasLocationPermission) {
                        s.weatherLocationAutoDesc(prefs.weatherCityName)
                    } else {
                        s.weatherLocationCityDesc(prefs.weatherCityName)
                    },
                    trailingBadge = weatherBadge,
                    onClick = { showWeatherDialog = true }
                )
            }
        }

        // 4. Visual Effects & Hardware Privacy (Zone 7 Style)
        item {
            SectionLabel(text = s.secVisualEffects, zoneColor = ZoneStyle)
            SettingsGroupCard(zoneAccent = ZoneStyle) {
                SettingSwitchRow(
                    icon = Icons.Rounded.PrivacyTip,
                    iconTint = ZoneEnergy,
                    title = s.privacyDotsTitle,
                    subtitle = s.privacyDotsDesc,
                    checked = prefs.privacyIndicatorsEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setPrivacyIndicatorsEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.VisibilityOff,
                    iconTint = ZoneStyle,
                    title = s.ghostModeTitle,
                    subtitle = s.ghostModeDesc,
                    checked = prefs.ghostModeEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setGhostModeEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Contactless,
                    iconTint = ZoneEnergy,
                    title = s.walletEffectTitle,
                    subtitle = s.walletEffectDesc,
                    checked = prefs.walletEffectEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setWalletEffectEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.BlurOn,
                    iconTint = ZoneStyle,
                    title = s.ambientGlowTitle,
                    subtitle = s.ambientGlowDesc,
                    checked = prefs.ambientAlbumGlowEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setAmbientAlbumGlow(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = ZoneStyle,
                    title = s.adaptiveGlowTitle,
                    subtitle = s.adaptiveGlowDesc,
                    checked = prefs.adaptiveGlowEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setAdaptiveGlow(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Bolt,
                    iconTint = ZoneEnergy,
                    title = s.superVoocTitle,
                    subtitle = s.superVoocDesc,
                    checked = prefs.superVoocEffectEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setSuperVoocEffect(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.LockOpen,
                    iconTint = ZoneSystem,
                    title = s.unlockEffectTitle,
                    subtitle = s.unlockEffectDesc,
                    checked = prefs.unlockEffectEnabled,
                    onCheckedChange = { scope.launch { prefsRepo.setUnlockEffectEnabled(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Visibility,
                    iconTint = ZoneStyle,
                    title = s.alwaysOnPillTitle,
                    subtitle = s.alwaysOnPillDesc,
                    checked = prefs.alwaysOnPill,
                    onCheckedChange = { scope.launch { prefsRepo.setAlwaysOnPill(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Speed,
                    iconTint = ZoneSystem,
                    title = s.netSpeedIdleTitle,
                    subtitle = s.netSpeedIdleDesc,
                    checked = prefs.showNetworkSpeedOnIdlePill,
                    enabled = prefs.alwaysOnPill,
                    onCheckedChange = { scope.launch { prefsRepo.setShowNetworkSpeedOnIdlePill(it) } }
                )
                if (prefs.alwaysOnPill && prefs.showNetworkSpeedOnIdlePill) {
                    Column(modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)) {
                        SegmentedPillBar(
                            options = listOf(s.idleModeNet, s.idleModeWeather, s.idleModeClock),
                            selectedIndex = prefs.idlePillInfoMode.id,
                            activeColor = ZoneSystem,
                            onSelect = { idx ->
                                scope.launch { prefsRepo.setIdlePillInfoMode(IdlePillInfoMode.fromId(idx)) }
                            }
                        )
                    }
                }
            }
        }

        // 5. Gestures & Context (Zone 7 Style + Zone 3 Bright)
        item {
            SectionLabel(text = s.secGesturesContext, zoneColor = ZoneBright)
            SettingsGroupCard(zoneAccent = ZoneBright) {
                SettingSwitchRow(
                    icon = Icons.Rounded.TouchApp,
                    iconTint = ZoneStyle,
                    title = s.iosGestureTitle,
                    subtitle = if (prefs.iosGestureMode) s.iosGestureOnDesc else s.iosGestureOffDesc,
                    checked = prefs.iosGestureMode,
                    onCheckedChange = { scope.launch { prefsRepo.setIosGestureMode(it) } }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.ScreenRotation,
                    iconTint = ZoneBright,
                    title = s.hideLandscapeTitle,
                    subtitle = s.hideLandscapeDesc,
                    checked = prefs.hideInLandscape,
                    onCheckedChange = { scope.launch { prefsRepo.setHideInLandscape(it) } }
                )
                GroupDivider()
                Column(modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)) {
                    CompactSliderRow(
                        label = s.autoCollapseTitle,
                        valueText = if (prefs.expandedAutoCollapseSec == 0) s.autoCollapseOff else "${prefs.expandedAutoCollapseSec}s",
                        value = prefs.expandedAutoCollapseSec.toFloat(),
                        range = 0f..60f,
                        accent = ZoneStyle
                    ) { v ->
                        val sec = v.roundToInt()
                        val snapped = when {
                            sec <= 2 -> 0
                            else -> sec
                        }
                        scope.launch { prefsRepo.setExpandedAutoCollapseSec(snapped) }
                    }
                    Text(
                        text = s.autoCollapseDesc,
                        fontSize = 11.sp,
                        lineHeight = 14.5.sp,
                        color = OppoTextSecondary
                    )
                }
            }
        }
    }
}
