package com.oppo.dynamicisland.ui.overlay

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    isSplitDual: Boolean = false
) {
    val accent = if (item.kind == TimerKind.POMODORO_BREAK) SuperVoocGreen else ZoneTimeAccent
    val icon = when (item.kind) {
        TimerKind.COUNTDOWN -> Icons.Rounded.HourglassTop
        TimerKind.STOPWATCH -> Icons.Rounded.Timer
        TimerKind.RECORDER -> Icons.Rounded.Mic
        TimerKind.POMODORO_FOCUS -> Icons.Rounded.SelfImprovement
        TimerKind.POMODORO_BREAK -> Icons.Rounded.LocalCafe
    }
    val progressFrac = if (item.totalDurationMs > 0L) {
        (item.remainingOrElapsedMs.toFloat() / item.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else null

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = if (isSplitDual) 10.dp else hPad.coerceAtMost(11.dp),
        left = {
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f))
                    .border(0.7.dp, accent.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = item.label, tint = accent, modifier = Modifier.size(12.5.dp))
            }
            if (!isSplitDual) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = item.label,
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
            } else if (progressFrac != null) {
                Spacer(modifier = Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFrac)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(accent)
                    )
                }
            }
        },
        right = {
            if (item.focusMuteActive) {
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
                fontSize = 11.5.sp,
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(prog)
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.72f), accent)))
                )
            }
        }

        if (item.isInternal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NotificationPillAction(
                    modifier = Modifier.weight(1.08f),
                    icon = if (item.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    label = if (item.isRunning) s.pause else s.resume,
                    highlighted = true,
                    accent = accent,
                    onClick = { coordinator.timerEngine.togglePauseResume() }
                )
                if (item.isPomodoro) {
                    NotificationPillAction(
                        modifier = Modifier.weight(0.96f),
                        icon = Icons.Rounded.SkipNext,
                        label = if (item.kind == TimerKind.POMODORO_FOCUS) s.pomodoroSkipToBreak else s.pomodoroSkipToFocus,
                        highlighted = false,
                        accent = if (item.kind == TimerKind.POMODORO_FOCUS) SuperVoocGreen else ZoneTimeAccent,
                        onClick = { coordinator.timerEngine.skipPomodoroPhase() }
                    )
                } else if (item.kind == TimerKind.COUNTDOWN) {
                    NotificationPillAction(
                        modifier = Modifier.weight(0.76f),
                        icon = Icons.Rounded.Add,
                        label = "+1m",
                        highlighted = false,
                        accent = accent,
                        onClick = { coordinator.timerEngine.addOneMinute() }
                    )
                }
                NotificationPillAction(
                    modifier = Modifier.weight(0.86f),
                    icon = Icons.Rounded.Close,
                    label = s.stop,
                    highlighted = false,
                    accent = CallRed,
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
            NotificationPillAction(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Navigation,
                label = s.openGoogleMaps,
                highlighted = true,
                accent = accent,
                onClick = {
                    coordinator.launchPackageFromOverlay(item.sourcePackage)
                    coordinator.collapse(force = true)
                }
            )
            if (item.isDemo) {
                NotificationPillAction(
                    modifier = Modifier.weight(0.60f),
                    icon = Icons.Rounded.Close,
                    label = s.close,
                    highlighted = false,
                    accent = CallRed,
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
    powerMode: PowerMode
) {
    val accent = if (item.isUploading) SuperVoocGreen else ZoneAudioAccent
    val pct = (item.progressFraction * 100f).roundToInt()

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
        horizontalPadDp = hPad,
        left = {
            Icon(
                imageVector = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp).offset(y = bobOffsetY)
            )
        },
        right = {
            MiniCircularRingBadge(
                progress = if (item.indeterminate) 0.35f else item.progressFraction,
                color = accent,
                label = if (item.indeterminate) "..." else "$pct%",
                ringSize = 18.dp
            )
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (item.isUploading) s.sendingFrom(item.appName) else s.downloadingFrom(item.appName),
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("$pct%", color = accent, fontSize = 17.sp, style = TextStyle(fontFeatureSettings = TABULAR_NUMS), fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.width(8.dp))
            FrostedCircleIconButton(
                icon = Icons.Rounded.Widgets,
                tint = PastelBlueAccent,
                size = 28.dp,
                iconSize = 14.dp,
                highlighted = true,
                accent = PastelBlueAccent,
                contentDescription = s.openQuickPanelCd
            ) { coordinator.openQuickActions(0) }
        }
        LinearProgressIndicator(
            progress = { item.progressFraction },
            color = accent,
            trackColor = Color.White.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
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
