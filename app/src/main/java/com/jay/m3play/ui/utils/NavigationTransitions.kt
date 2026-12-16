/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import com.jay.m3play.ui.screens.Screens

/** Material 3 Expressive push, pop and sheet transitions. */
object AppMotion {
    fun sheetEnter(): EnterTransition =
        slideInVertically(ExpressiveMotion.slowSpatial()) { it / 8 } +
            fadeIn(ExpressiveMotion.defaultEffects())

    fun sheetExit(): ExitTransition =
        slideOutVertically(ExpressiveMotion.fastSpatial()) { it / 8 } +
            fadeOut(ExpressiveMotion.fastEffects())
}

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
        return fadeIn(ExpressiveMotion.fastEffects())
    }

    if (isBack) {
        return slideInHorizontally(ExpressiveMotion.defaultSpatial()) { -it / 10 } +
            fadeIn(ExpressiveMotion.defaultEffects(), initialAlpha = 0.75f)
    }

    return slideInHorizontally(ExpressiveMotion.defaultSpatial()) { it / 5 } +
        fadeIn(ExpressiveMotion.defaultEffects(), initialAlpha = 0.7f)
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitTransition(
    isBack: Boolean = false,
): ExitTransition {
    if (isPeerChange()) {
        return fadeOut(ExpressiveMotion.fastEffects())
    }

    if (isBack) {
        return slideOutHorizontally(ExpressiveMotion.fastSpatial()) { it / 5 } +
            fadeOut(ExpressiveMotion.fastEffects(), targetAlpha = 0.85f)
    }

    return slideOutHorizontally(ExpressiveMotion.fastSpatial()) { -it / 10 } +
        fadeOut(ExpressiveMotion.fastEffects(), targetAlpha = 0.85f)
}
