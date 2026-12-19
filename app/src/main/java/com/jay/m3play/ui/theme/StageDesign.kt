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
 * Shared colour roles resolved from the active Material 3 Expressive scheme.
 * Every surface uses standard M3 tokens so light, dark and artwork-derived
 * dynamic colour schemes all stay consistent.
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
        glass = scheme.surfaceContainer,
        glassBorder = Color.Transparent,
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

/** Shape sizes aligned with the Material 3 Expressive shape scale in [AppShapes]. */
object StageRadius {
    val hero = 28.dp
    val card = 20.dp
    val tile = 12.dp
    val overlay = 12.dp
}
