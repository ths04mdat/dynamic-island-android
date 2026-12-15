package com.oppo.dynamicisland.ui.theme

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Canonical 9-Zone Semantic Color Taxonomy (Z1..Z9).
 * Maps every functional domain of Dynamic Island Suite to its exact palette slot & icon.
 */
@Immutable
enum class SemanticZone(
    val index: Int,
    val code: String,
    val icon: ImageVector
) {
    Z1_SYSTEM(0, "Z1", Icons.Rounded.Tune),
    Z2_AUDIO(1, "Z2", Icons.Rounded.GraphicEq),
    Z3_BRIGHT(2, "Z3", Icons.Rounded.BrightnessHigh),
    Z4_TIME(3, "Z4", Icons.Rounded.Schedule),
    Z5_COMMS(4, "Z5", Icons.Rounded.MarkChatUnread),
    Z6_ENERGY(5, "Z6", Icons.Rounded.Bolt),
    Z7_STYLE(6, "Z7", Icons.Rounded.AutoAwesome),
    Z8_WEATHER(7, "Z8", Icons.Rounded.WbSunny),
    Z9_DANGER(8, "Z9", Icons.Rounded.Shield);

    fun color(palette: IslandZonePalette): Color = when (this) {
        Z1_SYSTEM -> palette.z1System
        Z2_AUDIO -> palette.z2Audio
        Z3_BRIGHT -> palette.z3Bright
        Z4_TIME -> palette.z4Time
        Z5_COMMS -> palette.z5Comms
        Z6_ENERGY -> palette.z6Energy
        Z7_STYLE -> palette.z7Style
        Z8_WEATHER -> palette.z8Weather
        Z9_DANGER -> palette.z9Danger
    }
}

fun IslandZonePalette.colorFor(zone: SemanticZone): Color = zone.color(this)

fun IslandZonePalette.allNineZoneColors(): List<Color> = listOf(
    z1System, z2Audio, z3Bright, z4Time, z5Comms, z6Energy, z7Style, z8Weather, z9Danger
)

/**
 * Optical Liquid Glass surface helpers derived strictly from the active IslandZonePalette
 * (preserves WCAG AA >= 4.5:1 text legibility across all 6 Color Packs in both Dark & Light modes).
 */
@Composable
fun liquidGlassCardFillBrush(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    zoneAccent: Color = palette.z1System,
    elevated: Boolean = false
): Brush {
    return if (palette.isDark) {
        val topTint = blendColor(
            base = palette.surface,
            overlay = if (elevated) zoneAccent else Color.White,
            ratio = if (elevated) 0.11f else 0.045f
        )
        val bottomTint = blendColor(
            base = palette.surface,
            overlay = palette.bg,
            ratio = 0.24f
        )
        Brush.verticalGradient(
            colors = listOf(
                topTint.copy(alpha = if (elevated) 0.88f else 0.82f),
                bottomTint.copy(alpha = if (elevated) 0.78f else 0.72f)
            )
        )
    } else {
        val topTint = blendColor(
            base = Color.White,
            overlay = zoneAccent,
            ratio = if (elevated) 0.06f else 0.02f
        )
        Brush.verticalGradient(
            colors = listOf(
                topTint.copy(alpha = 0.94f),
                palette.surface.copy(alpha = 0.84f)
            )
        )
    }
}

@Composable
fun liquidGlassBorderBrush(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    zoneAccent: Color = palette.z1System,
    focused: Boolean = false
): Brush {
    return if (palette.isDark) {
        val topLeft = if (focused) {
            zoneAccent.copy(alpha = 0.62f)
        } else {
            blendColor(Color.White, zoneAccent, 0.35f).copy(alpha = 0.26f)
        }
        val mid = Color.White.copy(alpha = if (focused) 0.14f else 0.07f)
        val bottomRight = zoneAccent.copy(alpha = if (focused) 0.28f else 0.12f)
        Brush.linearGradient(colors = listOf(topLeft, mid, bottomRight))
    } else {
        val topLeft = if (focused) {
            zoneAccent.copy(alpha = 0.52f)
        } else {
            Color.White.copy(alpha = 0.95f)
        }
        val mid = palette.surfaceVariant.copy(alpha = if (focused) 0.55f else 0.70f)
        val bottomRight = zoneAccent.copy(alpha = if (focused) 0.32f else 0.16f)
        Brush.linearGradient(colors = listOf(topLeft, mid, bottomRight))
    }
}

