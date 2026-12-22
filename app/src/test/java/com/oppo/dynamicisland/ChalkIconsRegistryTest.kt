package com.oppo.dynamicisland

import androidx.compose.ui.graphics.vector.PathParser
import com.oppo.dynamicisland.ui.icons.ChalkIcons
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChalkIconsRegistryTest {

    @Test
    fun chalkIconsCatalog_coversAll134AndroidIconsAndParsesCleanlyInComposePathParser() {
        val specs = ChalkIcons.allIconSpecs
        assertTrue("Expected at least 134 Android chalk icons, got ${specs.size}", specs.size >= 134)

        val requiredSample = listOf(
            "Home", "Widgets", "Tune", "PhoneAndroid",
            "PlayArrow", "Pause", "SkipPrevious", "SkipNext",
            "Notifications", "Bolt", "FlashlightOn", "Wifi", "Lock",
            "Call", "CallEnd", "Headphones", "Bluetooth", "CalendarMonth",
            "Alarm", "Timer", "Search", "Close", "Check", "ChevronRight",
            "TrainBadge"
        )
        for (name in requiredSample) {
            assertTrue("Missing required ChalkIcon: $name", specs.containsKey(name))
        }

        val parser = PathParser()
        for ((name, paths) in specs) {
            assertTrue("Icon $name must have at least 1 stroke path", paths.isNotEmpty())
            for ((idx, stroke) in paths.withIndex()) {
                assertTrue(
                    "Icon $name path[$idx] strokeWidth=${stroke.strokeWidth} outside 1.1..2.6",
                    stroke.strokeWidth in 1.1f..2.6f
                )
                assertFalse(
                    "Icon $name path[$idx] contains forbidden filter/turbulence token",
                    stroke.d.contains("filter", ignoreCase = true) || stroke.d.contains("turbulence", ignoreCase = true)
                )
                val nodes = parser.parsePathString(stroke.d).toNodes()
                assertTrue("Icon $name path[$idx] parsed 0 vector nodes", nodes.isNotEmpty())
            }
        }
    }

    @Test
    fun chalkIconsHeroToSystemRatio_respects8020Rule() {
        val total = ChalkIcons.allIconSpecs.size
        val heroCount = ChalkIcons.heroIconNames.size
        val heroRatio = heroCount.toDouble() / total.toDouble()
        assertTrue(
            "Hero motif ratio ($heroCount/$total = ${"%.2f".format(heroRatio)}) must stay within 15%..25% (80/20 rule)",
            heroRatio in 0.15..0.25
        )
    }
}
