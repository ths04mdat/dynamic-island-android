package com.oppo.dynamicisland.providers.notification

import android.app.Notification
import java.util.Locale

/**
 * Pure JVM-testable parser for mirroring actively ringing native system alarms
 * (OPPO Clock, OnePlus/Google/Samsung/AOSP Clock) directly onto Dynamic Island P0
 * with live swipe-to-dismiss and snooze hooked to the original Notification.Actions.
 */
object NativeAlarmParser {

    private val KNOWN_CLOCK_PACKAGES = setOf(
        "com.coloros.alarmclock",
        "com.oplus.alarmclock",
        "com.oneplus.deskclock",
        "com.google.android.deskclock",
        "com.sec.android.app.clockpackage",
        "com.android.deskclock",
        "com.miui.clock",
        "com.asus.deskclock"
    )

    private val PRE_ALARM_OR_MISSED_KEYWORDS = listOf(
        "upcoming",
        "missed",
        "snoozed until",
        "báo thức sắp",
        "sắp tới",
        "sắp reo",
        "sắp kêu",
        "báo thức nhỡ",
        "bị nhỡ",
        "đã hoãn đến",
        "anstehend",
        "verpasst",
        "geschlummert bis"
    )

    private val DISMISS_KEYWORDS = listOf(
        "dismiss",
        "stop",
        "turn off",
        "tắt",
        "dừng",
        "bỏ qua",
        "hủy",
        "aus",
        "stopp",
        "verwerfen"
    )

    private val SNOOZE_KEYWORDS = listOf(
        "snooze",
        "later",
        "báo lại",
        "nhắc lại",
        "hoãn",
        "tạm dừng",
        "+5",
        "+10",
        "schlummern"
    )

    private val CLOCK_TIME_REGEX = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)\b""")

    data class ParsedNativeAlarm(
        val label: String,
        val timeText: String,
        val dismissActionIndex: Int?,
        val snoozeActionIndex: Int?
    )

    fun isKnownClockPackage(pkg: String): Boolean {
        if (pkg in KNOWN_CLOCK_PACKAGES) return true
        val lower = pkg.lowercase(Locale.ROOT)
        return lower.contains("alarmclock") || lower.contains("deskclock")
    }

    /**
     * Returns true ONLY when the notification represents an actively ringing system alarm
     * (never fires for "Upcoming alarm in 15m", "Snoozed until ...", or "Missed alarm").
     */
    fun isActivelyRingingAlarm(
        pkg: String,
        category: String?,
        hasFullScreenIntent: Boolean,
        isOngoing: Boolean,
        title: String,
        text: String,
        actionTitles: List<String>
    ): Boolean {
        val isAlarmCategory = category == Notification.CATEGORY_ALARM
        val isClockPkg = isKnownClockPackage(pkg)
        if (!isAlarmCategory && !(isClockPkg && hasFullScreenIntent)) {
            return false
        }

        val combinedLower = "$title $text".lowercase(Locale.ROOT)
        val looksPreAlarmOrMissed = PRE_ALARM_OR_MISSED_KEYWORDS.any { combinedLower.contains(it) }
        if (looksPreAlarmOrMissed && !hasFullScreenIntent) {
            return false
        }

        if (hasFullScreenIntent) return true

        val (dismissIdx, snoozeIdx) = classifyAlarmActions(actionTitles)
        return isOngoing && (dismissIdx != null || snoozeIdx != null)
    }

    /**
     * Identifies (dismissIndex, snoozeIndex) from multilingual Notification.Action titles (EN / VI / DE).
     */
    fun classifyAlarmActions(actionTitles: List<String>): Pair<Int?, Int?> {
        if (actionTitles.isEmpty()) return null to null
        var dismissIdx: Int? = null
        var snoozeIdx: Int? = null

        actionTitles.forEachIndexed { idx, raw ->
            val lower = raw.trim().lowercase(Locale.ROOT)
            if (lower.isEmpty()) return@forEachIndexed
            if (snoozeIdx == null && SNOOZE_KEYWORDS.any { lower.contains(it) }) {
                snoozeIdx = idx
            } else if (dismissIdx == null && DISMISS_KEYWORDS.any { lower.contains(it) }) {
                dismissIdx = idx
            }
        }

        // Smart fallback when an OEM clock has 2 actions and only 1 matched by keyword
        if (actionTitles.size == 2) {
            if (dismissIdx != null && snoozeIdx == null) {
                snoozeIdx = if (dismissIdx == 0) 1 else 0
            } else if (snoozeIdx != null && dismissIdx == null) {
                dismissIdx = if (snoozeIdx == 0) 1 else 0
            }
        } else if (actionTitles.size == 1 && dismissIdx == null && snoozeIdx == null) {
            dismissIdx = 0
        }

        return dismissIdx to snoozeIdx
    }

    fun extractAlarmTimeText(title: String, text: String, fallbackNowText: String): String {
        val match = CLOCK_TIME_REGEX.find("$title $text") ?: return fallbackNowText
        val h = match.groupValues[1].toIntOrNull() ?: return fallbackNowText
        val m = match.groupValues[2].toIntOrNull() ?: return fallbackNowText
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun parseRingingNotification(
        pkg: String,
        category: String?,
        hasFullScreenIntent: Boolean,
        isOngoing: Boolean,
        title: String,
        text: String,
        actionTitles: List<String>,
        fallbackLabel: String,
        fallbackNowText: String
    ): ParsedNativeAlarm? {
        if (!isActivelyRingingAlarm(pkg, category, hasFullScreenIntent, isOngoing, title, text, actionTitles)) {
            return null
        }
        val (dismissIdx, snoozeIdx) = classifyAlarmActions(actionTitles)
        val timeText = extractAlarmTimeText(title, text, fallbackNowText)
        val cleanTitle = title.trim()
        val cleanText = text.trim()
        val resolvedLabel = when {
            cleanTitle.isNotBlank() && !CLOCK_TIME_REGEX.matches(cleanTitle) -> cleanTitle
            cleanText.isNotBlank() && !CLOCK_TIME_REGEX.matches(cleanText) -> cleanText
            else -> fallbackLabel
        }.take(48)

        return ParsedNativeAlarm(
            label = resolvedLabel,
            timeText = timeText,
            dismissActionIndex = dismissIdx,
            snoozeActionIndex = snoozeIdx
        )
    }
}
