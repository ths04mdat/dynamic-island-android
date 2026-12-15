package com.oppo.dynamicisland

import android.app.Notification
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.core.net.HttpClientLite
import com.oppo.dynamicisland.providers.alarm.SystemAlarmBridge
import com.oppo.dynamicisland.providers.calendar.CalendarAgendaProvider
import com.oppo.dynamicisland.providers.media.LyricsProvider
import com.oppo.dynamicisland.providers.notification.NativeAlarmParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

class Gate2SyncAndAlarmTest {

    @Test
    fun calendarProvider_rruleAndColorKeyMappingAreAccurate() {
        assertNull(CalendarAgendaProvider.repeatToRrule(CustomEventRepeat.NONE))
        assertEquals("FREQ=DAILY", CalendarAgendaProvider.repeatToRrule(CustomEventRepeat.DAILY))
        assertEquals("FREQ=WEEKLY", CalendarAgendaProvider.repeatToRrule(CustomEventRepeat.WEEKLY))

        assertEquals(CustomEventRepeat.WEEKLY, CalendarAgendaProvider.rruleToRepeat("FREQ=WEEKLY;BYDAY=MO"))
        assertEquals(CustomEventRepeat.DAILY, CalendarAgendaProvider.rruleToRepeat("FREQ=DAILY"))
        assertEquals(CustomEventRepeat.NONE, CalendarAgendaProvider.rruleToRepeat(null))

        assertEquals(90, CalendarAgendaProvider.parseIsoDurationMinutes("PT1H30M"))
        assertEquals(45, CalendarAgendaProvider.parseIsoDurationMinutes("PT45M"))

        val palette = listOf(
            "1" to 0xFF7986CB.toInt(), // Lavender
            "2" to 0xFF33B679.toInt(), // Sage green
            "11" to 0xFFD50000.toInt() // Tomato red
        )
        assertEquals("2", CalendarAgendaProvider.pickClosestColorKey(0xFF40C080.toInt(), palette))
        assertEquals("11", CalendarAgendaProvider.pickClosestColorKey(0xFFE02020.toInt(), palette))

        val day = LocalDate.of(2026, 12, 15).toEpochDay()
        val (start, end) = CalendarAgendaProvider.computeEventWindowMillis(day, 7 * 60 + 30, 90, ZoneId.of("UTC"))
        assertEquals(90L * 60_000L, end - start)
    }

    @Test
    fun systemAlarmBridge_mapsRepeatMaskToCalendarDaysCorrectly() {
        assertTrue(SystemAlarmBridge.repeatMaskToCalendarDays(0).isEmpty())

        // Mon-Fri (bits 0..4) -> Calendar.MONDAY..FRIDAY
        val weekdays = SystemAlarmBridge.repeatMaskToCalendarDays(0b0011111)
        assertEquals(
            listOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY),
            weekdays
        )

