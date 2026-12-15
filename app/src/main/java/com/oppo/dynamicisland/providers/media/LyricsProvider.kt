package com.oppo.dynamicisland.providers.media

import android.content.Context
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.model.LyricLine
import com.oppo.dynamicisland.core.model.LyricsUiState
import com.oppo.dynamicisland.core.util.IslandLogger
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import kotlin.math.abs

/**
 * On-demand synced LRC lyrics provider powered by LRCLIB (zero API keys, zero background polling).
 * v4.1.0 Music Studio: Two-tier L1 RAM LruCache(24) + L2 Persistent Disk Cache (cacheDir/lyrics,
 * max 100 tracks, <500 KB) so repeated songs render in 0ms even offline!
 */
class LyricsProvider(
    context: Context? = null,
    private val httpFetcher: ((String) -> HttpFetchResult)? = null
) {

    sealed interface HttpFetchResult {
        data class Ok(val body: String) : HttpFetchResult
        data object NotFound : HttpFetchResult
        data object NetworkError : HttpFetchResult
    }

    private sealed interface LookupOutcome {
        data class Hit(val state: LyricsUiState) : LookupOutcome
        data object NotFound : LookupOutcome
        data object NetworkError : LookupOutcome
    }

    companion object {
        private const val MAX_RAM_CACHE_ENTRIES = 24
        private const val MAX_DISK_CACHE_FILES = 100
    }

    // Pure-Kotlin synchronized access-order LRU map (identical behavior on Android & JVM unit tests)
    private val cacheLock = Any()
    private val cache = object : LinkedHashMap<String, LyricsUiState>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LyricsUiState>?): Boolean =
            size > MAX_RAM_CACHE_ENTRIES
    }
    private val diskDir: File? = context?.let { File(it.cacheDir, "lyrics") }

    private fun cacheGet(key: String): LyricsUiState? = synchronized(cacheLock) { cache[key] }

    private fun cachePut(key: String, value: LyricsUiState) {
        synchronized(cacheLock) { cache[key] = value }
    }

    private fun cacheClear() {
        synchronized(cacheLock) { cache.clear() }
    }

    fun buildTrackKey(title: String, artist: String): String =
        "${title.trim().lowercase()}|${artist.trim().lowercase()}"

    fun getCached(title: String, artist: String): LyricsUiState? {
        val key = buildTrackKey(title, artist)
        cacheGet(key)?.let { return it }
        return null
    }

    fun getCachedIncludingDisk(title: String, artist: String): LyricsUiState? {
        val key = buildTrackKey(title, artist)
        cacheGet(key)?.let { return it }
        val fromDisk = readFromDisk(key)
        if (fromDisk != null) {
            cachePut(key, fromDisk)
        }
        return fromDisk
    }

    fun getDiskCacheStats(): Pair<Int, Long> {
        val dir = diskDir ?: return 0 to 0L
        if (!dir.exists()) return 0 to 0L
        return try {
            val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray()
            files.size to files.sumOf { it.length() }
        } catch (_: Exception) {
            0 to 0L
        }
    }

    fun clearDiskCache(): Int {
        cacheClear()
        val dir = diskDir ?: return 0
        if (!dir.exists()) return 0
        return try {
            val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray()
            var removed = 0
            for (f in files) {
                if (f.delete()) removed++
            }
            removed
        } catch (_: Exception) {
            0
        }
    }

    fun getDemoLyrics(trackKey: String): LyricsUiState.Synced {
        return LyricsUiState.Synced(
            trackKey = trackKey,
            lines = listOf(
                LyricLine(0L, "Waiting in a car, waiting for a ride in the dark"),
                LyricLine(12_000L, "The night city grows, look and see her eyes, they glow"),
                LyricLine(24_000L, "Waiting in a car, waiting for a ride in the dark"),
                LyricLine(36_000L, "Drinking in the lounge, following the neon signs"),
                LyricLine(48_000L, "Waiting for a word, looking at the milky skyline"),
                LyricLine(62_000L, "The city is my church, it wraps me in the sparkling twilight"),
                LyricLine(80_000L, "Waiting in a car, waiting for the right time"),
                LyricLine(92_000L, "Waiting in a car, waiting for the right time"),
                LyricLine(108_000L, "The city is my church, it wraps me in the sparkling twilight"),
                LyricLine(132_000L, "Looking at the glowing skyline, fading into midnight"),
                LyricLine(160_000L, "♪  Instrumental Synth Solo  ♪"),
                LyricLine(205_000L, "♪  Midnight City  ♪")
            )
        )
    }

    /**
     * Blocking network lookup — must be called on Dispatchers.IO.
     * Strategy:
     * 1. Exact LRCLIB `/api/get` with raw title + artist (+ duration)
     * 2. Cleaned title + primary artist `/api/get` (handles "(Official Video)", "- Original Soundtrack", feat. tags)
     * 3. Fuzzy `/api/search` picking the closest synced LRC match by duration
     */
    fun fetchLyrics(title: String, artist: String, durationMs: Long): LyricsUiState {
        val trackKey = buildTrackKey(title, artist)
        cacheGet(trackKey)?.let { return it }
        readFromDisk(trackKey)?.let { diskHit ->
            cachePut(trackKey, diskHit)
            return diskHit
        }

        val cleanTitle = cleanTrackTitle(title)
        val primaryArtist = extractPrimaryArtist(artist)
        val durationSec = if (durationMs > 5_000L) (durationMs / 1000L).toInt() else null

        val lookups = buildList<() -> LookupOutcome> {
            add { tryDirectGet(trackKey, title.trim(), artist.trim(), durationSec) }
            if (cleanTitle != title.trim() || primaryArtist != artist.trim()) {
                add { tryDirectGet(trackKey, cleanTitle, primaryArtist, durationSec) }
            }
            add { trySearch(trackKey, "$cleanTitle $primaryArtist".trim(), durationSec) }
            if (cleanTitle.isNotBlank() && primaryArtist.isNotBlank()) {
                add { trySearch(trackKey, cleanTitle, durationSec) }
            }
        }

        var hadNetworkError = false
        var matched: LyricsUiState? = null
        for (attempt in lookups) {
            when (val outcome = attempt()) {
                is LookupOutcome.Hit -> {
                    matched = outcome.state
                    break
                }
                is LookupOutcome.NetworkError -> {
                    hadNetworkError = true
                    break
                }
                is LookupOutcome.NotFound -> Unit
            }
        }

        if (matched != null) {
            cachePut(trackKey, matched)
            if (matched is LyricsUiState.Synced || matched is LyricsUiState.Plain) {
                writeToDisk(trackKey, matched)
            }
            return matched
        }

        if (hadNetworkError) {
            // Never cache transient network errors so the user can retry once connectivity returns.
            return LyricsUiState.NetworkError(trackKey)
        }

        val notFound = LyricsUiState.NotFound(trackKey)
        cachePut(trackKey, notFound)
        return notFound
    }

    private fun diskFileFor(trackKey: String): File? {
        val dir = diskDir ?: return null
        return try {
            if (!dir.exists()) dir.mkdirs()
            val digest = MessageDigest.getInstance("SHA-1").digest(trackKey.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }.take(24)
            File(dir, "$hex.json")
        } catch (_: Exception) {
            null
        }
    }

    private fun readFromDisk(trackKey: String): LyricsUiState? {
        val file = diskFileFor(trackKey) ?: return null
        if (!file.exists()) return null
        return try {
            file.setLastModified(System.currentTimeMillis())
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            when (obj.optString("type")) {
                "synced" -> {
                    val arr = obj.optJSONArray("lines") ?: return null
                    val lines = buildList {
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i) ?: continue
                            add(LyricLine(item.getLong("t"), item.getString("s")))
                        }
                    }
                    if (lines.isNotEmpty()) LyricsUiState.Synced(trackKey, lines) else null
                }
                "plain" -> {
                    val arr = obj.optJSONArray("lines") ?: return null
                    val lines = buildList {
                        for (i in 0 until arr.length()) {
                            val s = arr.optString(i, "").trim()
                            if (s.isNotEmpty()) add(s)
                        }
                    }
                    if (lines.isNotEmpty()) LyricsUiState.Plain(trackKey, lines) else null
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun writeToDisk(trackKey: String, state: LyricsUiState) {
        val file = diskFileFor(trackKey) ?: return
        try {
            val obj = JSONObject()
            when (state) {
                is LyricsUiState.Synced -> {
                    obj.put("type", "synced")
                    val arr = JSONArray()
                    for (line in state.lines) {
                        arr.put(JSONObject().put("t", line.timeMs).put("s", line.text))
                    }
                    obj.put("lines", arr)
                }
                is LyricsUiState.Plain -> {
                    obj.put("type", "plain")
                    val arr = JSONArray()
                    for (line in state.lines) arr.put(line)
                    obj.put("lines", arr)
                }
                else -> return
            }
            file.writeText(obj.toString(), Charsets.UTF_8)
            pruneDiskCacheIfNeeded()
        } catch (e: Exception) {
            IslandLogger.warn("LyricsProvider", "Failed to write lyrics cache", e)
        }
    }

    private fun pruneDiskCacheIfNeeded() {
        val dir = diskDir ?: return
        try {
            val files = dir.listFiles() ?: return
            if (files.size > MAX_DISK_CACHE_FILES) {
                files.sortedBy { it.lastModified() }
                    .take(files.size - MAX_DISK_CACHE_FILES)
                    .forEach { it.delete() }
            }
        } catch (e: Exception) {
            IslandLogger.warn("LyricsProvider", "Failed to prune lyrics cache", e)
        }
    }

    private fun tryDirectGet(
        trackKey: String,
        trackName: String,
        artistName: String,
        durationSec: Int?
    ): LookupOutcome {
        if (trackName.isBlank()) return LookupOutcome.NotFound
        val params = buildString {
            append("track_name=").append(encode(trackName))
            if (artistName.isNotBlank()) {
                append("&artist_name=").append(encode(artistName))
            }
            if (durationSec != null && durationSec > 0) {
                append("&duration=").append(durationSec)
            }
        }
        return when (val fetched = executeGet("https://lrclib.net/api/get?$params")) {
            is HttpFetchResult.NetworkError -> LookupOutcome.NetworkError
            is HttpFetchResult.NotFound -> LookupOutcome.NotFound
            is HttpFetchResult.Ok -> try {
                val obj = JSONObject(fetched.body)
                parseJsonTrack(trackKey, obj)?.let { LookupOutcome.Hit(it) } ?: LookupOutcome.NotFound
            } catch (e: Exception) {
                IslandLogger.warn("LyricsProvider", "Failed to parse LRCLIB get payload", e)
                LookupOutcome.NotFound
            }
        }
    }

    private fun trySearch(trackKey: String, query: String, durationSec: Int?): LookupOutcome {
        if (query.isBlank()) return LookupOutcome.NotFound
        return when (val fetched = executeGet("https://lrclib.net/api/search?q=${encode(query)}")) {
            is HttpFetchResult.NetworkError -> LookupOutcome.NetworkError
            is HttpFetchResult.NotFound -> LookupOutcome.NotFound
            is HttpFetchResult.Ok -> try {
                val arr = JSONArray(fetched.body)
                if (arr.length() == 0) return LookupOutcome.NotFound

                var bestSynced: Pair<Int, LyricsUiState.Synced>? = null
                var bestPlain: LyricsUiState.Plain? = null

                for (i in 0 until minOf(arr.length(), 10)) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val parsed = parseJsonTrack(trackKey, obj) ?: continue
                    val itemDur = obj.optDouble("duration", -1.0).toInt()
                    val durPenalty = if (durationSec != null && itemDur > 0) abs(itemDur - durationSec) else 20

                    when (parsed) {
                        is LyricsUiState.Synced -> {
                            if (bestSynced == null || durPenalty < bestSynced.first) {
                                bestSynced = durPenalty to parsed
                            }
                        }
                        is LyricsUiState.Plain -> {
                            if (bestPlain == null) bestPlain = parsed
                        }
                        else -> Unit
                    }
                }

                (bestSynced?.second ?: bestPlain)?.let { LookupOutcome.Hit(it) } ?: LookupOutcome.NotFound
            } catch (e: Exception) {
                IslandLogger.warn("LyricsProvider", "Failed to parse LRCLIB search payload", e)
                LookupOutcome.NotFound
            }
        }
    }

    private fun parseJsonTrack(trackKey: String, obj: JSONObject): LyricsUiState? {
        val syncedRaw = obj.optString("syncedLyrics", "").takeIf { it.isNotBlank() && it != "null" }
        if (syncedRaw != null) {
            val parsedLines = parseLrc(syncedRaw)
            if (parsedLines.isNotEmpty()) {
                return LyricsUiState.Synced(trackKey, parsedLines)
            }
        }
        val plainRaw = obj.optString("plainLyrics", "").takeIf { it.isNotBlank() && it != "null" }
        if (plainRaw != null) {
            val lines = plainRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isNotEmpty()) {
                return LyricsUiState.Plain(trackKey, lines)
            }
        }
        return null
    }

    internal fun parseLrc(lrc: String): List<LyricLine> {
        val tagRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
        val entries = mutableListOf<LyricLine>()

        for (rawLine in lrc.lines()) {
            val matches = tagRegex.findAll(rawLine).toList()
            if (matches.isEmpty()) continue
            val text = rawLine.replace(tagRegex, "").trim()
            if (text.isEmpty()) continue

            for (m in matches) {
                val mins = m.groupValues[1].toLongOrNull() ?: continue
                val secs = m.groupValues[2].toLongOrNull() ?: continue
                val fracRaw = m.groupValues[3]
                val millis = when (fracRaw.length) {
                    0 -> 0L
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    else -> (fracRaw.take(3).toLongOrNull() ?: 0L)
                }
                val totalMs = mins * 60_000L + secs * 1_000L + millis
                entries.add(LyricLine(totalMs, text))
            }
        }
        return entries.sortedBy { it.timeMs }
    }

    internal fun cleanTrackTitle(raw: String): String {
        var s = raw.trim()
        // Remove parenthetical or bracketed metadata like (Official Video), [Lyrics], (feat. ...), (Remix)
        s = s.replace(Regex("""\s*[\(\[](?:official|lyric|lyrics|audio|video|mv|visualizer|hd|4k|remaster|live|ost|original soundtrack|feat\.?|ft\.?)[^)\]]*[\)\]]""", RegexOption.IGNORE_CASE), "")
        // Remove trailing " - Original Soundtrack", " - Remastered...", " - From ..."
        s = s.replace(Regex("""\s*[-–—|]\s*(?:original soundtrack|ost|remaster|official|from\s+|từ\s+|nhạc phim).*$""", RegexOption.IGNORE_CASE), "")
        // Remove trailing "feat. ..." / "ft. ..."
        s = s.replace(Regex("""\s+(?:feat\.?|ft\.?)\s+.*$""", RegexOption.IGNORE_CASE), "")
        return s.trim().ifBlank { raw.trim() }
    }

    internal fun extractPrimaryArtist(raw: String): String {
        val clean = raw.trim()
        if (clean.isBlank()) return ""
        // Split on "•" (album separator in some players), ",", "&", "x", "feat."
        return clean
            .substringBefore("•")
            .substringBefore(",")
            .substringBefore("&")
            .substringBefore(" feat.")
            .substringBefore(" ft.")
            .trim()
            .ifBlank { clean }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun executeGet(urlStr: String): HttpFetchResult =
        httpFetcher?.invoke(urlStr) ?: defaultHttpGet(urlStr)

    private fun defaultHttpGet(urlStr: String): HttpFetchResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("User-Agent", "DynamicIslandOppo/${BuildConfig.VERSION_NAME} (Android)")
                setRequestProperty("Accept", "application/json")
            }
            when (val code = conn.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    HttpFetchResult.Ok(body)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> HttpFetchResult.NotFound
                else -> {
                    IslandLogger.warn("LyricsProvider", "LRCLIB HTTP $code")
                    HttpFetchResult.NetworkError
                }
            }
        } catch (e: Exception) {
            IslandLogger.warn("LyricsProvider", "LRCLIB request failed", e)
            HttpFetchResult.NetworkError
        } finally {
            conn?.disconnect()
        }
    }
}
