/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Motion specs matching the official Material 3 Expressive motion scheme:
 * spatial motion uses spring physics (damping 0.6–0.8, stiffness 200–800)
 * and effects motion uses short eased tweens.
 */
object ExpressiveMotion {
    /** Emphasized decelerate curve from Material 3 motion tokens. */
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Emphasized accelerate curve from Material 3 motion tokens. */
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    /** Standard emphasized easing used for shared-axis and sheet movement. */
    val FluidEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f)

    fun <T> fastSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> slowSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> pressSpatial(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> defaultEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 200, easing = FluidEasing)

    fun <T> fastEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 150, easing = FluidEasing)

    fun <T> slowEffects(): FiniteAnimationSpec<T> =
        tween(durationMillis = 300, easing = FluidEasing)
}
