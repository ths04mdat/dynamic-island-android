package com.oppo.dynamicisland.providers.alarm

import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.oppo.dynamicisland.core.util.IslandLogger
import java.time.Instant
import java.time.ZoneId
import java.util.Calendar
import java.util.Locale

/**
 * Native System Clock bridge (v4.5.0 Gate 2 — Dual-Engine Alarm):
 * - Creates alarms directly in OPPO Clock / Google Clock via AlarmClock.ACTION_SET_ALARM
 *   (preserves ColorOS power-off alarm & RAM-cleaner immunity).
 * - Opens the system Clock alarm list via AlarmClock.ACTION_SHOW_ALARMS.
 * - Reads the next scheduled system alarm via AlarmManager.nextAlarmClock (0 special permissions).
 */
object SystemAlarmBridge {

    /**
     * Converts Dynamic Island's 7-bit repeat mask (bit 0 = Mon .. bit 6 = Sun)
     * into Android AlarmClock.EXTRA_DAYS values (Calendar.MONDAY .. Calendar.SUNDAY).
     */
    fun repeatMaskToCalendarDays(mask: Int): ArrayList<Int> {
        val clean = mask and 0x7F
        val out = ArrayList<Int>(7)
        if (clean == 0) return out
        val mapping = intArrayOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY,
            Calendar.SUNDAY
        )
        for (bit in 0 until 7) {
            if ((clean and (1 shl bit)) != 0) {
                out.add(mapping[bit])
            }
        }
        return out
    }

    fun buildSetSystemAlarmIntent(
        hour: Int,
        minute: Int,
        label: String,
        repeatDaysMask: Int,
        vibrate: Boolean,
        ringtoneUri: String = "",
        skipUi: Boolean = true
    ): Intent {
        val days = repeatMaskToCalendarDays(repeatDaysMask)
        return Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
            putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
            putExtra(AlarmClock.EXTRA_VIBRATE, vibrate)
            putExtra(AlarmClock.EXTRA_SKIP_UI, skipUi)
            if (label.isNotBlank()) {
                putExtra(AlarmClock.EXTRA_MESSAGE, label.trim().take(60))
            }
            if (days.isNotEmpty()) {
                putIntegerArrayListExtra(AlarmClock.EXTRA_DAYS, days)
            }
            if (ringtoneUri.isNotBlank()) {
                putExtra(AlarmClock.EXTRA_RINGTONE, ringtoneUri)
            }
        }
    }

    fun createSystemAlarm(
        context: Context,
        hour: Int,
        minute: Int,
        label: String,
        repeatDaysMask: Int,
        vibrate: Boolean,
        ringtoneUri: String = "",
        skipUi: Boolean = true
    ): Boolean {
        val intent = buildSetSystemAlarmIntent(
            hour = hour,
            minute = minute,
            label = label,
            repeatDaysMask = repeatDaysMask,
            vibrate = vibrate,
            ringtoneUri = ringtoneUri,
            skipUi = skipUi
        ).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            IslandLogger.warn("SystemAlarmBridge", "ACTION_SET_ALARM failed", e)
            false
        }
    }

    fun buildShowSystemAlarmsIntent(): Intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)

    fun openSystemClockAlarms(context: Context): Boolean {
        val intent = buildShowSystemAlarmsIntent().apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            IslandLogger.warn("SystemAlarmBridge", "ACTION_SHOW_ALARMS failed", e)
            false
        }
    }

    fun readNextSystemAlarmTriggerMs(context: Context): Long? {
        return try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
            val next = am.nextAlarmClock ?: return null
            val triggerMs = next.triggerTime
            if (triggerMs > System.currentTimeMillis()) triggerMs else null
        } catch (e: Exception) {
            IslandLogger.warn("SystemAlarmBridge", "Read nextAlarmClock failed", e)
            null
        }
    }

    /**
     * Pure JVM-testable compact badge formatter for the next scheduled alarm (e.g. "06:30").
     */
    fun formatNextAlarmBadge(
        triggerMs: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val zdt = Instant.ofEpochMilli(triggerMs).atZone(zoneId)
        return String.format(Locale.US, "%02d:%02d", zdt.hour, zdt.minute)
    }
}
