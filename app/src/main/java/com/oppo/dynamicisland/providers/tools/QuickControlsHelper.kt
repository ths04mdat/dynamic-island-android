package com.oppo.dynamicisland.providers.tools

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import kotlin.math.roundToInt

/**
 * Hardware Volume (4-Tier ColorOS-safe Background Volume Engine), Screen Brightness & Calculator
 * launcher for Dynamic Island Quick Controls & Media Panel.
 */
class QuickControlsHelper(private val context: Context) {

    /**
     * Bound by IslandNotificationService: routes volume via active local MediaController.setVolumeTo()
     * so ColorOS 15 OplusAtlasService accepts volume changes from background overlays cleanly.
     */
    @Volatile
    var mediaSessionVolumeSetter: ((targetLevel: Int) -> Boolean)? = null

    /**
     * Optional live service context (NotificationListenerService / Overlay host) for AudioManager calls.
     */
    @Volatile
    var serviceAudioContextProvider: (() -> Context?)? = null

    private val audioManager: AudioManager?
        get() {
            val svcAm = try {
                serviceAudioContextProvider?.invoke()?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            } catch (_: Exception) {
                null
            }
            return svcAm ?: (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)
        }

    fun buildCalculatorIntent(): Intent {
        val pm = context.packageManager
        val knownPackages = listOf(
            "com.coloros.calculator",
            "com.oneplus.calculator",
            "com.google.android.calculator",
            "com.android.calculator2"
        )
        for (pkg in knownPackages) {
            pm.getLaunchIntentForPackage(pkg)?.let { return it }
        }
        return Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
    }

    @Volatile
    private var cachedMaxBrightnessScale: Int? = null

    private fun resolveMaxBrightnessScale(currentRaw: Int): Int {
        val base = cachedMaxBrightnessScale ?: run {
            val sysMax = try {
                val res = Resources.getSystem()
                val id = res.getIdentifier("config_screenBrightnessSettingMaximum", "integer", "android")
                if (id != 0) res.getInteger(id) else 255
            } catch (_: Exception) {
                255
            }.coerceAtLeast(255)
            cachedMaxBrightnessScale = sysMax
            sysMax
        }
        val resolved = when {
            currentRaw <= base -> base
            currentRaw <= 4095 -> 4095
            currentRaw <= 8191 -> 8191
            currentRaw <= 10000 -> 10000
            else -> currentRaw
        }
        if (resolved > base) {
            cachedMaxBrightnessScale = resolved
        }
        return resolved
    }

    fun getMediaVolumeFraction(): Float {
        val am = audioManager ?: return 0.5f
        if (try { am.isStreamMute(AudioManager.STREAM_MUSIC) } catch (_: Exception) { false }) {
            return 0f
        }
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(fraction: Float): Float {
        val am = audioManager ?: return fraction.coerceIn(0f, 1f)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt().coerceIn(0, max)
        setRawMediaVolume(target)
        return getMediaVolumeFraction()
    }

    fun getRawMediaVolume(): Int {
        val am = audioManager ?: return 0
        return try {
            am.getStreamVolume(AudioManager.STREAM_MUSIC)
        } catch (_: Exception) {
            0
        }
    }

    /**
     * 4-Tier Background-Safe Volume Setter (fixes ColorOS 14/15 OplusAtlasService dropping silent
     * setStreamVolume calls when Dynamic Island MainActivity is not in the foreground):
     *   Tier 1: Active MediaController.setVolumeTo(target, 0) via NotificationListenerService
     *   Tier 2: Direct AudioManager.setStreamVolume(STREAM_MUSIC, target, 0)
     *   Tier 3: adjustStreamVolume key-event path (+ brief transient AudioFocus ONLY when no music is playing)
     *   Tier 4: FLAG_SHOW_UI fallback (explicitly permitted by ColorOS for user-initiated volume changes)
     */
    fun setRawMediaVolume(level: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = level.coerceIn(0, max)

        try {
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val mutedNow = am.isStreamMute(AudioManager.STREAM_MUSIC)

            if (target > 0 && mutedNow) {
                try {
                    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                } catch (_: Exception) {
                }
            }
            if (current == target && (target > 0 || mutedNow || current == 0)) {
                return
            }

            // Tier 1: Active MediaSession controller route (zero UI popup, works while Spotify/YTM plays!)
            if (mediaSessionVolumeSetter?.invoke(target) == true &&
                am.getStreamVolume(AudioManager.STREAM_MUSIC) == target
            ) {
                return
            }

            // Tier 2: Direct silent setStreamVolume
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == target) {
                return
            }

            // Tier 3A: adjustStreamVolume key-step route (often permitted when setStreamVolume is gated)
            if (target == 0) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
                if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0 || am.isStreamMute(AudioManager.STREAM_MUSIC)) {
                    return
                }
            } else {
                var guard = 0
                while (guard < max + 2) {
                    val nowVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                    if (nowVol == target) return
                    val dir = if (target > nowVol) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
                    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, 0)
                    val afterStep = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                    if (afterStep == nowVol) break
                    guard++
                }
                if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == target) {
                    return
                }
            }

            // Tier 3B: When no audio is playing, briefly claim transient audio focus so OplusAtlasService
            // authorizes setStreamVolume silently without ducking or interrupting any media app.
            if (!am.isMusicActive) {
                val focusReq = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setOnAudioFocusChangeListener { }
                    .build()
                try {
                    am.requestAudioFocus(focusReq)
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                } catch (_: Exception) {
                } finally {
                    try {
                        am.abandonAudioFocusRequest(focusReq)
                    } catch (_: Exception) {
                    }
                }
                if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == target) {
                    return
                }
            }

            // Tier 4: User-visible FLAG_SHOW_UI fallback (always honored by Android/ColorOS)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            if (target == 0 && am.getStreamVolume(AudioManager.STREAM_MUSIC) > 0) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
            }
        } catch (_: Exception) {
        }
    }

    fun canWriteBrightness(): Boolean {
        return Settings.System.canWrite(context)
    }

    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (_: Exception) {
            false
        }
    }

    fun setAutoBrightnessEnabled(enabled: Boolean): Boolean {
        if (!canWriteBrightness()) return false
        return try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                if (enabled) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getBrightnessFraction(): Float {
        return try {
            val cur = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            val maxScale = resolveMaxBrightnessScale(cur).toFloat()
            (cur.toFloat() / maxScale).coerceIn(0.01f, 1f)
        } catch (_: Exception) {
            0.5f
        }
    }

    fun setBrightnessFraction(fraction: Float): Boolean {
        if (!canWriteBrightness()) return false
        return try {
            val currentRaw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            val maxScale = resolveMaxBrightnessScale(currentRaw)
            val minRaw = (maxScale * 0.015f).roundToInt().coerceAtLeast(3)
            val target = (fraction.coerceIn(0.01f, 1f) * maxScale).roundToInt().coerceIn(minRaw, maxScale)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, target)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openWriteSettingsPermissionPage(): Intent {
        return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
