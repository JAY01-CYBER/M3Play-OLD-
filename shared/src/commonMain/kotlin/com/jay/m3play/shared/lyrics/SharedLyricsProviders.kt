/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared.lyrics

import com.jay.kugou.KuGou
import com.jay.lrclib.LrcLib
import com.jay.m3play.shared.SharedLyrics
import com.jay.m3play.shared.SharedLyricsParser
import io.ktor.client.HttpClient
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodeURLPathPart
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

interface SharedLyricsProvider {
    val name: String
    suspend fun getLyrics(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String? = null,
    ): Result<String>
}

@OptIn(ExperimentalSerializationApi::class)
internal object LyricsHttp {
    val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    val client: HttpClient by lazy {
        HttpClient {
            expectSuccess = false
            install(ContentNegotiation) { json(json) }
            install(ContentEncoding) {
                gzip()
                deflate()
            }
        }
    }

    suspend fun getText(
        url: String,
        params: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): String {
        val response = client.get(url) {
            params.forEach { (key, value) -> parameter(key, value) }
            headers.forEach { (key, value) -> header(key, value) }
        }
        val body = response.bodyAsText()
        if (response.status != HttpStatusCode.OK) {
            throw IllegalStateException("HTTP ${response.status.value}")
        }
        return body
    }

    fun parseJson(text: String): JsonElement = json.parseToJsonElement(text)
}

private val browserHeaders = mapOf(
    "User-Agent" to "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36",
)

object LrcLibProvider : SharedLyricsProvider {
    override val name = "LRCLIB"
    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        LrcLib.getLyrics(title, artist, durationSeconds, album)
}

object KuGouProvider : SharedLyricsProvider {
    override val name = "KuGou"
    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        KuGou.getLyrics(title, artist, durationSeconds)
}

/** NetEase Cloud Music public lyric API, preferring word-timed YRC when available. */
object NetEaseLyricsProvider : SharedLyricsProvider {
    override val name = "NetEase"

    internal data class Song(val id: Long, val durationMs: Int)

    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        runCatching {
            val query = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" ")
            val searchBody = LyricsHttp.getText(
                url = "https://music.163.com/api/search/get/web",
                params = mapOf("s" to query, "type" to "1", "offset" to "0", "limit" to "5"),
                headers = browserHeaders + ("Referer" to "https://music.163.com/"),
            )
            val songs = parseNetEaseSearch(searchBody)
            val song = pickByDuration(songs, durationSeconds) { it.durationMs }
                ?: throw IllegalStateException("No NetEase match")
            val lyricBody = LyricsHttp.getText(
                url = "https://music.163.com/api/song/lyric/v1",
                params = mapOf(
                    "id" to song.id.toString(),
                    "cp" to "false",
                    "lv" to "0",
                    "kv" to "0",
                    "tv" to "0",
                    "rv" to "0",
                    "yv" to "0",
                    "ytv" to "0",
                    "yrv" to "0",
                ),
                headers = browserHeaders + ("Referer" to "https://music.163.com/"),
            )
            extractNetEaseLyrics(lyricBody)?.let { return@runCatching it }
            val legacyBody = LyricsHttp.getText(
                url = "https://music.163.com/api/song/lyric",
                params = mapOf("id" to song.id.toString(), "lv" to "-1", "kv" to "-1", "tv" to "-1"),
                headers = browserHeaders + ("Referer" to "https://music.163.com/"),
            )
            extractNetEaseLyrics(legacyBody) ?: throw IllegalStateException("Lyrics unavailable")
        }
}

internal fun parseNetEaseSearch(body: String): List<NetEaseLyricsProvider.Song> {
    val root = runCatching { LyricsHttp.parseJson(body).jsonObject }.getOrNull() ?: return emptyList()
    val songs = root["result"]?.jsonObject?.get("songs") as? JsonArray ?: return emptyList()
    return songs.mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        val id = obj["id"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: return@mapNotNull null
        val duration = obj["duration"]?.jsonPrimitive?.intOrNull ?: -1
        NetEaseLyricsProvider.Song(id, duration)
    }
}

internal fun extractNetEaseLyrics(body: String): String? {
    val root = runCatching { LyricsHttp.parseJson(body).jsonObject }.getOrNull() ?: return null
    val yrc = root["yrc"]?.jsonObject?.get("yrc")?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
    if (yrc.isNotBlank() && "[" in yrc) return yrc
    val lrc = root["lrc"]?.jsonObject?.get("lyric")?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
    return lrc.takeIf { it.isNotBlank() && it != "纯音乐，请欣赏" }
}

/** QQ Music public lyric API; returns QRC/LRC payload and decodes base64 responses. */
object QqMusicLyricsProvider : SharedLyricsProvider {
    override val name = "QQ Music"

    internal data class Song(val mid: String, val intervalSeconds: Int)

    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        runCatching {
            val query = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" ")
            val headers = browserHeaders + ("Referer" to "https://y.qq.com/")
            val searchBody = LyricsHttp.getText(
                url = "https://c.y.qq.com/soso/fcgi-bin/client_search_cp",
                params = mapOf("w" to query, "format" to "json", "p" to "1", "n" to "5"),
                headers = headers,
            )
            val songs = parseQqSearch(searchBody)
            val song = pickByDuration(songs, durationSeconds) { it.intervalSeconds * 1000 }
                ?: throw IllegalStateException("No QQ Music match")
            val lyricBody = LyricsHttp.getText(
                url = "https://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg",
                params = mapOf("songmid" to song.mid, "format" to "json", "nobase64" to "0"),
                headers = headers,
            )
            extractQqLyric(lyricBody) ?: throw IllegalStateException("Lyrics unavailable")
        }
}

