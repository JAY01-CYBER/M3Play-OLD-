/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Midnight Stage design tokens for the album, playlist and settings surfaces.
 *
 * Structure stays constant (24dp radii, generous spacing, glass chrome) while every
 * colour role comes from the active Material 3 Expressive scheme, so the stage picks
 * up the palette derived from album artwork instead of a fixed accent.
 */
@Immutable
data class StagePalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val heading: Color,
    val accent: Color,
    val onAccent: Color,
    val accentGlow: Color,
    val glass: Color,
    val glassBorder: Color,
)

/** Resolves the stage palette from the active Material 3 Expressive colour scheme. */
@Composable
fun stagePalette(): StagePalette {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    return StagePalette(
        isDark = isDark,
        background = scheme.surface,
        surface = scheme.surfaceContainerLow,
        surfaceRaised = scheme.surfaceContainerHigh,
        outline = scheme.outlineVariant,
        textPrimary = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
        heading = scheme.onSurface,
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
        accentGlow = scheme.primary,
        glass = scheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.82f else 0.88f),
        glassBorder = scheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.7f),
    )
}

object StageSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 28.dp
}

object StageRadius {
    val hero = 24.dp
    val card = 24.dp
    val tile = 12.dp
    val overlay = 12.dp
}
