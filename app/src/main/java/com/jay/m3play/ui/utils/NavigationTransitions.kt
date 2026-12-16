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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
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
        return slideIntoContainer(
            AnimatedContentTransitionScope.SlideDirection.End,
            ExpressiveMotion.defaultSpatial(),
        ) { it / 7 } +
            fadeIn(ExpressiveMotion.defaultEffects(), initialAlpha = 0.82f) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = ExpressiveMotion.defaultSpatial(),
            )
    }

    return slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.Start,
        ExpressiveMotion.defaultSpatial(),
    ) { it / 2 } +
        fadeIn(ExpressiveMotion.defaultEffects(), initialAlpha = 0.6f) +
        scaleIn(
            initialScale = 0.94f,
            animationSpec = ExpressiveMotion.defaultSpatial(),
        )
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitTransition(
    isBack: Boolean = false,
): ExitTransition {
    if (isPeerChange()) {
        return fadeOut(ExpressiveMotion.fastEffects())
    }

    if (isBack) {
        return slideOutOfContainer(
            AnimatedContentTransitionScope.SlideDirection.End,
            ExpressiveMotion.defaultSpatial(),
        ) { it / 7 } +
            fadeOut(ExpressiveMotion.defaultEffects(), targetAlpha = 0.9f) +
            scaleOut(
                targetScale = 0.96f,
                animationSpec = ExpressiveMotion.defaultSpatial(),
            )
    }

    return slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.Start,
        ExpressiveMotion.defaultSpatial(),
    ) { it / 4 } +
        fadeOut(ExpressiveMotion.fastEffects(), targetAlpha = 0.65f) +
        scaleOut(
            targetScale = 0.97f,
            animationSpec = ExpressiveMotion.fastSpatial(),
        )
}
