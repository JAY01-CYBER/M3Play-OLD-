/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import com.jay.m3play.shared.lyrics.ChartLyricsProvider
import com.jay.m3play.shared.lyrics.LyricsHttp
import com.jay.m3play.shared.lyrics.LrcLibProvider
import com.jay.m3play.shared.lyrics.NetEaseLyricsProvider
import com.jay.m3play.shared.lyrics.QqMusicLyricsProvider
import com.jay.m3play.shared.lyrics.SharedLyricsProvider
import com.jay.m3play.shared.lyrics.SharedLyricsRepository
import com.jay.m3play.shared.lyrics.extractChartLyrics
import com.jay.m3play.shared.lyrics.extractLyricsOvh
import com.jay.m3play.shared.lyrics.extractNetEaseLyrics
import com.jay.m3play.shared.lyrics.extractQqLyric
import com.jay.m3play.shared.lyrics.parseNetEaseSearch
import com.jay.m3play.shared.lyrics.parseQqSearch
import com.jay.m3play.shared.lyrics.pickByDuration
import kotlinx.coroutines.runBlocking
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalEncodingApi::class)
class SharedLyricsProvidersTest {
    @Test
    fun netEaseSearchPicksClosestDuration() {
        val body = """
            {"result":{"songs":[
              {"id":11,"name":"A","duration":180000},
              {"id":22,"name":"B","duration":240000},
              {"id":33,"name":"C","duration":300000}
            ]}}
        """.trimIndent()
        val songs = parseNetEaseSearch(body)
        assertEquals(3, songs.size)
        val picked = pickByDuration(songs, 242) { it.durationMs }
        assertEquals(22L, picked?.id)
    }

    @Test
    fun netEaseLyricsPrefersWordTimedYrc() {
        val yrc = "[12580,3470](12580,250,0)难(12830,300,0)以"
        val body = """
            {"lrc":{"lyric":"[00:12.58]难以"},
             "yrc":{"yrc":"$yrc"}}
        """.trimIndent()
        assertEquals(yrc, extractNetEaseLyrics(body))
    }

    @Test
    fun netEaseLyricsFallsBackToLrcAndRejectsInstrumentalPlaceholder() {
        assertEquals(
            "[00:12.58]难以",
            extractNetEaseLyrics("""{"lrc":{"lyric":"[00:12.58]难以"}}"""),
        )
        assertNull(extractNetEaseLyrics("""{"lrc":{"lyric":"纯音乐，请欣赏"}}"""))
    }

    @Test
    fun qqSearchReadsSongMidAndInterval() {
        val body = """
            {"data":{"song":{"list":[
              {"songmid":"abc123","songname":"A","interval":180},
              {"songmid":"def456","songname":"B","interval":240}
            ]}}}
        """.trimIndent()
        val songs = parseQqSearch(body)
        assertEquals(2, songs.size)
        assertEquals("abc123", songs[0].mid)
        assertEquals(240, songs[1].intervalSeconds)
    }

    @Test
    fun qqLyricDecodesBase64AndEntities() {
        val raw = "[00:01.00]Rock &apos;n&apos; Roll"
        val encoded = Base64.encode(raw.encodeToByteArray())
        val body = """{"retcode":0,"lyric":"$encoded"}"""
        assertEquals("[00:01.00]Rock 'n' Roll", extractQqLyric(body))
    }

    @Test
    fun lyricsOvhExtractsPlainLyrics() {
        val body = """{"lyrics":"Line one\r\nLine two"}"""
        assertEquals("Line one\nLine two", extractLyricsOvh(body))
        assertNull(extractLyricsOvh("""{"error":"No lyrics found"}"""))
    }

    @Test
    fun chartLyricsExtractsCdataAndRejectsEmpty() {
        val body = "<SearchLyricDirectResult><Lyric><![CDATA[Hello &amp; goodbye]]></Lyric></SearchLyricDirectResult>"
        assertEquals("Hello & goodbye", extractChartLyrics(body))
        assertNull(extractChartLyrics("<Lyric>No lyrics found</Lyric>"))
    }

    @Test
    fun repositoryPrefersTimedResultOverPlainFallback() = runBlocking {
        val plain = fakeProvider("Plain", "Just plain words")
        val timed = fakeProvider("Timed", "[00:01.00]Timed line")
        val repository = SharedLyricsRepository(listOf(plain, timed), perProviderTimeoutMs = 1_000)
        val result = repository.fetch("Title", "Artist", 200)
        assertNotNull(result)
        assertEquals("Timed", result.source)
        assertEquals("[00:01.00]Timed line", result.text)
    }

    @Test
    fun repositoryFallsBackToPlainWhenNothingTimed() = runBlocking {
        val plain = fakeProvider("Plain", "Just plain words")
        val failing = object : SharedLyricsProvider {
            override val name = "Failing"
            override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
                Result.failure(IllegalStateException("offline"))
        }
        val repository = SharedLyricsRepository(listOf(failing, plain), perProviderTimeoutMs = 1_000)
        val result = repository.fetch("Title", "Artist", 200)
        assertNotNull(result)
        assertEquals("Plain", result.source)
        assertEquals("Just plain words", result.text)
    }

    @Test
    fun defaultProvidersCoverEveryOpenSource() {
        val names = SharedLyricsRepository.defaultProviders.map { it.name }
        assertTrue(names.containsAll(listOf("LRCLIB", "KuGou", "NetEase", "QQ Music", "Lyrics.ovh", "ChartLyrics")))
        assertEquals(6, names.size)
        assertTrue(SharedLyricsRepository.defaultProviders.any { it === LrcLibProvider })
        assertTrue(SharedLyricsRepository.defaultProviders.any { it === ChartLyricsProvider })
        assertTrue(SharedLyricsRepository.defaultProviders.any { it === NetEaseLyricsProvider })
        assertTrue(SharedLyricsRepository.defaultProviders.any { it === QqMusicLyricsProvider })
    }

    @Test
    fun httpJsonParserIsLenient() {
        val element = LyricsHttp.parseJson("""{"result":{"songs":[]}}""")
        assertTrue(element.toString().contains("songs"))
    }

    private fun fakeProvider(name: String, text: String) = object : SharedLyricsProvider {
        override val name: String = name
        override suspend fun getLyrics(
            title: String,
            artist: String,
            durationSeconds: Int,
            album: String?,
        ): Result<String> = Result.success(text)
    }
}
