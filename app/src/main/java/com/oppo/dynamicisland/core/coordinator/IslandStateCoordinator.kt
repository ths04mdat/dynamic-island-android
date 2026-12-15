package com.oppo.dynamicisland.core.coordinator

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.PersistableBundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.VibratorManager
import android.provider.Settings
import android.widget.Toast
import com.oppo.dynamicisland.core.i18n.IslandStrings
import com.oppo.dynamicisland.core.i18n.stringsFor
import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.BluetoothIslandItem
import com.oppo.dynamicisland.core.model.CalendarDayAgenda
import com.oppo.dynamicisland.core.model.CalendarEventEntry
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.ConnectedEarbudsInfo
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.IdlePillInfoMode
import com.oppo.dynamicisland.core.model.IslandAlarm
import com.oppo.dynamicisland.core.model.IslandDisplayMode
import com.oppo.dynamicisland.core.model.IslandItem
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.IslandUiState
import com.oppo.dynamicisland.core.model.LoopMode
import com.oppo.dynamicisland.core.model.LyricsUiState
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.MediaQueueTrack
import com.oppo.dynamicisland.core.model.MediaSessionSummary
import com.oppo.dynamicisland.core.model.NavDirection
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.NotificationActionSummary
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.OtpIslandItem
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.PriorityTier
import com.oppo.dynamicisland.core.model.QuickActionsIslandItem
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.core.model.RingerIslandItem
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.core.model.SleepTimerMode
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.UnlockIslandItem
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.WalletPaymentIslandItem
import com.oppo.dynamicisland.core.model.WeatherSnapshot
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.core.settings.SafeSettingsManager
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.providers.alarm.IslandAlarmRingingService
import com.oppo.dynamicisland.providers.alarm.IslandAlarmScheduler
import com.oppo.dynamicisland.providers.alarm.SystemAlarmBridge
import com.oppo.dynamicisland.providers.calendar.CalendarAgendaProvider
import com.oppo.dynamicisland.providers.calendar.SystemCalendarEventInput
import com.oppo.dynamicisland.providers.live.InternalTimerEngine
import com.oppo.dynamicisland.providers.media.LyricsProvider
import com.oppo.dynamicisland.providers.notification.NotificationActionStore
import com.oppo.dynamicisland.providers.tools.NetworkSpeedMonitor
import com.oppo.dynamicisland.providers.tools.QuickControlsHelper
import com.oppo.dynamicisland.providers.tools.WeatherProvider
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Central state coordinator for Dynamic Island v3.3.0:
 * - Configurable Expanded Panel auto-collapse timer (default 10s, paused while Live Lyrics / Reply / Ringing Call active)
 * - Notification deferral queue while any panel is expanded (zero mid-action interruption!)
 * - Circular looping horizontal swipe across Media/Call <-> Controls <-> Apps <-> Calendar
 * - On-demand Live Synced Lyrics & interactive Play Queue (0% background drain when collapsed)
 * - Today + Weekly Google Calendar agenda
 * - Independent Home/Lock 6-type Island calibration & Pastel aesthetic
 */
