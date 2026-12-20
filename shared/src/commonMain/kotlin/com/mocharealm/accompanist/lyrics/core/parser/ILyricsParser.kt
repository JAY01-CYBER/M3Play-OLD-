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

package com.mocharealm.accompanist.lyrics.core.parser

import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics

interface ILyricsParser {
    /**
     * Determine if the parser can parse the lyrics.
     */
    fun canParse(content: String): Boolean

    /**
     * Parses a list of strings into SyncedLyrics.
     * Has a default implementation that joins the list and calls the String version of parse.
     *
     * @param lines The lines to parse.
     * @return The parsed SyncedLyrics.
     */
    fun parse(lines: List<String>): SyncedLyrics {
        return parse(lines.joinToString("\n"))
    }

    /**
     * Parses a single string into SyncedLyrics.
     * Has a default implementation that splits the string by newlines and calls the List version of parse.
     *
     * @param content The string content to parse.
     * @return The parsed SyncedLyrics.
     */
    fun parse(content: String): SyncedLyrics {
        // Default implementation: split String by newline into List<String>, then call the other parse method.
        return parse(content.split('\n'))
    }
}