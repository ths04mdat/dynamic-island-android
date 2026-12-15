package com.oppo.dynamicisland.service

import android.app.Notification
import android.app.NotificationManager
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.support.v4.media.RatingCompat
import android.support.v4.media.session.MediaControllerCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.LruCache
import androidx.palette.graphics.Palette
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.DownloadProgressIslandItem
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.LoopMode
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.MediaQueueTrack
import com.oppo.dynamicisland.core.model.MediaSessionSummary
import com.oppo.dynamicisland.core.model.NavDirection
import com.oppo.dynamicisland.core.model.NavigationIslandItem
import com.oppo.dynamicisland.core.model.NotificationActionSummary
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.OtpIslandItem
import com.oppo.dynamicisland.core.model.TimerIslandItem
import com.oppo.dynamicisland.core.model.TimerKind
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.WalletPaymentIslandItem
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.providers.alarm.IslandAlarmScheduler
import com.oppo.dynamicisland.providers.notification.NativeAlarmParser
import com.oppo.dynamicisland.providers.notification.NotificationActionStore
import com.oppo.dynamicisland.providers.notification.OtpNotificationParser
import com.oppo.dynamicisland.providers.notification.VnLiveActivityParser
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap

/**
 * Full Listener Service (v3.0.0):
 * - Multi-session MediaController + MediaControllerCompat bridge (accurate Shuffle & Loop sync/control,
 *   harmonious Pastel Album Accent with Pastel Blue fallback — zero muddy brown bug).
 * - Google Meet & CallStyle handling (ongoing detection, Return-to-Call BAL, Leave/End, Mute).
 * - Silent notification filtering via Ranking/NotificationChannel importance & sound/vibration checks.
 * - App Lock & Sensitive notification masking (always masked even when phone is unlocked).
 * - Google Wallet tap-to-pay card payment detection.
 * - Live Activities: Google Maps, Downloading & Sending/Uploading progress, Clock/Recorder.
 */
class IslandNotificationService : NotificationListenerService() {

    companion object {
        private const val PASTEL_BLUE_DEFAULT = 0xFF89B4FA.toInt()
        private const val AMBIENT_BLUE_PRIMARY = 0xFF283A5C.toInt()
        private const val AMBIENT_BLUE_SECONDARY = 0xFF151E30.toInt()

        /**
         * Pure JVM-testable guard (BUG-01): prevents ringing or upcoming system alarms
         * (e.g. OPPO Clock CATEGORY_ALARM) from being misclassified as a P2 Stopwatch timer.
         */
        internal fun shouldTreatClockNotificationAsLiveTimer(
            pkg: String,
            category: String?,
            isOngoing: Boolean,
            usesChronometer: Boolean
        ): Boolean {
            if (!isOngoing) return false
            if (category == Notification.CATEGORY_ALARM) return false
            val isRecorder = pkg.contains("soundrecorder", true) || pkg.contains("recorder", true)
            if (isRecorder) return true
            return usesChronometer
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    private data class TrackedMediaSession(
        val framework: MediaController,
        val frameworkCb: MediaController.Callback,
        val compat: MediaControllerCompat?,
        val compatCb: MediaControllerCompat.Callback?
    )

    private var mediaSessionManager: MediaSessionManager? = null
    private val trackedSessions = LinkedHashMap<MediaSession.Token, TrackedMediaSession>()
    private var selectedSession: TrackedMediaSession? = null
    private var manualSelectedToken: MediaSession.Token? = null

    private var cachedArtHash: Int = 0
    private var cachedAccentColor: Int = PASTEL_BLUE_DEFAULT
    private var cachedAmbientPrimary: Int = AMBIENT_BLUE_PRIMARY
    private var cachedAmbientSecondary: Int = AMBIENT_BLUE_SECONDARY

    // Short-lived optimistic overrides so Shuffle/Loop/Like UI responds immediately while player updates
    private var optimisticShuffle: Triple<MediaSession.Token, Boolean, Long>? = null
    private var optimisticLoop: Triple<MediaSession.Token, LoopMode, Long>? = null
    private var optimisticLike: Triple<MediaSession.Token, Boolean, Long>? = null

    private val recentNotifSignatureMs = ConcurrentHashMap<String, Pair<Int, Long>>()
    private val recentPkgBurstMs = ConcurrentHashMap<String, Long>()
    private val activeCallKeys = ConcurrentHashMap.newKeySet<String>()
    private val activeNativeAlarmKeys = ConcurrentHashMap.newKeySet<String>()
    private val activeLiveKeys = ConcurrentHashMap<String, String>()
    private var lastWalletNotifMs: Long = 0L

    private data class CachedAppMeta(val appName: String, val icon: Bitmap?, val accentColor: Int)
    private val appMetaCache = LruCache<String, CachedAppMeta>(48)

    private val coordinator: IslandStateCoordinator
        get() = DynamicIslandApp.instance.coordinator

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            syncTrackedControllers(controllers.orEmpty())
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        coordinator.setNotificationServiceConnected(true)

        // Auto-boot Banking-Safe Overlay Host after device reboot (no BOOT_COMPLETED permission needed!)
        val st = coordinator.uiState.value
        if (st.preferences.masterEnabled && !st.accessibilityConnected && Settings.canDrawOverlays(this)) {
            IslandKeepAliveService.start(this)
        }

        coordinator.quickControls.serviceAudioContextProvider = { this@IslandNotificationService }
        coordinator.quickControls.mediaSessionVolumeSetter = { targetLevel ->
            var applied = false
            val candidates = buildList {
                selectedSession?.framework?.let { add(it) }
                synchronized(trackedSessions) {
                    trackedSessions.values.forEach { s ->
                        if (s.framework != selectedSession?.framework) add(s.framework)
                    }
                }
            }
            for (ctrl in candidates) {
                try {
                    val info = ctrl.playbackInfo
                    if (info.playbackType == MediaController.PlaybackInfo.PLAYBACK_TYPE_LOCAL) {
                        ctrl.setVolumeTo(targetLevel, 0)
                        applied = true
                        break
                    }
                } catch (_: Exception) {
                }
            }
            applied
        }

        coordinator.mediaTransportHandler = object : IslandStateCoordinator.MediaTransportHandler {
            override fun onPlayPause() {
                val controller = selectedSession?.framework ?: return
                val state = controller.playbackState?.state
                if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
            }

            override fun onNext() {
                selectedSession?.framework?.transportControls?.skipToNext()
            }

            override fun onPrevious() {
                selectedSession?.framework?.transportControls?.skipToPrevious()
            }

            override fun onSeekTo(positionMs: Long) {
                selectedSession?.framework?.transportControls?.seekTo(positionMs)
            }

            override fun onToggleShuffle() {
                val session = selectedSession ?: return
                val currentShuffle = resolveShuffleState(session)
                val targetShuffle = !currentShuffle
                optimisticShuffle = Triple(session.framework.sessionToken, targetShuffle, SystemClock.elapsedRealtime())

                val customAction = findShuffleCustomAction(session.framework.playbackState)
                if (customAction != null) {
                    try {
                        session.framework.transportControls.sendCustomAction(customAction, customAction.extras)
                    } catch (_: Exception) {
                    }
                } else {
                    try {
                        session.compat?.transportControls?.setShuffleMode(
                            if (targetShuffle) PlaybackStateCompat.SHUFFLE_MODE_ALL
                            else PlaybackStateCompat.SHUFFLE_MODE_NONE
                        )
                    } catch (_: Exception) {
                    }
                }
                pushMediaState(session)
            }

            override fun onCycleLoopMode() {
                val session = selectedSession ?: return
                val currentLoop = resolveLoopMode(session)
                // User spec: 1st tap -> Loop One, 2nd tap -> Loop Queue (All), 3rd tap -> Off
                val nextLoop = when (currentLoop) {
                    LoopMode.OFF -> LoopMode.ONE
                    LoopMode.ONE -> LoopMode.ALL
                    LoopMode.ALL -> LoopMode.OFF
                }
                optimisticLoop = Triple(session.framework.sessionToken, nextLoop, SystemClock.elapsedRealtime())

                val compatRepeat = session.compat?.repeatMode ?: PlaybackStateCompat.REPEAT_MODE_INVALID
                val customAction = findRepeatCustomAction(session.framework.playbackState, nextLoop)
                val compatValid = compatRepeat != PlaybackStateCompat.REPEAT_MODE_INVALID

                if (customAction != null && !compatValid) {
                    try {
                        session.framework.transportControls.sendCustomAction(customAction, customAction.extras)
                    } catch (_: Exception) {
                    }
                } else {
                    val targetCompatMode = when (nextLoop) {
                        LoopMode.ONE -> PlaybackStateCompat.REPEAT_MODE_ONE
                        LoopMode.ALL -> PlaybackStateCompat.REPEAT_MODE_ALL
                        LoopMode.OFF -> PlaybackStateCompat.REPEAT_MODE_NONE
                    }
                    var sentCompat = false
                    try {
                        session.compat?.transportControls?.setRepeatMode(targetCompatMode)
                        sentCompat = session.compat != null
                    } catch (_: Exception) {
                    }
                    if (!sentCompat && customAction != null) {
                        try {
                            session.framework.transportControls.sendCustomAction(customAction, customAction.extras)
                        } catch (_: Exception) {
                        }
                    }
                }
                pushMediaState(session)
            }

            override fun onToggleLike() {
                val session = selectedSession ?: return
                val currentLiked = resolveLikedState(session)
                val targetLiked = !currentLiked
                optimisticLike = Triple(session.framework.sessionToken, targetLiked, SystemClock.elapsedRealtime())

                val customAction = findLikeCustomAction(session.framework.playbackState)
                if (customAction != null) {
                    try {
                        session.framework.transportControls.sendCustomAction(customAction, customAction.extras)
                    } catch (_: Exception) {
                    }
                } else {
                    try {
                        session.compat?.transportControls?.setRating(RatingCompat.newHeartRating(targetLiked))
                    } catch (_: Exception) {
                    }
                }
                pushMediaState(session)
            }

            override fun onSkipToQueueItem(queueId: Long) {
                try {
                    selectedSession?.framework?.transportControls?.skipToQueueItem(queueId)
                } catch (_: Exception) {
                }
            }

            override fun onSwitchMediaSession(sessionId: String) {
                val target = synchronized(trackedSessions) {
                    trackedSessions.values.firstOrNull { sessionKeyFor(it.framework.sessionToken) == sessionId }
                } ?: return
                manualSelectedToken = target.framework.sessionToken
                evaluateBestMediaController()
            }

            override fun onOpenMediaApp() {
                val controller = selectedSession?.framework ?: return
                controller.sessionActivity?.let { pi ->
                    if (NotificationActionStore.sendAllowingBal(pi)) return
                }
                coordinator.launchPackageFromOverlay(controller.packageName)
            }

            override fun onCloseMediaPlayer() {
                val controller = selectedSession?.framework ?: return
                try {
                    val state = controller.playbackState?.state
                    if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                        controller.transportControls.pause()
                    }
                    controller.transportControls.stop()
                } catch (_: Exception) {
                }
            }
        }

        coordinator.notificationActionHandler = object : IslandStateCoordinator.NotificationActionHandler {
            override fun onOpenNotification(key: String, sourcePackage: String, asFloatingWindow: Boolean) {
                if (!NotificationActionStore.openContentIntent(key, asFloatingWindow)) {
                    coordinator.launchPackageFromOverlay(sourcePackage, asFloatingWindow)
                }
            }

            override fun onSendQuickReply(key: String, text: String): Boolean {
                return NotificationActionStore.sendDirectReply(this@IslandNotificationService, key, text)
            }

            override fun onMarkRead(key: String) {
                val triggered = NotificationActionStore.triggerMarkRead(key)
                if (!triggered) {
                    try {
                        cancelNotification(key)
                    } catch (_: Exception) {
                    }
                }
            }

            override fun onDismissNotification(key: String) {
                try {
                    cancelNotification(key)
                } catch (_: Exception) {
                }
            }

            override fun onTriggerAction(key: String, actionIndex: Int) {
                NotificationActionStore.triggerActionByIndex(key, actionIndex)
            }

            override fun onAnswerCall(key: String) {
                NotificationActionStore.triggerAnswerCall(key)
            }

            override fun onDeclineCall(key: String) {
                NotificationActionStore.triggerDeclineCall(key)
            }

            override fun onMuteCall(key: String): Boolean {
                return NotificationActionStore.triggerMuteCall(key)
            }
        }

        mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        val component = ComponentName(this, IslandNotificationService::class.java)
        try {
            mediaSessionManager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component, mainHandler)
            refreshActiveSessions()
        } catch (e: SecurityException) {
            IslandLogger.warn("NotifService", "MediaSession listener denied", e)
        }
        // Passively scan any currently pinned Weather notification on startup (0% network!)
        try {
            activeNotifications?.forEach { sbn ->
                tryCapturePassiveWeather(sbn, sbn.notification, sbn.notification?.extras ?: Bundle.EMPTY)
            }
        } catch (e: Exception) {
            IslandLogger.warn("NotifService", "Initial weather scan failed", e)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        coordinator.quickControls.mediaSessionVolumeSetter = null
        coordinator.quickControls.serviceAudioContextProvider = null
        cleanupAll()
        coordinator.setNotificationServiceConnected(false)
    }

