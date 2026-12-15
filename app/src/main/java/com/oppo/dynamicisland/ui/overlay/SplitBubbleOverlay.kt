package com.oppo.dynamicisland.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import kotlinx.coroutines.delay

@Composable
internal fun SplitBubbleAssembly(
    secondary: IslandItem,
    bubbleSize: Dp,
    bubbleGap: Dp,
    splitFraction: Float,
    onLeft: Boolean,
    adaptiveGlow: Boolean,
    isScreenOn: Boolean,
    powerMode: PowerMode,
    onClick: () -> Unit
) {
    val clamped = splitFraction.coerceIn(0f, 1f)
    val activeGap = bubbleGap * clamped
    val activeBubbleSize = bubbleSize * clamped

    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onLeft) {
            SecondarySplitBubble(secondary, activeBubbleSize, clamped, adaptiveGlow, isScreenOn, powerMode, onClick)
            MetaballBridgeSpacer(activeGap, bubbleSize, splitFraction)
        } else {
            MetaballBridgeSpacer(activeGap, bubbleSize, splitFraction)
            SecondarySplitBubble(secondary, activeBubbleSize, clamped, adaptiveGlow, isScreenOn, powerMode, onClick)
        }
    }
}

@Composable
private fun MetaballBridgeSpacer(activeGap: Dp, height: Dp, splitFraction: Float) {
    Box(modifier = Modifier.width(activeGap).height(height)) {
        val bridgeStrength = ((0.82f - splitFraction) / 0.82f).coerceIn(0f, 1f)
        if (bridgeStrength > 0.02f && activeGap > 0.5.dp) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val neckHalfH = (size.height * 0.40f) * bridgeStrength
                val edgeHalfH = size.height * 0.47f
                val path = Path().apply {
                    moveTo(-4f, midY - edgeHalfH)
                    quadraticTo(size.width / 2f, midY - neckHalfH, size.width + 4f, midY - edgeHalfH)
                    lineTo(size.width + 4f, midY + edgeHalfH)
                    quadraticTo(size.width / 2f, midY + neckHalfH, -4f, midY + edgeHalfH)
                    close()
                }
                drawPath(path = path, color = AmoledBlack)
            }
        }
    }
}

@Composable
private fun SecondarySplitBubble(
    item: IslandItem,
    size: Dp,
    alpha: Float,
    adaptiveGlow: Boolean,
    isScreenOn: Boolean,
    powerMode: PowerMode,
    onClick: () -> Unit
) {
    val accent = when (item) {
        is TimerIslandItem -> if (item.kind == TimerKind.POMODORO_BREAK) SuperVoocGreen else ZoneTimeAccent
        is DownloadProgressIslandItem -> if (item.isUploading) SuperVoocGreen else ZoneAudioAccent
        is CallIslandItem, is NavigationIslandItem -> SuperVoocGreen
        else -> Color(item.accentColor)
    }
    Box(
        modifier = Modifier
            .size(size)
            .alpha(alpha)
            .clip(CircleShape)
            .background(AmoledBlack)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (adaptiveGlow) {
                        listOf(Color.White.copy(alpha = 0.32f), accent.copy(alpha = 0.78f), accent.copy(alpha = 0.28f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.26f), PastelBlueAccent.copy(alpha = 0.44f), PastelBlueAccent.copy(alpha = 0.16f))
                    }
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val ringProgress: Float? = when (item) {
            is TimerIslandItem -> if (item.kind != TimerKind.STOPWATCH && item.kind != TimerKind.RECORDER && item.totalDurationMs > 0L) {
                (item.remainingOrElapsedMs.toFloat() / item.totalDurationMs.toFloat()).coerceIn(0f, 1f)
            } else null
            is DownloadProgressIslandItem -> item.progressFraction
            else -> null
        }

        if (ringProgress != null) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawArc(
                    color = accent.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * ringProgress,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        val iconSize = (size * 0.44f).coerceIn(11.dp, 22.dp)
        when (item) {
            is MediaIslandItem -> {
                // Smooth vinyl-record rotation on GPU render layer — pauses instantly when paused or screen off!
                var vinylAngle by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(item.isPlaying, isScreenOn, powerMode) {
                    if (!item.isPlaying || !isScreenOn) return@LaunchedEffect
                    val (stepMs, stepDeg) = when (powerMode) {
                        PowerMode.ECO -> 80L to 2.15f
                        PowerMode.BALANCED -> 48L to 1.35f
                        PowerMode.SMOOTH -> 32L to 0.95f
                    }
                    while (true) {
                        delay(stepMs)
                        vinylAngle = (vinylAngle + stepDeg) % 360f
                    }
                }
                val coverBmp = item.albumArt ?: item.appIcon
                val isGrayscaleAppFallback = item.albumArt == null && item.appIcon != null
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .graphicsLayer { rotationZ = vinylAngle }
                        .clip(CircleShape)
                        .background(
                            when {
                                coverBmp == null -> accent.copy(alpha = 0.20f)
                                isGrayscaleAppFallback -> Color.White.copy(alpha = 0.08f)
                                else -> Color.Transparent
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverBmp != null) {
                        Image(
                            bitmap = coverBmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = if (isGrayscaleAppFallback) MediaFallbackGrayscaleFilter else null,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (isGrayscaleAppFallback) 0.85f else 1f)
                        )
                        // Subtle vinyl spindle center dot on album art so the smooth spin reads clearly
                        if (item.albumArt != null) {
                            Box(
                                modifier = Modifier
                                    .size((size * 0.16f).coerceIn(4.dp, 7.dp))
                                    .clip(CircleShape)
                                    .background(AmoledBlack.copy(alpha = 0.82f))
                                    .border(0.7.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                            )
                        }
                    } else {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(iconSize))
                    }
                }
            }
            is CallIslandItem -> {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = SuperVoocGreen, modifier = Modifier.size(iconSize))
            }
            is TimerIslandItem -> {
                val icon = when (item.kind) {
                    TimerKind.COUNTDOWN -> Icons.Rounded.HourglassTop
                    TimerKind.STOPWATCH -> Icons.Rounded.Timer
                    TimerKind.RECORDER -> Icons.Rounded.Mic
                    TimerKind.POMODORO_FOCUS -> Icons.Rounded.SelfImprovement
                    TimerKind.POMODORO_BREAK -> Icons.Rounded.LocalCafe
                }
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(iconSize))
            }
            is NavigationIslandItem -> {
                Icon(navDirectionIcon(item.direction), contentDescription = null, tint = accent, modifier = Modifier.size(iconSize))
            }
            is DownloadProgressIslandItem -> {
                Icon(
                    imageVector = if (item.isUploading) Icons.Rounded.CloudUpload else Icons.Rounded.Downloading,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(iconSize)
                )
            }
            is VnLiveActivityIslandItem -> {
                Icon(
                    imageVector = vnServiceIcon(item.serviceKind),
                    contentDescription = null,
                    tint = Color(item.accentColor),
                    modifier = Modifier.size(iconSize)
                )
            }
            else -> {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(iconSize))
            }
        }
    }
}
