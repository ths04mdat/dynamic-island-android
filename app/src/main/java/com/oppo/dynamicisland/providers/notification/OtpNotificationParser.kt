package com.oppo.dynamicisland.providers.notification

import java.util.Locale

/**
 * Pure JVM-testable Smart OTP extractor (v4.6.0 Gate 3):
 * - Strictly requires an OTP context keyword (VI / EN / DE) so transaction amounts,
 *   account numbers, or phone numbers are NEVER misclassified as OTP codes.
 * - Rejects numbers immediately followed by currency or time units (VND, đ, k, %, phút, giây).
 * - Never logs extracted codes.
 */
object OtpNotificationParser {

    private val OTP_CONTEXT_KEYWORDS = listOf(
        "otp",
        "mã xác thực",
        "mã xác nhận",
        "mã bảo mật",
        "mã đăng nhập",
        "mã kích hoạt",
        "mã giao dịch",
        "mã truy cập",
        "verification code",
        "security code",
        "login code",
        "passcode",
        "one-time",
        "one time code",
        "auth code",
        "2fa",
        "bestätigungscode",
        "sicherheitscode"
    )

    private val CODE_CANDIDATE_REGEX = Regex("""(?<!\d)(\d{4,8})(?!\d)""")
    private val DISALLOWED_TRAILING_UNIT = Regex("""^\s*(?:đ|vnd|vnđ|usd|\$|%|k\b|tr\b|triệu|giây|phút|giờ|sec|min|hr|h\b)""", RegexOption.IGNORE_CASE)

    data class ParsedOtp(
        val code: String,
        val senderLabel: String
    )

    fun extractOtp(title: String, text: String, appName: String): ParsedOtp? {
        val combined = "${title.trim()} ${text.trim()}".trim()
        if (combined.length < 6) return null
        val lower = combined.lowercase(Locale.ROOT)

        var keywordPos = -1
        for (kw in OTP_CONTEXT_KEYWORDS) {
            val idx = lower.indexOf(kw)
            if (idx >= 0 && (keywordPos < 0 || idx < keywordPos)) {
                keywordPos = idx
            }
        }
        if (keywordPos < 0) return null

        val validCandidates = CODE_CANDIDATE_REGEX.findAll(combined).mapNotNull { match ->
            val code = match.groupValues[1]
            val after = combined.substring(match.range.last + 1)
            if (DISALLOWED_TRAILING_UNIT.containsMatchIn(after)) return@mapNotNull null
            // Reject obvious years like 2025/2026 unless 6+ digits
            if (code.length == 4 && code.toIntOrNull() in 1990..2035) return@mapNotNull null
            // Prefer code closest to the OTP keyword (especially right after it)
            val dist = kotlin.math.abs(match.range.first - keywordPos)
            val afterBonus = if (match.range.first >= keywordPos) 0 else 25
            Triple(code, dist + afterBonus, match.range.first)
        }.toList()

        val best = validCandidates.minByOrNull { it.second } ?: return null
        val sender = title.trim().takeIf { it.isNotBlank() && !it.contains(best.first) }
            ?: appName.ifBlank { "OTP" }
        return ParsedOtp(code = best.first, senderLabel = sender.take(28))
    }
}
