package com.oppo.dynamicisland.ui.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.ConnectedEarbudsInfo
import com.oppo.dynamicisland.core.model.LoopMode
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.WeatherCondition
import com.oppo.dynamicisland.core.model.WeatherSnapshot
import com.oppo.dynamicisland.providers.tools.QuickControlsHelper
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Reactive 9-Zone Overlay Tokens (driven by active Color Pack — default Catppuccin Mocha!)
internal val PastelBlueAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z1System
internal val ZoneAudioAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z2Audio
internal val WarmAmber: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z3Bright
internal val TorchGold: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z3Bright
internal val ZoneTimeAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z4Time
internal val ZoneCommsAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z5Comms
internal val SuperVoocGreen: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
internal val PastelMintSoft: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
internal val ZoneStyleAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z7Style
internal val ZoneWeatherAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z8Weather
internal val CallRed: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z9Danger
internal val PrivacyCamGreen: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
internal val PrivacyMicOrange: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z8Weather
internal val OverlayOnAccent: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.onPrimary
internal val AmoledBlack = Color(0xFF000000)

// Silky ease-out-expo fluid curve (Apple / OxygenOS 15 feel, zero awkward bounce!)
internal val FluidSilkEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

internal val ExpandedHorizontalPadding = 18.dp
internal val ExpandedBottomPadding = 14.dp

@Composable
internal fun CutoutSafeSplitRow(
    cameraGapDp: Dp = 38.dp,
    horizontalPadDp: Dp = 14.dp,
    left: @Composable RowScope.() -> Unit,
    right: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadDp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            content = left
        )
        Spacer(modifier = Modifier.width(cameraGapDp))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            content = right
        )
    }
}

/**
 * Static GPU Ambient Glow backdrop used across Media & Expanded Panels.
 * Zero animation loops -> 0% extra battery drain on AMOLED 120Hz!
 */
@Composable
internal fun AmbientPanelBackdrop(
    primaryGlow: Color,
    secondaryGlow: Color,
    intensity: Float = 1.0f,
    baseColor: Color = LocalIslandZoneColors.current.overlayExpandedBg,
    blendTopCutout: Boolean = true
) {
    val scale = intensity.coerceIn(0.25f, 1.50f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = baseColor)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = (0.56f * scale).coerceIn(0.08f, 0.90f)),
                    secondaryGlow.copy(alpha = (0.30f * scale).coerceIn(0.05f, 0.70f)),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.20f, size.height * 0.34f),
                radius = size.width * 0.88f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryGlow.copy(alpha = (0.50f * scale).coerceIn(0.08f, 0.85f)),
                    primaryGlow.copy(alpha = (0.16f * scale).coerceIn(0.04f, 0.50f)),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.84f, size.height * 0.84f),
                radius = size.width * 0.78f
            )
        )
        // Subtle optical Liquid Glass internal sheen near upper horizon (0% extra battery static draw)
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = if (blendTopCutout) 0.0f else 0.07f),
                0.22f to Color.White.copy(alpha = 0.045f),
                0.55f to Color.Transparent,
                1.0f to primaryGlow.copy(alpha = (0.10f * scale).coerceIn(0.02f, 0.18f))
            )
        )
        if (blendTopCutout) {
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to AmoledBlack.copy(alpha = 0.94f),
                    0.14f to AmoledBlack.copy(alpha = 0.52f),
                    0.28f to Color.Transparent
                )
            )
        }
    }
}

/**
 * Glowing privacy indicator dot(s) for active Camera (pastel sage green) and/or Microphone (soft amber).
 * Pure static radial gradient draw -> 0% background CPU/GPU drain!
 */
@Composable
internal fun PrivacyGlowDots(
    cameraActive: Boolean,
    micActive: Boolean,
    dotSize: Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    if (!cameraActive && !micActive) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (cameraActive) {
            GlowingDot(color = PrivacyCamGreen, size = dotSize)
        }
        if (micActive) {
            GlowingDot(color = PrivacyMicOrange, size = dotSize)
        }
    }
}

