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

package com.mocharealm.accompanist.lyrics.ui.internal.diagnostics

/**
 * Android/JVM implementation for the vendored Accompanist lyrics UI.
 *
 * The upstream source is Kotlin Multiplatform and declares these as expect
 * functions. M3-Play is a regular Android module, so expect/actual cannot be
 * compiled here. Diagnostics are intentionally no-op in the Android app.
 */
internal fun lyricsTraceEnabled(): Boolean = false

internal fun beginLyricsTrace(name: String) = Unit

internal fun endLyricsTrace() = Unit

internal inline fun <T> traceLyrics(name: String, block: () -> T): T {
    if (!lyricsTraceEnabled()) return block()
    beginLyricsTrace(name)
    try {
        return block()
    } finally {
        endLyricsTrace()
    }
}
