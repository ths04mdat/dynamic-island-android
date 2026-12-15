package com.oppo.dynamicisland.core.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.util.IslandLogger

/**
 * Manages optional ADB WRITE_SECURE_SETTINGS modifications (suppressing ColorOS native Heads-up)
 * with guaranteed 3-layer Safe Restore back to original factory settings.
 */
class SafeSettingsManager(
    private val context: Context,
    private val prefsRepo: PreferencesRepository
) {
    companion object {
        const val KEY_HEADS_UP = "heads_up_notifications_enabled"
        const val KEY_DISABLE_FRONT_FINGER_SOUND = "disable_front_finger_sound"

        /**
         * Pure JVM-testable guard: prevents a poisoned snapshot (0 left over from an earlier
         * uninstall) from trapping the Heads-up toggle in an infinite 0 -> 0 loop.
         */
        internal fun resolveSafeRestoreTarget(hasSnapshot: Boolean, savedOriginal: Int): Int {
            return if (hasSnapshot && savedOriginal > 0) savedOriginal else 1
        }
    }

    data class RestoreResult(
        val success: Boolean,
        val restoredValue: Int,
        val message: String
    )

    fun hasWriteSecureSettingsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getCurrentSystemHeadsUpValue(): Int {
        return try {
            Settings.Global.getInt(context.contentResolver, KEY_HEADS_UP, 1)
        } catch (_: Exception) {
            1
        }
    }

    fun isFingerprintUnlockSoundDisabled(): Boolean {
        return try {
            Settings.Secure.getInt(context.contentResolver, KEY_DISABLE_FRONT_FINGER_SOUND, 0) == 1
        } catch (_: Exception) {
            false
        }
    }

    fun setFingerprintUnlockSoundDisabled(disable: Boolean): Boolean {
        if (!hasWriteSecureSettingsPermission()) return false
        return try {
            Settings.Secure.putInt(
                context.contentResolver,
                KEY_DISABLE_FRONT_FINGER_SOUND,
                if (disable) 1 else 0
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getAdbGrantCommand(): String {
        return "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
    }

    fun getAdbRestoreCommand(): String {
        return "adb shell settings put global $KEY_HEADS_UP 1"
    }

    suspend fun setNativeHeadsUpSuppressed(suppress: Boolean): Boolean {
        if (!hasWriteSecureSettingsPermission()) {
            prefsRepo.setSuppressHeadsUp(false)
            return false
        }

        return try {
            if (suppress) {
                val current = getCurrentSystemHeadsUpValue()
                // Never poison the restore snapshot with 0; factory Android/ColorOS default is 1.
                prefsRepo.saveHeadsUpSnapshot(if (current > 0) current else 1)
                val wrote = Settings.Global.putInt(context.contentResolver, KEY_HEADS_UP, 0)
                val verified = getCurrentSystemHeadsUpValue() == 0
                if (wrote && verified) {
                    prefsRepo.setSuppressHeadsUp(true)
                    true
                } else {
                    IslandLogger.warn("SafeSettings", "Heads-up putInt(0) wrote=$wrote verified=$verified")
                    prefsRepo.setSuppressHeadsUp(false)
                    false
                }
            } else {
                val res = restoreOriginalSettings()
                if (!res.success) {
                    IslandLogger.warn("SafeSettings", "Heads-up restore failed: ${res.message}")
                }
                res.success
            }
        } catch (e: Exception) {
            IslandLogger.warn("SafeSettings", "setNativeHeadsUpSuppressed($suppress) failed", e)
            prefsRepo.setSuppressHeadsUp(false)
            false
        }
    }

    /**
     * Layer 1 & Layer 2 restore: Always called when master switch turns OFF,
     * AccessibilityService unbinds/destroys, or user clicks "Safe Uninstall & Restore".
     */
    suspend fun restoreOriginalSettings(): RestoreResult {
        val currentPrefs = prefsRepo.getCurrent()
        val s = stringsFor(currentPrefs.appLanguage)
        val targetValue = resolveSafeRestoreTarget(
            hasSnapshot = currentPrefs.hasSnapshotHeadsUp,
            savedOriginal = currentPrefs.originalHeadsUpValue
        )

        if (!hasWriteSecureSettingsPermission()) {
            prefsRepo.clearHeadsUpSnapshot()
            return RestoreResult(
                success = true,
                restoredValue = getCurrentSystemHeadsUpValue(),
                message = s.restoreNoAdbMsg
            )
        }

        return try {
            Settings.Global.putInt(context.contentResolver, KEY_HEADS_UP, targetValue)
            prefsRepo.clearHeadsUpSnapshot()
            val verified = getCurrentSystemHeadsUpValue()
            RestoreResult(
                success = verified == targetValue,
                restoredValue = verified,
                message = if (verified == targetValue) {
                    s.restoreSuccessMsg(verified)
                } else {
                    s.restoreMismatchMsg(verified)
                }
            )
        } catch (e: Exception) {
            RestoreResult(
                success = false,
                restoredValue = getCurrentSystemHeadsUpValue(),
                message = s.restoreErrorMsg(e.message ?: "unknown")
            )
        }
    }

    /**
     * Synchronous best-effort restore for Service.onUnbind / onDestroy lifecycle hooks.
     */
    fun restoreSynchronouslyBestEffort() {
        if (!hasWriteSecureSettingsPermission()) return
        try {
            Settings.Global.putInt(context.contentResolver, KEY_HEADS_UP, 1)
        } catch (_: Exception) {
            // Ignore in teardown path
        }
    }

    suspend fun launchSafeUninstall(activityContext: Context): RestoreResult {
        val result = restoreOriginalSettings()
        prefsRepo.setMasterEnabled(false)
        // Open App Info directly (includes native Uninstall button) without requiring REQUEST_DELETE_PACKAGES
        val appInfoIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activityContext.startActivity(appInfoIntent)
        return result
    }
}
