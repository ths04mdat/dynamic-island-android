package com.oppo.dynamicisland.core.util

import android.os.Build
import android.util.Log
import com.oppo.dynamicisland.BuildConfig
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Lightweight, privacy-safe diagnostic logger (Zero-Bloat, 0 external deps):
 * - Emits Logcat warnings ONLY on Debug builds (zero release Logcat noise).
 * - Maintains an in-memory 100-entry ring buffer with automatic PII redaction so OEM/ColorOS
 *   issues can be copied cleanly from SystemTab without ever storing message contents or tokens.
 */
object IslandLogger {

    private const val MAX_ENTRIES = 100
    private const val MAX_MESSAGE_LEN = 160
    private const val LOGCAT_PREFIX = "DI/"

    private val EMAIL_REGEX = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
    private val LONG_DIGITS_REGEX = Regex("""\b\d{6,}\b""")
    private val TIME_FMT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm:ss.SSS", Locale.US).withZone(ZoneId.systemDefault())

    data class Entry(
        val timestampMs: Long,
        val level: String,
        val tag: String,
        val message: String,
        val errorType: String?
    )

    private val lock = Any()
    private val entries = ArrayDeque<Entry>(MAX_ENTRIES)

    fun warn(tag: String, message: String, throwable: Throwable? = null) {
        record("W", tag, message, throwable)
    }

    fun info(tag: String, message: String) {
        record("I", tag, message, null)
    }

    private fun record(level: String, tag: String, message: String, throwable: Throwable?) {
        val safeTag = tag.take(28).ifBlank { "Core" }
        val sanitizedMsg = sanitize(message)
        val errType = throwable?.let { t ->
            val name = t::class.java.simpleName.ifBlank { "Throwable" }
            val detail = t.message?.takeIf { it.isNotBlank() }?.let { ": ${sanitize(it, 80)}" }.orEmpty()
            "$name$detail"
        }

        val entry = Entry(
            timestampMs = System.currentTimeMillis(),
            level = level,
            tag = safeTag,
            message = sanitizedMsg,
            errorType = errType
        )

        synchronized(lock) {
            if (entries.size >= MAX_ENTRIES) {
                entries.removeFirst()
            }
            entries.addLast(entry)
        }

        if (BuildConfig.DEBUG) {
            try {
                val line = if (errType != null) "$sanitizedMsg [$errType]" else sanitizedMsg
                if (level == "W") {
                    Log.w("$LOGCAT_PREFIX$safeTag", line)
                } else {
                    Log.i("$LOGCAT_PREFIX$safeTag", line)
                }
            } catch (_: Throwable) {
                // Safe under pure JVM unit tests
            }
        }
    }

    fun snapshot(): List<Entry> = synchronized(lock) { entries.toList() }

    fun entryCount(): Int = synchronized(lock) { entries.size }

    fun clear() {
        synchronized(lock) { entries.clear() }
    }

    fun exportDiagnosticReport(
        versionName: String = BuildConfig.VERSION_NAME,
        versionCode: Int = BuildConfig.VERSION_CODE
    ): String {
        val list = snapshot()
        val device = runCatching { DeviceOemProfile.deviceDisplayName }.getOrDefault("Android")
        val sdk = runCatching { Build.VERSION.SDK_INT }.getOrDefault(0)
        val release = runCatching { Build.VERSION.RELEASE.orEmpty() }.getOrDefault("")
        return buildString {
            appendLine("=== Dynamic Island Diagnostic Log ===")
            appendLine("App: v$versionName ($versionCode)")
            appendLine("Device: $device | Android $release (API $sdk)")
            appendLine("Entries: ${list.size}/$MAX_ENTRIES (PII redacted)")
            appendLine("-------------------------------------")
            if (list.isEmpty()) {
                appendLine("(No warnings or errors recorded in this session)")
            } else {
                for (e in list) {
                    val ts = TIME_FMT.format(Instant.ofEpochMilli(e.timestampMs))
                    append("[$ts] ${e.level}/${e.tag}: ${e.message}")
                    if (e.errorType != null) {
                        append(" (${e.errorType})")
                    }
                    appendLine()
                }
            }
        }
    }

    internal fun sanitize(raw: String, maxLen: Int = MAX_MESSAGE_LEN): String {
        val collapsed = raw.replace(Regex("""\s+"""), " ").trim()
        val noEmail = EMAIL_REGEX.replace(collapsed, "<redacted-email>")
        val noDigits = LONG_DIGITS_REGEX.replace(noEmail, "<redacted-num>")
        return if (noDigits.length <= maxLen) noDigits else noDigits.take(maxLen - 1) + "…"
    }
}
