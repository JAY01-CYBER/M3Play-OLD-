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

package com.mocharealm.accompanist.lyrics.ui.profile

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import com.mocharealm.accompanist.lyrics.ui.internal.text.*

data class ProfileTiming(
    val start: Int,
    val end: Int,
    val left: Float,
    val right: Float,
    val sourceRange: TextRange? = null,
)

/** A drawable slice of a shaped layout, with source timing retained. */
data class ProfileTextUnit(
    val layout: TextLayoutResult,
    val left: Float,
    val right: Float,
    val start: Int,
    val end: Int,
    val phonetic: String? = null,
    val timing: List<ProfileTiming> = listOf(ProfileTiming(start, end, 0f, right - left)),
    val sourceStart: Int = start,
    val breakBefore: Boolean = false,
    val animation: ProfileAnimationUnit = ProfileAnimationUnit(sourceStart, end),
    /** UTF-16 range in [layout], used only during preparation; never a clipping rectangle. */
    val sourceRange: TextRange? = null,
) {
    val width = right - left
    val height = layout.size.height.toFloat()
    val baseline = layout.firstBaseline
}
