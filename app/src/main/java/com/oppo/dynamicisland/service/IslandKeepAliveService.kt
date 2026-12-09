package com.oppo.dynamicisland.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.R
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Dual-purpose Foreground Service (v4.0.0 Banking-Safe Architecture):
 * 1. Protects the Dynamic Island process from ColorOS RAM Cleaner ("Giải phóng bộ nhớ").
 * 2. Hosts the Banking-Safe [OverlayWindowHost] (TYPE_APPLICATION_OVERLAY via WindowContext)
 *    whenever AccessibilityService is OFF and Display-Over-Other-Apps permission is granted —
 *    delivering 100% of Music Deluxe, Lyrics, Queue, Calendar & Quick Controls with ZERO
 *    AccessibilityService enabled (safe for VietinBank, Techcombank, Vietcombank & Green SM!).
 * 3. Automatically yields to [IslandAccessibilityService] if the user enables Accessibility Mode,
 *    ensuring two overlays can never exist simultaneously.
 */
class IslandKeepAliveService : Service() {

    companion object {
        private const val CHANNEL_ID = "island_keep_alive_silent"
        private const val NOTIFICATION_ID = 1042

        fun start(context: Context) {
            try {
                val intent = Intent(context.applicationContext, IslandKeepAliveService::class.java)
                context.applicationContext.startForegroundService(intent)
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            try {
                context.applicationContext.stopService(Intent(context.applicationContext, IslandKeepAliveService::class.java))
            } catch (_: Exception) {
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var bankingSafeHost: OverlayWindowHost? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        startSilentForeground()
        observeHostEligibility()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startSilentForeground()
        syncBankingSafeHost()
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        bankingSafeHost?.onConfigurationChanged(newConfig)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        bankingSafeHost?.stop()
        bankingSafeHost = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun observeHostEligibility() {
        val coordinator = DynamicIslandApp.instance.coordinator
        serviceScope.launch {
            coordinator.uiState
                .map { Triple(it.accessibilityConnected, it.preferences.masterEnabled, it.preferences.overlayHostMode) }
                .distinctUntilChanged()
                .collect {
                    syncBankingSafeHost()
                }
        }
    }

    private fun syncBankingSafeHost() {
        val coordinator = DynamicIslandApp.instance.coordinator
        val state = coordinator.uiState.value
        val shouldHostStandard = !state.accessibilityConnected &&
            state.preferences.masterEnabled &&
            Settings.canDrawOverlays(this)

        if (shouldHostStandard) {
            val host = bankingSafeHost ?: OverlayWindowHost(
                serviceContext = this,
                hostMode = OverlayHostMode.BANKING_SAFE
            ).also { bankingSafeHost = it }
            if (!host.isStarted) {
                host.start()
            }
        } else {
            bankingSafeHost?.stop()
            bankingSafeHost = null
        }
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Keep Dynamic Island Active",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps Dynamic Island running reliably across ColorOS memory cleanup (silent, hidden)"
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_SECRET
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun startSilentForeground() {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Dynamic Island Active")
            .setContentText("Tap to open settings (you can hide this silent notification)")
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setContentIntent(pi)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
        }
    }
}