@Composable
private fun GlowingDot(color: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size * 2.1f)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val haloR = this.size.minDimension / 2f
        val coreR = (size.toPx() / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.65f), color.copy(alpha = 0.18f), Color.Transparent),
                center = center,
                radius = haloR
            ),
            radius = haloR,
            center = center
        )
        drawCircle(color = color, radius = coreR, center = center)
    }
}

@Composable
internal fun EarbudsMiniChip(
    earbuds: ConnectedEarbudsInfo,
    showName: Boolean,
    pairedFallbackLabel: String,
    accentOverride: Color? = null,
    onClick: () -> Unit
) {
    val pct = earbuds.batteryPct
    val tint = when {
        accentOverride != null -> accentOverride
        pct != null && pct <= 20 -> WarmAmber
        else -> ZoneAudioAccent
    }
    val text = when {
        showName && pct != null -> "${earbuds.deviceName.take(10)} • $pct%"
        pct != null -> "$pct%"
        showName -> earbuds.deviceName.take(10)
        else -> pairedFallbackLabel
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.16f))
            .border(0.7.dp, tint.copy(alpha = 0.36f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Headphones,
            contentDescription = earbuds.deviceName,
            tint = tint,
            modifier = Modifier.size(10.5.dp)
        )
        Spacer(modifier = Modifier.width(2.5.dp))
        Text(
            text = text,
            color = tint,
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Synchronized Weather status badge matching Battery & NetSpeed pills in Controls Header (v4.2.0 9-Zone).
 */
@Composable
internal fun WeatherMiniBadge(
    weather: WeatherSnapshot,
    onClick: () -> Unit
) {
    val (icon, tint) = when (weather.condition) {
        WeatherCondition.CLEAR_DAY -> Icons.Rounded.WbSunny to ZoneWeatherAccent
        WeatherCondition.CLEAR_NIGHT -> Icons.Rounded.NightsStay to ZoneTimeAccent
        WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.FilterDrama to ZoneWeatherAccent
        WeatherCondition.CLOUDY -> Icons.Rounded.Cloud to Color(0xFFBAC2DE)
        WeatherCondition.FOG -> Icons.Rounded.Cloud to Color(0xFFA6ADC8)
        WeatherCondition.DRIZZLE -> Icons.Rounded.Grain to ZoneAudioAccent
        WeatherCondition.RAIN -> Icons.Rounded.WaterDrop to ZoneAudioAccent
        WeatherCondition.STORM -> Icons.Rounded.Thunderstorm to WarmAmber
        WeatherCondition.SNOW -> Icons.Rounded.AcUnit to ZoneAudioAccent
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.15f))
            .border(0.7.dp, tint.copy(alpha = 0.34f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = weather.locationLabel,
            tint = tint,
            modifier = Modifier.size(10.5.dp)
        )
        Spacer(modifier = Modifier.width(2.5.dp))
        Text(
            text = "${weather.tempC}°C",
            color = tint,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1
        )
    }
}

@Composable
internal fun MiniCircularRingBadge(
    progress: Float,
    color: Color,
    label: String,
    ringSize: Dp = 24.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                drawArc(
                    color = color.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 2.2.dp.toPx())
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = color,
            fontSize = 11.2.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun FrostedCircleIconButton(
    icon: ImageVector,
    tint: Color,
    size: Dp,
    iconSize: Dp,
    highlighted: Boolean = false,
    accent: Color = PastelBlueAccent,
    fillAlpha: Float = 0.11f,
    borderAlpha: Float = 0.26f,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = if (highlighted) {
                        listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.15f))
                    } else {
                        listOf(Color.White.copy(alpha = fillAlpha + 0.05f), Color.White.copy(alpha = (fillAlpha - 0.03f).coerceAtLeast(0.04f)))
                    }
                )
            )
            .border(
                width = 0.85.dp,
                brush = Brush.verticalGradient(
                    colors = if (highlighted) {
                        listOf(accent.copy(alpha = 0.72f), accent.copy(alpha = 0.24f))
                    } else {
                        listOf(Color.White.copy(alpha = (borderAlpha + 0.10f).coerceAtMost(0.45f)), Color.White.copy(alpha = 0.10f))
                    }
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}

// --- Spotify / YouTube Music Inspired Soft Media Control Buttons ---

/**
 * Soft Spotify/YTM-style Shuffle button: smooth curved crossing strokes + signature glowing active dot below.
 */
@Composable
internal fun SoftSpotifyShuffleButton(
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val iconColor by animateColorAsState(
        targetValue = if (active) accent else Color.White.copy(alpha = 0.68f),
        animationSpec = tween(180),
        label = "shuffleTint"
    )
    Column(
        modifier = Modifier
            .size(width = 36.dp, height = 36.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (active) accent.copy(alpha = 0.16f) else Color.Transparent)
            .then(
                if (active) Modifier.border(0.75.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(13.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(19.dp)) {
            val w = size.width
            val h = size.height
            val sw = 1.85.dp.toPx()
            val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Smooth S-curve top-left -> bottom-right
            val pathA = Path().apply {
                moveTo(w * 0.10f, h * 0.28f)
                cubicTo(w * 0.42f, h * 0.28f, w * 0.50f, h * 0.72f, w * 0.84f, h * 0.72f)
            }
            // Smooth S-curve bottom-left -> top-right
            val pathB = Path().apply {
                moveTo(w * 0.10f, h * 0.72f)
                cubicTo(w * 0.42f, h * 0.72f, w * 0.50f, h * 0.28f, w * 0.84f, h * 0.28f)
            }
            drawPath(pathA, color = iconColor, style = stroke)
            drawPath(pathB, color = iconColor, style = stroke)

            // Soft rounded arrowheads
            val arrowTop = Path().apply {
                moveTo(w * 0.71f, h * 0.15f)
                lineTo(w * 0.87f, h * 0.28f)
                lineTo(w * 0.71f, h * 0.41f)
            }
            val arrowBot = Path().apply {
                moveTo(w * 0.71f, h * 0.59f)
                lineTo(w * 0.87f, h * 0.72f)
                lineTo(w * 0.71f, h * 0.85f)
            }
            drawPath(arrowTop, color = iconColor, style = stroke)
            drawPath(arrowBot, color = iconColor, style = stroke)
        }
        Spacer(modifier = Modifier.height(2.5.dp))
        Box(
            modifier = Modifier
                .size(if (active) 3.5.dp else 0.dp)
                .clip(CircleShape)
                .background(accent)
        )
    }
}

/**
 * Soft Spotify/YTM-style Repeat/Loop button: smooth rounded pill loop + crisp "1" badge for Loop One + active dot.
 */
@Composable
internal fun SoftSpotifyRepeatButton(
    loopMode: LoopMode,
    accent: Color,
    onClick: () -> Unit
) {
    val active = loopMode != LoopMode.OFF
    val iconColor by animateColorAsState(
        targetValue = if (active) accent else Color.White.copy(alpha = 0.68f),
        animationSpec = tween(180),
        label = "repeatTint"
    )
    Column(
        modifier = Modifier
            .size(width = 36.dp, height = 36.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (active) accent.copy(alpha = 0.16f) else Color.Transparent)
            .then(
                if (active) Modifier.border(0.75.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(13.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(19.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sw = 1.85.dp.toPx()
                val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

                // Top arc curving right -> arrow
                val topLoop = Path().apply {
                    moveTo(w * 0.16f, h * 0.50f)
                    cubicTo(w * 0.16f, h * 0.25f, w * 0.26f, h * 0.22f, w * 0.44f, h * 0.22f)
                    lineTo(w * 0.80f, h * 0.22f)
                }
                val topArrow = Path().apply {
                    moveTo(w * 0.68f, h * 0.10f)
                    lineTo(w * 0.83f, h * 0.22f)
                    lineTo(w * 0.68f, h * 0.34f)
                }
                // Bottom arc curving left -> arrow
                val botLoop = Path().apply {
                    moveTo(w * 0.84f, h * 0.50f)
                    cubicTo(w * 0.84f, h * 0.75f, w * 0.74f, h * 0.78f, w * 0.56f, h * 0.78f)
                    lineTo(w * 0.20f, h * 0.78f)
                }
                val botArrow = Path().apply {
                    moveTo(w * 0.32f, h * 0.66f)
                    lineTo(w * 0.17f, h * 0.78f)
                    lineTo(w * 0.32f, h * 0.90f)
                }
                drawPath(topLoop, color = iconColor, style = stroke)
                drawPath(topArrow, color = iconColor, style = stroke)
                drawPath(botLoop, color = iconColor, style = stroke)
                drawPath(botArrow, color = iconColor, style = stroke)
            }
            if (loopMode == LoopMode.ONE) {
                Text(
                    text = "1",
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 8.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(2.5.dp))
        Box(
            modifier = Modifier
                .size(if (active) 3.5.dp else 0.dp)
                .clip(CircleShape)
                .background(accent)
        )
    }
}

/**
 * Soft, borderless floating Prev/Next button (Spotify / YTM tactile style).
 */
@Composable
internal fun SoftMediaTransportButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.05f))
                )
            )
            .border(
                width = 0.75.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f))
                ),
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.96f),
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Lush Play/Pause button that softly morphs corner radius between Circle (Paused) & Soft Squircle (Playing)
 * with a subtle album-synced luminous halo ring.
 */
