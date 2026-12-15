package com.oppo.dynamicisland.providers.calendar

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.oppo.dynamicisland.core.model.CalendarDayAgenda
import com.oppo.dynamicisland.core.model.CalendarEventEntry
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.core.util.IslandLogger
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.TimeZone

data class WritableCalendarInfo(
    val id: Long,
    val displayName: String,
    val accountName: String,
    val accountType: String,
    val color: Int,
    val isPrimary: Boolean
)

data class SystemCalendarEventInput(
    val calendarId: Long,
    val title: String,
    val location: String,
    val dateEpochDay: Long,
    val startMinuteOfDay: Int,
    val durationMinutes: Int,
    val repeat: CustomEventRepeat = CustomEventRepeat.NONE,
    val preferredColorArgb: Int? = null,
    val reminderMinutes: Int = 15
)

data class SystemEventEditDraft(
    val eventId: Long,
    val calendarId: Long,
    val title: String,
    val location: String,
    val dateEpochDay: Long,
    val startMinuteOfDay: Int,
    val durationMinutes: Int,
    val repeat: CustomEventRepeat,
    val hasRecurrence: Boolean
)

/**
 * Zero-polling on-demand reader & Google Calendar writer (v4.5.0 Gate 2):
 * - Reads synced Google Calendar / Android Calendar via CalendarContract.Instances (~5ms local IPC).
 * - Writes, updates, and deletes events directly in Google Calendar via CalendarContract.Events +
 *   CalendarContract.Reminders (Android SyncAdapter pushes to cloud with 0 OAuth / 0 extra deps).
 * - Provides zero-permission Intent.ACTION_INSERT fallback whenever WRITE_CALENDAR is not granted.
 */
