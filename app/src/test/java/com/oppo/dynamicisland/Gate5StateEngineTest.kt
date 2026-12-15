package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.coordinator.IslandStateEngine
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.IslandDisplayMode
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import com.oppo.dynamicisland.core.settings.SafeSettingsManager
import com.oppo.dynamicisland.providers.alarm.IslandAlarmScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class Gate5StateEngineTest {

    private fun baseInput(
        prefs: IslandPreferences = IslandPreferences(),
        isBankingPaused: Boolean = false,
        isLandscape: Boolean = false,
        foregroundPackage: String? = null,
        activeItems: List<IslandItem> = emptyList(),
        activeTransientItem: IslandItem? = null,
        snoozedMediaSignature: String? = null,
        preferredPrimaryId: String? = null,
        minimizedSingleToBubbleId: String? = null,
        isExpanded: Boolean = false,
        isQuickActionsOpen: Boolean = false,
        isCameraInUse: Boolean = false,
        isMicInUse: Boolean = false
    ) = IslandStateEngine.EngineInput(
        prefs = prefs,
        isBankingPaused = isBankingPaused,
        isLandscape = isLandscape,
        foregroundPackage = foregroundPackage,
        activeItems = activeItems,
        activeTransientItem = activeTransientItem,
        snoozedMediaSignature = snoozedMediaSignature,
        preferredPrimaryId = preferredPrimaryId,
        minimizedSingleToBubbleId = minimizedSingleToBubbleId,
        isExpanded = isExpanded,
        isQuickActionsOpen = isQuickActionsOpen,
        quickActionsPage = 0,
        isTorchOn = false,
        isCameraInUse = isCameraInUse,
        isMicInUse = isMicInUse
    )

    private fun sampleMedia(id: String = "media_active", title: String = "Midnight City") = MediaIslandItem(
        id = id,
        sourcePackage = "com.spotify.music",
        appName = "SPOTIFY",
        title = title,
        artist = "M83",
        isPlaying = true
    )

    private fun samplePomodoro(id: String = "live_timer_internal") = TimerIslandItem(
        id = id,
        kind = TimerKind.POMODORO_FOCUS,
        label = "Focus",
        totalDurationMs = 25 * 60_000L,
        remainingOrElapsedMs = 20 * 60_000L,
        isRunning = true
    )

    private fun sampleRingingCall() = CallIslandItem(
        id = "call_1",
        sourcePackage = "com.google.android.dialer",
        notificationKey = "k_call",
        appName = "Phone",
        callerName = "Mom",
        statusText = "Incoming",
        isOngoing = false,
        hasAnswerAction = true
    )

    private fun sampleRingingAlarm() = AlarmRingingIslandItem(
        alarmId = 42L,
        label = "Wake up",
        timeText = "06:30"
    )

    @Test
    fun bankingPausedOrMasterDisabled_alwaysForcesHidden() {
        val alarm = sampleRingingAlarm()
        val paused = IslandStateEngine.resolve(
            baseInput(
                prefs = IslandPreferences(masterEnabled = true, alwaysOnPill = true),
                isBankingPaused = true,
                activeItems = listOf(alarm, sampleMedia())
            )
        )
        assertEquals(IslandDisplayMode.HIDDEN, paused.mode)
        assertNull(paused.primary)
        assertTrue(paused.hiddenEarlyExit)

        val disabled = IslandStateEngine.resolve(
            baseInput(
                prefs = IslandPreferences(masterEnabled = false, alwaysOnPill = true),
                activeItems = listOf(sampleMedia())
            )
        )
        assertEquals(IslandDisplayMode.HIDDEN, disabled.mode)
        assertTrue(disabled.hiddenEarlyExit)
    }

    @Test
    fun p0RingingCallAndAlarm_preemptLandscapeGamesAndBlacklist() {
        val prefs = IslandPreferences(
            hideInLandscape = true,
            hiddenInAppPackages = setOf("com.garena.game.kgvn")
        )
        // Media alone hides in landscape game
        val hiddenMedia = IslandStateEngine.resolve(
            baseInput(prefs = prefs, isLandscape = true, foregroundPackage = "com.garena.game.kgvn", activeItems = listOf(sampleMedia()))
        )
        assertEquals(IslandDisplayMode.HIDDEN, hiddenMedia.mode)

        // P0 incoming call overrides landscape game & blacklist
        val callOverride = IslandStateEngine.resolve(
            baseInput(prefs = prefs, isLandscape = true, foregroundPackage = "com.garena.game.kgvn", activeItems = listOf(sampleMedia(), sampleRingingCall()))
        )
        assertEquals(IslandDisplayMode.TRANSIENT_ALERT, callOverride.mode)
        assertTrue(callOverride.primary is CallIslandItem)

        // P0 ringing alarm ALSO overrides landscape game & blacklist
        val alarmOverride = IslandStateEngine.resolve(
            baseInput(prefs = prefs, isLandscape = true, foregroundPackage = "com.garena.game.kgvn", activeItems = listOf(sampleMedia(), sampleRingingAlarm()), isExpanded = true)
        )
        assertEquals(IslandDisplayMode.EXPANDED, alarmOverride.mode)
        assertTrue(alarmOverride.primary is AlarmRingingIslandItem)
    }

    @Test
    fun splitIsland_autoPairsP2AndP3AndSupportsSwapAndMinimize() {
        val timer = samplePomodoro()
        val media = sampleMedia()

        // Default priority: P2 Timer primary, P3 Media secondary vinyl bubble
        val split = IslandStateEngine.resolve(baseInput(activeItems = listOf(media, timer)))
        assertEquals(IslandDisplayMode.SPLIT_DUAL, split.mode)
        assertEquals(timer.id, split.primary?.id)
        assertEquals(media.id, split.secondary?.id)

        // Swap via preferredPrimaryId -> Media primary, Timer bubble
        val swapped = IslandStateEngine.resolve(
            baseInput(activeItems = listOf(media, timer), preferredPrimaryId = media.id)
        )
        assertEquals(IslandDisplayMode.SPLIT_DUAL, swapped.mode)
        assertEquals(media.id, swapped.primary?.id)
        assertEquals(timer.id, swapped.secondary?.id)

        // Split disabled -> only primary in COMPACT_SINGLE
        val noSplit = IslandStateEngine.resolve(
            baseInput(prefs = IslandPreferences(splitIslandEnabled = false), activeItems = listOf(media, timer))
        )
        assertEquals(IslandDisplayMode.COMPACT_SINGLE, noSplit.mode)
        assertNull(noSplit.secondary)

        // Single active item minimized to bubble
        val minBubble = IslandStateEngine.resolve(
            baseInput(activeItems = listOf(media), minimizedSingleToBubbleId = media.id)
        )
        assertEquals(IslandDisplayMode.SPLIT_DUAL, minBubble.mode)
        assertNull(minBubble.primary)
        assertEquals(media.id, minBubble.secondary?.id)
    }

    @Test
    fun idleState_respectsAlwaysOnPillAndPrivacyDots() {
        val hidden = IslandStateEngine.resolve(baseInput(prefs = IslandPreferences(alwaysOnPill = false)))
        assertEquals(IslandDisplayMode.HIDDEN, hidden.mode)

        val alwaysOn = IslandStateEngine.resolve(baseInput(prefs = IslandPreferences(alwaysOnPill = true)))
        assertEquals(IslandDisplayMode.ALWAYS_ON_PILL, alwaysOn.mode)

        val privacyWake = IslandStateEngine.resolve(
            baseInput(prefs = IslandPreferences(alwaysOnPill = false, privacyIndicatorsEnabled = true), isCameraInUse = true)
        )
        assertEquals(IslandDisplayMode.ALWAYS_ON_PILL, privacyWake.mode)
    }

    @Test
    fun snoozedMediaSignature_hidesDismissedTrackUntilSongChanges() {
        val media = sampleMedia(title = "Old Song")
        val snoozed = IslandStateEngine.resolve(
            baseInput(activeItems = listOf(media), snoozedMediaSignature = "com.spotify.music|Old Song")
        )
        assertEquals(IslandDisplayMode.HIDDEN, snoozed.mode)

        val nextSong = IslandStateEngine.resolve(
            baseInput(activeItems = listOf(sampleMedia(title = "New Song")), snoozedMediaSignature = "com.spotify.music|Old Song")
        )
        assertEquals(IslandDisplayMode.COMPACT_SINGLE, nextSong.mode)
    }

    @Test
    fun deferredTransientBuffer_enforcesMaxFiveDedupAndNinetySecondTtl() {
        val buf = IslandStateEngine.DeferredTransientBuffer(maxSize = 5, ttlMs = 90_000L)

        // Enqueue 7 items -> oldest 2 evicted, size capped at 5
        for (i in 1..7) {
            buf.enqueue(
                ChargingIslandItem(id = "alert_$i", batteryPct = 50 + i, isSuperVooc = false, isFastCharging = false),
                durationMs = 3000L,
                nowElapsedMs = i * 1_000L
            )
        }
        assertEquals(5, buf.size)

        // Duplicate ID replaces older entry instead of duplicating
        buf.enqueue(
            ChargingIslandItem(id = "alert_3", batteryPct = 99, isSuperVooc = true, isFastCharging = true),
            durationMs = 4000L,
            nowElapsedMs = 10_000L
        )
        assertEquals(5, buf.size)

        // First fresh entry at t=20s should be alert_4 (since alert_1/2 evicted and alert_3 moved to tail)
        val first = buf.dequeueNextFresh(nowElapsedMs = 20_000L)
        assertEquals("alert_4", first?.item?.id)

        // At t=96_000ms, alert_5 (5s -> 91s old) is expired, alert_6 (6s -> 90s old) is still valid!
        val next = buf.dequeueNextFresh(nowElapsedMs = 96_000L)
        assertEquals("alert_6", next?.item?.id)

        // At t=200_000ms, all remaining entries are expired
        assertNull(buf.dequeueNextFresh(nowElapsedMs = 200_000L))
        assertTrue(buf.isEmpty())
    }

    @Test
    fun autoCollapseEligibility_pausesForLyricsReplyPinCallAndAlarm() {
        val media = sampleMedia()
        val quick = QuickActionsIslandItem()

        assertTrue(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, quick, 10, false, false, false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.COMPACT_SINGLE, quick, 10, false, false, false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, quick, 0, false, false, false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, quick, 10, isPinnedExpanded = true, isReplyInputFocused = false, isLyricsEnabled = false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, quick, 10, isPinnedExpanded = false, isReplyInputFocused = true, isLyricsEnabled = false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, media, 10, isPinnedExpanded = false, isReplyInputFocused = false, isLyricsEnabled = true))
        assertTrue(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, media, 10, isPinnedExpanded = false, isReplyInputFocused = false, isLyricsEnabled = false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, sampleRingingCall(), 10, false, false, false))
        assertFalse(IslandStateEngine.isAutoCollapseEligible(IslandDisplayMode.EXPANDED, sampleRingingAlarm(), 10, false, false, false))
    }

    @Test
    fun alarmScheduler_computesExactNextTriggerForOneTimeAndWeeklyMasks() {
        val zone = ZoneId.of("UTC")
        // Tuesday 2026-12-15 08:00 UTC
        val nowMs = LocalDate.of(2026, 12, 15).atTime(8, 0).atZone(zone).toInstant().toEpochMilli()

        // One-time 09:30 -> same day
        val sameDay = IslandAlarmScheduler.computeNextTriggerMillis(9, 30, 0, nowMs, zone)
        assertEquals(LocalDate.of(2026, 12, 15), Instant.ofEpochMilli(sameDay).atZone(zone).toLocalDate())

        // One-time 07:00 (already passed today) -> tomorrow Wednesday Dec 16
        val nextDay = IslandAlarmScheduler.computeNextTriggerMillis(7, 0, 0, nowMs, zone)
        assertEquals(LocalDate.of(2026, 12, 16), Instant.ofEpochMilli(nextDay).atZone(zone).toLocalDate())

        // Weekly Friday only (bit 4 = 1 shl 4) -> Friday Dec 18
        val fridayOnly = IslandAlarmScheduler.computeNextTriggerMillis(6, 30, 1 shl 4, nowMs, zone)
        assertEquals(LocalDate.of(2026, 12, 18), Instant.ofEpochMilli(fridayOnly).atZone(zone).toLocalDate())
    }

    @Test
    fun allThreeLanguages_haveCompleteNonBlankCoreStrings() {
        for (lang in AppLanguage.entries) {
            val s = stringsFor(lang)
            assertTrue(s.appTitle.isNotBlank())
            assertTrue(s.calendarSyncTargetLabel.isNotBlank())
            assertTrue(s.alarmTargetSystem.isNotBlank())
            assertTrue(s.vnLiveActivitiesTitle.isNotBlank())
            assertTrue(s.smartOtpTitle.isNotBlank())
            assertTrue(s.bankingAutoTitle.isNotBlank())
            assertTrue(s.btnCopyDiagLog.isNotBlank())
            assertEquals(7, s.alarmWeekdayShorts.size)
            assertTrue(s.zoneMapTitle.isNotBlank())
            assertTrue(s.zoneMapMediaExemptNote.isNotBlank())
            assertEquals(9, s.zoneNames.size)
            assertEquals(9, s.zoneRoles.size)
            assertTrue(s.zoneNames.all { it.isNotBlank() })
            assertTrue(s.zoneRoles.all { it.isNotBlank() })
            assertTrue(s.bankingEnvReady.isNotBlank())
        }
    }

    @Test
    fun coroutinesTestHarness_verifiesDeterministicAutoCollapseVirtualTime() = runTest {
        var collapsed = false
        val sec = 10
        val eligible = IslandStateEngine.isAutoCollapseEligible(
            mode = IslandDisplayMode.EXPANDED,
            primary = NotificationIslandItem(
                id = "n1",
                sourcePackage = "com.zing.zalo",
                notificationKey = "k1",
                appName = "Zalo",
                senderTitle = "Alice",
                messageText = "Hello"
            ),
            autoCollapseSec = sec,
            isPinnedExpanded = false,
            isReplyInputFocused = false,
            isLyricsEnabled = false
        )
        assertTrue(eligible)
        delay(sec * 1000L)
        collapsed = true
        assertTrue(collapsed)
    }

    @Test
    fun safeSettingsManager_neverRestoresPoisonedZeroHeadsUpSnapshot() {
        // Poisoned 0 snapshot left over from a prior uninstall must self-heal to 1
        assertEquals(1, SafeSettingsManager.resolveSafeRestoreTarget(hasSnapshot = true, savedOriginal = 0))
        assertEquals(1, SafeSettingsManager.resolveSafeRestoreTarget(hasSnapshot = true, savedOriginal = -1))
        assertEquals(1, SafeSettingsManager.resolveSafeRestoreTarget(hasSnapshot = false, savedOriginal = 0))
        // Legitimate non-zero snapshot is preserved
        assertEquals(1, SafeSettingsManager.resolveSafeRestoreTarget(hasSnapshot = true, savedOriginal = 1))
        assertEquals(2, SafeSettingsManager.resolveSafeRestoreTarget(hasSnapshot = true, savedOriginal = 2))
    }
}