@Composable
fun liquidGlassTileFill(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    accent: Color = palette.z1System,
    selected: Boolean = false
): Color {
    return if (palette.isDark) {
        if (selected) {
            blendColor(palette.surface, accent, 0.22f).copy(alpha = 0.88f)
        } else {
            blendColor(palette.surfaceVariant, palette.bg, 0.32f).copy(alpha = 0.72f)
        }
    } else {
        if (selected) {
            blendColor(Color.White, accent, 0.14f).copy(alpha = 0.96f)
        } else {
            palette.surfaceVariant.copy(alpha = 0.58f)
        }
    }
}

fun blendColor(base: Color, overlay: Color, ratio: Float): Color {
    val t = ratio.coerceIn(0f, 1f)
    val inv = 1f - t
    return Color(
        red = (base.red * inv + overlay.red * t).coerceIn(0f, 1f),
        green = (base.green * inv + overlay.green * t).coerceIn(0f, 1f),
        blue = (base.blue * inv + overlay.blue * t).coerceIn(0f, 1f),
        alpha = 1f
    )
}

/**
 * Static GPU Atmospheric Liquid Glass Backdrop (0 animation loops -> 0% battery overhead at 120Hz).
 * Anchored in deep dark mode + Blue Pastel crown glow (echoing the Dynamic Island cutout)
 * with a subtle secondary semantic aura that responds smoothly when switching tabs.
 */
@Composable
fun LiquidGlassBackdrop(
    primaryGlow: Color,
    secondaryGlow: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalIslandZoneColors.current
    val animPrimary by animateColorAsState(
        targetValue = primaryGlow,
        animationSpec = tween(420),
        label = "glassBackdropPrimary"
    )
    val animSecondary by animateColorAsState(
        targetValue = secondaryGlow,
        animationSpec = tween(420),
        label = "glassBackdropSecondary"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = palette.bg)

        val topAlpha = if (palette.isDark) 0.17f else 0.11f
        val midAlpha = if (palette.isDark) 0.08f else 0.05f
        val botAlpha = if (palette.isDark) 0.12f else 0.08f

        // Top-center Blue Pastel / Tab crown aura pooling beneath the Dynamic Island notch
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    animPrimary.copy(alpha = topAlpha),
                    animSecondary.copy(alpha = midAlpha),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.50f, size.height * 0.04f),
                radius = size.width * 0.92f
            )
        )

        // Opposite lower-right soft atmospheric mist behind floating glass dock
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    animSecondary.copy(alpha = botAlpha),
                    animPrimary.copy(alpha = midAlpha * 0.55f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.88f, size.height * 0.88f),
                radius = size.width * 0.85f
            )
        )

        // Subtle left-mid cool pastel refraction wash
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.z2Audio.copy(alpha = if (palette.isDark) 0.06f else 0.04f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.08f, size.height * 0.52f),
                radius = size.width * 0.65f
            )
        )
    }
}

/**
 * Primary Liquid Glass Card container with layered frosted fill, subtle corner zone lens glow,
 * and directional optical specular rim light.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = 22.dp,
    elevated: Boolean = false,
    focused: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val fillBrush = liquidGlassCardFillBrush(palette, zoneAccent, elevated)
    val borderBrush = liquidGlassBorderBrush(palette, zoneAccent, focused)
    val lensAlpha = when {
        palette.isDark && elevated -> 0.14f
        palette.isDark -> 0.075f
        elevated -> 0.08f
        else -> 0.045f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fillBrush)
            .drawBehind {
                // Soft top-left optical refraction sheen tinted by the section's Semantic Zone
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            zoneAccent.copy(alpha = lensAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, 0f),
                        radius = size.width * 0.72f
                    )
                )
            }
            .border(width = if (focused) 1.1.dp else 0.85.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Liquid Glass Modal Dialog Container with consistent high-contrast translucent surface,
 * top zone lens refraction aura, and crisp specular border.
 */