@Composable
internal fun SoftMorphPlayPauseButton(
    isPlaying: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    val cornerDp by animateDpAsState(
        targetValue = if (isPlaying) 18.dp else 25.dp,
        animationSpec = tween(240, easing = FluidSilkEasing),
        label = "playCorner"
    )
    val shape = RoundedCornerShape(cornerDp)
    val outerShape = RoundedCornerShape(cornerDp + 3.dp)
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(outerShape)
            .background(accent.copy(alpha = if (isPlaying) 0.16f else 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            accent.copy(alpha = 0.36f).compositeOverSafe(Color.White.copy(alpha = 0.92f))
                        )
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.92f), accent.copy(alpha = 0.42f))
                    ),
                    shape = shape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = contentDescription,
                tint = Color(0xFF0A1018),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

private fun Color.compositeOverSafe(bg: Color): Color {
    val a = this.alpha
    val inv = 1f - a
    return Color(
        red = (this.red * a + bg.red * inv).coerceIn(0f, 1f),
        green = (this.green * a + bg.green * inv).coerceIn(0f, 1f),
        blue = (this.blue * a + bg.blue * inv).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Composable
internal fun SoftMediaUtilityIcon(
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (active) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f),
        animationSpec = tween(180),
        label = "utilBg"
    )
    val tint by animateColorAsState(
        targetValue = if (active) accent else Color.White.copy(alpha = 0.78f),
        animationSpec = tween(180),
        label = "utilTint"
    )
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bg.copy(alpha = (bg.alpha + 0.06f).coerceAtMost(0.40f)),
                        bg
                    )
                )
            )
            .border(
                width = 0.75.dp,
                brush = Brush.verticalGradient(
                    colors = if (active) {
                        listOf(accent.copy(alpha = 0.68f), accent.copy(alpha = 0.22f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.08f))
                    }
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(14.dp))
    }
}

