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

class PreparedLyrics internal constructor(val lines: List<PreparedLine?>) {
    internal val allLines = buildList {
        val seen = mutableSetOf<PreparedLine>()
        fun append(line: PreparedLine) {
            if (!seen.add(line)) return
            add(line)
            line.before.forEach(::append)
            line.after.forEach(::append)
        }
        lines.filterNotNull().forEach(::append)
    }
    internal val embeddedLines = allLines.flatMap { it.before + it.after }.toSet()
    internal val rows = allLines.flatMap { it.rows }.filter { it.animated }

    private val fontLayouts =
        buildSet {
                for (line in allLines) {
                    line.translation?.let(::add)
                    line.phonetic?.let(::add)
                    for (run in line.runs) for (group in run.groups) for (unit in group.units) {
                        add(unit.text.layout)
                        unit.phonetic?.let(::add)
                    }
                }
            }
            .toList()

    internal fun hasStaleFonts(): Boolean {
        for (index in fontLayouts.indices) {
            if (fontLayouts[index].multiParagraph.intrinsics.hasStaleResolvedFonts) return true
        }
        return false
    }
}
