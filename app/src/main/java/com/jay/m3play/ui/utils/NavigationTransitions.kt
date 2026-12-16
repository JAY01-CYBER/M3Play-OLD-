/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import com.jay.m3play.ui.screens.Screens

/** Material 3 Expressive push, pop and sheet transitions. */
object AppMotion {
    fun sheetEnter(): EnterTransition =
        slideInVertically(tween(420, easing = EmphasizedDecelerate)) { it / 10 } +
            fadeIn(tween(300, easing = EmphasizedDecelerate))

    fun sheetExit(): ExitTransition =
        slideOutVertically(tween(300, easing = EmphasizedAccelerate)) { it / 10 } +
            fadeOut(tween(220, easing = EmphasizedAccelerate))
}

/**
 * Smooth easing curves inspired by Material 3 Expressive motion.
 * Tween based specs avoid spring overshoot, so screen changes feel calm and steady.
 */
private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

private val pushEnterSpec = tween<IntOffset>(420, easing = EmphasizedDecelerate)
private val pushExitSpec = tween<IntOffset>(380, easing = EmphasizedDecelerate)
private val popEnterSpec = tween<IntOffset>(420, easing = EmphasizedDecelerate)
private val popExitSpec = tween<IntOffset>(360, easing = EmphasizedAccelerate)
private val fadeInSpec = tween<Float>(300, easing = EmphasizedDecelerate)
private val fadeOutSpec = tween<Float>(260, easing = EmphasizedAccelerate)
private val scaleEnterSpec = tween<Float>(420, easing = EmphasizedDecelerate)

private val mainRoutes = Screens.MainScreens.map { it.route }.toSet()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isPeerChange(): Boolean {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return (from in mainRoutes && to in mainRoutes) ||
        (from?.startsWith("search/") == true && to?.startsWith("search/") == true)
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnterTransition(
    isBack: Boolean = false,
): EnterTransition {
    if (isPeerChange()) {
        return fadeIn(tween(220, easing = EmphasizedDecelerate))
    }

    if (isBack) {
        return slideInHorizontally(popEnterSpec) { -it / 6 } +
            fadeIn(fadeInSpec, initialAlpha = 0.6f)
    }

    return slideInHorizontally(pushEnterSpec) { it / 4 } +
        scaleIn(scaleEnterSpec, initialScale = 0.96f) +
        fadeIn(fadeInSpec, initialAlpha = 0.5f)
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitTransition(
    isBack: Boolean = false,
): ExitTransition {
    if (isPeerChange()) {
        return fadeOut(tween(180, easing = EmphasizedAccelerate))
    }

    if (isBack) {
        return slideOutHorizontally(popExitSpec) { it / 3 } +
            fadeOut(fadeOutSpec, targetAlpha = 0f)
    }

    return slideOutHorizontally(pushExitSpec) { -it / 8 } +
        fadeOut(fadeOutSpec, targetAlpha = 0f)
}