@Composable
internal fun SlimDraggableBar(
    fraction: Float,
    activeColor: Color,
    modifier: Modifier = Modifier,
    trackAlpha: Float = 0.24f,
    trackHeightDp: Dp = 7.dp,
    thumbRadiusDp: Dp = 7.5.dp,
    enabled: Boolean = true,
    onDragStateChange: ((Boolean) -> Unit)? = null,
    onFractionChange: (Float) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    val latestOnChange by rememberUpdatedState(onFractionChange)
    val latestOnDragState by rememberUpdatedState(onDragStateChange)
    val clamped = fraction.coerceIn(0f, 1f)
    val animatedThumbR by animateDpAsState(
        targetValue = if (isDragging) thumbRadiusDp + 1.2.dp else thumbRadiusDp,
        animationSpec = tween(durationMillis = 110),
        label = "sliderThumbR"
    )

    Box(
        modifier = modifier
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .then(
                if (enabled) {
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                latestOnChange((offset.x / widthPx).coerceIn(0f, 1f))
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { startOffset ->
                                    isDragging = true
                                    latestOnDragState?.invoke(true)
                                    latestOnChange((startOffset.x / widthPx).coerceIn(0f, 1f))
                                },
                                onDragEnd = {
                                    isDragging = false
                                    latestOnDragState?.invoke(false)
                                },
                                onDragCancel = {
                                    isDragging = false
                                    latestOnDragState?.invoke(false)
                                }
                            ) { change, _ ->
                                change.consume()
                                latestOnChange((change.position.x / widthPx).coerceIn(0f, 1f))
                            }
                        }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val trackH = trackHeightDp.toPx()
            val thumbR = animatedThumbR.toPx()
            val padX = thumbRadiusDp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val thumbX = padX + usableW * clamped

            // Inactive frosted trough track (thicker, pill-shaped like Companion App sliders)
            drawLine(
                color = Color.White.copy(alpha = trackAlpha),
                start = Offset(padX, cy),
                end = Offset(size.width - padX, cy),
                strokeWidth = trackH,
                cap = StrokeCap.Round
            )
            // Subtle inner specular highlight along top of track
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(padX, cy - trackH * 0.24f),
                end = Offset(size.width - padX, cy - trackH * 0.24f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (clamped > 0.005f) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(activeColor.copy(alpha = 0.80f), activeColor),
                        startX = padX,
                        endX = thumbX.coerceAtLeast(padX + 1f)
                    ),
                    start = Offset(padX, cy),
                    end = Offset(thumbX, cy),
                    strokeWidth = trackH,
                    cap = StrokeCap.Round
                )
            }
            if (enabled) {
                drawCircle(
                    color = activeColor.copy(alpha = if (isDragging) 0.44f else 0.28f),
                    radius = thumbR * 1.46f,
                    center = Offset(thumbX, cy)
                )
            }
            drawCircle(
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.55f),
                radius = thumbR,
                center = Offset(thumbX, cy)
            )
            if (enabled) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.55f),
                    radius = thumbR,
                    center = Offset(thumbX, cy),
                    style = Stroke(width = 1.3.dp.toPx())
                )
            }
        }
    }
}

