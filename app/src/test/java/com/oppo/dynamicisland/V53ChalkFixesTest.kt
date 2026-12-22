package com.oppo.dynamicisland

import androidx.compose.ui.text.font.FontFamily
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.ui.screens.ChalkSwitchGeometry
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.buildTabularTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V53ChalkFixesTest {

    @Test
    fun tabularTextStyle_preservesExplicitFontFamilyInsteadOfSystemFallback() {
        val style = buildTabularTextStyle(FontFamily.Cursive)
        assertEquals(FontFamily.Cursive, style.fontFamily)
        assertEquals(TABULAR_NUMS, style.fontFeatureSettings)
    }

    @Test
    fun expandedWidthPolicy_supportsFullScreenWidthsBeyond356DpUpTo440Dp() {
        assertTrue(
            "MAX_EXPANDED_WIDTH_DP must exceed 356dp",
            IslandOverlayLayoutPolicy.MAX_EXPANDED_WIDTH_DP >= 420f
        )
        assertEquals(392f, IslandOverlayLayoutPolicy.resolveExpandedWidthDp(392f), 0.01f)
        assertEquals(420f, IslandOverlayLayoutPolicy.resolveExpandedWidthDp(420f), 0.01f)
        assertEquals(
            IslandOverlayLayoutPolicy.MAX_EXPANDED_WIDTH_DP,
            IslandOverlayLayoutPolicy.resolveExpandedWidthDp(600f),
            0.01f
        )
        assertEquals(
            IslandOverlayLayoutPolicy.MIN_EXPANDED_WIDTH_DP,
            IslandOverlayLayoutPolicy.resolveExpandedWidthDp(80f),
            0.01f
        )
    }

    @Test
    fun chalkSwitchGeometry_alignsThumbSymmetricallyAtLeftAndRightEdges() {
        val offX = ChalkSwitchGeometry.thumbOffsetDp(checked = false)
        val onX = ChalkSwitchGeometry.thumbOffsetDp(checked = true)
        val leftGap = offX
        val rightGap = ChalkSwitchGeometry.TRACK_WIDTH_DP - (onX + ChalkSwitchGeometry.THUMB_SIZE_DP)
        assertEquals(
            "ChalkSwitch right gap ($rightGap dp) must equal left gap ($leftGap dp) when toggled ON",
            leftGap,
            rightGap,
            0.001f
        )
        assertTrue("Thumb travel distance must be positive", onX > offX)
    }

    @Test
    fun overlayWindowMeasurePolicy_escapes320DpDialogWidthCapUntilFullScreenWidth() {
        // Android ViewRootImpl measures WRAP_CONTENT windows at AT_MOST(config_prefDialogWidth = 320dp = 960px @ 480dpi)
        assertTrue(
            "Must signal MEASURED_STATE_TOO_SMALL when content fills 960px AT_MOST cap on 1080px screen",
            IslandOverlayLayoutPolicy.shouldRequestWiderOverlayWindow(
                isAtMostMode = true,
                specWidthPx = 960,
                measuredWidthPx = 960,
                screenWidthPx = 1080
            )
        )
        assertTrue(
            "Must also escalate intermediate ViewRootImpl pass (1020px < 1080px) when content hits cap",
            IslandOverlayLayoutPolicy.shouldRequestWiderOverlayWindow(
                isAtMostMode = true,
                specWidthPx = 1020,
                measuredWidthPx = 1020,
                screenWidthPx = 1080
            )
        )
        assertEquals(
            "Must stop escalating once specWidth reaches full screenWidthPx (1080px)",
            false,
            IslandOverlayLayoutPolicy.shouldRequestWiderOverlayWindow(
                isAtMostMode = true,
                specWidthPx = 1080,
                measuredWidthPx = 1080,
                screenWidthPx = 1080
            )
        )
        assertEquals(
            "Small pills (< specWidth) must not trigger extra measure passes",
            false,
            IslandOverlayLayoutPolicy.shouldRequestWiderOverlayWindow(
                isAtMostMode = true,
                specWidthPx = 960,
                measuredWidthPx = 360,
                screenWidthPx = 1080
            )
        )
    }

    @Test
    fun expandedWidthSliderRange_adaptsToPhysicalScreenWidthWithoutDeadZone() {
        assertEquals(360f, IslandOverlayLayoutPolicy.resolveMaxExpandedSliderWidthDp(360f), 0.01f)
        assertEquals(412f, IslandOverlayLayoutPolicy.resolveMaxExpandedSliderWidthDp(412f), 0.01f)
        assertEquals(
            IslandOverlayLayoutPolicy.MAX_EXPANDED_WIDTH_DP,
            IslandOverlayLayoutPolicy.resolveMaxExpandedSliderWidthDp(600f),
            0.01f
        )
    }
}
