package com.oppo.dynamicisland

import androidx.compose.ui.graphics.Color
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.ui.theme.RainbowChalkDarkPalette
import com.oppo.dynamicisland.ui.theme.RainbowChalkLightPalette
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.theme.zoneColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChalkDesignSystemTest {

    @Test
    fun rainbowChalkDarkPalette_matchesDesignMdBlackboardAndToQGerTokens() {
        assertEquals(Color(0xFF0D0F12), RainbowChalkDarkPalette.bg)
        assertEquals(Color(0xFF15181E), RainbowChalkDarkPalette.surface)
        assertEquals(Color(0xFF1F242E), RainbowChalkDarkPalette.surfaceVariant)
        assertEquals(Color(0xFFF2EFE9), RainbowChalkDarkPalette.textPrimary)
        assertEquals(Color(0xFFB8B4AC), RainbowChalkDarkPalette.textSecondary)
        assertEquals(Color(0xFF111318), RainbowChalkDarkPalette.onPrimary)
        assertEquals(Color(0xFF000000), RainbowChalkDarkPalette.overlayExpandedBg)

        // All 9 ToQGer pastel chalk accents must hit >= 8.0:1 against blackboard card & onPrimary
        for (accent in RainbowChalkDarkPalette.zoneColors()) {
            val onCard = TactileSurfaceTokens.contrastRatio(accent, RainbowChalkDarkPalette.surface)
            val onInk = TactileSurfaceTokens.contrastRatio(accent, RainbowChalkDarkPalette.onPrimary)
            assertTrue("ToQGer chalk accent $accent on card contrast=$onCard < 8.0", onCard >= 8.0)
            assertTrue("ToQGer chalk accent $accent vs onPrimary contrast=$onInk < 8.0", onInk >= 8.0)
        }
    }

    @Test
    fun rainbowChalkLightPalette_meetsWcagAaTextContrast() {
        val tokens = TactileSurfaceTokens.resolve(RainbowChalkLightPalette, RainbowChalkLightPalette.z1System)
        assertTrue(TactileSurfaceTokens.contrastRatio(RainbowChalkLightPalette.textPrimary, tokens.canvasBg) >= 4.5)
        assertTrue(TactileSurfaceTokens.contrastRatio(RainbowChalkLightPalette.textPrimary, tokens.cardSurface) >= 4.5)
        assertTrue(TactileSurfaceTokens.contrastRatio(RainbowChalkLightPalette.textSecondary, tokens.cardSurface) >= 4.5)
    }

    @Test
    fun chalkSurfaceTokens_enforceOpacityAndMaxFivePercentDustContract() {
        assertEquals(1.5f, TactileSurfaceTokens.CHALK_STROKE_DP, 0.001f)
        assertEquals(6f, TactileSurfaceTokens.CHALK_DASH_ON_DP, 0.001f)
        assertEquals(4f, TactileSurfaceTokens.CHALK_DASH_OFF_DP, 0.001f)
        assertTrue(TactileSurfaceTokens.MAX_CHALK_DUST_ALPHA <= 0.05f)

        val palettes = buildList {
            add(RainbowChalkDarkPalette)
            add(RainbowChalkLightPalette)
            for (pack in AppColorPack.entries) {
                add(resolveAppZonePalette(pack, true))
                add(resolveAppZonePalette(pack, false))
            }
        }
        for (pal in palettes) {
            val tokens = TactileSurfaceTokens.resolve(pal, pal.z1System)
            assertTrue(
                "chalkDustAlpha=${tokens.chalkDustAlpha} must stay within 0..MAX_CHALK_DUST_ALPHA (<= 5%)",
                tokens.chalkDustAlpha in 0f..TactileSurfaceTokens.MAX_CHALK_DUST_ALPHA
            )
            assertTrue("chalkBorder must be visible", tokens.chalkBorder.alpha > 0f)
            assertTrue("chalkBorderActive must be visible", tokens.chalkBorderActive.alpha > 0f)
            assertTrue("chalkInnerSeam must remain subtle (<= 0.16)", tokens.chalkInnerSeam.alpha <= 0.16f)
            assertTrue("chalkDivider must be visible", tokens.chalkDivider.alpha > 0f)
        }
    }
}
