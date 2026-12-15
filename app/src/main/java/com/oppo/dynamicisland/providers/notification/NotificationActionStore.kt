package com.oppo.dynamicisland.providers.notification

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import com.oppo.dynamicisland.core.util.DeviceOemProfile
import com.oppo.dynamicisland.core.util.OemCompatAdapter
import java.util.concurrent.ConcurrentHashMap

/**
 * Holds live PendingIntents and RemoteInputs for active notifications & calls so the
 * Dynamic Island overlay can reliably perform Open (Return to Call / Floating Window),
 * Mark-Read, Direct Reply, Answer, Decline/Leave, and Mute actions on Android 15 (BAL-safe).
 */
object NotificationActionStore {

    data class StoredNotificationActions(
        val contentIntent: PendingIntent?,
        val actions: List<Notification.Action>,
        val replyAction: Notification.Action?,
        val replyRemoteInput: RemoteInput?,
        val markReadAction: Notification.Action?,
        val answerAction: Notification.Action?,
        val declineAction: Notification.Action?,
        val muteAction: Notification.Action? = null,
        val alarmDismissAction: Notification.Action? = null,
        val alarmSnoozeAction: Notification.Action? = null
    )

    private val entries = ConcurrentHashMap<String, StoredNotificationActions>()

    fun put(key: String, stored: StoredNotificationActions) {
        entries[key] = stored
    }

    fun remove(key: String) {
        entries.remove(key)
    }

    fun clear() {
        entries.clear()
    }

    fun buildLaunchOptions(asFloatingWindow: Boolean): Bundle? {
        val supportsBal = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
        if (!supportsBal && !asFloatingWindow) return null
        val opts = ActivityOptions.makeBasic().apply {
            if (supportsBal) {
                setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                )
            }
        }
        val bundle = opts.toBundle()
        if (asFloatingWindow) {
            val windowingMode = OemCompatAdapter.resolveFloatingWindowMode()
            bundle.putInt(OemCompatAdapter.KEY_LAUNCH_WINDOWING_MODE, windowingMode)
        }
        return bundle
    }

    fun openContentIntent(key: String, asFloatingWindow: Boolean = false): Boolean {
        val pi = entries[key]?.contentIntent ?: return false
        return sendAllowingBal(pi, asFloatingWindow)
    }

    fun sendAllowingBal(pi: PendingIntent, asFloatingWindow: Boolean = false): Boolean {
        if (asFloatingWindow) {
            val usedOplusZoom = DeviceOemProfile.isOplusDevice &&
                !OemCompatAdapter.isCircuitOpen(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW)
            try {
                val floatingOpts = buildLaunchOptions(asFloatingWindow = true)
                pi.send(null, 0, null, null, null, null, floatingOpts)
                if (usedOplusZoom) {
                    OemCompatAdapter.recordSuccess(OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW)
                }
                return true
            } catch (e: Exception) {
                if (usedOplusZoom) {
                    OemCompatAdapter.recordFailure(
                        OemCompatAdapter.Capability.OPLUS_ZOOM_WINDOW,
                        "Oplus Zoom Window launch rejected",
                        e
                    )
                }
                // Fall through to standard launch below so notification always opens cleanly
            }
        }
        return try {
            val stdOpts = buildLaunchOptions(asFloatingWindow = false)
            if (stdOpts != null) {
                pi.send(null, 0, null, null, null, null, stdOpts)
            } else {
                pi.send()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sendDirectReply(context: Context, key: String, replyText: String): Boolean {
        val entry = entries[key] ?: return false
        val action = entry.replyAction ?: return false
        val remoteInput = entry.replyRemoteInput ?: return false
        if (replyText.isBlank()) return false

        return try {
            val fillInIntent = Intent()
            val results = Bundle().apply {
                putCharSequence(remoteInput.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
            action.actionIntent.send(context, 0, fillInIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun triggerActionByIndex(key: String, index: Int): Boolean {
        val action = entries[key]?.actions?.getOrNull(index) ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerMarkRead(key: String): Boolean {
        val action = entries[key]?.markReadAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerAnswerCall(key: String): Boolean {
        val action = entries[key]?.answerAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerDeclineCall(key: String): Boolean {
        val action = entries[key]?.declineAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerMuteCall(key: String): Boolean {
        val action = entries[key]?.muteAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerAlarmDismiss(key: String): Boolean {
        val action = entries[key]?.alarmDismissAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }

    fun triggerAlarmSnooze(key: String): Boolean {
        val action = entries[key]?.alarmSnoozeAction ?: return false
        return sendAllowingBal(action.actionIntent)
    }
}
