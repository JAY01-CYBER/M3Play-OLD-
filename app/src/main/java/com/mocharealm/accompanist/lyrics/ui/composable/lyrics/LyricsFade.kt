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

/** Fade length measured inward from a viewport edge. Zero disables that edge's fade. */
@Immutable
sealed interface LyricsFade {
    data class Fixed(val length: Dp) : LyricsFade {
        init { require(length.value.isFinite() && length >= 0.dp) }
    }

    /** Fraction of the lyrics viewport height, e.g. 0.2 fades the bottom 20%. */
    data class Fraction(val fraction: Float) : LyricsFade {
        init { require(fraction.isFinite() && fraction in 0f..1f) }
    }

    /** Length equal to the anchor's distance from the top minus [inset], clamped to zero. */
    data class ToAnchor(val inset: Dp = 0.dp) : LyricsFade {
        init { require(inset.value.isFinite() && inset >= 0.dp) }
    }
}
