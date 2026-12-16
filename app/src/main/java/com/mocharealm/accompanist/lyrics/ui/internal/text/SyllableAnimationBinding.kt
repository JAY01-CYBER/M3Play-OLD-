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

package com.mocharealm.accompanist.lyrics.ui.internal.text

import com.mocharealm.accompanist.lyrics.ui.preparation.MeasuredLyricsLine
import com.mocharealm.accompanist.lyrics.ui.profile.ProfileTextUnit

internal fun bindSyllableAnimations(line: MeasuredLyricsLine, units: List<ProfileTextUnit>) =
    units.map { unit ->
        val source = line.sourceFor(unit.start, unit.end)
        if (source == null) unit
        else unit.copy(animation = source.animation, sourceStart = source.source.start)
    }
