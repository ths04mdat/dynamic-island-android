package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.util.OemCompatAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Gate4PerfAndCompatTest {

    @Test
    fun oemCompatAdapter_tripsCircuitAndFallsBackToAospFreeform() {
        OemCompatAdapter.resetAllForTest()

        // Default on Oplus device uses ColorOS Zoom Window (100)
        assertEquals(
            OemCompatAdapter.COLOROS_WINDOWING_MODE_ZOOM,
            OemCompatAdapter.resolveFloatingWindowMode(isOplus = true)
        )
        // Non-Oplus device always uses AOSP Freeform (5)
        assertEquals(
            OemCompatAdapter.AOSP_WINDOWING_MODE_FREEFORM,
            OemCompatAdapter.resolveFloatingWindowMode(isOplus = false)
        )

        // 1st failure warns but keeps circuit closed
        OemCompatAdapter.recordFailure(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW, "first reject")
        assertFalse(OemCompatAdapter.isCircuitOpen(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW))

        // 2nd consecutive failure trips circuit -> seamless fallback to AOSP Freeform (5)
        OemCompatAdapter.recordFailure(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW, "second reject")
        assertTrue(OemCompatAdapter.isCircuitOpen(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW))
        assertEquals(
            OemCompatAdapter.AOSP_WINDOWING_MODE_FREEFORM,
            OemCompatAdapter.resolveFloatingWindowMode(isOplus = true)
        )

        // Reset restores clean state
        OemCompatAdapter.resetAllForTest()
        assertFalse(OemCompatAdapter.isCircuitOpen(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW))
    }
}
