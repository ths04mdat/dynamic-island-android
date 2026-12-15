package com.oppo.dynamicisland.core.coordinator

import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.IslandDisplayMode
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem

/**
 * Pure JVM-testable Dynamic Island Priority State Machine & Deferral Queue (v4.7.0 Gate 5):
 * Encapsulates P0–P4 arbitration, Split Island dual-item pairing, landscape/blacklist overrides,
 * auto-collapse eligibility, and bounded TTL transient deferral without any Android framework deps.
 */
object IslandStateEngine {

    data class DeferredEntry(
        val item: IslandItem,
        val durationMs: Long,
        val queuedAtMs: Long
    )

    /**
     * Bounded FIFO buffer for P1 transient notifications arriving while the user is interacting
     * with an expanded panel (max 5 items, 90s TTL, replaces older entries with identical ID).
     */
    class DeferredTransientBuffer(
        private val maxSize: Int = 5,
        private val ttlMs: Long = 90_000L
    ) {
        private val queue = ArrayDeque<DeferredEntry>()

        val size: Int
            get() = queue.size

        fun isEmpty(): Boolean = queue.isEmpty()

        fun clear() {
            queue.clear()
        }

        fun enqueue(item: IslandItem, durationMs: Long, nowElapsedMs: Long) {
            queue.removeAll { it.item.id == item.id }
            queue.addLast(DeferredEntry(item, durationMs, nowElapsedMs))
            while (queue.size > maxSize) {
                queue.removeFirst()
            }
        }

        /**
         * Dequeues the next non-expired entry, silently discarding any items older than [ttlMs].
         */
        fun dequeueNextFresh(nowElapsedMs: Long): DeferredEntry? {
            while (queue.isNotEmpty()) {
                val candidate = queue.removeFirst()
                if ((nowElapsedMs - candidate.queuedAtMs) <= ttlMs) {
                    return candidate
                }
            }
            return null
        }
    }

    data class EngineInput(
        val prefs: IslandPreferences,
        val isBankingPaused: Boolean,
        val isLandscape: Boolean,
        val foregroundPackage: String?,
        val activeItems: Collection<IslandItem>,
        val activeTransientItem: IslandItem?,
        val snoozedMediaSignature: String?,
        val preferredPrimaryId: String?,
        val minimizedSingleToBubbleId: String?,
        val isExpanded: Boolean,
        val isQuickActionsOpen: Boolean,
        val quickActionsPage: Int,
        val isTorchOn: Boolean,
        val isCameraInUse: Boolean,
        val isMicInUse: Boolean
    )

    data class EngineResolution(
        val mode: IslandDisplayMode,
        val primary: IslandItem?,
        val secondary: IslandItem?,
        val hasAnyMedia: Boolean,
        val hasAnyCall: Boolean,
        val shouldClearMinimizedBubble: Boolean = false,
        val shouldClearPreferredPrimary: Boolean = false,
        val hiddenEarlyExit: Boolean = false
    )

