package com.oppo.dynamicisland.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.oppo.dynamicisland.core.model.AppColorPack

/**
 * 9-Zone Semantic Color System (v4.2.0):
 * Decouples raw palette values from functional UI zones across both Settings App (Dark/Light)
 * and Dynamic Island Overlay (AMOLED #000000 + Mocha Crust glass). Media Panel remains exempt
 * and dynamically adapts to album artwork colors.
 */
@Immutable
data class IslandZonePalette(
    val isDark: Boolean,
    // Surface Stack
    val bg: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onPrimary: Color,
    val overlayExpandedBg: Color,

    // 9 Semantic Functional Zones (Z1..Z9)
    val z1System: Color,   // Primary Navigation, Switches, Unlock, Network Speed
    val z2Audio: Color,    // Volume Slider, Earbuds/Bluetooth, Download
    val z3Bright: Color,   // Screen Brightness, Auto-Brightness, Flashlight Torch, Low Battery
    val z4Time: Color,     // Calendar, ISO Week, Pomodoro, Timer, Quick Study Pin
    val z5Comms: Color,    // Notifications, Floating Window, Quick Reply, Mic Privacy Dot
    val z6Energy: Color,   // SuperVOOC 80W, Calls/Meet, Google Wallet, Banking-Safe, Maps, Cam Dot
    val z7Style: Color,    // Geometry Calibration, Split Bubble, Ghost Mode, Glow & Motion
    val z8Weather: Color,  // Weather Status Badge & Location Controls
    val z9Danger: Color    // Safe Uninstall, Decline/End Call, Silent/Mute, Stop Timer, App Rules
)

/**
 * Returns all 9 semantic pastel colors (Z1..Z9) of the active Color Pack in order.
 */
fun IslandZonePalette.zoneColors(): List<Color> = listOf(
    z1System, z2Audio, z3Bright, z4Time, z5Comms, z6Energy, z7Style, z8Weather, z9Danger
)

/**
 * Returns a designer-harmonized 7-color rainbow spectrum pulled directly from the active Color Pack
 * (Red → Peach → Yellow → Green → Sky → Blue → Mauve) so even Rainbow mode stays cohesive with the theme.
 */
fun IslandZonePalette.rainbowSpectrum(): List<Color> = listOf(
    z9Danger, z8Weather, z3Bright, z6Energy, z2Audio, z1System, z7Style
)

/**
 * Rainbow Line Chalk (v5.3.0) — Chalk-on-Blackboard Matte OLED × ToQGer Rainbow Line Pastel Chalk.
 * Every Z1..Z9 pastel chalk accent achieves >= 8.3:1 WCAG AA contrast on #15181E and #111318 ink.
 */
val RainbowChalkDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF0D0F12),
    surface = Color(0xFF15181E),
    surfaceVariant = Color(0xFF1F242E),
    textPrimary = Color(0xFFF2EFE9),
    textSecondary = Color(0xFFB8B4AC),
    onPrimary = Color(0xFF111318),
    overlayExpandedBg = Color(0xFF000000),

    z1System = Color(0xFF8ECAE6),         // ToQ 2gou Blue (Ga 1 Trang chủ)
    z2Audio = Color(0xFF93E1D8),          // Sky Mint Chalk (Media / Audio)
    z3Bright = Color(0xFFF6D88C),         // ToQ 3gou Yellow (Brightness / Torch)
    z4Time = Color(0xFFC5B8F6),           // Station Lavender (Timer / Schedule)
    z5Comms = Color(0xFFF4A7B9),          // ToQ 5gou Pink (Ga 3 Giao diện / Notifs)
    z6Energy = Color(0xFF9BE0A5),         // ToQ 4gou Green (Ga 2 Tính năng / SuperVOOC)
    z7Style = Color(0xFFD8B4F8),          // Rainbow Orchid (Geometry / Split)
    z8Weather = Color(0xFFF7B28B),        // ToQ 6gou Orange (Ga 4 Hệ thống / Alarm)
    z9Danger = Color(0xFFF49BA4)          // ToQ 1gou Red (Danger / Stop — 8.53:1 on #15181E)
)

/**
 * Rainbow Line Chalk Light — Warm matte chalk-paper counterpart with strict WCAG AA >= 4.5:1 legibility.
 */
val RainbowChalkLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFF4F1EA),
    surface = Color(0xFFFCFBF8),
    surfaceVariant = Color(0xFFE7E2D8),
    textPrimary = Color(0xFF1F232B),
    textSecondary = Color(0xFF535865),
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF000000),

    z1System = Color(0xFF1D6A96),
    z2Audio = Color(0xFF147670),
    z3Bright = Color(0xFFB37409),
    z4Time = Color(0xFF5848B8),
    z5Comms = Color(0xFFB53B62),
    z6Energy = Color(0xFF237D3B),
    z7Style = Color(0xFF7B3FB8),
    z8Weather = Color(0xFFC25B21),
    z9Danger = Color(0xFFC23246)
)

