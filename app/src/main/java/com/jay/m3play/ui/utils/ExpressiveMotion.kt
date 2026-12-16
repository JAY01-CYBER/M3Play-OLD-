/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Shared motion specs for the whole app.
 *
 * Spatial specs use softly damped springs so movement settles smoothly without
 * springy overshoot. Effects specs use short, eased tweens for colour and alpha.
 */
object ExpressiveMotion {
    /** Enters decelerate gently into rest. */
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Exits ease in softly before leaving. */
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    /** Long, fluid glide used for shared-axis and sheet movement. */
    val FluidEasing: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 420f)

    fun <T> fastSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.92f, stiffness = 720f)

    fun <T> slowSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 260f)

    /** Snappy but controlled response for press feedback. */
    fun <T> pressSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.78f, stiffness = 900f)

    fun <T> defaultEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 220, easing = FastOutSlowInEasing)

    fun <T> fastEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 140, easing = FastOutSlowInEasing)

    fun <T> slowEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 320, easing = FastOutSlowInEasing)
}
