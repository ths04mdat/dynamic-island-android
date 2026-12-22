package com.oppo.dynamicisland.ui.overlay

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CalendarDayAgenda
import com.oppo.dynamicisland.core.model.CalendarEventEntry
import com.oppo.dynamicisland.core.model.ConnectedEarbudsInfo
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.core.model.WeatherSnapshot
import com.oppo.dynamicisland.core.model.resolveEffectiveQuickControlSlots
import com.oppo.dynamicisland.providers.alarm.SystemAlarmBridge
import com.oppo.dynamicisland.ui.theme.LocalIslandFontFamily
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.blendColor
import com.oppo.dynamicisland.ui.theme.eventColorSwatch
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Leaf-scoped network speed badge so speed ticks NEVER recompose the whole Expanded Panel.
 */
@Composable
private fun QuickActionsNetSpeedBadge(coordinator: IslandStateCoordinator) {
    val netSpeed by coordinator.networkSpeedMonitor.speedState.collectAsState()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PastelBlueAccent.copy(alpha = 0.16f))
            .border(0.7.dp, PastelBlueAccent.copy(alpha = 0.34f), RoundedCornerShape(10.dp))
            .padding(horizontal = 5.dp, vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (netSpeed.transportLabel == "Wi-Fi") Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt,
            contentDescription = null,
            tint = PastelBlueAccent,
            modifier = Modifier.size(10.dp)
        )
        Spacer(modifier = Modifier.width(2.5.dp))
        Text(
            text = netSpeed.formatCompact(),
            color = PastelBlueAccent,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1
        )
    }
}

/**
 * v4.2.0 Frosted Catppuccin 3-Page Expanded Quick Panel:
 * Page 0: Controls (Weather + NetSpeed + Battery, Quick Study Pin inline, Pomodoro, Auto-Brightness, 4-step Torch)
 * Page 1: Quick Apps (up to 8 favorite apps)
 * Page 2: Calendar (Next-Class Countdown <= 2h + Today + This Week <-> Next Week + ISO 8601 Week Number)
 */