class CalendarAgendaProvider(private val context: Context) {

    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasWriteCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Lists all visible writable calendars (prioritizing primary Google Calendar accounts).
     */
    fun getWritableCalendars(): List<WritableCalendarInfo> {
        if (!hasCalendarPermission()) return emptyList()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.ACCOUNT_TYPE,
            CalendarContract.Calendars.CALENDAR_COLOR,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
            CalendarContract.Calendars.VISIBLE,
            CalendarContract.Calendars.IS_PRIMARY
        )
        val result = mutableListOf<WritableCalendarInfo>()
        try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ? AND ${CalendarContract.Calendars.VISIBLE} = 1",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val acctIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
                val typeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
                val colorIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_COLOR)
                val primaryIdx = cursor.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)

                while (cursor.moveToNext()) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                    val displayName = (if (nameIdx >= 0) cursor.getString(nameIdx) else null)?.trim().orEmpty()
                    val accountName = (if (acctIdx >= 0) cursor.getString(acctIdx) else null)?.trim().orEmpty()
                    val accountType = (if (typeIdx >= 0) cursor.getString(typeIdx) else null)?.trim().orEmpty()
                    val color = if (colorIdx >= 0) cursor.getInt(colorIdx) else 0xFF8FD3FE.toInt()
                    val isPrimary = (if (primaryIdx >= 0) cursor.getInt(primaryIdx) else 0) == 1 ||
                        (displayName.equals(accountName, ignoreCase = true) && accountName.contains("@"))

                    result.add(
                        WritableCalendarInfo(
                            id = id,
                            displayName = displayName.ifBlank { accountName.ifBlank { "Calendar #$id" } },
                            accountName = accountName,
                            accountType = accountType,
                            color = if (color != 0) color else 0xFF8FD3FE.toInt(),
                            isPrimary = isPrimary
                        )
                    )
                }
            }
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Query writable calendars failed", e)
        }
        return result.sortedWith(
            compareByDescending<WritableCalendarInfo> { it.isPrimary }
                .thenByDescending { it.accountType.equals("com.google", ignoreCase = true) }
                .thenBy { it.displayName.lowercase() }
        )
    }

    /**
     * Inserts a new event directly into Google Calendar / Android CalendarProvider (plus optional alert reminder).
     */
    fun insertSystemEvent(input: SystemCalendarEventInput): Long? {
        if (!hasWriteCalendarPermission()) return null
        val cleanTitle = input.title.trim()
        if (cleanTitle.isEmpty()) return null

        val targetCalendar = getWritableCalendars().firstOrNull { it.id == input.calendarId }
            ?: getWritableCalendars().firstOrNull()
            ?: return null

        val zoneId = ZoneId.systemDefault()
        val (startMs, endMs) = computeEventWindowMillis(
            dateEpochDay = input.dateEpochDay,
            startMinuteOfDay = input.startMinuteOfDay,
            durationMinutes = input.durationMinutes,
            zoneId = zoneId
        )
        val rrule = repeatToRrule(input.repeat)
        val safeDurationMin = input.durationMinutes.coerceIn(5, 720)

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, targetCalendar.id)
            put(CalendarContract.Events.TITLE, cleanTitle)
            if (input.location.isNotBlank()) {
                put(CalendarContract.Events.EVENT_LOCATION, input.location.trim())
            }
            put(CalendarContract.Events.DTSTART, startMs)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            if (rrule != null) {
                // RFC 5545 / Android CalendarProvider requires DURATION (not DTEND) for recurring events.
                put(CalendarContract.Events.RRULE, rrule)
                put(CalendarContract.Events.DURATION, "PT${safeDurationMin}M")
            } else {
                put(CalendarContract.Events.DTEND, endMs)
            }
            if (input.preferredColorArgb != null) {
                val colorKey = resolveCalendarColorKey(
                    accountName = targetCalendar.accountName,
                    accountType = targetCalendar.accountType,
                    preferredArgb = input.preferredColorArgb
                )
                if (colorKey != null) {
                    put(CalendarContract.Events.EVENT_COLOR_KEY, colorKey)
                }
            }
        }

        return try {
            val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values) ?: return null
            val eventId = ContentUris.parseId(uri)
            if (eventId > 0L && input.reminderMinutes > 0) {
                insertEventReminder(eventId, input.reminderMinutes)
            }
            eventId.takeIf { it > 0L }
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Insert calendar event failed", e)
            null
        }
    }

    fun updateSystemEvent(eventId: Long, input: SystemCalendarEventInput): Boolean {
        if (!hasWriteCalendarPermission() || eventId <= 0L) return false
        val cleanTitle = input.title.trim()
        if (cleanTitle.isEmpty()) return false

        val zoneId = ZoneId.systemDefault()
        val (startMs, endMs) = computeEventWindowMillis(
            dateEpochDay = input.dateEpochDay,
            startMinuteOfDay = input.startMinuteOfDay,
            durationMinutes = input.durationMinutes,
            zoneId = zoneId
        )
        val rrule = repeatToRrule(input.repeat)
        val safeDurationMin = input.durationMinutes.coerceIn(5, 720)

        val values = ContentValues().apply {
            put(CalendarContract.Events.TITLE, cleanTitle)
            put(CalendarContract.Events.EVENT_LOCATION, input.location.trim())
            put(CalendarContract.Events.DTSTART, startMs)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            if (rrule != null) {
                put(CalendarContract.Events.RRULE, rrule)
                put(CalendarContract.Events.DURATION, "PT${safeDurationMin}M")
                putNull(CalendarContract.Events.DTEND)
            } else {
                put(CalendarContract.Events.DTEND, endMs)
                putNull(CalendarContract.Events.RRULE)
                putNull(CalendarContract.Events.DURATION)
            }
            if (input.preferredColorArgb != null) {
                val cal = getWritableCalendars().firstOrNull { it.id == input.calendarId }
                if (cal != null) {
                    val colorKey = resolveCalendarColorKey(cal.accountName, cal.accountType, input.preferredColorArgb)
                    if (colorKey != null) {
                        put(CalendarContract.Events.EVENT_COLOR_KEY, colorKey)
                    }
                }
            }
        }

        return try {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
            val rows = context.contentResolver.update(uri, values, null, null)
            rows > 0
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Update calendar event failed", e)
            false
        }
    }

    fun deleteSystemEvent(eventId: Long): Boolean {
        if (!hasWriteCalendarPermission() || eventId <= 0L) return false
        return try {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
            context.contentResolver.delete(uri, null, null) > 0
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Delete calendar event failed", e)
            false
        }
    }

    fun loadSystemEventForEdit(eventId: Long): SystemEventEditDraft? {
        if (!hasCalendarPermission() || eventId <= 0L) return null
        val projection = arrayOf(
            CalendarContract.Events.CALENDAR_ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.DURATION,
            CalendarContract.Events.RRULE
        )
        return try {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
            context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                if (!c.moveToFirst()) return null
                val calId = c.getLong(0)
                val title = c.getString(1)?.trim().orEmpty()
                val loc = c.getString(2)?.trim().orEmpty()
                val startMs = c.getLong(3)
                val endMs = if (!c.isNull(4)) c.getLong(4) else 0L
                val durationRaw = if (!c.isNull(5)) c.getString(5) else null
                val rrule = if (!c.isNull(6)) c.getString(6) else null

                val zdt = Instant.ofEpochMilli(startMs).atZone(ZoneId.systemDefault())
                val durationMin = when {
                    endMs > startMs -> ((endMs - startMs) / 60_000L).toInt().coerceIn(5, 720)
                    !durationRaw.isNullOrBlank() -> parseIsoDurationMinutes(durationRaw).coerceIn(5, 720)
                    else -> 60
                }
                SystemEventEditDraft(
                    eventId = eventId,
                    calendarId = calId,
                    title = title,
                    location = loc,
                    dateEpochDay = zdt.toLocalDate().toEpochDay(),
                    startMinuteOfDay = zdt.hour * 60 + zdt.minute,
                    durationMinutes = durationMin,
                    repeat = rruleToRepeat(rrule),
                    hasRecurrence = !rrule.isNullOrBlank()
                )
            }
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Load system event for edit failed", e)
            null
        }
    }

    /**
     * Zero-write-permission fallback: opens Google Calendar's native create form pre-filled.
     */
    fun buildInsertCalendarFallbackIntent(input: SystemCalendarEventInput): Intent {
        val (startMs, endMs) = computeEventWindowMillis(
            dateEpochDay = input.dateEpochDay,
            startMinuteOfDay = input.startMinuteOfDay,
            durationMinutes = input.durationMinutes,
            zoneId = ZoneId.systemDefault()
        )
        val rrule = repeatToRrule(input.repeat)
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
            putExtra(CalendarContract.Events.TITLE, input.title.trim())
            if (input.location.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, input.location.trim())
            }
            if (rrule != null) {
                putExtra(CalendarContract.Events.RRULE, rrule)
            }
        }
    }

    private fun insertEventReminder(eventId: Long, minutesBefore: Int) {
        try {
            val rv = ContentValues().apply {
                put(CalendarContract.Reminders.EVENT_ID, eventId)
                put(CalendarContract.Reminders.MINUTES, minutesBefore.coerceIn(1, 1440))
                put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
            }
            context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, rv)
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Insert reminder failed", e)
        }
    }

    private fun resolveCalendarColorKey(
        accountName: String,
        accountType: String,
        preferredArgb: Int
    ): String? {
        if (accountName.isBlank() || accountType.isBlank()) return null
        val available = mutableListOf<Pair<String, Int>>()
        try {
            context.contentResolver.query(
                CalendarContract.Colors.CONTENT_URI,
                arrayOf(CalendarContract.Colors.COLOR_KEY, CalendarContract.Colors.COLOR),
                "${CalendarContract.Colors.ACCOUNT_NAME} = ? AND ${CalendarContract.Colors.ACCOUNT_TYPE} = ? AND ${CalendarContract.Colors.COLOR_TYPE} = ?",
                arrayOf(accountName, accountType, CalendarContract.Colors.TYPE_EVENT.toString()),
                null
            )?.use { c ->
                while (c.moveToNext()) {
                    val key = c.getString(0)?.takeIf { it.isNotBlank() } ?: continue
                    val color = c.getInt(1)
                    available.add(key to color)
                }
            }
        } catch (e: Exception) {
            IslandLogger.warn("CalendarProvider", "Query CalendarContract.Colors failed", e)
        }
        return pickClosestColorKey(preferredArgb, available)
    }

    fun loadTodayEvents(customEvents: List<CustomCalendarEvent> = emptyList()): List<CalendarEventEntry> {
        val granted = hasCalendarPermission()
        if (!granted && customEvents.isEmpty()) return emptyList()
        val today = startOfTodayCalendar()
        return loadEventsForDays(listOf(today), customEvents, includeSystemCalendar = granted)
            .firstOrNull()?.events.orEmpty().take(16)
    }

    /**
     * Loads a Mon–Sun week grouped into 7 CalendarDayAgenda rows, seamlessly merging
     * synced system calendar entries with any legacy local custom schedule items.
     * weekOffset = 0 -> Current Week; weekOffset = 1 -> Next Week.
     */
    fun loadWeekAgenda(
        weekOffset: Int = 0,
        customEvents: List<CustomCalendarEvent> = emptyList()
    ): List<CalendarDayAgenda> {
        val granted = hasCalendarPermission()
        if (!granted && customEvents.isEmpty()) return emptyList()
        val today = startOfTodayCalendar()
        val monday = (today.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            val dow = get(Calendar.DAY_OF_WEEK)
            val diffToMonday = if (dow == Calendar.SUNDAY) -6 else (Calendar.MONDAY - dow)
            add(Calendar.DAY_OF_YEAR, diffToMonday + weekOffset * 7)
        }
        val days = (0 until 7).map { offset ->
            (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
        }
        return loadEventsForDays(days, customEvents, includeSystemCalendar = granted)
    }

    fun loadCurrentWeekAgenda(customEvents: List<CustomCalendarEvent> = emptyList()): List<CalendarDayAgenda> =
        loadWeekAgenda(0, customEvents)

    companion object {
        fun repeatToRrule(repeat: CustomEventRepeat): String? = when (repeat) {
            CustomEventRepeat.NONE -> null
            CustomEventRepeat.DAILY -> "FREQ=DAILY"
            CustomEventRepeat.WEEKLY -> "FREQ=WEEKLY"
        }

        fun rruleToRepeat(rrule: String?): CustomEventRepeat {
            val u = rrule.orEmpty().uppercase()
            return when {
                u.contains("FREQ=DAILY") -> CustomEventRepeat.DAILY
                u.contains("FREQ=WEEKLY") -> CustomEventRepeat.WEEKLY
                else -> CustomEventRepeat.NONE
            }
        }

        internal fun parseIsoDurationMinutes(raw: String): Int {
            val u = raw.uppercase()
            val h = Regex("""(\d+)H""").find(u)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val m = Regex("""(\d+)M""").find(u)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val s = Regex("""(\d+)S""").find(u)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val total = h * 60 + m + (s / 60)
            return if (total > 0) total else 60
        }

        fun computeEventWindowMillis(
            dateEpochDay: Long,
            startMinuteOfDay: Int,
            durationMinutes: Int,
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Pair<Long, Long> {
            val date = LocalDate.ofEpochDay(dateEpochDay)
            val safeMin = startMinuteOfDay.coerceIn(0, 1439)
            val startMs = date.atTime(safeMin / 60, safeMin % 60).atZone(zoneId).toInstant().toEpochMilli()
            val safeDur = durationMinutes.coerceIn(5, 720)
            return startMs to (startMs + safeDur * 60_000L)
        }

        /**
         * Pure JVM-testable RGB distance matcher mapping an app color swatch to the closest
         * valid Google Calendar EVENT_COLOR_KEY so SyncAdapter preserves event colors cleanly.
         */
        fun pickClosestColorKey(
            targetArgb: Int,
            availableColors: List<Pair<String, Int>>
        ): String? {
            if (availableColors.isEmpty()) return null
            val tr = (targetArgb ushr 16) and 0xFF
            val tg = (targetArgb ushr 8) and 0xFF
            val tb = targetArgb and 0xFF
            var bestKey: String? = null
            var bestDist = Long.MAX_VALUE
            for ((key, argb) in availableColors) {
                val r = (argb ushr 16) and 0xFF
                val g = (argb ushr 8) and 0xFF
                val b = argb and 0xFF
                val dr = (tr - r).toLong()
                val dg = (tg - g).toLong()
                val db = (tb - b).toLong()
                val dist = dr * dr + dg * dg + db * db
                if (dist < bestDist) {
                    bestDist = dist
                    bestKey = key
                }
            }
            return bestKey
        }

        /**
         * Pure JVM-testable helper: expands user-created CustomCalendarEvent items that occur on
         * [dayEpochDay] (midnight [dayStartMs]) into CalendarEventEntry items.
         */
        fun expandCustomEventsForDay(
            customEvents: List<CustomCalendarEvent>,
            dayEpochDay: Long,
            dayStartMs: Long,
            zoneId: ZoneId = ZoneId.systemDefault()
        ): List<CalendarEventEntry> {
            if (customEvents.isEmpty()) return emptyList()
            val targetDate = LocalDate.ofEpochDay(dayEpochDay)
            return customEvents.mapNotNull { ev ->
                val matches = when (ev.repeat) {
                    CustomEventRepeat.NONE -> ev.dateEpochDay == dayEpochDay
                    CustomEventRepeat.DAILY -> dayEpochDay >= ev.dateEpochDay
                    CustomEventRepeat.WEEKLY -> {
                        dayEpochDay >= ev.dateEpochDay && ((dayEpochDay - ev.dateEpochDay) % 7L == 0L)
                    }
                }
                if (!matches) return@mapNotNull null

                val hour = (ev.startMinuteOfDay / 60).coerceIn(0, 23)
                val minute = (ev.startMinuteOfDay % 60).coerceIn(0, 59)
                val startMs = targetDate.atTime(hour, minute).atZone(zoneId).toInstant().toEpochMilli()
                val validDuration = ev.durationMinutes.coerceIn(0, 720)
                val endMs = startMs + (if (validDuration > 0) validDuration else 60).toLong() * 60_000L

                CalendarEventEntry(
                    id = -ev.id,
                    title = ev.title,
                    startMs = startMs,
                    endMs = endMs,
                    allDay = false,
                    location = ev.location,
                    color = 0xFFF38BA8.toInt(),
                    dayStartMs = dayStartMs,
                    hasExplicitEnd = validDuration > 0,
                    isCustom = true,
                    customEventId = ev.id,
                    customColorZone = ev.colorZoneIndex.coerceIn(0, 7),
                    canEdit = true
                )
            }
        }

        /**
         * Pure in-memory helper (0% polling): returns the soonest non-all-day class/event
         * starting within the next 2 hours, or currently in progress.
         */
        fun findNextEventWithinTwoHours(
            todayEvents: List<CalendarEventEntry>,
            nowMs: Long = System.currentTimeMillis()
        ): CalendarEventEntry? {
            val twoHoursAhead = nowMs + 2L * 60L * 60L * 1000L
            return todayEvents
                .asSequence()
                .filter { !it.allDay }
                .filter { ev ->
                    val ongoing = ev.endMs > nowMs && ev.startMs <= nowMs
                    val upcomingSoon = ev.startMs > nowMs && ev.startMs <= twoHoursAhead
                    ongoing || upcomingSoon
                }
                .sortedBy { it.startMs }
                .firstOrNull()
        }
    }

    fun findNextEventWithinTwoHours(
        todayEvents: List<CalendarEventEntry>,
        nowMs: Long = System.currentTimeMillis()
    ): CalendarEventEntry? = Companion.findNextEventWithinTwoHours(todayEvents, nowMs)

    private fun startOfTodayCalendar(): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun loadEventsForDays(
        dayStarts: List<Calendar>,
        customEvents: List<CustomCalendarEvent> = emptyList(),
        includeSystemCalendar: Boolean = true
    ): List<CalendarDayAgenda> {
        if (dayStarts.isEmpty()) return emptyList()

        val todayCal = startOfTodayCalendar()
        val todayKey = todayCal.get(Calendar.YEAR) * 1000 + todayCal.get(Calendar.DAY_OF_YEAR)
        val zoneId = ZoneId.systemDefault()

        val buckets = dayStarts.map { cal ->
            val startMs = cal.timeInMillis
            val endMs = startMs + 24L * 60L * 60L * 1000L - 1L
            val yDayKey = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            val epochDay = Instant.ofEpochMilli(startMs).atZone(zoneId).toLocalDate().toEpochDay()
            DayBucket(startMs, endMs, yDayKey, epochDay, yDayKey == todayKey, mutableListOf(), HashSet())
        }

        if (includeSystemCalendar) {
            val rangeStartMs = dayStarts.first().timeInMillis
            val rangeEndMs = dayStarts.last().timeInMillis + 24L * 60L * 60L * 1000L - 1L

            // Pad query window by +-12h to reliably include UTC-midnight all-day instances
            val queryStart = rangeStartMs - 12L * 60L * 60L * 1000L
            val queryEnd = rangeEndMs + 12L * 60L * 60L * 1000L

            val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(uriBuilder, queryStart)
            ContentUris.appendId(uriBuilder, queryEnd)

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.EVENT_LOCATION,
                CalendarContract.Instances.DISPLAY_COLOR,
                CalendarContract.Instances.VISIBLE,
                CalendarContract.Instances.SELF_ATTENDEE_STATUS,
                CalendarContract.Instances.CALENDAR_ID,
                CalendarContract.Instances.CALENDAR_ACCESS_LEVEL,
                CalendarContract.Instances.RRULE
            )

            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            val hasWrite = hasWriteCalendarPermission()

            try {
                context.contentResolver.query(
                    uriBuilder.build(),
                    projection,
                    null,
                    null,
                    "${CalendarContract.Instances.ALL_DAY} DESC, ${CalendarContract.Instances.BEGIN} ASC"
                )?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
                    val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                    val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                    val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
                    val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                    val locIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
                    val colorIdx = cursor.getColumnIndex(CalendarContract.Instances.DISPLAY_COLOR)
                    val visIdx = cursor.getColumnIndex(CalendarContract.Instances.VISIBLE)
                    val statusIdx = cursor.getColumnIndex(CalendarContract.Instances.SELF_ATTENDEE_STATUS)
                    val calIdIdx = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_ID)
                    val accessIdx = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_ACCESS_LEVEL)
                    val rruleIdx = cursor.getColumnIndex(CalendarContract.Instances.RRULE)

                    while (cursor.moveToNext()) {
                        val visible = if (visIdx >= 0) cursor.getInt(visIdx) else 1
                        if (visible == 0) continue

                        val attendeeStatus = if (statusIdx >= 0) cursor.getInt(statusIdx) else 0
                        if (attendeeStatus == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED) continue

                        val eventId = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                        val title = (if (titleIdx >= 0) cursor.getString(titleIdx) else null)?.trim().orEmpty()
                        if (title.isBlank()) continue

                        val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else continue
                        val end = if (endIdx >= 0) cursor.getLong(endIdx) else begin
                        val allDay = if (allDayIdx >= 0) cursor.getInt(allDayIdx) != 0 else false
                        val location = (if (locIdx >= 0) cursor.getString(locIdx) else null)?.trim().orEmpty()
                        val rawColor = if (colorIdx >= 0) cursor.getInt(colorIdx) else 0
                        val resolvedColor = if (rawColor != 0) rawColor else 0xFF8FD3FE.toInt()
                        val calId = if (calIdIdx >= 0) cursor.getLong(calIdIdx) else -1L
                        val accessLevel = if (accessIdx >= 0) cursor.getInt(accessIdx) else 0
                        val rrule = if (rruleIdx >= 0) cursor.getString(rruleIdx) else null
                        val canEdit = hasWrite && !allDay && accessLevel >= CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR

                        var startUtcKey = 0
                        var endUtcKey = 0
                        if (allDay) {
                            utcCal.timeInMillis = begin
                            startUtcKey = utcCal.get(Calendar.YEAR) * 1000 + utcCal.get(Calendar.DAY_OF_YEAR)
                            utcCal.timeInMillis = (end - 1L).coerceAtLeast(begin)
                            endUtcKey = utcCal.get(Calendar.YEAR) * 1000 + utcCal.get(Calendar.DAY_OF_YEAR)
                        }

                        for (bucket in buckets) {
                            val matches = if (allDay) {
                                bucket.yearDayKey in startUtcKey..endUtcKey
                            } else {
                                val effectiveEnd = if (end > begin) end else begin + 1L
                                effectiveEnd > bucket.startMs && begin <= bucket.endMs
                            }
                            if (!matches) continue

                            val dedupKey = "$eventId|$begin|${bucket.startMs}"
                            if (!bucket.seenKeys.add(dedupKey)) continue

                            bucket.events.add(
                                CalendarEventEntry(
                                    id = eventId,
                                    title = title,
                                    startMs = begin,
                                    endMs = end,
                                    allDay = allDay,
                                    location = location,
                                    color = resolvedColor,
                                    dayStartMs = bucket.startMs,
                                    calendarId = calId,
                                    canEdit = canEdit,
                                    hasRecurrence = !rrule.isNullOrBlank()
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                IslandLogger.warn("CalendarProvider", "Query calendar instances failed", e)
            }
        }

        if (customEvents.isNotEmpty()) {
            for (bucket in buckets) {
                val expanded = expandCustomEventsForDay(
                    customEvents = customEvents,
                    dayEpochDay = bucket.epochDay,
                    dayStartMs = bucket.startMs,
                    zoneId = zoneId
                )
                bucket.events.addAll(expanded)
            }
        }

        return buckets.map { b ->
            CalendarDayAgenda(
                dayStartMs = b.startMs,
                isToday = b.isToday,
                events = b.events.sortedWith(
                    compareByDescending<CalendarEventEntry> { it.allDay }
                        .thenBy { it.startMs }
                )
            )
        }
    }

    private class DayBucket(
        val startMs: Long,
        val endMs: Long,
        val yearDayKey: Int,
        val epochDay: Long,
        val isToday: Boolean,
        val events: MutableList<CalendarEventEntry>,
        val seenKeys: HashSet<String>
    )

    fun buildOpenCalendarIntent(): Intent {
        val gcal = context.packageManager.getLaunchIntentForPackage("com.google.android.calendar")
        if (gcal != null) return gcal
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        ContentUris.appendId(builder, System.currentTimeMillis())
        return Intent(Intent.ACTION_VIEW).setData(builder.build())
    }
}
