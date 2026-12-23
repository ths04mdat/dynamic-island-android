package com.oppo.dynamicisland.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 100% opaque Soft Pastel Bento (Companion App) + Velvety Matte OLED (Dynamic Island Overlay)
 * surface tokens derived strictly from the active [IslandZonePalette].
 *
 * Combines Material 3 Expressive pill/squircle softness with warm pastel tonal nesting
 * (borderless inner tiles, whisper-soft outer seams, zero translucent glass overdraw)
 * while guaranteeing WCAG AA (>= 4.5:1) primary text contrast across all 6 Color Packs.
 */
@Immutable
data class TactileSurfaceSet(
    // Companion App — Soft Pastel Bento Tonal Layering (all alpha == 1f)
    val canvasBg: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val tileSurface: Color,
    val tileSelected: Color,
    val dialogSurface: Color,
    val dockSurface: Color,
    val hairlineBorder: Color,
    val focusBorder: Color,
    val dividerColor: Color,
    val iconBadgeBg: Color,
    val zoneBadgeBg: Color,

    // Dynamic Island Overlay — Velvety Matte OLED Hardware (all alpha == 1f)
    val matteOverlayBase: Color,
    val matteOverlayTile: Color,
    val matteOverlayTileActive: Color,
    val matteOverlayBorder: Color,
    val matteOverlayBorderActive: Color,

    // Chalk-on-Blackboard Overlay & Bento Stroke Tokens (v5.3.0 Rainbow Line Chalk)
    val chalkBorder: Color,
    val chalkBorderActive: Color,
    val chalkInnerSeam: Color,
    val chalkDivider: Color,
    val chalkDustAlpha: Float
)

object TactileSurfaceTokens {
    const val CARD_CORNER_DP = 28f
    const val TILE_CORNER_DP = 20f
    const val DIALOG_CORNER_DP = 28f
    const val DOCK_CORNER_DP = 32f
    const val PILL_CORNER_DP = 999f

    // Chalk-on-Blackboard stroke & dust constants (strictly <= 5% dust opacity; refined preview-matched dash cadence)
    const val CHALK_STROKE_DP = 1.25f
    const val CHALK_DASH_ON_DP = 3.0f
    const val CHALK_DASH_OFF_DP = 3.2f
    const val MAX_CHALK_DUST_ALPHA = 0.045f

    /**
     * Converts desired visual dash-on and dash-off lengths (in px) into Skia `dashPathEffect`
     * intervals compensated for [androidx.compose.ui.graphics.StrokeCap.Round] cap extensions.
     *
     * Because round caps add `strokeWidthPx / 2` to both ends of each dash, uncompensated intervals
     * paint dashes `strokeWidthPx` longer and gaps `strokeWidthPx` shorter than requested.
     * Returns `null` when [visualDashOffPx] <= 0f (indicating a solid stroke).
     */
    fun computeRoundCapDashIntervals(
        visualDashOnPx: Float,
        visualDashOffPx: Float,
        strokeWidthPx: Float
    ): FloatArray? {
        if (visualDashOffPx <= 0f) return null
        val cap = strokeWidthPx.coerceAtLeast(0f)
        val effectiveOn = (visualDashOnPx - cap).coerceAtLeast(0.5f)
        val effectiveOff = (visualDashOffPx + cap).coerceAtLeast(cap + 0.5f)
        return floatArrayOf(effectiveOn, effectiveOff)
    }