@Composable
fun LiquidGlassDialogSurface(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = 26.dp,
    content: @Composable () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                blendColor(palette.surface, zoneAccent, 0.08f).copy(alpha = 0.96f),
                blendColor(palette.surface, palette.bg, 0.18f).copy(alpha = 0.97f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                blendColor(palette.surface, palette.bg, 0.25f).copy(alpha = 0.98f)
            )
        )
    }
    val borderBrush = liquidGlassBorderBrush(palette, zoneAccent, focused = true)

    Surface(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 18.dp
    ) {
        Box(
            modifier = Modifier
                .background(fillBrush)
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                zoneAccent.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.50f, 0f),
                            radius = size.width * 0.78f
                        )
                    )
                }
        ) {
            content()
        }
    }
}

/**
 * Signature squircle Liquid Glass icon emblem with inner zone luminance & micro-specular edge.
 */
@Composable
fun LiquidGlassIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 11.dp,
    contentDescription: String? = null
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val fill = Brush.linearGradient(
        colors = listOf(
            tint.copy(alpha = if (palette.isDark) 0.24f else 0.18f),
            tint.copy(alpha = if (palette.isDark) 0.11f else 0.09f)
        )
    )
    val rim = Brush.linearGradient(
        colors = listOf(
            tint.copy(alpha = if (palette.isDark) 0.48f else 0.36f),
            tint.copy(alpha = 0.12f)
        )
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(fill)
            .border(width = 0.8.dp, brush = rim, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Compact semantic zone badge pill (e.g. "Z6 • Banking Ready", "6/8 granted").
 */
@Composable
fun LiquidGlassZoneBadge(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    tabular: Boolean = false
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(tint.copy(alpha = if (palette.isDark) 0.16f else 0.12f))
            .border(0.75.dp, tint.copy(alpha = if (palette.isDark) 0.36f else 0.28f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
        }
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            style = if (tabular) TextStyle(fontFeatureSettings = TABULAR_NUMS) else TextStyle.Default,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tactile Liquid Glass button with >=44dp minimum hit area, smooth styling, and clear contrast.
 */
@Composable
fun LiquidGlassActionButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color = LocalIslandZoneColors.current.z1System,
    filled: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val effectiveAccent = if (danger) palette.z9Danger else accent
    val shape = RoundedCornerShape(14.dp)

    val bgBrush = when {
        !enabled -> Brush.horizontalGradient(
            listOf(palette.surfaceVariant.copy(alpha = 0.5f), palette.surfaceVariant.copy(alpha = 0.5f))
        )
        filled -> Brush.linearGradient(
            colors = listOf(
                effectiveAccent,
                blendColor(effectiveAccent, Color.White, if (palette.isDark) 0.12f else 0.04f)
            )
        )
        danger -> Brush.linearGradient(
            colors = listOf(
                effectiveAccent.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                effectiveAccent.copy(alpha = if (palette.isDark) 0.12f else 0.08f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                liquidGlassTileFill(palette, effectiveAccent, selected = false),
                palette.surface.copy(alpha = if (palette.isDark) 0.58f else 0.85f)
            )
        )
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            if (filled) Color.White.copy(alpha = 0.32f) else effectiveAccent.copy(alpha = if (danger) 0.45f else 0.34f),
            effectiveAccent.copy(alpha = if (filled) 0.15f else 0.12f)
        )
    )
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.55f)
        filled -> palette.onPrimary
        danger -> effectiveAccent
        else -> palette.textPrimary
    }
    val iconColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.55f)
        filled -> palette.onPrimary
        else -> effectiveAccent
    }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(bgBrush)
            .border(width = 0.85.dp, brush = borderBrush, shape = shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (filled || danger) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Reusable Liquid Glass search field for App Pickers & Weather City dialog.
 */
@Composable
fun LiquidGlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    accent: Color = LocalIslandZoneColors.current.z1System
) {
    val palette = LocalIslandZoneColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.5.sp,
                color = palette.textSecondary.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = palette.surfaceVariant.copy(alpha = 0.85f),
            focusedContainerColor = palette.bg.copy(alpha = if (palette.isDark) 0.56f else 0.72f),
            unfocusedContainerColor = palette.bg.copy(alpha = if (palette.isDark) 0.44f else 0.58f),
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = accent
        ),
        modifier = modifier
    )
}
