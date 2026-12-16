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

package com.mocharealm.accompanist.lyrics.ui.composable.lyrics

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Position of the focused item's top edge within the lyrics viewport. */
@Immutable
sealed interface LyricsAnchor {
    /** Distance from the top of the lyrics viewport, clamped to its height. */
    data class Fixed(val offset: Dp) : LyricsAnchor {
        init {
            require(offset.value.isFinite() && offset >= 0.dp)
        }
    }

    /** Fraction of the lyrics viewport height; 0.5 places the anchor at its center. */
    data class Fraction(val fraction: Float) : LyricsAnchor {
        init {
            require(fraction.isFinite() && fraction in 0f..1f)
        }
    }
}
