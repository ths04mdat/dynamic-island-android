package com.oppo.dynamicisland.core.net

import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.util.IslandLogger
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Zero-bloat resilient HTTP GET client over HttpURLConnection (v4.5.0 Gate 2):
 * - Standardized connect/read timeouts and dynamic User-Agent.
 * - 1x exponential backoff retry on transient IO / 5xx errors (never retries 404 or 429).
 * - Per-host 10-minute circuit breaker after HTTP 429 or 3 consecutive transient failures
 *   (bypassed immediately when the user explicitly triggers a manual retry).
 */
class HttpClientLite(
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val sleepMs: (Long) -> Unit = { ms -> try { Thread.sleep(ms) } catch (_: InterruptedException) { Thread.currentThread().interrupt() } },
    private val transport: ((String) -> RawHttpResult)? = null
) {

    companion object {
        private const val CONNECT_TIMEOUT_MS = 4500
        private const val READ_TIMEOUT_MS = 4500
        private const val RETRY_DELAY_MS = 350L
        private const val CIRCUIT_OPEN_MS = 10L * 60L * 1000L
        private const val FAILURE_THRESHOLD = 3

        val shared: HttpClientLite by lazy { HttpClientLite() }
    }

    data class RawHttpResult(
        val statusCode: Int,
        val body: String? = null,
        val error: Throwable? = null
    )

    sealed interface HttpResponse {
        data class Ok(val body: String) : HttpResponse
        data object NotFound : HttpResponse
        data class NetworkError(val statusCode: Int = 0, val circuitOpen: Boolean = false) : HttpResponse
    }

    private data class HostCircuit(
        var consecutiveFailures: Int = 0,
        var openUntilMs: Long = 0L
    )

    private val circuits = ConcurrentHashMap<String, HostCircuit>()

    fun get(urlStr: String, tag: String = "HttpClient", bypassCircuitBreaker: Boolean = false): HttpResponse {
        val host = extractHost(urlStr)
        val now = clockMs()
        val circuit = circuits.computeIfAbsent(host) { HostCircuit() }

        if (!bypassCircuitBreaker && now < circuit.openUntilMs) {
            return HttpResponse.NetworkError(statusCode = 0, circuitOpen = true)
        }

        val maxAttempts = 2
        var lastCode = 0
        for (attempt in 1..maxAttempts) {
            val raw = transport?.invoke(urlStr) ?: executeUrlConnection(urlStr)
            when {
                raw.statusCode == HttpURLConnection.HTTP_OK && raw.body != null -> {
                    circuit.consecutiveFailures = 0
                    circuit.openUntilMs = 0L
                    return HttpResponse.Ok(raw.body)
                }
                raw.statusCode == HttpURLConnection.HTTP_NOT_FOUND -> {
                    circuit.consecutiveFailures = 0
                    return HttpResponse.NotFound
                }
                raw.statusCode == 429 -> {
                    circuit.consecutiveFailures = FAILURE_THRESHOLD
                    circuit.openUntilMs = clockMs() + CIRCUIT_OPEN_MS
                    IslandLogger.warn(tag, "HTTP 429 from $host — circuit opened for 10m")
                    return HttpResponse.NetworkError(statusCode = 429, circuitOpen = true)
                }
                else -> {
                    lastCode = raw.statusCode
                    val isRetryable = raw.statusCode == 0 || raw.statusCode >= 500
                    if (isRetryable && attempt < maxAttempts) {
                        sleepMs(RETRY_DELAY_MS)
                        continue
                    }
                    circuit.consecutiveFailures++
                    if (circuit.consecutiveFailures >= FAILURE_THRESHOLD) {
                        circuit.openUntilMs = clockMs() + CIRCUIT_OPEN_MS
                    }
                    IslandLogger.warn(
                        tag,
                        "HTTP failure ($lastCode) from $host (failures=${circuit.consecutiveFailures})",
                        raw.error
                    )
                    return HttpResponse.NetworkError(statusCode = lastCode, circuitOpen = false)
                }
            }
        }
        return HttpResponse.NetworkError(statusCode = lastCode, circuitOpen = false)
    }

    fun resetCircuit(host: String) {
        circuits.remove(host)
    }

    private fun extractHost(urlStr: String): String =
        runCatching { URI(urlStr).host?.lowercase().orEmpty() }.getOrDefault("unknown").ifBlank { "unknown" }

    private fun executeUrlConnection(urlStr: String): RawHttpResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "DynamicIslandOppo/${BuildConfig.VERSION_NAME} (Android)")
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                RawHttpResult(statusCode = code, body = body)
            } else {
                RawHttpResult(statusCode = code)
            }
        } catch (e: Exception) {
            RawHttpResult(statusCode = 0, error = e)
        } finally {
            conn?.disconnect()
        }
    }
}