@Composable
internal fun ExpandedQuickActionsContent(
    item: QuickActionsIslandItem,
    batteryPct: Int,
    isCharging: Boolean,
    hasActiveMedia: Boolean,
    hasActiveCall: Boolean,
    isAccessibilityActive: Boolean,
    torchLevel: Int,
    torchMaxLevel: Int,
    connectedEarbuds: ConnectedEarbudsInfo?,
    weather: WeatherSnapshot?,
    quickStudyPinText: String,
    quickStudyPinEnabled: Boolean,
    hasActiveAlarm: Boolean,
    nextSystemAlarmTriggerMs: Long?,
    quickControlSlots: List<QuickControlAction>,
    sleepTimerActive: Boolean,
    todayEvents: List<CalendarEventEntry>,
    weekDays: List<CalendarDayAgenda>,
    nextWeekDays: List<CalendarDayAgenda>,
    calendarWeekMode: Boolean,
    calendarWeekOffset: Int,
    hasCalendarPermission: Boolean,
    panelTransitionDir: Int,
    appLanguage: AppLanguage,
    quickLaunchPackages: List<String>,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val controls = coordinator.quickControls
    var volumeFrac by remember { mutableFloatStateOf(controls.getMediaVolumeFraction()) }
    var lastNonZeroVolume by remember { mutableFloatStateOf(volumeFrac.coerceAtLeast(0.45f)) }
    var brightnessFrac by remember { mutableFloatStateOf(controls.getBrightnessFraction()) }
    var isAutoBrightness by remember { mutableStateOf(controls.isAutoBrightnessEnabled()) }
    var canWriteBrightness by remember { mutableStateOf(controls.canWriteBrightness()) }
    var isDraggingVolume by remember { mutableStateOf(false) }
    var isDraggingBrightness by remember { mutableStateOf(false) }

    ObserveSystemVolumeLive(
        controls = controls,
        isDragging = isDraggingVolume
    ) { freshVol ->
        volumeFrac = freshVol
        if (freshVol > 0.02f) lastNonZeroVolume = freshVol
    }

    ObserveSystemBrightnessLive(
        controls = controls,
        isDragging = isDraggingBrightness
    ) { freshBright, freshAuto, freshCanWrite ->
        brightnessFrac = freshBright
        isAutoBrightness = freshAuto
        canWriteBrightness = freshCanWrite
    }

    val nextClassSoon = remember(todayEvents) {
        coordinator.calendarProvider.findNextEventWithinTwoHours(todayEvents)
    }

    val batteryColor = when {
        isCharging -> SuperVoocGreen
        batteryPct <= 20 -> WarmAmber
        else -> Color.White.copy(alpha = 0.88f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = 15.dp, end = 15.dp, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // HEADER BAR: Adaptive Obsidian Matte OLED Tab Switcher (Active = Icon + Label, Inactive = Crisp Icon)
        // Guarantees generous breathing room between left tabs and right status/action pills with zero clipping!
        val overlayZones = LocalIslandZoneColors.current
        val quickTokens = TactileSurfaceTokens.resolve(overlayZones, PastelBlueAccent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(quickTokens.matteOverlayTile)
                    .border(
                        width = 0.8.dp,
                        color = quickTokens.matteOverlayBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasActiveCall) {
                    QuickIconReturnPill(Icons.Rounded.Call, SuperVoocGreen, s.pageCall) {
                        coordinator.returnToExpandedCall(directionHint = -1)
                    }
                } else if (hasActiveMedia) {
                    QuickIconReturnPill(Icons.Rounded.MusicNote, PastelBlueAccent, s.pageMedia) {
                        coordinator.returnToExpandedMedia(directionHint = -1)
                    }
                }
                QuickPagePill(
                    icon = Icons.Rounded.Tune,
                    label = s.pageControls,
                    selected = item.pageIndex == 0,
                    activeColor = PastelBlueAccent
                ) { coordinator.setQuickActionsPage(0) }
                QuickPagePill(
                    icon = Icons.Rounded.Apps,
                    label = s.pageApps,
                    selected = item.pageIndex == 1,
                    activeColor = PastelBlueAccent
                ) { coordinator.setQuickActionsPage(1) }
                QuickPagePill(
                    icon = Icons.Rounded.CalendarMonth,
                    label = s.pageCalendar,
                    selected = item.pageIndex == 2,
                    activeColor = ZoneTimeAccent,
                    showAlertDot = nextClassSoon != null && item.pageIndex != 2
                ) { coordinator.setQuickActionsPage(2) }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when (item.pageIndex) {
                0 -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (weather != null) {
                            WeatherMiniBadge(weather = weather) {
                                coordinator.openWeatherAppOrRefresh()
                            }
                        } else if (connectedEarbuds != null) {
                            EarbudsMiniChip(
                                earbuds = connectedEarbuds,
                                showName = false,
                                pairedFallbackLabel = s.earbudsPaired,
                                onClick = { coordinator.openAudioOutputSwitcher() }
                            )
                        }
                        QuickActionsNetSpeedBadge(coordinator)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(quickTokens.matteOverlayTile)
                                .border(0.75.dp, quickTokens.matteOverlayBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 5.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCharging) Icons.Rounded.Bolt else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = batteryColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(1.5.dp))
                            Text(
                                text = "$batteryPct%",
                                color = batteryColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                1 -> {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(quickTokens.matteOverlayTileActive)
                            .border(0.75.dp, quickTokens.matteOverlayBorderActive, RoundedCornerShape(11.dp))
                            .clickable { coordinator.openQuickAppsManager() }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = s.editApps, tint = PastelBlueAccent, modifier = Modifier.size(12.5.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(s.editApps, color = PastelBlueAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (nextSystemAlarmTriggerMs != null) {
                            val nextText = remember(nextSystemAlarmTriggerMs) {
                                SystemAlarmBridge.formatNextAlarmBadge(nextSystemAlarmTriggerMs)
                            }
                            Row(
                                modifier = Modifier
                                    .height(25.dp)
                                    .clip(RoundedCornerShape(12.5.dp))
                                    .background(ZoneWeatherAccent.copy(alpha = 0.20f))
                                    .border(0.75.dp, ZoneWeatherAccent.copy(alpha = 0.48f), RoundedCornerShape(12.5.dp))
                                    .clickable { coordinator.openAlarmManager() }
                                    .padding(horizontal = 6.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = s.alarmManagerTitle,
                                    tint = ZoneWeatherAccent,
                                    modifier = Modifier.size(11.5.dp)
                                )
                                Text(
                                    text = nextText,
                                    color = ZoneWeatherAccent,
                                    fontSize = 9.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            FrostedCircleIconButton(
                                icon = Icons.Rounded.Alarm,
                                tint = if (hasActiveAlarm) ZoneWeatherAccent else Color.White.copy(alpha = 0.85f),
                                size = 25.dp,
                                iconSize = 13.5.dp,
                                highlighted = hasActiveAlarm,
                                accent = ZoneWeatherAccent,
                                contentDescription = s.alarmManagerTitle
                            ) { coordinator.openAlarmManager() }
                        }
                        FrostedCircleIconButton(
                            icon = Icons.Rounded.Add,
                            tint = ZoneTimeAccent,
                            size = 25.dp,
                            iconSize = 14.5.dp,
                            highlighted = true,
                            accent = ZoneTimeAccent,
                            contentDescription = s.calendarAddEventCd
                        ) { coordinator.openQuickCalendarAdd() }
                        FrostedCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            tint = Color.White.copy(alpha = 0.85f),
                            size = 25.dp,
                            iconSize = 13.dp,
                            contentDescription = "Refresh"
                        ) { coordinator.refreshCalendarToday(force = true) }
                    }
                }
            }
        }

        // BODY CONTENT: Silky Directional Parallax Page Transitions (respects circular wrap direction!)
        AnimatedContent(
            targetState = item.pageIndex,
            transitionSpec = {
                val forward = when {
                    panelTransitionDir > 0 -> true
                    panelTransitionDir < 0 -> false
                    else -> targetState >= initialState
                }
                val enterSlide = slideInHorizontally(
                    animationSpec = tween(260, easing = FluidSilkEasing),
                    initialOffsetX = { full -> if (forward) (full * 0.24f).roundToInt() else -(full * 0.24f).roundToInt() }
                )
                val exitSlide = slideOutHorizontally(
                    animationSpec = tween(200, easing = FluidSilkEasing),
                    targetOffsetX = { full -> if (forward) -(full * 0.18f).roundToInt() else (full * 0.18f).roundToInt() }
                )
                (enterSlide + fadeIn(tween(220, easing = FluidSilkEasing)) + scaleIn(tween(240, easing = FluidSilkEasing), initialScale = 0.975f)) togetherWith
                    (exitSlide + fadeOut(tween(150, easing = FluidSilkEasing)) + scaleOut(tween(180, easing = FluidSilkEasing), targetScale = 0.975f))
            },
            modifier = Modifier.weight(1f),
            label = "quickActionsPage3"
        ) { page ->
            when (page) {
                0 -> QuickControlsPage(
                    isTorchOn = item.isTorchOn,
                    isAccessibilityActive = isAccessibilityActive,
                    torchLevel = torchLevel,
                    torchMaxLevel = torchMaxLevel,
                    quickStudyPinText = quickStudyPinText,
                    quickStudyPinEnabled = quickStudyPinEnabled,
                    hasActiveAlarm = hasActiveAlarm,
                    nextSystemAlarmTriggerMs = nextSystemAlarmTriggerMs,
                    quickControlSlots = quickControlSlots,
                    sleepTimerActive = sleepTimerActive,
                    volumeFrac = volumeFrac,
                    onVolumeDragChange = { isDraggingVolume = it },
                    onVolumeChange = { v ->
                        coordinator.notifyExpandedUserInteraction()
                        volumeFrac = v
                        if (v > 0.02f) lastNonZeroVolume = v
                        controls.setMediaVolumeFraction(v)
                    },
                    onToggleMute = {
                        coordinator.notifyExpandedUserInteraction()
                        val next = if (volumeFrac > 0.01f) 0f else lastNonZeroVolume.coerceIn(0.25f, 1f)
                        if (volumeFrac > 0.01f) lastNonZeroVolume = volumeFrac
                        volumeFrac = next
                        controls.setMediaVolumeFraction(next)
                    },
                    brightnessFrac = brightnessFrac,
                    isAutoBrightness = isAutoBrightness,
                    canWriteBrightness = canWriteBrightness,
                    onBrightnessDragChange = { isDraggingBrightness = it },
                    onBrightnessChange = { v ->
                        coordinator.notifyExpandedUserInteraction()
                        if (!controls.canWriteBrightness()) {
                            coordinator.requestBrightnessPermissionFromOverlay()
                        } else {
                            isAutoBrightness = false
                            brightnessFrac = v
                            controls.setBrightnessFraction(v)
                        }
                    },
                    onToggleAutoBrightness = {
                        coordinator.notifyExpandedUserInteraction()
                        if (!controls.canWriteBrightness()) {
                            coordinator.requestBrightnessPermissionFromOverlay()
                        } else {
                            val next = !isAutoBrightness
                            if (controls.setAutoBrightnessEnabled(next)) {
                                isAutoBrightness = next
                                if (!next) {
                                    brightnessFrac = controls.getBrightnessFraction()
                                }
                            }
                        }
                    },
                    coordinator = coordinator
                )
                1 -> QuickAppsDockPage(
                    packages = quickLaunchPackages,
                    onLaunchApp = { pkg -> coordinator.launchQuickApp(pkg) },
                    onOpenManager = { coordinator.openQuickAppsManager() }
                )
                else -> QuickCalendarAgendaPage(
                    todayEvents = todayEvents,
                    weekDays = weekDays,
                    nextWeekDays = nextWeekDays,
                    nextClassSoon = nextClassSoon,
                    weekMode = calendarWeekMode,
                    weekOffset = calendarWeekOffset,
                    onToggleWeekMode = { coordinator.setCalendarWeekMode(it) },
                    onSetWeekOffset = { coordinator.setCalendarWeekOffset(it) },
                    hasPermission = hasCalendarPermission,
                    appLanguage = appLanguage,
                    onGrantPermission = { coordinator.requestCalendarPermissionFromOverlay() },
                    onOpenCalendar = { coordinator.openCalendarApp() },
                    onEditCustomEvent = { id -> coordinator.openQuickCalendarAdd(editEventId = id) },
                    onEditSystemEvent = { id -> coordinator.openQuickCalendarAdd(editSystemEventId = id) },
                    onDeleteCustomEvent = { id -> coordinator.deleteCustomCalendarEvent(id) }
                )
            }
        }
    }
}

@Composable
private fun QuickControlsPage(
    isTorchOn: Boolean,
    isAccessibilityActive: Boolean,
    torchLevel: Int,
    torchMaxLevel: Int,
    quickStudyPinText: String,
    quickStudyPinEnabled: Boolean,
    hasActiveAlarm: Boolean,
    nextSystemAlarmTriggerMs: Long?,
    quickControlSlots: List<QuickControlAction>,
    sleepTimerActive: Boolean,
    volumeFrac: Float,
    onVolumeDragChange: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    brightnessFrac: Float,
    isAutoBrightness: Boolean,
    canWriteBrightness: Boolean,
    onBrightnessDragChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    coordinator: IslandStateCoordinator
) {
    val s = LocalIslandStrings.current
    val supportsMultiStepTorch = torchMaxLevel > 1
    var isEditingPin by remember { mutableStateOf(false) }
    var pinDraft by remember(quickStudyPinText) { mutableStateOf(quickStudyPinText) }
    val pinFocusRequester = remember { FocusRequester() }
    val activeFont = LocalIslandFontFamily.current

    DisposableEffect(Unit) {
        onDispose {
            if (isEditingPin) coordinator.setReplyInputFocused(false)
        }
    }

    LaunchedEffect(isEditingPin) {
        coordinator.setReplyInputFocused(isEditingPin)
        if (isEditingPin) {
            delay(120L)
            try {
                pinFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Row 1: 4 Customizable Frosted Action Buttons (auto-adapts to Banking-Safe vs Full Mode!)
        val effectiveSlots = remember(quickControlSlots, isAccessibilityActive) {
            resolveEffectiveQuickControlSlots(quickControlSlots, isAccessibilityActive)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            effectiveSlots.forEach { action ->
                when (action) {
                    QuickControlAction.TORCH -> FrostedQuickTile(
                        icon = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (isTorchOn) s.torchOn else s.torchOff,
                        highlighted = isTorchOn,
                        highlightAccent = TorchGold,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.POMODORO -> FrostedQuickTile(
                        icon = Icons.Rounded.SelfImprovement,
                        label = s.pomodoroShort,
                        highlighted = false,
                        highlightAccent = ZoneTimeAccent,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.TIMER_5M -> FrostedQuickTile(
                        icon = Icons.Rounded.HourglassTop,
                        label = s.timer5mShort,
                        highlighted = false,
                        highlightAccent = ZoneTimeAccent,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.CALCULATOR -> FrostedQuickTile(
                        icon = Icons.Rounded.Calculate,
                        label = s.calculatorShort,
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.ALARM -> {
                        val alarmLabel = remember(nextSystemAlarmTriggerMs, s.alarmShort) {
                            nextSystemAlarmTriggerMs?.let { SystemAlarmBridge.formatNextAlarmBadge(it) } ?: s.alarmShort
                        }
                        FrostedQuickTile(
                            icon = Icons.Rounded.Alarm,
                            label = alarmLabel,
                            highlighted = hasActiveAlarm,
                            highlightAccent = ZoneWeatherAccent,
                            modifier = Modifier.weight(1f)
                        ) { coordinator.triggerQuickControlAction(action) }
                    }

                    QuickControlAction.BANKING_PAUSE -> FrostedQuickTile(
                        icon = Icons.Rounded.PauseCircleOutline,
                        label = s.bankingPauseShort,
                        highlighted = false,
                        highlightAccent = SuperVoocGreen,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.SLEEP_TIMER -> FrostedQuickTile(
                        icon = Icons.Rounded.Bedtime,
                        label = s.sleepTileShort,
                        highlighted = sleepTimerActive,
                        highlightAccent = ZoneStyleAccent,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.SCREENSHOT -> FrostedQuickTile(
                        icon = Icons.Rounded.Screenshot,
                        label = s.screenshot,
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }

                    QuickControlAction.LOCK_SCREEN -> FrostedQuickTile(
                        icon = Icons.Rounded.Lock,
                        label = s.lockScreenBtn,
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    ) { coordinator.triggerQuickControlAction(action) }
                }
            }
        }

        // Quick Study Pin 1-Line Bar (only shown when explicitly enabled in Features -> clean symmetrical sliders!)
        val pinTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, ZoneTimeAccent)
        if (quickStudyPinEnabled && isEditingPin) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(pinTokens.matteOverlayTileActive)
                    .border(0.85.dp, pinTokens.matteOverlayBorderActive, RoundedCornerShape(12.dp))
                    .padding(start = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(12.5.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (pinDraft.isEmpty()) {
                        Text(s.studyPinHint, color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp, maxLines = 1)
                    }
                    BasicTextField(
                        value = pinDraft,
                        onValueChange = { pinDraft = it.take(120) },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 11.5.sp, fontFamily = activeFont),
                        cursorBrush = SolidColor(ZoneTimeAccent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            coordinator.saveQuickStudyPin(pinDraft)
                            isEditingPin = false
                        }),
                        modifier = Modifier.fillMaxWidth().focusRequester(pinFocusRequester)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(ZoneTimeAccent)
                        .clickable {
                            coordinator.saveQuickStudyPin(pinDraft)
                            isEditingPin = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = s.done, tint = OverlayOnAccent, modifier = Modifier.size(13.dp))
                }
            }
        } else if (quickStudyPinEnabled && quickStudyPinText.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(pinTokens.matteOverlayTileActive)
                    .border(0.75.dp, pinTokens.matteOverlayBorderActive, RoundedCornerShape(11.dp))
                    .clickable {
                        pinDraft = quickStudyPinText
                        isEditingPin = true
                    }
                    .padding(start = 9.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = quickStudyPinText,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                            repeatDelayMillis = 2400,
                            initialDelayMillis = 1200,
                            spacing = MarqueeSpacing(22.dp),
                            velocity = 28.dp
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(SuperVoocGreen.copy(alpha = 0.22f))
                        .clickable { coordinator.clearQuickStudyPin() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = s.studyPinDoneCd, tint = SuperVoocGreen, modifier = Modifier.size(12.dp))
                }
            }
        } else if (quickStudyPinEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(pinTokens.matteOverlayTile)
                    .border(0.75.dp, pinTokens.matteOverlayBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        pinDraft = ""
                        isEditingPin = true
                    }
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(11.5.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = s.studyPinHint,
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // OPPO-style 4-Level + Off Torch Stepper ONLY when Camera2 HAL exposes variable strength (>1).
        AnimatedVisibility(visible = isTorchOn && supportsMultiStepTorch) {
            val activeStep = if (!isTorchOn) 0 else {
                ((torchLevel.toFloat() / torchMaxLevel.toFloat()) * 4f).roundToInt().coerceIn(1, 4)
            }
            val torchTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, TorchGold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(torchTokens.matteOverlayTileActive)
                    .border(0.75.dp, torchTokens.matteOverlayBorderActive, RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlashlightOn,
                    contentDescription = s.torchBrightness,
                    tint = TorchGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                listOf(0, 1, 2, 3, 4).forEach { step ->
                    val selected = step == activeStep
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) TorchGold else Color.White.copy(alpha = 0.08f))
                            .clickable { coordinator.setFlashlightStep(step) }
                            .padding(vertical = 3.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (step == 0) s.torchStepOff else "$step",
                            color = if (selected) OverlayOnAccent else Color.White.copy(alpha = 0.80f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Row 2: Frosted Slim Volume Bar (Zone 2 Audio — Catppuccin Sky, 100% aligned with Brightness!)
        val isMuted = volumeFrac <= 0.01f
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            FrostedCircleIconButton(
                icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                tint = if (isMuted) CallRed else ZoneAudioAccent,
                size = 26.dp,
                iconSize = 14.dp,
                contentDescription = s.muteVolumeCd,
                onClick = onToggleMute
            )
            Spacer(modifier = Modifier.width(9.dp))
            SlimDraggableBar(
                fraction = volumeFrac,
                activeColor = ZoneAudioAccent,
                trackAlpha = 0.25f,
                trackHeightDp = 7.dp,
                thumbRadiusDp = 7.5.dp,
                modifier = Modifier.weight(1f).height(28.dp),
                onDragStateChange = onVolumeDragChange,
                onFractionChange = onVolumeChange
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${(volumeFrac * 100f).roundToInt()}%",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }

        // Row 3: Frosted Ergonomic Brightness Bar + Auto-Brightness Toggle Icon (Zone 3 Bright!)
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            FrostedCircleIconButton(
                icon = if (isAutoBrightness) Icons.Rounded.BrightnessAuto else Icons.Rounded.BrightnessHigh,
                tint = WarmAmber,
                size = 26.dp,
                iconSize = 14.5.dp,
                highlighted = isAutoBrightness && canWriteBrightness,
                accent = WarmAmber,
                contentDescription = s.autoBrightnessCd,
                onClick = onToggleAutoBrightness
            )
            Spacer(modifier = Modifier.width(9.dp))
            SlimDraggableBar(
                fraction = brightnessFrac,
                activeColor = WarmAmber,
                trackAlpha = 0.25f,
                trackHeightDp = 7.dp,
                thumbRadiusDp = 7.5.dp,
                modifier = Modifier.weight(1f).height(28.dp),
                onDragStateChange = onBrightnessDragChange,
                onFractionChange = onBrightnessChange
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    !canWriteBrightness -> s.grantShort
                    isAutoBrightness -> s.brightnessAutoShort
                    else -> "${(brightnessFrac * 100f).roundToInt()}%"
                },
                color = WarmAmber,
                fontSize = if (isAutoBrightness && canWriteBrightness) 9.8.sp else 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp).clickable {
                    if (!canWriteBrightness) coordinator.requestBrightnessPermissionFromOverlay()
                    else onToggleAutoBrightness()
                }
            )
        }
    }
}

private sealed interface WeekListRow {
    data class DayHeader(val day: CalendarDayAgenda) : WeekListRow
    data class EventItem(val dayStartMs: Long, val event: CalendarEventEntry) : WeekListRow
    data class EmptyDay(val dayStartMs: Long) : WeekListRow
}

@Composable
private fun QuickCalendarAgendaPage(
    todayEvents: List<CalendarEventEntry>,
    weekDays: List<CalendarDayAgenda>,
    nextWeekDays: List<CalendarDayAgenda>,
    nextClassSoon: CalendarEventEntry?,
    weekMode: Boolean,
    weekOffset: Int,
    onToggleWeekMode: (Boolean) -> Unit,
    onSetWeekOffset: (Int) -> Unit,
    hasPermission: Boolean,
    appLanguage: AppLanguage,
    onGrantPermission: () -> Unit,
    onOpenCalendar: () -> Unit,
    onEditCustomEvent: (Long) -> Unit,
    onEditSystemEvent: (Long) -> Unit,
    onDeleteCustomEvent: (Long) -> Unit
) {
    val s = LocalIslandStrings.current
    val effectiveOffset = if (weekMode) weekOffset else 0
    val dateHeader = remember(appLanguage, weekMode, weekOffset) {
        if (weekMode && weekOffset == 1) s.calendarNextWeekHeader else formatAgendaDateHeader(appLanguage)
    }
    val isoWeekBadge = remember(appLanguage, effectiveOffset) { formatIsoWeekBadge(appLanguage, effectiveOffset) }
    val nowMs = System.currentTimeMillis()
    val displayedWeekDays = if (weekOffset == 1) nextWeekDays else weekDays
    val hasAnyCustomEvents = remember(todayEvents, weekDays, nextWeekDays) {
        todayEvents.any { it.isCustom } ||
            weekDays.any { d -> d.events.any { it.isCustom } } ||
            nextWeekDays.any { d -> d.events.any { it.isCustom } }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(top = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Date Header + ISO 8601 Week Number (This Week <-> Next Week arrows in Week Mode!) + Day/Week Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.07f))
                .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                .padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenCalendar),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = ZoneTimeAccent,
                    modifier = Modifier.size(13.5.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = dateHeader,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isoWeekBadge.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ZoneTimeAccent.copy(alpha = 0.20f))
                            .border(0.6.dp, ZoneTimeAccent.copy(alpha = 0.42f), RoundedCornerShape(6.dp))
                            .then(
                                if (weekMode) {
                                    Modifier.clickable { onSetWeekOffset(if (weekOffset == 0) 1 else 0) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (weekMode && weekOffset == 1) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = isoWeekBadge,
                            color = ZoneTimeAccent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                            maxLines = 1
                        )
                        if (weekMode && weekOffset == 0) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(11.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = s.calendarOpenApp,
                    tint = Color.White.copy(alpha = 0.56f),
                    modifier = Modifier.size(11.5.dp)
                )
            }

            // Sleek Day / Week Segmented Toggle (Zone 4 Time — Catppuccin Lavender!)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalendarModeChip(label = s.calendarDayTab, selected = !weekMode) {
                    onToggleWeekMode(false)
                }
                CalendarModeChip(label = s.calendarWeekTab, selected = weekMode) {
                    onToggleWeekMode(true)
                }
            }
        }

        // Next-Class / Exam Countdown Banner (when an event is ongoing or starts within <= 2 hours; 0% background polling!)
        if ((hasPermission || hasAnyCustomEvents) && nextClassSoon != null && !(weekMode && weekOffset == 1)) {
            val minsLeft = ((nextClassSoon.startMs - nowMs) / 60_000L).toInt()
            val statusBadge = if (minsLeft <= 0) {
                s.calendarOngoingNow
            } else if (minsLeft >= 60) {
                s.calendarInHoursMins(minsLeft / 60, minsLeft % 60)
            } else {
                s.calendarInMins(minsLeft)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(ZoneTimeAccent.copy(alpha = 0.16f))
                    .border(0.7.dp, ZoneTimeAccent.copy(alpha = 0.44f), RoundedCornerShape(9.dp))
                    .clickable(onClick = onOpenCalendar)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ZoneTimeAccent, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = statusBadge,
                    color = ZoneTimeAccent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = nextClassSoon.title,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!hasPermission && !hasAnyCustomEvents) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(0.7.dp, ZoneTimeAccent.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onGrantPermission)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.calendarGrantTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = s.calendarGrantDesc,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.5.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ZoneTimeAccent)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(s.calendarGrantBtn, color = OverlayOnAccent, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            return
        }

        if (!weekMode) {
            if (todayEvents.isEmpty()) {
                CalendarEmptyBox(text = s.calendarTodayEmpty, onClick = onOpenCalendar)
                return
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(todayEvents, key = { "day_${it.id}_${it.startMs}" }) { ev ->
                    CalendarEventRow(
                        ev = ev,
                        nowMs = nowMs,
                        onOpenCalendar = onOpenCalendar,
                        onEditCustomEvent = onEditCustomEvent,
                        onEditSystemEvent = onEditSystemEvent,
                        onDeleteCustomEvent = onDeleteCustomEvent
                    )
                }
            }
        } else {
            val totalWeekEvents = remember(displayedWeekDays) { displayedWeekDays.sumOf { it.events.size } }
            if (displayedWeekDays.isEmpty() || totalWeekEvents == 0) {
                CalendarEmptyBox(
                    text = if (weekOffset == 1) s.calendarNextWeekEmpty else s.calendarWeekEmpty,
                    onClick = onOpenCalendar
                )
                return
            }

            val flatRows = remember(displayedWeekDays) {
                buildList {
                    displayedWeekDays.forEach { day ->
                        add(WeekListRow.DayHeader(day))
                        if (day.events.isEmpty()) {
                            add(WeekListRow.EmptyDay(day.dayStartMs))
                        } else {
                            day.events.forEach { ev ->
                                add(WeekListRow.EventItem(day.dayStartMs, ev))
                            }
                        }
                    }
                }
            }

            val todayHeaderIdx = remember(flatRows) {
                flatRows.indexOfFirst { it is WeekListRow.DayHeader && it.day.isToday }.coerceAtLeast(0)
            }
            val listState = rememberLazyListState()
            LaunchedEffect(weekMode, weekOffset, todayHeaderIdx) {
                if (weekMode) {
                    listState.scrollToItem(if (weekOffset == 0) todayHeaderIdx else 0)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(
                    items = flatRows,
                    key = { row ->
                        when (row) {
                            is WeekListRow.DayHeader -> "hdr_${weekOffset}_${row.day.dayStartMs}"
                            is WeekListRow.EventItem -> "ev_${weekOffset}_${row.dayStartMs}_${row.event.id}_${row.event.startMs}"
                            is WeekListRow.EmptyDay -> "emp_${weekOffset}_${row.dayStartMs}"
                        }
                    }
                ) { row ->
                    when (row) {
                        is WeekListRow.DayHeader -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 3.dp, bottom = 1.dp, start = 2.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatWeekDayRowHeader(row.day.dayStartMs, appLanguage),
                                    color = if (row.day.isToday) ZoneTimeAccent else Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (row.day.isToday) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ZoneTimeAccent.copy(alpha = 0.22f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = s.calendarTodayBadge,
                                            color = ZoneTimeAccent,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        is WeekListRow.EmptyDay -> {
                            Text(
                                text = s.calendarDayFree,
                                color = Color.White.copy(alpha = 0.36f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(start = 10.dp, bottom = 2.dp)
                            )
                        }
                        is WeekListRow.EventItem -> {
                            CalendarEventRow(
                                ev = row.event,
                                nowMs = nowMs,
                                onOpenCalendar = onOpenCalendar,
                                onEditCustomEvent = onEditCustomEvent,
                                onEditSystemEvent = onEditSystemEvent,
                                onDeleteCustomEvent = onDeleteCustomEvent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) ZoneTimeAccent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) OverlayOnAccent else Color.White.copy(alpha = 0.72f),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun CalendarEmptyBox(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.EventAvailable,
                contentDescription = null,
                tint = ZoneTimeAccent.copy(alpha = 0.85f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CalendarEventRow(
    ev: CalendarEventEntry,
    nowMs: Long,
    onOpenCalendar: () -> Unit,
    onEditCustomEvent: (Long) -> Unit,
    onEditSystemEvent: (Long) -> Unit,
    onDeleteCustomEvent: (Long) -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val isPast = !ev.allDay && ev.endMs > 0L && ev.endMs < nowMs
    val isNow = !ev.allDay && nowMs in ev.startMs..ev.endMs
    val barColor = if (ev.customColorZone >= 0) {
        palette.eventColorSwatch(ev.customColorZone)
    } else {
        pastelizeEventColor(ev.color, ZoneTimeAccent)
    }
    val timeText = if (ev.allDay) {
        s.calendarAllDay
    } else {
        val startStr = formatClockTime(ev.startMs)
        val endStr = if (ev.hasExplicitEnd && ev.endMs > ev.startMs) formatClockTime(ev.endMs) else ""
        if (endStr.isNotBlank()) "$startStr–$endStr" else startStr
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isPast) 0.52f else 1f)
            .clip(RoundedCornerShape(11.dp))
            .background(if (isNow) barColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.07f))
            .border(
                width = if (isNow) 0.9.dp else 0.5.dp,
                color = if (isNow) barColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(11.dp)
            )
            .clickable {
                when {
                    ev.isCustom -> onEditCustomEvent(ev.customEventId)
                    ev.canEdit && ev.id > 0L -> onEditSystemEvent(ev.id)
                    else -> onOpenCalendar()
                }
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (ev.location.isNotBlank()) 26.dp else 18.dp)
                .clip(CircleShape)
                .background(barColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = timeText,
            color = barColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            modifier = Modifier.width(if (ev.hasExplicitEnd || ev.allDay) 66.dp else 44.dp),
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ev.title,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (ev.location.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = ev.location,
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (ev.isCustom) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { onDeleteCustomEvent(ev.customEventId) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = s.calendarDeleteCustomCd,
                    tint = Color.White.copy(alpha = 0.58f),
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickIconReturnPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.20f))
            .border(0.65.dp, tint.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(12.5.dp))
    }
}

@Composable
private fun QuickPagePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    activeColor: Color = PastelBlueAccent,
    showAlertDot: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .height(24.dp)
            .clip(shape)
            .background(if (selected) activeColor else Color.White.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(horizontal = if (selected) 8.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) OverlayOnAccent else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(12.5.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(160)) + expandHorizontally(tween(200, easing = FluidSilkEasing)),
            exit = fadeOut(tween(100)) + shrinkHorizontally(tween(160, easing = FluidSilkEasing))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    color = OverlayOnAccent,
                    fontSize = 9.8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        if (showAlertDot && !selected) {
            Spacer(modifier = Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(activeColor)
            )
        }
    }
}

private data class DockAppUi(val packageName: String, val label: String, val icon: Bitmap?)

@Composable
private fun QuickAppsDockPage(
    packages: List<String>,
    onLaunchApp: (String) -> Unit,
    onOpenManager: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val resolvedApps = remember(packages) {
        val pm = context.packageManager
        packages.take(8).mapNotNull { pkg ->
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                val label = pm.getApplicationLabel(info).toString()
                val drawable = pm.getApplicationIcon(info)
                DockAppUi(pkg, label, drawableToOverlayBmp(drawable, 64))
            } catch (_: Exception) {
                null
            }
        }
    }

    if (resolvedApps.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(0.7.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenManager),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = PastelBlueAccent, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(s.noQuickAppsTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(s.noQuickAppsDesc, color = Color.White.copy(alpha = 0.64f), fontSize = 10.5.sp)
            }
        }
        return
    }

    val rows = resolvedApps.chunked(4)
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        rows.forEach { rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowApps.forEach { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(vertical = 4.dp, horizontal = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.07f))
                                    )
                                )
                                .border(
                                    width = 0.75.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.10f))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (app.icon != null) {
                                Image(bitmap = app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(29.dp))
                            } else {
                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = PastelBlueAccent, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(app.label, color = Color.White.copy(alpha = 0.90f), fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                repeat(4 - rowApps.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
