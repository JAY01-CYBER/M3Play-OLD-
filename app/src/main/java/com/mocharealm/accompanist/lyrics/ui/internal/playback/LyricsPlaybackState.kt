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

package com.mocharealm.accompanist.lyrics.ui.internal.playback

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLine
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLyrics
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedRow
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine

/** One playback owner per view; prepared geometry may be shared by independent clocks. */
internal class LyricsPlaybackState(prepared: PreparedLyrics) {
    private val rows = prepared.allLines.flatMap { it.rows }.associateWith { RowPlaybackState() }
    private val lines = prepared.allLines.associateWith {
        LinePlaybackState(it.source !is KaraokeLine.AccompanimentKaraokeLine)
    }

    fun row(row: PreparedRow): RowPlaybackState = rows.getValue(row)
    fun line(line: PreparedLine): LinePlaybackState = lines.getValue(line)
}

internal class RowPlaybackState {
    val time = mutableIntStateOf(Int.MIN_VALUE)
}

internal class LinePlaybackState(visible: Boolean) {
    val visible = mutableStateOf(visible)
}