    /**
     * Resolves opaque Soft Pastel Bento & Velvety Matte OLED surface tokens from [palette] and [zoneAccent].
     * Safe for pure JVM unit testing (no Android framework dependencies).
     */
    fun resolve(
        palette: IslandZonePalette,
        zoneAccent: Color = palette.z1System
    ): TactileSurfaceSet {
        val overlayBase = palette.overlayExpandedBg.copy(alpha = 1f)
        val overlayTileNeutral = blendColor(
            base = overlayBase,
            overlay = if (palette.isDark) palette.surfaceVariant else Color(0xFF2B2D3A),
            ratio = 0.50f
        )
        val overlayTile = blendColor(overlayTileNeutral, zoneAccent, 0.045f)
        val overlayTileActive = blendColor(
            base = overlayBase,
            overlay = zoneAccent,
            ratio = 0.22f
        )
        val overlayBorder = blendColor(
            base = overlayBase,
            overlay = if (palette.isDark) palette.surfaceVariant else Color(0xFF3E4154),
            ratio = 0.50f
        )
        val overlayBorderActive = blendColor(
            base = overlayBase,
            overlay = zoneAccent,
            ratio = 0.42f
        )

        return if (palette.isDark) {
            // Subtle warm pastel whisper infused into dark ceramic Bento tiers
            val cardSurface = blendColor(palette.surface.copy(alpha = 1f), zoneAccent, 0.03f)
            val elevatedBase = blendColor(palette.surface, palette.surfaceVariant, 0.28f)
            val cardElevated = blendColor(elevatedBase, zoneAccent, 0.07f)
            val tileBase = blendColor(palette.surface, palette.surfaceVariant, 0.50f)
            val tileSurface = blendColor(tileBase, zoneAccent, 0.055f)
            val tileSelected = blendColor(palette.surfaceVariant, zoneAccent, 0.22f)
            val dialogSurface = blendColor(palette.surface, palette.surfaceVariant, 0.20f)
            val dockSurface = blendColor(palette.surface, palette.surfaceVariant, 0.14f)
            // Whisper-soft seams (used sparingly on focused cards & dialogs, omitted on nested tiles)
            val hairlineBorder = blendColor(palette.surface, palette.surfaceVariant, 0.44f)
            val focusBorder = blendColor(palette.surfaceVariant, zoneAccent, 0.38f)
            val dividerColor = blendColor(palette.surface, palette.surfaceVariant, 0.36f)
            val iconBadgeBg = blendColor(palette.surfaceVariant, zoneAccent, 0.18f)
            val zoneBadgeBg = blendColor(palette.surface, zoneAccent, 0.16f)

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
                dividerColor = dividerColor,
                iconBadgeBg = iconBadgeBg,
                zoneBadgeBg = zoneBadgeBg,
                matteOverlayBase = overlayBase,
                matteOverlayTile = overlayTile,
                matteOverlayTileActive = overlayTileActive,
                matteOverlayBorder = overlayBorder,
                matteOverlayBorderActive = overlayBorderActive,
                chalkBorder = palette.textPrimary.copy(alpha = 0.28f),
                chalkBorderActive = zoneAccent.copy(alpha = 0.56f),
                chalkInnerSeam = palette.textPrimary.copy(alpha = 0.09f),
                chalkDivider = palette.textPrimary.copy(alpha = 0.16f),
                chalkDustAlpha = 0.04f
            )
        } else {
            val cardSurface = palette.surface.copy(alpha = 1f)
            val cardElevated = blendColor(cardSurface, zoneAccent, 0.055f)
            val tileBase = blendColor(palette.bg, palette.surfaceVariant, 0.30f)
            val tileSurface = blendColor(tileBase, zoneAccent, 0.045f)
            val tileSelected = blendColor(cardSurface, zoneAccent, 0.13f)
            val dialogSurface = cardSurface
            val dockSurface = cardSurface
            val hairlineBorder = blendColor(palette.surfaceVariant, palette.bg, 0.42f)
            val focusBorder = blendColor(palette.surfaceVariant, zoneAccent, 0.36f)
            val dividerColor = blendColor(cardSurface, palette.surfaceVariant, 0.52f)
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
                dividerColor = dividerColor,
                iconBadgeBg = iconBadgeBg,
                zoneBadgeBg = zoneBadgeBg,
                matteOverlayBase = overlayBase,
                matteOverlayTile = overlayTile,
                matteOverlayTileActive = overlayTileActive,
                matteOverlayBorder = overlayBorder,
                matteOverlayBorderActive = overlayBorderActive,
                chalkBorder = palette.textPrimary.copy(alpha = 0.26f),
                chalkBorderActive = zoneAccent.copy(alpha = 0.60f),
                chalkInnerSeam = palette.textPrimary.copy(alpha = 0.08f),
                chalkDivider = palette.textPrimary.copy(alpha = 0.18f),
                chalkDustAlpha = 0.025f
            )
        }
    }

    /**
     * Resolves an opaque Velvety Matte OLED surface tinted by an arbitrary Media album-art [albumAccent]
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
