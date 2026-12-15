package com.oppo.dynamicisland

import android.app.Notification
import com.oppo.dynamicisland.core.model.WeatherCondition
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.providers.tools.WeatherProvider
import com.oppo.dynamicisland.service.IslandNotificationService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Gate1FixesTest {

    @Test
    fun clockNotificationGuard_excludesRingingAndUpcomingAlarmsFromStopwatch() {
        // BUG-01: OPPO Clock ringing alarm must NEVER become a P2 Stopwatch
        assertFalse(
            IslandNotificationService.shouldTreatClockNotificationAsLiveTimer(
                pkg = "com.coloros.alarmclock",
                category = Notification.CATEGORY_ALARM,
                isOngoing = true,
                usesChronometer = false
            )
        )
        // Upcoming alarm banner without chronometer must also be excluded
        assertFalse(
            IslandNotificationService.shouldTreatClockNotificationAsLiveTimer(
                pkg = "com.coloros.alarmclock",
                category = null,
                isOngoing = true,
                usesChronometer = false
            )
        )
        // Genuine OPPO Clock countdown/stopwatch with chronometer MUST still pass
        assertTrue(
            IslandNotificationService.shouldTreatClockNotificationAsLiveTimer(
                pkg = "com.coloros.alarmclock",
                category = Notification.CATEGORY_PROGRESS,
                isOngoing = true,
                usesChronometer = true
            )
        )
        // ColorOS Sound Recorder ongoing recording MUST still pass even without chronometer
        assertTrue(
            IslandNotificationService.shouldTreatClockNotificationAsLiveTimer(
                pkg = "com.coloros.soundrecorder",
                category = null,
                isOngoing = true,
                usesChronometer = false
            )
        )
        // Non-ongoing notifications never enter live timer
        assertFalse(
            IslandNotificationService.shouldTreatClockNotificationAsLiveTimer(
                pkg = "com.coloros.soundrecorder",
                category = null,
                isOngoing = false,
                usesChronometer = true
            )
        )
    }

    @Test
    fun weatherParser_distinguishesVietnameseDrizzleFromRain() {
        // BUG-03: "mưa phùn" must classify as DRIZZLE, not RAIN
        val drizzle = WeatherProvider.parseTempAndCondition("24°C Mưa phùn nhẹ", hourOfDay = 9)
        assertNotNull(drizzle)
        assertEquals(24, drizzle!!.first)
        assertEquals(WeatherCondition.DRIZZLE, drizzle.second)

        val rain = WeatherProvider.parseTempAndCondition("28°C Mưa rào to", hourOfDay = 14)
        assertNotNull(rain)
        assertEquals(28, rain!!.first)
        assertEquals(WeatherCondition.RAIN, rain.second)

        val storm = WeatherProvider.parseTempAndCondition("30°C Có dông", hourOfDay = 16)
        assertEquals(WeatherCondition.STORM, storm?.second)

        val clearNight = WeatherProvider.parseTempAndCondition("22°C Quang đãng", hourOfDay = 21)
        assertEquals(WeatherCondition.CLEAR_NIGHT, clearNight?.second)
    }

    @Test
    fun islandLogger_capsRingBufferAndRedactsPii() {
        IslandLogger.clear()
        for (i in 1..120) {
            IslandLogger.warn("TestTag", "Event #$i for alice@example.com otp 482910")
        }
        assertEquals(100, IslandLogger.entryCount())
        val first = IslandLogger.snapshot().first()
        assertTrue("Oldest entries should be evicted, got ${first.message}", first.message.contains("#21"))
        assertFalse(first.message.contains("alice@example.com"))
        assertFalse(first.message.contains("482910"))
        assertTrue(first.message.contains("<redacted-email>"))
        assertTrue(first.message.contains("<redacted-num>"))

        val report = IslandLogger.exportDiagnosticReport(versionName = "4.4.5", versionCode = 45)
        assertTrue(report.contains("v4.4.5 (45)"))
        assertTrue(report.contains("Entries: 100/100"))
        IslandLogger.clear()
    }
}
