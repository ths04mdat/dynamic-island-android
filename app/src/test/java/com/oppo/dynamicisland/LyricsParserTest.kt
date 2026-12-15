package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.model.LyricsUiState
import com.oppo.dynamicisland.providers.media.LyricsProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricsParserTest {

    private val provider = LyricsProvider(context = null)

    @Test
    fun parseLrc_parsesTimestampsAndSortsChronologically() {
        val raw = """
            [01:05.50]Second chorus line
            [00:12.3]First verse line
            [00:00.00]Intro line
            [02:10.125]Bridge line
            [invalid] ignored
            [00:30.00]
        """.trimIndent()

        val lines = provider.parseLrc(raw)
        assertEquals(4, lines.size)
        assertEquals(0L, lines[0].timeMs)
        assertEquals("Intro line", lines[0].text)
        assertEquals(12_300L, lines[1].timeMs)
        assertEquals("First verse line", lines[1].text)
        assertEquals(65_500L, lines[2].timeMs)
        assertEquals(130_125L, lines[3].timeMs)
    }

    @Test
    fun parseLrc_expandsMultiTimestampChorusLines() {
        val raw = "[00:45.00][01:45.00]Repeated chorus hook"
        val lines = provider.parseLrc(raw)
        assertEquals(2, lines.size)
        assertEquals(45_000L, lines[0].timeMs)
        assertEquals(105_000L, lines[1].timeMs)
        assertEquals("Repeated chorus hook", lines[0].text)
        assertEquals("Repeated chorus hook", lines[1].text)
    }

    @Test
    fun cleanTrackTitle_stripsVideoAndRemasterSuffixes() {
        assertEquals("Midnight City", provider.cleanTrackTitle("Midnight City (Official Video)"))
        assertEquals("Nơi Này Có Anh", provider.cleanTrackTitle("Nơi Này Có Anh [Lyrics Video]"))
        assertEquals("Time", provider.cleanTrackTitle("Time - Original Soundtrack"))
        assertEquals("Blinding Lights", provider.cleanTrackTitle("Blinding Lights feat. Rosalía"))
    }

    @Test
    fun extractPrimaryArtist_returnsLeadArtist() {
        assertEquals("M83", provider.extractPrimaryArtist("M83 • Hurry Up, We're Dreaming"))
        assertEquals("Sơn Tùng M-TP", provider.extractPrimaryArtist("Sơn Tùng M-TP, Snoop Dogg"))
        assertEquals("Daft Punk", provider.extractPrimaryArtist("Daft Punk & Pharrell Williams"))
        assertEquals("", provider.extractPrimaryArtist("   "))
    }

    @Test
    fun buildTrackKey_normalizesCaseAndWhitespace() {
        assertEquals(
            provider.buildTrackKey("  Midnight City ", " M83 "),
            provider.buildTrackKey("midnight city", "m83")
        )
        assertTrue(provider.getDemoLyrics("demo").lines.isNotEmpty())
    }

    @Test
    fun fetchLyrics_networkErrorIsNotCachedAndRecoversOnRetry() {
        var online = false
        val p = LyricsProvider(context = null) { _ ->
            if (!online) {
                LyricsProvider.HttpFetchResult.NetworkError
            } else {
                LyricsProvider.HttpFetchResult.Ok(
                    """{"syncedLyrics":"[00:05.00]Recovered lyric line"}"""
                )
            }
        }

        val offlineResult = p.fetchLyrics("Midnight City", "M83", 243_000L)
        assertTrue("Expected NetworkError when offline, got $offlineResult", offlineResult is LyricsUiState.NetworkError)
        assertNull("NetworkError must never be cached in RAM", p.getCached("Midnight City", "M83"))

        online = true
        val onlineResult = p.fetchLyrics("Midnight City", "M83", 243_000L)
        assertTrue("Expected Synced after retry, got $onlineResult", onlineResult is LyricsUiState.Synced)
        assertEquals("Recovered lyric line", (onlineResult as LyricsUiState.Synced).lines.first().text)
    }

    @Test
    fun fetchLyrics_true404ReturnsNotFoundAndCachesInRam() {
        var calls = 0
        val p = LyricsProvider(context = null) { _ ->
            calls++
            LyricsProvider.HttpFetchResult.NotFound
        }

        val first = p.fetchLyrics("Unknown Track", "Nobody", 180_000L)
        assertTrue(first is LyricsUiState.NotFound)
        val callsAfterFirst = calls
        assertTrue(callsAfterFirst >= 1)

        val second = p.fetchLyrics("Unknown Track", "Nobody", 180_000L)
        assertTrue(second is LyricsUiState.NotFound)
        assertEquals("404 NotFound should be served from L1 RAM cache without extra HTTP calls", callsAfterFirst, calls)
    }
}
