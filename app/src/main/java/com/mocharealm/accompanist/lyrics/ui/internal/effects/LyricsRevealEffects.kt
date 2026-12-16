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

import androidx.compose.animation.core.spring

internal val LyricsRevealSpring =
    spring<Float>(dampingRatio = 1f, stiffness = 180f, visibilityThreshold = 0.001f)

internal fun revealScale(progress: Float) = 0.8f + 0.2f * progress.coerceIn(0f, 1f)

internal fun revealAlpha(progress: Float) = (progress / 0.65f).coerceIn(0f, 1f)

internal fun revealBlurIndex(progress: Float) = ((1f - progress.coerceIn(0f, 1f)) * 64f).toInt()

