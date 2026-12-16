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

package com.mocharealm.accompanist.lyrics.ui.internal.scene

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.ui.preparation.prepareLyrics
import com.mocharealm.accompanist.lyrics.ui.profile.LyricsProfile

/** Layout invalidation inputs. Paint color and playback never invalidate text geometry. */
internal data class LyricsLayoutRequest(
    val lyrics: SyncedLyrics,
    val profiles: List<LyricsProfile>,
    val measurer: TextMeasurer,
    val normalStyle: TextStyle,
    val accompanimentStyle: TextStyle,
    val phoneticStyle: TextStyle,
    val width: Float,
    val density: Density,
    val direction: LayoutDirection,
) {
    fun prepare() = prepareLyrics(
        lyrics, profiles, measurer, normalStyle, accompanimentStyle, phoneticStyle,
        width, density.density, true, fontScale = density.fontScale,
    )
}