        // Weekend (Sat=bit 5, Sun=bit 6)
        val weekend = SystemAlarmBridge.repeatMaskToCalendarDays(0b1100000)
        assertEquals(listOf(Calendar.SATURDAY, Calendar.SUNDAY), weekend)
    }

    @Test
    fun nativeAlarmParser_detectsRingingOppoClockAndIgnoresUpcomingOrMissed() {
        // Active ringing OPPO Clock alarm (Vietnamese)
        val parsed = NativeAlarmParser.parseRingingNotification(
            pkg = "com.coloros.alarmclock",
            category = Notification.CATEGORY_ALARM,
            hasFullScreenIntent = true,
            isOngoing = true,
            title = "Dậy đi thi",
            text = "06:30",
            actionTitles = listOf("Báo lại", "Tắt"),
            fallbackLabel = "Báo thức",
            fallbackNowText = "07:00"
        )
        assertNotNull(parsed)
        assertEquals("Dậy đi thi", parsed!!.label)
        assertEquals("06:30", parsed.timeText)
        assertEquals(1, parsed.dismissActionIndex)
        assertEquals(0, parsed.snoozeActionIndex)

        // Upcoming alarm reminder (no fullScreenIntent) MUST NOT trigger ringing P0
        val upcoming = NativeAlarmParser.parseRingingNotification(
            pkg = "com.coloros.alarmclock",
            category = Notification.CATEGORY_ALARM,
            hasFullScreenIntent = false,
            isOngoing = true,
            title = "Báo thức sắp tới",
            text = "06:30 • Dậy đi học",
            actionTitles = listOf("Bỏ qua"),
            fallbackLabel = "Báo thức",
            fallbackNowText = "06:15"
        )
        assertNull("Upcoming alarm preview must not trigger P0 ringing", upcoming)

        // Missed alarm notification MUST NOT trigger ringing P0
        val missed = NativeAlarmParser.parseRingingNotification(
            pkg = "com.google.android.deskclock",
            category = Notification.CATEGORY_ALARM,
            hasFullScreenIntent = false,
            isOngoing = false,
            title = "Missed alarm",
            text = "06:00",
            actionTitles = emptyList(),
            fallbackLabel = "Alarm",
            fallbackNowText = "06:20"
        )
        assertNull("Missed alarm must not trigger P0 ringing", missed)

        // Non-clock app without CATEGORY_ALARM is ignored
        assertFalse(
            NativeAlarmParser.isActivelyRingingAlarm(
                pkg = "com.zing.zalo",
                category = Notification.CATEGORY_MESSAGE,
                hasFullScreenIntent = false,
                isOngoing = false,
                title = "New message",
                text = "06:30",
                actionTitles = listOf("Reply")
            )
        )
    }

    @Test
    fun httpClientLite_retriesOnceOn5xxAndOpensCircuitOn429() {
        var now = 1_000_000L
        var calls = 0
        val client = HttpClientLite(
            clockMs = { now },
            sleepMs = { },
            transport = { url ->
                calls++
                when {
                    url.contains("flaky") && calls == 1 -> HttpClientLite.RawHttpResult(503)
                    url.contains("flaky") -> HttpClientLite.RawHttpResult(200, """{"ok":true}""")
                    url.contains("rate") -> HttpClientLite.RawHttpResult(429)
                    else -> HttpClientLite.RawHttpResult(404)
                }
            }
        )

        // Transient 503 retries once and succeeds
        val ok = client.get("https://flaky.example.com/test")
        assertTrue(ok is HttpClientLite.HttpResponse.Ok)
        assertEquals(2, calls)

        // 429 opens circuit immediately -> subsequent auto call short-circuits without network hit
        val callsBefore429 = calls
        val rate1 = client.get("https://rate.example.com/api")
        assertTrue(rate1 is HttpClientLite.HttpResponse.NetworkError && rate1.circuitOpen)
        assertEquals(callsBefore429 + 1, calls)

        val rate2 = client.get("https://rate.example.com/api")
        assertTrue(rate2 is HttpClientLite.HttpResponse.NetworkError && rate2.circuitOpen)
        assertEquals("Open circuit must short-circuit without transport call", callsBefore429 + 1, calls)

        // Manual retry bypasses open circuit immediately
        client.get("https://rate.example.com/api", bypassCircuitBreaker = true)
        assertEquals(callsBefore429 + 2, calls)

        // 404 never retries
        val callsBefore404 = calls
        val nf = client.get("https://nf.example.com/missing")
        assertTrue(nf is HttpClientLite.HttpResponse.NotFound)
        assertEquals(callsBefore404 + 1, calls)
    }

    @Test
    fun lyricsProvider_persistsPerTrackOffsetInMemoryAndResetsCleanly() {
        val provider = LyricsProvider(context = null)
        val keyA = provider.buildTrackKey("Midnight City", "M83")
        val keyB = provider.buildTrackKey("Nơi Này Có Anh", "Sơn Tùng M-TP")

        assertEquals(0L, provider.getTrackOffsetMs(keyA))
        provider.saveTrackOffsetMs(keyA, -1_500L)
        provider.saveTrackOffsetMs(keyB, 1_000L)

        assertEquals(-1_500L, provider.getTrackOffsetMs(keyA))
        assertEquals(1_000L, provider.getTrackOffsetMs(keyB))

        // Resetting to 0 removes offset cleanly
        provider.saveTrackOffsetMs(keyA, 0L)
        assertEquals(0L, provider.getTrackOffsetMs(keyA))
        assertEquals(1_000L, provider.getTrackOffsetMs(keyB))
    }
}
