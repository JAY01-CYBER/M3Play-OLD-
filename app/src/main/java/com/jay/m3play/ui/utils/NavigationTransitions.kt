/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.utils

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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

/** Shared screen and sheet transitions tuned for calm, fluid motion. */
object AppMotion {
    fun sheetEnter(): EnterTransition =
        slideInVertically(tween(420, easing = ExpressiveMotion.EmphasizedDecelerate)) { it / 10 } +
            fadeIn(tween(300, easing = ExpressiveMotion.EmphasizedDecelerate))

    fun sheetExit(): ExitTransition =
        slideOutVertically(tween(300, easing = ExpressiveMotion.EmphasizedAccelerate)) { it / 10 } +
            fadeOut(tween(220, easing = ExpressiveMotion.EmphasizedAccelerate))
}

private val pushEnterSpec = tween<IntOffset>(400, easing = ExpressiveMotion.EmphasizedDecelerate)
private val pushExitSpec = tween<IntOffset>(360, easing = ExpressiveMotion.EmphasizedDecelerate)
private val popEnterSpec = tween<IntOffset>(400, easing = ExpressiveMotion.EmphasizedDecelerate)
private val popExitSpec = tween<IntOffset>(340, easing = ExpressiveMotion.EmphasizedAccelerate)
private val fadeInSpec = tween<Float>(280, easing = ExpressiveMotion.EmphasizedDecelerate)
private val fadeOutSpec = tween<Float>(240, easing = ExpressiveMotion.EmphasizedAccelerate)
private val scaleEnterSpec = tween<Float>(400, easing = ExpressiveMotion.FluidEasing)
private val peerEnterSpec = tween<IntOffset>(340, easing = ExpressiveMotion.FluidEasing)
private val peerExitSpec = tween<IntOffset>(280, easing = ExpressiveMotion.EmphasizedAccelerate)

private val mainRoutes = Screens.MainScreens.map { it.route }
private val mainRouteSet = mainRoutes.toSet()

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isMainPeerChange(): Boolean {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return from in mainRouteSet && to in mainRouteSet
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isSearchPeerChange(): Boolean {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return from?.startsWith("search/") == true && to?.startsWith("search/") == true
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabIsMovingForward(): Boolean {
    val fromIndex = mainRoutes.indexOf(initialState.destination.route)
    val toIndex = mainRoutes.indexOf(targetState.destination.route)
    return toIndex > fromIndex
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnterTransition(
    isBack: Boolean = false,
): EnterTransition {
    if (isMainPeerChange()) {
        val forward = tabIsMovingForward()
        return slideInHorizontally(peerEnterSpec) { if (forward) it / 7 else -it / 7 } +
            fadeIn(tween(240, easing = ExpressiveMotion.EmphasizedDecelerate), initialAlpha = 0.35f)
    }

    if (isSearchPeerChange()) {
        return fadeIn(tween(220, easing = ExpressiveMotion.EmphasizedDecelerate))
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
    if (isMainPeerChange()) {
        val forward = tabIsMovingForward()
        return slideOutHorizontally(peerExitSpec) { if (forward) -it / 10 else it / 10 } +
            fadeOut(tween(200, easing = ExpressiveMotion.EmphasizedAccelerate))
    }

    if (isSearchPeerChange()) {
        return fadeOut(tween(180, easing = ExpressiveMotion.EmphasizedAccelerate))
    }

    if (isBack) {
        return slideOutHorizontally(popExitSpec) { it / 3 } +
            fadeOut(fadeOutSpec, targetAlpha = 0f)
    }

    return slideOutHorizontally(pushExitSpec) { -it / 8 } +
        fadeOut(fadeOutSpec, targetAlpha = 0f)
}