class IslandStateCoordinator(
    private val context: Context,
    private val prefsRepo: PreferencesRepository,
    private val safeSettingsManager: SafeSettingsManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val activeItems = LinkedHashMap<String, IslandItem>()
    private var preferredPrimaryId: String? = null
    private var snoozedMediaSignature: String? = null
    private var minimizedSingleToBubbleId: String? = null

    private data class DeferredTransient(
        val item: IslandItem,
        val durationMs: Long,
        val queuedAtMs: Long
    )

    private val deferredTransients = ArrayDeque<DeferredTransient>()
    private var deferredDrainJob: Job? = null

    private var transientJob: Job? = null
    private var autoCollapseJob: Job? = null
    private var lazyBatteryJob: Job? = null
    private var lyricsFetchJob: Job? = null
    private var weatherFetchJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var bankingAutoResumeJob: Job? = null
    private var superVoocHandshakeJob: Job? = null
    private var activeTransientItem: IslandItem? = null

    val timerEngine = InternalTimerEngine(this)
    val networkSpeedMonitor = NetworkSpeedMonitor(context)
    val quickControls = QuickControlsHelper(context)
    val calendarProvider = CalendarAgendaProvider(context)
    val lyricsProvider = LyricsProvider(context)
    val weatherProvider = WeatherProvider(context)

    private var isQuickActionsOpen: Boolean = false
    private var quickActionsPage: Int = 0
    private var isExpanded: Boolean = false
    private var isPinnedExpanded: Boolean = false
    private var isReplyInputFocused: Boolean = false
    private var isLyricsEnabled: Boolean = false
    private var isQueueOpen: Boolean = false
    private var isSleepTimerMenuOpen: Boolean = false
    private var lyricsState: LyricsUiState = LyricsUiState.Idle
    private var lyricsOffsetMs: Long = 0L
    private var lastLyricsTrackKey: String? = null
    private var sleepTimerMode: SleepTimerMode = SleepTimerMode.OFF
    private var sleepTimerRemainingMs: Long = 0L
    private var sleepEndTrackSignature: String? = null
    private var availableMediaSessions: List<MediaSessionSummary> = emptyList()
    private var weatherSnapshot: WeatherSnapshot? = null
    private var panelTransitionDir: Int = 0

    private var isLocked: Boolean = false
    private var isScreenOff: Boolean = false
    private var isLandscape: Boolean = false
    private var foregroundPackage: String? = null

    private var isTorchOn: Boolean = false
    private var torchLevel: Int = 1
    private var torchMaxLevel: Int = 1
    private var rearFlashCameraId: String? = null

    private var isCameraInUse: Boolean = false
    private var isMicInUse: Boolean = false
    private var connectedEarbuds: ConnectedEarbudsInfo? = null
    private var todayCalendarEvents: List<CalendarEventEntry> = emptyList()
    private var weekCalendarDays: List<CalendarDayAgenda> = emptyList()
    private var nextWeekCalendarDays: List<CalendarDayAgenda> = emptyList()
    private var calendarWeekMode: Boolean = false
    private var calendarWeekOffset: Int = 0
    private var isFocusMuteActive: Boolean = false
    private var focusMutedNotifCount: Int = 0
    private var hasCalendarPermission: Boolean = false
    private var nextSystemAlarmTriggerMs: Long? = null
    private var lastCalendarFetchMs: Long = 0L

    private var batteryPct: Int = 100
    private var isCharging: Boolean = false
    private var chargeLimitAlertFired: Boolean = false
    private var isBankingPaused: Boolean = false
    private var bankingResumeRemainingSec: Int = 0
    private var lyricsCacheCount: Int = 0
    private var lyricsCacheBytes: Long = 0L
    private var activeOverlayHost: OverlayHostMode? = null
    private var accessibilityBound: Boolean = false
    private var notificationServiceConnected: Boolean = false
    private var currentPrefs: IslandPreferences = IslandPreferences()

    private val _uiState = MutableStateFlow(IslandUiState())
    val uiState: StateFlow<IslandUiState> = _uiState.asStateFlow()

    var mediaTransportHandler: MediaTransportHandler? = null
    var systemActionHandler: SystemActionHandler? = null
    var notificationActionHandler: NotificationActionHandler? = null

    interface MediaTransportHandler {
        fun onPlayPause()
        fun onNext()
        fun onPrevious()
        fun onSeekTo(positionMs: Long)
        fun onToggleShuffle()
        fun onCycleLoopMode()
        fun onToggleLike()
        fun onSkipToQueueItem(queueId: Long)
        fun onSwitchMediaSession(sessionId: String)
        fun onOpenMediaApp()
        fun onCloseMediaPlayer()
    }

    interface SystemActionHandler {
        fun onTakeScreenshot()
        fun onLockScreen()
        fun onLaunchIntent(intent: Intent, asFloatingWindow: Boolean = false): Boolean
    }

    interface NotificationActionHandler {
        fun onOpenNotification(key: String, sourcePackage: String, asFloatingWindow: Boolean = false)
        fun onSendQuickReply(key: String, text: String): Boolean
        fun onMarkRead(key: String)
        fun onDismissNotification(key: String)
        fun onTriggerAction(key: String, actionIndex: Int)
        fun onAnswerCall(key: String)
        fun onDeclineCall(key: String)
        fun onMuteCall(key: String): Boolean
    }

    init {
        probeTorchCapabilities()
        readInitialBatteryState()
        hasCalendarPermission = calendarProvider.hasCalendarPermission()
        nextSystemAlarmTriggerMs = SystemAlarmBridge.readNextSystemAlarmTriggerMs(context)
        weatherSnapshot = weatherProvider.loadCachedSnapshot()
        scope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val wasMasterEnabled = currentPrefs.masterEnabled
                val prevCollapseSec = currentPrefs.expandedAutoCollapseSec
                val prevCustomEvents = currentPrefs.customCalendarEvents
                currentPrefs = prefs
                torchLevel = prefs.torchStrengthLevel.coerceIn(1, torchMaxLevel.coerceAtLeast(1))
                if (wasMasterEnabled && !prefs.masterEnabled && prefs.suppressNativeHeadsUp) {
                    safeSettingsManager.restoreOriginalSettings()
                }
                if (!prefs.masterEnabled) {
                    isExpanded = false
                    isQuickActionsOpen = false
                    isReplyInputFocused = false
                    stopLyricsAndQueue()
                    deferredTransients.clear()
                }
                if (prevCustomEvents != prefs.customCalendarEvents) {
                    refreshCalendarToday(force = true)
                }
                recomputeState(resetAutoCollapse = prevCollapseSec != prefs.expandedAutoCollapseSec)
            }
        }
    }

    fun currentStrings(): IslandStrings = stringsFor(currentPrefs.appLanguage)

    private fun probeTorchCapabilities() {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        try {
            val rearId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: return
            rearFlashCameraId = rearId
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val chars = cm.getCameraCharacteristics(rearId)
                val maxLvl = chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                torchMaxLevel = maxLvl.coerceAtLeast(1)
                val defaultLvl = chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL) ?: 1
                torchLevel = defaultLvl.coerceIn(1, torchMaxLevel)
            }
        } catch (e: Exception) {
            IslandLogger.warn("Coordinator", "Probe torch capabilities failed", e)
        }
    }

    fun onExternalTorchStateChanged(enabled: Boolean) {
        if (isTorchOn != enabled) {
            isTorchOn = enabled
            recomputeState()
        }
    }

    fun updatePrivacyIndicators(cameraInUse: Boolean? = null, micInUse: Boolean? = null) {
        var changed = false
        if (cameraInUse != null && isCameraInUse != cameraInUse) {
            isCameraInUse = cameraInUse
            changed = true
        }
        if (micInUse != null && isMicInUse != micInUse) {
            isMicInUse = micInUse
            changed = true
        }
        if (changed) recomputeState()
    }

    fun updateConnectedEarbuds(info: ConnectedEarbudsInfo?) {
        if (connectedEarbuds != info) {
            connectedEarbuds = info
            recomputeState()
        }
    }

    // --- Auto-Collapse Timer ---

    /**
     * Resets the expanded panel auto-collapse inactivity countdown whenever the user touches,
     * scrolls, drags, or taps anywhere inside an expanded panel.
     */
    fun notifyExpandedUserInteraction() {
        val st = _uiState.value
        if (st.displayMode == IslandDisplayMode.EXPANDED) {
            scheduleAutoCollapseIfEligible(st.displayMode, st.primaryItem, restart = true)
        }
    }

    private fun scheduleAutoCollapseIfEligible(
        mode: IslandDisplayMode,
        primary: IslandItem?,
        restart: Boolean
    ) {
        val sec = currentPrefs.expandedAutoCollapseSec
        val pausedByLyrics = isLyricsEnabled && primary is MediaIslandItem
        val pausedByRingingCall = primary is CallIslandItem && !primary.isOngoing && primary.hasAnswerAction
        val pausedByRingingAlarm = primary is AlarmRingingIslandItem
        val eligible = mode == IslandDisplayMode.EXPANDED &&
            sec > 0 &&
            !isPinnedExpanded &&
            !isReplyInputFocused &&
            !pausedByLyrics &&
            !pausedByRingingCall &&
            !pausedByRingingAlarm

        if (!eligible) {
            autoCollapseJob?.cancel()
            autoCollapseJob = null
            return
        }

        if (!restart && autoCollapseJob?.isActive == true) {
            return
        }

        autoCollapseJob?.cancel()
        autoCollapseJob = scope.launch {
            delay(sec * 1000L)
            val latest = _uiState.value
            val stillLyrics = isLyricsEnabled && latest.primaryItem is MediaIslandItem
            val stillRinging = (latest.primaryItem is CallIslandItem &&
                !latest.primaryItem.isOngoing &&
                latest.primaryItem.hasAnswerAction) ||
                latest.primaryItem is AlarmRingingIslandItem
            if (latest.displayMode == IslandDisplayMode.EXPANDED &&
                !isPinnedExpanded &&
                !isReplyInputFocused &&
                !stillLyrics &&
                !stillRinging
            ) {
                collapse(force = true)
            }
        }
    }

    // --- Live Lyrics & Play Queue (Zero Background Battery when Collapsed!) ---

    private fun stopLyricsAndQueue() {
        isLyricsEnabled = false
        isQueueOpen = false
        isSleepTimerMenuOpen = false
        lyricsFetchJob?.cancel()
        lyricsFetchJob = null
        lyricsState = LyricsUiState.Idle
        lastLyricsTrackKey = null
    }

    fun toggleMediaLyrics() {
        val media = _uiState.value.primaryItem as? MediaIslandItem ?: return
        if (isLyricsEnabled) {
            isLyricsEnabled = false
            lyricsFetchJob?.cancel()
            lyricsFetchJob = null
            lyricsState = LyricsUiState.Idle
            lastLyricsTrackKey = null
            recomputeState(resetAutoCollapse = true)
        } else {
            isQueueOpen = false
            isSleepTimerMenuOpen = false
            isLyricsEnabled = true
            autoCollapseJob?.cancel()
            autoCollapseJob = null
            ensureLyricsLoadedForMedia(media)
            recomputeState()
        }
    }

    fun toggleMediaQueue() {
        if (_uiState.value.primaryItem !is MediaIslandItem) return
        isQueueOpen = !isQueueOpen
        if (isQueueOpen) {
            isLyricsEnabled = false
            isSleepTimerMenuOpen = false
            lyricsFetchJob?.cancel()
            lyricsFetchJob = null
            lyricsState = LyricsUiState.Idle
            lastLyricsTrackKey = null
        }
        recomputeState(resetAutoCollapse = true)
    }

    fun toggleSleepTimerMenu() {
        if (_uiState.value.primaryItem !is MediaIslandItem) return
        isSleepTimerMenuOpen = !isSleepTimerMenuOpen
        if (isSleepTimerMenuOpen) {
            isQueueOpen = false
            isLyricsEnabled = false
            lyricsFetchJob?.cancel()
            lyricsFetchJob = null
            lyricsState = LyricsUiState.Idle
            lastLyricsTrackKey = null
        }
        recomputeState(resetAutoCollapse = true)
    }

    fun adjustLyricsOffset(deltaMs: Long) {
        notifyExpandedUserInteraction()
        lyricsOffsetMs = (lyricsOffsetMs + deltaMs).coerceIn(-5_000L, 5_000L)
        val trackKey = lastLyricsTrackKey
        val savedOffset = lyricsOffsetMs
        if (!trackKey.isNullOrBlank()) {
            scope.launch(Dispatchers.IO) {
                lyricsProvider.saveTrackOffsetMs(trackKey, savedOffset)
            }
        }
        recomputeState()
    }

    fun resetLyricsOffset() {
        notifyExpandedUserInteraction()
        if (lyricsOffsetMs != 0L) {
            lyricsOffsetMs = 0L
            val trackKey = lastLyricsTrackKey
            if (!trackKey.isNullOrBlank()) {
                scope.launch(Dispatchers.IO) {
                    lyricsProvider.saveTrackOffsetMs(trackKey, 0L)
                }
            }
            recomputeState()
        }
    }

    fun toggleLyricsTwoLineMode() {
        notifyExpandedUserInteraction()
        val next = !currentPrefs.lyricsTwoLineMode
        scope.launch { prefsRepo.setLyricsTwoLineMode(next) }
    }

    fun toggleCurrentMediaLike() {
        notifyExpandedUserInteraction()
        val media = _uiState.value.primaryItem as? MediaIslandItem ?: return
        if (media.isDemo) {
            activeItems[media.id] = media.copy(isLiked = !media.isLiked)
            recomputeState()
            return
        }
        mediaTransportHandler?.onToggleLike()
    }

    fun updateAvailableMediaSessions(sessions: List<MediaSessionSummary>) {
        if (availableMediaSessions != sessions) {
            availableMediaSessions = sessions
            recomputeState()
        }
    }

    fun cycleNextMediaSession() {
        notifyExpandedUserInteraction()
        val sessions = availableMediaSessions
        if (sessions.size < 2) return
        val curIdx = sessions.indexOfFirst { it.isSelected }.coerceAtLeast(0)
        val next = sessions[(curIdx + 1) % sessions.size]
        mediaTransportHandler?.onSwitchMediaSession(next.id)
    }

    fun setSleepTimer(mode: SleepTimerMode) {
        notifyExpandedUserInteraction()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        sleepEndTrackSignature = null
        sleepTimerMode = mode
        isSleepTimerMenuOpen = false

        when (mode) {
            SleepTimerMode.OFF -> {
                sleepTimerRemainingMs = 0L
                recomputeState(resetAutoCollapse = true)
            }
            SleepTimerMode.END_OF_TRACK -> {
                val media = activeItems.values.firstOrNull { it is MediaIslandItem } as? MediaIslandItem
                sleepEndTrackSignature = media?.let { "${it.sourcePackage}|${it.title}" }
                sleepTimerRemainingMs = 0L
                recomputeState(resetAutoCollapse = true)
            }
            SleepTimerMode.MINUTES_15, SleepTimerMode.MINUTES_30, SleepTimerMode.MINUTES_45 -> {
                sleepTimerRemainingMs = mode.durationMinutes * 60_000L
                recomputeState(resetAutoCollapse = true)
                sleepTimerJob = scope.launch {
                    while (sleepTimerRemainingMs > 5_000L) {
                        delay(1_000L)
                        sleepTimerRemainingMs = (sleepTimerRemainingMs - 1_000L).coerceAtLeast(0L)
                        recomputeState()
                    }
                    // Smooth 5-second volume fade-out before pausing media, then restore volume cleanly
                    val originalVol = quickControls.getRawMediaVolume()
                    val steps = 10
                    for (i in 1..steps) {
                        val target = ((originalVol * (steps - i)) / steps).coerceAtLeast(0)
                        quickControls.setRawMediaVolume(target)
                        sleepTimerRemainingMs = ((steps - i) * 500L).coerceAtLeast(0L)
                        recomputeState()
                        delay(500L)
                    }
                    pauseActiveMediaForSleepTimer()
                    delay(450L)
                    if (originalVol > 0) {
                        quickControls.setRawMediaVolume(originalVol)
                    }
                    sleepTimerMode = SleepTimerMode.OFF
                    sleepTimerRemainingMs = 0L
                    recomputeState()
                }
            }
        }
    }

    private fun pauseActiveMediaForSleepTimer() {
        val activeMedia = activeItems.values.firstOrNull { it is MediaIslandItem } as? MediaIslandItem ?: return
        if (!activeMedia.isPlaying) return
        if (activeMedia.isDemo) {
            activeItems[activeMedia.id] = activeMedia.copy(
                isPlaying = false,
                lastPositionUpdateMs = System.currentTimeMillis()
            )
        } else {
            mediaTransportHandler?.onPlayPause()
        }
    }

    // --- Hybrid Weather (Passive Notification + On-Demand Open-Meteo, 0% Background Drain) ---

    fun updateWeatherFromNotification(snapshot: WeatherSnapshot) {
        if (weatherSnapshot != snapshot) {
            weatherSnapshot = snapshot
            recomputeState()
        }
    }

    fun refreshWeatherOnDemand(force: Boolean = false) {
        if (!currentPrefs.weatherEnabled) return
        if (!force && weatherFetchJob?.isActive == true) return
        val useLoc = currentPrefs.weatherUseDeviceLocation
        val city = currentPrefs.weatherCityName
        val lat = currentPrefs.weatherCityLat
        val lon = currentPrefs.weatherCityLon
        weatherFetchJob?.cancel()
        weatherFetchJob = scope.launch {
            val fresh = withContext(Dispatchers.IO) {
                weatherProvider.resolveWeatherOnDemand(
                    useDeviceLocation = useLoc,
                    fallbackCityName = city,
                    fallbackLat = lat,
                    fallbackLon = lon,
                    forceRefresh = force
                )
            }
            if (fresh != null) {
                weatherSnapshot = fresh
                recomputeState()
            }
        }
    }

    fun openWeatherAppOrRefresh() {
        notifyExpandedUserInteraction()
        val intent = weatherProvider.buildOpenWeatherAppIntent()
        if (intent != null) {
            collapse(force = true)
            launchIntentFromOverlay(intent)
        } else {
            refreshWeatherOnDemand(force = true)
        }
    }

    fun onQueueTrackSelected(queueId: Long) {
        notifyExpandedUserInteraction()
        val media = _uiState.value.primaryItem as? MediaIslandItem ?: return
        if (media.isDemo) {
            val picked = media.queueTracks.firstOrNull { it.queueId == queueId } ?: return
            val updatedQueue = media.queueTracks.map { it.copy(isCurrent = it.queueId == queueId) }
            activeItems[media.id] = media.copy(
                title = picked.title,
                artist = picked.artist,
                positionMs = 0L,
                isPlaying = true,
                lastPositionUpdateMs = System.currentTimeMillis(),
                queueTracks = updatedQueue
            )
            recomputeState(resetAutoCollapse = true)
            return
        }
        mediaTransportHandler?.onSkipToQueueItem(queueId)
    }

    fun retryLyricsFetch() {
        notifyExpandedUserInteraction()
        val media = _uiState.value.primaryItem as? MediaIslandItem ?: return
        lastLyricsTrackKey = null
        lyricsState = LyricsUiState.Idle
        ensureLyricsLoadedForMedia(media, bypassCircuitBreaker = true)
        recomputeState(resetAutoCollapse = true)
    }

    private fun ensureLyricsLoadedForMedia(media: MediaIslandItem, bypassCircuitBreaker: Boolean = false) {
        val trackKey = lyricsProvider.buildTrackKey(media.title, media.artist)
        if (trackKey == lastLyricsTrackKey &&
            lyricsState !is LyricsUiState.Idle &&
            lyricsState !is LyricsUiState.NetworkError
        ) {
            return
        }
        val trackChanged = trackKey != lastLyricsTrackKey
        if (trackChanged) {
            lyricsOffsetMs = 0L
        }
        lastLyricsTrackKey = trackKey

        if (media.isDemo) {
            lyricsFetchJob?.cancel()
            lyricsState = lyricsProvider.getDemoLyrics(trackKey)
            return
        }

        if (trackChanged) {
            scope.launch {
                val restored = withContext(Dispatchers.IO) { lyricsProvider.getTrackOffsetMs(trackKey) }
                if (lastLyricsTrackKey == trackKey && lyricsOffsetMs == 0L && restored != 0L) {
                    lyricsOffsetMs = restored
                    recomputeState()
                }
            }
        }

        lyricsProvider.getCached(media.title, media.artist)?.let { cached ->
            lyricsFetchJob?.cancel()
            lyricsState = cached
            return
        }

        lyricsState = LyricsUiState.Loading
        lyricsFetchJob?.cancel()
        lyricsFetchJob = scope.launch {
            val fetched = withContext(Dispatchers.IO) {
                lyricsProvider.fetchLyrics(
                    title = media.title,
                    artist = media.artist,
                    durationMs = media.durationMs,
                    bypassCircuitBreaker = bypassCircuitBreaker
                )
            }
            if (isLyricsEnabled && isExpanded && !isScreenOff && lastLyricsTrackKey == trackKey) {
                lyricsState = fetched
                recomputeState()
            }
        }
    }

    // --- Calendar (Today + This Week <-> Next Week + Next-Class Countdown) ---

    fun setCalendarWeekMode(weekMode: Boolean) {
        notifyExpandedUserInteraction()
        if (calendarWeekMode != weekMode) {
            calendarWeekMode = weekMode
            if (!weekMode) calendarWeekOffset = 0
            if (weekMode && weekCalendarDays.isEmpty()) {
                refreshCalendarToday(force = true)
            } else {
                recomputeState()
            }
        }
    }

    fun setCalendarWeekOffset(offset: Int) {
        notifyExpandedUserInteraction()
        val clamped = offset.coerceIn(0, 1)
        if (calendarWeekOffset != clamped) {
            calendarWeekOffset = clamped
            if (clamped == 1 && nextWeekCalendarDays.isEmpty()) {
                refreshCalendarToday(force = true)
            } else {
                recomputeState()
            }
        }
    }

    fun refreshNextSystemAlarm() {
        val nextMs = SystemAlarmBridge.readNextSystemAlarmTriggerMs(context)
        if (nextSystemAlarmTriggerMs != nextMs) {
            nextSystemAlarmTriggerMs = nextMs
            recomputeState()
        }
    }

    fun refreshCalendarToday(force: Boolean = false) {
        val granted = calendarProvider.hasCalendarPermission()
        val customEvents = currentPrefs.customCalendarEvents
        hasCalendarPermission = granted
        nextSystemAlarmTriggerMs = SystemAlarmBridge.readNextSystemAlarmTriggerMs(context)
        if (!granted && customEvents.isEmpty()) {
            todayCalendarEvents = emptyList()
            weekCalendarDays = emptyList()
            nextWeekCalendarDays = emptyList()
            recomputeState()
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (!force && (now - lastCalendarFetchMs) < 120_000L && weekCalendarDays.isNotEmpty() && nextWeekCalendarDays.isNotEmpty()) {
            recomputeState()
            return
        }
        lastCalendarFetchMs = now
        scope.launch {
            val (thisWeek, nextWeek) = withContext(Dispatchers.IO) {
                calendarProvider.loadWeekAgenda(0, customEvents) to calendarProvider.loadWeekAgenda(1, customEvents)
            }
            weekCalendarDays = thisWeek
            nextWeekCalendarDays = nextWeek
            todayCalendarEvents = thisWeek.firstOrNull { it.isToday }?.events.orEmpty()
            recomputeState()
        }
    }

    fun openQuickCalendarAdd(editEventId: Long = 0L, editSystemEventId: Long = 0L) {
        collapse(force = true)
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra("open_add_calendar_event", true)
            if (editEventId != 0L) {
                putExtra("edit_calendar_event_id", editEventId)
            }
            if (editSystemEventId != 0L) {
                putExtra("edit_system_calendar_event_id", editSystemEventId)
            }
        }
        if (intent != null) {
            launchIntentFromOverlay(intent)
        }
    }

    fun saveSystemCalendarEvent(
        input: SystemCalendarEventInput,
        editSystemEventId: Long = 0L
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                if (editSystemEventId > 0L) {
                    calendarProvider.updateSystemEvent(editSystemEventId, input)
                } else {
                    calendarProvider.insertSystemEvent(input) != null
                }
            }
            if (ok && input.calendarId > 0L) {
                prefsRepo.setDefaultWriteCalendarId(input.calendarId)
            }
            refreshCalendarToday(force = true)
            withContext(Dispatchers.Main) {
                val msg = when {
                    !ok -> currentStrings().toastCalendarSyncFail
                    editSystemEventId > 0L -> currentStrings().toastCalendarUpdated(input.title)
                    else -> currentStrings().toastCalendarSynced(input.title)
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deleteSystemCalendarEvent(eventId: Long) {
        notifyExpandedUserInteraction()
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                calendarProvider.deleteSystemEvent(eventId)
            }
            refreshCalendarToday(force = true)
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    if (ok) currentStrings().toastCalendarDeleted else currentStrings().toastCalendarSyncFail,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun migrateLegacyCalendarEventsToGoogle(targetCalendarId: Long) {
        scope.launch {
            val legacy = currentPrefs.customCalendarEvents
            if (legacy.isEmpty()) return@launch
            val migratedIds = withContext(Dispatchers.IO) {
                val done = mutableListOf<Long>()
                for (ev in legacy) {
                    val inserted = calendarProvider.insertSystemEvent(
                        SystemCalendarEventInput(
                            calendarId = targetCalendarId,
                            title = ev.title,
                            location = ev.location,
                            dateEpochDay = ev.dateEpochDay,
                            startMinuteOfDay = ev.startMinuteOfDay,
                            durationMinutes = ev.durationMinutes,
                            repeat = ev.repeat,
                            preferredColorArgb = null,
                            reminderMinutes = 15
                        )
                    )
                    if (inserted != null) {
                        done.add(ev.id)
                    }
                }
                done
            }
            for (id in migratedIds) {
                prefsRepo.deleteCustomCalendarEvent(id)
            }
            if (targetCalendarId > 0L && migratedIds.isNotEmpty()) {
                prefsRepo.setDefaultWriteCalendarId(targetCalendarId)
            }
            refreshCalendarToday(force = true)
            withContext(Dispatchers.Main) {
                val msg = if (migratedIds.isNotEmpty()) {
                    currentStrings().toastCalendarMigrated(migratedIds.size)
                } else {
                    currentStrings().toastCalendarSyncFail
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveCustomCalendarEvent(event: CustomCalendarEvent) {
        scope.launch {
            prefsRepo.upsertCustomCalendarEvent(event)
            refreshCalendarToday(force = true)
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    currentStrings().toastCustomEventSaved(event.title),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun deleteCustomCalendarEvent(eventId: Long) {
        notifyExpandedUserInteraction()
        scope.launch {
            prefsRepo.deleteCustomCalendarEvent(eventId)
            refreshCalendarToday(force = true)
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    currentStrings().toastCustomEventDeleted,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // --- Pomodoro Study Mode, Focus Mute & Quick Study Pin (v4.2.0) ---

    fun startPomodoro(
        focusMin: Int = currentPrefs.pomodoroFocusMin,
        breakMin: Int = currentPrefs.pomodoroBreakMin
    ) {
        minimizedSingleToBubbleId = null
        preferredPrimaryId = null
        collapse(force = true)
        timerEngine.startPomodoro(
            focusMin = focusMin,
            breakMin = breakMin,
            focusMute = currentPrefs.pomodoroFocusMuteEnabled
        )
    }

    fun onFocusMuteStateChanged(active: Boolean, mutedCount: Int) {
        if (isFocusMuteActive != active || focusMutedNotifCount != mutedCount) {
            isFocusMuteActive = active
            focusMutedNotifCount = mutedCount
            recomputeState()
        }
    }

    fun isFocusMuteBlockingNotifications(): Boolean = timerEngine.isFocusMuteCurrentlyActive()

    fun recordFocusMutedNotification() {
        timerEngine.incrementFocusMutedCount()
    }

    fun vibratePomodoroCue() {
        try {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(140L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } catch (_: Exception) {
        }
    }

    fun onPomodoroFocusCompleted(focusMinutes: Int) {
        val todayIso = try {
            LocalDate.now().toString()
        } catch (_: Exception) {
            ""
        }
        scope.launch {
            prefsRepo.recordCompletedFocusSession(focusMinutes, todayIso)
        }
    }

    fun refreshLyricsCacheStats() {
        scope.launch(Dispatchers.IO) {
            val (count, bytes) = lyricsProvider.getDiskCacheStats()
            withContext(Dispatchers.Main) {
                if (lyricsCacheCount != count || lyricsCacheBytes != bytes) {
                    lyricsCacheCount = count
                    lyricsCacheBytes = bytes
                    recomputeState()
                }
            }
        }
    }

    fun clearLyricsDiskCache() {
        scope.launch(Dispatchers.IO) {
            val removed = lyricsProvider.clearDiskCache()
            withContext(Dispatchers.Main) {
                lyricsCacheCount = 0
                lyricsCacheBytes = 0L
                recomputeState()
                Toast.makeText(context, currentStrings().toastLyricsCacheCleared(removed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun copyLyricLineToClipboard(line: String) {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed == "•  •  •") return
        notifyExpandedUserInteraction()
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("lyric_line", trimmed))
            Toast.makeText(context, currentStrings().toastLyricCopied, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            IslandLogger.warn("Coordinator", "Copy lyric line failed", e)
        }
    }

    /**
     * Copies an extracted OTP code using Android 13+ EXTRA_IS_SENSITIVE so the code is
     * hidden from keyboard clipboard history, and never logs the code.
     */
    fun copyOtpCodeToClipboard(code: String) {
        val clean = code.trim()
        if (clean.isEmpty()) return
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("otp", clean)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                clip.description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
            cm?.setPrimaryClip(clip)
            Toast.makeText(context, currentStrings().toastOtpCopied, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            IslandLogger.warn("Coordinator", "Copy OTP failed", e)
        }
        dismissTransientIfMatching("transient_otp")
    }

    private fun dismissTransientIfMatching(itemId: String) {
        if (activeTransientItem?.id == itemId) {
            transientJob?.cancel()
            transientJob = null
            activeTransientItem = null
            isExpanded = false
            recomputeState()
        }
    }

    fun openVnLiveActivityApp(notificationKey: String, sourcePackage: String) {
        collapse(force = true)
        notificationActionHandler?.onOpenNotification(notificationKey, sourcePackage, asFloatingWindow = false)
            ?: launchPackageFromOverlay(sourcePackage, asFloatingWindow = false)
    }

    fun triggerQuickControlAction(action: QuickControlAction) {
        when (action) {
            QuickControlAction.TORCH -> toggleFlashlight()
            QuickControlAction.POMODORO -> startPomodoro()
            QuickControlAction.TIMER_5M -> startQuickTimer(5)
            QuickControlAction.CALCULATOR -> openCalculatorApp()
            QuickControlAction.ALARM -> openAlarmManager()
            QuickControlAction.BANKING_PAUSE -> toggleBankingPause()
            QuickControlAction.SLEEP_TIMER -> {
                if (activeItems.values.any { it is MediaIslandItem }) {
                    if (sleepTimerMode == SleepTimerMode.OFF) {
                        setSleepTimer(SleepTimerMode.MINUTES_30)
                        Toast.makeText(context, currentStrings().toastSleepTimer30m, Toast.LENGTH_SHORT).show()
                    } else {
                        setSleepTimer(SleepTimerMode.OFF)
                        Toast.makeText(context, currentStrings().toastSleepTimerOff, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, currentStrings().toastNoMusicApp, Toast.LENGTH_SHORT).show()
                }
            }
            QuickControlAction.SCREENSHOT -> triggerScreenshot()
            QuickControlAction.LOCK_SCREEN -> triggerLockScreen()
        }
    }

    fun saveQuickStudyPin(text: String) {
        notifyExpandedUserInteraction()
        scope.launch { prefsRepo.setQuickStudyPinText(text) }
    }

    fun clearQuickStudyPin() {
        notifyExpandedUserInteraction()
        scope.launch { prefsRepo.setQuickStudyPinText("") }
    }

    fun openCalendarApp() {
        collapse(force = true)
        launchIntentFromOverlay(calendarProvider.buildOpenCalendarIntent())
    }

    fun requestCalendarPermissionFromOverlay() {
        collapse(force = true)
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra("request_calendar_permission", true)
        }
        if (intent != null) {
            launchIntentFromOverlay(intent)
        }
    }

    fun openAlarmManager() {
        collapse(force = true)
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra("open_alarm_manager", true)
        }
        if (intent != null) {
            launchIntentFromOverlay(intent)
        }
    }

    fun saveCustomAlarm(alarm: IslandAlarm) {
        scope.launch {
            prefsRepo.upsertCustomAlarm(alarm)
            IslandAlarmScheduler.scheduleAlarm(context, alarm)
            refreshNextSystemAlarm()
            val timeStr = IslandAlarmScheduler.formatAlarmClock(alarm.hour, alarm.minute)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, currentStrings().toastAlarmSaved(timeStr), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleCustomAlarm(alarmId: Long, enabled: Boolean) {
        scope.launch {
            prefsRepo.setCustomAlarmEnabled(alarmId, enabled)
            val updated = currentPrefs.customAlarms.firstOrNull { it.id == alarmId }?.copy(enabled = enabled)
            if (updated != null && enabled) {
                IslandAlarmScheduler.scheduleAlarm(context, updated)
            } else {
                IslandAlarmScheduler.cancelAlarm(context, alarmId)
            }
            refreshNextSystemAlarm()
        }
    }

    fun deleteCustomAlarm(alarmId: Long) {
        IslandAlarmScheduler.cancelAlarm(context, alarmId)
        scope.launch {
            prefsRepo.deleteCustomAlarm(alarmId)
            refreshNextSystemAlarm()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, currentStrings().toastAlarmDeleted, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun onNativeSystemAlarmRinging(
        notificationKey: String,
        sourcePackage: String,
        label: String,
        timeText: String
    ) {
        val item = AlarmRingingIslandItem(
            alarmId = notificationKey.hashCode().toLong(),
            sourcePackage = sourcePackage,
            label = label.ifBlank { currentStrings().alarmDefaultLabel },
            timeText = timeText,
            isDemo = false,
            nativeNotificationKey = notificationKey
        )
        transientJob?.cancel()
        activeTransientItem = null
        isQuickActionsOpen = false
        isReplyInputFocused = false
        stopLyricsAndQueue()
        minimizedSingleToBubbleId = null
        activeItems[item.id] = item
        preferredPrimaryId = item.id
        isExpanded = true
        recomputeState(resetAutoCollapse = false)
    }

    fun onNativeSystemAlarmRemoved(notificationKey: String) {
        val existing = activeItems["alarm_ringing"] as? AlarmRingingIslandItem ?: return
        if (existing.nativeNotificationKey != notificationKey) return
        activeItems.remove("alarm_ringing")
        if (preferredPrimaryId == "alarm_ringing") preferredPrimaryId = null
        isExpanded = false
        isQuickActionsOpen = false
        panelTransitionDir = 0
        refreshNextSystemAlarm()
        recomputeState()
    }

    fun onAlarmStartedRinging(alarmId: Long, label: String, timeText: String, isDemo: Boolean = false) {
        val item = AlarmRingingIslandItem(
            alarmId = alarmId,
            label = label.ifBlank { currentStrings().alarmDefaultLabel },
            timeText = timeText,
            isDemo = isDemo,
            nativeNotificationKey = null
        )
        transientJob?.cancel()
        activeTransientItem = null
        isQuickActionsOpen = false
        isReplyInputFocused = false
        stopLyricsAndQueue()
        minimizedSingleToBubbleId = null
        activeItems[item.id] = item
        preferredPrimaryId = item.id
        isExpanded = true
        recomputeState(resetAutoCollapse = false)
    }

    fun dismissRingingAlarm(stopService: Boolean = true) {
        val existing = activeItems["alarm_ringing"] as? AlarmRingingIslandItem
        val nativeKey = existing?.nativeNotificationKey
        if (nativeKey != null) {
            val handled = NotificationActionStore.triggerAlarmDismiss(nativeKey)
            if (!handled) {
                NotificationActionStore.openContentIntent(nativeKey, asFloatingWindow = false)
            }
        } else if (stopService && existing?.isDemo != true) {
            IslandAlarmRingingService.stopRinging(context)
        }
        activeItems.remove("alarm_ringing")
        if (preferredPrimaryId == "alarm_ringing") preferredPrimaryId = null
        isExpanded = false
        isQuickActionsOpen = false
        panelTransitionDir = 0
        refreshNextSystemAlarm()
        recomputeState()
        Toast.makeText(context, currentStrings().toastAlarmDismissed, Toast.LENGTH_SHORT).show()
    }

    fun snoozeRingingAlarm(minutes: Int = 5) {
        val existing = activeItems["alarm_ringing"] as? AlarmRingingIslandItem
        val nativeKey = existing?.nativeNotificationKey
        if (nativeKey != null) {
            val handled = NotificationActionStore.triggerAlarmSnooze(nativeKey)
            if (!handled) {
                NotificationActionStore.openContentIntent(nativeKey, asFloatingWindow = false)
            }
        } else if (existing != null && !existing.isDemo) {
            val uri = IslandAlarmRingingService.activeRingtoneUri
            val vib = IslandAlarmRingingService.activeVibrate
            IslandAlarmRingingService.stopRinging(context)
            IslandAlarmScheduler.scheduleSnooze(
                context = context,
                alarmId = existing.alarmId,
                label = existing.label,
                ringtoneUri = uri,
                vibrate = vib,
                snoozeMinutes = minutes
            )
        }
        activeItems.remove("alarm_ringing")
        if (preferredPrimaryId == "alarm_ringing") preferredPrimaryId = null
        isExpanded = false
        isQuickActionsOpen = false
        panelTransitionDir = 0
        refreshNextSystemAlarm()
        recomputeState()
        Toast.makeText(context, currentStrings().toastAlarmSnoozed(minutes), Toast.LENGTH_SHORT).show()
    }

    fun triggerDemoAlarmRinging() {
        val now = java.time.LocalTime.now()
        onAlarmStartedRinging(
            alarmId = -1L,
            label = currentStrings().alarmDemoLabel,
            timeText = IslandAlarmScheduler.formatAlarmClock(now.hour, now.minute),
            isDemo = true
        )
    }

    fun closeActiveMediaPlayer() {
        val media = (_uiState.value.primaryItem as? MediaIslandItem)
            ?: (activeItems.values.firstOrNull { it is MediaIslandItem } as? MediaIslandItem)
            ?: return
        if (!media.isDemo) {
            mediaTransportHandler?.onCloseMediaPlayer()
        }
        snoozedMediaSignature = "${media.sourcePackage}|${media.title}"
        activeItems.remove(media.id)
        if (preferredPrimaryId == media.id) preferredPrimaryId = null
        if (minimizedSingleToBubbleId == media.id) minimizedSingleToBubbleId = null
        isExpanded = false
        isQuickActionsOpen = false
        isPinnedExpanded = false
        stopLyricsAndQueue()
        autoCollapseJob?.cancel()
        autoCollapseJob = null
        recomputeState()
    }

    /**
     * 3-shot SuperVOOC handshake re-probe after plug-in (1.2s, 2.6s, 4.2s):
     * OPPO's 80W SuperVOOC MCU takes 1.5–3s to negotiate high current/voltage from 5V/1A.
     * Upgrades the live charging Island seamlessly the moment SuperVOOC locks in (0% idle drain).
     */
    fun scheduleSuperVoocHandshakeProbe(readSnapshot: () -> ChargingIslandItem) {
        superVoocHandshakeJob?.cancel()
        superVoocHandshakeJob = scope.launch {
            var lastWasSuperVooc = (activeTransientItem as? ChargingIslandItem)?.isSuperVooc == true
            var lastWatts = (activeTransientItem as? ChargingIslandItem)?.estimatedWatts ?: 0f
            for (delayMs in listOf(1200L, 1400L, 1600L)) {
                delay(delayMs)
                if (!isCharging || !currentPrefs.masterEnabled) break
                val fresh = withContext(Dispatchers.IO) { readSnapshot() }
                updateBatterySnapshot(fresh.batteryPct, true)
                val freshWatts = fresh.estimatedWatts ?: 0f
                val upgradedToVooc = fresh.isSuperVooc && !lastWasSuperVooc
                val wattageJumped = fresh.isSuperVooc && (freshWatts - lastWatts) >= 8f
                if (upgradedToVooc || wattageJumped) {
                    lastWasSuperVooc = fresh.isSuperVooc
                    lastWatts = freshWatts
                    postTransientAlert(fresh, durationMs = 4200L, forceImmediate = false)
                }
            }
        }
    }

    fun cancelSuperVoocHandshakeProbe() {
        superVoocHandshakeJob?.cancel()
        superVoocHandshakeJob = null
    }

    fun refreshBatterySnapshotOnDemand() {
        readInitialBatteryState()
        recomputeState()
    }

    private fun readInitialBatteryState() {
        try {
            val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
            if (level >= 0) {
                batteryPct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
            }
            isCharging = (sticky?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        } catch (_: Exception) {
        }
    }

    private fun configureLazyBatteryRefresh(active: Boolean) {
        if (!active) {
            lazyBatteryJob?.cancel()
            lazyBatteryJob = null
            return
        }
        if (lazyBatteryJob?.isActive == true) return
        lazyBatteryJob = scope.launch {
            while (true) {
                delay(60_000L)
                val oldPct = batteryPct
                val oldChg = isCharging
                readInitialBatteryState()
                if (!isCharging) {
                    chargeLimitAlertFired = false
                }
                checkChargeLimitAlertIfNeeded()
                if (oldPct != batteryPct || oldChg != isCharging) {
                    recomputeState()
                }
            }
        }
    }

    fun updateBatterySnapshot(pct: Int, charging: Boolean) {
        if (!charging) {
            chargeLimitAlertFired = false
        }
        val changed = batteryPct != pct || isCharging != charging
        batteryPct = pct
        isCharging = charging
        checkChargeLimitAlertIfNeeded()
        if (changed) {
            recomputeState()
        }
    }

    private fun checkChargeLimitAlertIfNeeded() {
        val limit = currentPrefs.chargeLimitAlertPct
        if (limit <= 0 || !isCharging || chargeLimitAlertFired || !currentPrefs.masterEnabled) return
        if (batteryPct >= limit) {
            chargeLimitAlertFired = true
            vibratePomodoroCue()
            postTransientAlert(
                ChargingIslandItem(
                    batteryPct = batteryPct,
                    isSuperVooc = false,
                    isFastCharging = true,
                    estimatedWatts = null
                ),
                durationMs = 4500L,
                forceImmediate = false
            )
            Toast.makeText(context, currentStrings().toastChargeLimitReached(batteryPct), Toast.LENGTH_SHORT).show()
        }
    }

    fun onAccessibilityBoundChanged(bound: Boolean) {
        accessibilityBound = bound
        if (!bound && activeOverlayHost == OverlayHostMode.FULL_ACCESSIBILITY) {
            activeOverlayHost = null
            isExpanded = false
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            autoCollapseJob?.cancel()
        }
        recomputeState()
    }

    fun onOverlayHostAttached(mode: OverlayHostMode) {
        activeOverlayHost = mode
        recomputeState()
    }

    fun onOverlayHostDetached(mode: OverlayHostMode) {
        if (activeOverlayHost == mode) {
            activeOverlayHost = null
            isExpanded = false
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            autoCollapseJob?.cancel()
            recomputeState()
        }
    }

    fun setBankingPaused(paused: Boolean) {
        if (isBankingPaused == paused) return
        isBankingPaused = paused
        bankingAutoResumeJob?.cancel()
        bankingAutoResumeJob = null
        bankingResumeRemainingSec = 0

        if (paused) {
            isExpanded = false
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            autoCollapseJob?.cancel()
            deferredDrainJob?.cancel()
            transientJob?.cancel()
            activeTransientItem = null

            val autoMins = currentPrefs.bankingAutoResumeMinutes
            if (autoMins > 0) {
                val totalSec = autoMins * 60
                bankingResumeRemainingSec = totalSec
                bankingAutoResumeJob = scope.launch {
                    var left = totalSec
                    while (left > 0 && isBankingPaused) {
                        delay(1000L)
                        left--
                        bankingResumeRemainingSec = left
                        if (left == 0 || left % 5 == 0 || left <= 15) {
                            recomputeState()
                        }
                    }
                    if (isBankingPaused && left <= 0) {
                        setBankingPaused(false)
                    }
                }
            }
        }
        recomputeState()
        com.oppo.dynamicisland.service.IslandQuickTileService.requestSync(context)
    }

    fun toggleBankingPause() {
        setBankingPaused(!isBankingPaused)
    }

    fun setNotificationServiceConnected(connected: Boolean) {
        notificationServiceConnected = connected
        recomputeState()
    }

    fun updateContext(
        landscape: Boolean? = null,
        locked: Boolean? = null,
        screenOff: Boolean? = null,
        foregroundPkg: String? = null
    ) {
        landscape?.let { isLandscape = it }
        locked?.let { isLocked = it }
        screenOff?.let { isScreenOff = it }
        if (foregroundPkg != null) {
            foregroundPackage = foregroundPkg
        }
        if (isScreenOff || (isLandscape && currentPrefs.hideInLandscape) || isHiddenByForegroundBlacklist()) {
            isExpanded = false
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            autoCollapseJob?.cancel()
            deferredDrainJob?.cancel()
        }
        recomputeState()
    }

    fun setReplyInputFocused(focused: Boolean) {
        if (isReplyInputFocused != focused) {
            isReplyInputFocused = focused
            recomputeState(resetAutoCollapse = !focused)
        }
    }

    /**
     * Posts a transient alert. When ANY panel is currently expanded (Quick Actions, Media, Calendar,
     * Apps, Reply, etc.), non-forced alerts are cleanly DEFERRED into a bounded queue instead of
     * interrupting the user mid-action, and displayed smoothly once the panel closes.
     */
    fun postTransientAlert(
        item: IslandItem,
        durationMs: Long = 3800L,
        forceImmediate: Boolean = false
    ) {
        if (!currentPrefs.masterEnabled) return
        val hasRingingCall = activeItems.values.any { it is CallIslandItem && !it.isOngoing && it.hasAnswerAction }
        val hasRingingAlarm = activeItems.containsKey("alarm_ringing")
        if (hasRingingCall || hasRingingAlarm) return

        val panelCurrentlyOpen = isExpanded || isQuickActionsOpen || isReplyInputFocused
        if (panelCurrentlyOpen && !forceImmediate) {
            // Do not interrupt user while using an Expanded Panel! Defer fresh alerts until collapse.
            if (item !is UnlockIslandItem) {
                deferredTransients.removeAll { it.item.id == item.id }
                deferredTransients.addLast(DeferredTransient(item, durationMs, SystemClock.elapsedRealtime()))
                while (deferredTransients.size > 5) {
                    deferredTransients.removeFirst()
                }
            }
            return
        }

        if (forceImmediate && panelCurrentlyOpen) {
            isExpanded = false
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            deferredDrainJob?.cancel()
            panelTransitionDir = 0
        }

        presentTransientImmediately(item, durationMs)
    }

    private fun presentTransientImmediately(item: IslandItem, durationMs: Long) {
        activeTransientItem = item
        isQuickActionsOpen = false
        isReplyInputFocused = false
        transientJob?.cancel()
        transientJob = scope.launch {
            recomputeState()
            delay(durationMs)
            if (activeTransientItem?.id == item.id && !isExpanded) {
                activeTransientItem = null
                recomputeState()
                scheduleDeferredDrainIfReady(delayMs = 180L)
            }
        }
    }

    private fun scheduleDeferredDrainIfReady(delayMs: Long = 260L) {
        if (deferredTransients.isEmpty()) return
        if (isExpanded || isQuickActionsOpen || isReplyInputFocused || isScreenOff || !currentPrefs.masterEnabled) return
        deferredDrainJob?.cancel()
        deferredDrainJob = scope.launch {
            delay(delayMs)
            if (isExpanded || isQuickActionsOpen || isReplyInputFocused || isScreenOff || activeTransientItem != null) {
                return@launch
            }
            val now = SystemClock.elapsedRealtime()
            // Discard stale alerts older than 90s; show the freshest queued alert next
            var candidate: DeferredTransient? = null
            while (deferredTransients.isNotEmpty()) {
                val next = deferredTransients.removeFirst()
                if ((now - next.queuedAtMs) <= 90_000L) {
                    candidate = next
                    break
                }
            }
            if (candidate != null) {
                presentTransientImmediately(candidate.item, candidate.durationMs)
            }
        }
    }

    fun upsertPersistentItem(item: IslandItem) {
        if (item is MediaIslandItem) {
            val sig = "${item.sourcePackage}|${item.title}"
            // End-of-Track Sleep Timer: pause cleanly as soon as track transitions!
            if (sleepTimerMode == SleepTimerMode.END_OF_TRACK &&
                sleepEndTrackSignature != null &&
                sleepEndTrackSignature != sig
            ) {
                sleepTimerMode = SleepTimerMode.OFF
                sleepEndTrackSignature = null
                sleepTimerRemainingMs = 0L
                if (!item.isDemo && item.isPlaying) {
                    mediaTransportHandler?.onPlayPause()
                }
            }
            if (snoozedMediaSignature != null && snoozedMediaSignature == sig) {
                activeItems[item.id] = item
                return
            } else if (snoozedMediaSignature != null && snoozedMediaSignature != sig) {
                snoozedMediaSignature = null
            }
        }
        val isBrandNew = !activeItems.containsKey(item.id)
        activeItems[item.id] = item

        if (item is CallIslandItem && !item.isOngoing && item.hasAnswerAction) {
            transientJob?.cancel()
            activeTransientItem = null
            isQuickActionsOpen = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
            minimizedSingleToBubbleId = null
        } else if (isBrandNew && minimizedSingleToBubbleId != null && minimizedSingleToBubbleId != item.id) {
            minimizedSingleToBubbleId = null
        }

        // If user is currently viewing Live Lyrics in Expanded Media and song changed -> seamlessly load next track lyrics!
        if (item is MediaIslandItem && isExpanded && !isQuickActionsOpen && isLyricsEnabled) {
            ensureLyricsLoadedForMedia(item)
        }

        recomputeState()
    }

    fun removeItem(id: String) {
        activeItems.remove(id)
        if (minimizedSingleToBubbleId == id) {
            minimizedSingleToBubbleId = null
        }
        if (preferredPrimaryId == id) {
            preferredPrimaryId = null
        }
        if (activeTransientItem?.id == id) {
            transientJob?.cancel()
            activeTransientItem = null
        }
        if (id == "media_active" || id == "media_demo") {
            stopLyricsAndQueue()
        }
        if (activeItems.isEmpty() && activeTransientItem == null && !isQuickActionsOpen) {
            isExpanded = false
            isReplyInputFocused = false
            stopLyricsAndQueue()
        }
        recomputeState()
    }

    fun onShortTap() {
        val state = _uiState.value
        val isIdleSurface = state.displayMode == IslandDisplayMode.HIDDEN ||
            state.displayMode == IslandDisplayMode.ALWAYS_ON_PILL ||
            (state.displayMode == IslandDisplayMode.SPLIT_DUAL && state.primaryItem == null)
        if (isIdleSurface) {
            if (currentPrefs.iosGestureMode) {
                openIslandAppSettings()
            } else {
                openQuickActions(0)
            }
            return
        }

        if (state.isExpanded) {
            notifyExpandedUserInteraction()
            return
        }

        if (state.primaryItem is UnlockIslandItem || state.primaryItem is RingerIslandItem) {
            transientJob?.cancel()
            activeTransientItem = null
            openQuickActions(0)
            return
        }

        if (currentPrefs.iosGestureMode) {
            openSourceAppStrict()
        } else {
            toggleExpand()
        }
    }

    fun onLongPress() {
        val state = _uiState.value
        val isIdleSurface = state.displayMode == IslandDisplayMode.HIDDEN ||
            state.displayMode == IslandDisplayMode.ALWAYS_ON_PILL ||
            (state.displayMode == IslandDisplayMode.SPLIT_DUAL && state.primaryItem == null)
        if (isIdleSurface) {
            if (currentPrefs.iosGestureMode) {
                openQuickActions(0)
            } else {
                openIslandAppSettings()
            }
            return
        }

        if (state.primaryItem is UnlockIslandItem || state.primaryItem is RingerIslandItem) {
            transientJob?.cancel()
            activeTransientItem = null
            openIslandAppSettings()
            return
        }

        if (currentPrefs.iosGestureMode) {
            toggleExpand()
        } else {
            openSourceAppStrict()
        }
    }

    fun onSwipeDown() {
        if (!isExpanded) {
            panelTransitionDir = 0
            val state = _uiState.value
            if (state.primaryItem == null ||
                state.primaryItem is UnlockIslandItem ||
                state.primaryItem is RingerIslandItem
            ) {
                transientJob?.cancel()
                activeTransientItem = null
                openQuickActions(0)
            } else {
                isExpanded = true
                transientJob?.cancel()
                recomputeState(resetAutoCollapse = true)
            }
        }
    }

    fun onSwipeUp() {
        collapse(force = true)
    }

    fun onSwipeHorizontalDismiss() {
        isReplyInputFocused = false
        stopLyricsAndQueue()
        panelTransitionDir = 0
        if (isQuickActionsOpen) {
            isQuickActionsOpen = false
            isExpanded = false
            recomputeState()
            scheduleDeferredDrainIfReady()
            return
        }
        if (activeTransientItem != null) {
            transientJob?.cancel()
            activeTransientItem = null
            isExpanded = false
            recomputeState()
            scheduleDeferredDrainIfReady()
            return
        }

        val currentState = _uiState.value
        if (currentState.displayMode == IslandDisplayMode.SPLIT_DUAL &&
            currentState.primaryItem == null &&
            currentState.secondaryItem != null
        ) {
            minimizedSingleToBubbleId = null
            recomputeState()
            return
        }

        if (currentState.displayMode == IslandDisplayMode.SPLIT_DUAL &&
            currentState.primaryItem != null &&
            currentState.secondaryItem != null
        ) {
            swapSplitActivities()
            return
        }

        val currentPrimary = currentState.primaryItem
        if (currentPrimary != null) {
            if (currentPrefs.splitIslandEnabled &&
                (currentPrimary is MediaIslandItem ||
                    (currentPrimary is CallIslandItem && (currentPrimary.isOngoing || !currentPrimary.hasAnswerAction)) ||
                    currentPrimary is TimerIslandItem ||
                    currentPrimary is NavigationIslandItem ||
                    currentPrimary is DownloadProgressIslandItem)
            ) {
                minimizedSingleToBubbleId = currentPrimary.id
                isExpanded = false
                isQuickActionsOpen = false
                recomputeState()
                return
            }

            when (currentPrimary) {
                is MediaIslandItem -> {
                    snoozeCurrentMediaToIdle(currentPrimary)
                    return
                }
                is AlarmRingingIslandItem -> {
                    dismissRingingAlarm()
                    return
                }
                is CallIslandItem -> if (currentPrimary.isDemo) activeItems.remove(currentPrimary.id)
                is NavigationIslandItem -> if (currentPrimary.isDemo) activeItems.remove(currentPrimary.id)
                is DownloadProgressIslandItem -> if (currentPrimary.isDemo) activeItems.remove(currentPrimary.id)
                is TimerIslandItem -> if (currentPrimary.isInternal) timerEngine.stopAndClear() else activeItems.remove(currentPrimary.id)
                else -> Unit
            }
            isExpanded = false
            recomputeState()
        }
    }

    fun swapSplitActivities() {
        val secondary = _uiState.value.secondaryItem ?: return
        minimizedSingleToBubbleId = null
        preferredPrimaryId = secondary.id
        recomputeState()
    }

    fun onSecondaryBubbleTap() {
        val secondary = _uiState.value.secondaryItem ?: return
        minimizedSingleToBubbleId = null
        preferredPrimaryId = secondary.id
        isQuickActionsOpen = false
        panelTransitionDir = 0
        isExpanded = true
        transientJob?.cancel()
        recomputeState(resetAutoCollapse = true)
    }

    fun togglePinExpanded() {
        isPinnedExpanded = !isPinnedExpanded
        recomputeState(resetAutoCollapse = !isPinnedExpanded)
    }

    fun openAudioOutputSwitcher() {
        notifyExpandedUserInteraction()
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        try {
            am?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_SAME,
                AudioManager.FLAG_SHOW_UI
            )
        } catch (_: Exception) {
            launchIntentFromOverlay(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
    }

    fun openCurrentMediaAppFromPanel() {
        val primary = _uiState.value.primaryItem as? MediaIslandItem ?: return
        if (primary.isDemo) {
            launchPackageFromOverlay("com.spotify.music") || launchPackageFromOverlay(context.packageName)
        } else {
            mediaTransportHandler?.onOpenMediaApp()
                ?: primary.sourcePackage?.let { launchPackageFromOverlay(it) }
        }
        collapse(force = true)
    }

    fun openCallApp(item: CallIslandItem) {
        if (item.isDemo) {
            val launched = launchPackageFromOverlay(item.sourcePackage)
            if (!launched) {
                Toast.makeText(context, currentStrings().toastAppNotInstalled(item.appName), Toast.LENGTH_SHORT).show()
            }
        } else {
            val opened = NotificationActionStore.openContentIntent(item.notificationKey, asFloatingWindow = false)
            if (!opened) {
                launchPackageFromOverlay(item.sourcePackage)
            }
        }
        collapse(force = true)
    }

    fun toggleCallMute(item: CallIslandItem) {
        notifyExpandedUserInteraction()
        if (item.isDemo) {
            activeItems[item.id] = item.copy(isMuted = !item.isMuted)
            recomputeState()
            return
        }
        val triggered = notificationActionHandler?.onMuteCall(item.notificationKey) == true
        if (!triggered) {
            try {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                if (am != null) {
                    val nextMuted = !am.isMicrophoneMute
                    am.isMicrophoneMute = nextMuted
                    activeItems[item.id] = item.copy(isMuted = nextMuted)
                    recomputeState()
                }
            } catch (_: Exception) {
            }
        } else {
            activeItems[item.id] = item.copy(isMuted = !item.isMuted)
            recomputeState()
        }
    }

    fun openWalletApp(item: WalletPaymentIslandItem) {
        if (!item.isDemo && NotificationActionStore.openContentIntent("system_wallet_pay", false)) {
            activeTransientItem = null
            collapse(force = true)
            return
        }
        launchPackageFromOverlay(item.sourcePackage ?: "com.google.android.apps.walletnfcrel")
        activeTransientItem = null
        collapse(force = true)
    }

    fun openIslandAppSettings() {
        launchPackageFromOverlay(context.packageName)
        collapse(force = true)
    }

    fun collapse(force: Boolean = false) {
        if (!force && isPinnedExpanded && isExpanded && !isQuickActionsOpen) {
            return
        }
        val wasOpen = isExpanded || isQuickActionsOpen || isReplyInputFocused || isPinnedExpanded ||
            activeTransientItem != null || isLyricsEnabled || isQueueOpen
        if (wasOpen) {
            isExpanded = false
            isQuickActionsOpen = false
            isPinnedExpanded = false
            isReplyInputFocused = false
            panelTransitionDir = 0
            // Immediately shut off lyrics & queue so zero background network/timers run!
            stopLyricsAndQueue()
            autoCollapseJob?.cancel()
            autoCollapseJob = null
            if (activeTransientItem != null) {
                transientJob?.cancel()
                activeTransientItem = null
            }
            recomputeState()
            scheduleDeferredDrainIfReady(delayMs = 260L)
        }
    }

    fun onDeviceUnlocked(forceImmediate: Boolean = false) {
        if (!currentPrefs.masterEnabled || !currentPrefs.unlockEffectEnabled) return
        postTransientAlert(UnlockIslandItem(), durationMs = 1250L, forceImmediate = forceImmediate)
    }

    private var demoWalletAlternator: Boolean = false

    fun triggerWalletNfcReady() {
        if (!currentPrefs.masterEnabled || !currentPrefs.walletEffectEnabled) return
        val s = currentStrings()
        postTransientAlert(
            WalletPaymentIslandItem(
                merchant = s.walletNfcReadyTitle,
                amountText = s.walletReady,
                cardLabel = "Google Wallet • NFC",
                isProcessing = true,
                isTransitTap = true,
                isDemo = false
            ),
            durationMs = 3400L
        )
    }

    fun triggerWalletNfcTransitTap() {
        if (!currentPrefs.masterEnabled || !currentPrefs.walletEffectEnabled) return
        val s = currentStrings()
        vibratePomodoroCue()
        postTransientAlert(
            WalletPaymentIslandItem(
                merchant = s.walletTransitTitle,
                amountText = s.walletNfcDone,
                cardLabel = "Google Wallet • Visa NFC",
                isProcessing = false,
                isTransitTap = true,
                isDemo = false
            ),
            durationMs = 4400L,
            forceImmediate = true
        )
    }

    fun triggerWalletNfcProcessing() {
        triggerWalletNfcTransitTap()
    }

    fun setQuickActionsPage(page: Int, directionHint: Int? = null) {
        val target = page.coerceIn(0, 2)
        if (quickActionsPage != target) {
            panelTransitionDir = directionHint ?: if (target > quickActionsPage) +1 else -1
            quickActionsPage = target
            if (target == 0 && currentPrefs.weatherEnabled) {
                refreshWeatherOnDemand(force = false)
            }
            if (target == 2) {
                refreshCalendarToday()
            }
            recomputeState(resetAutoCollapse = true)
        } else if (target == 2) {
            refreshCalendarToday()
            notifyExpandedUserInteraction()
        }
    }

    /**
     * Circular looping horizontal swipe across Expanded Panels:
     * Forward (Right -> Left, deltaX < 0): [Media/Call] -> Controls -> Apps -> Calendar -> [loops back to Panel 1!]
     * Backward (Left -> Right, deltaX > 0): [Panel 1] -> Calendar -> Apps -> Controls -> [loops seamlessly!]
     */
    fun onHorizontalSwipe(deltaX: Float) {
        val currentState = _uiState.value
        val hasMedia = activeItems.values.any { it is MediaIslandItem }
        val hasCall = activeItems.values.any { it is CallIslandItem }
        val forward = deltaX < 0f

        // 1. On Idle (or Idle + Single Split Bubble): swiping horizontally restores snoozed Media or bubble!
        if (currentState.displayMode == IslandDisplayMode.HIDDEN ||
            currentState.displayMode == IslandDisplayMode.ALWAYS_ON_PILL
        ) {
            if (hasMedia && snoozedMediaSignature != null) {
                snoozedMediaSignature = null
                recomputeState()
            }
            return
        }

        if (currentState.displayMode == IslandDisplayMode.SPLIT_DUAL &&
            currentState.primaryItem == null &&
            currentState.secondaryItem != null
        ) {
            minimizedSingleToBubbleId = null
            recomputeState()
            return
        }

        // 2. Inside 3-Page Quick Actions panel (0=Controls, 1=Apps, 2=Calendar) — WITH FULL LOOPING!
        if (isQuickActionsOpen) {
            if (forward) {
                // Swipe Right -> Left: Controls(0) -> Apps(1) -> Calendar(2) -> LOOP back to Panel 1 (Call/Media/Controls)!
                when (quickActionsPage) {
                    0 -> setQuickActionsPage(1, directionHint = +1)
                    1 -> setQuickActionsPage(2, directionHint = +1)
                    else -> {
                        when {
                            hasCall -> returnToExpandedCall(directionHint = +1)
                            hasMedia -> returnToExpandedMedia(directionHint = +1)
                            else -> setQuickActionsPage(0, directionHint = +1)
                        }
                    }
                }
            } else {
                // Swipe Left -> Right: Calendar(2) -> Apps(1) -> Controls(0) -> Call/Media -> LOOP back to Calendar(2)!
                when (quickActionsPage) {
                    2 -> setQuickActionsPage(1, directionHint = -1)
                    1 -> setQuickActionsPage(0, directionHint = -1)
                    else -> {
                        when {
                            hasCall -> returnToExpandedCall(directionHint = -1)
                            hasMedia -> returnToExpandedMedia(directionHint = -1)
                            else -> setQuickActionsPage(2, directionHint = -1)
                        }
                    }
                }
            }
            return
        }

        // 2.5. Ringing Alarm -> Swipe Left or Right IMMEDIATELY stops & dismisses alarm!
        val primary = currentState.primaryItem
        if (primary is AlarmRingingIslandItem) {
            dismissRingingAlarm()
            return
        }

        // 3. Inside Expanded Notification -> Swipe Left or Right deletes & dismisses notification completely!
        if (currentState.isExpanded && primary is NotificationIslandItem) {
            dismissAndCancelNotification(primary)
            return
        }

        // 4. Inside Expanded Media or Ongoing Call panel (Panel 1) — loops smoothly with Controls & Calendar!
        if (currentState.isExpanded && (primary is MediaIslandItem || (primary is CallIslandItem && (primary.isOngoing || !primary.hasAnswerAction)))) {
            if (forward) {
                openQuickActions(initialPage = 0, directionHint = +1)
            } else {
                openQuickActions(initialPage = 2, directionHint = -1)
            }
            return
        }

        onSwipeHorizontalDismiss()
    }

    fun returnToExpandedMedia(directionHint: Int = -1) {
        snoozedMediaSignature = null
        minimizedSingleToBubbleId = null
        isQuickActionsOpen = false
        panelTransitionDir = directionHint
        isExpanded = true
        val mediaItem = activeItems.values.firstOrNull { it is MediaIslandItem }
        if (mediaItem != null) {
            preferredPrimaryId = mediaItem.id
        }
        recomputeState(resetAutoCollapse = true)
    }

    fun returnToExpandedCall(directionHint: Int = -1) {
        minimizedSingleToBubbleId = null
        isQuickActionsOpen = false
        stopLyricsAndQueue()
        panelTransitionDir = directionHint
        isExpanded = true
        val callItem = activeItems.values.firstOrNull { it is CallIslandItem }
        if (callItem != null) {
            preferredPrimaryId = callItem.id
        }
        recomputeState(resetAutoCollapse = true)
    }

    private fun snoozeCurrentMediaToIdle(media: MediaIslandItem) {
        snoozedMediaSignature = "${media.sourcePackage}|${media.title}"
        isExpanded = false
        isQuickActionsOpen = false
        stopLyricsAndQueue()
        recomputeState()
    }

    fun openQuickActions(initialPage: Int = 0, directionHint: Int = 0) {
        readInitialBatteryState()
        transientJob?.cancel()
        activeTransientItem = null
        stopLyricsAndQueue()
        panelTransitionDir = directionHint
        isQuickActionsOpen = true
        quickActionsPage = initialPage.coerceIn(0, 2)
        isExpanded = true
        isReplyInputFocused = false
        if (quickActionsPage == 0 && currentPrefs.weatherEnabled) {
            refreshWeatherOnDemand(force = false)
        }
        if (quickActionsPage == 2) {
            refreshCalendarToday()
        }
        recomputeState(resetAutoCollapse = true)
    }

    fun openCalculatorApp() {
        collapse(force = true)
        launchIntentFromOverlay(quickControls.buildCalculatorIntent())
    }

    fun launchQuickApp(packageName: String) {
        collapse(force = true)
        if (!launchPackageFromOverlay(packageName)) {
            Toast.makeText(context, currentStrings().toastCannotOpenApp(packageName), Toast.LENGTH_SHORT).show()
        }
    }

    fun openQuickAppsManager() {
        collapse(force = true)
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra("open_quick_apps_picker", true)
        }
        if (intent != null) {
            launchIntentFromOverlay(intent)
        }
    }

    fun toggleExpandForSizingPreview() {
        if (isExpanded) {
            collapse(force = true)
        } else {
            panelTransitionDir = 0
            val hasItem = activeItems.isNotEmpty() || activeTransientItem != null
            if (!hasItem) {
                toggleDemoMedia()
            }
            isExpanded = true
            transientJob?.cancel()
            recomputeState(resetAutoCollapse = true)
        }
    }

    private fun toggleExpand() {
        if (isExpanded) {
            collapse()
        } else {
            readInitialBatteryState()
            panelTransitionDir = 0
            isExpanded = true
            transientJob?.cancel()
            recomputeState(resetAutoCollapse = true)
        }
    }

    fun shouldOpenNotificationInFloatingWindow(sourcePackage: String): Boolean {
        if (!currentPrefs.floatingWindowNotificationsEnabled) return false
        return currentPrefs.floatingWindowPackages.contains(sourcePackage)
    }

    fun launchPackageFromOverlay(packageName: String, asFloatingWindow: Boolean = false): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return launchIntentFromOverlay(launchIntent, asFloatingWindow)
    }

    private fun launchIntentFromOverlay(intent: Intent, asFloatingWindow: Boolean = false): Boolean {
        val handler = systemActionHandler
        if (handler != null && handler.onLaunchIntent(intent, asFloatingWindow)) {
            return true
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (asFloatingWindow) {
            try {
                val opts = NotificationActionStore.buildLaunchOptions(asFloatingWindow = true)
                context.startActivity(intent, opts)
                return true
            } catch (_: Exception) {
            }
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun openSourceAppStrict() {
        val primary = _uiState.value.primaryItem ?: return
        when (primary) {
            is MediaIslandItem -> {
                if (primary.isDemo) {
                    val launched = launchPackageFromOverlay("com.spotify.music") ||
                        launchPackageFromOverlay("com.google.android.apps.youtube.music") ||
                        launchPackageFromOverlay(context.packageName)
                    if (!launched) Toast.makeText(context, currentStrings().toastNoMusicApp, Toast.LENGTH_SHORT).show()
                } else {
                    mediaTransportHandler?.onOpenMediaApp()
                        ?: primary.sourcePackage?.let { launchPackageFromOverlay(it) }
                }
                collapse(force = true)
            }
            is NotificationIslandItem -> {
                val floating = shouldOpenNotificationInFloatingWindow(primary.sourcePackage)
                if (primary.isDemo) {
                    if (!launchPackageFromOverlay(primary.sourcePackage, asFloatingWindow = floating)) {
                        Toast.makeText(context, currentStrings().toastAppNotInstalled(primary.appName), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    notificationActionHandler?.onOpenNotification(primary.notificationKey, primary.sourcePackage, asFloatingWindow = floating)
                        ?: launchPackageFromOverlay(primary.sourcePackage, asFloatingWindow = floating)
                }
                activeTransientItem = null
                collapse(force = true)
            }
            is CallIslandItem -> openCallApp(primary)
            is AlarmRingingIslandItem -> dismissRingingAlarm()
            is VnLiveActivityIslandItem -> openVnLiveActivityApp(primary.notificationKey, primary.sourcePackage)
            is OtpIslandItem -> copyOtpCodeToClipboard(primary.otpCode)
            is WalletPaymentIslandItem -> openWalletApp(primary)
            is ChargingIslandItem -> {
                launchIntentFromOverlay(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))
                collapse(force = true)
            }
            is BluetoothIslandItem -> {
                launchIntentFromOverlay(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                collapse(force = true)
            }
            is RingerIslandItem -> {
                launchIntentFromOverlay(Intent(Settings.ACTION_SOUND_SETTINGS))
                collapse(force = true)
            }
            is QuickActionsIslandItem -> {
                launchPackageFromOverlay(context.packageName)
                collapse(force = true)
            }
            is UnlockIslandItem -> collapse(force = true)
            is NavigationIslandItem -> {
                if (primary.isDemo) {
                    launchPackageFromOverlay("com.google.android.apps.maps")
                } else {
                    notificationActionHandler?.onOpenNotification(primary.notificationKey, primary.sourcePackage)
                        ?: launchPackageFromOverlay(primary.sourcePackage)
                }
                collapse(force = true)
            }
            is DownloadProgressIslandItem -> {
                if (!primary.isDemo) {
                    notificationActionHandler?.onOpenNotification(primary.notificationKey, primary.sourcePackage)
                        ?: launchPackageFromOverlay(primary.sourcePackage)
                }
                collapse(force = true)
            }
            is TimerIslandItem -> {
                if (primary.isInternal) {
                    launchPackageFromOverlay(context.packageName)
                } else {
                    primary.notificationKey?.let { key ->
                        notificationActionHandler?.onOpenNotification(key, primary.sourcePackage ?: "")
                    } ?: primary.sourcePackage?.let { launchPackageFromOverlay(it) }
                }
                collapse(force = true)
            }
        }
    }

    // --- Notification & Call Actions ---
    fun sendNotificationReply(item: NotificationIslandItem, replyText: String) {
        val clean = replyText.trim()
        if (clean.isEmpty()) return
        val s = currentStrings()

        if (item.isDemo) {
            Toast.makeText(context, s.toastDemoReplySent(clean), Toast.LENGTH_SHORT).show()
            activeTransientItem = null
            collapse(force = true)
            return
        }

        val sent = notificationActionHandler?.onSendQuickReply(item.notificationKey, clean) == true
        if (sent) {
            Toast.makeText(context, s.toastReplySent(clean), Toast.LENGTH_SHORT).show()
            activeTransientItem = null
            collapse(force = true)
        } else {
            Toast.makeText(context, s.toastReplyUnsupported, Toast.LENGTH_SHORT).show()
        }
    }

    fun markNotificationRead(item: NotificationIslandItem) {
        if (!item.isDemo) {
            notificationActionHandler?.onMarkRead(item.notificationKey)
        }
        activeTransientItem = null
        collapse(force = true)
    }

    /**
     * Dismisses an expanded notification from Dynamic Island AND cancels it from the Android status bar.
     */
    fun dismissAndCancelNotification(item: NotificationIslandItem) {
        if (!item.isDemo) {
            notificationActionHandler?.onDismissNotification(item.notificationKey)
        }
        transientJob?.cancel()
        activeTransientItem = null
        isExpanded = false
        isReplyInputFocused = false
        panelTransitionDir = 0
        autoCollapseJob?.cancel()
        autoCollapseJob = null
        recomputeState()
        scheduleDeferredDrainIfReady(delayMs = 240L)
    }

    fun openNotification(item: NotificationIslandItem) {
        val floating = shouldOpenNotificationInFloatingWindow(item.sourcePackage)
        if (item.isDemo) {
            if (!launchPackageFromOverlay(item.sourcePackage, asFloatingWindow = floating)) {
                Toast.makeText(context, currentStrings().toastAppNotInstalled(item.appName), Toast.LENGTH_SHORT).show()
            }
        } else {
            notificationActionHandler?.onOpenNotification(item.notificationKey, item.sourcePackage, asFloatingWindow = floating)
                ?: launchPackageFromOverlay(item.sourcePackage, asFloatingWindow = floating)
        }
        activeTransientItem = null
        collapse(force = true)
    }

    fun answerCall(item: CallIslandItem) {
        if (item.isDemo) {
            activeItems[item.id] = item.copy(
                isOngoing = true,
                statusText = currentStrings().tapToReturnCall,
                hasAnswerAction = false,
                hasMuteAction = true
            )
            recomputeState()
            return
        }
        notificationActionHandler?.onAnswerCall(item.notificationKey)
    }

    fun declineCall(item: CallIslandItem) {
        if (item.isDemo) {
            removeItem(item.id)
            return
        }
        notificationActionHandler?.onDeclineCall(item.notificationKey)
        removeItem(item.id)
    }

    // --- Quick Action & Torch Controls ---
    fun toggleFlashlight() {
        notifyExpandedUserInteraction()
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        val rearId = rearFlashCameraId ?: run {
            probeTorchCapabilities()
            rearFlashCameraId
        } ?: return

        try {
            val nextState = !isTorchOn
            if (nextState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && torchMaxLevel > 1) {
                cm.turnOnTorchWithStrengthLevel(rearId, torchLevel.coerceIn(1, torchMaxLevel))
            } else {
                cm.setTorchMode(rearId, nextState)
            }
            isTorchOn = nextState
            recomputeState()
        } catch (_: Exception) {
            try {
                cm.setTorchMode(rearId, !isTorchOn)
                isTorchOn = !isTorchOn
                recomputeState()
            } catch (_: Exception) {
            }
        }
    }

    /**
     * 4-step (+ Off = 0) flashlight level control on Camera2 HALs that expose variable torch strength.
     */
    fun setFlashlightStep(step: Int) {
        notifyExpandedUserInteraction()
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        val rearId = rearFlashCameraId ?: return
        if (step <= 0) {
            try {
                cm.setTorchMode(rearId, false)
                isTorchOn = false
                recomputeState()
            } catch (_: Exception) {
            }
            return
        }
        if (torchMaxLevel <= 1 || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val clampedStep = step.coerceIn(1, 4)
        val targetLevel = ((clampedStep.toFloat() / 4f) * torchMaxLevel.toFloat()).roundToInt().coerceIn(1, torchMaxLevel)
        try {
            cm.turnOnTorchWithStrengthLevel(rearId, targetLevel)
            isTorchOn = true
            torchLevel = targetLevel
            scope.launch { prefsRepo.setTorchStrengthLevel(targetLevel) }
            recomputeState()
        } catch (e: Exception) {
            IslandLogger.warn("Coordinator", "Set flashlight strength failed", e)
        }
    }

    fun triggerScreenshot() {
        collapse(force = true)
        scope.launch {
            delay(280L)
            systemActionHandler?.onTakeScreenshot()
        }
    }

    fun requestBrightnessPermissionFromOverlay() {
        collapse(force = true)
        Toast.makeText(context, currentStrings().toastBrightnessPerm, Toast.LENGTH_LONG).show()
        launchIntentFromOverlay(quickControls.openWriteSettingsPermissionPage())
    }

    fun triggerLockScreen() {
        collapse(force = true)
        scope.launch {
            delay(180L)
            systemActionHandler?.onLockScreen()
        }
    }

    // --- Demo Triggers ---
    fun triggerDemoSuperVooc() {
        postTransientAlert(
            ChargingIslandItem(
                batteryPct = 78,
                isSuperVooc = true,
                isFastCharging = true,
                estimatedWatts = 80f,
                isPlugged = true
            ),
            durationMs = 4500L,
            forceImmediate = true
        )
    }

    fun triggerDemoBluetooth() {
        val next = if (connectedEarbuds?.address == "DEMO:ENCO") null else ConnectedEarbudsInfo(
            deviceName = "OPPO Enco Air4 Pro",
            address = "DEMO:ENCO",
            batteryPct = 92,
            isConnected = true
        )
        connectedEarbuds = next
        postTransientAlert(
            BluetoothIslandItem(
                deviceName = "OPPO Enco Air4 Pro",
                batteryPct = 92,
                isConnected = next != null
            ),
            durationMs = 4000L,
            forceImmediate = true
        )
    }

    fun triggerDemoWalletPayment() {
        val s = currentStrings()
        val showTransit = !demoWalletAlternator
        demoWalletAlternator = !demoWalletAlternator
        if (showTransit) {
            vibratePomodoroCue()
            postTransientAlert(
                WalletPaymentIslandItem(
                    merchant = s.walletTransitTitle,
                    amountText = s.walletNfcDone,
                    cardLabel = "Visa •••• 4829 • NFC",
                    isProcessing = false,
                    isTransitTap = true,
                    isDemo = true
                ),
                durationMs = 4600L,
                forceImmediate = true
            )
        } else {
            postTransientAlert(
                WalletPaymentIslandItem(
                    merchant = "Starbucks Reserve",
                    amountText = "$6.45",
                    cardLabel = "Visa •••• 4829",
                    isProcessing = false,
                    isTransitTap = false,
                    isDemo = true
                ),
                durationMs = 5200L,
                forceImmediate = true
            )
        }
    }

    fun triggerDemoRinger(mode: RingerModeType) {
        postTransientAlert(
            RingerIslandItem(mode = mode),
            durationMs = 2800L,
            forceImmediate = true
        )
    }

    fun triggerDemoNotification() {
        val pm = context.packageManager
        val (demoPkg, demoApp, demoColor) = when {
            pm.getLaunchIntentForPackage("com.facebook.orca") != null ->
                Triple("com.facebook.orca", "Messenger", 0xFF8FD3FE.toInt())
            pm.getLaunchIntentForPackage("com.google.android.apps.messaging") != null ->
                Triple("com.google.android.apps.messaging", "Messages", 0xFF8FD3FE.toInt())
            else ->
                Triple("com.zing.zalo", "Zalo", 0xFF8FD3FE.toInt())
        }
        postTransientAlert(
            NotificationIslandItem(
                id = "notif_demo_msg",
                accentColor = demoColor,
                sourcePackage = demoPkg,
                notificationKey = "demo_msg",
                appName = demoApp,
                senderTitle = "Alex Chen",
                messageText = "Tap this alert to open $demoApp in ColorOS Floating Window!",
                isSensitive = true,
                canDirectReply = true,
                actions = listOf(
                    NotificationActionSummary(0, "Reply", isReply = true),
                    NotificationActionSummary(1, "Read", isMarkRead = true)
                ),
                isDemo = true
            ),
            durationMs = 6500L,
            forceImmediate = true
        )
    }

    fun toggleDemoCall() {
        val demoCallId = "call_demo"
        if (activeItems.containsKey(demoCallId)) {
            removeItem(demoCallId)
        } else {
            val s = currentStrings()
            upsertPersistentItem(
                CallIslandItem(
                    id = demoCallId,
                    sourcePackage = "com.google.android.apps.tachyon",
                    notificationKey = "demo_call",
                    appName = "Google Meet",
                    callerName = "Product Sync • 4 joined",
                    statusText = s.tapToReturnCall,
                    isOngoing = true,
                    hasAnswerAction = false,
                    hasDeclineAction = true,
                    hasMuteAction = true,
                    isMuted = false,
                    isDemo = true
                )
            )
        }
    }

    private fun loadPackageIconSmall(pkg: String): Bitmap? {
        return try {
            val d = context.packageManager.getApplicationIcon(pkg)
            if (d is BitmapDrawable && d.bitmap != null) {
                Bitmap.createScaledBitmap(d.bitmap, 72, 72, true)
            } else {
                val bmp = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888)
                val c = Canvas(bmp)
                d.setBounds(0, 0, c.width, c.height)
                d.draw(c)
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }

    fun toggleDemoMedia() {
        val demoId = "media_demo"
        if (activeItems.containsKey(demoId)) {
            removeItem(demoId)
        } else {
            val demoAppIcon = loadPackageIconSmall("com.spotify.music")
                ?: loadPackageIconSmall("com.google.android.apps.youtube.music")
            upsertPersistentItem(
                MediaIslandItem(
                    id = demoId,
                    sourcePackage = "com.spotify.music",
                    appName = "SPOTIFY",
                    ambientGlowColor = 0xFF2B4A62.toInt(),
                    ambientSecondaryColor = 0xFF142433.toInt(),
                    title = "Midnight City (Pastel Extended Mix — Demo Track)",
                    artist = "M83 • Hurry Up, We're Dreaming",
                    isPlaying = true,
                    appIcon = demoAppIcon,
                    accentColor = 0xFF8FD3FE.toInt(),
                    durationMs = 243_000L,
                    positionMs = 14_000L,
                    shuffleEnabled = true,
                    loopMode = LoopMode.OFF,
                    hasLikeAction = true,
                    isLiked = false,
                    queueTitle = "Play Queue",
                    queueTracks = listOf(
                        MediaQueueTrack(1L, "Midnight City (Pastel Extended Mix — Demo Track)", "M83", isCurrent = true),
                        MediaQueueTrack(2L, "Wait", "M83"),
                        MediaQueueTrack(3L, "Intro (feat. Zola Jesus)", "M83"),
                        MediaQueueTrack(4L, "Outro", "M83"),
                        MediaQueueTrack(5L, "Reunion", "M83")
                    ),
                    isDemo = true
                )
            )
        }
    }

    fun toggleDemoMediaPlayPause() {
        notifyExpandedUserInteraction()
        val current = activeItems["media_demo"] as? MediaIslandItem ?: return
        activeItems["media_demo"] = current.copy(
            isPlaying = !current.isPlaying,
            lastPositionUpdateMs = System.currentTimeMillis()
        )
        recomputeState()
    }

    fun toggleDemoMediaShuffle() {
        notifyExpandedUserInteraction()
        val current = activeItems["media_demo"] as? MediaIslandItem ?: return
        activeItems["media_demo"] = current.copy(shuffleEnabled = !current.shuffleEnabled)
        recomputeState()
    }

    fun cycleDemoMediaLoop() {
        notifyExpandedUserInteraction()
        val current = activeItems["media_demo"] as? MediaIslandItem ?: return
        val next = when (current.loopMode) {
            LoopMode.OFF -> LoopMode.ONE
            LoopMode.ONE -> LoopMode.ALL
            LoopMode.ALL -> LoopMode.OFF
        }
        activeItems["media_demo"] = current.copy(loopMode = next)
        recomputeState()
    }

    fun startQuickTimer(minutes: Int) {
        collapse(force = true)
        timerEngine.startCountdown(minutes * 60_000L)
    }

    fun startQuickStopwatch() {
        collapse(force = true)
        timerEngine.startStopwatch()
    }

    fun toggleDemoNavigation() {
        val id = "live_maps_demo"
        if (activeItems.containsKey(id)) {
            removeItem(id)
        } else {
            upsertPersistentItem(
                NavigationIslandItem(
                    id = id,
                    notificationKey = "demo_maps",
                    instruction = "Turn right onto Nguyen Hue Blvd",
                    distanceText = "350 m",
                    etaText = "6 min",
                    direction = NavDirection.RIGHT,
                    isDemo = true
                )
            )
        }
    }

    fun toggleDemoDownload(isUploading: Boolean = false) {
        val id = if (isUploading) "live_upload_demo" else "live_download_demo"
        if (activeItems.containsKey(id)) {
            removeItem(id)
        } else {
            scope.launch {
                for (pct in listOf(18, 36, 58, 79, 94, 100)) {
                    upsertPersistentItem(
                        DownloadProgressIslandItem(
                            id = id,
                            accentColor = if (isUploading) 0xFF9EEAC2.toInt() else 0xFF8FD3FE.toInt(),
                            sourcePackage = if (isUploading) "com.google.android.apps.docs" else "com.android.chrome",
                            notificationKey = if (isUploading) "demo_ul" else "demo_dl",
                            appName = if (isUploading) "Drive" else "Chrome",
                            title = if (isUploading) "Project_Demo_4K.mp4" else "ColorOS_Update_A6Pro.zip",
                            progress = pct,
                            max = 100,
                            isUploading = isUploading,
                            isDemo = true
                        )
                    )
                    if (pct < 100) delay(900L)
                }
                delay(1600L)
                removeItem(id)
            }
        }
    }

    fun triggerDemoSplitIsland() {
        minimizedSingleToBubbleId = null
        if (!activeItems.containsKey("media_demo")) {
            toggleDemoMedia()
        }
        timerEngine.startCountdown(5 * 60_000L)
        isExpanded = false
        stopLyricsAndQueue()
        recomputeState()
    }

    private fun isHiddenByForegroundBlacklist(): Boolean {
        val pkg = foregroundPackage ?: return false
        return currentPrefs.hiddenInAppPackages.contains(pkg)
    }

    private fun recomputeState(resetAutoCollapse: Boolean = false) {
        if (!currentPrefs.masterEnabled || isBankingPaused) {
            networkSpeedMonitor.configure(active = false)
            configureLazyBatteryRefresh(active = false)
            autoCollapseJob?.cancel()
            autoCollapseJob = null
            _uiState.value = buildState(IslandDisplayMode.HIDDEN, null, null, false, false)
            return
        }

        val sortedPersistent = activeItems.values
            .filterNot { item ->
                item is MediaIslandItem &&
                    snoozedMediaSignature == "${item.sourcePackage}|${item.title}"
            }
            .sortedBy { it.priority.rank }

        val hasAnyMedia = activeItems.values.any { it is MediaIslandItem }
        val hasAnyCall = activeItems.values.any { it is CallIslandItem }
        val transient = activeTransientItem
        val ringingCall = sortedPersistent
            .filterIsInstance<CallIslandItem>()
            .firstOrNull { !it.isOngoing && it.hasAnswerAction }

        if (((isLandscape && currentPrefs.hideInLandscape) || isHiddenByForegroundBlacklist()) && ringingCall == null) {
            networkSpeedMonitor.configure(active = false)
            configureLazyBatteryRefresh(active = false)
            autoCollapseJob?.cancel()
            autoCollapseJob = null
            _uiState.value = buildState(IslandDisplayMode.HIDDEN, null, null, hasAnyMedia, hasAnyCall)
            return
        }

        val primary: IslandItem?
        val secondary: IslandItem?
        val mode: IslandDisplayMode

        val hasPrivacyDotActive = currentPrefs.privacyIndicatorsEnabled && (isCameraInUse || isMicInUse)

        when {
            ringingCall != null -> {
                primary = ringingCall
                secondary = null
                mode = if (isExpanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.TRANSIENT_ALERT
            }
            isQuickActionsOpen -> {
                primary = QuickActionsIslandItem(
                    isTorchOn = isTorchOn,
                    pageIndex = quickActionsPage
                )
                secondary = null
                mode = IslandDisplayMode.EXPANDED
            }
            transient != null && !isExpanded -> {
                primary = transient
                secondary = null
                mode = IslandDisplayMode.TRANSIENT_ALERT
            }
            transient != null && isExpanded -> {
                primary = transient
                secondary = null
                mode = IslandDisplayMode.EXPANDED
            }
            sortedPersistent.isNotEmpty() -> {
                if (sortedPersistent.size == 1 &&
                    currentPrefs.splitIslandEnabled &&
                    minimizedSingleToBubbleId == sortedPersistent[0].id &&
                    !isExpanded
                ) {
                    primary = null
                    secondary = sortedPersistent[0]
                    mode = IslandDisplayMode.SPLIT_DUAL
                } else {
                    if (sortedPersistent.size > 1) {
                        minimizedSingleToBubbleId = null
                    }
                    val ordered = if (preferredPrimaryId != null && sortedPersistent.any { it.id == preferredPrimaryId }) {
                        val chosen = sortedPersistent.first { it.id == preferredPrimaryId }
                        listOf(chosen) + sortedPersistent.filter { it.id != chosen.id }
                    } else {
                        preferredPrimaryId = null
                        sortedPersistent
                    }
                    primary = ordered[0]
                    secondary = if (currentPrefs.splitIslandEnabled) ordered.getOrNull(1) else null
                    mode = when {
                        isExpanded -> IslandDisplayMode.EXPANDED
                        secondary != null -> IslandDisplayMode.SPLIT_DUAL
                        else -> IslandDisplayMode.COMPACT_SINGLE
                    }
                }
            }
            currentPrefs.alwaysOnPill || hasPrivacyDotActive -> {
                primary = null
                secondary = null
                mode = IslandDisplayMode.ALWAYS_ON_PILL
            }
            else -> {
                primary = null
                secondary = null
                mode = IslandDisplayMode.HIDDEN
            }
        }

        // Safety guard: if we are no longer showing Expanded Media, shut off lyrics & queue immediately!
        if (mode != IslandDisplayMode.EXPANDED || primary !is MediaIslandItem) {
            if (isLyricsEnabled || isQueueOpen) {
                stopLyricsAndQueue()
            }
        }

        val idleShowingNetSpeed = (mode == IslandDisplayMode.ALWAYS_ON_PILL ||
            (mode == IslandDisplayMode.SPLIT_DUAL && primary == null)) &&
            currentPrefs.alwaysOnPill &&
            currentPrefs.showNetworkSpeedOnIdlePill &&
            currentPrefs.idlePillInfoMode == IdlePillInfoMode.NET_AND_BATTERY

        val shouldPollNetwork = !isScreenOff && (isQuickActionsOpen || idleShowingNetSpeed)
        val pollMs = when (currentPrefs.powerMode) {
            PowerMode.ECO -> if (isQuickActionsOpen) 1500L else 3000L
            PowerMode.BALANCED -> if (isQuickActionsOpen) 1200L else 2000L
            PowerMode.SMOOTH -> if (isQuickActionsOpen) 1000L else 1200L
        }
        val isExpandedMedia = mode == IslandDisplayMode.EXPANDED && primary is MediaIslandItem
        val needsChargeAlertWatch = isCharging && currentPrefs.chargeLimitAlertPct > 0 && !chargeLimitAlertFired
        networkSpeedMonitor.configure(active = shouldPollNetwork, pollIntervalMs = pollMs)
        configureLazyBatteryRefresh(active = shouldPollNetwork || isExpandedMedia || needsChargeAlertWatch)

        _uiState.value = buildState(mode, primary, secondary, hasAnyMedia, hasAnyCall)
        scheduleAutoCollapseIfEligible(mode, primary, restart = resetAutoCollapse)
    }

    private fun buildState(
        mode: IslandDisplayMode,
        primary: IslandItem?,
        secondary: IslandItem?,
        hasAnyMedia: Boolean,
        hasAnyCall: Boolean
    ): IslandUiState {
        val showingExpandedMedia = mode == IslandDisplayMode.EXPANDED && primary is MediaIslandItem
        return IslandUiState(
            displayMode = mode,
            primaryItem = primary,
            secondaryItem = secondary,
            isExpanded = mode == IslandDisplayMode.EXPANDED,
            isPinnedExpanded = isPinnedExpanded && mode == IslandDisplayMode.EXPANDED,
            isReplyInputFocused = isReplyInputFocused && mode == IslandDisplayMode.EXPANDED,
            isLyricsEnabled = isLyricsEnabled && showingExpandedMedia,
            isQueueOpen = isQueueOpen && showingExpandedMedia,
            isSleepTimerMenuOpen = isSleepTimerMenuOpen && showingExpandedMedia,
            lyricsState = if (isLyricsEnabled && showingExpandedMedia) lyricsState else LyricsUiState.Idle,
            lyricsOffsetMs = lyricsOffsetMs,
            sleepTimerMode = sleepTimerMode,
            sleepTimerRemainingMs = sleepTimerRemainingMs,
            availableMediaSessions = availableMediaSessions,
            panelTransitionDir = panelTransitionDir,
            isLocked = isLocked,
            isScreenOff = isScreenOff,
            isLandscape = isLandscape,
            hasActiveMedia = hasAnyMedia,
            hasActiveCall = hasAnyCall,
            foregroundPackage = foregroundPackage,
            isTorchOn = isTorchOn,
            torchLevel = torchLevel,
            torchMaxLevel = torchMaxLevel,
            isCameraInUse = isCameraInUse,
            isMicInUse = isMicInUse,
            connectedEarbuds = connectedEarbuds,
            weatherSnapshot = if (currentPrefs.weatherEnabled) weatherSnapshot else null,
            todayCalendarEvents = todayCalendarEvents,
            weekCalendarDays = weekCalendarDays,
            nextWeekCalendarDays = nextWeekCalendarDays,
            calendarWeekMode = calendarWeekMode,
            calendarWeekOffset = calendarWeekOffset,
            isFocusMuteActive = isFocusMuteActive,
            focusMutedNotifCount = focusMutedNotifCount,
            hasCalendarPermission = hasCalendarPermission,
            nextSystemAlarmTriggerMs = nextSystemAlarmTriggerMs,
            batteryPct = batteryPct,
            isCharging = isCharging,
            isBankingPaused = isBankingPaused,
            bankingResumeRemainingSec = bankingResumeRemainingSec,
            lyricsCacheCount = lyricsCacheCount,
            lyricsCacheBytes = lyricsCacheBytes,
            activeOverlayHost = activeOverlayHost,
            accessibilityConnected = accessibilityBound,
            serviceConnected = activeOverlayHost != null,
            notificationServiceConnected = notificationServiceConnected,
            preferences = currentPrefs
        )
    }
}
