package com.oppo.dynamicisland.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.util.IslandLogger

/**
 * Zero-battery-drain Banking Auto-Pause automation receiver (v4.6.0 Gate 3):
 * Allows ColorOS Routines, Tasker, or MacroDroid to instantly pause/resume Dynamic Island
 * (true WindowManager.removeView()) when opening/closing banking apps WITHOUT AccessibilityService
 * and WITHOUT background UsageStats polling!
 *
 * Security: Strictly gated behind user opt-in (`bankingAutomationEnabled`) + local token match.
 *
 * Action: io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE
 * Extras:
 *   - paused (Boolean or "true"/"false")
 *   - token  (String — must match the local token shown in System -> Banking Auto-Pause)
 */
class BankingAutomationReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SET_BANKING_PAUSE = "io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE"
        const val EXTRA_PAUSED = "paused"
        const val EXTRA_TOKEN = "token"

        internal fun shouldAcceptAutomationCommand(
            automationEnabled: Boolean,
            configuredToken: String,
            providedToken: String?
        ): Boolean {
            if (!automationEnabled) return false
            val expected = configuredToken.trim()
            val actual = providedToken?.trim().orEmpty()
            return expected.length >= 4 && actual == expected
        }

        internal fun parsePausedExtra(rawBool: Boolean?, rawString: String?): Boolean? {
            if (rawBool != null) return rawBool
            return when (rawString?.trim()?.lowercase()) {
                "true", "1", "on", "pause", "yes" -> true
                "false", "0", "off", "resume", "no" -> false
                else -> null
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_SET_BANKING_PAUSE) return
        val coordinator = DynamicIslandApp.instance.coordinator
        val prefs = coordinator.uiState.value.preferences
        val providedToken = intent.getStringExtra(EXTRA_TOKEN)

        if (!shouldAcceptAutomationCommand(prefs.bankingAutomationEnabled, prefs.bankingAutomationToken, providedToken)) {
            IslandLogger.warn("BankingAuto", "Ignored automation intent (disabled or token mismatch)")
            return
        }

        val rawStr = intent.getStringExtra(EXTRA_PAUSED)
        val rawBool = if (rawStr == null && intent.hasExtra(EXTRA_PAUSED)) {
            intent.getBooleanExtra(EXTRA_PAUSED, false)
        } else null
        val targetPaused = parsePausedExtra(rawBool, rawStr) ?: return

        coordinator.setBankingPaused(targetPaused)
        IslandLogger.info("BankingAuto", "Automation set bankingPaused=$targetPaused")
    }
}
