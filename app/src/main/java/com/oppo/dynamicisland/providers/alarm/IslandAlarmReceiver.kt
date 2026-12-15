package com.oppo.dynamicisland.providers.alarm

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.util.IslandLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receives exact AlarmManager triggers, notification Dismiss/Snooze actions,
 * and post-boot / timezone changes to keep scheduled alarms rock-solid.
 */
class IslandAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            IslandAlarmScheduler.ACTION_ALARM_TRIGGER -> {
                val alarmId = intent.getLongExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, 0L)
                val label = intent.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_LABEL).orEmpty()
                val timeText = intent.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_TIME_TEXT).orEmpty()
                val ringtoneUri = intent.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_RINGTONE_URI).orEmpty()
                val vibrate = intent.getBooleanExtra(IslandAlarmScheduler.EXTRA_ALARM_VIBRATE, true)
                val repeatMask = intent.getIntExtra(IslandAlarmScheduler.EXTRA_ALARM_REPEAT_MASK, 0)
                val isSnooze = intent.getBooleanExtra(IslandAlarmScheduler.EXTRA_ALARM_IS_SNOOZE, false)

                val svcIntent = Intent(context, IslandAlarmRingingService::class.java).apply {
                    action = IslandAlarmRingingService.ACTION_START_RINGING
                    putExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, alarmId)
                    putExtra(IslandAlarmScheduler.EXTRA_ALARM_LABEL, label)
                    putExtra(IslandAlarmScheduler.EXTRA_ALARM_TIME_TEXT, timeText)
                    putExtra(IslandAlarmScheduler.EXTRA_ALARM_RINGTONE_URI, ringtoneUri)
                    putExtra(IslandAlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
                }
                try {
                    ContextCompat.startForegroundService(context, svcIntent)
                } catch (e: Exception) {
                    IslandLogger.warn("AlarmReceiver", "Failed to start alarm ringing service", e)
                }

                if (!isSnooze && alarmId != 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val repo = DynamicIslandApp.instance.preferencesRepository
                            if (repeatMask == 0) {
                                repo.setCustomAlarmEnabled(alarmId, false)
                            } else {
                                val current = repo.getCurrent().customAlarms.firstOrNull { it.id == alarmId }
                                if (current != null && current.enabled) {
                                    IslandAlarmScheduler.scheduleAlarm(context, current)
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            IslandLogger.warn("AlarmReceiver", "Post-trigger alarm reschedule failed", e)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            IslandAlarmScheduler.ACTION_ALARM_DISMISS -> {
                IslandAlarmRingingService.stopRinging(context)
                DynamicIslandApp.instance.coordinator.dismissRingingAlarm(stopService = false)
            }

            IslandAlarmScheduler.ACTION_ALARM_SNOOZE -> {
                val alarmId = intent.getLongExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, 0L)
                val label = intent.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_LABEL).orEmpty()
                val ringtoneUri = intent.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_RINGTONE_URI).orEmpty()
                val vibrate = intent.getBooleanExtra(IslandAlarmScheduler.EXTRA_ALARM_VIBRATE, true)
                IslandAlarmRingingService.stopRinging(context)
                IslandAlarmScheduler.scheduleSnooze(context, alarmId, label, ringtoneUri, vibrate, snoozeMinutes = 5)
                DynamicIslandApp.instance.coordinator.dismissRingingAlarm(stopService = false)
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val alarms = DynamicIslandApp.instance.preferencesRepository.getCurrent().customAlarms
                        IslandAlarmScheduler.syncAllAlarms(context, alarms)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        IslandLogger.warn("AlarmReceiver", "Boot/time alarm sync failed", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
