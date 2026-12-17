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
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import com.jay.m3play.ui.screens.Screens

/** Shared screen and sheet transitions. */
object AppMotion {
    fun sheetEnter(): EnterTransition =
        slideInVertically(tween(420, easing = ExpressiveMotion.EmphasizedDecelerate)) { it / 10 } +
            fadeIn(tween(300, easing = ExpressiveMotion.EmphasizedDecelerate))

    fun sheetExit(): ExitTransition =
        slideOutVertically(tween(300, easing = ExpressiveMotion.EmphasizedAccelerate)) { it / 10 } +
            fadeOut(tween(220, easing = ExpressiveMotion.EmphasizedAccelerate))
}

// Glossy-Dsp screen motion curves.
private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

// Same durations, offsets and curves as Glossy-Dsp.
private val enterSpec = tween<Float>(durationMillis = 360, easing = EmphasizedDecelerate)
private val enterSlideSpec = tween<IntOffset>(durationMillis = 360, easing = EmphasizedDecelerate)
private val exitSpec = tween<Float>(durationMillis = 280, easing = FastOutLinearInEasing)
private val exitSlideSpec = tween<IntOffset>(durationMillis = 300, easing = EmphasizedAccelerate)

private val routeIndexMap =
    Screens.MainScreens.mapIndexed { index, screen -> screen.route to index }.toMap()

private fun routeIndex(route: String?): Int = routeIndexMap[route] ?: -1

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnterTransition(
    isBack: Boolean = false,
): EnterTransition {
    val currentRouteIndex = routeIndex(targetState.destination.route)
    val previousRouteIndex = routeIndex(initialState.destination.route)

    if (isBack) {
        return if (previousRouteIndex != -1 && previousRouteIndex < currentRouteIndex) {
            slideInHorizontally(enterSlideSpec) { it / 5 } +
                fadeIn(enterSpec) +
                scaleIn(initialScale = 0.96f, animationSpec = enterSpec)
        } else {
            slideInHorizontally(enterSlideSpec) { -it / 5 } +
                fadeIn(enterSpec) +
                scaleIn(initialScale = 0.96f, animationSpec = enterSpec)
        }
    }

    return if (currentRouteIndex == -1 || currentRouteIndex > previousRouteIndex) {
        slideInHorizontally(enterSlideSpec) { it / 5 } +
            fadeIn(enterSpec) +
            scaleIn(initialScale = 0.96f, animationSpec = enterSpec)
    } else {
        slideInHorizontally(enterSlideSpec) { -it / 5 } +
            fadeIn(enterSpec) +
            scaleIn(initialScale = 0.96f, animationSpec = enterSpec)
    }
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExitTransition(
    isBack: Boolean = false,
): ExitTransition {
    val currentRouteIndex = routeIndex(initialState.destination.route)
    val targetRouteIndex = routeIndex(targetState.destination.route)

    if (isBack) {
        return if (currentRouteIndex != -1 && currentRouteIndex < targetRouteIndex) {
            slideOutHorizontally(exitSlideSpec) { -it / 5 } +
                fadeOut(exitSpec) +
                scaleOut(targetScale = 0.96f, animationSpec = exitSpec)
        } else {
            slideOutHorizontally(exitSlideSpec) { it / 5 } +
                fadeOut(exitSpec) +
                scaleOut(targetScale = 0.96f, animationSpec = exitSpec)
        }
    }

    return if (targetRouteIndex == -1 || targetRouteIndex > currentRouteIndex) {
        slideOutHorizontally(exitSlideSpec) { -it / 5 } +
            fadeOut(exitSpec) +
            scaleOut(targetScale = 0.96f, animationSpec = exitSpec)
    } else {
        slideOutHorizontally(exitSlideSpec) { it / 5 } +
            fadeOut(exitSpec) +
            scaleOut(targetScale = 0.96f, animationSpec = exitSpec)
    }
}
