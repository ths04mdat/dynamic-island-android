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
        assertEquals(1.25f, TactileSurfaceTokens.CHALK_STROKE_DP, 0.001f)
        assertEquals(3.0f, TactileSurfaceTokens.CHALK_DASH_ON_DP, 0.001f)
        assertEquals(3.2f, TactileSurfaceTokens.CHALK_DASH_OFF_DP, 0.001f)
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

    @Test
    fun computeRoundCapDashIntervals_compensatesCapExtensionAndHandlesSolidStroke() {
        // Solid stroke when visual gap <= 0
        val solid = TactileSurfaceTokens.computeRoundCapDashIntervals(
            visualDashOnPx = 30f,
            visualDashOffPx = 0f,
            strokeWidthPx = 4f
        )
        assertEquals(null, solid)

        // At 3x density: visualOn=9px (3.0dp), visualOff=9.6px (3.2dp), stroke=3.75px (1.25dp)
        val intervals = TactileSurfaceTokens.computeRoundCapDashIntervals(
            visualDashOnPx = 9.0f,
            visualDashOffPx = 9.6f,
            strokeWidthPx = 3.75f
        )!!
        assertEquals(2, intervals.size)
        // With StrokeCap.Round, painted dash = effectiveOn + strokeWidthPx, painted gap = effectiveOff - strokeWidthPx
        assertEquals(9.0f, intervals[0] + 3.75f, 0.001f)
        assertEquals(9.6f, intervals[1] - 3.75f, 0.001f)
        assertEquals(9.0f + 9.6f, intervals[0] + intervals[1], 0.001f)

        // Degenerate tiny dash clamps safely > 0
        val tiny = TactileSurfaceTokens.computeRoundCapDashIntervals(
            visualDashOnPx = 2.0f,
            visualDashOffPx = 6.0f,
            strokeWidthPx = 4.0f
        )!!
        assertTrue("effectiveOn must stay positive", tiny[0] >= 0.5f)
        assertTrue("effectiveOff must exceed stroke width so gap remains visible", tiny[1] > 4.0f)
    }
}