internal fun parseQqSearch(body: String): List<QqMusicLyricsProvider.Song> {
    val root = runCatching { LyricsHttp.parseJson(body).jsonObject }.getOrNull() ?: return emptyList()
    val list = root["data"]?.jsonObject?.get("song")?.jsonObject?.get("list") as? JsonArray ?: return emptyList()
    return list.mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        val mid = (obj["songmid"] ?: obj["mid"])?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        if (mid.isBlank()) return@mapNotNull null
        val interval = obj["interval"]?.jsonPrimitive?.intOrNull ?: -1
        QqMusicLyricsProvider.Song(mid, interval)
    }
}

@OptIn(ExperimentalEncodingApi::class)
internal fun extractQqLyric(body: String): String? {
    val root = runCatching { LyricsHttp.parseJson(body).jsonObject }.getOrNull() ?: return null
    val raw = root["lyric"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: return null
    val decoded = runCatching { Base64.decode(raw).decodeToString() }.getOrNull() ?: raw
    return decoded
        .replace("&apos;", "'")
        .replace("&quot;", "\"")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&#39;", "'")
        .trim()
        .takeIf { it.isNotBlank() }
}

/** Lyrics.ovh free public API (plain text). */
object LyricsOvhProvider : SharedLyricsProvider {
    override val name = "Lyrics.ovh"
    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        runCatching {
            val url = "https://api.lyrics.ovh/v1/${artist.encodeURLPathPart()}/${title.encodeURLPathPart()}"
            val body = LyricsHttp.getText(url, headers = browserHeaders)
            extractLyricsOvh(body) ?: throw IllegalStateException("Lyrics unavailable")
        }
}

internal fun extractLyricsOvh(body: String): String? {
    val root = runCatching { LyricsHttp.parseJson(body).jsonObject }.getOrNull() ?: return null
    return root["lyrics"]?.jsonPrimitive?.contentOrNull
        ?.replace("\r\n", "\n")
        ?.trim()
        ?.takeIf { it.isNotBlank() }
}

/** ChartLyrics public API (plain text in XML). */
object ChartLyricsProvider : SharedLyricsProvider {
    override val name = "ChartLyrics"
    override suspend fun getLyrics(title: String, artist: String, durationSeconds: Int, album: String?): Result<String> =
        runCatching {
            val body = LyricsHttp.getText(
                url = "https://api.chartlyrics.com/apiv1.asmx/SearchLyricDirect",
                params = mapOf("artist" to artist, "song" to title),
                headers = browserHeaders,
            )
            extractChartLyrics(body) ?: throw IllegalStateException("Lyrics unavailable")
        }
}

internal fun extractChartLyrics(body: String): String? {
    val match = Regex("""<Lyric(?:\s[^>]*)?>([\s\S]*?)</Lyric>""").find(body) ?: return null
    val raw = match.groupValues[1]
        .removePrefix("<![CDATA[").removeSuffix("]]>")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&amp;", "&")
        .trim()
    return raw.takeIf { it.isNotBlank() && !it.contains("No lyrics found", ignoreCase = true) }
}

internal fun <T> pickByDuration(items: List<T>, durationSeconds: Int, durationMs: (T) -> Int): T? {
    if (items.isEmpty()) return null
    if (durationSeconds <= 0) return items.first()
    val target = durationSeconds * 1000
    return items.minByOrNull { item ->
        val d = durationMs(item)
        if (d <= 0) Int.MAX_VALUE else kotlin.math.abs(d - target)
    }?.takeIf { item ->
        val d = durationMs(item)
        d <= 0 || kotlin.math.abs(d - target) <= 15_000
    } ?: items.firstOrNull()
}

/** Ordered fallback across every open lyrics source, preferring synced/word-timed results. */
class SharedLyricsRepository(
    private val providers: List<SharedLyricsProvider> = defaultProviders,
    private val perProviderTimeoutMs: Long = 12_000,
) {
    suspend fun fetch(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String? = null,
    ): SharedLyrics? {
        var plain: SharedLyrics? = null
        for (provider in providers) {
            val text = withTimeoutOrNull(perProviderTimeoutMs) {
                provider.getLyrics(title, artist, durationSeconds, album).getOrNull()
            }?.trim()?.takeIf { it.isNotEmpty() } ?: continue
            val lines = SharedLyricsParser.parse(text)
            if (SharedLyricsParser.isTimed(lines)) {
                return SharedLyrics(text, provider.name)
            }
            if (plain == null) plain = SharedLyrics(text, provider.name)
        }
        return plain
    }

    suspend fun fetchAll(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String? = null,
        onResult: (SharedLyrics) -> Unit,
    ) {
        val seen = mutableSetOf<String>()
        for (provider in providers) {
            val text = withTimeoutOrNull(perProviderTimeoutMs) {
                provider.getLyrics(title, artist, durationSeconds, album).getOrNull()
            }?.trim()?.takeIf { it.isNotEmpty() } ?: continue
            if (seen.add(text)) onResult(SharedLyrics(text, provider.name))
        }
    }

    companion object {
        val defaultProviders: List<SharedLyricsProvider> = listOf(
            LrcLibProvider,
            KuGouProvider,
            NetEaseLyricsProvider,
            QqMusicLyricsProvider,
            LyricsOvhProvider,
            ChartLyricsProvider,
        )
    }
}