    override fun onDestroy() {
        coordinator.quickControls.mediaSessionVolumeSetter = null
        coordinator.quickControls.serviceAudioContextProvider = null
        cleanupAll()
        coordinator.setNotificationServiceConnected(false)
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?, rankingMap: RankingMap?) {
        processNotificationPosted(sbn, rankingMap ?: currentRanking)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        processNotificationPosted(sbn, currentRanking)
    }

    private fun processNotificationPosted(sbn: StatusBarNotification?, rankingMap: RankingMap?) {
        if (sbn == null) return
        val prefs = coordinator.uiState.value.preferences
        if (!prefs.masterEnabled) return

        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return
        if (pkg == "android" || pkg == "com.android.systemui") return

        val notification = sbn.notification ?: return
        val extras = notification.extras ?: Bundle.EMPTY

        // 1. Instant MediaSession wake-up
        val mediaToken = extractMediaSessionToken(extras)
        if (mediaToken != null) {
            ensureControllerTracked(mediaToken)
            refreshActiveSessions()
            return
        }

        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        // 1.5. Passive Weather Notification Capture (ColorOS Weather / Google Weather / Breezy Weather -> 0% drain!)
        if (prefs.weatherEnabled && tryCapturePassiveWeather(sbn, notification, extras)) {
            if (sbn.isOngoing || notification.category == Notification.CATEGORY_STATUS) {
                return
            }
        }

        // 2. Calls & Google Meet / Meetings
        val isCall = isCallNotification(sbn, notification, extras)
        if (isCall) {
            if (!prefs.callsEnabled) return
            handleCallNotification(sbn, notification, extras)
            return
        }

        // 2.5. Native System Alarm Clock P0 Mirror (OPPO Clock / Google Clock / Samsung Clock)
        if (tryHandleNativeSystemAlarm(sbn, notification, extras)) {
            return
        }

        // 3. Google Wallet Card / NFC Payment effect
        if (prefs.walletEffectEnabled && tryHandleWalletPayment(sbn, notification, extras)) {
            return
        }

        // 4. Ongoing Live Activities (Google Maps, Downloading/Sending, System Timer/Recorder)
        if (prefs.liveActivitiesEnabled && tryHandleLiveActivity(sbn, notification, extras)) {
            return
        }

        if (!prefs.notificationsEnabled) return
        if (prefs.mutedNotificationPackages.contains(pkg)) return
        // v4.1.0 Allowlist Mode: Only selected / important apps pop up on Island (reduces noisy frequency!)
        if (prefs.notificationAllowlistOnly && !prefs.allowedNotificationPackages.contains(pkg)) return

        if (sbn.isOngoing) return
        if (notification.category == Notification.CATEGORY_TRANSPORT ||
            notification.category == Notification.CATEGORY_SERVICE ||
            notification.category == Notification.CATEGORY_PROGRESS
        ) {
            return
        }

        // 5. Filter out Silent / Ambient / DND-suppressed notifications cleanly!
        val ranking = Ranking()
        val hasRanking = rankingMap?.getRanking(sbn.key, ranking) == true
        if (isSilentOrLowPriorityNotification(notification, if (hasRanking) ranking else null)) {
            return
        }

        // 6. v4.2.0 Pomodoro Focus Mute: silently block Island popups during Focus (keep intact in Android shade!)
        if (coordinator.isFocusMuteBlockingNotifications()) {
            coordinator.recordFocusMutedNotification()
            return
        }

        handleMessageOrAlertNotification(sbn, notification, extras, if (hasRanking) ranking else null, prefs)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val key = sbn.key
        NotificationActionStore.remove(key)
        recentNotifSignatureMs.remove(key)
        if (activeCallKeys.remove(key)) {
            coordinator.removeItem("call_$key")
        }
        if (activeNativeAlarmKeys.remove(key)) {
            coordinator.onNativeSystemAlarmRemoved(key)
        }
        activeLiveKeys.remove(key)?.let { liveItemId ->
            coordinator.removeItem(liveItemId)
        }
        val extras = sbn.notification?.extras
        if (extras != null && extractMediaSessionToken(extras) != null) {
            refreshActiveSessions()
        }
    }

