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
 * One warm amber accent on calm neutrals, artwork-first composition and generous
 * 24dp radii. The dark palette is the cinematic stage; light themes reuse the
 * same system on warm ivory neutrals with a darker amber for readable contrast.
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

private val MidnightStagePalette = StagePalette(
    isDark = true,
    background = Color(0xFF0B0D12),
    surface = Color(0xFF12151D),
    surfaceRaised = Color(0xFF1B1F2B),
    outline = Color(0xFF2A3040),
    textPrimary = Color(0xFFF2F4F8),
    textSecondary = Color(0xFFA8AFBF),
    heading = Color(0xFFFFFFFF),
    accent = Color(0xFFFFC53D),
    onAccent = Color(0xFF1A1200),
    accentGlow = Color(0xFFFFC53D),
    glass = Color(0xCC1B1F2B),
    glassBorder = Color(0x2EFFFFFF),
)

private val DaylightStagePalette = StagePalette(
    isDark = false,
    background = Color(0xFFF8F5EF),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFF0EBE2),
    outline = Color(0xFFE2DACB),
    textPrimary = Color(0xFF17181C),
    textSecondary = Color(0xFF5B5F6B),
    heading = Color(0xFF111216),
    accent = Color(0xFF8F5D00),
    onAccent = Color(0xFFFFFFFF),
    accentGlow = Color(0xFFFFC53D),
    glass = Color(0xE6FFFFFF),
    glassBorder = Color(0x1F000000),
)

/** Resolves the stage palette from the active app theme so light, dark and dynamic color all work. */
@Composable
fun stagePalette(): StagePalette =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) MidnightStagePalette else DaylightStagePalette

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
