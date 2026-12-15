package com.oppo.dynamicisland.providers.notification

import com.oppo.dynamicisland.core.model.VnServiceKind
import java.util.Locale

/**
 * Pure JVM-testable Vietnam daily-life Live Activity parser (v4.6.0 Gate 3):
 * Extracts active ride-hailing (Grab, Xanh SM, Be) and delivery (ShopeeFood, GrabFood, Shopee)
 * status, Vietnamese license plates, and ETA for compact P2 Dynamic Island & Split Bubble display.
 * Strictly ignores promotional/voucher/rate-your-trip/completed notifications.
 */
object VnLiveActivityParser {

    private const val PKG_GRAB = "com.grabtaxi.passenger"
    private const val PKG_XANH_SM = "com.gsm.customer"
    private const val PKG_XANH_SM_ALT = "com.xanhsm.customer"
    private const val PKG_BE = "xyz.be.customer"
    private const val PKG_SHOPEEFOOD = "com.foody.vn.activity"
    private const val PKG_SHOPEEFOOD_ALT = "com.shopee.food.vn"
    private const val PKG_SHOPEE = "com.shopee.vn"

    private val SUPPORTED_PACKAGES = setOf(
        PKG_GRAB,
        PKG_XANH_SM,
        PKG_XANH_SM_ALT,
        PKG_BE,
        PKG_SHOPEEFOOD,
        PKG_SHOPEEFOOD_ALT,
        PKG_SHOPEE
    )

    private val PROMO_OR_ENDED_KEYWORDS = listOf(
        "voucher",
        "mã giảm",
        "khuyến mãi",
        "ưu đãi",
        "flash sale",
        "siêu sale",
        "miễn phí ship",
        "hoàn tất",
        "đã giao thành công",
        "đã hủy",
        "đánh giá",
        "chuyến đi đã kết thúc",
        "rate your",
        "completed",
        "cancelled",
        "canceled",
        "delivered",
        "promo",
        "discount"
    )

    private val ACTIVE_STATUS_KEYWORDS = listOf(
        "tài xế",
        "đang đến",
        "đang tới",
        "đang đón",
        "đang giao",
        "đang lấy",
        "đang chuẩn bị",
        "đang tìm",
        "sắp đến",
        "đã đến điểm đón",
        "biển số",
        "shipper",
        "driver",
        "arriving",
        "on the way",
        "picked up",
        "preparing",
        "out for delivery",
        "heading to",
        "finding"
    )

    private val FOOD_KEYWORDS = listOf(
        "grabfood",
        "befood",
        "shopeefood",
        "món",
        "quán",
        "nhà hàng",
        "đồ ăn",
        "bếp",
        "order",
        "food",
        "restaurant",
        "meal"
    )

    // Matches Vietnamese plates like 51G-123.45, 59X3-456.78, 30K-88899, 29D1 123.45
    private val VN_PLATE_REGEX = Regex("""\b(\d{2}[A-Z]{1,2}\d?[-.\s]?\d{3,5}(?:\.\d{2})?)\b""")
    private val ETA_MIN_REGEX = Regex("""\b(\d{1,2})\s*(?:phút|ph|min|mins)\b""", RegexOption.IGNORE_CASE)
    private val ETA_CLOCK_REGEX = Regex("""\b((?:[01]?\d|2[0-3]):[0-5]\d)\b""")

    data class ParsedVnLiveActivity(
        val serviceKind: VnServiceKind,
        val providerName: String,
        val badgeText: String,
        val headline: String,
        val subline: String,
        val plateNumber: String,
        val etaText: String,
        val accentColor: Int
    )

    fun isSupportedPackage(pkg: String): Boolean = pkg in SUPPORTED_PACKAGES

    fun parseNotification(
        pkg: String,
        title: String,
        text: String,
        isOngoing: Boolean
    ): ParsedVnLiveActivity? {
        if (!isSupportedPackage(pkg)) return null
        val cleanTitle = title.trim()
        val cleanText = text.trim()
        val combined = "$cleanTitle $cleanText".trim()
        if (combined.isBlank()) return null

        val lower = combined.lowercase(Locale.ROOT)
        if (PROMO_OR_ENDED_KEYWORDS.any { lower.contains(it) }) return null

        val plate = extractPlate(combined)
        val eta = extractEta(combined)
        val hasActiveSignal = isOngoing ||
            plate.isNotEmpty() ||
            ACTIVE_STATUS_KEYWORDS.any { lower.contains(it) }
        if (!hasActiveSignal) return null

        val isFood = pkg == PKG_SHOPEEFOOD ||
            pkg == PKG_SHOPEEFOOD_ALT ||
            FOOD_KEYWORDS.any { lower.contains(it) }

        val (kind, provider, accent) = when (pkg) {
            PKG_GRAB -> Triple(
                if (isFood) VnServiceKind.FOOD_DELIVERY else VnServiceKind.RIDE_HAILING,
                if (isFood) "GrabFood" else "Grab",
                0xFF00B14F.toInt()
            )
            PKG_XANH_SM, PKG_XANH_SM_ALT -> Triple(
                VnServiceKind.RIDE_HAILING,
                "Xanh SM",
                0xFF00C4B4.toInt()
            )
            PKG_BE -> Triple(
                if (isFood) VnServiceKind.FOOD_DELIVERY else VnServiceKind.RIDE_HAILING,
                if (isFood) "beFood" else "Be",
                0xFFFFCA28.toInt()
            )
            PKG_SHOPEEFOOD, PKG_SHOPEEFOOD_ALT -> Triple(
                VnServiceKind.FOOD_DELIVERY,
                "ShopeeFood",
                0xFFEE4D2D.toInt()
            )
            PKG_SHOPEE -> Triple(
                VnServiceKind.PARCEL_DELIVERY,
                "Shopee",
                0xFFEE4D2D.toInt()
            )
            else -> return null
        }

        val badge = when {
            eta.isNotEmpty() -> eta
            plate.isNotEmpty() -> plate
            else -> provider
        }

        val headline = cleanTitle.ifBlank { provider }.take(56)
        val subline = buildString {
            if (plate.isNotEmpty()) append(plate)
            if (cleanText.isNotBlank()) {
                if (isNotEmpty() && !cleanText.contains(plate, ignoreCase = true)) append(" • ")
                if (!cleanText.contains(plate, ignoreCase = true) || isEmpty()) append(cleanText)
            }
        }.ifBlank { provider }.take(84)

        return ParsedVnLiveActivity(
            serviceKind = kind,
            providerName = provider,
            badgeText = badge.take(14),
            headline = headline,
            subline = subline,
            plateNumber = plate,
            etaText = eta,
            accentColor = accent
        )
    }

    internal fun extractPlate(raw: String): String {
        val m = VN_PLATE_REGEX.find(raw) ?: return ""
        val candidate = m.groupValues[1].trim()
        // Require at least 5 digits total to avoid matching short order codes like "12A3"
        val digits = candidate.count { it.isDigit() }
        return if (digits >= 5) candidate else ""
    }

    internal fun extractEta(raw: String): String {
        ETA_MIN_REGEX.find(raw)?.let { m ->
            return "${m.groupValues[1]}p"
        }
        ETA_CLOCK_REGEX.find(raw)?.let { m ->
            val v = m.groupValues[1]
            if (v.contains(':')) return v
        }
        return ""
    }
}