/**
 * Live zero-idle-drain system Media Volume observer — active ONLY while an Expanded Island panel
 * containing a volume bar is open on screen. Updates instantly when hardware Volume Up/Down keys,
 * mute switches, Bluetooth earbuds, or ColorOS Control Center adjust system media volume.
 */
@Composable
internal fun ObserveSystemVolumeLive(
    controls: QuickControlsHelper,
    isDragging: Boolean,
    onVolumeChanged: (Float) -> Unit
) {
    val context = LocalContext.current
    val latestIsDragging by rememberUpdatedState(isDragging)
    val latestOnChanged by rememberUpdatedState(onVolumeChanged)

    DisposableEffect(context, controls) {
        val appCtx = context.applicationContext ?: context
        val mainHandler = Handler(Looper.getMainLooper())

        fun syncNow() {
            if (!latestIsDragging) {
                latestOnChanged(controls.getMediaVolumeFraction())
            }
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val action = intent?.action ?: return
                if (action == "android.media.VOLUME_CHANGED_ACTION") {
                    val streamType = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1)
                    if (streamType == -1 || streamType == AudioManager.STREAM_MUSIC) {
                        syncNow()
                    }
                } else {
                    syncNow()
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction("android.media.STREAM_MUTE_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        try {
            ContextCompat.registerReceiver(appCtx, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Exception) {
        }

        val settingsObserver = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                syncNow()
            }
        }
        try {
            appCtx.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                settingsObserver
            )
        } catch (_: Exception) {
        }

        // Sync fresh value immediately upon panel expansion
        syncNow()

        onDispose {
            try {
                appCtx.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
            try {
                appCtx.contentResolver.unregisterContentObserver(settingsObserver)
            } catch (_: Exception) {
            }
        }
    }
}

