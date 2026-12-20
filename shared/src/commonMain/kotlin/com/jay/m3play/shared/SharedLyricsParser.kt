/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.shared

import com.mocharealm.accompanist.lyrics.core.model.ISyncedLine
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.core.model.synced.UncheckedSyncedLine
import com.mocharealm.accompanist.lyrics.core.parser.AutoParser

data class SharedLyrics(
    val text: String,
    val source: String,
)

data class SharedLyricWord(
    val text: String,
    val startMs: Int,
    val endMs: Int,
)

data class SharedLyricLine(
    val text: String,
    val translation: String?,
    val startMs: Int,
    val endMs: Int,
    val words: List<SharedLyricWord>,
)

object SharedLyricsParser {
    private val parser = AutoParser()
    private val qrcLineRegex = Regex("""^\[(\d+),(\d+)](.*)$""")
    private val qrcWordRegex = Regex("""([^()]*)\((\d+),(\d+)\)""")
    private val lrcLineRegex = Regex("""^\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?](.*)$""")
    private val lrcMetaRegex = Regex("""^\[(ti|ar|al|by|offset|re|ve|length|au):.*]$""", RegexOption.IGNORE_CASE)

    fun parse(content: String): List<SharedLyricLine> {
        val cleaned = content.removePrefix("\uFEFF").trim()
        if (cleaned.isEmpty()) return emptyList()

        if (isQrc(cleaned)) {
            val qrc = parseQrc(cleaned)
            if (qrc.isNotEmpty()) return qrc
        }

        val parsed = runCatching { parser.parse(cleaned) }.getOrNull()?.lines.orEmpty()
        val mapped = parsed.mapNotNull(::toSharedLine)
        if (mapped.isNotEmpty()) return mapped

        return parsePlainLrc(cleaned)
    }

    fun isTimed(lines: List<SharedLyricLine>): Boolean = lines.any { it.startMs > 0 || it.words.isNotEmpty() }

    fun hasWordTimings(lines: List<SharedLyricLine>): Boolean = lines.any { it.words.isNotEmpty() }

    private fun toSharedLine(line: ISyncedLine): SharedLyricLine? = when (line) {
        is KaraokeLine -> {
            val text = line.syllables.joinToString("") { it.content }.trim()
            if (text.isEmpty()) {
                null
            } else {
                val words = line.syllables
                    .filter { it.content.isNotBlank() }
                    .map { SharedLyricWord(it.content, it.start, it.end.coerceAtLeast(it.start)) }
                    .toMutableList()
                for (index in words.indices) {
                    val word = words[index]
                    if (word.endMs <= word.startMs) {
                        val nextStart = words.getOrNull(index + 1)?.startMs
                        val end = when {
                            nextStart != null && nextStart > word.startMs -> nextStart
                            line.end > word.startMs -> line.end
                            else -> word.startMs + 400
                        }
                        words[index] = word.copy(endMs = end)
                    }
                }
                SharedLyricLine(
                    text = text,
                    translation = line.translation?.takeIf { it.isNotBlank() },
                    startMs = line.start,
                    endMs = line.end,
                    words = words,
                )
            }
        }
        is SyncedLine -> line.content.takeIf { it.isNotBlank() }?.let {
            SharedLyricLine(it.trim(), line.translation?.takeIf { t -> t.isNotBlank() }, line.start, line.end, emptyList())
        }
        is UncheckedSyncedLine -> line.content.takeIf { it.isNotBlank() }?.let {
            SharedLyricLine(it.trim(), line.translation?.takeIf { t -> t.isNotBlank() }, line.start, line.end, emptyList())
        }
        else -> null
    }

    private fun isQrc(content: String): Boolean = content.lineSequence().any { raw ->
        val line = raw.trim()
        val match = qrcLineRegex.matchEntire(line) ?: return@any false
        qrcWordRegex.containsMatchIn(match.groupValues[3])
    }

    /** Parse QQ Music QRC: `[lineStartMs,lineDurationMs]word(startMs,durationMs)word(startMs,durationMs)`. */
    fun parseQrc(content: String): List<SharedLyricLine> {
        val result = mutableListOf<SharedLyricLine>()
        for (raw in content.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty() || lrcMetaRegex.matches(line)) continue
            val match = qrcLineRegex.matchEntire(line) ?: continue
            val lineStart = match.groupValues[1].toIntOrNull() ?: continue
            val lineDuration = match.groupValues[2].toIntOrNull() ?: 0
            val body = match.groupValues[3]

            val words = mutableListOf<SharedLyricWord>()
            val textBuilder = StringBuilder()
            var cursor = 0
            while (cursor < body.length) {
                val wordMatch = qrcWordRegex.find(body, cursor)
                if (wordMatch == null) {
                    textBuilder.append(body.substring(cursor))
                    break
                }
                if (wordMatch.range.first > cursor) {
                    textBuilder.append(body.substring(cursor, wordMatch.range.first))
                }
                val wordText = wordMatch.groupValues[1]
                val start = wordMatch.groupValues[2].toIntOrNull() ?: lineStart
                val duration = wordMatch.groupValues[3].toIntOrNull() ?: 0
                textBuilder.append(wordText)
                if (wordText.isNotBlank()) {
                    words += SharedLyricWord(wordText, start, start + duration.coerceAtLeast(0))
                }
                cursor = wordMatch.range.last + 1
            }

            val text = textBuilder.toString().trim()
            if (text.isEmpty()) continue
            val lineEnd = maxOf(
                lineStart + lineDuration,
                words.maxOfOrNull { it.endMs } ?: lineStart,
            )
            result += SharedLyricLine(text, null, lineStart, lineEnd, words)
        }
        return result.sortedBy { it.startMs }
    }

    /** Fallback for plain or simple LRC when the rich parser does not recognise the input. */
    private fun parsePlainLrc(content: String): List<SharedLyricLine> {
        val result = mutableListOf<SharedLyricLine>()
        for (raw in content.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (lrcMetaRegex.matches(line)) continue

            val match = lrcLineRegex.matchEntire(line)
            if (match == null) {
                result += SharedLyricLine(line, null, 0, 0, emptyList())
                continue
            }
            val minutes = match.groupValues[1].toIntOrNull() ?: continue
            val seconds = match.groupValues[2].toIntOrNull() ?: continue
            val fraction = match.groupValues[3]
            val millis = when (fraction.length) {
                0 -> 0
                1 -> fraction.toInt() * 100
                2 -> fraction.toInt() * 10
                else -> fraction.take(3).toInt()
            }
            val start = ((minutes * 60 + seconds) * 1000L + millis).toInt()
            val text = match.groupValues[4].trim()
            if (text.isNotEmpty()) result += SharedLyricLine(text, null, start, 0, emptyList())
        }
        return result.mapIndexed { index, line ->
            if (line.endMs == 0 && line.startMs > 0) {
                val nextStart = result.getOrNull(index + 1)?.startMs?.takeIf { it > line.startMs }
                line.copy(endMs = nextStart ?: (line.startMs + 4000))
            } else {
                line
            }
        }
    }
}
