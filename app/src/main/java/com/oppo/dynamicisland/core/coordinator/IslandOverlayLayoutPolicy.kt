package com.oppo.dynamicisland.core.coordinator

import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.BluetoothIslandItem
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.OtpIslandItem
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.WalletPaymentIslandItem
import kotlin.math.max

/**
 * Pure JVM-testable layout & privacy indicator policies for Dynamic Island overlay (v5.1.0).
 */
object IslandOverlayLayoutPolicy {

    const val MIN_COMPACT_WIDTH_DP = 84f
    const val MAX_COMPACT_SINGLE_WIDTH_DP = 356f
    const val MAX_COMPACT_SPLIT_PRIMARY_WIDTH_DP = 248f
    const val MIN_EXPANDED_WIDTH_DP = 140f
    const val MAX_EXPANDED_WIDTH_DP = 440f
    const val MIN_EXPANDED_HEIGHT_DP = 76f
    const val MAX_EXPANDED_HEIGHT_DP = 340f
    const val EXPANDED_BOTTOM_PADDING_DP = 11f
    const val MAX_NOTIF_WIDTH_DP = 420f
    const val NARROW_CALL_THRESHOLD_DP = 180f
    const val NARROW_TIMER_THRESHOLD_DP = 185f
    const val NARROW_DOWNLOAD_THRESHOLD_DP = 185f
    const val MINIMAL_NOTIF_THRESHOLD_DP = 190f

    fun resolveExpandedWidthDp(profileExpandedWidthDp: Float): Float =
        profileExpandedWidthDp.coerceIn(MIN_EXPANDED_WIDTH_DP, MAX_EXPANDED_WIDTH_DP)

    /**
     * Computes snug camera-safe top clearance for Expanded Panels.
     * Android's DisplayCutout.boundingRect already includes OS status-bar padding below the physical
     * punch-hole lens (e.g. 40dp on OPPO A6 Pro where the camera ends ~28dp), so trimming 4dp when
     * cutoutDetected avoids an oversized black forehead while still staying cleanly below the lens.
     */
    fun resolveExpandedTopClearanceDp(
        cutoutDetected: Boolean,
        cutoutBottomDp: Float,
        expandedOffsetYDp: Float
    ): Float {
        val raw = if (cutoutDetected) {
            cutoutBottomDp - expandedOffsetYDp - 4f
        } else {
            cutoutBottomDp - expandedOffsetYDp
        }
        return raw.coerceIn(12f, 36f)
    }

    /**
     * Resolves the Expanded Panel height dynamically from the active panel's true tight content
     * height + [topClearanceDp] + [EXPANDED_BOTTOM_PADDING_DP], rather than inflated static floors.
     * Dragging the Height slider down (e.g. to 76dp) collapses every panel cleanly to its snug,
     * non-clipping minimum without huge dead gaps; dragging higher grows smoothly to honor user height.
     */
    fun resolveExpandedHeightDp(
        profileExpandedHeightDp: Float,
        topClearanceDp: Float,
        primaryItem: IslandItem?,
        isReplyInputFocused: Boolean = false,
        hasStudyPinRow: Boolean = false,
        hasMultiTorch: Boolean = false,
        calendarWeekMode: Boolean = false,
        isQueueOpen: Boolean = false,
        isLyricsEnabled: Boolean = false,
        lyricsTwoLineMode: Boolean = false,
        isSleepTimerMenuOpen: Boolean = false
    ): Float {
        val userH = profileExpandedHeightDp.coerceIn(MIN_EXPANDED_HEIGHT_DP, MAX_EXPANDED_HEIGHT_DP)
        val chrome = topClearanceDp + EXPANDED_BOTTOM_PADDING_DP
        return when (primaryItem) {
            is NotificationIslandItem -> {
                val newlineCount = primaryItem.messageText.count { it == '\n' }
                val isShortSingleLine = !isReplyInputFocused &&
                    newlineCount == 0 &&
                    primaryItem.messageText.length <= 36
                val isThreeLine = !isReplyInputFocused &&
                    (newlineCount >= 2 || primaryItem.messageText.length > 82)
                val contentDp = when {
                    isReplyInputFocused -> 164f
                    isShortSingleLine -> 118f
                    isThreeLine -> 148f
                    else -> 134f
                }
                max(userH, chrome + contentDp)
            }
            is QuickActionsIslandItem -> {
                val contentDp = when {
                    hasMultiTorch && hasStudyPinRow -> 234f
                    hasMultiTorch -> 198f
                    hasStudyPinRow -> 200f
                    primaryItem.pageIndex == 2 -> if (calendarWeekMode) 218f else 194f
                    else -> 164f
                }
                max(userH, chrome + contentDp)
            }
            is MediaIslandItem -> {
                // Exact row sum: Header/Title/Artist (69) + Seekbar (24) + PlayDeck (48) + Bottom Vol/UtilityDock (32) + 3×5 gaps = 188dp
                val baseMin = chrome + 188f
                // Each drawer reserves its full maxStageHeight + 6dp inter-row gap so Row 4 (32dp) NEVER squishes!
                val drawerExtra = when {
                    isQueueOpen -> 112f
                    isLyricsEnabled && lyricsTwoLineMode -> 114f
                    isLyricsEnabled -> 88f
                    isSleepTimerMenuOpen -> 38f
                    else -> 0f
                }
                max(userH, baseMin) + drawerExtra
            }
            is AlarmRingingIslandItem -> max(userH, chrome + 114f)
            is CallIslandItem -> max(userH, chrome + 94f)
            is WalletPaymentIslandItem -> max(userH, chrome + 94f)
            is TimerIslandItem -> max(userH, chrome + if (primaryItem.isPomodoro) 144f else 120f)
            is NavigationIslandItem -> max(userH, chrome + 96f)
            is DownloadProgressIslandItem -> max(userH, chrome + 104f)
            is VnLiveActivityIslandItem -> max(userH, chrome + 104f)
            is OtpIslandItem -> max(userH, chrome + 110f)
            is ChargingIslandItem, is BluetoothIslandItem -> max(userH, chrome + 54f)
            else -> max(userH, chrome + 118f)
        }
    }

    /**
     * Keeps the Expanded Width slider aligned with the active display's real logical width
     * (e.g. 360dp on 1080px @ 480dpi phones, up to 440dp on wider phones/tablets) so every
     * drag step visibly resizes the panel up to 100% edge-to-edge without a dead zone.
     */
    fun resolveMaxExpandedSliderWidthDp(screenWidthDp: Float): Float =
        screenWidthDp.coerceIn(360f, MAX_EXPANDED_WIDTH_DP)

    /**
     * Android's ViewRootImpl measures WRAP_CONTENT overlay windows at AT_MOST(config_prefDialogWidth)
     * (320dp = 960px @ 480dpi) first and only expands to the full display width when the root view
     * reports View.MEASURED_STATE_TOO_SMALL. Because ComposeView clamps Modifier.width(...) to
     * Constraints.maxWidth without setting MEASURED_STATE_TOO_SMALL, any overlay wider than 320dp
     * gets silently stuck at 320dp unless the root container escalates the measure pass.
     */
    fun shouldRequestWiderOverlayWindow(
        isAtMostMode: Boolean,
        specWidthPx: Int,
        measuredWidthPx: Int,
        screenWidthPx: Int
    ): Boolean = isAtMostMode && screenWidthPx > 0 && specWidthPx < screenWidthPx && measuredWidthPx >= specWidthPx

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