/**
 * Live zero-idle-drain system Screen Brightness & Auto-Brightness observer — active ONLY while
 * Expanded Quick Controls is open on screen. Updates instantly when ColorOS Control Center
 * brightness slider or adaptive brightness changes system values.
 */
@Composable
internal fun ObserveSystemBrightnessLive(
    controls: QuickControlsHelper,
    isDragging: Boolean,
    onBrightnessChanged: (fraction: Float, isAuto: Boolean, canWrite: Boolean) -> Unit
) {
    val context = LocalContext.current
    val latestIsDragging by rememberUpdatedState(isDragging)
    val latestOnChanged by rememberUpdatedState(onBrightnessChanged)

    DisposableEffect(context, controls) {
        val appCtx = context.applicationContext ?: context
        val mainHandler = Handler(Looper.getMainLooper())

        fun syncNow() {
            if (!latestIsDragging) {
                latestOnChanged(
                    controls.getBrightnessFraction(),
                    controls.isAutoBrightnessEnabled(),
                    controls.canWriteBrightness()
                )
            }
        }

        val observer = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                syncNow()
            }
        }

        val uris = listOfNotNull(
            Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),
            Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),
            Settings.System.getUriFor("screen_auto_brightness_adj"),
            Settings.System.getUriFor("screen_brightness_float")
        )
        uris.forEach { uri ->
            try {
                appCtx.contentResolver.registerContentObserver(uri, false, observer)
            } catch (_: Exception) {
            }
        }

        syncNow()

        onDispose {
            try {
                appCtx.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
            }
        }
    }
}

