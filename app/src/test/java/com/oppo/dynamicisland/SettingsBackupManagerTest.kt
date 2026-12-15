package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppFontPreset
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.AppThemeMode
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.core.model.IdlePillInfoMode
import com.oppo.dynamicisland.core.model.IslandAlarm
import com.oppo.dynamicisland.core.model.IslandCalibration
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.core.model.ScreenCalibrationProfile
import com.oppo.dynamicisland.core.settings.SettingsBackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsBackupManagerTest {

    @Test
    fun exportAndImport_roundTripsFullPreferencesAccurately() {
        val original = IslandPreferences(
            masterEnabled = true,
            overlayHostMode = OverlayHostMode.BANKING_SAFE,
            bankingAutoResumeMinutes = 5,
            appLanguage = AppLanguage.DE,
            appThemeMode = AppThemeMode.LIGHT,
            appColorPack = AppColorPack.ROSE_PINE,
            appFontPreset = AppFontPreset.BE_VIETNAM_PRO,
            powerMode = PowerMode.BALANCED,
            expandedAutoCollapseSec = 15,
            alwaysOnPill = true,
            showNetworkSpeedOnIdlePill = true,
            idlePillInfoMode = IdlePillInfoMode.CLOCK_AND_BATTERY,
            quickControlSlots = listOf(
                QuickControlAction.TORCH,
                QuickControlAction.POMODORO,
                QuickControlAction.SLEEP_TIMER,
                QuickControlAction.BANKING_PAUSE
            ),
            chargeLimitAlertPct = 85,
            weatherEnabled = true,
            weatherUseDeviceLocation = false,
            weatherCityName = "Berlin",
            weatherCityLat = 52.52f,
            weatherCityLon = 13.405f,
            pomodoroFocusMin = 50,
            pomodoroBreakMin = 10,
            pomodoroFocusMuteEnabled = true,
            quickStudyPinText = "E = mc^2 • Room B204",
            quickStudyPinEnabled = true,
            customCalendarEvents = listOf(
                CustomCalendarEvent(
                    id = 555L,
                    title = "Kinh te vi mo",
                    location = "Hoi truong A",
                    dateEpochDay = 20_800L,
                    startMinuteOfDay = 9 * 60 + 30,
                    durationMinutes = 120,
                    repeat = CustomEventRepeat.NONE,
                    colorZoneIndex = 2
                )
            ),
            customAlarms = listOf(
                IslandAlarm(
                    id = 777L,
                    label = "Day di thi",
                    hour = 6,
                    minute = 15,
                    repeatDaysMask = 0b0011111,
                    ringtoneUri = "content://media/internal/audio/media/12",
                    ringtoneTitle = "Sunrise",
                    vibrate = true,
                    enabled = true
                )
            ),
            ambientGlowIntensity = 1.25f,
            marqueeSpeedDp = 42f,
            lyricsTwoLineMode = true,
            ghostModeEnabled = true,
            quickLaunchPackages = listOf("com.spotify.music", "com.zing.zalo"),
            hiddenInAppPackages = setOf("com.garena.game.kgvn"),
            calibration = IslandCalibration(
                home = ScreenCalibrationProfile(idleOffsetXDp = -112f, idleOffsetYDp = 12f, idleWidthDp = 126f, expandedHeightDp = 210f),
                lock = ScreenCalibrationProfile(idleOffsetYDp = 18f, splitBubbleOnLeft = true, splitBubbleSizeDp = 38f),
                springDamping = 0.94f,
                springStiffness = 520f
            )
        )

        val json = SettingsBackupManager.exportToJson(original)
        val restored = SettingsBackupManager.importFromJson(json).getOrThrow()

        assertEquals(original.appLanguage, restored.appLanguage)
        assertEquals(original.appThemeMode, restored.appThemeMode)
        assertEquals(original.appColorPack, restored.appColorPack)
        assertEquals(original.appFontPreset, restored.appFontPreset)
        assertEquals(original.bankingAutoResumeMinutes, restored.bankingAutoResumeMinutes)
        assertEquals(original.idlePillInfoMode, restored.idlePillInfoMode)
        assertEquals(original.quickControlSlots, restored.quickControlSlots)
        assertEquals(original.chargeLimitAlertPct, restored.chargeLimitAlertPct)
        assertEquals(original.weatherCityName, restored.weatherCityName)
        assertEquals(original.pomodoroFocusMin, restored.pomodoroFocusMin)
        assertEquals(original.pomodoroBreakMin, restored.pomodoroBreakMin)
        assertEquals(original.quickStudyPinText, restored.quickStudyPinText)
        assertEquals(original.quickStudyPinEnabled, restored.quickStudyPinEnabled)
        assertEquals(original.customCalendarEvents, restored.customCalendarEvents)
        assertEquals(original.customAlarms, restored.customAlarms)
        assertEquals(original.quickLaunchPackages, restored.quickLaunchPackages)
        assertEquals(original.hiddenInAppPackages, restored.hiddenInAppPackages)
        assertEquals(original.calibration.home.idleOffsetXDp, restored.calibration.home.idleOffsetXDp, 0.01f)
        assertEquals(original.calibration.home.idleWidthDp, restored.calibration.home.idleWidthDp, 0.01f)
        assertEquals(original.calibration.lock.splitBubbleOnLeft, restored.calibration.lock.splitBubbleOnLeft)
        assertEquals(original.calibration.springDamping, restored.calibration.springDamping, 0.01f)
        assertTrue(restored.onboardingCompleted)
    }

    @Test
    fun importFromJson_clampsOutOfRangeValuesSafely() {
        val raw = """
            {
              "schemaVersion": 1,
              "pomodoroFocusMin": 999,
              "pomodoroBreakMin": -5,
              "chargeLimitAlertPct": 40,
              "expandedAutoCollapseSec": 999,
              "calibration": {
                "springDamping": 5.0,
                "springStiffness": 10.0,
                "home": { "idleWidthDp": 999.0, "idleOffsetXDp": -500.0 }
              }
            }
        """.trimIndent()

        val restored = SettingsBackupManager.importFromJson(raw).getOrThrow()
        assertEquals(120, restored.pomodoroFocusMin)
        assertEquals(1, restored.pomodoroBreakMin)
        assertEquals(75, restored.chargeLimitAlertPct)
        assertEquals(60, restored.expandedAutoCollapseSec)
        assertEquals(1.0f, restored.calibration.springDamping, 0.001f)
        assertEquals(260f, restored.calibration.springStiffness, 0.001f)
        assertEquals(240f, restored.calibration.home.idleWidthDp, 0.001f)
        assertEquals(-200f, restored.calibration.home.idleOffsetXDp, 0.001f)
    }

    @Test
    fun importFromJson_rejectsMalformedOrMissingSchema() {
        assertTrue(SettingsBackupManager.importFromJson("{not json").isFailure)
        assertTrue(SettingsBackupManager.importFromJson("""{"foo": "bar"}""").isFailure)
    }
}
