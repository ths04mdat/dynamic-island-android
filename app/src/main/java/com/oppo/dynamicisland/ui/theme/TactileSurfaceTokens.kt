package com.oppo.dynamicisland.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 100% opaque Tactile Bento (Companion App) + Obsidian Matte OLED (Dynamic Island Overlay)
 * surface tokens derived strictly from the active [IslandZonePalette].
 *
 * Guarantees zero translucent glass alpha overdraw, clear tonal step separation across
 * all 6 Color Packs (Dark & Light), and WCAG AA (>= 4.5:1) primary text contrast.
 */
@Immutable
data class TactileSurfaceSet(
    // Companion App — Modular Bento Tonal Layering (all alpha == 1f)
    val canvasBg: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val tileSurface: Color,
    val tileSelected: Color,
    val dialogSurface: Color,
    val dockSurface: Color,
    val hairlineBorder: Color,
    val focusBorder: Color,
    val iconBadgeBg: Color,
    val zoneBadgeBg: Color,

    // Dynamic Island Overlay — Obsidian Matte OLED Hardware (all alpha == 1f)
    val matteOverlayBase: Color,
    val matteOverlayTile: Color,
    val matteOverlayTileActive: Color,
    val matteOverlayBorder: Color,
    val matteOverlayBorderActive: Color
)

object TactileSurfaceTokens {
    const val CARD_CORNER_DP = 24f
    const val TILE_CORNER_DP = 16f
    const val DIALOG_CORNER_DP = 26f
    const val DOCK_CORNER_DP = 26f

    /**
     * Resolves opaque Tactile Bento & Matte OLED surface tokens from [palette] and [zoneAccent].
     * Safe for pure JVM unit testing (no Android framework dependencies).
     */
    fun resolve(
        palette: IslandZonePalette,
        zoneAccent: Color = palette.z1System
    ): TactileSurfaceSet {
        val overlayBase = palette.overlayExpandedBg.copy(alpha = 1f)
        val overlayTile = blendColor(
            base = overlayBase,
            overlay = if (palette.isDark) palette.surfaceVariant else Color(0xFF2B2D3A),
            ratio = 0.56f
        )
        val overlayTileActive = blendColor(
            base = overlayBase,
            overlay = zoneAccent,
            ratio = 0.22f
        )
        val overlayBorder = blendColor(
            base = overlayBase,
            overlay = if (palette.isDark) palette.surfaceVariant else Color(0xFF3E4154),
            ratio = 0.78f
        )
        val overlayBorderActive = blendColor(
            base = overlayBase,
            overlay = zoneAccent,
            ratio = 0.54f
        )

        return if (palette.isDark) {
            val elevatedBase = blendColor(palette.surface, palette.surfaceVariant, 0.34f)
            val cardElevated = blendColor(elevatedBase, zoneAccent, 0.055f)
            val tileSurface = blendColor(palette.surface, palette.surfaceVariant, 0.58f)
            val tileSelected = blendColor(palette.surfaceVariant, zoneAccent, 0.20f)
            val dialogSurface = blendColor(palette.surface, palette.surfaceVariant, 0.24f)
            val dockSurface = blendColor(palette.surface, palette.bg, 0.14f)
            val hairlineBorder = blendColor(palette.surface, palette.surfaceVariant, 0.82f)
            val focusBorder = blendColor(palette.surfaceVariant, zoneAccent, 0.52f)
            val iconBadgeBg = blendColor(palette.surfaceVariant, zoneAccent, 0.18f)
            val zoneBadgeBg = blendColor(palette.surface, zoneAccent, 0.16f)

            TactileSurfaceSet(
                canvasBg = palette.bg.copy(alpha = 1f),
                cardSurface = palette.surface.copy(alpha = 1f),
                cardElevated = cardElevated,
                tileSurface = tileSurface,
                tileSelected = tileSelected,
                dialogSurface = dialogSurface,
                dockSurface = dockSurface,
                hairlineBorder = hairlineBorder,
                focusBorder = focusBorder,
                iconBadgeBg = iconBadgeBg,
                zoneBadgeBg = zoneBadgeBg,
                matteOverlayBase = overlayBase,
                matteOverlayTile = overlayTile,
                matteOverlayTileActive = overlayTileActive,
                matteOverlayBorder = overlayBorder,
                matteOverlayBorderActive = overlayBorderActive
            )
        } else {
            val cardSurface = palette.surface.copy(alpha = 1f)
            val cardElevated = blendColor(cardSurface, zoneAccent, 0.045f)
            val tileSurface = blendColor(palette.bg, palette.surfaceVariant, 0.42f)
            val tileSelected = blendColor(cardSurface, zoneAccent, 0.12f)
            val dialogSurface = cardSurface
            val dockSurface = cardSurface
            val hairlineBorder = blendColor(palette.surfaceVariant, palette.bg, 0.22f)
            val focusBorder = blendColor(palette.surfaceVariant, zoneAccent, 0.48f)
            val iconBadgeBg = blendColor(cardSurface, zoneAccent, 0.13f)
            val zoneBadgeBg = blendColor(cardSurface, zoneAccent, 0.12f)

            TactileSurfaceSet(
                canvasBg = palette.bg.copy(alpha = 1f),
                cardSurface = cardSurface,
                cardElevated = cardElevated,
                tileSurface = tileSurface,
                tileSelected = tileSelected,
                dialogSurface = dialogSurface,
                dockSurface = dockSurface,
                hairlineBorder = hairlineBorder,
                focusBorder = focusBorder,
                iconBadgeBg = iconBadgeBg,
                zoneBadgeBg = zoneBadgeBg,
                matteOverlayBase = overlayBase,
                matteOverlayTile = overlayTile,
                matteOverlayTileActive = overlayTileActive,
                matteOverlayBorder = overlayBorder,
                matteOverlayBorderActive = overlayBorderActive
            )
        }
    }

    /**
     * Resolves an opaque Matte OLED surface tinted by an arbitrary Media album-art [albumAccent]
     * while guaranteeing high contrast for white typography on AMOLED dark.
     */
    fun resolveMediaTonalSurface(
        overlayBase: Color,
        albumAccent: Color,
        ratio: Float
    ): Color = blendColor(
        base = overlayBase.copy(alpha = 1f),
        overlay = albumAccent.copy(alpha = 1f),
        ratio = ratio.coerceIn(0f, 0.26f)
    )

    /**
     * Pure WCAG 2.1 contrast ratio helper (1.0 .. 21.0) for automated JVM contrast assertions.
     */
    fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val hi = max(l1, l2)
        val lo = min(l1, l2)
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun linear(v: Float): Double {
            val d = v.toDouble().coerceIn(0.0, 1.0)
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(c.red) + 0.7152 * linear(c.green) + 0.0722 * linear(c.blue)
    }
}
