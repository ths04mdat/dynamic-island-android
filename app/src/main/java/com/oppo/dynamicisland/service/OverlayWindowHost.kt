package com.oppo.dynamicisland.service

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.AudioRecordingConfiguration
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.model.IslandCalibration
import com.oppo.dynamicisland.core.model.IslandDisplayMode
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.isSystemConfigAlert
import com.oppo.dynamicisland.core.util.DeviceOemProfile
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.providers.notification.NotificationActionStore
import com.oppo.dynamicisland.providers.system.SystemEventReceiver
import com.oppo.dynamicisland.ui.overlay.DynamicIslandOverlay
import com.oppo.dynamicisland.ui.util.PermissionChecker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Shared 120Hz Overlay Window Engine (v4.0.0 Dual-Mode Architecture):
 * Can run identically under EITHER:
 *  - [OverlayHostMode.BANKING_SAFE]: TYPE_APPLICATION_OVERLAY via Android 15 WindowContext
 *    inside IslandKeepAliveService (ZERO AccessibilityService required — safe for VCB,
 *    Techcombank, VietinBank & Green SM!)
 *  - [OverlayHostMode.FULL_ACCESSIBILITY]: TYPE_ACCESSIBILITY_OVERLAY inside
 *    IslandAccessibilityService (adds Lockscreen overlay, Screenshot/Lock actions & App Blacklist).
 *
 * Performs TRUE WindowManager.removeView() whenever Banking-Paused, disabled, or hidden in
 * Banking-Safe mode so zero stray overlay window remains attached during sensitive banking sessions.
 */
