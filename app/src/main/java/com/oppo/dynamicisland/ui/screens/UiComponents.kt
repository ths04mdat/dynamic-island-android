package com.oppo.dynamicisland.ui.screens

import com.oppo.dynamicisland.ui.theme.tabularTextStyle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.ui.icons.ChalkIcons
import com.oppo.dynamicisland.ui.theme.LocalIslandDisplayFontFamily
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileBentoCard
import com.oppo.dynamicisland.ui.theme.TactileIconBadge
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.blendColor
import com.oppo.dynamicisland.ui.theme.chalkDashedBorder
import com.oppo.dynamicisland.ui.theme.rainbowSpectrum

/**
 * Bottom clearance for all tab LazyColumns so content scrolls smoothly above the Floating Tactile Dock.
 */
val FloatingDockBottomClearance = 104.dp

@Composable
fun SectionLabel(
    text: String,
    zoneColor: Color? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val displayFont = LocalIslandDisplayFontFamily.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (zoneColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(zoneColor)
                )
            }
            Text(
                text = text,
                fontFamily = displayFont,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.25.sp,
                color = if (zoneColor != null) {
                    blendColor(OppoTextPrimary, zoneColor, 0.35f)
                } else {
                    OppoTextPrimary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    zoneAccent: Color = OppoEmerald,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    TactileBentoCard(
        modifier = modifier,
        zoneAccent = zoneAccent,
        cornerRadius = TactileSurfaceTokens.CARD_CORNER_DP.dp,
        elevated = elevated,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        content = content
    )
}

@Composable
fun GroupDivider() {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette) { TactileSurfaceTokens.resolve(palette) }
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 54.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            .height(1.dp)
    ) {
        drawLine(
            color = tokens.chalkDivider,
            start = Offset(0f, 0.5f),
            end = Offset(size.width, 0.5f),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dash
        )
    }
}

internal object ChalkSwitchGeometry {
    const val TRACK_WIDTH_DP = 50f
    const val TRACK_HEIGHT_DP = 28f
    const val THUMB_SIZE_DP = 21f
    const val EDGE_PAD_DP = 3.5f

    fun thumbOffsetDp(checked: Boolean): Float =
        if (checked) TRACK_WIDTH_DP - THUMB_SIZE_DP - EDGE_PAD_DP else EDGE_PAD_DP
}

/**
 * Hand-drawn Chalk Toggle Switch (dashed track when OFF, solid pastel-chalk rail + rimmed thumb when ON).
 * Uses symmetric left/right edge padding (3.5dp) from ChalkSwitchGeometry so ON reaches 100% right flush.
 */
