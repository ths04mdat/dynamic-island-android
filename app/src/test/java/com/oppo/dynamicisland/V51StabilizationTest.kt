package com.oppo.dynamicisland

import android.os.BatteryManager
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.IDLE_BORDER_OFF
import com.oppo.dynamicisland.core.model.IDLE_BORDER_RAINBOW
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.settings.SettingsBackupManager
import com.oppo.dynamicisland.providers.notification.NotificationSensitivityPolicy
import com.oppo.dynamicisland.providers.system.SystemEventReceiver
import com.oppo.dynamicisland.ui.overlay.formatRelativeNotificationTime
import com.oppo.dynamicisland.ui.theme.rainbowSpectrum
import com.oppo.dynamicisland.ui.theme.resolveOverlayZonePalette
import com.oppo.dynamicisland.ui.theme.zoneColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V51StabilizationTest {

    @Test
    fun compactWidth_honorsUserSliderForCallAndTimerWithout218Floor() {
        assertEquals(142f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(142f, isSplitDual = false), 0.01f)
        assertEquals(84f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(60f, isSplitDual = false), 0.01f)
        assertEquals(248f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(300f, isSplitDual = true), 0.01f)
        assertTrue(IslandOverlayLayoutPolicy.isCompactCallNarrow(160f, isSplitDual = false))
        assertFalse(IslandOverlayLayoutPolicy.isCompactCallNarrow(210f, isSplitDual = false))
        assertTrue(IslandOverlayLayoutPolicy.isCompactCallNarrow(220f, isSplitDual = true))
        assertTrue(IslandOverlayLayoutPolicy.isCompactTimerNarrow(170f, isSplitDual = false))
        assertTrue(IslandOverlayLayoutPolicy.isCompactDownloadNarrow(170f, isSplitDual = false))
        assertFalse(IslandOverlayLayoutPolicy.isCompactDownloadNarrow(200f, isSplitDual = false))
        assertTrue(IslandOverlayLayoutPolicy.isCompactDownloadNarrow(210f, isSplitDual = true))
        assertTrue(IslandOverlayLayoutPolicy.isCompactNotificationMinimal(175f))
        assertFalse(IslandOverlayLayoutPolicy.isCompactNotificationMinimal(220f))
    }

    @Test
    fun micPrivacyFilter_ignoresSilencedMutedAndSuppressesDuringCall() {
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = true, clientSilencedFlags = listOf(false)))
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = listOf(true, true)))
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = emptyList()))
        assertTrue(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = listOf(true, false)))

        val meetCall = CallIslandItem(
            id = "call_meet",
            sourcePackage = "com.google.android.apps.meetings",
            notificationKey = "k1",
            appName = "Meet",
            callerName = "Your video call",
            statusText = "Tap to return",
            isOngoing = true,
            hasMuteAction = false
        )
        assertFalse(IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(isMicInUse = true, primaryItem = meetCall))
        assertTrue(IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(isMicInUse = true, primaryItem = null))
        assertTrue(
            IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(
                isMicInUse = true,
                primaryItem = MediaIslandItem(
                    id = "m",
                    sourcePackage = "p",
                    appName = "A",
                    title = "T",
                    artist = "R",
                    isPlaying = true
                )
            )
        )
    }

    @Test
    fun sensitivityPolicy_doesNotFalseMaskMessengerE2eeOrLockscreenPlaceholders() {
        assertFalse(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.facebook.orca",
                sensitivePackages = emptySet(),
                extraFlags = mapOf("is_encrypted" to true, "e2ee_encrypted" to true, "sensitive_content" to true),
                publicVersionText = "Sensitive notification content hidden"
            )
        )
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.facebook.orca",
                sensitivePackages = setOf("com.facebook.orca"),
                extraFlags = emptyMap(),
                publicVersionText = ""
            )
        )
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.zing.zalo",
                sensitivePackages = emptySet(),
                extraFlags = mapOf("oplus_applock_hide" to true),
                publicVersionText = ""
            )
        )
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.zing.zalo",
                sensitivePackages = emptySet(),
                extraFlags = emptyMap(),
                publicVersionText = "Ứng dụng bị khóa"
            )
        )
    }

    @Test
    fun chargingMetrics_extractsVoltageTemperatureAndCurrentSafely() {
        val m = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 64,
            pluggedType = BatteryManager.BATTERY_PLUGGED_AC,
            voltageMv = 3920,
            rawCurrentNow = 4_200_000,
            temperatureTenthsC = 365,
            vendorVoocHint = true
        )
        assertEquals(3.92f, m.voltageVolts!!, 0.01f)
        assertEquals(36.5f, m.temperatureC!!, 0.05f)
        assertEquals(4.2f, m.currentAmps!!, 0.05f)

        val missing = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 50,
            pluggedType = BatteryManager.BATTERY_PLUGGED_USB,
            voltageMv = 0,
            rawCurrentNow = 0,
            temperatureTenthsC = 0
        )
        assertNull(missing.voltageVolts)
        assertNull(missing.temperatureC)
        assertNull(missing.currentAmps)
    }

    @Test
    fun relativeNotificationTime_formatsNowMinutesAndHoursAcrossLocales() {
        val now = 1_700_000_000_000L
        assertEquals("Now", formatRelativeNotificationTime(now - 20_000L, now, AppLanguage.EN_US))
        assertEquals("Vừa xong", formatRelativeNotificationTime(now - 20_000L, now, AppLanguage.VI))
        assertEquals("Jetzt", formatRelativeNotificationTime(now - 20_000L, now, AppLanguage.DE))

        assertEquals("5m", formatRelativeNotificationTime(now - 5 * 60_000L, now, AppLanguage.EN_US))
        assertEquals("5p", formatRelativeNotificationTime(now - 5 * 60_000L, now, AppLanguage.VI))
        assertEquals("5 Min.", formatRelativeNotificationTime(now - 5 * 60_000L, now, AppLanguage.DE))

        assertEquals("2h", formatRelativeNotificationTime(now - 2 * 3_600_000L, now, AppLanguage.EN_US))
        assertEquals("2g", formatRelativeNotificationTime(now - 2 * 3_600_000L, now, AppLanguage.VI))
        assertEquals("2 Std.", formatRelativeNotificationTime(now - 2 * 3_600_000L, now, AppLanguage.DE))
    }

    @Test
    fun permissionsChecklist_numberedSequentiallyOneToEightAcrossAllLocales() {
        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            val ordered = listOf(
                s.permRestrictedTitle,
                s.permNotifTitle,
                s.permBatteryTitle,
                s.permBluetoothTitle,
                s.permBrightnessTitle,
                s.permCalendarTitle,
                s.permLocationTitle,
                s.permUsageNfcTitle
            )
            ordered.forEachIndexed { idx, title ->
                assertTrue("Expected '${idx + 1}. ' prefix for $lang: $title", title.startsWith("${idx + 1}. "))
            }
            assertFalse("permAccessibilityTitle should not carry stale '2. ' prefix for $lang", s.permAccessibilityTitle.startsWith("2. "))
        }
    }

    @Test
    fun reviewFix_appLockKeyPreFilterSkipsNormalAndEncryptedKeys() {
        assertFalse(NotificationSensitivityPolicy.isAppLockExtraKey("android.largeIcon"))
        assertFalse(NotificationSensitivityPolicy.isAppLockExtraKey("is_encrypted"))
        assertFalse(NotificationSensitivityPolicy.isAppLockExtraKey("sensitive_content"))
        assertTrue(NotificationSensitivityPolicy.isAppLockExtraKey("oplus_applock_hide"))
        assertTrue(NotificationSensitivityPolicy.isAppLockExtraKey("coloros_hide_content"))
    }

    @Test
    fun reviewFix_splitDualWidthRespectsScreenBudgetAndNarrowPaddingTightens() {
        // Large bubble+gap (84dp each side -> 168dp total): 356 - 168 = 188dp max primary width
        assertEquals(
            188f,
            IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(
                profileCompactWidthDp = 248f,
                isSplitDual = true,
                sideReserveDp = 84f
            ),
            0.01f
        )
        // Narrow pill below 140dp tightens horizontal padding so tabular timer fits around cutout
        assertEquals(7f, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(124f), 0.01f)
        assertEquals(11f, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(190f), 0.01f)
        assertTrue(IslandOverlayLayoutPolicy.isCompactPercentageNarrow(170f))
        assertFalse(IslandOverlayLayoutPolicy.isCompactPercentageNarrow(210f))
        assertEquals(9f, IslandOverlayLayoutPolicy.resolveIdleHorizontalPadDp(182f), 0.01f)
        assertEquals(7f, IslandOverlayLayoutPolicy.resolveIdleHorizontalPadDp(145f), 0.01f)
    }

    @Test
    fun notificationDuration_defaultsToOneSecondAndRoundTripsBackup() {
        val defaults = IslandPreferences()
        assertEquals(1000, defaults.notificationDurationMs)

        val custom = defaults.copy(notificationDurationMs = 2000)
        val json = SettingsBackupManager.exportToJson(custom)
        val restored = SettingsBackupManager.importFromJson(json).getOrThrow()
        assertEquals(2000, restored.notificationDurationMs)

        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            assertTrue(s.notifDurationTitle.isNotBlank())
            assertTrue(s.notifDurationDesc.isNotBlank())
        }
    }

    @Test
    fun idleBorderCustomization_defaultsRoundTripsAndExposesPackColorsAndRainbow() {
        val defaults = IslandPreferences()
        assertEquals(0, defaults.idleBorderColorMode)
        assertEquals(0.9f, defaults.idleBorderWidthDp, 0.01f)
        assertEquals(0.45f, defaults.idleBorderBrightness, 0.01f)
        assertFalse(defaults.idleBorderRainbowAnimated)

        val custom = defaults.copy(
            idleBorderColorMode = IDLE_BORDER_RAINBOW,
            idleBorderWidthDp = 1.8f,
            idleBorderBrightness = 0.85f,
            idleBorderRainbowAnimated = true
        )
        val json = SettingsBackupManager.exportToJson(custom)
        val restored = SettingsBackupManager.importFromJson(json).getOrThrow()
        assertEquals(IDLE_BORDER_RAINBOW, restored.idleBorderColorMode)
        assertEquals(1.8f, restored.idleBorderWidthDp, 0.01f)
        assertEquals(0.85f, restored.idleBorderBrightness, 0.01f)
        assertTrue(restored.idleBorderRainbowAnimated)

        for (pack in AppColorPack.entries) {
            val palette = resolveOverlayZonePalette(pack)
            assertEquals(9, palette.zoneColors().size)
            assertEquals(7, palette.rainbowSpectrum().size)
        }
        assertEquals(-1, IDLE_BORDER_OFF)
        assertEquals(9, IDLE_BORDER_RAINBOW)

        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            assertTrue(s.idleBorderTitle.isNotBlank())
            assertTrue(s.idleBorderWidthLabel.isNotBlank())
            assertTrue(s.idleBorderBrightnessLabel.isNotBlank())
            assertTrue(s.idleBorderRainbowAnimTitle.isNotBlank())
        }
    }
}