class OverlayWindowHost(
    private val serviceContext: Context,
    val hostMode: OverlayHostMode,
    private val onTakeScreenshotAction: (() -> Unit)? = null,
    private val onLockScreenAction: (() -> Unit)? = null
) {
    private val windowType: Int = if (hostMode == OverlayHostMode.FULL_ACCESSIBILITY) {
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
    } else {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    }

    companion object {
        fun isWalletNfcTapComponent(pkg: String, className: String): Boolean {
            if (pkg == "com.android.nfc" || pkg == "com.oplus.nfc" || pkg == "com.coloros.nfc") {
                return true
            }
            val cls = className.lowercase()
            return when (pkg) {
                "com.google.android.gms" -> cls.contains("tapandpay") ||
                    cls.contains("tapactivity") ||
                    cls.contains("tapui") ||
                    cls.contains("pay.tap") ||
                    cls.contains("hce") ||
                    cls.contains("nfc") ||
                    cls.contains("transit") ||
                    cls.contains("quickaccess") ||
                    cls.contains("payment")
                "com.google.android.apps.walletnfcrel" -> cls.contains("tap") ||
                    cls.contains("nfc") ||
                    cls.contains("hce") ||
                    cls.contains("transit") ||
                    cls.contains("quickaccess") ||
                    cls.contains("pay") ||
                    cls.contains("card")
                else -> false
            }
        }
    }

    private val coordinator: IslandStateCoordinator
        get() = DynamicIslandApp.instance.coordinator

    private val mainHandler = Handler(Looper.getMainLooper())
    private var hostScope: CoroutineScope? = null
    private var observeJob: Job? = null
    private var nfcWatcherJob: Job? = null
    private var lastNfcUsageTriggerMs: Long = 0L
    private var lastNfcUsageScanWallMs: Long = 0L

    private var uiContext: Context? = null
    private var windowManager: WindowManager? = null
    private var displayManager: DisplayManager? = null
    private var cameraManager: CameraManager? = null
    private var audioManager: AudioManager? = null
    private var usageStatsManager: UsageStatsManager? = null
    private var nfcAdapter: NfcAdapter? = null

    private var overlayView: View? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var systemReceiver: SystemEventReceiver? = null
    private var micMuteReceiver: android.content.BroadcastReceiver? = null

    private val unavailableCameraIds = mutableSetOf<String>()
    private val activeTorchCameraIds = mutableSetOf<String>()

    var isStarted: Boolean = false
        private set

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            if (displayId == Display.DEFAULT_DISPLAY) {
                syncLandscapeState()
            }
        }
    }

    private val cameraAvailabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraUnavailable(cameraId: String) {
            unavailableCameraIds.add(cameraId)
            publishCameraIndicator()
        }

        override fun onCameraAvailable(cameraId: String) {
            unavailableCameraIds.remove(cameraId)
            publishCameraIndicator()
        }
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (enabled) activeTorchCameraIds.add(cameraId) else activeTorchCameraIds.remove(cameraId)
            coordinator.onExternalTorchStateChanged(enabled)
            publishCameraIndicator()
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            activeTorchCameraIds.remove(cameraId)
            publishCameraIndicator()
        }
    }

    private fun refreshMicPrivacyIndicator(configs: List<AudioRecordingConfiguration>? = null) {
        val isMuted = try { audioManager?.isMicrophoneMute == true } catch (_: Exception) { false }
        val activeConfigs = configs ?: try { audioManager?.activeRecordingConfigurations.orEmpty() } catch (_: Exception) { emptyList() }
        val silencedFlags = activeConfigs.map { cfg ->
            try { cfg.isClientSilenced } catch (_: Exception) { false }
        }
        val activeMic = IslandOverlayLayoutPolicy.isMicHardwareActive(
            isMicrophoneMute = isMuted,
            clientSilencedFlags = silencedFlags
        )
        coordinator.updatePrivacyIndicators(micInUse = activeMic)
    }

    private val audioRecordingCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
            refreshMicPrivacyIndicator(configs.orEmpty())
        }
    }

    private val audioPlaybackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
            if (hostMode != OverlayHostMode.BANKING_SAFE || configs.isNullOrEmpty()) return
            val hasShortChime = configs.any { cfg ->
                val u = cfg.audioAttributes.usage
                u == AudioAttributes.USAGE_ASSISTANCE_SONIFICATION ||
                    u == AudioAttributes.USAGE_NOTIFICATION ||
                    u == AudioAttributes.USAGE_NOTIFICATION_EVENT
            }
            if (hasShortChime && isNfcHardwareEnabled()) {
                probeRecentWalletNfcTap(windowMs = 3500L)
            }
        }
    }

    private fun publishCameraIndicator() {
        val realCameraInUse = (unavailableCameraIds - activeTorchCameraIds).isNotEmpty()
        coordinator.updatePrivacyIndicators(cameraInUse = realCameraInUse)
    }

    fun start(): Boolean {
        if (isStarted) return true
        if (hostMode == OverlayHostMode.BANKING_SAFE && !Settings.canDrawOverlays(serviceContext)) {
            return false
        }

        displayManager = serviceContext.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        cameraManager = serviceContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        audioManager = serviceContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        usageStatsManager = serviceContext.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
        nfcAdapter = try { NfcAdapter.getDefaultAdapter(serviceContext) } catch (_: Exception) { null }

        // On Android 12–15, a non-UI Service must obtain an official WindowContext for TYPE_APPLICATION_OVERLAY
        val resolvedUiCtx: Context = if (hostMode == OverlayHostMode.BANKING_SAFE) {
            try {
                val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
                if (display != null) {
                    serviceContext.createDisplayContext(display)
                        .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
                } else {
                    serviceContext
                }
            } catch (_: Exception) {
                serviceContext
            }
        } else {
            serviceContext
        }

        uiContext = resolvedUiCtx
        windowManager = resolvedUiCtx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: (serviceContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
            ?: return false

        isStarted = true
        hostScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        coordinator.onOverlayHostAttached(hostMode)
        coordinator.systemActionHandler = object : IslandStateCoordinator.SystemActionHandler {
            override fun onTakeScreenshot() {
                onTakeScreenshotAction?.invoke()
            }

            override fun onLockScreen() {
                onLockScreenAction?.invoke()
            }

            override fun onLaunchIntent(intent: Intent, asFloatingWindow: Boolean): Boolean {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                val launchCtx = uiContext ?: serviceContext
                if (asFloatingWindow) {
                    try {
                        val opts = NotificationActionStore.buildLaunchOptions(asFloatingWindow = true)
                        launchCtx.startActivity(intent, opts)
                        return true
                    } catch (_: Exception) {
                    }
                }
                return try {
                    val opts = NotificationActionStore.buildLaunchOptions(asFloatingWindow = false)
                    launchCtx.startActivity(intent, opts)
                    true
                } catch (_: Exception) {
                    try {
                        launchCtx.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
            }
        }

        detectAndSaveCutoutGeometry()
        syncDeviceContext()
        registerSystemReceiver()
        registerPrivacyIndicatorCallbacks()
        try {
            displayManager?.registerDisplayListener(displayListener, mainHandler)
        } catch (_: Exception) {
        }
        observeCalibrationAndState()
        startBankingSafeNfcWatcherIfEligible()
        IslandQuickTileService.requestSync(serviceContext)
        return true
    }

    fun onConfigurationChanged(newConfig: Configuration) {
        if (!isStarted) return
        val isLandscape = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || isDeviceInLandscape()
        coordinator.updateContext(landscape = isLandscape)
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false

        observeJob?.cancel()
        observeJob = null
        nfcWatcherJob?.cancel()
        nfcWatcherJob = null
        hostScope?.cancel()
        hostScope = null

        detachOverlayView()

        try {
            cameraManager?.unregisterAvailabilityCallback(cameraAvailabilityCallback)
            cameraManager?.unregisterTorchCallback(torchCallback)
        } catch (_: Exception) {
        }
        try {
            audioManager?.unregisterAudioRecordingCallback(audioRecordingCallback)
            audioManager?.unregisterAudioPlaybackCallback(audioPlaybackCallback)
        } catch (_: Exception) {
        }
        try {
            displayManager?.unregisterDisplayListener(displayListener)
        } catch (_: Exception) {
        }

        systemReceiver?.let {
            try {
                serviceContext.unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        systemReceiver = null
        micMuteReceiver?.let {
            try {
                serviceContext.unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        micMuteReceiver = null
        unavailableCameraIds.clear()
        activeTorchCameraIds.clear()

        coordinator.onOverlayHostDetached(hostMode)
        IslandQuickTileService.requestSync(serviceContext)
    }

    private fun registerPrivacyIndicatorCallbacks() {
        try {
            cameraManager?.registerAvailabilityCallback(cameraAvailabilityCallback, mainHandler)
            cameraManager?.registerTorchCallback(torchCallback, mainHandler)
        } catch (_: Exception) {
        }
        try {
            audioManager?.registerAudioRecordingCallback(audioRecordingCallback, mainHandler)
            if (hostMode == OverlayHostMode.BANKING_SAFE) {
                audioManager?.registerAudioPlaybackCallback(audioPlaybackCallback, mainHandler)
            }
            refreshMicPrivacyIndicator()
            if (micMuteReceiver == null) {
                val muteRcv = object : android.content.BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        if (intent?.action == AudioManager.ACTION_MICROPHONE_MUTE_CHANGED) {
                            refreshMicPrivacyIndicator()
                        }
                    }
                }
                val muteFilter = IntentFilter(AudioManager.ACTION_MICROPHONE_MUTE_CHANGED)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    serviceContext.registerReceiver(muteRcv, muteFilter, Context.RECEIVER_EXPORTED)
                } else {
                    @Suppress("DEPRECATION")
                    serviceContext.registerReceiver(muteRcv, muteFilter)
                }
                micMuteReceiver = muteRcv
            }
        } catch (_: Exception) {
        }
    }

    private fun isNfcHardwareEnabled(): Boolean {
        return try {
            (nfcAdapter ?: NfcAdapter.getDefaultAdapter(serviceContext))?.isEnabled == true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Banking-Safe Contactless NFC / Bus T10 Transit Tap Detector (v4.3.0):
     * Works WITHOUT AccessibilityService! Uses optional Usage Access (100% Banking-Safe) to detect
     * Google Wallet's contactless tap checkmark overlay (even on Silent/Vibrate with 0đ no-receipt taps).
     * Immediately pauses whenever screen is off, locked, NFC is off, or Usage Access isn't granted (0% idle drain).
     */
    private fun startBankingSafeNfcWatcherIfEligible() {
        if (hostMode != OverlayHostMode.BANKING_SAFE) return
        val scope = hostScope ?: return
        nfcWatcherJob?.cancel()
        lastNfcUsageScanWallMs = System.currentTimeMillis()
        nfcWatcherJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                val st = coordinator.uiState.value
                val shouldWatch = st.preferences.masterEnabled &&
                    st.preferences.walletEffectEnabled &&
                    !st.isBankingPaused &&
                    !st.isScreenOff &&
                    !st.isLocked &&
                    !st.accessibilityConnected &&
                    isNfcHardwareEnabled() &&
                    PermissionChecker.isUsageAccessGranted(serviceContext)

                if (shouldWatch) {
                    val nowWall = System.currentTimeMillis()
                    val fromWall = (lastNfcUsageScanWallMs - 250L).coerceAtLeast(nowWall - 3500L)
                    lastNfcUsageScanWallMs = nowWall
                    probeRecentWalletNfcTap(windowMs = (nowWall - fromWall).coerceIn(500L, 4000L))
                    delay(1400L)
                } else {
                    lastNfcUsageScanWallMs = System.currentTimeMillis()
                    delay(4000L)
                }
            }
        }
    }

    private fun probeRecentWalletNfcTap(windowMs: Long) {
        val st = coordinator.uiState.value
        if (!st.preferences.masterEnabled || !st.preferences.walletEffectEnabled || st.isBankingPaused) return
        if (!PermissionChecker.isUsageAccessGranted(serviceContext)) return
        val usm = usageStatsManager ?: return

        val nowElapsed = SystemClock.elapsedRealtime()
        if (nowElapsed - lastNfcUsageTriggerMs < 5500L) return

        val end = System.currentTimeMillis()
        val start = end - windowMs
        val events = try {
            usm.queryEvents(start, end)
        } catch (_: Exception) {
            return
        } ?: return

        val ev = UsageEvents.Event()
        var matched = false
        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            if (ev.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                val pkg = ev.packageName.orEmpty()
                val cls = ev.className.orEmpty()
                if (isWalletNfcTapComponent(pkg, cls)) {
                    matched = true
                    break
                }
            }
        }
        if (matched) {
            lastNfcUsageTriggerMs = nowElapsed
            mainHandler.post {
                coordinator.triggerWalletNfcTransitTap()
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun ensureOverlayViewAttached(params: WindowManager.LayoutParams) {
        val wm = windowManager ?: return
        val ctx = uiContext ?: serviceContext
        if (hostMode == OverlayHostMode.BANKING_SAFE && !Settings.canDrawOverlays(serviceContext)) {
            detachOverlayView()
            return
        }

        val existing = overlayView
        if (existing != null && existing.isAttachedToWindow) {
            overlayParams = params
            try {
                wm.updateViewLayout(existing, params)
            } catch (_: Exception) {
            }
            return
        }

        detachOverlayView()

        val owner = OverlayLifecycleOwner().also { it.onCreate() }
        lifecycleOwner = owner
        overlayParams = params

        val composeView = ComposeView(ctx).apply {
            isSoundEffectsEnabled = false
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                DynamicIslandOverlay(coordinator = coordinator)
            }
        }

        val rootContainer = OverlayRootContainer(ctx, ::resolveCurrentDisplayWidthPx).apply {
            isSoundEffectsEnabled = false
            clipChildren = false
            clipToPadding = false
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE && coordinator.uiState.value.isExpanded) {
                    coordinator.collapse()
                } else if (event.action == MotionEvent.ACTION_DOWN && coordinator.uiState.value.isExpanded) {
                    coordinator.notifyExpandedUserInteraction()
                }
                false
            }
            addView(
                composeView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP or Gravity.CENTER_HORIZONTAL
                )
            )
        }

        overlayView = rootContainer
        try {
            wm.addView(rootContainer, params)
        } catch (e: Exception) {
            IslandLogger.warn("OverlayHost", "WindowManager.addView failed (mode=$hostMode)", e)
            overlayView = null
            owner.onDestroy()
            lifecycleOwner = null
        }
    }

    private fun resolveCurrentDisplayWidthPx(): Int {
        val wmWidth = try {
            windowManager?.currentWindowMetrics?.bounds?.width() ?: 0
        } catch (_: Exception) {
            0
        }
        if (wmWidth > 0) return wmWidth
        return (uiContext ?: serviceContext).resources.displayMetrics.widthPixels
    }

    /**
     * Escapes Android ViewRootImpl's 320dp (config_prefDialogWidth) WRAP_CONTENT measurement cap
     * by signaling MEASURED_STATE_TOO_SMALL whenever Compose content hits a narrowed AT_MOST width.
     */
    private class OverlayRootContainer(
        context: Context,
        private val displayWidthPxProvider: () -> Int
    ) : FrameLayout(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            val isAtMost = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.AT_MOST
            val specWidth = MeasureSpec.getSize(widthMeasureSpec)
            val measuredW = measuredWidth
            val screenWidth = displayWidthPxProvider()
            if (IslandOverlayLayoutPolicy.shouldRequestWiderOverlayWindow(
                    isAtMostMode = isAtMost,
                    specWidthPx = specWidth,
                    measuredWidthPx = measuredW,
                    screenWidthPx = screenWidth
                )
            ) {
                setMeasuredDimension(
                    measuredW or View.MEASURED_STATE_TOO_SMALL,
                    measuredHeightAndState
                )
            }
        }
    }

    private fun detachOverlayView() {
        val wm = windowManager
        overlayView?.let { view ->
            try {
                if (view.isAttachedToWindow) {
                    wm?.removeView(view)
                }
            } catch (_: Exception) {
            }
        }
        overlayView = null
        overlayParams = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private fun observeCalibrationAndState() {
        val scope = hostScope ?: return
        observeJob?.cancel()
        observeJob = scope.launch {
            coordinator.uiState
                .map {
                    val suppressTouch = it.displayMode == IslandDisplayMode.HIDDEN &&
                        (it.isLandscape || !it.preferences.masterEnabled || it.isBankingPaused)
                    // True WindowManager removal when Banking-Paused, disabled, or hidden (zero ghost overlay for banking apps!)
                    val shouldDetachCompletely = it.isBankingPaused ||
                        !it.preferences.masterEnabled ||
                        (it.displayMode == IslandDisplayMode.HIDDEN &&
                            (hostMode == OverlayHostMode.BANKING_SAFE || it.isLandscape))
                    listOf(
                        it.preferences.calibration,
                        it.displayMode,
                        it.primaryItem == null,
                        it.primaryItem.isSystemConfigAlert(),
                        it.isLocked,
                        it.isExpanded,
                        it.isReplyInputFocused,
                        suppressTouch,
                        it.isScreenOff,
                        it.preferences.ghostModeEnabled,
                        shouldDetachCompletely
                    )
                }
                .distinctUntilChanged()
                .collect { stateTuple ->
                    val cal = stateTuple[0] as IslandCalibration
                    val displayMode = stateTuple[1] as IslandDisplayMode
                    val primaryIsNull = stateTuple[2] as Boolean
                    val isSystemAlert = stateTuple[3] as Boolean
                    val isLocked = stateTuple[4] as Boolean
                    val isExpanded = stateTuple[5] as Boolean
                    val replyFocused = stateTuple[6] as Boolean
                    val suppressTouch = stateTuple[7] as Boolean
                    val isScreenOff = stateTuple[8] as Boolean
                    val ghostMode = stateTuple[9] as Boolean
                    val shouldDetachCompletely = stateTuple[10] as Boolean

                    if (shouldDetachCompletely) {
                        detachOverlayView()
                        return@collect
                    }

                    val ctx = uiContext ?: serviceContext
                    val density = ctx.resources.displayMetrics.density
                    val profile = cal.active(isLocked)

                    val (activeOffsetX, activeOffsetY) = when (displayMode) {
                        IslandDisplayMode.EXPANDED ->
                            profile.expandedOffsetXDp to profile.expandedOffsetYDp
                        IslandDisplayMode.COMPACT_SINGLE, IslandDisplayMode.SPLIT_DUAL -> {
                            if (primaryIsNull) {
                                profile.idleOffsetXDp to profile.idleOffsetYDp
                            } else {
                                profile.compactOffsetXDp to profile.compactOffsetYDp
                            }
                        }
                        IslandDisplayMode.TRANSIENT_ALERT -> {
                            if (isSystemAlert) {
                                profile.systemOffsetXDp to profile.systemOffsetYDp
                            } else {
                                profile.notifOffsetXDp to profile.notifOffsetYDp
                            }
                        }
                        IslandDisplayMode.ALWAYS_ON_PILL, IslandDisplayMode.HIDDEN ->
                            profile.idleOffsetXDp to profile.idleOffsetYDp
                    }

                    var flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                    if (isExpanded) {
                        flags = flags or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                    }
                    if (!replyFocused) {
                        flags = flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    }
                    if (suppressTouch || isScreenOff) {
                        flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    }
                    if (ghostMode) {
                        flags = flags or WindowManager.LayoutParams.FLAG_SECURE
                    }

                    val params = (overlayParams ?: WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        windowType,
                        flags,
                        PixelFormat.TRANSLUCENT
                    )).apply {
                        type = windowType
                        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                        x = (activeOffsetX * density).roundToInt()
                        y = (activeOffsetY * density).roundToInt()
                        this.flags = flags
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    }

                    ensureOverlayViewAttached(params)

                    if (isScreenOff) {
                        lifecycleOwner?.onPauseToSleep()
                    } else {
                        lifecycleOwner?.onResumeFromSleep()
                    }
                }
        }
    }

    private fun detectAndSaveCutoutGeometry() {
        val scope = hostScope ?: return
        val wm = windowManager ?: return
        scope.launch {
            val cutout = try {
                wm.currentWindowMetrics.windowInsets.displayCutout
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                IslandLogger.warn("OverlayHost", "Read displayCutout failed", e)
                null
            } ?: return@launch
            val rect = cutout.boundingRectTop
            if (rect.width() <= 0 || rect.height() <= 0) return@launch

            val density = (uiContext ?: serviceContext).resources.displayMetrics.density
            val screenWidthPx = try {
                wm.currentWindowMetrics.bounds.width()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                IslandLogger.warn("OverlayHost", "Read windowMetrics bounds failed", e)
                (uiContext ?: serviceContext).resources.displayMetrics.widthPixels
            }
            val topDp = (rect.top / density).coerceAtLeast(4f)
            val heightDp = ((rect.height() / density) + 8f).coerceIn(28f, 44f)
            val widthDp = ((rect.width() / density) * 3.1f).coerceIn(104f, 148f)
            val offsetXDp = DeviceOemProfile.computeCutoutCenterOffsetXDp(
                cutoutLeftPx = rect.left,
                cutoutRightPx = rect.right,
                screenWidthPx = screenWidthPx,
                density = density,
                pillWidthDp = widthDp
            )

            val repo = DynamicIslandApp.instance.preferencesRepository
            val current = repo.getCurrent()
            if (!current.calibration.cutoutDetected) {
                repo.updateCalibration { cal ->
                    val updatedHome = cal.home.copy(
                        idleOffsetXDp = offsetXDp,
                        idleOffsetYDp = topDp,
                        idleWidthDp = widthDp,
                        idleHeightDp = heightDp,
                        compactOffsetXDp = offsetXDp,
                        compactOffsetYDp = topDp,
                        notifOffsetYDp = topDp,
                        systemOffsetXDp = offsetXDp,
                        systemOffsetYDp = topDp,
                        expandedOffsetYDp = topDp
                    )
                    val updatedLock = cal.lock.copy(
                        idleOffsetXDp = offsetXDp,
                        idleOffsetYDp = topDp,
                        idleWidthDp = widthDp,
                        idleHeightDp = heightDp,
                        compactOffsetXDp = offsetXDp,
                        compactOffsetYDp = topDp,
                        notifOffsetYDp = topDp,
                        systemOffsetXDp = offsetXDp,
                        systemOffsetYDp = topDp,
                        expandedOffsetYDp = topDp
                    )
                    cal.copy(
                        home = updatedHome,
                        lock = updatedLock,
                        cutoutDetected = true,
                        cutoutWidthPx = rect.width(),
                        cutoutHeightPx = rect.height(),
                        cutoutTopPx = rect.top
                    )
                }
            } else {
                repo.updateCalibration { cal ->
                    cal.copy(
                        cutoutWidthPx = rect.width(),
                        cutoutHeightPx = rect.height(),
                        cutoutTopPx = rect.top
                    )
                }
            }
        }
    }

    private fun registerSystemReceiver() {
        if (systemReceiver != null) return
        val receiver = SystemEventReceiver(coordinator).also {
            it.seedConnectedAudioDevices(serviceContext)
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(android.bluetooth.BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            addAction(android.bluetooth.BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            addAction(android.bluetooth.BluetoothHearingAid.ACTION_CONNECTION_STATE_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                addAction(android.bluetooth.BluetoothLeAudio.ACTION_LE_AUDIO_CONNECTION_STATE_CHANGED)
            }
            addAction(SystemEventReceiver.ACTION_BT_BATTERY_LEVEL_CHANGED)
            addAction(android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            serviceContext.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            serviceContext.registerReceiver(receiver, filter)
        }
        systemReceiver = receiver
    }

    private fun isDeviceInLandscape(): Boolean {
        val bounds = try {
            windowManager?.currentWindowMetrics?.bounds
        } catch (_: Exception) {
            null
        }
        if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
            if (bounds.width() > bounds.height()) return true
        }
        val rotation = try {
            displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        } catch (_: Exception) {
            Surface.ROTATION_0
        }
        if (rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270) {
            return true
        }
        return (uiContext ?: serviceContext).resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    private fun syncLandscapeState() {
        coordinator.updateContext(landscape = isDeviceInLandscape())
    }

    private fun syncDeviceContext() {
        val keyguard = serviceContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isLocked = keyguard?.isKeyguardLocked == true
        coordinator.updateContext(landscape = isDeviceInLandscape(), locked = isLocked)
    }
}
