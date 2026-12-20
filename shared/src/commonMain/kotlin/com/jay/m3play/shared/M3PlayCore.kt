/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import com.jay.kugou.KuGou
import com.jay.lrclib.LrcLib
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.core.model.synced.UncheckedSyncedLine
import com.mocharealm.accompanist.lyrics.core.parser.AutoParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

data class SharedLyrics(
    val text: String,
    val source: String,
)

data class SharedLyricLine(
    val text: String,
    val translation: String?,
    val startMs: Int,
    val endMs: Int,
)

class M3PlayCore {
    private val parser = AutoParser()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun fetchLyrics(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String?,
        onResult: (SharedLyrics?, String?) -> Unit,
    ) {
        scope.launch {
            val lrcLibText = LrcLib.getLyrics(title, artist, durationSeconds, album).getOrNull()
            if (lrcLibText != null) {
                onResult(SharedLyrics(lrcLibText, "LRCLIB"), null)
                return@launch
            }
            val kuGouText = KuGou.getLyrics(title, artist, durationSeconds).getOrNull()
            if (kuGouText != null) {
                onResult(SharedLyrics(kuGouText, "KuGou"), null)
            } else {
                onResult(null, "No lyrics found for \"$title\" by $artist.")
            }
        }
    }

    fun parseLyrics(content: String): List<SharedLyricLine> =
        parser.parse(content).lines.mapNotNull { line ->
            val text = when (line) {
                is SyncedLine -> line.content
                is UncheckedSyncedLine -> line.content
                is KaraokeLine -> line.syllables.joinToString("") { it.content }
                else -> return@mapNotNull null
            }
            val translation = when (line) {
                is SyncedLine -> line.translation
                is UncheckedSyncedLine -> line.translation
                is KaraokeLine -> line.translation
                else -> null
            }
            SharedLyricLine(text, translation, line.start, line.end)
        }
}
