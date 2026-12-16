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

import com.mocharealm.accompanist.lyrics.ui.internal.text.*

/** Profile-owned policy; easing and effect implementation remain in the renderer. */
data class ProfileGroupEffects(
    val scale: Boolean = false,
    val glow: Boolean = false,
    val lift: Boolean = true,
)

/** Shared identity means these drawables move together, independent of text segmentation. */
data class ProfileAnimationUnit(val start: Int, val end: Int)
