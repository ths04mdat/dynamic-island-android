package com.oppo.dynamicisland

import androidx.compose.ui.text.font.FontFamily
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.VnServiceKind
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

    @Test
    fun expandedTopClearance_trimsOsCutoutBufferWithoutTouchingCameraLens() {
        // OPPO A6 Pro: DisplayCutout bottom = 120px = 40dp, default offsetY = 8dp -> 28dp (not 40dp forehead)
        assertEquals(
            28f,
            IslandOverlayLayoutPolicy.resolveExpandedTopClearanceDp(
                cutoutDetected = true,
                cutoutBottomDp = 40f,
                expandedOffsetYDp = 8f
            ),
            0.01f
        )
        // Clamps to 36dp max at offsetY=0 and 12dp min when panel sits below cutout
        assertEquals(
            36f,
            IslandOverlayLayoutPolicy.resolveExpandedTopClearanceDp(
                cutoutDetected = true,
                cutoutBottomDp = 40f,
                expandedOffsetYDp = 0f
            ),
            0.01f
        )
        assertEquals(
            12f,
            IslandOverlayLayoutPolicy.resolveExpandedTopClearanceDp(
                cutoutDetected = true,
                cutoutBottomDp = 40f,
                expandedOffsetYDp = 36f
            ),
            0.01f
        )
    }

    @Test
    fun expandedHeightPolicy_eliminatesSaggingFloorsWhenSliderPulledToMin76Dp() {
        val topClearance = 28f
        val charging = ChargingIslandItem(id = "chg", batteryPct = 80, isFastCharging = true, isSuperVooc = true)
        val call = CallIslandItem(
            id = "call",
            sourcePackage = "com.android.dialer",
            notificationKey = "call_1",
            appName = "Phone",
            callerName = "Alex",
            statusText = "Ongoing",
            isOngoing = true
        )
        val vn = VnLiveActivityIslandItem(
            id = "vn",
            sourcePackage = "com.grabtaxi.passenger",
            notificationKey = "vn_1",
            serviceKind = VnServiceKind.RIDE_HAILING,
            providerName = "Grab",
            badgeText = "2m",
            headline = "Arriving",
            subline = "2 mins away"
        )
        val shortNotif = NotificationIslandItem(
            id = "n1",
            sourcePackage = "com.test",
            notificationKey = "notif_1",
            appName = "Messenger",
            senderTitle = "Alex",
            messageText = "Ok see you soon!"
        )
        val longNotif = shortNotif.copy(
            id = "n2",
            messageText = "Tap this alert to open Messenger in ColorOS Floating Window!"
        )
        val media = MediaIslandItem(id = "m1", sourcePackage = "com.spotify.music", title = "Song", artist = "Artist", isPlaying = true)
        val quick = QuickActionsIslandItem(id = "q1", pageIndex = 0)

        assertTrue("Charging at min slider should stay <= 95dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, charging) <= 95f)
        assertTrue("Call at min slider should stay <= 135dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, call) <= 135f)
        assertTrue("VN Live should not fall into 248dp default floor", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, vn) <= 145f)
        assertTrue("Short 1-line notif should stay <= 160dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, shortNotif) <= 160f)
        assertTrue("Multi-line notif should stay <= 174dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, longNotif) <= 174f)
        assertTrue("Media at min slider should stay <= 228dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media) <= 228f)
        assertTrue("Quick controls at min slider should stay <= 204dp", IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, quick) <= 204f)

        // When user explicitly drags slider taller (e.g. 260dp), honor user preference
        assertEquals(260f, IslandOverlayLayoutPolicy.resolveExpandedHeightDp(260f, topClearance, media), 0.01f)
        // Media drawers must reserve full maxStageHeight + gap so bottom 32dp volume/utility dock never squishes
        val mediaBase = IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media)
        val chrome = topClearance + IslandOverlayLayoutPolicy.EXPANDED_BOTTOM_PADDING_DP
        assertTrue("Media base must cover all 4 rows (69+24+48+32+15=188dp)", mediaBase >= chrome + 188f)
        val mediaSleep = IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media, isSleepTimerMenuOpen = true)
        val mediaLyrics1L = IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media, isLyricsEnabled = true, lyricsTwoLineMode = false)
        val mediaLyrics2L = IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media, isLyricsEnabled = true, lyricsTwoLineMode = true)
        val mediaQueue = IslandOverlayLayoutPolicy.resolveExpandedHeightDp(76f, topClearance, media, isQueueOpen = true)
        assertEquals(38f, mediaSleep - mediaBase, 0.01f)
        assertEquals(88f, mediaLyrics1L - mediaBase, 0.01f)
        assertEquals(114f, mediaLyrics2L - mediaBase, 0.01f)
        assertEquals(112f, mediaQueue - mediaBase, 0.01f)
    }
}