@Composable
fun ChalkSwitch(
    checked: Boolean,
    enabled: Boolean = true,
    accent: Color = OppoEmerald,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, accent) { TactileSurfaceTokens.resolve(palette, accent) }
    val trackBg by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.tileSurface.copy(alpha = 0.5f)
            checked -> blendColor(tokens.tileSurface, accent, if (palette.isDark) 0.28f else 0.22f)
            else -> tokens.tileSurface
        },
        animationSpec = tween(160),
        label = "chalkSwitchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> palette.textSecondary.copy(alpha = 0.45f)
            checked -> accent
            else -> palette.textSecondary
        },
        animationSpec = tween(160),
        label = "chalkSwitchThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = ChalkSwitchGeometry.thumbOffsetDp(checked).dp,
        animationSpec = tween(170),
        label = "chalkSwitchOffset"
    )

    Box(
        modifier = Modifier
            .size(width = ChalkSwitchGeometry.TRACK_WIDTH_DP.dp, height = ChalkSwitchGeometry.TRACK_HEIGHT_DP.dp)
            .clip(CircleShape)
            .background(trackBg)
            .chalkDashedBorder(
                color = if (checked && enabled) accent.copy(alpha = 0.85f) else palette.textSecondary.copy(alpha = 0.42f),
                cornerRadius = 999.dp,
                strokeWidth = 1.25.dp,
                dashOn = if (checked) 999.dp else 2.6.dp,
                dashOff = if (checked) 0.dp else 2.8.dp
            )
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(ChalkSwitchGeometry.THUMB_SIZE_DP.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

/**
 * ToQGer Chalk Railway Track Slider — twin parallel chalk rails, wooden chalk sleepers,
 * rainbow pastel chalk active track, and mini locomotive headlamp thumb (>= 44dp touch height).
 */
@Composable
fun ChalkRailwaySlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color = OppoEmerald,
    rainbowTrack: Boolean = true,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIslandZoneColors.current
    val rainbow = remember(palette) { palette.rainbowSpectrum() }
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestRange by rememberUpdatedState(valueRange)
    val railDash = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 7f), 0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val pct = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                    latestOnChange(latestRange.start + pct * (latestRange.endInclusive - latestRange.start))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = 14.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val pct = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                    latestOnChange(latestRange.start + pct * (latestRange.endInclusive - latestRange.start))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 14.dp.toPx()
            val midY = size.height / 2f
            val railOffset = 3.dp.toPx()
            val startX = pad
            val endX = (size.width - pad).coerceAtLeast(startX + 1f)
            val fillX = startX + (endX - startX) * fraction
            val inactiveCol = palette.textPrimary.copy(alpha = 0.24f)

            // Wooden chalk sleepers along the railway
            val sleeperStep = 11.dp.toPx()
            var sx = startX + 4.dp.toPx()
            while (sx < endX - 2.dp.toPx()) {
                val passed = sx <= fillX
                val sColor = if (passed) {
                    if (rainbowTrack) palette.textPrimary.copy(alpha = 0.55f) else accent.copy(alpha = 0.65f)
                } else {
                    palette.textPrimary.copy(alpha = 0.16f)
                }
                drawLine(
                    color = sColor,
                    start = Offset(sx, midY - 5.5.dp.toPx()),
                    end = Offset(sx - 1.dp.toPx(), midY + 5.5.dp.toPx()),
                    strokeWidth = 1.3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                sx += sleeperStep
            }

            // Inactive twin dashed chalk rails
            drawLine(
                color = inactiveCol,
                start = Offset(startX, midY - railOffset),
                end = Offset(endX, midY - railOffset),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = railDash
            )
            drawLine(
                color = inactiveCol,
                start = Offset(startX, midY + railOffset),
                end = Offset(endX, midY + railOffset),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = railDash
            )

            // Active filled rails (ToQGer rainbow gradient or active zone chalk)
            if (fillX > startX) {
                val activeBrush = if (rainbowTrack) {
                    Brush.horizontalGradient(colors = rainbow, startX = startX, endX = endX)
                } else {
                    Brush.horizontalGradient(colors = listOf(accent, accent), startX = startX, endX = endX)
                }
                drawLine(
                    brush = activeBrush,
                    start = Offset(startX, midY - railOffset),
                    end = Offset(fillX, midY - railOffset),
                    strokeWidth = 2.1.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = activeBrush,
                    start = Offset(startX, midY + railOffset),
                    end = Offset(fillX, midY + railOffset),
                    strokeWidth = 2.1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Mini locomotive headlamp thumb
            val thumbCenter = Offset(fillX, midY)
            drawCircle(color = palette.bg, radius = 8.dp.toPx(), center = thumbCenter)
            drawCircle(
                color = accent,
                radius = 7.5.dp.toPx(),
                center = thumbCenter,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
            drawCircle(color = palette.textPrimary, radius = 2.6.dp.toPx(), center = thumbCenter)
        }
    }
}

@Composable
fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color = OppoEmerald,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalIslandZoneColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = 9.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TactileIconBadge(
            icon = icon,
            tint = if (enabled) iconTint else OppoTextSecondary.copy(alpha = 0.55f),
            size = 36.dp,
            iconSize = 18.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) OppoTextPrimary else OppoTextSecondary.copy(alpha = 0.65f)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = OppoTextSecondary,
                    lineHeight = 14.5.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        ChalkSwitch(
            checked = checked,
            enabled = enabled,
            accent = iconTint,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color = OppoEmerald,
    title: String,
    subtitle: String? = null,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TactileIconBadge(
            icon = icon,
            tint = iconTint,
            size = 36.dp,
            iconSize = 18.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = OppoTextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = OppoTextSecondary,
                    lineHeight = 14.5.sp
                )
            }
        }
        if (!trailingBadge.isNullOrBlank()) {
            val badgeTokens = TactileSurfaceTokens.resolve(palette, iconTint)
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeTokens.zoneBadgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.5.dp)
            ) {
                Text(
                    text = trailingBadge,
                    fontSize = 10.5.sp,
                    color = iconTint,
                    fontWeight = FontWeight.Bold,
                    style = tabularTextStyle(),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = ChalkIcons.ChevronRight,
            contentDescription = null,
            tint = OppoTextSecondary.copy(alpha = 0.8f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun SegmentedPillBar(
    options: List<String>,
    selectedIndex: Int,
    activeColor: Color = OppoEmerald,
    onSelect: (Int) -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = TactileSurfaceTokens.resolve(palette, activeColor)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(tokens.tileSurface)
            .chalkDashedBorder(
                color = tokens.chalkBorder,
                cornerRadius = 999.dp,
                strokeWidth = 1.15.dp,
                dashOn = 2.8.dp,
                dashOff = 3.0.dp
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) activeColor else Color.Transparent,
                animationSpec = tween(200),
                label = "segBg_$index"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) OppoOnPrimary else OppoTextSecondary,
                animationSpec = tween(200),
                label = "segTxt_$index"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable(role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = txtColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun CompactSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color = OppoEmerald,
    onChange: (Float) -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = TactileSurfaceTokens.resolve(palette, accent)
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = OppoTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.zoneBadgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = valueText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    style = tabularTextStyle()
                )
            }
        }
        ChalkRailwaySlider(
            value = value.coerceIn(range.start, range.endInclusive),
            valueRange = range,
            accent = accent,
            rainbowTrack = true,
            onValueChange = onChange
        )
    }
}

@Composable
fun StatusDot(
    active: Boolean,
    activeColor: Color = OppoEmerald
) {
    val dotColor = if (active) activeColor else OppoTextSecondary.copy(alpha = 0.45f)
    Canvas(modifier = Modifier.size(14.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (active) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        dotColor.copy(alpha = 0.55f),
                        dotColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension / 2f
                ),
                radius = size.minDimension / 2f,
                center = center
            )
        }
        drawCircle(
            color = dotColor,
            radius = 3.8.dp.toPx(),
            center = center
        )
    }
}