    private fun isSilentOrLowPriorityNotification(notification: Notification, ranking: Ranking?): Boolean {
        // Group-silenced child notification
        if (notification.groupAlertBehavior == Notification.GROUP_ALERT_SUMMARY &&
            (notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0
        ) {
            return true
        }
        if (ranking == null) return false

        // Importance NONE (0), MIN (1), or LOW (2) = Silent notification on Android/ColorOS
        if (ranking.importance <= NotificationManager.IMPORTANCE_LOW) return true
        if (ranking.isAmbient) return true

        // DND visual peeking suppression
        if ((ranking.suppressedVisualEffects and NotificationManager.Policy.SUPPRESSED_EFFECT_PEEK) != 0) {
            return true
        }

        // ColorOS often keeps a silent channel at importance=DEFAULT (3) with sound=null & vibrate=false
        val ch = ranking.channel
        if (ch != null) {
            if (ch.importance <= NotificationManager.IMPORTANCE_LOW) return true
            if (ch.sound == null && !ch.shouldVibrate() && ch.importance <= NotificationManager.IMPORTANCE_DEFAULT) {
                return true
            }
        }
        return false
    }

    private fun shouldForceMaskSensitive(
        pkg: String,
        notification: Notification,
        extras: Bundle,
        ranking: Ranking?,
        prefs: IslandPreferences
    ): Boolean {
        // 1. User-configured App Lock / Sensitive list
        if (prefs.sensitiveNotificationPackages.contains(pkg)) return true

        // 2. Notification explicitly marked SECRET
        if (notification.visibility == Notification.VISIBILITY_SECRET) return true

        // 3. Android 15 system sensitive content redaction check (safe reflection for hidden getter if present)
        if (ranking != null) {
            val sysSensitive = try {
                val m = ranking.javaClass.getMethod("hasSensitiveContent")
                (m.invoke(ranking) as? Boolean) == true
            } catch (_: Exception) {
                false
            }
            if (sysSensitive) return true
        }

        // 4. ColorOS / Oplus App Lock notification extras markers
        for (k in extras.keySet().orEmpty()) {
            val kl = k.lowercase()
            if (kl.contains("applock") ||
                kl.contains("app_lock") ||
                kl.contains("encrypt") ||
                kl.contains("hide_content") ||
                kl.contains("sensitive_content")
            ) {
                @Suppress("DEPRECATION")
                val v = extras.get(k)
                if (v == true || v == 1 || v?.toString().equals("true", true)) {
                    return true
                }
            }
        }

        // 5. Public version explicitly states App Lock / Encrypted / Sensitive hidden
        val pubExtras = notification.publicVersion?.extras
        if (pubExtras != null) {
            val pubText = (
                pubExtras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty() + " " +
                    pubExtras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                ).lowercase()
            if (pubText.contains("app lock") ||
                pubText.contains("sensitive notification") ||
                pubText.contains("nội dung nhạy cảm") ||
                pubText.contains("ứng dụng bị khóa") ||
                pubText.contains("đã bị ẩn")
            ) {
                return true
            }
        }

        return false
    }

    private fun tryHandleWalletPayment(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle
    ): Boolean {
        val pkg = sbn.packageName
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val combined = "$title $text".lowercase()

        val isWalletApp = pkg == "com.google.android.apps.walletnfcrel"
        val isNfcSystemPkg = pkg == "com.android.nfc" || pkg == "com.oplus.nfc" || pkg == "com.coloros.nfc"
        val channelLower = notification.channelId?.lowercase().orEmpty()
        val isGmsTapPay = pkg == "com.google.android.gms" && (
            channelLower.contains("tapandpay") ||
                channelLower.contains("wallet") ||
                channelLower.contains("pay") ||
                channelLower.contains("nfc") ||
                channelLower.contains("transit") ||
                channelLower.contains("hce") ||
                combined.contains("google wallet") ||
                combined.contains("google pay") ||
                combined.contains("contactless") ||
                combined.contains("tap to pay") ||
                (combined.contains("paid") && (combined.contains("visa") || combined.contains("mastercard") || combined.contains("••••")))
            )

        if (!isWalletApp && !isGmsTapPay && !isNfcSystemPkg) return false
        if (!isNfcSystemPkg && title.isBlank() && text.isBlank() && !channelLower.contains("tapandpay")) return false

        val now = SystemClock.elapsedRealtime()
        if (now - lastWalletNotifMs < 1200L) return true
        lastWalletNotifMs = now

        val amountRegex = Regex("""([$€£¥₫]\s?[\d.,]+|[\d.,]+\s?(₫|VND|USD|EUR|GBP|đ))""", RegexOption.IGNORE_CASE)
        val amountMatch = amountRegex.find("$title $text")?.value?.trim().orEmpty()
        val zeroAmountRegex = Regex("""^([$€£¥₫]\s*)?0([.,]0+)?(\s*(₫|VND|USD|EUR|GBP|đ))?$""", RegexOption.IGNORE_CASE)
        val isZeroOrTransit = isNfcSystemPkg ||
            amountMatch.isBlank() ||
            zeroAmountRegex.matches(amountMatch) ||
            combined.contains("transit") ||
            combined.contains("bus") ||
            combined.contains("xe buýt") ||
            combined.contains("metro")
        val cardRegex = Regex("""(Visa|Mastercard|Amex|JCB|NAPAS|Card)[^•\n]*••••\s?\d{4}|••••\s?\d{4}""", RegexOption.IGNORE_CASE)
        val cardMatch = cardRegex.find("$title $text")?.value?.trim().orEmpty()

        val s = coordinator.currentStrings()
        val merchant = title.ifBlank { if (isZeroOrTransit) s.walletTransitTitle else "Google Wallet" }
        val amountText = if (isZeroOrTransit) s.walletNfcDone else amountMatch
        val cardLabel = cardMatch.ifBlank { if (isZeroOrTransit) "Google Wallet • NFC" else "Google Wallet" }

        NotificationActionStore.put(
            "system_wallet_pay",
            NotificationActionStore.StoredNotificationActions(
                contentIntent = notification.contentIntent,
                actions = emptyList(),
                replyAction = null,
                replyRemoteInput = null,
                markReadAction = null,
                answerAction = null,
                declineAction = null
            )
        )

        coordinator.postTransientAlert(
            WalletPaymentIslandItem(
                id = "system_wallet_pay",
                sourcePackage = if (isNfcSystemPkg) "com.google.android.apps.walletnfcrel" else pkg,
                merchant = merchant,
                amountText = amountText,
                cardLabel = cardLabel,
                isProcessing = false,
                isTransitTap = isZeroOrTransit,
                isDemo = false
            ),
            durationMs = if (isZeroOrTransit) 4400L else 5200L
        )
        return true
    }

    private fun extractMediaSessionToken(extras: Bundle): MediaSession.Token? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable(Notification.EXTRA_MEDIA_SESSION)
            }
        } catch (_: Exception) {
            null
        }
    }

    // --- Multi-Session MediaController + MediaControllerCompat Engine ---

    private fun refreshActiveSessions() {
        val component = ComponentName(this, IslandNotificationService::class.java)
        try {
            val controllers = mediaSessionManager?.getActiveSessions(component).orEmpty()
            syncTrackedControllers(controllers)
        } catch (_: Exception) {
        }
    }

    private fun ensureControllerTracked(token: MediaSession.Token) {
        synchronized(trackedSessions) {
            if (trackedSessions.containsKey(token)) return
            try {
                val controller = MediaController(this, token)
                registerTrackedControllerLocked(controller)
            } catch (_: Exception) {
            }
        }
        evaluateBestMediaController()
    }

    private fun syncTrackedControllers(latest: List<MediaController>) {
        synchronized(trackedSessions) {
            val latestTokens = latest.map { it.sessionToken }.toSet()

            val iter = trackedSessions.entries.iterator()
            while (iter.hasNext()) {
                val entry = iter.next()
                if (entry.key !in latestTokens) {
                    unregisterSessionQuietly(entry.value)
                    iter.remove()
                }
            }

            for (controller in latest) {
                if (!trackedSessions.containsKey(controller.sessionToken)) {
                    registerTrackedControllerLocked(controller)
                }
            }
        }
        evaluateBestMediaController()
    }

    private fun unregisterSessionQuietly(session: TrackedMediaSession) {
        try {
            session.framework.unregisterCallback(session.frameworkCb)
        } catch (_: Exception) {
        }
        try {
            if (session.compat != null && session.compatCb != null) {
                session.compat.unregisterCallback(session.compatCb)
            }
        } catch (_: Exception) {
        }
    }

    private fun registerTrackedControllerLocked(controller: MediaController) {
        val token = controller.sessionToken
        val frameworkCb = object : MediaController.Callback() {
            override fun onPlaybackStateChanged(state: PlaybackState?) {
                evaluateBestMediaController()
            }

            override fun onMetadataChanged(metadata: MediaMetadata?) {
                evaluateBestMediaController()
            }

            override fun onQueueChanged(queue: MutableList<MediaSession.QueueItem>?) {
                if (selectedSession?.framework?.sessionToken == token) {
                    evaluateBestMediaController()
                }
            }

            override fun onQueueTitleChanged(title: CharSequence?) {
                if (selectedSession?.framework?.sessionToken == token) {
                    evaluateBestMediaController()
                }
            }

            override fun onSessionDestroyed() {
                synchronized(trackedSessions) {
                    trackedSessions.remove(token)?.let { unregisterSessionQuietly(it) }
                }
                evaluateBestMediaController()
            }
        }

        var compat: MediaControllerCompat? = null
        var compatCb: MediaControllerCompat.Callback? = null
        try {
            val compatToken = MediaSessionCompat.Token.fromToken(token)
            val c = MediaControllerCompat(this, compatToken)
            val cb = object : MediaControllerCompat.Callback() {
                override fun onShuffleModeChanged(shuffleMode: Int) {
                    if (optimisticShuffle?.first == token) optimisticShuffle = null
                    evaluateBestMediaController()
                }

                override fun onRepeatModeChanged(repeatMode: Int) {
                    if (optimisticLoop?.first == token) optimisticLoop = null
                    evaluateBestMediaController()
                }
            }
            c.registerCallback(cb, mainHandler)
            compat = c
            compatCb = cb
        } catch (e: Exception) {
            IslandLogger.warn("NotifService", "MediaControllerCompat attach failed", e)
        }

        try {
            controller.registerCallback(frameworkCb, mainHandler)
            trackedSessions[token] = TrackedMediaSession(controller, frameworkCb, compat, compatCb)
        } catch (e: Exception) {
            IslandLogger.warn("NotifService", "Framework MediaController attach failed", e)
            if (compat != null && compatCb != null) {
                try {
                    compat.unregisterCallback(compatCb)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun tryCapturePassiveWeather(
        sbn: StatusBarNotification,
        notification: Notification?,
        extras: Bundle
    ): Boolean {
        if (notification == null) return false
        val pkg = sbn.packageName ?: return false
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val sub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
        val snap = coordinator.weatherProvider.parseWeatherNotification(
            pkg = pkg,
            channelId = notification.channelId,
            title = title,
            text = text,
            subText = sub
        ) ?: return false
        coordinator.updateWeatherFromNotification(snap)
        return true
    }

    private fun sessionKeyFor(token: MediaSession.Token): String =
        token.hashCode().toString()

    private fun evaluateBestMediaController() {
        val allSessions: List<TrackedMediaSession> = synchronized(trackedSessions) {
            trackedSessions.values.toList()
        }

        val scored = allSessions
            .mapNotNull { session ->
                val score = scoreMediaController(session.framework)
                if (score > 0L) session to score else null
            }
            .sortedByDescending { it.second }

        val manualSession = manualSelectedToken?.let { manual ->
            scored.firstOrNull { it.first.framework.sessionToken == manual }?.first
        }
        if (manualSession == null) {
            manualSelectedToken = null
        }

        val best = manualSession ?: scored.firstOrNull()?.first
        selectedSession = best

        val summaries = scored.map { (sess, _) ->
            val ctrl = sess.framework
            val meta = ctrl.metadata
            val st = ctrl.playbackState?.state
            val isPlay = st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.takeIf { it.isNotBlank() }
                ?: resolveFriendlyMediaAppLabel(ctrl.packageName)
            MediaSessionSummary(
                id = sessionKeyFor(ctrl.sessionToken),
                packageName = ctrl.packageName,
                appName = resolveFriendlyMediaAppLabel(ctrl.packageName),
                title = title,
                isPlaying = isPlay,
                isSelected = best?.framework?.sessionToken == ctrl.sessionToken
            )
        }
        coordinator.updateAvailableMediaSessions(summaries)

        if (best == null) {
            coordinator.removeItem("media_active")
        } else {
            pushMediaState(best)
        }
    }

    private fun scoreMediaController(controller: MediaController): Long {
        val stateCode = controller.playbackState?.state ?: PlaybackState.STATE_NONE
        if (stateCode == PlaybackState.STATE_STOPPED ||
            stateCode == PlaybackState.STATE_NONE ||
            stateCode == PlaybackState.STATE_ERROR
        ) {
            return 0L
        }

        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.takeIf { it.isNotBlank() }

        val isLocal = controller.playbackInfo?.playbackType != MediaController.PlaybackInfo.PLAYBACK_TYPE_REMOTE
        val isGmsCast = controller.packageName == "com.google.android.gms"
        val isActivePlay = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_BUFFERING ||
            stateCode == PlaybackState.STATE_CONNECTING

        if (isGmsCast && !isLocal) {
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            if (artist.isNullOrBlank()) return 0L
        }

        if (title.isNullOrBlank()) return 0L

        var score = 0L
        if (isLocal) score += 10_000_000L
        if (!isGmsCast) score += 2_000_000L
        if (isActivePlay) score += 5_000_000L
        if (stateCode == PlaybackState.STATE_PAUSED) score += 1_000_000L

        val updated = controller.playbackState?.lastPositionUpdateTime ?: 0L
        score += (updated / 1000L).coerceIn(0L, 999_999L)
        return score
    }

    private fun resolveShuffleState(session: TrackedMediaSession): Boolean {
        val opt = optimisticShuffle
        if (opt != null && opt.first == session.framework.sessionToken &&
            (SystemClock.elapsedRealtime() - opt.third) < 1400L
        ) {
            return opt.second
        }

        // 1. Check MediaControllerCompat real shuffle mode first
        val compatMode = try {
            session.compat?.shuffleMode ?: PlaybackStateCompat.SHUFFLE_MODE_INVALID
        } catch (_: Exception) {
            PlaybackStateCompat.SHUFFLE_MODE_INVALID
        }
        if (compatMode == PlaybackStateCompat.SHUFFLE_MODE_ALL ||
            compatMode == PlaybackStateCompat.SHUFFLE_MODE_GROUP
        ) {
            return true
        }

        // 2. Fallback: inspect PlaybackState.CustomAction (Spotify exposes TURN_SHUFFLE_OFF when active!)
        val actions = session.framework.playbackState?.customActions.orEmpty()
        for (ca in actions) {
            val key = "${ca.action} ${ca.name}".lowercase()
            if (key.contains("shuffle")) {
                if (key.contains("off") || key.contains("disable") || key.contains("unshuffle") || key.contains("smart")) {
                    return true
                }
                if (key.contains("on") || key.contains("enable")) {
                    return false
                }
            }
        }
        return false
    }

    private fun resolveLoopMode(session: TrackedMediaSession): LoopMode {
        val opt = optimisticLoop
        if (opt != null && opt.first == session.framework.sessionToken &&
            (SystemClock.elapsedRealtime() - opt.third) < 1400L
        ) {
            return opt.second
        }

        val compatMode = try {
            session.compat?.repeatMode ?: PlaybackStateCompat.REPEAT_MODE_INVALID
        } catch (_: Exception) {
            PlaybackStateCompat.REPEAT_MODE_INVALID
        }
        when (compatMode) {
            PlaybackStateCompat.REPEAT_MODE_ONE -> return LoopMode.ONE
            PlaybackStateCompat.REPEAT_MODE_ALL,
            PlaybackStateCompat.REPEAT_MODE_GROUP -> return LoopMode.ALL
            PlaybackStateCompat.REPEAT_MODE_NONE -> {
                // Still double-check custom actions for Spotify-style players that keep compat at NONE
            }
        }

        val actions = session.framework.playbackState?.customActions.orEmpty()
        for (ca in actions) {
            val key = "${ca.action} ${ca.name}".lowercase()
            if (key.contains("repeat") || key.contains("loop")) {
                when {
                    // Spotify-style imperative labels ("Stop repeating" = currently ONE, "Start repeating one" = currently ALL, "Start repeating all" = currently OFF)
                    key.contains("stop repeating") || key.contains("repeat_off") || key.contains("turn_repeat_off") || key.contains("disable_repeat") ->
                        return LoopMode.ONE
                    key.contains("start repeating one") || key.contains("repeat_one") || key.contains("turn_repeat_one") ->
                        return if (key.contains("start repeating") || key.contains("turn_repeat")) LoopMode.ALL else LoopMode.ONE
                    key.contains("start repeating all") || key.contains("repeat off") ->
                        return LoopMode.OFF
                    key.contains("repeat all") ->
                        return LoopMode.ALL
                }
            }
        }
        return LoopMode.OFF
    }

    private fun findShuffleCustomAction(playback: PlaybackState?): PlaybackState.CustomAction? {
        return playback?.customActions?.firstOrNull { ca ->
            val k = "${ca.action} ${ca.name}".lowercase()
            k.contains("shuffle")
        }
    }

    private fun findRepeatCustomAction(playback: PlaybackState?, desired: LoopMode): PlaybackState.CustomAction? {
        val actions = playback?.customActions.orEmpty().filter { ca ->
            val k = "${ca.action} ${ca.name}".lowercase()
            k.contains("repeat") || k.contains("loop")
        }
        if (actions.isEmpty()) return null
        val exact = actions.firstOrNull { ca ->
            val k = "${ca.action} ${ca.name}".lowercase()
            when (desired) {
                LoopMode.ONE -> k.contains("one") || k.contains("single")
                LoopMode.ALL -> k.contains("all") || k.contains("queue") || k.contains("context")
                LoopMode.OFF -> k.contains("off") || k.contains("none")
            }
        }
        return exact ?: actions.firstOrNull()
    }

    private fun findLikeCustomAction(playback: PlaybackState?): PlaybackState.CustomAction? {
        return playback?.customActions?.firstOrNull { ca ->
            val k = "${ca.action} ${ca.name}".lowercase()
            (k.contains("collection") || k.contains("favorite") || k.contains("favourite") ||
                k.contains("heart") || k.contains("thumbs_up") || k.contains("thumb_up") ||
                k.contains("like") || k.contains("love")) &&
                !k.contains("dislike") && !k.contains("thumb_down") && !k.contains("thumbs_down")
        }
    }

    private fun resolveLikedState(session: TrackedMediaSession): Boolean {
        val opt = optimisticLike
        if (opt != null && opt.first == session.framework.sessionToken &&
            (SystemClock.elapsedRealtime() - opt.third) < 1600L
        ) {
            return opt.second
        }
        val ca = findLikeCustomAction(session.framework.playbackState)
        if (ca != null) {
            val k = "${ca.action} ${ca.name}".lowercase()
            if (k.contains("remove") || k.contains("unlike") || k.contains("unfavorite") ||
                k.contains("unlove") || k.contains("saved") || k.contains("liked")
            ) {
                return true
            }
            if (k.contains("add") || k.contains("save") || k.contains("like") || k.contains("thumb_up")) {
                return false
            }
        }
        val rating = try {
            session.framework.metadata?.getRating(MediaMetadata.METADATA_KEY_USER_RATING)
        } catch (_: Exception) {
            null
        }
        return rating != null && (rating.hasHeart() || rating.isThumbUp)
    }

    private fun pushMediaState(session: TrackedMediaSession) {
        val controller = session.framework
        val playback = controller.playbackState
        val stateCode = playback?.state ?: PlaybackState.STATE_NONE
        if (stateCode == PlaybackState.STATE_STOPPED || stateCode == PlaybackState.STATE_NONE) {
            coordinator.removeItem("media_active")
            return
        }

        val meta = controller.metadata ?: return
        val title = meta.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.takeIf { it.isNotBlank() }
            ?: return
        val artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val duration = meta.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(0L)
        val rawCandidate: Bitmap? = (meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON))
            ?.let { scaleDownBitmap(it, 144) }
        val rawArt: Bitmap? = rawCandidate?.takeUnless { isBlankOrPlaceholderArt(it) }

        val artHash = rawArt?.let { it.width * 31 + it.height + title.hashCode() } ?: title.hashCode()
        if (artHash != cachedArtHash) {
            cachedArtHash = artHash
            // Reset immediately to clean Pastel Blue so previous album's colors never bleed
            cachedAccentColor = PASTEL_BLUE_DEFAULT
            cachedAmbientPrimary = AMBIENT_BLUE_PRIMARY
            cachedAmbientSecondary = AMBIENT_BLUE_SECONDARY

            if (rawArt != null) {
                Palette.from(rawArt).generate { palette ->
                    val (pastelAccent, ambientMain, ambientDark) = extractPastelAlbumColors(palette)
                    cachedAccentColor = pastelAccent
                    cachedAmbientPrimary = ambientMain
                    cachedAmbientSecondary = ambientDark
                    if (selectedSession?.framework?.sessionToken == controller.sessionToken) {
                        emitMediaItem(
                            session, title, artist, duration, rawArt, controller.playbackState,
                            pastelAccent, ambientMain, ambientDark
                        )
                    }
                }
            }
        }

        emitMediaItem(
            session, title, artist, duration, rawArt, playback,
            cachedAccentColor, cachedAmbientPrimary, cachedAmbientSecondary
        )
    }

    /**
     * Derives a harmonious Pastel Accent + Ambient Glow triplet from album art.
     * Eliminates muddy dark-brown accents and defaults cleanly to Pastel Blue (#8FD3FE)
     * whenever the artwork is missing, grayscale, or indeterminate.
     */
    private fun extractPastelAlbumColors(palette: Palette?): Triple<Int, Int, Int> {
        if (palette == null) {
            return Triple(PASTEL_BLUE_DEFAULT, AMBIENT_BLUE_PRIMARY, AMBIENT_BLUE_SECONDARY)
        }

        val candidates = listOfNotNull(
            palette.lightVibrantSwatch?.rgb,
            palette.vibrantSwatch?.rgb,
            palette.lightMutedSwatch?.rgb,
            palette.mutedSwatch?.rgb,
            palette.dominantSwatch?.rgb
        )

        val hsv = FloatArray(3)
        var chosenHue: Float? = null
        var chosenSat = 0f

        for (rgb in candidates) {
            AndroidColor.colorToHSV(rgb, hsv)
            val sat = hsv[1]
            val value = hsv[2]
            // Reject near-grayscale / muddy near-black swatches so we fall back to Pastel Blue cleanly
            if (sat >= 0.14f && value >= 0.16f) {
                chosenHue = hsv[0]
                chosenSat = sat
                break
            }
        }

        val hue = chosenHue ?: return Triple(PASTEL_BLUE_DEFAULT, AMBIENT_BLUE_PRIMARY, AMBIENT_BLUE_SECONDARY)

        // Convert chosen album hue into a clean, airy Pastel tone (never dark muddy brown!)
        val isWarmBrownZone = hue in 14f..44f
        val pastelSat = if (isWarmBrownZone) {
            chosenSat.coerceIn(0.28f, 0.38f)
        } else {
            chosenSat.coerceIn(0.30f, 0.48f)
        }
        val pastelVal = if (isWarmBrownZone) 0.96f else 0.94f
        val pastelAccent = AndroidColor.HSVToColor(floatArrayOf(hue, pastelSat, pastelVal))

        // Harmonious Ambient Glow sharing the exact same album hue
        val ambPrimary = AndroidColor.HSVToColor(
            floatArrayOf(hue, chosenSat.coerceIn(0.28f, 0.50f), 0.42f)
        )
        val ambSecondary = AndroidColor.HSVToColor(
            floatArrayOf(hue, chosenSat.coerceIn(0.24f, 0.44f), 0.22f)
        )
        return Triple(pastelAccent, ambPrimary, ambSecondary)
    }

    private fun emitMediaItem(
        session: TrackedMediaSession,
        title: String,
        artist: String,
        duration: Long,
        art: Bitmap?,
        playback: PlaybackState?,
        accentColor: Int,
        ambientPrimary: Int,
        ambientSecondary: Int
    ) {
        val controller = session.framework
        val st = playback?.state
        val isPlaying = st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        val sourceAppLabel = resolveFriendlyMediaAppLabel(controller.packageName)
        val appIcon = getOrLoadAppMeta(controller.packageName).icon
        val shuffleEnabled = resolveShuffleState(session)
        val loopMode = resolveLoopMode(session)
        val hasLikeAction = findLikeCustomAction(playback) != null ||
            (controller.metadata?.getRating(MediaMetadata.METADATA_KEY_USER_RATING) != null)
        val isLiked = if (hasLikeAction) resolveLikedState(session) else false
        val speed = playback?.playbackSpeed?.takeIf { it > 0.1f } ?: 1f
        val (queueTitle, queueTracks) = extractQueueTracks(controller, playback)

        coordinator.upsertPersistentItem(
            MediaIslandItem(
                id = "media_active",
                sourcePackage = controller.packageName,
                appName = sourceAppLabel,
                ambientGlowColor = ambientPrimary,
                ambientSecondaryColor = ambientSecondary,
                title = title,
                artist = artist,
                isPlaying = isPlaying,
                albumArt = art,
                appIcon = appIcon,
                accentColor = accentColor,
                durationMs = duration,
                positionMs = (playback?.position ?: 0L).coerceAtLeast(0L),
                playbackSpeed = speed,
                lastPositionUpdateMs = System.currentTimeMillis(),
                shuffleEnabled = shuffleEnabled,
                loopMode = loopMode,
                hasLikeAction = hasLikeAction,
                isLiked = isLiked,
                queueTitle = queueTitle,
                queueTracks = queueTracks,
                isDemo = false
            )
        )
    }

    private fun extractQueueTracks(
        controller: MediaController,
        playback: PlaybackState?
    ): Pair<String, List<MediaQueueTrack>> {
        val rawQueue = try {
            controller.queue.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (rawQueue.isEmpty()) return "" to emptyList()

        val activeId = playback?.activeQueueItemId ?: MediaSession.QueueItem.UNKNOWN_ID.toLong()
        val activeIdx = rawQueue.indexOfFirst { it.queueId == activeId }
        val startIdx = if (activeIdx >= 0) (activeIdx - 1).coerceAtLeast(0) else 0
        val slice = rawQueue.drop(startIdx).take(20)

        val tracks = slice.mapNotNull { qi ->
            val desc = qi.description
            val qTitle = desc.title?.toString()?.trim().orEmpty()
            if (qTitle.isBlank()) return@mapNotNull null
            val qArtist = desc.subtitle?.toString()?.trim().orEmpty()
            MediaQueueTrack(
                queueId = qi.queueId,
                title = qTitle,
                artist = qArtist,
                isCurrent = activeIdx >= 0 && qi.queueId == activeId
            )
        }
        val qTitle = try {
            controller.queueTitle?.toString()?.trim().orEmpty()
        } catch (_: Exception) {
            ""
        }
        return qTitle to tracks
    }

    /**
     * Detects blank, transparent, or near-uniform dark/grey placeholder bitmaps
     * (commonly emitted by Spotify local files or tracks with missing cover art)
     * so the Island cleanly falls back to the source music app icon.
     */
    private fun isBlankOrPlaceholderArt(bmp: Bitmap): Boolean {
        val w = bmp.width
        val h = bmp.height
        if (w < 8 || h < 8) return true
        var minR = 255; var maxR = 0
        var minG = 255; var maxG = 0
        var minB = 255; var maxB = 0
        var opaqueCount = 0
        var colorfulCount = 0
        val steps = 5
        for (ix in 0 until steps) {
            val x = ((w - 1) * (ix + 1)) / (steps + 1)
            for (iy in 0 until steps) {
                val y = ((h - 1) * (iy + 1)) / (steps + 1)
                val px = bmp.getPixel(x, y)
                val a = AndroidColor.alpha(px)
                if (a < 32) continue
                opaqueCount++
                val r = AndroidColor.red(px)
                val g = AndroidColor.green(px)
                val b = AndroidColor.blue(px)
                if (r < minR) minR = r; if (r > maxR) maxR = r
                if (g < minG) minG = g; if (g > maxG) maxG = g
                if (b < minB) minB = b; if (b > maxB) maxB = b
                val chroma = maxOf(r, g, b) - minOf(r, g, b)
                if (chroma > 14) colorfulCount++
            }
        }
        if (opaqueCount == 0) return true
        val spread = maxOf(maxR - minR, maxG - minG, maxB - minB)
        return spread < 10 && colorfulCount == 0
    }

    private fun resolveFriendlyMediaAppLabel(pkg: String): String {
        val lower = pkg.lowercase()
        return when {
            lower.contains("spotify") -> "SPOTIFY"
            lower.contains("youtube.music") -> "YT MUSIC"
            lower.contains("youtube") -> "YOUTUBE"
            lower.contains("zing.mp3") -> "ZING MP3"
            lower.contains("nhaccuatui") -> "NCT"
            lower.contains("soundcloud") -> "SOUNDCLOUD"
            lower.contains("apple.android.music") -> "APPLE MUSIC"
            lower.contains("tiktok") || lower.contains("trill") -> "TIKTOK"
            else -> resolveAppName(pkg).uppercase().take(12)
        }
    }

    // --- Live Activities / Calls / Smart Notifications ---

    private fun tryHandleLiveActivity(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle
    ): Boolean {
        val pkg = sbn.packageName
        val key = sbn.key
        val prefs = coordinator.uiState.value.preferences

        // 4.0. Vietnam Daily-Life Live Activities (Grab, Xanh SM, Be, ShopeeFood, Shopee) — v4.6.0
        if (prefs.vnLiveActivitiesEnabled && VnLiveActivityParser.isSupportedPackage(pkg)) {
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            val parsed = VnLiveActivityParser.parseNotification(pkg, title, text, sbn.isOngoing)
            if (parsed != null) {
                val itemId = "live_vn_$pkg"
                activeLiveKeys[key] = itemId
                NotificationActionStore.put(
                    key,
                    NotificationActionStore.StoredNotificationActions(
                        contentIntent = notification.contentIntent,
                        actions = notification.actions.orEmpty().toList(),
                        replyAction = null,
                        replyRemoteInput = null,
                        markReadAction = null,
                        answerAction = null,
                        declineAction = null
                    )
                )
                coordinator.upsertPersistentItem(
                    VnLiveActivityIslandItem(
                        id = itemId,
                        accentColor = parsed.accentColor,
                        sourcePackage = pkg,
                        notificationKey = key,
                        serviceKind = parsed.serviceKind,
                        providerName = parsed.providerName,
                        badgeText = parsed.badgeText,
                        headline = parsed.headline,
                        subline = parsed.subline,
                        plateNumber = parsed.plateNumber,
                        etaText = parsed.etaText
                    )
                )
                return true
            }
        }

        if (pkg == "com.google.android.apps.maps" && (sbn.isOngoing || notification.category == Notification.CATEGORY_NAVIGATION)) {
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
            if (title.isBlank() && text.isBlank()) return false

            val combined = "$title $text $subText".lowercase()
            val direction = when {
                combined.contains("quay đầu") || combined.contains("u-turn") -> NavDirection.UTURN
                combined.contains("trái") || combined.contains("left") -> NavDirection.LEFT
                combined.contains("phải") || combined.contains("right") -> NavDirection.RIGHT
                combined.contains("đích") || combined.contains("arrived") || combined.contains("destination") -> NavDirection.ARRIVE
                else -> NavDirection.STRAIGHT
            }

            val itemId = "live_maps_$key"
            activeLiveKeys[key] = itemId
            NotificationActionStore.put(
                key,
                NotificationActionStore.StoredNotificationActions(
                    contentIntent = notification.contentIntent,
                    actions = notification.actions.orEmpty().toList(),
                    replyAction = null,
                    replyRemoteInput = null,
                    markReadAction = null,
                    answerAction = null,
                    declineAction = null
                )
            )
            coordinator.upsertPersistentItem(
                NavigationIslandItem(
                    id = itemId,
                    sourcePackage = pkg,
                    notificationKey = key,
                    instruction = title.ifBlank { text },
                    distanceText = text.ifBlank { coordinator.currentStrings().navigating },
                    etaText = subText.ifBlank { "Maps" },
                    direction = direction,
                    isDemo = false
                )
            )
            return true
        }

        val progressMax = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val progressVal = extras.getInt(Notification.EXTRA_PROGRESS, -1)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        if ((progressMax > 0 && progressVal in 0..progressMax) ||
            (notification.category == Notification.CATEGORY_PROGRESS && sbn.isOngoing)
        ) {
            if (progressMax > 0 && progressVal >= progressMax) {
                activeLiveKeys.remove(key)?.let { coordinator.removeItem(it) }
                return false
            }
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
                ?.takeIf { it.isNotBlank() } ?: "Transferring..."
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            val combinedLower = "$title $text".lowercase()
            val isUploading = combinedLower.contains("sending") ||
                combinedLower.contains("upload") ||
                combinedLower.contains("gửi") ||
                combinedLower.contains("tải lên")

            val itemId = "live_dl_$key"
            activeLiveKeys[key] = itemId
            NotificationActionStore.put(
                key,
                NotificationActionStore.StoredNotificationActions(
                    contentIntent = notification.contentIntent,
                    actions = emptyList(),
                    replyAction = null,
                    replyRemoteInput = null,
                    markReadAction = null,
                    answerAction = null,
                    declineAction = null
                )
            )
            coordinator.upsertPersistentItem(
                DownloadProgressIslandItem(
                    id = itemId,
                    accentColor = if (isUploading) 0xFF9EEAC2.toInt() else PASTEL_BLUE_DEFAULT,
                    sourcePackage = pkg,
                    notificationKey = key,
                    appName = resolveAppName(pkg),
                    title = title,
                    progress = progressVal.coerceAtLeast(0),
                    max = progressMax.coerceAtLeast(100),
                    indeterminate = indeterminate,
                    isUploading = isUploading,
                    isDemo = false
                )
            )
            return true
        }

        val usesChronometer = extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)
        if (shouldTreatClockNotificationAsLiveTimer(pkg, notification.category, sbn.isOngoing, usesChronometer)) {
            val isRecorder = pkg.contains("recorder", true)
            val isCountdown = extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false)
            val kind = when {
                isRecorder -> TimerKind.RECORDER
                isCountdown -> TimerKind.COUNTDOWN
                else -> TimerKind.STOPWATCH
            }
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
                ?.takeIf { it.isNotBlank() } ?: resolveAppName(pkg)
            val now = System.currentTimeMillis()
            val whenMs = notification.`when`.takeIf { it > 0L } ?: now
            val delta = if (isCountdown) (whenMs - now).coerceAtLeast(0L) else (now - whenMs).coerceAtLeast(0L)

            val itemId = "live_sys_timer_$key"
            activeLiveKeys[key] = itemId
            NotificationActionStore.put(
                key,
                NotificationActionStore.StoredNotificationActions(
                    contentIntent = notification.contentIntent,
                    actions = notification.actions.orEmpty().toList(),
                    replyAction = null,
                    replyRemoteInput = null,
                    markReadAction = null,
                    answerAction = null,
                    declineAction = null
                )
            )
            coordinator.upsertPersistentItem(
                TimerIslandItem(
                    id = itemId,
                    accentColor = if (isRecorder) 0xFFFF6B6B.toInt() else 0xFFFFCA80.toInt(),
                    sourcePackage = pkg,
                    kind = kind,
                    label = title,
                    totalDurationMs = delta,
                    remainingOrElapsedMs = delta,
                    isRunning = true,
                    isInternal = false,
                    notificationKey = key
                )
            )
            return true
        }

        return false
    }

    private fun isCallNotification(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle
    ): Boolean {
        if (notification.category == Notification.CATEGORY_CALL) return true
        val template = extras.getString(Notification.EXTRA_TEMPLATE) ?: ""
        if (template.contains("CallStyle", ignoreCase = true)) return true

        val pkg = sbn.packageName
        if (sbn.isOngoing && (
                pkg == "com.google.android.apps.tachyon" ||
                    pkg == "com.google.android.apps.meetings" ||
                    pkg == "us.zoom.videomeetings" ||
                    pkg == "com.microsoft.teams"
                )
        ) {
            return true
        }

        val actions = notification.actions.orEmpty()
        val hasAnswer = actions.any { isAnswerLabel(it.title?.toString().orEmpty()) }
        val hasDecline = actions.any { isDeclineLabel(it.title?.toString().orEmpty()) }
        return hasAnswer && hasDecline
    }

    private fun handleCallNotification(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle
    ) {
        val key = sbn.key
        val pkg = sbn.packageName
        val appName = resolveAppName(pkg)
        val callerName = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() } ?: appName
        val rawStatus = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        val actions = notification.actions.orEmpty().toList()
        val answerAction = actions.firstOrNull { isAnswerLabel(it.title?.toString().orEmpty()) }
        val declineAction = actions.firstOrNull { isDeclineLabel(it.title?.toString().orEmpty()) }
        val muteAction = actions.firstOrNull { isMuteLabel(it.title?.toString().orEmpty()) }

        val statusLower = rawStatus.lowercase()
        val isMeetingPkg = pkg == "com.google.android.apps.tachyon" ||
            pkg == "com.google.android.apps.meetings" ||
            pkg == "us.zoom.videomeetings" ||
            pkg == "com.microsoft.teams"

        val isOngoing = answerAction == null && (
            sbn.isOngoing ||
                declineAction != null ||
                isMeetingPkg ||
                statusLower.contains("return") ||
                statusLower.contains("ongoing") ||
                statusLower.contains("in call") ||
                statusLower.contains("meeting") ||
                statusLower.contains("đang")
            )

        val statusText = rawStatus.takeIf { it.isNotBlank() }
            ?: if (isOngoing) coordinator.currentStrings().tapToReturnCall else coordinator.currentStrings().incomingCall

        val isMuted = muteAction?.title?.toString()?.lowercase()?.let {
            it.contains("unmute") || it.contains("bật mic") || it.contains("bật tiếng")
        } == true

        NotificationActionStore.put(
            key,
            NotificationActionStore.StoredNotificationActions(
                contentIntent = notification.contentIntent,
                actions = actions,
                replyAction = null,
                replyRemoteInput = null,
                markReadAction = null,
                answerAction = answerAction,
                declineAction = declineAction,
                muteAction = muteAction
            )
        )

        activeCallKeys.add(key)
        val avatar = extractAvatarBitmap(notification, extras) ?: extractAppIconBitmap(pkg)
        coordinator.upsertPersistentItem(
            CallIslandItem(
                id = "call_$key",
                sourcePackage = pkg,
                notificationKey = key,
                appName = appName,
                callerName = callerName,
                statusText = statusText,
                avatarIcon = avatar,
                isOngoing = isOngoing,
                hasAnswerAction = answerAction != null,
                hasDeclineAction = declineAction != null,
                hasMuteAction = muteAction != null,
                isMuted = isMuted,
                startTimeMs = notification.`when`.takeIf { it > 0L } ?: System.currentTimeMillis(),
                isDemo = false
            )
        )
    }

    private fun handleMessageOrAlertNotification(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle,
        ranking: Ranking?,
        prefs: IslandPreferences
    ) {
        val pkg = sbn.packageName
        val key = sbn.key
        val appName = resolveAppName(pkg)

        val (senderTitle, messageText) = extractTitleAndMessage(extras, appName)
        if (senderTitle.isBlank() && messageText.isBlank()) return

        val signature = (senderTitle + "|" + messageText).hashCode()
        val now = System.currentTimeMillis()
        val prev = recentNotifSignatureMs[key]
        if (prev != null && prev.first == signature && (now - prev.second) < 4000L) {
            return
        }
        val burstKey = "$pkg|$senderTitle"
        val lastBurst = recentPkgBurstMs[burstKey]
        if (lastBurst != null && (now - lastBurst) < 1800L) {
            return
        }
        recentNotifSignatureMs[key] = signature to now
        recentPkgBurstMs[burstKey] = now

        val rawActions = notification.actions.orEmpty().toList()
        var replyAction: Notification.Action? = null
        var replyRemoteInput: RemoteInput? = null
        var markReadAction: Notification.Action? = null

        val summaries = rawActions.mapIndexed { idx, action ->
            val label = action.title?.toString().orEmpty()
            val remoteInput = action.remoteInputs?.firstOrNull()
            val isReply = remoteInput != null
            val isMarkRead = !isReply && isMarkReadLabel(label)
            if (isReply && replyAction == null) {
                replyAction = action
                replyRemoteInput = remoteInput
            }
            if (isMarkRead && markReadAction == null) {
                markReadAction = action
            }
            NotificationActionSummary(
                index = idx,
                title = label,
                isReply = isReply,
                isMarkRead = isMarkRead
            )
        }

        NotificationActionStore.put(
            key,
            NotificationActionStore.StoredNotificationActions(
                contentIntent = notification.contentIntent,
                actions = rawActions,
                replyAction = replyAction,
                replyRemoteInput = replyRemoteInput,
                markReadAction = markReadAction,
                answerAction = null,
                declineAction = null
            )
        )

        val cachedMeta = getOrLoadAppMeta(pkg)
        val appIcon = cachedMeta.icon
        val avatarIcon = extractAvatarBitmap(notification, extras)
        val accentColor = if (notification.color != 0) notification.color else cachedMeta.accentColor
        val forceMask = shouldForceMaskSensitive(pkg, notification, extras, ranking, prefs)

        // Smart OTP 1-Tap Copy (Opt-in, skips App-Locked apps and respects lockscreen privacy)
        val isLockedAndMasked = coordinator.uiState.value.isLocked && prefs.maskSensitiveOnLockscreen
        if (prefs.smartOtpCopyEnabled && !forceMask && !isLockedAndMasked) {
            val parsedOtp = OtpNotificationParser.extractOtp(senderTitle, messageText, appName)
            if (parsedOtp != null) {
                coordinator.postTransientAlert(
                    OtpIslandItem(
                        sourcePackage = pkg,
                        notificationKey = key,
                        senderLabel = parsedOtp.senderLabel,
                        otpCode = parsedOtp.code
                    ),
                    durationMs = 28_000L
                )
                return
            }
        }

        val item = NotificationIslandItem(
            id = "notif_$key",
            accentColor = accentColor,
            sourcePackage = pkg,
            notificationKey = key,
            appName = appName,
            senderTitle = senderTitle.ifBlank { appName },
            messageText = messageText.ifBlank { senderTitle },
            appIcon = appIcon,
            avatarIcon = avatarIcon,
            isSensitive = forceMask || notification.visibility != Notification.VISIBILITY_PUBLIC,
            forceMaskAlways = forceMask,
            canDirectReply = !forceMask && replyAction != null && replyRemoteInput != null,
            actions = summaries,
            isDemo = false
        )

        coordinator.postTransientAlert(item, durationMs = 4600L)
    }

    private fun extractTitleAndMessage(extras: Bundle, fallbackAppName: String): Pair<String, String> {
        val title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()

        val messages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.filterIsInstance<Bundle>()?.toTypedArray()
        }
        val lastMsgBundle = messages?.lastOrNull()
        val msgTextFromStyle = lastMsgBundle?.getCharSequence("text")?.toString()?.trim()
        val senderFromStyle = lastMsgBundle?.getCharSequence("sender")?.toString()?.trim()

        val body = msgTextFromStyle?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        val resolvedTitle = when {
            !senderFromStyle.isNullOrBlank() && title.isNotBlank() && !title.equals(senderFromStyle, true) ->
                "$title • $senderFromStyle"
            title.isNotBlank() -> title
            !senderFromStyle.isNullOrBlank() -> senderFromStyle
            else -> fallbackAppName
        }

        return resolvedTitle to body
    }

    private fun getOrLoadAppMeta(pkg: String): CachedAppMeta {
        appMetaCache.get(pkg)?.let { return it }
        val name = resolveAppName(pkg)
        val icon = extractAppIconBitmap(pkg)
        val accent = if (icon != null) {
            try {
                val p = Palette.from(icon).generate()
                p.getVibrantColor(0).takeIf { it != 0 }
                    ?: p.getDominantColor(PASTEL_BLUE_DEFAULT)
            } catch (_: Exception) {
                PASTEL_BLUE_DEFAULT
            }
        } else {
            PASTEL_BLUE_DEFAULT
        }
        return CachedAppMeta(name, icon, accent).also { appMetaCache.put(pkg, it) }
    }

    private fun scaleDownBitmap(src: Bitmap, maxEdgePx: Int): Bitmap {
        val maxDim = maxOf(src.width, src.height)
        if (maxDim <= maxEdgePx) return src
        val ratio = maxEdgePx.toFloat() / maxDim.toFloat()
        val w = (src.width * ratio).toInt().coerceAtLeast(1)
        val h = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }

    private fun resolveAppName(pkg: String): String {
        return try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            pkg.substringAfterLast('.')
        }
    }

    private fun extractAppIconBitmap(pkg: String): Bitmap? {
        return try {
            val drawable = packageManager.getApplicationIcon(pkg)
            drawableToBitmap(drawable, 56)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractAvatarBitmap(notification: Notification, extras: Bundle): Bitmap? {
        return try {
            val largeIcon: Icon? = notification.getLargeIcon()
            if (largeIcon != null) {
                val drawable = largeIcon.loadDrawable(this)
                if (drawable != null) return drawableToBitmap(drawable, 72)
            }
            @Suppress("DEPRECATION")
            extras.getParcelable<Bitmap>(Notification.EXTRA_LARGE_ICON)?.let { scaleDownBitmap(it, 72) }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    private fun isMarkReadLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("đã đọc") || l.contains("mark as read") || l.contains("mark read") || l == "read"
    }

    private fun isAnswerLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("trả lời") || l.contains("nghe") || l.contains("chấp nhận") ||
            l.contains("answer") || l.contains("accept")
    }

    private fun isDeclineLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("từ chối") || l.contains("kết thúc") || l.contains("gác máy") ||
            l.contains("rời khỏi") || l.contains("cúp máy") || l.contains("thoát") ||
            l.contains("decline") || l.contains("reject") || l.contains("hang up") ||
            l.contains("hangup") || l.contains("end call") || l.contains("leave") ||
            l.contains("disconnect") || l == "end"
    }

    private fun isMuteLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("mute") || l.contains("tắt tiếng") || l.contains("bật tiếng") ||
            l.contains("tắt mic") || l.contains("bật mic")
    }

    private fun tryHandleNativeSystemAlarm(
        sbn: StatusBarNotification,
        notification: Notification,
        extras: Bundle
    ): Boolean {
        val pkg = sbn.packageName ?: return false
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val actions = notification.actions.orEmpty().toList()
        val actionTitles = actions.map { it.title?.toString().orEmpty() }
        val nowTime = LocalTime.now()
        val nowFormatted = IslandAlarmScheduler.formatAlarmClock(nowTime.hour, nowTime.minute)

        val parsed = NativeAlarmParser.parseRingingNotification(
            pkg = pkg,
            category = notification.category,
            hasFullScreenIntent = notification.fullScreenIntent != null,
            isOngoing = sbn.isOngoing,
            title = title,
            text = text,
            actionTitles = actionTitles,
            fallbackLabel = coordinator.currentStrings().alarmDefaultLabel,
            fallbackNowText = nowFormatted
        ) ?: return false

        val dismissAction = parsed.dismissActionIndex?.let { actions.getOrNull(it) }
        val snoozeAction = parsed.snoozeActionIndex?.let { actions.getOrNull(it) }
        val key = sbn.key
        activeNativeAlarmKeys.add(key)

        NotificationActionStore.put(
            key,
            NotificationActionStore.StoredNotificationActions(
                contentIntent = notification.contentIntent,
                actions = actions,
                replyAction = null,
                replyRemoteInput = null,
                markReadAction = null,
                answerAction = null,
                declineAction = null,
                muteAction = null,
                alarmDismissAction = dismissAction,
                alarmSnoozeAction = snoozeAction
            )
        )
        coordinator.onNativeSystemAlarmRinging(
            notificationKey = key,
            sourcePackage = pkg,
            label = parsed.label,
            timeText = parsed.timeText
        )
        return true
    }

    private fun cleanupAll() {
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {
        }
        synchronized(trackedSessions) {
            trackedSessions.values.forEach { unregisterSessionQuietly(it) }
            trackedSessions.clear()
        }
        selectedSession = null
        NotificationActionStore.clear()
        activeCallKeys.forEach { coordinator.removeItem("call_$it") }
        activeCallKeys.clear()
        activeNativeAlarmKeys.forEach { coordinator.onNativeSystemAlarmRemoved(it) }
        activeNativeAlarmKeys.clear()
        activeLiveKeys.values.forEach { coordinator.removeItem(it) }
        activeLiveKeys.clear()
        coordinator.mediaTransportHandler = null
        coordinator.notificationActionHandler = null
        coordinator.removeItem("media_active")
    }
}
