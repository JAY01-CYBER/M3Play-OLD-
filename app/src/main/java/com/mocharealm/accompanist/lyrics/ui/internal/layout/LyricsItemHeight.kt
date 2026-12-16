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

package com.mocharealm.accompanist.lyrics.ui.internal.layout

import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLine
import com.mocharealm.accompanist.lyrics.ui.internal.playback.LyricsPlaybackState

internal fun PreparedLine.settledHeight(
    playback: LyricsPlaybackState,
    translationShown: Boolean,
    phoneticShown: Boolean,
    density: Float,
    anticipateAccompaniment: Boolean = false,
    nested: Boolean = false,
): Float {
    if (nested && !playback.line(this).visible.value && !anticipateAccompaniment) return 0f
    var extent = height + if (nested) 16f * density else 0f
    if (!phoneticShown) for (row in rows) extent -= row.phoneticHeight
    if (translationShown) extent += translation?.size?.height ?: 0
    if (phoneticShown) extent += phonetic?.size?.height ?: 0
    if ((translationShown && translation != null) || (phoneticShown && phonetic != null))
        extent += 8f * density
    for (line in before) extent +=
        line.settledHeight(playback, translationShown, phoneticShown, density, anticipateAccompaniment, true)
    for (line in after) extent +=
        line.settledHeight(playback, translationShown, phoneticShown, density, anticipateAccompaniment, true)
    return extent
}
