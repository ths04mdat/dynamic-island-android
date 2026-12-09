package com.oppo.dynamicisland.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.res.Configuration
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.model.OverlayHostMode

/**
 * Optional Full-Power Accessibility Host (v4.0.0):
 * - Provides Lockscreen overlay, Screenshot/Lock global actions, and instant App Blacklist / Wallet NFC trigger.
 * - Completely OPTIONAL in v4.0.0! Users can disable this service via 1-tap [requestDisableSelf] and run
 *   in Banking-Safe Mode (TYPE_APPLICATION_OVERLAY inside IslandKeepAliveService) for VietinBank,
 *   Techcombank, Vietcombank & Green SM compatibility.
 */
class IslandAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var activeInstance: IslandAccessibilityService? = null

        fun requestDisableSelf(): Boolean {
            val inst = activeInstance ?: return false
            return try {
                inst.disableSelf()
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private var overlayHost: OverlayWindowHost? = null
    private var lastWalletActivityTriggerMs: Long = 0L

    private val coordinator: IslandStateCoordinator
        get() = DynamicIslandApp.instance.coordinator

    override fun onServiceConnected() {
        super.onServiceConnected()
        activeInstance = this

        // Notify coordinator first so IslandKeepAliveService yields standard overlay cleanly (zero duplicate overlays)
        coordinator.onAccessibilityBoundChanged(true)
        IslandKeepAliveService.start(this)

        val host = OverlayWindowHost(
            serviceContext = this,
            hostMode = OverlayHostMode.FULL_ACCESSIBILITY,
            onTakeScreenshotAction = { performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT) },
            onLockScreenAction = { performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) }
        )
        overlayHost = host
        host.start()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayHost?.onConfigurationChanged(newConfig)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val prefs = coordinator.uiState.value.preferences
            val pkg = event.packageName?.toString() ?: return

            if (prefs.walletEffectEnabled &&
                OverlayWindowHost.isWalletNfcTapComponent(pkg, event.className?.toString().orEmpty())
            ) {
                val now = SystemClock.elapsedRealtime()
                if (now - lastWalletActivityTriggerMs > 5500L) {
                    lastWalletActivityTriggerMs = now
                    coordinator.triggerWalletNfcTransitTap()
                }
            }

            if (prefs.hiddenInAppPackages.isEmpty()) return
            if (pkg == "com.android.systemui" ||
                pkg == "android" ||
                pkg.contains("inputmethod", ignoreCase = true) ||
                pkg.contains("gboard", ignoreCase = true)
            ) {
                return
            }
            if (pkg != coordinator.uiState.value.foregroundPackage) {
                coordinator.updateContext(foregroundPkg = pkg)
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        teardownSafely()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardownSafely()
        super.onDestroy()
    }

    private fun teardownSafely() {
        if (activeInstance === this) {
            activeInstance = null
        }
        overlayHost?.stop()
        overlayHost = null

        val prefs = coordinator.uiState.value.preferences
        val canHandOffToBankingSafe = prefs.masterEnabled && Settings.canDrawOverlays(this)
        if (!canHandOffToBankingSafe) {
            DynamicIslandApp.instance.safeSettingsManager.restoreSynchronouslyBestEffort()
            IslandKeepAliveService.stop(this)
        } else {
            // Keep IslandKeepAliveService alive so it seamlessly hands over to Banking-Safe Overlay!
            IslandKeepAliveService.start(this)
        }
        coordinator.onAccessibilityBoundChanged(false)
    }
}
