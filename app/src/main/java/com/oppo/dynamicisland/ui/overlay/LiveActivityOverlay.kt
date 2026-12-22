package com.oppo.dynamicisland.ui.overlay

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Straight
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.UTurnLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.NavDirection
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// --- Live Activities ---
@Composable
internal fun CompactTimerContent(
    item: TimerIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    isSplitDual: Boolean = false,
    pillWidthDp: Dp = 190.dp
) {
    val accent = if (item.kind == TimerKind.POMODORO_BREAK) SuperVoocGreen else ZoneTimeAccent
    val icon = when (item.kind) {
        TimerKind.COUNTDOWN -> Icons.Rounded.HourglassTop
        TimerKind.STOPWATCH -> Icons.Rounded.Timer
        TimerKind.RECORDER -> Icons.Rounded.Mic
        TimerKind.POMODORO_FOCUS -> Icons.Rounded.SelfImprovement
        TimerKind.POMODORO_BREAK -> Icons.Rounded.LocalCafe
    }
    val isNarrow = IslandOverlayLayoutPolicy.isCompactTimerNarrow(pillWidthDp.value, isSplitDual)
    val adaptivePad = minOf(hPad.value, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(pillWidthDp.value)).dp
    val tightTimerText = pillWidthDp.value < 140f

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            PastelIconBadge(
                icon = icon,
                accent = accent,
                size = if (tightTimerText) 20.dp else 21.dp,
                iconSize = if (tightTimerText) 11.5.dp else 12.5.dp,
                cornerRadius = 10.5.dp,
                contentDescription = item.label
            )
            if (!isNarrow) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.label,
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        right = {
            if (!isNarrow && item.focusMuteActive) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = null,
                    tint = ZoneStyleAccent.copy(alpha = 0.88f),
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.5.dp))
            }
            Text(
                text = formatTime(item.remainingOrElapsedMs),
                color = accent,
                fontSize = if (tightTimerText) 10.2.sp else 11.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    )
}

