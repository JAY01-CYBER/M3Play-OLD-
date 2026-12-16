/*
 * Copyright 2026 Accompanist contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.mocharealm.accompanist.lyrics.core.exporter

import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.core.utils.toTimeFormattedString

/**
 * Exporter for the Enhanced LRC format.
 *
 * It converts [SyncedLyrics] back into a string representation in the Enhanced LRC format.
 * - Supports ID3 tags (`[ti:...]`, `[ar:...]`).
 * - Supports standard line timestamps `[mm:ss.xx]`.
 * - Supports syllable timing `<mm:ss.xx>`.
 * - Supports background lines `[bg:...]`.
 * - Supports translations as separate lines with the same timestamp.
 */
object EnhancedLrcExporter : ILyricsExporter {
    /**
     * Exports the given [SyncedLyrics] to a LRC formatted string.
     *
     * @param lyrics The [SyncedLyrics] object to export.
     * @return A string containing the LRC formatted lyrics.
     */
    override fun export(lyrics: SyncedLyrics): String {
        if (lyrics.lines.isEmpty()) return ""

        val builder = StringBuilder()

        if (lyrics.title.isNotBlank()) {
            builder.appendLine("[ti:${lyrics.title}]")
        }
        if (!lyrics.artists.isNullOrEmpty() && lyrics.artists.all { it.name.isNotBlank() }) {
            builder.appendLine(
                "[ar:${lyrics.artists.joinToString("/") { it.name }}]"
            )
        }

        lyrics.lines.forEach { line ->
            val timeTag = "[${line.start.toTimeFormattedString()}]"

            when (line) {
                is SyncedLine -> {
                    builder.appendLine("$timeTag${line.content}")
                    line.translation?.let { builder.appendLine("$timeTag$it") }
                }

                is KaraokeLine -> {
                    // Export Main Line with syllable timing
                    val syllablesStr = line.syllables.joinToString("") { s ->
                        "<${s.start.toTimeFormattedString()}>${s.content}"
                    } + "<${line.end.toTimeFormattedString()}>"
                    
                    builder.appendLine("$timeTag$syllablesStr")
                    line.translation?.let { builder.appendLine("$timeTag$it") }
                    
                    if (line is KaraokeLine.MainKaraokeLine) {
                        line.accompanimentLines?.forEach { bgLine ->
                            val bgSyllablesStr = bgLine.syllables.joinToString("") { s ->
                                "<${s.start.toTimeFormattedString()}>${s.content}"
                            } + "<${bgLine.end.toTimeFormattedString()}>"
                            
                            builder.appendLine("[bg:$bgSyllablesStr]")
                            
                            bgLine.translation?.let { trans ->
                                builder.appendLine("[bg:<${bgLine.start.toTimeFormattedString()}>$trans<${bgLine.end.toTimeFormattedString()}>]")
                            }
                        }
                    }
                }
            }
        }

        return builder.toString()
    }
}
