package com.oppo.dynamicisland.ui.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.BluetoothIslandItem
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.IDLE_BORDER_OFF
import com.oppo.dynamicisland.core.model.IDLE_BORDER_RAINBOW
import com.oppo.dynamicisland.core.model.IslandDisplayMode
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.OtpIslandItem
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.RingerIslandItem
import com.oppo.dynamicisland.core.model.SleepTimerMode
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import com.oppo.dynamicisland.core.model.UnlockIslandItem
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.WalletPaymentIslandItem
import com.oppo.dynamicisland.core.model.isSystemConfigAlert
import com.oppo.dynamicisland.ui.theme.IslandZonePalette
import com.oppo.dynamicisland.ui.theme.LocalIslandFontFamily
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.deriveZoneAmbientPair
import com.oppo.dynamicisland.ui.theme.rainbowSpectrum
import com.oppo.dynamicisland.ui.theme.resolveFontFamily
import com.oppo.dynamicisland.ui.theme.resolveOverlayZonePalette
import com.oppo.dynamicisland.ui.theme.zoneColors
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun DynamicIslandOverlay(coordinator: IslandStateCoordinator) {
    val state by coordinator.uiState.collectAsState()
    val prefs = state.preferences
    val cal = prefs.calibration
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val isScreenOn = !state.isScreenOff
    val localizedStrings = remember(prefs.appLanguage) { stringsFor(prefs.appLanguage) }
    val overlayZones = remember(prefs.appColorPack) { resolveOverlayZonePalette(prefs.appColorPack) }
    val activeFont = remember(prefs.appFontPreset) { resolveFontFamily(prefs.appFontPreset) }

    CompositionLocalProvider(
        LocalIslandStrings provides localizedStrings,
        LocalIslandZoneColors provides overlayZones,
        LocalIslandFontFamily provides activeFont,
        LocalTextStyle provides TextStyle(fontFamily = activeFont)
    ) {
        // Anti-burn-in micro pixel shift for Idle Pill (sleeps 3 minutes between ticks, paused when screen off)
        var burnInShiftX by remember { mutableIntStateOf(0) }
        LaunchedEffect(state.displayMode, isScreenOn) {
            if (state.displayMode == IslandDisplayMode.ALWAYS_ON_PILL && isScreenOn) {
                val offsets = listOf(0, 1, 2, 1, 0, -1, -2, -1)
                var idx = 0
                while (true) {
                    delay(180_000L)
                    idx = (idx + 1) % offsets.size
                    burnInShiftX = offsets[idx]
                }
            } else {
                burnInShiftX = 0
            }
        }

        val isSplitDual = state.displayMode == IslandDisplayMode.SPLIT_DUAL && state.secondaryItem != null
        val isIdleWithDetachedBubble = isSplitDual && state.primaryItem == null
        val effectiveMicActive = IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(
            isMicInUse = state.isMicInUse,
            primaryItem = state.primaryItem
        )
        val showPrivacyDots = prefs.privacyIndicatorsEnabled && (state.isCameraInUse || effectiveMicActive)

        // Independent 6-type Island profile for Home Screen vs Lock Screen!
        val profile = cal.active(state.isLocked)
        val activeIdleW = profile.idleWidthDp
        val activeIdleH = profile.idleHeightDp
        val activeIdleCorner = profile.idleCornerRadiusDp

        val targetWidth: Dp
        val targetHeight: Dp
        val targetCorner: Dp

        when (state.displayMode) {
            IslandDisplayMode.HIDDEN -> {
                targetWidth = 48.dp
                targetHeight = activeIdleH.coerceIn(20f, 56f).dp
                targetCorner = activeIdleCorner.dp
            }
            IslandDisplayMode.ALWAYS_ON_PILL -> {
                val minIdleW = when {
                    prefs.alwaysOnPill && prefs.showNetworkSpeedOnIdlePill -> 182f
                    showPrivacyDots -> 118f
                    else -> 40f
                }
                targetWidth = max(activeIdleW, minIdleW).coerceIn(40f, 260f).dp
                targetHeight = activeIdleH.coerceIn(20f, 56f).dp
                targetCorner = activeIdleCorner.dp
            }
            IslandDisplayMode.COMPACT_SINGLE, IslandDisplayMode.SPLIT_DUAL -> {
                if (isIdleWithDetachedBubble) {
                    val minIdleW = if (prefs.alwaysOnPill && prefs.showNetworkSpeedOnIdlePill) 174f else 48f
                    targetWidth = max(activeIdleW, minIdleW).coerceIn(48f, 224f).dp
                    targetHeight = activeIdleH.coerceIn(22f, 52f).dp
                    targetCorner = activeIdleCorner.dp
                } else {
                    val splitSideReserve = if (isSplitDual) {
                        profile.splitBubbleSizeDp.coerceIn(28f, 56f) + profile.splitBubbleGapDp.coerceIn(2f, 28f)
                    } else {
                        0f
                    }
                    targetWidth = IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(
                        profileCompactWidthDp = profile.compactWidthDp,
                        isSplitDual = isSplitDual,
                        sideReserveDp = splitSideReserve
                    ).dp
                    targetHeight = profile.compactHeightDp.coerceIn(24f, 68f).dp
                    targetCorner = (targetHeight.value / 2f).coerceAtLeast(15f).dp
                }
            }
            IslandDisplayMode.TRANSIENT_ALERT -> {
                if (state.primaryItem.isSystemConfigAlert()) {
                    // Dedicated unified System Status / Config geometry (Charge, Wallet Pay, Unlock, Earbuds, Ringer)
                    targetWidth = profile.systemWidthDp.coerceIn(104f, 340f).dp
                    targetHeight = profile.systemHeightDp.coerceIn(26f, 68f).dp
                    targetCorner = (targetHeight.value / 2f).coerceAtLeast(16f).dp
                } else {
                    targetWidth = profile.notifWidthDp.coerceIn(100f, 356f).dp
                    targetHeight = profile.notifHeightDp.coerceIn(26f, 96f).dp
                    targetCorner = (targetHeight.value / 2f).coerceAtLeast(18f).dp
                }
            }
            IslandDisplayMode.EXPANDED -> {
                targetWidth = profile.expandedWidthDp.coerceIn(140f, 356f).dp
                val userExpandedH = profile.expandedHeightDp.coerceIn(76f, 340f)
                targetHeight = when (val p = state.primaryItem) {
                    is NotificationIslandItem -> max(userExpandedH, if (state.isReplyInputFocused) 222f else 174f).dp
                    is QuickActionsIslandItem -> {
                        val hasStudyPinRow = p.pageIndex == 0 && prefs.quickStudyPinEnabled
                        val hasMultiTorch = p.pageIndex == 0 && state.isTorchOn && state.torchMaxLevel > 1
                        val minQuickH = when {
                            hasMultiTorch && hasStudyPinRow -> 322f
                            hasMultiTorch -> 292f
                            hasStudyPinRow -> 290f
                            p.pageIndex == 2 -> if (state.calendarWeekMode) 296f else 272f
                            else -> 256f
                        }
                        max(userExpandedH, minQuickH).dp
                    }
                    is MediaIslandItem -> {
                        val minMediaH = when {
                            state.isQueueOpen -> max(userExpandedH + 122f, 356f)
                            state.isLyricsEnabled && prefs.lyricsTwoLineMode -> max(userExpandedH + 124f, 364f)
                            state.isLyricsEnabled -> max(userExpandedH + 86f, 324f)
                            state.isSleepTimerMenuOpen -> max(userExpandedH + 56f, 296f)
                            else -> max(userExpandedH, 254f)
                        }
                        minMediaH.dp
                    }
                    is AlarmRingingIslandItem -> max(userExpandedH, 186f).dp
                    is CallIslandItem -> max(userExpandedH, 208f).dp
                    is WalletPaymentIslandItem -> max(userExpandedH, 174f).dp
                    is TimerIslandItem -> max(userExpandedH, if (p.isPomodoro) 206f else 178f).dp
                    is NavigationIslandItem -> max(userExpandedH, 172f).dp
                    is DownloadProgressIslandItem -> max(userExpandedH, 168f).dp
                    is ChargingIslandItem, is BluetoothIslandItem -> max(userExpandedH, 156f).dp
                    else -> max(userExpandedH, 248f).dp
                }
                targetCorner = profile.expandedCornerRadiusDp.coerceIn(8f, 48f).dp
            }
        }

        // Dynamic camera-safe gap derived from actual OPPO A6 Pro 5G display cutout (never overlaps lens!)
        val detectedCutoutDp = if (cal.cutoutDetected && cal.cutoutWidthPx > 0) {
            (cal.cutoutWidthPx / density) + 14f
        } else {
            38f
        }
        val cameraGapDp: Dp = detectedCutoutDp.coerceIn(34f, 50f).dp
        val pillHorizontalPad: Dp = when {
            targetWidth < 140.dp -> 11.dp
            else -> 14.dp
        }

        // Smart top clearance inside Expanded Panel: automatically adapts per Home / Lock offset!
        val cutoutBottomDp = if (cal.cutoutDetected && cal.cutoutHeightPx > 0) {
            (cal.cutoutTopPx + cal.cutoutHeightPx) / density
        } else {
            profile.idleOffsetYDp + activeIdleH
        }
        val expandedTopClearance: Dp = (cutoutBottomDp - profile.expandedOffsetYDp + 8f).coerceIn(14f, 50f).dp

        // Silky, non-bouncy Fluid Motion physics: critically-damped glide on expand/panel, crisp smooth morph on pills
        val damping = cal.springDamping.coerceIn(0.70f, 1.0f)
        val stiffness = cal.springStiffness.coerceIn(260f, 900f)
        val isExpandedNow = state.displayMode == IslandDisplayMode.EXPANDED

        val sizeAnimSpec = if (isExpandedNow) {
            tween<Dp>(durationMillis = 300, easing = FluidSilkEasing)
        } else {
            spring<Dp>(dampingRatio = damping.coerceAtLeast(0.92f), stiffness = stiffness)
        }
        val cornerAnimSpec = if (isExpandedNow) {
            tween<Dp>(durationMillis = 280, easing = FluidSilkEasing)
        } else {
            spring<Dp>(dampingRatio = damping.coerceAtLeast(0.94f), stiffness = stiffness)
        }

        val animatedWidth by animateDpAsState(
            targetValue = targetWidth,
            animationSpec = sizeAnimSpec,
            label = "islandWidth"
        )
        val animatedHeight by animateDpAsState(
            targetValue = targetHeight,
            animationSpec = sizeAnimSpec,
            label = "islandHeight"
        )
        val animatedCorner by animateDpAsState(
            targetValue = targetCorner,
            animationSpec = cornerAnimSpec,
            label = "islandCorner"
        )

        val splitFraction by animateFloatAsState(
            targetValue = if (isSplitDual) 1f else 0f,
            animationSpec = spring(dampingRatio = damping.coerceAtLeast(0.90f), stiffness = stiffness),
            label = "splitFraction"
        )

        val isPureIdleVisual = (state.displayMode == IslandDisplayMode.ALWAYS_ON_PILL || isIdleWithDetachedBubble) && !showPrivacyDots
        val idleBorderOff = isPureIdleVisual && prefs.idleBorderColorMode == IDLE_BORDER_OFF
        val idleBorderRainbow = isPureIdleVisual && prefs.idleBorderColorMode == IDLE_BORDER_RAINBOW
        val idleBorderBrightness = prefs.idleBorderBrightness.coerceIn(0.15f, 1.0f)
        val idleBorderWidth = prefs.idleBorderWidthDp.coerceIn(0.5f, 2.5f).dp
        val idlePackColors = remember(overlayZones) { overlayZones.zoneColors() }
        val idleRainbowColors = remember(overlayZones) { overlayZones.rainbowSpectrum() }
        val idleRainbowMatrix = remember { android.graphics.Matrix() }
        val idleSelectedColor = idlePackColors.getOrElse(prefs.idleBorderColorMode) { PastelBlueAccent }

        // Optional slow 7-color pastel rotation ONLY when Rainbow + Motion enabled + Idle + Screen ON (0% idle drain otherwise)
        var rainbowAngleDeg by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(idleBorderRainbow, prefs.idleBorderRainbowAnimated, isScreenOn, prefs.powerMode) {
            if (idleBorderRainbow && prefs.idleBorderRainbowAnimated && isScreenOn) {
                val frameMs = when (prefs.powerMode) {
                    PowerMode.ECO -> 50L
                    PowerMode.BALANCED -> 32L
                    PowerMode.SMOOTH -> 20L
                }
                val stepDeg = when (prefs.powerMode) {
                    PowerMode.ECO -> 2.4f
                    PowerMode.BALANCED -> 1.8f
                    PowerMode.SMOOTH -> 1.2f
                }
                while (true) {
                    rainbowAngleDeg = (rainbowAngleDeg + stepDeg) % 360f
                    delay(frameMs)
                }
            } else {
                rainbowAngleDeg = 0f
            }
        }

        val rawAccent = state.primaryItem?.accentColor?.let { Color(it) } ?: PastelBlueAccent
        val borderColor by animateColorAsState(
            targetValue = when {
                state.displayMode == IslandDisplayMode.HIDDEN -> Color.Transparent
                idleBorderOff -> Color.Transparent
                state.primaryItem is CallIslandItem -> SuperVoocGreen.copy(alpha = 0.65f)
                state.primaryItem is ChargingIslandItem && prefs.superVoocEffectEnabled -> SuperVoocGreen.copy(alpha = 0.65f)
                state.primaryItem is WalletPaymentIslandItem -> PastelMintSoft.copy(alpha = 0.65f)
                state.primaryItem is TimerIslandItem -> (if ((state.primaryItem as TimerIslandItem).kind == TimerKind.POMODORO_BREAK) SuperVoocGreen else ZoneTimeAccent).copy(alpha = 0.62f)
                state.primaryItem is QuickActionsIslandItem -> (if ((state.primaryItem as QuickActionsIslandItem).pageIndex == 2) ZoneTimeAccent else PastelBlueAccent).copy(alpha = 0.54f)
                state.primaryItem is BluetoothIslandItem -> ZoneAudioAccent.copy(alpha = 0.60f)
                state.primaryItem is DownloadProgressIslandItem -> ZoneAudioAccent.copy(alpha = 0.58f)
                state.primaryItem is UnlockIslandItem -> PastelBlueAccent.copy(alpha = 0.70f)
                prefs.adaptiveGlowEnabled && state.primaryItem != null -> rawAccent.copy(alpha = 0.50f)
                showPrivacyDots -> (if (state.isCameraInUse) PrivacyCamGreen else PrivacyMicOrange).copy(alpha = 0.45f)
                else -> idleSelectedColor.copy(alpha = idleBorderBrightness)
            },
            animationSpec = tween(220),
            label = "islandBorder"
        )

        val isVisibleSurface = state.displayMode != IslandDisplayMode.HIDDEN
        val shape = RoundedCornerShape(animatedCorner)
        val shouldMaskLockscreen = state.isLocked && prefs.maskSensitiveOnLockscreen

        val bubbleSize by animateDpAsState(
            targetValue = profile.splitBubbleSizeDp.coerceIn(22f, 56f).dp,
            animationSpec = spring(dampingRatio = damping.coerceAtLeast(0.90f), stiffness = stiffness),
            label = "splitBubbleSize"
        )
        val bubbleGap by animateDpAsState(
            targetValue = profile.splitBubbleGapDp.coerceIn(0f, 28f).dp,
            animationSpec = spring(dampingRatio = damping.coerceAtLeast(0.90f), stiffness = stiffness),
            label = "splitBubbleGap"
        )
        val bubbleOnLeft = profile.splitBubbleOnLeft
        val sideBalanceWidth = (bubbleSize + bubbleGap) * splitFraction.coerceIn(0f, 1f)
        val secondary = state.secondaryItem

        // Unified Static GPU Ambient Glow for ALL Expanded Panels (0% extra battery!)
        val showExpandedAmbient = state.displayMode == IslandDisplayMode.EXPANDED && prefs.ambientAlbumGlowEnabled
        val (targetAmb1, targetAmb2) = if (showExpandedAmbient) {
            resolveAmbientColors(state.primaryItem, overlayZones)
        } else {
            AmoledBlack to AmoledBlack
        }
        val ambientColor1 by animateColorAsState(targetValue = targetAmb1, animationSpec = tween(320), label = "ambient1")
        val ambientColor2 by animateColorAsState(targetValue = targetAmb2, animationSpec = tween(320), label = "ambient2")

        // Real-time horizontal drag feedback when swiping an Expanded Notification or Ringing Alarm left/right to dismiss
        val isExpandedNotif = state.displayMode == IslandDisplayMode.EXPANDED &&
            (state.primaryItem is NotificationIslandItem || state.primaryItem is AlarmRingingIslandItem)
        var notifSwipeRawX by remember(state.primaryItem?.id, state.displayMode) { mutableFloatStateOf(0f) }
        val animatedNotifSwipeX by animateFloatAsState(
            targetValue = if (isExpandedNotif) notifSwipeRawX else 0f,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 550f),
            label = "notifSwipeX"
        )
        val notifSwipeAlpha = if (isExpandedNotif) {
            (1f - (abs(animatedNotifSwipeX) / 280f)).coerceIn(0.32f, 1f)
        } else {
            1f
        }

        Row(
            modifier = Modifier
                .offset { IntOffset(burnInShiftX, 0) }
                .graphicsLayer {
                    if (isExpandedNotif) {
                        translationX = animatedNotifSwipeX * 0.55f
                        alpha = notifSwipeAlpha
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (sideBalanceWidth > 0.5.dp) {
                if (bubbleOnLeft && secondary != null) {
                    SplitBubbleAssembly(
                        secondary = secondary,
                        bubbleSize = bubbleSize,
                        bubbleGap = bubbleGap,
                        splitFraction = splitFraction,
                        onLeft = true,
                        adaptiveGlow = prefs.adaptiveGlowEnabled,
                        isScreenOn = isScreenOn,
                        powerMode = prefs.powerMode,
                        onClick = { coordinator.onSecondaryBubbleTap() }
                    )
                } else {
                    Spacer(modifier = Modifier.width(sideBalanceWidth))
                }
            }

            // Primary Dynamic Island Pill / Panel
            Box(
                modifier = Modifier
                    .width(animatedWidth)
                    .height(animatedHeight)
                    .clip(shape)
                    .background(if (isVisibleSurface) AmoledBlack else Color.Transparent)
                    .then(
                        if (isVisibleSurface && !idleBorderOff) {
                            if (idleBorderRainbow) {
                                val litRainbowArgb = remember(idleRainbowColors, idleBorderBrightness) {
                                    (idleRainbowColors + idleRainbowColors.first())
                                        .map { it.copy(alpha = idleBorderBrightness).toArgb() }
                                        .toIntArray()
                                }
                                Modifier.drawWithContent {
                                    drawContent()
                                    val strokePx = idleBorderWidth.toPx()
                                    val half = strokePx / 2f
                                    val cornerPx = (animatedCorner.toPx() - half).coerceAtLeast(0f)
                                    val shader = android.graphics.SweepGradient(
                                        center.x,
                                        center.y,
                                        litRainbowArgb,
                                        null
                                    )
                                    idleRainbowMatrix.reset()
                                    idleRainbowMatrix.setRotate(rainbowAngleDeg, center.x, center.y)
                                    shader.setLocalMatrix(idleRainbowMatrix)
                                    drawRoundRect(
                                        brush = ShaderBrush(shader),
                                        topLeft = Offset(half, half),
                                        size = Size(size.width - strokePx, size.height - strokePx),
                                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                                        style = Stroke(width = strokePx)
                                    )
                                }
                            } else {
                                val resolvedWidth = when {
                                    isPureIdleVisual -> idleBorderWidth
                                    (state.primaryItem is ChargingIslandItem && prefs.superVoocEffectEnabled) ||
                                        state.primaryItem is CallIslandItem ||
                                        state.primaryItem is AlarmRingingIslandItem ||
                                        state.primaryItem is WalletPaymentIslandItem ||
                                        isExpandedNow -> 1.15.dp
                                    else -> 0.9.dp
                                }
                                val idleHighlightWhite = (0.14f + idleBorderBrightness * 0.36f).coerceIn(0.14f, 0.50f)
                                Modifier.border(
                                    width = resolvedWidth,
                                    brush = Brush.linearGradient(
                                        colors = when {
                                            isExpandedNow -> listOf(
                                                Color.White.copy(alpha = 0.28f),
                                                borderColor.copy(alpha = 0.72f),
                                                Color.White.copy(alpha = 0.08f),
                                                borderColor.copy(alpha = 0.42f)
                                            )
                                            isPureIdleVisual -> listOf(
                                                borderColor,
                                                Color.White.copy(alpha = idleHighlightWhite),
                                                borderColor.copy(alpha = (idleBorderBrightness * 0.65f).coerceIn(0.10f, 1f)),
                                                borderColor
                                            )
                                            else -> listOf(
                                                borderColor,
                                                Color.White.copy(alpha = 0.16f),
                                                borderColor.copy(alpha = 0.34f),
                                                borderColor
                                            )
                                        }
                                    ),
                                    shape = shape
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .pointerInput(state.displayMode, prefs.iosGestureMode) {
                        detectTapGestures(
                            onTap = { coordinator.onShortTap() },
                            onLongPress = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                coordinator.onLongPress()
                            }
                        )
                    }
                    .pointerInput(state.displayMode, state.isExpanded, isExpandedNotif) {
                        var sumX = 0f
                        var sumY = 0f
                        detectDragGestures(
                            onDragStart = {
                                sumX = 0f
                                sumY = 0f
                                notifSwipeRawX = 0f
                            },
                            onDrag = { _, dragAmount ->
                                sumX += dragAmount.x
                                sumY += dragAmount.y
                                if (isExpandedNotif && abs(sumX) > abs(sumY)) {
                                    notifSwipeRawX = sumX.coerceIn(-220f, 220f)
                                }
                            },
                            onDragEnd = {
                                val ax = abs(sumX)
                                val ay = abs(sumY)
                                when {
                                    ax > 40f && ax > ay * 1.15f -> coordinator.onHorizontalSwipe(sumX)
                                    ay > 52f && ay > ax * 1.35f -> {
                                        if (sumY > 0f) coordinator.onSwipeDown() else coordinator.onSwipeUp()
                                    }
                                }
                                sumX = 0f
                                sumY = 0f
                                notifSwipeRawX = 0f
                            },
                            onDragCancel = {
                                sumX = 0f
                                sumY = 0f
                                notifSwipeRawX = 0f
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isVisibleSurface) {
                    if (showExpandedAmbient) {
                        AmbientPanelBackdrop(
                            primaryGlow = ambientColor1,
                            secondaryGlow = ambientColor2,
                            intensity = prefs.ambientGlowIntensity,
                            blendTopCutout = profile.expandedOffsetYDp < (cutoutBottomDp - 4f)
                        )
                    }

                    AnimatedContent(
                        targetState = Pair(state.displayMode, state.primaryItem?.id),
                        transitionSpec = {
                            val fromMode = initialState.first
                            val toMode = targetState.first
                            when {
                                // Smooth directional horizontal carousel swipe between Expanded Panels (Media/Call <-> QuickPanel)
                                fromMode == IslandDisplayMode.EXPANDED && toMode == IslandDisplayMode.EXPANDED -> {
                                    val dir = state.panelTransitionDir
                                    val forward = dir >= 0
                                    val slideIn = slideInHorizontally(
                                        animationSpec = tween(260, easing = FluidSilkEasing),
                                        initialOffsetX = { full -> if (forward) (full * 0.24f).roundToInt() else -(full * 0.24f).roundToInt() }
                                    )
                                    val slideOut = slideOutHorizontally(
                                        animationSpec = tween(200, easing = FluidSilkEasing),
                                        targetOffsetX = { full -> if (forward) -(full * 0.18f).roundToInt() else (full * 0.18f).roundToInt() }
                                    )
                                    (slideIn + fadeIn(tween(220, easing = FluidSilkEasing)) + scaleIn(tween(240, easing = FluidSilkEasing), initialScale = 0.97f)) togetherWith
                                        (slideOut + fadeOut(tween(150, easing = FluidSilkEasing)) + scaleOut(tween(180, easing = FluidSilkEasing), targetScale = 0.97f))
                                }
                                // Silky notch-anchored bloom when expanding Island -> Panel (zero harsh pop or bounce!)
                                toMode == IslandDisplayMode.EXPANDED -> {
                                    (fadeIn(tween(230, delayMillis = 35, easing = FluidSilkEasing)) +
                                        scaleIn(
                                            animationSpec = tween(260, easing = FluidSilkEasing),
                                            initialScale = 0.93f,
                                            transformOrigin = TransformOrigin(0.5f, 0.10f)
                                        )) togetherWith
                                        (fadeOut(tween(110, easing = FluidSilkEasing)) +
                                            scaleOut(
                                                animationSpec = tween(120, easing = FluidSilkEasing),
                                                targetScale = 0.96f,
                                                transformOrigin = TransformOrigin(0.5f, 0.10f)
                                            ))
                                }
                                // Crisp fluid reveal when collapsing Panel -> Island or switching pills
                                else -> {
                                    fadeIn(animationSpec = tween(180, easing = FluidSilkEasing)) togetherWith
                                        fadeOut(animationSpec = tween(110, easing = FluidSilkEasing))
                                }
                            }
                        },
                        label = "islandContent"
                    ) { (mode, _) ->
                        val item = state.primaryItem
                        when (mode) {
                            IslandDisplayMode.ALWAYS_ON_PILL -> AlwaysOnPillContent(
                                showInfoStrip = prefs.alwaysOnPill && prefs.showNetworkSpeedOnIdlePill,
                                infoMode = prefs.idlePillInfoMode,
                                weather = state.weatherSnapshot,
                                isScreenOn = isScreenOn,
                                showPrivacyDots = showPrivacyDots,
                                cameraActive = state.isCameraInUse,
                                micActive = effectiveMicActive,
                                coordinator = coordinator,
                                batteryPct = state.batteryPct,
                                isCharging = state.isCharging,
                                cameraGapDp = cameraGapDp,
                                horizontalPadDp = pillHorizontalPad,
                                pillWidthDp = targetWidth
                            )
                            IslandDisplayMode.COMPACT_SINGLE, IslandDisplayMode.SPLIT_DUAL -> {
                                if (item == null) {
                                    AlwaysOnPillContent(
                                        showInfoStrip = prefs.alwaysOnPill && prefs.showNetworkSpeedOnIdlePill,
                                        infoMode = prefs.idlePillInfoMode,
                                        weather = state.weatherSnapshot,
                                        isScreenOn = isScreenOn,
                                        showPrivacyDots = showPrivacyDots,
                                        cameraActive = state.isCameraInUse,
                                        micActive = effectiveMicActive,
                                        coordinator = coordinator,
                                        batteryPct = state.batteryPct,
                                        isCharging = state.isCharging,
                                        cameraGapDp = cameraGapDp,
                                        horizontalPadDp = pillHorizontalPad,
                                        pillWidthDp = targetWidth
                                    )
                                } else {
                                    when (item) {
                                        is MediaIslandItem -> CompactMediaContent(
                                            item = item,
                                            cameraGapDp = cameraGapDp,
                                            hPad = pillHorizontalPad,
                                            isScreenOn = isScreenOn,
                                            powerMode = prefs.powerMode
                                        )
                                        is CallIslandItem -> CompactCallContent(
                                            item = item,
                                            cameraGapDp = cameraGapDp,
                                            hPad = pillHorizontalPad,
                                            isScreenOn = isScreenOn,
                                            powerMode = prefs.powerMode,
                                            pillWidthDp = targetWidth,
                                            isSplitDual = isSplitDual
                                        )
                                        is AlarmRingingIslandItem -> CompactAlarmRingingContent(item, cameraGapDp, pillHorizontalPad)
                                        is TimerIslandItem -> CompactTimerContent(
                                            item = item,
                                            cameraGapDp = cameraGapDp,
                                            hPad = pillHorizontalPad,
                                            isSplitDual = isSplitDual,
                                            pillWidthDp = targetWidth
                                        )
                                        is NavigationIslandItem -> CompactNavigationContent(item, cameraGapDp, pillHorizontalPad)
                                        is DownloadProgressIslandItem -> CompactDownloadContent(
                                            item = item,
                                            cameraGapDp = cameraGapDp,
                                            hPad = pillHorizontalPad,
                                            isScreenOn = isScreenOn,
                                            powerMode = prefs.powerMode,
                                            pillWidthDp = targetWidth,
                                            isSplitDual = isSplitDual
                                        )
                                        is VnLiveActivityIslandItem -> CompactVnLiveActivityContent(item, cameraGapDp, pillHorizontalPad)
                                        else -> Box(modifier = Modifier.fillMaxSize())
                                    }
                                }
                            }
                            IslandDisplayMode.TRANSIENT_ALERT -> {
                                when (item) {
                                    is UnlockIslandItem -> TransientUnlockContent(cameraGapDp, pillHorizontalPad)
                                    is CallIslandItem -> TransientCallContent(item, coordinator, cameraGapDp, pillHorizontalPad)
                                    is NotificationIslandItem -> TransientNotificationContent(
                                        item = item,
                                        maskOnLockscreen = shouldMaskLockscreen,
                                        cameraGapDp = cameraGapDp,
                                        hPad = pillHorizontalPad,
                                        pillWidthDp = targetWidth
                                    )
                                    is ChargingIslandItem -> TransientChargingContent(item, prefs.superVoocEffectEnabled, cameraGapDp, pillHorizontalPad, targetWidth)
                                    is BluetoothIslandItem -> TransientBluetoothContent(item, cameraGapDp, pillHorizontalPad, targetWidth)
                                    is RingerIslandItem -> TransientRingerContent(item, cameraGapDp, pillHorizontalPad)
                                    is WalletPaymentIslandItem -> TransientWalletContent(item, cameraGapDp, pillHorizontalPad)
                                    is OtpIslandItem -> TransientOtpContent(item, coordinator, cameraGapDp, pillHorizontalPad)
                                    else -> Box(modifier = Modifier.fillMaxSize())
                                }
                            }
                            IslandDisplayMode.EXPANDED -> {
                                when (item) {
                                    is CallIslandItem -> ExpandedCallContent(item, coordinator, expandedTopClearance, isScreenOn, prefs.powerMode)
                                    is AlarmRingingIslandItem -> ExpandedAlarmRingingContent(item, coordinator, expandedTopClearance)
                                    is NotificationIslandItem -> ExpandedNotificationContent(
                                        item = item,
                                        maskOnLockscreen = shouldMaskLockscreen,
                                        coordinator = coordinator,
                                        topClearance = expandedTopClearance,
                                        appLanguage = prefs.appLanguage
                                    )
                                    is MediaIslandItem -> ExpandedMediaContent(
                                        item = item,
                                        batteryPct = state.batteryPct,
                                        isCharging = state.isCharging,
                                        connectedEarbuds = state.connectedEarbuds,
                                        isLyricsEnabled = state.isLyricsEnabled,
                                        isQueueOpen = state.isQueueOpen,
                                        isSleepTimerMenuOpen = state.isSleepTimerMenuOpen,
                                        lyricsState = state.lyricsState,
                                        lyricsOffsetMs = state.lyricsOffsetMs,
                                        lyricsTwoLineMode = prefs.lyricsTwoLineMode,
                                        marqueeSpeedDp = prefs.marqueeSpeedDp,
                                        sleepTimerMode = state.sleepTimerMode,
                                        sleepTimerRemainingMs = state.sleepTimerRemainingMs,
                                        availableMediaSessions = state.availableMediaSessions,
                                        coordinator = coordinator,
                                        topClearance = expandedTopClearance,
                                        isScreenOn = isScreenOn,
                                        powerMode = prefs.powerMode
                                    )
                                    is TimerIslandItem -> ExpandedTimerContent(
                                        item = item,
                                        dailyFocusSessions = prefs.dailyFocusSessions,
                                        dailyFocusMinutes = prefs.dailyFocusMinutes,
                                        dailyFocusDateIso = prefs.dailyFocusDateIso,
                                        coordinator = coordinator,
                                        topClearance = expandedTopClearance
                                    )
                                    is NavigationIslandItem -> ExpandedNavigationContent(item, coordinator, expandedTopClearance)
                                    is DownloadProgressIslandItem -> ExpandedDownloadContent(item, coordinator, expandedTopClearance)
                                    is VnLiveActivityIslandItem -> ExpandedVnLiveActivityContent(item, coordinator, expandedTopClearance)
                                    is OtpIslandItem -> ExpandedOtpContent(item, coordinator, expandedTopClearance)
                                    is QuickActionsIslandItem -> ExpandedQuickActionsContent(
                                        item = item,
                                        batteryPct = state.batteryPct,
                                        isCharging = state.isCharging,
                                        hasActiveMedia = state.hasActiveMedia,
                                        hasActiveCall = state.hasActiveCall,
                                        isAccessibilityActive = state.accessibilityConnected,
                                        torchLevel = state.torchLevel,
                                        torchMaxLevel = state.torchMaxLevel,
                                        connectedEarbuds = state.connectedEarbuds,
                                        weather = state.weatherSnapshot,
                                        quickStudyPinText = prefs.quickStudyPinText,
                                        quickStudyPinEnabled = prefs.quickStudyPinEnabled,
                                        hasActiveAlarm = prefs.customAlarms.any { it.enabled } || state.nextSystemAlarmTriggerMs != null,
                                        nextSystemAlarmTriggerMs = state.nextSystemAlarmTriggerMs,
                                        quickControlSlots = prefs.quickControlSlots,
                                        sleepTimerActive = state.sleepTimerMode != SleepTimerMode.OFF,
                                        todayEvents = state.todayCalendarEvents,
                                        weekDays = state.weekCalendarDays,
                                        nextWeekDays = state.nextWeekCalendarDays,
                                        calendarWeekMode = state.calendarWeekMode,
                                        calendarWeekOffset = state.calendarWeekOffset,
                                        hasCalendarPermission = state.hasCalendarPermission,
                                        panelTransitionDir = state.panelTransitionDir,
                                        appLanguage = prefs.appLanguage,
                                        quickLaunchPackages = prefs.quickLaunchPackages,
                                        coordinator = coordinator,
                                        topClearance = expandedTopClearance
                                    )
                                    is ChargingIslandItem -> ExpandedChargingContent(item, coordinator, expandedTopClearance)
                                    is WalletPaymentIslandItem -> ExpandedWalletContent(item, coordinator, expandedTopClearance)
                                    is BluetoothIslandItem -> ExpandedBluetoothContent(item, coordinator, expandedTopClearance)
                                    else -> ExpandedQuickActionsContent(
                                        item = QuickActionsIslandItem(isTorchOn = state.isTorchOn),
                                        batteryPct = state.batteryPct,
                                        isCharging = state.isCharging,
                                        hasActiveMedia = state.hasActiveMedia,
                                        hasActiveCall = state.hasActiveCall,
                                        isAccessibilityActive = state.accessibilityConnected,
                                        torchLevel = state.torchLevel,
                                        torchMaxLevel = state.torchMaxLevel,
                                        connectedEarbuds = state.connectedEarbuds,
                                        weather = state.weatherSnapshot,
                                        quickStudyPinText = prefs.quickStudyPinText,
                                        quickStudyPinEnabled = prefs.quickStudyPinEnabled,
                                        hasActiveAlarm = prefs.customAlarms.any { it.enabled } || state.nextSystemAlarmTriggerMs != null,
                                        nextSystemAlarmTriggerMs = state.nextSystemAlarmTriggerMs,
                                        quickControlSlots = prefs.quickControlSlots,
                                        sleepTimerActive = state.sleepTimerMode != SleepTimerMode.OFF,
                                        todayEvents = state.todayCalendarEvents,
                                        weekDays = state.weekCalendarDays,
                                        nextWeekDays = state.nextWeekCalendarDays,
                                        calendarWeekMode = state.calendarWeekMode,
                                        calendarWeekOffset = state.calendarWeekOffset,
                                        hasCalendarPermission = state.hasCalendarPermission,
                                        panelTransitionDir = state.panelTransitionDir,
                                        appLanguage = prefs.appLanguage,
                                        quickLaunchPackages = prefs.quickLaunchPackages,
                                        coordinator = coordinator,
                                        topClearance = expandedTopClearance
                                    )
                                }
                            }
                            IslandDisplayMode.HIDDEN -> Unit
                        }
                    }

                    // Overlay Glowing Camera / Mic Privacy Dots unobtrusively when Expanded or Busy
                    if (showPrivacyDots &&
                        state.displayMode != IslandDisplayMode.ALWAYS_ON_PILL &&
                        !(state.displayMode == IslandDisplayMode.SPLIT_DUAL && state.primaryItem == null)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = if (state.displayMode == IslandDisplayMode.EXPANDED) 10.dp else 3.dp,
                                    end = if (state.displayMode == IslandDisplayMode.EXPANDED) 16.dp else 6.dp
                                ),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            PrivacyGlowDots(
                                cameraActive = state.isCameraInUse,
                                micActive = effectiveMicActive,
                                dotSize = if (state.displayMode == IslandDisplayMode.EXPANDED) 6.5.dp else 5.dp
                            )
                        }
                    }
                }
            }

            if (sideBalanceWidth > 0.5.dp) {
                if (!bubbleOnLeft && secondary != null) {
                    SplitBubbleAssembly(
                        secondary = secondary,
                        bubbleSize = bubbleSize,
                        bubbleGap = bubbleGap,
                        splitFraction = splitFraction,
                        onLeft = false,
                        adaptiveGlow = prefs.adaptiveGlowEnabled,
                        isScreenOn = isScreenOn,
                        powerMode = prefs.powerMode,
                        onClick = { coordinator.onSecondaryBubbleTap() }
                    )
                } else {
                    Spacer(modifier = Modifier.width(sideBalanceWidth))
                }
            }
        }
    }
}

private fun resolveAmbientColors(item: IslandItem?, zones: IslandZonePalette): Pair<Color, Color> {
    return when (item) {
        // Media Panel stays 100% exempt — dynamic album-art ambient glow!
        is MediaIslandItem -> Color(item.ambientGlowColor) to Color(item.ambientSecondaryColor)
        is CallIslandItem, is ChargingIslandItem, is WalletPaymentIslandItem, is NavigationIslandItem ->
            deriveZoneAmbientPair(zones.z6Energy)
        is AlarmRingingIslandItem ->
            deriveZoneAmbientPair(zones.z8Weather)
        is QuickActionsIslandItem ->
            deriveZoneAmbientPair(if (item.pageIndex == 2) zones.z4Time else zones.z1System)
        is BluetoothIslandItem, is DownloadProgressIslandItem ->
            deriveZoneAmbientPair(zones.z2Audio)
        is NotificationIslandItem -> {
            val base = Color(item.accentColor)
            base.copy(alpha = 0.60f) to zones.overlayExpandedBg
        }
        is VnLiveActivityIslandItem -> deriveZoneAmbientPair(Color(item.accentColor))
        is OtpIslandItem -> deriveZoneAmbientPair(zones.z6Energy)
        is TimerIslandItem ->
            deriveZoneAmbientPair(if (item.kind == TimerKind.POMODORO_BREAK) zones.z6Energy else zones.z4Time)
        else -> deriveZoneAmbientPair(zones.z1System)
    }
}
