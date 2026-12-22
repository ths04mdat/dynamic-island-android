package com.oppo.dynamicisland.providers.notification

/**
 * Pure JVM-testable sensitivity policy distinguishing genuine App Lock / user-configured
 * always-mask rules from normal E2EE chat extras (e.g. Facebook Messenger) and lockscreen placeholders.
 */
object NotificationSensitivityPolicy {

    private val APP_LOCK_EXTRA_MARKERS = listOf(
        "applock",
        "app_lock",
        "oplus_hide_content",
        "coloros_hide_content"
    )

    private val APP_LOCK_PUBLIC_TEXT_MARKERS = listOf(
        "app lock",
        "ứng dụng bị khóa"
    )

    fun isAppLockExtraKey(key: String): Boolean {
        val kl = key.lowercase()
        return APP_LOCK_EXTRA_MARKERS.any { kl.contains(it) }
    }

    /**
     * Returns true ONLY when the notification must be masked even on an UNLOCKED screen:
     * 1. User explicitly added the package to Per-App Rules → Lock/Sensitive.
     * 2. Notification extras carry an explicit ColorOS/Oplus App Lock boolean marker
     *    (never generic "encrypt" or "sensitive_content" keys used by Messenger E2EE).
     * 3. Notification publicVersion explicitly declares App Lock protection
     *    (never generic Android lockscreen placeholders like "Sensitive notification").
     */
    fun shouldForceMaskAlways(
        pkg: String,
        sensitivePackages: Set<String>,
        extraFlags: Map<String, Boolean>,
        publicVersionText: String
    ): Boolean {
        if (sensitivePackages.contains(pkg)) return true

        for ((key, isTruthy) in extraFlags) {
            if (!isTruthy) continue
            if (isAppLockExtraKey(key)) {
                return true
            }
        }

        val pubLower = publicVersionText.lowercase()
        if (pubLower.isNotBlank() && APP_LOCK_PUBLIC_TEXT_MARKERS.any { pubLower.contains(it) }) {
            return true
        }

        return false
    }
}
