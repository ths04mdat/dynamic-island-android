package com.oppo.dynamicisland.providers.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.oppo.dynamicisland.core.model.IslandAlarm
import com.oppo.dynamicisland.ui.MainActivity
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Exact Doze-immune Alarm Clock scheduler powered by AlarmManager.setAlarmClock().
 * Supports one-time alarms (repeatDaysMask == 0) and 7-day bitmask schedules (bit 0 = Mon .. bit 6 = Sun).
 */
object IslandAlarmScheduler {

    const val ACTION_ALARM_TRIGGER = "io.personal.dynamicisland.ACTION_ALARM_TRIGGER"
    const val ACTION_ALARM_DISMISS = "io.personal.dynamicisland.ACTION_ALARM_DISMISS"
    const val ACTION_ALARM_SNOOZE = "io.personal.dynamicisland.ACTION_ALARM_SNOOZE"

    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_ALARM_LABEL = "alarm_label"
    const val EXTRA_ALARM_TIME_TEXT = "alarm_time_text"
    const val EXTRA_ALARM_RINGTONE_URI = "alarm_ringtone_uri"
    const val EXTRA_ALARM_VIBRATE = "alarm_vibrate"
    const val EXTRA_ALARM_REPEAT_MASK = "alarm_repeat_mask"
    const val EXTRA_ALARM_IS_SNOOZE = "alarm_is_snooze"

    /**
     * Pure JVM-testable next trigger calculation.
     * repeatDaysMask: 0 = One-time; bit 0 = Mon .. bit 6 = Sun.
     */
    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDaysMask: Int,
        nowMs: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val safeH = hour.coerceIn(0, 23)
        val safeM = minute.coerceIn(0, 59)
        val mask = repeatDaysMask and 0x7F
        val nowZdt = Instant.ofEpochMilli(nowMs).atZone(zoneId)
        val today = nowZdt.toLocalDate()

        if (mask == 0) {
            var candidate = today.atTime(safeH, safeM).atZone(zoneId)
            if (!candidate.toInstant().toEpochMilli().let { it > nowMs + 1000L }) {
                candidate = today.plusDays(1).atTime(safeH, safeM).atZone(zoneId)
            }
            return candidate.toInstant().toEpochMilli()
        }

        for (offset in 0L..7L) {
            val d = today.plusDays(offset)
            val bit = 1 shl (d.dayOfWeek.value - 1) // Mon=0 .. Sun=6
            if ((mask and bit) == 0) continue
            val candidateMs = d.atTime(safeH, safeM).atZone(zoneId).toInstant().toEpochMilli()
            if (candidateMs > nowMs + 1000L) {
                return candidateMs
            }
        }

        return today.plusDays(1).atTime(safeH, safeM).atZone(zoneId).toInstant().toEpochMilli()
    }

    fun formatAlarmClock(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun scheduleAlarm(context: Context, alarm: IslandAlarm): Long? {
        if (!alarm.enabled) {
            cancelAlarm(context, alarm.id)
            return null
        }
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
        val triggerMs = computeNextTriggerMillis(alarm.hour, alarm.minute, alarm.repeatDaysMask)
        val firePi = buildAlarmTriggerPendingIntent(context, alarm, isSnooze = false)
        val showPi = buildShowAlarmPendingIntent(context, alarm.id)

        try {
            val info = AlarmManager.AlarmClockInfo(triggerMs, showPi)
            am.setAlarmClock(info, firePi)
        } catch (_: SecurityException) {
            try {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, firePi)
            } catch (_: Exception) {
                return null
            }
        } catch (_: Exception) {
            return null
        }
        return triggerMs
    }

    fun scheduleSnooze(
        context: Context,
        alarmId: Long,
        label: String,
        ringtoneUri: String,
        vibrate: Boolean,
        snoozeMinutes: Int = 5
    ): Long? {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
        val triggerMs = System.currentTimeMillis() + snoozeMinutes.coerceIn(1, 30) * 60_000L
        val zdt = Instant.ofEpochMilli(triggerMs).atZone(ZoneId.systemDefault())
        val snoozeAlarm = IslandAlarm(
            id = alarmId,
            label = label,
            hour = zdt.hour,
            minute = zdt.minute,
            repeatDaysMask = 0,
            ringtoneUri = ringtoneUri,
            vibrate = vibrate,
            enabled = true
        )
        val firePi = buildAlarmTriggerPendingIntent(context, snoozeAlarm, isSnooze = true)
        val showPi = buildShowAlarmPendingIntent(context, alarmId)
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerMs, showPi), firePi)
        } catch (_: SecurityException) {
            try {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, firePi)
            } catch (_: Exception) {
                return null
            }
        } catch (_: Exception) {
            return null
        }
        return triggerMs
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val baseReq = requestCodeFor(alarmId, isSnooze = false)
        val snoozeReq = requestCodeFor(alarmId, isSnooze = true)
        listOf(baseReq, snoozeReq).forEach { code ->
            val intent = Intent(context, IslandAlarmReceiver::class.java).apply {
                action = ACTION_ALARM_TRIGGER
            }
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                try {
                    am.cancel(pi)
                    pi.cancel()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun syncAllAlarms(context: Context, alarms: List<IslandAlarm>) {
        alarms.forEach { alarm ->
            if (alarm.enabled) scheduleAlarm(context, alarm)
            else cancelAlarm(context, alarm.id)
        }
    }

    private fun buildAlarmTriggerPendingIntent(
        context: Context,
        alarm: IslandAlarm,
        isSnooze: Boolean
    ): PendingIntent {
        val intent = Intent(context, IslandAlarmReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_ALARM_LABEL, alarm.label)
            putExtra(EXTRA_ALARM_TIME_TEXT, formatAlarmClock(alarm.hour, alarm.minute))
            putExtra(EXTRA_ALARM_RINGTONE_URI, alarm.ringtoneUri)
            putExtra(EXTRA_ALARM_VIBRATE, alarm.vibrate)
            putExtra(EXTRA_ALARM_REPEAT_MASK, alarm.repeatDaysMask)
            putExtra(EXTRA_ALARM_IS_SNOOZE, isSnooze)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(alarm.id, isSnooze),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildShowAlarmPendingIntent(context: Context, alarmId: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("open_alarm_manager", true)
        }
        return PendingIntent.getActivity(
            context,
            requestCodeFor(alarmId, isSnooze = false) xor 0x3A3A,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCodeFor(alarmId: Long, isSnooze: Boolean): Int {
        val hash = (alarmId xor (alarmId ushr 32)).toInt() and 0x3FFFFFFF
        return if (isSnooze) hash or 0x40000000 else hash
    }
}