@Composable
internal fun ExpandedTimerContent(
    item: TimerIslandItem,
    dailyFocusSessions: Int,
    dailyFocusMinutes: Int,
    dailyFocusDateIso: String,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = if (item.kind == TimerKind.POMODORO_BREAK) SuperVoocGreen else ZoneTimeAccent
    val todayIso = remember {
        try { java.time.LocalDate.now().toString() } catch (_: Exception) { "" }
    }
    val showDailyStats = item.isPomodoro && dailyFocusDateIso == todayIso && dailyFocusSessions > 0
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (item.kind) {
                            TimerKind.COUNTDOWN -> Icons.Rounded.HourglassTop
                            TimerKind.STOPWATCH -> Icons.Rounded.Timer
                            TimerKind.RECORDER -> Icons.Rounded.Mic
                            TimerKind.POMODORO_FOCUS -> Icons.Rounded.SelfImprovement
                            TimerKind.POMODORO_BREAK -> Icons.Rounded.LocalCafe
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (showDailyStats) {
                            "${if (item.isRunning) s.timerRunning else s.timerPaused} • ${s.dailyFocusShort(dailyFocusSessions, dailyFocusMinutes)}"
                        } else {
                            if (item.isRunning) s.timerRunning else s.timerPaused
                        },
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatTime(item.remainingOrElapsedMs),
                color = accent,
                fontSize = 24.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Pomodoro Focus Mute status pill + quick +1m extender
        if (item.isPomodoro) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val muteTint = if (item.focusMuteActive) ZoneStyleAccent else Color.White.copy(alpha = 0.62f)
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (item.focusMuteActive) ZoneStyleAccent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f))
                        .border(
                            width = 0.7.dp,
                            color = if (item.focusMuteActive) ZoneStyleAccent.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            coordinator.notifyExpandedUserInteraction()
                            coordinator.timerEngine.togglePomodoroFocusMute()
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (item.focusMuteActive) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = muteTint,
                        modifier = Modifier.size(12.5.dp)
                    )
                    Text(
                        text = when {
                            item.focusMuteActive && item.mutedNotifCount > 0 -> s.pomodoroMutedBadge(item.mutedNotifCount)
                            item.focusMuteActive -> s.pomodoroFocusMuteOn
                            else -> s.pomodoroFocusMuteOff
                        },
                        color = if (item.focusMuteActive) Color.White else Color.White.copy(alpha = 0.70f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(0.7.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(10.dp))
                        .clickable {
                            coordinator.notifyExpandedUserInteraction()
                            coordinator.timerEngine.addOneMinute()
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
                    Text(
                        text = "1m",
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                    )
                }
            }
        }

        if (item.totalDurationMs > 0L && !item.isPomodoro) {
            val prog = (item.remainingOrElapsedMs.toFloat() / item.totalDurationMs.toFloat()).coerceIn(0f, 1f)
            SmoothCapsuleProgressBar(
                progress = prog,
                accent = accent,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (item.isInternal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressivePillButton(
                    label = if (item.isRunning) s.pause else s.resume,
                    accent = accent,
                    icon = if (item.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    filled = true,
                    modifier = Modifier.weight(1.08f),
                    onClick = { coordinator.timerEngine.togglePauseResume() }
                )
                if (item.isPomodoro) {
                    ExpressivePillButton(
                        label = if (item.kind == TimerKind.POMODORO_FOCUS) s.pomodoroSkipToBreak else s.pomodoroSkipToFocus,
                        accent = if (item.kind == TimerKind.POMODORO_FOCUS) SuperVoocGreen else ZoneTimeAccent,
                        icon = Icons.Rounded.SkipNext,
                        filled = false,
                        modifier = Modifier.weight(0.96f),
                        onClick = { coordinator.timerEngine.skipPomodoroPhase() }
                    )
                } else if (item.kind == TimerKind.COUNTDOWN) {
                    ExpressivePillButton(
                        label = "+1m",
                        accent = accent,
                        icon = Icons.Rounded.Add,
                        filled = false,
                        modifier = Modifier.weight(0.76f),
                        onClick = { coordinator.timerEngine.addOneMinute() }
                    )
                }
                ExpressivePillButton(
                    label = s.stop,
                    accent = CallRed,
                    icon = Icons.Rounded.Close,
                    filled = false,
                    modifier = Modifier.weight(0.86f),
                    onClick = { coordinator.timerEngine.stopAndClear() }
                )
            }
        }
    }
}

