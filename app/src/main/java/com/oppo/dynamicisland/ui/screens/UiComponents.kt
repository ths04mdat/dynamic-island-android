package com.oppo.dynamicisland.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.ui.theme.LiquidGlassCard
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.blendColor
import com.oppo.dynamicisland.ui.theme.liquidGlassBorderBrush
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill

/**
 * Bottom clearance for all tab LazyColumns so content scrolls smoothly above the Floating Liquid Glass Dock.
 */
val FloatingDockBottomClearance = 104.dp

@Composable
fun SectionLabel(
    text: String,
    zoneColor: Color? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (zoneColor != null) {
                Box(
                    modifier = Modifier
                        .size(width = 7.dp, height = 7.dp)
                        .clip(CircleShape)
                        .background(zoneColor)
                )
            }
            Text(
                text = text.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = if (zoneColor != null) {
                    blendColor(OppoTextSecondary, zoneColor, 0.35f)
                } else {
                    OppoTextSecondary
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
    LiquidGlassCard(
        modifier = modifier,
        zoneAccent = zoneAccent,
        cornerRadius = 22.dp,
        elevated = elevated,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        content = content
    )
}

@Composable
fun GroupDivider() {
    val palette = LocalIslandZoneColors.current
    HorizontalDivider(
        color = if (palette.isDark) {
            Color.White.copy(alpha = 0.08f)
        } else {
            palette.surfaceVariant.copy(alpha = 0.72f)
        },
        thickness = 0.75.dp,
        modifier = Modifier.padding(start = 46.dp)
    )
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
        LiquidGlassIconBadge(
            icon = icon,
            tint = if (enabled) iconTint else OppoTextSecondary.copy(alpha = 0.55f),
            size = 34.dp,
            iconSize = 18.dp,
            cornerRadius = 11.dp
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
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OppoOnPrimary,
                checkedTrackColor = iconTint,
                checkedBorderColor = iconTint.copy(alpha = 0.75f),
                uncheckedThumbColor = OppoTextSecondary,
                uncheckedTrackColor = if (palette.isDark) {
                    palette.bg.copy(alpha = 0.65f)
                } else {
                    palette.surfaceVariant.copy(alpha = 0.85f)
                },
                uncheckedBorderColor = OppoSurfaceVariant
            )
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
        LiquidGlassIconBadge(
            icon = icon,
            tint = iconTint,
            size = 34.dp,
            iconSize = 18.dp,
            cornerRadius = 11.dp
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
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconTint.copy(alpha = if (palette.isDark) 0.16f else 0.12f))
                    .border(0.75.dp, iconTint.copy(alpha = if (palette.isDark) 0.34f else 0.25f), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 3.5.dp)
            ) {
                Text(
                    text = trailingBadge,
                    fontSize = 10.5.sp,
                    color = iconTint,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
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
    val outerShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(
                if (palette.isDark) {
                    palette.bg.copy(alpha = 0.58f)
                } else {
                    palette.surfaceVariant.copy(alpha = 0.55f)
                }
            )
            .border(0.85.dp, liquidGlassBorderBrush(palette, activeColor), outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) activeColor else Color.Transparent,
                animationSpec = tween(180),
                label = "segBg_$index"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) OppoOnPrimary else OppoTextSecondary,
                animationSpec = tween(180),
                label = "segTxt_$index"
            )
            val pillShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(pillShape)
                    .background(bgColor)
                    .then(
                        if (selected) {
                            Modifier.border(
                                width = 0.75.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
                                ),
                                shape = pillShape
                            )
                        } else {
                            Modifier
                        }
                    )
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
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = if (palette.isDark) 0.16f else 0.12f))
                    .border(0.7.dp, accent.copy(alpha = if (palette.isDark) 0.36f else 0.28f), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
            ) {
                Text(
                    text = valueText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = liquidGlassTileFill(palette, accent, selected = false)
            ),
            modifier = Modifier.height(34.dp)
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
