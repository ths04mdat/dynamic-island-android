package com.oppo.dynamicisland.ui.theme

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
 * Pure sRGB linear color blend returning a 100% opaque Color (alpha = 1f).
 */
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

// =================================================================================================
// Zero-Breaking Compatibility Delegates -> Tactile Bento + Matte OLED Surface System (v5.2.0)
// All 9 Companion Dialogs & existing callers automatically render in Tactile Bento with 0 logic edits.
// =================================================================================================

@Composable
fun liquidGlassCardFillBrush(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    zoneAccent: Color = palette.z1System,
    elevated: Boolean = false
): Brush {
    val tokens = TactileSurfaceTokens.resolve(palette, zoneAccent)
    return SolidColor(if (elevated) tokens.cardElevated else tokens.cardSurface)
}

@Composable
fun liquidGlassBorderBrush(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    zoneAccent: Color = palette.z1System,
    focused: Boolean = false
): Brush {
    val tokens = TactileSurfaceTokens.resolve(palette, zoneAccent)
    return SolidColor(if (focused) tokens.focusBorder else tokens.hairlineBorder)
}

@Composable
fun liquidGlassTileFill(
    palette: IslandZonePalette = LocalIslandZoneColors.current,
    accent: Color = palette.z1System,
    selected: Boolean = false
): Color {
    val tokens = TactileSurfaceTokens.resolve(palette, accent)
    return if (selected) tokens.tileSelected else tokens.tileSurface
}

@Composable
fun LiquidGlassBackdrop(
    @Suppress("UNUSED_PARAMETER") primaryGlow: Color,
    @Suppress("UNUSED_PARAMETER") secondaryGlow: Color,
    modifier: Modifier = Modifier
) {
    TactileBentoCanvas(modifier = modifier)
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = TactileSurfaceTokens.CARD_CORNER_DP.dp,
    elevated: Boolean = false,
    focused: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    TactileBentoCard(
        modifier = modifier,
        zoneAccent = zoneAccent,
        cornerRadius = cornerRadius.coerceAtLeast(TactileSurfaceTokens.CARD_CORNER_DP.dp),
        elevated = elevated,
        focused = focused,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun LiquidGlassDialogSurface(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = TactileSurfaceTokens.DIALOG_CORNER_DP.dp,
    content: @Composable () -> Unit
) {
    TactileBentoDialogSurface(
        modifier = modifier,
        zoneAccent = zoneAccent,
        cornerRadius = cornerRadius,
        content = content
    )
}

@Composable
fun LiquidGlassIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 12.dp,
    contentDescription: String? = null
) {
    TactileIconBadge(
        icon = icon,
        tint = tint,
        modifier = modifier,
        size = size,
        iconSize = iconSize,
        cornerRadius = cornerRadius,
        contentDescription = contentDescription
    )
}

@Composable
fun LiquidGlassZoneBadge(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    tabular: Boolean = false
) {
    TactileZoneBadge(
        text = text,
        tint = tint,
        modifier = modifier,
        showDot = showDot,
        tabular = tabular
    )
}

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
    TactileActionButton(
        label = label,
        modifier = modifier,
        icon = icon,
        accent = accent,
        filled = filled,
        danger = danger,
        enabled = enabled,
        onClick = onClick
    )
}

@Composable
fun LiquidGlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    accent: Color = LocalIslandZoneColors.current.z1System
) {
    TactileSearchField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        accent = accent
    )
}
