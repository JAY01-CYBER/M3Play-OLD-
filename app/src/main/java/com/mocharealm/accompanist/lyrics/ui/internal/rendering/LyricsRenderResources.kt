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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLine
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLyrics
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedRow

/** Fully prepared on a worker and retained above lazy items for one rendering host. */
internal class LyricsRenderResources(
    prepared: PreparedLyrics,
    val color: Color,
    density: Density,
    direction: LayoutDirection,
) {
    private val rasters = prepared.allLines.associateWith {
        prepareLineRaster(it, color, density, direction)
    }
    private val rows = prepared.allLines.flatMap { it.rows }.associateWith { RowRenderState(it) }

    fun raster(line: PreparedLine): PreparedLineRaster = rasters.getValue(line)
    fun row(row: PreparedRow): RowRenderState = rows.getValue(row)
}
