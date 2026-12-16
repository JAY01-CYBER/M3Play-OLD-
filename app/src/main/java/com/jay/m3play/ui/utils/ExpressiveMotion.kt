/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme

/**
 * Shared Material 3 Expressive motion specs.
 *
 * Spatial specs use springs for size, position and shape changes.
 * Effects specs use fast, non-spatial easing for color and alpha changes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ExpressiveMotion {
    private val scheme = MotionScheme.expressive()

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = scheme.defaultSpatialSpec()
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = scheme.fastSpatialSpec()
    fun <T> slowSpatial(): FiniteAnimationSpec<T> = scheme.slowSpatialSpec()
    fun <T> defaultEffects(): FiniteAnimationSpec<T> = scheme.defaultEffectsSpec()
    fun <T> fastEffects(): FiniteAnimationSpec<T> = scheme.fastEffectsSpec()
    fun <T> slowEffects(): FiniteAnimationSpec<T> = scheme.slowEffectsSpec()
}
