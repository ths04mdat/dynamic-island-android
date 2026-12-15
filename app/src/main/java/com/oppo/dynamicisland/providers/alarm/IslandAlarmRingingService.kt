package com.oppo.dynamicisland.providers.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.R
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.ui.MainActivity

/**
 * Foreground service that plays the alarm ringtone on AudioAttributes.USAGE_ALARM (works even in
 * Silent/Vibrate ringer mode), triggers rhythmic vibration, and activates the P0 Dynamic Island
 * ringing effect with swipe-to-dismiss. Auto-silences after 5 minutes to protect battery.
 */
class IslandAlarmRingingService : Service() {

    companion object {
        const val ACTION_START_RINGING = "io.personal.dynamicisland.ACTION_START_RINGING"
        const val ACTION_STOP_RINGING = "io.personal.dynamicisland.ACTION_STOP_RINGING"

        private const val CHANNEL_ID = "dynamic_island_alarm_ringing"
        private const val NOTIFICATION_ID = 4409

        @Volatile
        var activeAlarmId: Long = 0L
            private set

        @Volatile
        var activeRingtoneUri: String = ""
            private set

        @Volatile
        var activeVibrate: Boolean = true
            private set

        fun stopRinging(context: Context) {
            try {
                context.stopService(Intent(context, IslandAlarmRingingService::class.java))
            } catch (_: Exception) {
            }
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var rampStep = 0

    private val autoTimeoutRunnable = Runnable {
        DynamicIslandApp.instance.coordinator.dismissRingingAlarm(stopService = false)
        stopSelf()
    }

    private val volumeRampRunnable = object : Runnable {
        override fun run() {
            val mp = mediaPlayer ?: return
            rampStep++
            val vol = (0.25f + rampStep * 0.15f).coerceAtMost(1.0f)
            try {
                mp.setVolume(vol, vol)
            } catch (_: Exception) {
            }
            if (vol < 1.0f) {
                mainHandler.postDelayed(this, 450L)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_RINGING) {
            stopAlarmPlayback()
            stopSelf()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getLongExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, 0L) ?: 0L
        val rawLabel = intent?.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_LABEL).orEmpty().trim()
        val timeText = intent?.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_TIME_TEXT).orEmpty().ifBlank { "07:00" }
        val ringtoneUri = intent?.getStringExtra(IslandAlarmScheduler.EXTRA_ALARM_RINGTONE_URI).orEmpty()
        val vibrate = intent?.getBooleanExtra(IslandAlarmScheduler.EXTRA_ALARM_VIBRATE, true) ?: true

        activeAlarmId = alarmId
        activeRingtoneUri = ringtoneUri
        activeVibrate = vibrate

        val displayLabel = rawLabel.ifBlank { DynamicIslandApp.instance.coordinator.currentStrings().alarmDefaultLabel }

        createAlarmChannel()
        val notif = buildRingingNotification(alarmId, displayLabel, timeText, ringtoneUri, vibrate)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(NOTIFICATION_ID, notif)
            }
        } catch (e: Exception) {
            IslandLogger.warn("AlarmRingingSvc", "startForeground failed", e)
        }

        acquireWakeLock()
        startRingtoneAndVibration(ringtoneUri, vibrate)

        DynamicIslandApp.instance.coordinator.onAlarmStartedRinging(
            alarmId = alarmId,
            label = displayLabel,
            timeText = timeText,
            isDemo = false
        )

        mainHandler.removeCallbacks(autoTimeoutRunnable)
        mainHandler.postDelayed(autoTimeoutRunnable, 5L * 60_000L)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopAlarmPlayback()
        super.onDestroy()
    }

    private fun startRingtoneAndVibration(uriString: String, vibrate: Boolean) {
        stopAlarmPlayback()

        val candidates = listOfNotNull(
            uriString.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() },
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        )

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for (uri in candidates) {
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(attrs)
                    setDataSource(this@IslandAlarmRingingService, uri)
                    isLooping = true
                    prepare()
                    setVolume(0.25f, 0.25f)
                    start()
                }
                mediaPlayer = mp
                rampStep = 0
                mainHandler.postDelayed(volumeRampRunnable, 450L)
                break
            } catch (e: Exception) {
                IslandLogger.warn("AlarmRingingSvc", "Ringtone candidate failed", e)
            }
        }

        if (vibrate) {
            try {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val pattern = longArrayOf(0L, 480L, 320L, 480L, 680L)
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } catch (e: Exception) {
                IslandLogger.warn("AlarmRingingSvc", "Alarm vibration failed", e)
            }
        }
    }

    private fun stopAlarmPlayback() {
        mainHandler.removeCallbacks(volumeRampRunnable)
        mainHandler.removeCallbacks(autoTimeoutRunnable)
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null

        try {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.cancel()
        } catch (_: Exception) {
        }

        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        wakeLock = null
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            if (wakeLock == null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DynamicIsland:AlarmRing")
            }
            if (wakeLock?.isHeld != true) {
                wakeLock?.acquire(6L * 60_000L)
            }
        } catch (_: Exception) {
        }
    }

    private fun createAlarmChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Dynamic Island Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null) // Audio played directly on USAGE_ALARM via MediaPlayer
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildRingingNotification(
        alarmId: Long,
        label: String,
        timeText: String,
        ringtoneUri: String,
        vibrate: Boolean
    ): Notification {
        val s = DynamicIslandApp.instance.coordinator.currentStrings()

        val dismissIntent = Intent(this, IslandAlarmReceiver::class.java).apply {
            action = IslandAlarmScheduler.ACTION_ALARM_DISMISS
            putExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }
        val dismissPi = PendingIntent.getBroadcast(
            this,
            9401,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, IslandAlarmReceiver::class.java).apply {
            action = IslandAlarmScheduler.ACTION_ALARM_SNOOZE
            putExtra(IslandAlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(IslandAlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(IslandAlarmScheduler.EXTRA_ALARM_RINGTONE_URI, ringtoneUri)
            putExtra(IslandAlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
        }
        val snoozePi = PendingIntent.getBroadcast(
            this,
            9402,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openPi = PendingIntent.getActivity(
            this,
            9403,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("open_alarm_manager", true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$timeText • $label")
            .setContentText(s.alarmSwipeToDismiss)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(openPi)
            .addAction(0, s.alarmDismissAction, dismissPi)
            .addAction(0, s.alarmSnooze5m, snoozePi)
            .build()
    }
}
