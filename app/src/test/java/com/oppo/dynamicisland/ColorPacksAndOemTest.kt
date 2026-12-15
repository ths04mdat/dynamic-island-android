package com.oppo.dynamicisland

import android.os.BatteryManager
import androidx.compose.ui.graphics.Color
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.core.model.resolveEffectiveQuickControlSlots
import com.oppo.dynamicisland.core.util.DeviceOemProfile
import com.oppo.dynamicisland.providers.system.SystemEventReceiver
import com.oppo.dynamicisland.service.OverlayWindowHost
import com.oppo.dynamicisland.ui.theme.SemanticZone
import com.oppo.dynamicisland.ui.theme.allNineZoneColors
import com.oppo.dynamicisland.ui.theme.blendColor
import com.oppo.dynamicisland.ui.theme.colorFor
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.theme.resolveOverlayZonePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ColorPacksAndOemTest {

    private fun relativeLuminance(c: Color): Double {
        fun channel(v: Float): Double =
            if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = relativeLuminance(a)
        val l2 = relativeLuminance(b)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun allSixColorPacks_meetWcagAaTextContrastInDarkAndLight() {
        for (pack in AppColorPack.entries) {
            for (dark in listOf(true, false)) {
                val pal = resolveAppZonePalette(pack, dark)
                assertEquals(dark, pal.isDark)
                val primaryOnSurface = contrastRatio(pal.textPrimary, pal.surface)
                val primaryOnBg = contrastRatio(pal.textPrimary, pal.bg)
                assertTrue(
                    "Pack=$pack dark=$dark textPrimary/surface contrast=$primaryOnSurface < 4.5",
                    primaryOnSurface >= 4.5
                )
                assertTrue(
                    "Pack=$pack dark=$dark textPrimary/bg contrast=$primaryOnBg < 4.5",
                    primaryOnBg >= 4.5
                )
            }
            val overlay = resolveOverlayZonePalette(pack)
            assertTrue("Overlay palette for $pack must stay dark AMOLED", overlay.isDark)
        }
    }

    @Test
    fun computeCutoutCenterOffsetXDp_handlesCenteredAndOffCenterCameras() {
        // OPPO A6 Pro 5G centered punch-hole: Rect(503..577) on 1080px @ density 3.0 -> 0dp
        assertEquals(
            0f,
            DeviceOemProfile.computeCutoutCenterOffsetXDp(503, 577, 1080, 3.0f),
            0.001f
        )
        // Left-corner punch-hole camera on 360dp screen with 112dp pill:
        // center=25.3dp -> delta=-154.7dp -> clamped dynamically to -(180 - 56 - 8) = -116dp (NOT stuck at -40dp!)
        val leftOffset = DeviceOemProfile.computeCutoutCenterOffsetXDp(36, 116, 1080, 3.0f, pillWidthDp = 112f)
        assertEquals(-116f, leftOffset, 0.5f)

        // Right-corner punch-hole camera mirrors symmetrically to +116dp
        val rightOffset = DeviceOemProfile.computeCutoutCenterOffsetXDp(964, 1044, 1080, 3.0f, pillWidthDp = 112f)
        assertEquals(116f, rightOffset, 0.5f)
    }

    @Test
    fun resolveEffectiveQuickControlSlots_adaptsSafelyInBankingSafeMode() {
        val configured = listOf(
            QuickControlAction.TORCH,
            QuickControlAction.SCREENSHOT,
            QuickControlAction.CALCULATOR,
            QuickControlAction.LOCK_SCREEN
        )

        val fullMode = resolveEffectiveQuickControlSlots(configured, accessibilityConnected = true)
        assertEquals(configured, fullMode)

        val bankingSafe = resolveEffectiveQuickControlSlots(configured, accessibilityConnected = false)
        assertEquals(4, bankingSafe.size)
        assertFalse(bankingSafe.any { it.requiresAccessibility })
        assertTrue(QuickControlAction.TORCH in bankingSafe)
        assertTrue(QuickControlAction.CALCULATOR in bankingSafe)
    }

    @Test
    fun walletNfcTapMatcher_matchesTransitAndExcludesUnrelatedApps() {
        assertTrue(OverlayWindowHost.isWalletNfcTapComponent("com.android.nfc", "com.android.nfc.Tap"))
        assertTrue(OverlayWindowHost.isWalletNfcTapComponent("com.google.android.gms", "com.google.android.gms.tapandpay.tap.TapActivity"))
        assertTrue(OverlayWindowHost.isWalletNfcTapComponent("com.google.android.apps.walletnfcrel", "WalletTapActivity"))
        assertFalse(OverlayWindowHost.isWalletNfcTapComponent("com.spotify.music", "MainActivity"))
        assertFalse(OverlayWindowHost.isWalletNfcTapComponent("com.google.android.gms", "com.google.android.gms.auth.LoginActivity"))
    }

    @Test
    fun superVoocClassifier_detectsVendorVoocNegotiatedPdAndSlowUsbProperly() {
        // OPPO SuperVOOC 80W via Oplus vendor hint + dual-cell current
        val vooc = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 52,
            pluggedType = BatteryManager.BATTERY_PLUGGED_AC,
            voltageMv = 4350,
            rawCurrentNow = -5_200_000,
            vendorVoocHint = true
        )
        assertTrue(vooc.isSuperVooc)
        assertTrue((vooc.estimatedWatts ?: 0f) >= 40f)

        // Negotiated high-wattage PD/VOOC via Android max_charging_current/voltage even before current ramps
        val negotiated = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 40,
            pluggedType = BatteryManager.BATTERY_PLUGGED_AC,
            voltageMv = 4200,
            rawCurrentNow = 900_000,
            maxChargingCurrentUa = 4_000_000,
            maxChargingVoltageUv = 9_000_000,
            vendorVoocHint = false
        )
        assertTrue(negotiated.isSuperVooc)
        assertEquals(36f, negotiated.estimatedWatts ?: 0f, 0.5f)

        // Slow PC USB charging (5V 0.5A = 2.5W) must NOT trigger SuperVOOC
        val slowUsb = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 60,
            pluggedType = BatteryManager.BATTERY_PLUGGED_USB,
            voltageMv = 4150,
            rawCurrentNow = 500_000,
            vendorVoocHint = false
        )
        assertFalse(slowUsb.isSuperVooc)
        assertFalse(slowUsb.isFastCharging)
    }

    @Test
    fun nineSemanticZones_mapCleanlyAcrossAllPacksAndGlassBlendPreservesContrast() {
        assertEquals(9, SemanticZone.entries.size)
        for (pack in AppColorPack.entries) {
            for (dark in listOf(true, false)) {
                val pal = resolveAppZonePalette(pack, dark)
                val allNine = pal.allNineZoneColors()
                assertEquals(9, allNine.size)
                SemanticZone.entries.forEachIndexed { idx, zone ->
                    assertEquals(idx, zone.index)
                    assertEquals(allNine[idx], pal.colorFor(zone))
                }
                // Verify elevated Liquid Glass card surface still satisfies WCAG AA >= 4.5:1 for primary text
                val elevatedTop = blendColor(
                    base = if (dark) pal.surface else Color.White,
                    overlay = pal.z1System,
                    ratio = if (dark) 0.11f else 0.06f
                )
                val glassContrast = contrastRatio(pal.textPrimary, elevatedTop)
                assertTrue(
                    "Pack=$pack dark=$dark LiquidGlass elevated contrast=$glassContrast < 4.5",
                    glassContrast >= 4.5
                )
            }
        }
    }
}
