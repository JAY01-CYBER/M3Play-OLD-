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

package com.mocharealm.accompanist.lyrics.ui.internal.effects

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp

// Alignment lines propagate through Columns/Boxes with their placement offsets. They describe
// retained drawing space, independently of the shrinking height consumed by list layout.
internal val LyricsVisualTop = HorizontalAlignmentLine(::minOf)
internal val LyricsVisualBottom = HorizontalAlignmentLine(::maxOf)

internal fun Modifier.lyricsVisualLayer(block: GraphicsLayerScope.() -> Unit): Modifier =
    layout { measurable, constraints ->
        val child = measurable.measure(constraints)
        val top =
            child[LyricsVisualTop].let { if (it == AlignmentLine.Unspecified) 0 else minOf(0, it) }
        val bottom =
            child[LyricsVisualBottom].let {
                if (it == AlignmentLine.Unspecified) child.height else maxOf(child.height, it)
            }
        // Three times the reveal blur radius, outside the retained unscaled drawing bounds.
        val visualOutsets =
            LayerOutsets(
                left = 24.dp,
                top = (-top).toDp() + 24.dp,
                right = 24.dp,
                bottom = (bottom - child.height).toDp() + 24.dp,
            )
        layout(child.width, child.height) {
            child.placeWithLayer(0, 0) {
                block()
                clip = false
                outsets = visualOutsets
            }
        }
    }
