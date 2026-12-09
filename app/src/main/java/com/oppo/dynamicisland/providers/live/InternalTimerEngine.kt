package com.oppo.dynamicisland.providers.live

import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * High-precision built-in Countdown, Stopwatch & Pomodoro Study Mode engine (v4.2.0).
 * Works 100% offline, pairs automatically with Media into Split Island (Countdown + Vinyl Spin),
 * and integrates seamlessly with Focus Mute during Pomodoro Focus phases.
 */
class InternalTimerEngine(
    private val coordinator: IslandStateCoordinator
) {
    companion object {
        const val INTERNAL_TIMER_ID = "live_timer_internal"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickJob: Job? = null

    private var kind: TimerKind = TimerKind.COUNTDOWN
    private var totalDurationMs: Long = 0L
    private var accumulatedMs: Long = 0L
    private var lastResumeRealtimeMs: Long = 0L
    private var isRunning: Boolean = false
    private var isActiveSession: Boolean = false
    private var lastEmittedSecond: Long = -1L

    // Pomodoro state
    private var pomodoroCycle: Int = 1
    private var pomodoroFocusMin: Int = 25
    private var pomodoroBreakMin: Int = 5
    private var focusMuteEnabled: Boolean = true
    private var mutedNotifCount: Int = 0

    private val isCountdownLike: Boolean
        get() = kind == TimerKind.COUNTDOWN ||
            kind == TimerKind.POMODORO_FOCUS ||
            kind == TimerKind.POMODORO_BREAK

    fun isFocusMuteCurrentlyActive(): Boolean =
        isActiveSession && kind == TimerKind.POMODORO_FOCUS && focusMuteEnabled

    fun getMutedNotifCount(): Int = mutedNotifCount

    fun startCountdown(durationMs: Long) {
        kind = TimerKind.COUNTDOWN
        totalDurationMs = durationMs.coerceAtLeast(1000L)
        accumulatedMs = totalDurationMs
        lastResumeRealtimeMs = System.currentTimeMillis()
        isRunning = true
        isActiveSession = true
        mutedNotifCount = 0
        coordinator.onFocusMuteStateChanged(active = false, mutedCount = 0)
        startLoop()
    }

    fun startStopwatch() {
        kind = TimerKind.STOPWATCH
        totalDurationMs = 0L
        accumulatedMs = 0L
        lastResumeRealtimeMs = System.currentTimeMillis()
        isRunning = true
        isActiveSession = true
        mutedNotifCount = 0
        coordinator.onFocusMuteStateChanged(active = false, mutedCount = 0)
        startLoop()
    }

    fun startPomodoro(focusMin: Int, breakMin: Int, focusMute: Boolean) {
        pomodoroFocusMin = focusMin.coerceIn(5, 120)
        pomodoroBreakMin = breakMin.coerceIn(1, 30)
        pomodoroCycle = 1
        focusMuteEnabled = focusMute
        mutedNotifCount = 0
        beginPomodoroPhase(TimerKind.POMODORO_FOCUS)
    }

    private fun beginPomodoroPhase(targetKind: TimerKind) {
        kind = targetKind
        val mins = if (targetKind == TimerKind.POMODORO_FOCUS) pomodoroFocusMin else pomodoroBreakMin
        totalDurationMs = mins * 60_000L
        accumulatedMs = totalDurationMs
        lastResumeRealtimeMs = System.currentTimeMillis()
        isRunning = true
        isActiveSession = true
        if (targetKind == TimerKind.POMODORO_FOCUS) {
            mutedNotifCount = 0
        }
        coordinator.onFocusMuteStateChanged(
            active = targetKind == TimerKind.POMODORO_FOCUS && focusMuteEnabled,
            mutedCount = mutedNotifCount
        )
        startLoop()
    }

    fun skipPomodoroPhase() {
        if (!isActiveSession) return
        when (kind) {
            TimerKind.POMODORO_FOCUS -> {
                coordinator.vibratePomodoroCue()
                beginPomodoroPhase(TimerKind.POMODORO_BREAK)
            }
            TimerKind.POMODORO_BREAK -> {
                pomodoroCycle++
                coordinator.vibratePomodoroCue()
                beginPomodoroPhase(TimerKind.POMODORO_FOCUS)
            }
            else -> Unit
        }
    }

    fun togglePomodoroFocusMute() {
        if (!isActiveSession || (kind != TimerKind.POMODORO_FOCUS && kind != TimerKind.POMODORO_BREAK)) return
        focusMuteEnabled = !focusMuteEnabled
        coordinator.onFocusMuteStateChanged(
            active = isFocusMuteCurrentlyActive(),
            mutedCount = mutedNotifCount
        )
        emitCurrent(computeDisplayMs())
    }

    fun incrementFocusMutedCount() {
        if (!isFocusMuteCurrentlyActive()) return
        mutedNotifCount++
        coordinator.onFocusMuteStateChanged(active = true, mutedCount = mutedNotifCount)
        emitCurrent(computeDisplayMs())
    }

    fun togglePauseResume() {
        if (!isActiveSession) return
        val now = System.currentTimeMillis()
        if (isRunning) {
            val delta = (now - lastResumeRealtimeMs).coerceAtLeast(0L)
            accumulatedMs = if (isCountdownLike) {
                (accumulatedMs - delta).coerceAtLeast(0L)
            } else {
                accumulatedMs + delta
            }
            isRunning = false
            tickJob?.cancel()
            emitCurrent(accumulatedMs)
        } else {
            lastResumeRealtimeMs = now
            isRunning = true
            startLoop()
        }
    }

    fun addOneMinute() {
        if (!isActiveSession || !isCountdownLike) return
        totalDurationMs += 60_000L
        accumulatedMs += 60_000L
        emitCurrent(computeDisplayMs())
    }

    fun stopAndClear() {
        tickJob?.cancel()
        tickJob = null
        isRunning = false
        isActiveSession = false
        mutedNotifCount = 0
        coordinator.onFocusMuteStateChanged(active = false, mutedCount = 0)
        coordinator.removeItem(INTERNAL_TIMER_ID)
    }

    private fun startLoop() {
        tickJob?.cancel()
        lastEmittedSecond = -1L
        tickJob = scope.launch {
            while (isActive && isRunning && isActiveSession) {
                val currentMs = computeDisplayMs()
                val wholeSec = (currentMs / 1000L).coerceAtLeast(0L)
                if (wholeSec != lastEmittedSecond) {
                    lastEmittedSecond = wholeSec
                    emitCurrent(currentMs)
                }
                if (isCountdownLike && currentMs <= 0L) {
                    if (kind == TimerKind.POMODORO_FOCUS) {
                        coordinator.onPomodoroFocusCompleted(pomodoroFocusMin)
                        coordinator.vibratePomodoroCue()
                        beginPomodoroPhase(TimerKind.POMODORO_BREAK)
                        break
                    } else if (kind == TimerKind.POMODORO_BREAK) {
                        pomodoroCycle++
                        coordinator.vibratePomodoroCue()
                        beginPomodoroPhase(TimerKind.POMODORO_FOCUS)
                        break
                    } else {
                        isRunning = false
                        emitCurrent(0L)
                        delay(2500L)
                        if (!isRunning && isActiveSession) {
                            stopAndClear()
                        }
                        break
                    }
                }
                val sleepMs = if (isCountdownLike) {
                    val rem = currentMs % 1000L
                    if (rem in 50L..999L) rem + 15L else 980L
                } else {
                    (1000L - (currentMs % 1000L)).coerceIn(100L, 1000L) + 15L
                }
                delay(sleepMs)
            }
        }
    }

    private fun computeDisplayMs(): Long {
        if (!isRunning) return accumulatedMs
        val delta = (System.currentTimeMillis() - lastResumeRealtimeMs).coerceAtLeast(0L)
        return if (isCountdownLike) {
            (accumulatedMs - delta).coerceAtLeast(0L)
        } else {
            accumulatedMs + delta
        }
    }

    private fun emitCurrent(displayMs: Long) {
        val s = coordinator.currentStrings()
        val label = when (kind) {
            TimerKind.COUNTDOWN -> if (displayMs <= 0L) s.timerTimeUp else s.timerCountdown
            TimerKind.STOPWATCH -> s.timerStopwatch
            TimerKind.RECORDER -> s.timerRecorder
            TimerKind.POMODORO_FOCUS -> s.pomodoroFocusTitle(pomodoroCycle)
            TimerKind.POMODORO_BREAK -> s.pomodoroBreakTitle(pomodoroCycle)
        }
        val color = when {
            kind == TimerKind.COUNTDOWN && displayMs <= 0L -> 0xFFF38BA8.toInt()
            kind == TimerKind.POMODORO_BREAK -> 0xFFA6E3A1.toInt()
            kind == TimerKind.POMODORO_FOCUS -> 0xFFB4BEFE.toInt()
            kind == TimerKind.STOPWATCH -> 0xFF89B4FA.toInt()
            else -> 0xFFB4BEFE.toInt()
        }
        coordinator.upsertPersistentItem(
            TimerIslandItem(
                id = INTERNAL_TIMER_ID,
                accentColor = color,
                kind = kind,
                label = label,
                totalDurationMs = totalDurationMs,
                remainingOrElapsedMs = displayMs,
                isRunning = isRunning,
                isInternal = true,
                pomodoroCycle = pomodoroCycle,
                pomodoroFocusMin = pomodoroFocusMin,
                pomodoroBreakMin = pomodoroBreakMin,
                focusMuteActive = focusMuteEnabled && kind == TimerKind.POMODORO_FOCUS,
                mutedNotifCount = mutedNotifCount
            )
        )
    }
}