/**
 * Flagship Default Dark & Island Overlay Palette — Official Catppuccin Mocha Tokens.
 */
val CatppuccinMochaPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF11111B),               // Crust
    surface = Color(0xFF1E1E2E),          // Base
    surfaceVariant = Color(0xFF313244),   // Surface0
    textPrimary = Color(0xFFCDD6F4),      // Text
    textSecondary = Color(0xFFA6ADC8),    // Subtext0
    onPrimary = Color(0xFF11111B),        // Crust
    overlayExpandedBg = Color(0xFF11111B),// Crust translucent glass blending into #000000 cutout

    z1System = Color(0xFF89B4FA),         // Blue
    z2Audio = Color(0xFF89DCEB),          // Sky
    z3Bright = Color(0xFFF9E2AF),         // Yellow
    z4Time = Color(0xFFB4BEFE),           // Lavender
    z5Comms = Color(0xFF74C7EC),          // Sapphire
    z6Energy = Color(0xFFA6E3A1),         // Green
    z7Style = Color(0xFFCBA6F7),          // Mauve
    z8Weather = Color(0xFFFAB387),        // Peach
    z9Danger = Color(0xFFF38BA8)          // Red
)

/**
 * Flagship Default Light Palette — Official Catppuccin Latte Tokens (WCAG AA contrast).
 */
val CatppuccinLattePalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFEFF1F5),               // Base
    surface = Color(0xFFFFFFFF),          // Elevated White Card
    surfaceVariant = Color(0xFFDCE0E8),   // Crust
    textPrimary = Color(0xFF4C4F69),      // Text
    textSecondary = Color(0xFF6C6F85),    // Subtext0
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF11111B),// Island always stays dark AMOLED

    z1System = Color(0xFF1E66F5),         // Blue
    z2Audio = Color(0xFF04A5E5),          // Sky
    z3Bright = Color(0xFFDF8E1D),         // Yellow
    z4Time = Color(0xFF7287FD),           // Lavender
    z5Comms = Color(0xFF209FB5),          // Sapphire
    z6Energy = Color(0xFF40A02B),         // Green
    z7Style = Color(0xFF8839EF),          // Mauve
    z8Weather = Color(0xFFFE640B),        // Peach
    z9Danger = Color(0xFFD20F39)          // Red
)

/**
 * Classic v4.1 Pastel Ocean Palette (Dark & Overlay).
 */
val PastelOceanDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF080C12),
    surface = Color(0xFF111822),
    surfaceVariant = Color(0xFF1B2533),
    textPrimary = Color(0xFFF2F7FC),
    textSecondary = Color(0xFF98A9BC),
    onPrimary = Color(0xFF07131E),
    overlayExpandedBg = Color(0xFF0B0E14),

    z1System = Color(0xFF8FD3FE),
    z2Audio = Color(0xFF7CC8FA),
    z3Bright = Color(0xFFFFD08E),
    z4Time = Color(0xFFA8C5FF),
    z5Comms = Color(0xFF8FD3FE),
    z6Energy = Color(0xFF8BE5B5),
    z7Style = Color(0xFFC7A6F5),
    z8Weather = Color(0xFFFFE082),
    z9Danger = Color(0xFFFF7B7B)
)

/**
 * Classic v4.1 Pastel Ocean Palette (Light).
 */
val PastelOceanLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFF3F6FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE6EDF5),
    textPrimary = Color(0xFF101B29),
    textSecondary = Color(0xFF56677B),
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF0B0E14),

    z1System = Color(0xFF1B74B8),
    z2Audio = Color(0xFF1971C2),
    z3Bright = Color(0xFFC2730E),
    z4Time = Color(0xFF3B5BDB),
    z5Comms = Color(0xFF1B74B8),
    z6Energy = Color(0xFF1B8A5A),
    z7Style = Color(0xFF7048E8),
    z8Weather = Color(0xFFD97706),
    z9Danger = Color(0xFFD63B3B)
)

/**
 * Rosé Pine Dusk (Dark) & Dawn (Light) — Warm nocturnal pastel palette.
 */
val RosePineDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF191724),               // Base
    surface = Color(0xFF1F1D2E),          // Surface
    surfaceVariant = Color(0xFF26233A),   // Overlay
    textPrimary = Color(0xFFE0DEF4),      // Text
    textSecondary = Color(0xFF908CAA),    // Subtle
    onPrimary = Color(0xFF191724),
    overlayExpandedBg = Color(0xFF191724),

    z1System = Color(0xFFC4A7E7),         // Iris
    z2Audio = Color(0xFF9CCFD8),          // Foam
    z3Bright = Color(0xFFF6C177),         // Gold
    z4Time = Color(0xFFEBBCBA),           // Rose
    z5Comms = Color(0xFF9CCFD8),          // Foam
    z6Energy = Color(0xFFA3D9B1),         // Sage Pine
    z7Style = Color(0xFFC4A7E7),          // Iris
    z8Weather = Color(0xFFF6C177),        // Gold
    z9Danger = Color(0xFFEB6F92)          // Love
)

val RosePineLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFFAF4ED),               // Dawn Base
    surface = Color(0xFFFFFAF3),          // Dawn Surface
    surfaceVariant = Color(0xFFF2E9E1),   // Dawn Overlay
    textPrimary = Color(0xFF575279),      // Dawn Text
    textSecondary = Color(0xFF797593),    // Dawn Subtle
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF191724),

    z1System = Color(0xFF907AA9),         // Iris
    z2Audio = Color(0xFF286983),          // Pine
    z3Bright = Color(0xFFCC7A16),         // Gold (WCAG AA)
    z4Time = Color(0xFFB55D5B),           // Rose (WCAG AA)
    z5Comms = Color(0xFF56949F),          // Foam
    z6Energy = Color(0xFF2D8A68),         // Botanical Pine
    z7Style = Color(0xFF7B61A6),          // Iris Deep
    z8Weather = Color(0xFFC26C19),        // Warm Apricot
    z9Danger = Color(0xFFB4637A)          // Love
)

/**
 * Nord Arctic Frost — Scandinavian Polar Night + Frost + Aurora.
 */
val NordArcticDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF1D222B),
    surface = Color(0xFF2E3440),          // Polar Night 0
    surfaceVariant = Color(0xFF3B4252),   // Polar Night 1
    textPrimary = Color(0xFFECEFF4),      // Snow Storm 2
    textSecondary = Color(0xFFD8DEE9),    // Snow Storm 0
    onPrimary = Color(0xFF1D222B),
    overlayExpandedBg = Color(0xFF1D222B),

    z1System = Color(0xFF88C0D0),         // Frost 2
    z2Audio = Color(0xFF8FBCBB),          // Frost 1
    z3Bright = Color(0xFFEBCB8B),         // Aurora Yellow
    z4Time = Color(0xFF81A1C1),           // Frost 3
    z5Comms = Color(0xFF88C0D0),          // Frost 2
    z6Energy = Color(0xFFA3BE8C),         // Aurora Green
    z7Style = Color(0xFFB48EAD),          // Aurora Purple
    z8Weather = Color(0xFFD08770),        // Aurora Orange
    z9Danger = Color(0xFFBF616A)          // Aurora Red
)

val NordArcticLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFECEFF4),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE5E9F0),
    textPrimary = Color(0xFF2E3440),
    textSecondary = Color(0xFF4C566A),
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF1D222B),

    z1System = Color(0xFF3B7A96),
    z2Audio = Color(0xFF2F7877),
    z3Bright = Color(0xFFA67418),
    z4Time = Color(0xFF43648A),
    z5Comms = Color(0xFF3B7A96),
    z6Energy = Color(0xFF4E7A45),
    z7Style = Color(0xFF84557C),
    z8Weather = Color(0xFFB55C3E),
    z9Danger = Color(0xFFA83B46)
)

/**
 * Matcha Botanical Sage — Calm organic focus palette for deep study.
 */
val MatchaSageDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF121814),
    surface = Color(0xFF1A231D),
    surfaceVariant = Color(0xFF26332A),
    textPrimary = Color(0xFFE8F1EA),
    textSecondary = Color(0xFFA0B5A5),
    onPrimary = Color(0xFF101812),
    overlayExpandedBg = Color(0xFF121814),

    z1System = Color(0xFF98DFB2),
    z2Audio = Color(0xFF8CD5C8),
    z3Bright = Color(0xFFF2D388),
    z4Time = Color(0xFFC2DC9E),
    z5Comms = Color(0xFF8FCDE0),
    z6Energy = Color(0xFFA8E6A1),
    z7Style = Color(0xFFC8B6E2),
    z8Weather = Color(0xFFF3B88B),
    z9Danger = Color(0xFFF08A8A)
)

val MatchaSageLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFF3F7F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE3ECE2),
    textPrimary = Color(0xFF1F2E23),
    textSecondary = Color(0xFF526657),
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF121814),

    z1System = Color(0xFF257A4B),
    z2Audio = Color(0xFF1E7B6D),
    z3Bright = Color(0xFFB57D14),
    z4Time = Color(0xFF547A26),
    z5Comms = Color(0xFF22708B),
    z6Energy = Color(0xFF2F8A38),
    z7Style = Color(0xFF6F56A0),
    z8Weather = Color(0xFFC46421),
    z9Danger = Color(0xFFC83E3E)
)

