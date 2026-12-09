package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.i18n.DeStrings
import com.oppo.dynamicisland.core.i18n.EnUsStrings
import com.oppo.dynamicisland.core.i18n.ViStrings
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CalendarEventEntry
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.providers.alarm.IslandAlarmScheduler
import com.oppo.dynamicisland.providers.calendar.CalendarAgendaProvider
import com.oppo.dynamicisland.ui.overlay.formatIsoWeekBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.ZoneOffset

class CalendarAndLocaleTest {

    @Test
    fun findNextEventWithinTwoHours_picksOngoingOrUpcomingAndIgnoresAllDayOrFarEvents() {
        val now = 1_700_000_000_000L
        val hour = 3_600_000L

        val allDay = CalendarEventEntry(1L, "Holiday", now - hour, now + 10 * hour, allDay = true)
        val past = CalendarEventEntry(2L, "Finished", now - 2 * hour, now - 10_000L, allDay = false)
        val far = CalendarEventEntry(3L, "Evening Seminar", now + 3 * hour, now + 4 * hour, allDay = false)
        val soon = CalendarEventEntry(4L, "Algorithms Lecture", now + 45 * 60_000L, now + 2 * hour, allDay = false)
        val ongoing = CalendarEventEntry(5L, "German B1 Class", now - 20 * 60_000L, now + 40 * 60_000L, allDay = false)

        // Ongoing beats upcoming soon because startMs is earlier
        val foundWithOngoing = CalendarAgendaProvider.findNextEventWithinTwoHours(
            listOf(allDay, past, far, soon, ongoing),
            nowMs = now
        )
        assertEquals(5L, foundWithOngoing?.id)

        // Without ongoing, picks soonest within 2h
        val foundSoon = CalendarAgendaProvider.findNextEventWithinTwoHours(
            listOf(allDay, past, far, soon),
            nowMs = now
        )
        assertEquals(4L, foundSoon?.id)

        // When only all-day/past/far exist, returns null
        assertNull(
            CalendarAgendaProvider.findNextEventWithinTwoHours(
                listOf(allDay, past, far),
                nowMs = now
            )
        )
    }

    @Test
    fun formatIsoWeekBadge_usesLocalizedPrefixes() {
        assertTrue(formatIsoWeekBadge(AppLanguage.EN_US, 0).startsWith("W"))
        assertTrue(formatIsoWeekBadge(AppLanguage.VI, 0).startsWith("T"))
        assertTrue(formatIsoWeekBadge(AppLanguage.DE, 0).startsWith("KW"))
    }

    @Test
    fun appLanguage_resolvesAllThreeLocales() {
        assertEquals(AppLanguage.EN_US, AppLanguage.fromCode("en-US"))
        assertEquals(AppLanguage.VI, AppLanguage.fromCode("vi"))
        assertEquals(AppLanguage.DE, AppLanguage.fromCode("de-DE"))
        assertEquals(AppLanguage.EN_US, AppLanguage.fromCode(null))

        assertEquals(EnUsStrings, stringsFor(AppLanguage.EN_US))
        assertEquals(ViStrings, stringsFor(AppLanguage.VI))
        assertEquals(DeStrings, stringsFor(AppLanguage.DE))
    }

