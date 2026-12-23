package com.oppo.dynamicisland

import androidx.compose.ui.graphics.Color
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.theme.resolveOverlayZonePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TactileBentoTokensTest {

    @Test
    fun allTwelveCompanionPalettes_areOpaqueDistinctAndMeetWcagAA() {
        for (pack in AppColorPack.entries) {
            for (dark in listOf(true, false)) {
                val pal = resolveAppZonePalette(pack, dark)
                val tokens = TactileSurfaceTokens.resolve(pal, pal.z1System)

                // 1. Strict 100% opacity (zero translucent glass alpha)
                listOf(
                    tokens.canvasBg,
                    tokens.cardSurface,
                    tokens.cardElevated,
                    tokens.tileSurface,
                    tokens.tileSelected,
                    tokens.dialogSurface,
                    tokens.dockSurface,
                    tokens.hairlineBorder,
                    tokens.focusBorder,
                    tokens.dividerColor,
                    tokens.iconBadgeBg,
                    tokens.zoneBadgeBg
                ).forEach { color ->
                    assertEquals("Pack=$pack dark=$dark must be 100% opaque", 1f, color.alpha, 0.0001f)
                }

                // 2. Distinct tonal layering so cards never collapse into canvas
                assertNotEquals("Pack=$pack dark=$dark cardSurface == canvasBg", tokens.canvasBg, tokens.cardSurface)
                assertNotEquals("Pack=$pack dark=$dark cardElevated == cardSurface", tokens.cardSurface, tokens.cardElevated)
                assertNotEquals("Pack=$pack dark=$dark tileSurface == cardSurface", tokens.cardSurface, tokens.tileSurface)

                // 3. WCAG AA >= 4.5:1 text legibility across every container surface
                val surfaces = mapOf(
                    "canvasBg" to tokens.canvasBg,
                    "cardSurface" to tokens.cardSurface,
                    "cardElevated" to tokens.cardElevated,
                    "tileSurface" to tokens.tileSurface,
                    "tileSelected" to tokens.tileSelected,
                    "dialogSurface" to tokens.dialogSurface,
                    "dockSurface" to tokens.dockSurface
                )
                for ((name, bg) in surfaces) {
                    val ratio = TactileSurfaceTokens.contrastRatio(pal.textPrimary, bg)
                    assertTrue(
                        "Pack=$pack dark=$dark $name contrast=$ratio < 4.5",
                        ratio >= 4.5
                    )
                }
            }
        }
    }

    @Test
    fun allSixOverlayPalettes_matteOledSurfacesAreOpaqueAndLegible() {
        for (pack in AppColorPack.entries) {
            val ovl = resolveOverlayZonePalette(pack)
            val tokens = TactileSurfaceTokens.resolve(ovl, ovl.z1System)

            assertEquals(1f, tokens.matteOverlayBase.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayTile.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayTileActive.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayBorder.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayBorderActive.alpha, 0.0001f)

            assertNotEquals("Overlay tile must step above matte base", tokens.matteOverlayBase, tokens.matteOverlayTile)
            assertTrue(
                "Overlay $pack matte base contrast < 7.0",
                TactileSurfaceTokens.contrastRatio(ovl.textPrimary, tokens.matteOverlayBase) >= 7.0
            )
            assertTrue(
                "Overlay $pack matte tile contrast < 4.5",
                TactileSurfaceTokens.contrastRatio(ovl.textPrimary, tokens.matteOverlayTile) >= 4.5
            )
            assertTrue(
                "Overlay $pack matte active tile contrast < 4.5",
                TactileSurfaceTokens.contrastRatio(ovl.textPrimary, tokens.matteOverlayTileActive) >= 4.5
            )
        }
    }

    @Test
    fun mediaAlbumArtTonalSurfaces_stayOpaqueAndHighContrastForWhiteText() {
        val sampleAccents = listOf(
            Color(0xFFFFFFFF), // Pure white album cover accent
            Color(0xFFF9E2AF), // Bright pastel yellow
            Color(0xFF89B4FA), // Catppuccin blue
            Color(0xFF1DB954), // Spotify green
            Color(0xFFFF3B30), // Saturated red
            Color(0xFF1A1A2E)  // Deep dark navy
        )
        for (pack in AppColorPack.entries) {
            val ovl = resolveOverlayZonePalette(pack)
            for (accent in sampleAccents) {
                val container = TactileSurfaceTokens.resolveMediaTonalSurface(ovl.overlayExpandedBg, accent, ratio = 0.14f)
                val activeChip = TactileSurfaceTokens.resolveMediaTonalSurface(ovl.overlayExpandedBg, accent, ratio = 0.24f)
                assertEquals(1f, container.alpha, 0.0001f)
                assertEquals(1f, activeChip.alpha, 0.0001f)
                assertTrue(
                    "Pack=$pack accent=$accent container contrast < 7.0",
                    TactileSurfaceTokens.contrastRatio(Color.White, container) >= 7.0
                )
                assertTrue(
                    "Pack=$pack accent=$accent activeChip contrast < 5.0",
                    TactileSurfaceTokens.contrastRatio(Color.White, activeChip) >= 5.0
                )
            }
        }
    }

    @Test
    fun geometryConstants_matchSoftPastelBentoSpec() {
        assertEquals(28f, TactileSurfaceTokens.CARD_CORNER_DP, 0.01f)
        assertEquals(20f, TactileSurfaceTokens.TILE_CORNER_DP, 0.01f)
        assertEquals(28f, TactileSurfaceTokens.DIALOG_CORNER_DP, 0.01f)
        assertEquals(32f, TactileSurfaceTokens.DOCK_CORNER_DP, 0.01f)
        assertEquals(999f, TactileSurfaceTokens.PILL_CORNER_DP, 0.01f)
    }
}
