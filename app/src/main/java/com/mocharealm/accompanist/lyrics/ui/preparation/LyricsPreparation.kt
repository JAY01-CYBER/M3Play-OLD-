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

package com.mocharealm.accompanist.lyrics.ui.preparation

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.ui.internal.preparation.prepareLyricsInternal
import com.mocharealm.accompanist.lyrics.ui.internal.preparation.prepareLyricsLineInternal
import com.mocharealm.accompanist.lyrics.ui.profile.LyricsProfile

/** Prepare a complete lyrics scene, including measured rows and nested accompaniment. */
fun prepareLyrics(
    lyrics: SyncedLyrics,
    profiles: List<LyricsProfile>,
    measurer: TextMeasurer,
    normalStyle: TextStyle,
    accompanimentStyle: TextStyle,
    phoneticStyle: TextStyle,
    width: Float,
    density: Float,
    showPhonetic: Boolean,
    fontScale: Float = 1f,
): PreparedLyrics =
    prepareLyricsInternal(
        lyrics,
        profiles,
        measurer,
        normalStyle,
        accompanimentStyle,
        phoneticStyle,
        width,
        density,
        showPhonetic,
        fontScale,
    )

/** Prepare one line for callers that own a line cache. */
fun prepareLyricsLine(
    line: KaraokeLine,
    profiles: List<LyricsProfile>,
    measurer: TextMeasurer,
    normalStyle: TextStyle,
    accompanimentStyle: TextStyle,
    phoneticStyle: TextStyle,
    width: Float,
    density: Float,
    showPhonetic: Boolean,
    animate: Boolean = true,
    fontScale: Float = 1f,
): PreparedLine =
    prepareLyricsLineInternal(
        line,
        profiles,
        measurer,
        normalStyle,
        accompanimentStyle,
        phoneticStyle,
        width,
        density,
        showPhonetic,
        animate,
        fontScale,
    )