@Composable
internal fun CompactNavigationContent(item: NavigationIslandItem, cameraGapDp: Dp, hPad: Dp) {
    val accent = Color(item.accentColor)
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Icon(navDirectionIcon(item.direction), contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(item.distanceText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        right = {
            Text(item.etaText, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    )
}

@Composable
internal fun ExpandedNavigationContent(
    item: NavigationIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(navDirectionIcon(item.direction), contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.instruction, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${item.distanceText} • ${item.etaText}", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressivePillButton(
                label = s.openGoogleMaps,
                accent = accent,
                icon = Icons.Rounded.Navigation,
                filled = true,
                modifier = Modifier.weight(1f),
                onClick = {
                    coordinator.launchPackageFromOverlay(item.sourcePackage)
                    coordinator.collapse(force = true)
                }
            )
            if (item.isDemo) {
                ExpressivePillButton(
                    label = s.close,
                    accent = CallRed,
                    icon = Icons.Rounded.Close,
                    filled = false,
                    modifier = Modifier.weight(0.60f),
                    onClick = { coordinator.removeItem(item.id) }
                )
            }
        }
    }
}

/**
 * Cutout-safe Downloading / Sending pill: gentle icon motion on left, crisp circular progress ring + % on right!
 */
@Composable
internal fun CompactDownloadContent(
    item: DownloadProgressIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    isScreenOn: Boolean,
    powerMode: PowerMode,
    pillWidthDp: Dp = 190.dp,
    isSplitDual: Boolean = false
) {
    val accent = if (item.isUploading) SuperVoocGreen else ZoneAudioAccent
    val pct = (item.progressFraction * 100f).roundToInt().coerceIn(0, 100)
    val isNarrow = IslandOverlayLayoutPolicy.isCompactDownloadNarrow(pillWidthDp.value, isSplitDual)
    val adaptivePad = minOf(hPad.value, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(pillWidthDp.value)).dp
    val tightPctText = pillWidthDp.value < 145f
    val ringProgress = if (item.indeterminate) 0.35f else item.progressFraction.coerceIn(0f, 1f)

    var bobUp by remember { mutableStateOf(false) }
    LaunchedEffect(isScreenOn, powerMode) {
        if (!isScreenOn) return@LaunchedEffect
        val period = when (powerMode) {
            PowerMode.ECO -> 700L
            PowerMode.BALANCED -> 500L
            PowerMode.SMOOTH -> 380L
        }
        while (true) {
            delay(period)
            bobUp = !bobUp
        }
    }
    val bobOffsetY by animateDpAsState(
        targetValue = if (bobUp) (if (item.isUploading) (-1.5).dp else 1.5.dp) else 0.dp,
        animationSpec = tween(260),
        label = "transferBob"
    )

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            if (isNarrow) {
                // Draw circular progress ring around the left upload/download icon so the right side has 100% room for "30%" / "100%"!
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(1.dp)) {
                        val sw = 2.dp.toPx()
                        drawArc(
                            color = accent.copy(alpha = 0.24f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = sw)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * ringProgress,
                            useCenter = false,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        imageVector = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.5.dp).offset(y = bobOffsetY * 0.6f)
                    )
                }
            } else {
                Box(modifier = Modifier.offset(y = bobOffsetY)) {
                    PastelIconBadge(
                        icon = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                        accent = accent,
                        size = 22.dp,
                        iconSize = 13.5.dp,
                        cornerRadius = 8.dp
                    )
                }
            }
        },
        right = {
            if (isNarrow) {
                Text(
                    text = if (item.indeterminate) "..." else "$pct%",
                    color = accent,
                    fontSize = if (tightPctText) 10.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    maxLines = 1,
                    softWrap = false
                )
            } else {
                MiniCircularRingBadge(
                    progress = ringProgress,
                    color = accent,
                    label = if (item.indeterminate) "..." else "$pct%",
                    ringSize = 18.dp
                )
            }
        }
    )
}

@Composable
internal fun ExpandedDownloadContent(
    item: DownloadProgressIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = if (item.isUploading) SuperVoocGreen else ZoneAudioAccent
    val pct = (item.progressFraction * 100f).roundToInt()
    val headerLabel = if (item.indeterminate) {
        item.appName
    } else {
        "${item.appName} · $pct%"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                PastelIconBadge(
                    icon = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                    accent = accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = headerLabel,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.title.isNotBlank() && !item.title.equals(item.appName, ignoreCase = true)) {
                        Text(
                            text = item.title,
                            color = Color.White.copy(alpha = 0.66f),
                            fontSize = 11.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            ToneMatchedControlsButton(
                accent = accent,
                contentDescription = s.openQuickPanelCd,
                size = 30.dp
            ) { coordinator.openQuickActions(0) }
        }

        // Smooth flat rounded horizontal progress bar (trơn ngang per user preference)
        SmoothCapsuleProgressBar(
            progress = item.progressFraction,
            accent = accent,
            indeterminate = item.indeterminate,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

internal fun navDirectionIcon(dir: NavDirection): ImageVector = when (dir) {
    NavDirection.LEFT -> Icons.Rounded.TurnLeft
    NavDirection.RIGHT -> Icons.Rounded.TurnRight
    NavDirection.UTURN -> Icons.Rounded.UTurnLeft
    NavDirection.ARRIVE -> Icons.Rounded.Flag
    NavDirection.STRAIGHT -> Icons.Rounded.Straight
}

// --- Calls & Google Meet (Fixed Interactive Call Panel with Quick Menu + Return-to-Call!) ---
