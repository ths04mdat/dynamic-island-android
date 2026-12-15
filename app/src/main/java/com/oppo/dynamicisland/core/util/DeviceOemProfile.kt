package com.oppo.dynamicisland.core.util

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import kotlin.math.abs
import kotlin.math.roundToInt

enum class OemFamily {
    OPLUS_COLOROS,
    SAMSUNG_ONEUI,
    XIAOMI_HYPEROS,
    GOOGLE_PIXEL,
    GENERIC_ANDROID
}

/**
 * Multi-OEM device detection & geometry intelligence (v4.3.0).
 * Keeps OPPO / OnePlus / Realme ColorOS 15 optimizations first-class while automatically
 * adapting display names, floating window modes, and off-center camera cutouts for Samsung,
 * Xiaomi, Pixel, and AOSP devices.
 */
object DeviceOemProfile {

    val oemFamily: OemFamily by lazy {
        val mfr = Build.MANUFACTURER.orEmpty().lowercase()
        val brand = Build.BRAND.orEmpty().lowercase()
        when {
            mfr.contains("oppo") || brand.contains("oppo") ||
                mfr.contains("oneplus") || brand.contains("oneplus") ||
                mfr.contains("realme") || brand.contains("realme") -> OemFamily.OPLUS_COLOROS
            mfr.contains("samsung") || brand.contains("samsung") -> OemFamily.SAMSUNG_ONEUI
            mfr.contains("xiaomi") || brand.contains("xiaomi") ||
                brand.contains("redmi") || brand.contains("poco") -> OemFamily.XIAOMI_HYPEROS
            mfr.contains("google") || brand.contains("google") -> OemFamily.GOOGLE_PIXEL
            else -> OemFamily.GENERIC_ANDROID
        }
    }

    val isOplusDevice: Boolean
        get() = oemFamily == OemFamily.OPLUS_COLOROS

    /**
     * Clean human-readable device title (e.g., "OPPO CPH2781", "Samsung SM-S928B", "Pixel 9").
     */
    val deviceDisplayName: String by lazy {
        val rawMfr = Build.MANUFACTURER.orEmpty().trim()
        val rawModel = Build.MODEL.orEmpty().trim()
        if (rawModel.isEmpty()) return@lazy rawMfr.ifEmpty { "Android" }
        if (rawMfr.isEmpty() || rawModel.startsWith(rawMfr, ignoreCase = true)) {
            rawModel
        } else {
            val formattedMfr = when {
                rawMfr.equals("oppo", ignoreCase = true) -> "OPPO"
                rawMfr.equals("oneplus", ignoreCase = true) -> "OnePlus"
                else -> rawMfr.replaceFirstChar { it.uppercase() }
            }
            "$formattedMfr $rawModel"
        }
    }

    fun getRefreshRateHz(context: Context): Int {
        return try {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            val hz = display?.refreshRate ?: 60f
            hz.roundToInt().coerceIn(60, 240)
        } catch (_: Exception) {
            60
        }
    }

    /**
     * Computes automatic horizontal offset (dp) for off-center camera punch-holes
     * (e.g., left-corner Xiaomi/Motorola cutouts). Returns 0f for centered cameras
     * (within <= 6dp of screen center) so OPPO/Samsung/Pixel stay dead-center.
     * Dynamically clamps to keep the pill inside screen bounds with an 8dp edge margin.
     */
    fun computeCutoutCenterOffsetXDp(
        cutoutLeftPx: Int,
        cutoutRightPx: Int,
        screenWidthPx: Int,
        density: Float,
        pillWidthDp: Float = 112f
    ): Float {
        if (screenWidthPx <= 0 || density <= 0f || cutoutRightPx <= cutoutLeftPx) return 0f
        val cutoutCenterX = (cutoutLeftPx + cutoutRightPx) / 2f
        val screenCenterX = screenWidthPx / 2f
        val deltaDp = (cutoutCenterX - screenCenterX) / density
        if (abs(deltaDp) <= 6f) return 0f
        val screenWidthDp = screenWidthPx / density
        val maxShift = ((screenWidthDp / 2f) - (pillWidthDp / 2f) - 8f).coerceAtLeast(0f)
        return deltaDp.coerceIn(-maxShift, maxShift)
    }
}