    @Test
    fun expandCustomEventsForDay_respectsOnceWeeklyAndDailyRecurrence() {
        val baseDate = LocalDate.of(2026, 12, 15)
        val baseEpoch = baseDate.toEpochDay()
        val onceExam = CustomCalendarEvent(
            id = 101L,
            title = "Giai tich 2",
            location = "C5-204",
            dateEpochDay = baseEpoch,
            startMinuteOfDay = 7 * 60 + 30,
            durationMinutes = 90,
            repeat = CustomEventRepeat.NONE,
            colorZoneIndex = 0
        )
        val weeklyLab = CustomCalendarEvent(
            id = 102L,
            title = "Thuc hanh Mang",
            location = "Lab B3",
            dateEpochDay = baseEpoch,
            startMinuteOfDay = 13 * 60 + 30,
            repeat = CustomEventRepeat.WEEKLY,
            colorZoneIndex = 5
        )
        val dailyReview = CustomCalendarEvent(
            id = 103L,
            title = "On tap 30p",
            location = "",
            dateEpochDay = baseEpoch,
            startMinuteOfDay = 20 * 60,
            repeat = CustomEventRepeat.DAILY,
            colorZoneIndex = 3
        )
        val all = listOf(onceExam, weeklyLab, dailyReview)

        // Day before: none should appear
        val before = CalendarAgendaProvider.expandCustomEventsForDay(all, baseEpoch - 1L, 0L, ZoneOffset.UTC)
        assertTrue(before.isEmpty())

        // Exact day: all 3 appear, custom flags & negative IDs set cleanly
        val onDay = CalendarAgendaProvider.expandCustomEventsForDay(all, baseEpoch, 0L, ZoneOffset.UTC)
        assertEquals(3, onDay.size)
        val examEntry = onDay.first { it.customEventId == 101L }
        assertEquals(-101L, examEntry.id)
        assertTrue(examEntry.isCustom)
        assertTrue(examEntry.hasExplicitEnd)
        assertEquals(90L * 60_000L, examEntry.endMs - examEntry.startMs)
        assertEquals("C5-204", examEntry.location)
        assertEquals(0, examEntry.customColorZone)

        // Next day (+1): only DAILY appears
        val nextDay = CalendarAgendaProvider.expandCustomEventsForDay(all, baseEpoch + 1L, 0L, ZoneOffset.UTC)
        assertEquals(listOf(103L), nextDay.map { it.customEventId })

        // Exactly +7 days: WEEKLY and DAILY appear, one-time exam does NOT repeat
        val nextWeek = CalendarAgendaProvider.expandCustomEventsForDay(all, baseEpoch + 7L, 0L, ZoneOffset.UTC)
        assertEquals(setOf(102L, 103L), nextWeek.map { it.customEventId }.toSet())
    }

    @Test
    fun alarmScheduler_computesExactNextTriggerForOnceAndWeekdays() {
        // Friday 2026-12-11 08:00 UTC
        val friMorning = ZonedDateTime.of(2026, 12, 11, 8, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()

        // One-time alarm for 09:30 -> same day Friday 09:30
        val sameDay = IslandAlarmScheduler.computeNextTriggerMillis(9, 30, 0, friMorning, ZoneOffset.UTC)
        val sameZdt = Instant.ofEpochMilli(sameDay).atZone(ZoneOffset.UTC)
        assertEquals(LocalDate.of(2026, 12, 11), sameZdt.toLocalDate())
        assertEquals(9, sameZdt.hour)
        assertEquals(30, sameZdt.minute)

        // One-time alarm for 07:00 (already passed) -> Saturday 07:00
        val tomorrow = IslandAlarmScheduler.computeNextTriggerMillis(7, 0, 0, friMorning, ZoneOffset.UTC)
        val tomZdt = Instant.ofEpochMilli(tomorrow).atZone(ZoneOffset.UTC)
        assertEquals(LocalDate.of(2026, 12, 12), tomZdt.toLocalDate())

        // Mon–Fri alarm (0b0011111) for 07:00 on Friday 08:00 -> skips Sat/Sun -> Monday Dec 14 07:00!
        val nextMon = IslandAlarmScheduler.computeNextTriggerMillis(7, 0, 0b0011111, friMorning, ZoneOffset.UTC)
        val monZdt = Instant.ofEpochMilli(nextMon).atZone(ZoneOffset.UTC)
        assertEquals(LocalDate.of(2026, 12, 14), monZdt.toLocalDate())
        assertEquals(7, monZdt.hour)
    }
}
