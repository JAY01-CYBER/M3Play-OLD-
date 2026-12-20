/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import com.jay.m3play.shared.lyrics.SharedLyricsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class M3PlayCore(
    private val repository: SharedLyricsRepository = SharedLyricsRepository(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Searches every shared provider (LRCLIB, KuGou, NetEase, QQ Music, Lyrics.ovh, ChartLyrics). */
    fun fetchLyrics(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String?,
        onResult: (SharedLyrics?, String?) -> Unit,
    ) {
        scope.launch {
            val lyrics = repository.fetch(title, artist, durationSeconds, album)
            if (lyrics != null) {
                onResult(lyrics, null)
            } else {
                onResult(null, "No lyrics found for \"$title\" by $artist.")
            }
        }
    }

    /** Collects every distinct lyrics result from all providers, in priority order. */
    fun fetchAllLyrics(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String?,
        onResult: (SharedLyrics) -> Unit,
        onComplete: (String?) -> Unit = {},
    ) {
        scope.launch {
            runCatching {
                repository.fetchAll(title, artist, durationSeconds, album, onResult)
            }.onFailure { error ->
                onComplete(error.message ?: "Lyrics lookup failed")
                return@launch
            }
            onComplete(null)
        }
    }

    /** Parses LRC, Enhanced LRC (word-level), YRC, QRC, KRC and TTML into lines with word timings. */
    fun parseLyrics(content: String): List<SharedLyricLine> = SharedLyricsParser.parse(content)
}
