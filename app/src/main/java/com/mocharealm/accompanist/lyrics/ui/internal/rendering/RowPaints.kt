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

package com.mocharealm.accompanist.lyrics.ui.internal.rendering

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*

/** Color-dependent paints are cached; playback selects a shadow without allocating one. */
internal class RowPaints(color: Color) {
    val shadows =
        Array(65) { index ->
            val strength = index / 64f
            Shadow(color.copy(alpha = color.alpha * 0.4f * strength), Offset.Zero, 10f * strength)
        }
    val blurEffects =
        Array<RenderEffect?>(65) {
            if (it == 0) null else BlurEffect(10f * it / 64f, 10f * it / 64f, TileMode.Decal)
        }
    val phoneticColor = color.copy(alpha = color.alpha * 0.4f)
    val debugStroke = Stroke(1f)
}