@Composable
internal fun BatteryFriendlyVisualizerBars(
    active: Boolean,
    powerMode: PowerMode,
    color: Color,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(active, powerMode) {
        if (!active) return@LaunchedEffect
        val stepDelayMs = when (powerMode) {
            PowerMode.ECO -> 180L
            PowerMode.BALANCED -> 95L
            PowerMode.SMOOTH -> 55L
        }
        val stepRadians = when (powerMode) {
            PowerMode.ECO -> 0.85f
            PowerMode.BALANCED -> 0.55f
            PowerMode.SMOOTH -> 0.36f
        }
        while (true) {
            delay(stepDelayMs)
            phase += stepRadians
            if (phase > 62.83f) phase -= 62.83f
        }
    }

    Canvas(modifier = modifier) {
        val levels = if (active) {
            listOf(
                0.28f + 0.68f * ((sin(phase.toDouble()).toFloat() + 1f) * 0.5f),
                0.22f + 0.76f * ((sin((phase * 1.35f + 1.4f).toDouble()).toFloat() + 1f) * 0.5f),
                0.30f + 0.65f * ((sin((phase * 0.9f + 2.8f).toDouble()).toFloat() + 1f) * 0.5f),
                0.24f + 0.70f * ((sin((phase * 1.2f + 4.1f).toDouble()).toFloat() + 1f) * 0.5f)
            )
        } else {
            listOf(0.26f, 0.42f, 0.32f, 0.26f)
        }

        val barWidth = size.width / (levels.size * 1.95f)
        val gap = (size.width - barWidth * levels.size) / (levels.size - 1).coerceAtLeast(1)
        levels.forEachIndexed { index, frac ->
            val barH = (size.height * frac).coerceAtLeast(3f)
            val left = index * (barWidth + gap)
            val top = (size.height - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
internal fun NotificationPillAction(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(35.dp)
            .clip(RoundedCornerShape(17.5.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (highlighted) {
                        listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.19f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.08f))
                    }
                )
            )
            .border(
                width = 0.85.dp,
                brush = Brush.verticalGradient(
                    colors = if (highlighted) {
                        listOf(accent.copy(alpha = 0.68f), accent.copy(alpha = 0.24f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.10f))
                    }
                ),
                shape = RoundedCornerShape(17.5.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.5.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.2.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun FrostedQuickTile(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    highlightAccent: Color = PastelBlueAccent,
    circleSize: Dp = 40.dp,
    iconSize: Dp = 19.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = if (highlighted) {
                            listOf(highlightAccent.copy(alpha = 0.34f), highlightAccent.copy(alpha = 0.18f))
                        } else {
                            listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.07f))
                        }
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(
                        colors = if (highlighted) {
                            listOf(highlightAccent.copy(alpha = 0.78f), highlightAccent.copy(alpha = 0.28f))
                        } else {
                            listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.10f))
                        }
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (highlighted) highlightAccent else Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(iconSize)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = if (highlighted) highlightAccent else Color.White.copy(alpha = 0.86f),
            fontSize = 9.5.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun drawableToOverlayBmp(drawable: Drawable, sizePx: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

internal fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return "%02d:%02d".format(mins, secs)
}

internal fun formatClockTime(ms: Long): String {
    return try {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))
    } catch (_: Exception) {
        ""
    }
}

internal fun formatIsoWeekBadge(language: AppLanguage, weekOffset: Int = 0): String {
    return try {
        val week = LocalDate.now().plusWeeks(weekOffset.toLong()).get(WeekFields.ISO.weekOfWeekBasedYear())
        when (language) {
            AppLanguage.VI -> "T$week"
            AppLanguage.DE -> "KW$week"
            AppLanguage.EN_US -> "W$week"
        }
    } catch (_: Exception) {
        ""
    }
}

internal fun formatAgendaDateHeader(language: AppLanguage): String {
    return try {
        val (locale, pattern) = when (language) {
            AppLanguage.VI -> Locale("vi", "VN") to "EEEE, dd/MM"
            AppLanguage.DE -> Locale.GERMANY to "EEE, dd.MM."
            AppLanguage.EN_US -> Locale.US to "EEE, MMM d"
        }
        SimpleDateFormat(pattern, locale).format(Date()).replaceFirstChar { it.uppercase(locale) }
    } catch (_: Exception) {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

internal fun formatWeekDayRowHeader(dayStartMs: Long, language: AppLanguage): String {
    return try {
        val (locale, pattern) = when (language) {
            AppLanguage.VI -> Locale("vi", "VN") to "EEEE • dd/MM"
            AppLanguage.DE -> Locale.GERMANY to "EEEE • dd.MM."
            AppLanguage.EN_US -> Locale.US to "EEE • MMM d"
        }
        SimpleDateFormat(pattern, locale).format(Date(dayStartMs)).replaceFirstChar { it.uppercase(locale) }
    } catch (_: Exception) {
        SimpleDateFormat("MM-dd", Locale.US).format(Date(dayStartMs))
    }
}

internal fun pastelizeEventColor(rawColor: Int, fallback: Color = Color(0xFFB4BEFE)): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(rawColor, hsv)
    if (hsv[1] < 0.12f) return fallback
    hsv[1] = hsv[1].coerceIn(0.28f, 0.48f)
    hsv[2] = hsv[2].coerceIn(0.86f, 0.96f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

internal fun formatRelativeNotificationTime(
    timestampMs: Long,
    nowMs: Long,
    language: AppLanguage
): String {
    val diffSec = ((nowMs - timestampMs) / 1000L).coerceAtLeast(0L)
    if (diffSec < 60L) {
        return when (language) {
            AppLanguage.VI -> "Vừa xong"
            AppLanguage.DE -> "Jetzt"
            AppLanguage.EN_US -> "Now"
        }
    }
    val diffMin = diffSec / 60L
    if (diffMin < 60L) {
        return when (language) {
            AppLanguage.VI -> "${diffMin}p"
            AppLanguage.DE -> "$diffMin Min."
            AppLanguage.EN_US -> "${diffMin}m"
        }
    }
    val diffHours = diffMin / 60L
    return when (language) {
        AppLanguage.VI -> "${diffHours}g"
        AppLanguage.DE -> "$diffHours Std."
        AppLanguage.EN_US -> "${diffHours}h"
    }
}

/**
 * Minimal-rounded pastel icon container shared across all non-Media Dynamic Island panels (v5.1.0).
 */
@Composable
internal fun PastelIconBadge(
    icon: ImageVector,
    accent: Color,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 20.dp,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(accent.copy(alpha = 0.18f))
            .border(0.75.dp, accent.copy(alpha = 0.36f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Tone-matched Quick Controls shortcut that harmonizes with the host panel's pastel accent
 * instead of clashing with a hardcoded blue tint.
 */
@Composable
internal fun ToneMatchedControlsButton(
    accent: Color,
    contentDescription: String,
    size: Dp = 28.dp,
    onClick: () -> Unit
) {
    FrostedCircleIconButton(
        icon = Icons.Rounded.Widgets,
        tint = accent,
        size = size,
        iconSize = (size.value * 0.5f).dp,
        highlighted = true,
        accent = accent,
        contentDescription = contentDescription,
        onClick = onClick
    )
}

/**
 * Material 3 Expressive scalloped circular charging ring drawn statically on Canvas (0% idle drain).
 */
@Composable
internal fun ScallopedChargingRing(
    progress: Float,
    accent: Color,
    size: Dp = 48.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 3.2.dp.toPx()
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = (this.size.minDimension / 2f) - strokeW * 1.15f
            val amp = baseR * 0.068f
            val lobes = 10
            val totalSteps = 120

            fun buildPath(endFraction: Float): Path {
                val p = Path()
                val steps = (totalSteps * endFraction.coerceIn(0f, 1f)).toInt().coerceAtLeast(1)
                for (i in 0..steps) {
                    val frac = i.toFloat() / totalSteps.toFloat()
                    val theta = -PI / 2.0 + 2.0 * PI * frac
                    val r = baseR + amp * sin(lobes * theta).toFloat()
                    val x = cx + r * cos(theta).toFloat()
                    val y = cy + r * sin(theta).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                if (endFraction >= 0.999f) p.close()
                return p
            }

            drawPath(
                path = buildPath(1f),
                color = accent.copy(alpha = 0.22f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            if (clamped > 0.01f) {
                drawPath(
                    path = buildPath(clamped),
                    color = accent,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size((size.value * 0.42f).dp)
        )
    }
}

/**
 * Clean, smooth flat horizontal progress pill bar (non-wavy per user preference).
 */
@Composable
internal fun SmoothCapsuleProgressBar(
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    indeterminate: Boolean = false
) {
    val fillFraction = if (indeterminate) 0.36f else progress.coerceIn(0.03f, 1f)
    val barShape = RoundedCornerShape(99.dp)
    Box(
        modifier = modifier
            .height(6.5.dp)
            .clip(barShape)
            .background(Color.White.copy(alpha = 0.14f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fillFraction)
                .height(6.5.dp)
                .clip(barShape)
                .background(accent)
        )
    }
}

/**
 * Streamlined pastel pill action button for Expanded Island panels (Notification, Call, Timer, Maps, Wallet).
 */
@Composable
internal fun ExpressivePillButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(19.dp)
    val bgColor = if (filled) accent else accent.copy(alpha = 0.18f)
    val fgColor = if (filled) OverlayOnAccent else Color.White.copy(alpha = 0.94f)
    val iconTint = if (filled) OverlayOnAccent else accent
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(bgColor)
            .then(
                if (!filled) {
                    Modifier.border(0.8.dp, accent.copy(alpha = 0.34f), shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = fgColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