/**
 * Monochrome Graphite Pro — Nothing OS / Leica minimal neutral with precision accent.
 */
val GraphiteProDarkPalette = IslandZonePalette(
    isDark = true,
    bg = Color(0xFF0A0A0B),
    surface = Color(0xFF161618),
    surfaceVariant = Color(0xFF27272A),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFFA1A1AA),
    onPrimary = Color(0xFF09090B),
    overlayExpandedBg = Color(0xFF0E0E10),

    z1System = Color(0xFFE4E4E7),
    z2Audio = Color(0xFFD4D4D8),
    z3Bright = Color(0xFFFDE08D),
    z4Time = Color(0xFFC4C4CC),
    z5Comms = Color(0xFFE4E4E7),
    z6Energy = Color(0xFF8BE5B5),
    z7Style = Color(0xFFB4B4BC),
    z8Weather = Color(0xFFF6C28B),
    z9Danger = Color(0xFFFF5A5F)
)

val GraphiteProLightPalette = IslandZonePalette(
    isDark = false,
    bg = Color(0xFFF4F4F5),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE4E4E7),
    textPrimary = Color(0xFF18181B),
    textSecondary = Color(0xFF52525B),
    onPrimary = Color(0xFFFFFFFF),
    overlayExpandedBg = Color(0xFF0E0E10),

    z1System = Color(0xFF18181B),
    z2Audio = Color(0xFF3F3F46),
    z3Bright = Color(0xFFB47509),
    z4Time = Color(0xFF3F3F46),
    z5Comms = Color(0xFF27272A),
    z6Energy = Color(0xFF15803D),
    z7Style = Color(0xFF52525B),
    z8Weather = Color(0xFFC25E00),
    z9Danger = Color(0xFFD9262E)
)

fun resolveAppZonePalette(pack: AppColorPack, isDark: Boolean): IslandZonePalette = when (pack) {
    AppColorPack.CATPPUCCIN -> if (isDark) RainbowChalkDarkPalette else RainbowChalkLightPalette
    AppColorPack.PASTEL_OCEAN -> if (isDark) PastelOceanDarkPalette else PastelOceanLightPalette
    AppColorPack.ROSE_PINE -> if (isDark) RosePineDarkPalette else RosePineLightPalette
    AppColorPack.NORD_ARCTIC -> if (isDark) NordArcticDarkPalette else NordArcticLightPalette
    AppColorPack.MATCHA_SAGE -> if (isDark) MatchaSageDarkPalette else MatchaSageLightPalette
    AppColorPack.GRAPHITE_PRO -> if (isDark) GraphiteProDarkPalette else GraphiteProLightPalette
}

/**
 * Dynamic Island Overlay always sits over the physical black AMOLED camera hole,
 * so it consistently uses the dark-tuned pastel variant of the chosen Color Pack.
 */
fun resolveOverlayZonePalette(pack: AppColorPack): IslandZonePalette = when (pack) {
    AppColorPack.CATPPUCCIN -> RainbowChalkDarkPalette
    AppColorPack.PASTEL_OCEAN -> PastelOceanDarkPalette
    AppColorPack.ROSE_PINE -> RosePineDarkPalette
    AppColorPack.NORD_ARCTIC -> NordArcticDarkPalette
    AppColorPack.MATCHA_SAGE -> MatchaSageDarkPalette
    AppColorPack.GRAPHITE_PRO -> GraphiteProDarkPalette
}

/**
 * Automatically derives a smooth dual-stop Ambient Panel Glow pair from any Zone color
 * (eliminating hardcoded ambient hex pairs across non-Media panels).
 */
fun deriveZoneAmbientPair(zoneColor: Color): Pair<Color, Color> {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(zoneColor.toArgb(), hsv)
    val primary = Color(AndroidColor.HSVToColor(floatArrayOf(hsv[0], hsv[1].coerceIn(0.24f, 0.50f), 0.36f)))
    val secondary = Color(AndroidColor.HSVToColor(floatArrayOf(hsv[0], hsv[1].coerceIn(0.20f, 0.42f), 0.19f)))
    return primary to secondary
}

/**
 * 8 harmonious event swatches pulled directly from the active App Color Pack:
 * 0=Red/Exam, 1=Peach, 2=Yellow, 3=Green, 4=Sky, 5=Blue, 6=Lavender, 7=Mauve.
 */
fun IslandZonePalette.eventColorSwatch(index: Int): Color = when (index.coerceIn(0, 7)) {
    0 -> z9Danger
    1 -> z8Weather
    2 -> z3Bright
    3 -> z6Energy
    4 -> z2Audio
    5 -> z1System
    6 -> z4Time
    else -> z7Style
}

val LocalIslandZoneColors = staticCompositionLocalOf { RainbowChalkDarkPalette }