    fun resolve(input: EngineInput): EngineResolution {
        if (!input.prefs.masterEnabled || input.isBankingPaused) {
            return EngineResolution(
                mode = IslandDisplayMode.HIDDEN,
                primary = null,
                secondary = null,
                hasAnyMedia = false,
                hasAnyCall = false,
                hiddenEarlyExit = true
            )
        }

        val sortedPersistent = input.activeItems
            .filterNot { item ->
                item is MediaIslandItem &&
                    input.snoozedMediaSignature == "${item.sourcePackage}|${item.title}"
            }
            .sortedBy { it.priority.rank }

        val hasAnyMedia = input.activeItems.any { it is MediaIslandItem }
        val hasAnyCall = input.activeItems.any { it is CallIslandItem }
        val ringingCall = sortedPersistent
            .filterIsInstance<CallIslandItem>()
            .firstOrNull { !it.isOngoing && it.hasAnswerAction }
        val ringingAlarm = sortedPersistent
            .filterIsInstance<AlarmRingingIslandItem>()
            .firstOrNull()
        val hasP0RingingOverride = ringingCall != null || ringingAlarm != null

        val hiddenByAppBlacklist = input.foregroundPackage != null &&
            input.prefs.hiddenInAppPackages.contains(input.foregroundPackage)

        if (((input.isLandscape && input.prefs.hideInLandscape) || hiddenByAppBlacklist) && !hasP0RingingOverride) {
            return EngineResolution(
                mode = IslandDisplayMode.HIDDEN,
                primary = null,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall,
                hiddenEarlyExit = true
            )
        }

        val hasPrivacyDotActive = input.prefs.privacyIndicatorsEnabled &&
            (input.isCameraInUse || input.isMicInUse)
        val transient = input.activeTransientItem

        return when {
            ringingCall != null -> EngineResolution(
                mode = if (input.isExpanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.TRANSIENT_ALERT,
                primary = ringingCall,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
            ringingAlarm != null -> EngineResolution(
                mode = if (input.isExpanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.COMPACT_SINGLE,
                primary = ringingAlarm,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
            input.isQuickActionsOpen -> EngineResolution(
                mode = IslandDisplayMode.EXPANDED,
                primary = QuickActionsIslandItem(
                    isTorchOn = input.isTorchOn,
                    pageIndex = input.quickActionsPage
                ),
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
            transient != null -> EngineResolution(
                mode = if (input.isExpanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.TRANSIENT_ALERT,
                primary = transient,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
            sortedPersistent.isNotEmpty() -> {
                if (sortedPersistent.size == 1 &&
                    input.prefs.splitIslandEnabled &&
                    input.minimizedSingleToBubbleId == sortedPersistent[0].id &&
                    !input.isExpanded
                ) {
                    EngineResolution(
                        mode = IslandDisplayMode.SPLIT_DUAL,
                        primary = null,
                        secondary = sortedPersistent[0],
                        hasAnyMedia = hasAnyMedia,
                        hasAnyCall = hasAnyCall
                    )
                } else {
                    val clearMin = sortedPersistent.size > 1
                    val hasPreferred = input.preferredPrimaryId != null &&
                        sortedPersistent.any { it.id == input.preferredPrimaryId }
                    val ordered = if (hasPreferred) {
                        val chosen = sortedPersistent.first { it.id == input.preferredPrimaryId }
                        listOf(chosen) + sortedPersistent.filter { it.id != chosen.id }
                    } else {
                        sortedPersistent
                    }
                    val primary = ordered[0]
                    val secondary = if (input.prefs.splitIslandEnabled) ordered.getOrNull(1) else null
                    val mode = when {
                        input.isExpanded -> IslandDisplayMode.EXPANDED
                        secondary != null -> IslandDisplayMode.SPLIT_DUAL
                        else -> IslandDisplayMode.COMPACT_SINGLE
                    }
                    EngineResolution(
                        mode = mode,
                        primary = primary,
                        secondary = secondary,
                        hasAnyMedia = hasAnyMedia,
                        hasAnyCall = hasAnyCall,
                        shouldClearMinimizedBubble = clearMin,
                        shouldClearPreferredPrimary = !hasPreferred && input.preferredPrimaryId != null
                    )
                }
            }
            input.prefs.alwaysOnPill || hasPrivacyDotActive -> EngineResolution(
                mode = IslandDisplayMode.ALWAYS_ON_PILL,
                primary = null,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
            else -> EngineResolution(
                mode = IslandDisplayMode.HIDDEN,
                primary = null,
                secondary = null,
                hasAnyMedia = hasAnyMedia,
                hasAnyCall = hasAnyCall
            )
        }
    }

    fun isAutoCollapseEligible(
        mode: IslandDisplayMode,
        primary: IslandItem?,
        autoCollapseSec: Int,
        isPinnedExpanded: Boolean,
        isReplyInputFocused: Boolean,
        isLyricsEnabled: Boolean
    ): Boolean {
        if (mode != IslandDisplayMode.EXPANDED || autoCollapseSec <= 0) return false
        if (isPinnedExpanded || isReplyInputFocused) return false
        if (isLyricsEnabled && primary is MediaIslandItem) return false
        if (primary is CallIslandItem && !primary.isOngoing && primary.hasAnswerAction) return false
        if (primary is AlarmRingingIslandItem) return false
        return true
    }
}
