package com.oppo.dynamicisland.core.coordinator

import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.IslandItem

/**
 * Pure JVM-testable layout & privacy indicator policies for Dynamic Island overlay (v5.1.0).
 */
object IslandOverlayLayoutPolicy {

    const val MIN_COMPACT_WIDTH_DP = 84f
    const val MAX_COMPACT_SINGLE_WIDTH_DP = 356f
    const val MAX_COMPACT_SPLIT_PRIMARY_WIDTH_DP = 248f
    const val MIN_EXPANDED_WIDTH_DP = 140f
    const val MAX_EXPANDED_WIDTH_DP = 440f
    const val MAX_NOTIF_WIDTH_DP = 420f
    const val NARROW_CALL_THRESHOLD_DP = 180f
    const val NARROW_TIMER_THRESHOLD_DP = 185f
    const val NARROW_DOWNLOAD_THRESHOLD_DP = 185f
    const val MINIMAL_NOTIF_THRESHOLD_DP = 190f

    fun resolveExpandedWidthDp(profileExpandedWidthDp: Float): Float =
        profileExpandedWidthDp.coerceIn(MIN_EXPANDED_WIDTH_DP, MAX_EXPANDED_WIDTH_DP)

    /**
     * Strictly honors the user's calibrated compact width without hardcoded 218dp/232dp floors,
     * while capping Split Dual primary width so symmetric bubble reserves never overflow the screen.
     */
    fun resolveCompactPillWidthDp(
        profileCompactWidthDp: Float,
        isSplitDual: Boolean,
        sideReserveDp: Float = 0f
    ): Float {
        val maxW = if (isSplitDual) {
            val screenBudget = (MAX_COMPACT_SINGLE_WIDTH_DP - 2f * sideReserveDp.coerceAtLeast(0f))
                .coerceAtLeast(120f)
            minOf(MAX_COMPACT_SPLIT_PRIMARY_WIDTH_DP, screenBudget)
        } else {
            MAX_COMPACT_SINGLE_WIDTH_DP
        }
        return profileCompactWidthDp.coerceIn(MIN_COMPACT_WIDTH_DP, maxW)
    }

    fun resolveCompactHorizontalPadDp(pillWidthDp: Float): Float {
        return if (pillWidthDp < 140f) 7f else 11f
    }

    fun isCompactCallNarrow(pillWidthDp: Float, isSplitDual: Boolean): Boolean {
        return isSplitDual || pillWidthDp < NARROW_CALL_THRESHOLD_DP
    }

    fun isCompactTimerNarrow(pillWidthDp: Float, isSplitDual: Boolean): Boolean {
        return isSplitDual || pillWidthDp < NARROW_TIMER_THRESHOLD_DP
    }

    fun isCompactDownloadNarrow(pillWidthDp: Float, isSplitDual: Boolean): Boolean {
        return isSplitDual || pillWidthDp < NARROW_DOWNLOAD_THRESHOLD_DP
    }

    /**
     * Unified threshold for compact pills showing a progress ring + 3-4 char percentage ("30%", "100%")
     * (Download/Upload, Charging, Bluetooth Earbuds).
     */
    fun isCompactPercentageNarrow(pillWidthDp: Float, isSplitDual: Boolean = false): Boolean {
        return isSplitDual || pillWidthDp < NARROW_DOWNLOAD_THRESHOLD_DP
    }

    fun resolveIdleHorizontalPadDp(pillWidthDp: Float): Float {
        return when {
            pillWidthDp < 155f -> 7f
            pillWidthDp < 195f -> 9f
            else -> 12f
        }
    }

    fun isCompactNotificationMinimal(pillWidthDp: Float): Boolean {
        return pillWidthDp < MINIMAL_NOTIF_THRESHOLD_DP
    }

    /**
     * Filters out silenced recording sessions (API 29+ AudioRecordingConfiguration.isClientSilenced)
     * and muted system microphone state so muted VoIP calls (e.g. Google Meet) don't trigger false mic dots.
     */
    fun isMicHardwareActive(
        isMicrophoneMute: Boolean,
        clientSilencedFlags: List<Boolean>
    ): Boolean {
        if (isMicrophoneMute) return false
        return clientSilencedFlags.any { !it }
    }

    /**
     * Suppresses the redundant orange Mic privacy dot while an active CallIslandItem is already displayed.
     */
    fun resolveEffectiveMicIndicator(
        isMicInUse: Boolean,
        primaryItem: IslandItem?
    ): Boolean {
        return isMicInUse && primaryItem !is CallIslandItem
    }
}
