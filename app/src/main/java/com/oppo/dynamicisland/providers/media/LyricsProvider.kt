package com.oppo.dynamicisland.providers.media

import android.content.Context
import android.util.LruCache
import com.oppo.dynamicisland.core.model.LyricLine
import com.oppo.dynamicisland.core.model.LyricsUiState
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
class LyricsProvider(context: Context? = null) {

    companion object {
        private const val MAX_DISK_CACHE_FILES = 100
    }

    private val cache = LruCache<String, LyricsUiState>(24)
    private val diskDir: File? = context?.let { File(it.cacheDir, "lyrics") }

    fun buildTrackKey(title: String, artist: String): String =
        "${title.trim().lowercase()}|${artist.trim().lowercase()}"

    fun getCached(title: String, artist: String): LyricsUiState? {
        val key = buildTrackKey(title, artist)
        cache.get(key)?.let { return it }
        return null
    }

    fun getCachedIncludingDisk(title: String, artist: String): LyricsUiState? {
        val key = buildTrackKey(title, artist)
        cache.get(key)?.let { return it }
        val fromDisk = readFromDisk(key)
        if (fromDisk != null) {
            cache.put(key, fromDisk)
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
        cache.evictAll()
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
        cache.get(trackKey)?.let { return it }
        readFromDisk(trackKey)?.let { diskHit ->
            cache.put(trackKey, diskHit)
            return diskHit
        }

        val cleanTitle = cleanTrackTitle(title)
        val primaryArtist = extractPrimaryArtist(artist)
        val durationSec = if (durationMs > 5_000L) (durationMs / 1000L).toInt() else null

        val result = tryDirectGet(trackKey, title.trim(), artist.trim(), durationSec)
            ?: (if (cleanTitle != title.trim() || primaryArtist != artist.trim()) {
                tryDirectGet(trackKey, cleanTitle, primaryArtist, durationSec)
            } else null)
            ?: trySearch(trackKey, "$cleanTitle $primaryArtist".trim(), durationSec)
            ?: (if (cleanTitle.isNotBlank() && primaryArtist.isNotBlank()) {
                trySearch(trackKey, cleanTitle, durationSec)
            } else null)
            ?: LyricsUiState.NotFound(trackKey)

        cache.put(trackKey, result)
        if (result is LyricsUiState.Synced || result is LyricsUiState.Plain) {
            writeToDisk(trackKey, result)
        }
        return result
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
        } catch (_: Exception) {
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
        } catch (_: Exception) {
        }
    }

    private fun tryDirectGet(
        trackKey: String,
        trackName: String,
        artistName: String,
        durationSec: Int?
    ): LyricsUiState? {
        if (trackName.isBlank()) return null
        val params = buildString {
            append("track_name=").append(encode(trackName))
            if (artistName.isNotBlank()) {
                append("&artist_name=").append(encode(artistName))
            }
            if (durationSec != null && durationSec > 0) {
                append("&duration=").append(durationSec)
            }
        }
        val body = httpGet("https://lrclib.net/api/get?$params") ?: return null
        return try {
            val obj = JSONObject(body)
            parseJsonTrack(trackKey, obj)
        } catch (_: Exception) {
            null
        }
    }

    private fun trySearch(trackKey: String, query: String, durationSec: Int?): LyricsUiState? {
        if (query.isBlank()) return null
        val body = httpGet("https://lrclib.net/api/search?q=${encode(query)}") ?: return null
        return try {
            val arr = JSONArray(body)
            if (arr.length() == 0) return null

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

            bestSynced?.second ?: bestPlain
        } catch (_: Exception) {
            null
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

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("User-Agent", "DynamicIslandOppo/3.3.0 (Android)")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
