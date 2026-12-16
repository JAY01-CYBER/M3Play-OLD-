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

package com.mocharealm.accompanist.lyrics.ui.internal.scene

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.mocharealm.accompanist.lyrics.ui.preparation.PreparedLyrics
import com.mocharealm.accompanist.lyrics.ui.internal.rendering.LyricsRenderResources
import com.mocharealm.accompanist.lyrics.ui.internal.scene.LyricsLayoutRequest
import com.mocharealm.accompanist.lyrics.ui.internal.scene.LyricsScene
import com.mocharealm.accompanist.lyrics.ui.internal.scene.LyricsSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/** Shared lifecycle for full lyrics and standalone lines; no preparation happens in composition. */
@Composable
internal fun rememberLyricsScene(
    request: LyricsLayoutRequest,
    color: Color,
    currentPosition: () -> Int,
    preparedLyrics: PreparedLyrics? = null,
): LyricsScene? {
    val position by rememberUpdatedState(currentPosition)
    val layoutState = remember(request, preparedLyrics) { mutableStateOf<LyricsSession?>(null) }
    LaunchedEffect(layoutState) {
        while (isActive) {
            val session = withContext(Dispatchers.Default) {
                LyricsSession(request.lyrics, preparedLyrics ?: request.prepare())
            }
            layoutState.value = session
            // External geometry is caller-owned, including its font invalidation policy.
            if (preparedLyrics != null) return@LaunchedEffect
            snapshotFlow { session.lyrics.hasStaleFonts() }.first { it }
        }
    }
    val session = layoutState.value ?: return null
    val prepared = session.lyrics
    val timeline = session.timeline
    val items = session.items
    LaunchedEffect(timeline) {
        snapshotFlow { position() }.collect { timeline.update(it) }
    }
    val sceneState = remember(prepared, timeline) {
        mutableStateOf<LyricsScene?>(null)
    }
    // Keep the complete previous color variant attached while its replacement is prepared.
    LaunchedEffect(sceneState, color, request.density, request.direction) {
        val resources = withContext(Dispatchers.Default) {
            LyricsRenderResources(prepared, color, request.density, request.direction)
        }
        timeline.update(position())
        sceneState.value = LyricsScene(prepared, timeline, resources, items)
    }
    return sceneState.value
}
