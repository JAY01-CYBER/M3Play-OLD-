/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Material 3 Expressive type scale.
 *
 * Uses the platform Roboto family and the emphasized weights from the
 * expressive scale: bold display/headline styles, medium titles and labels,
 * and regular body text. No single-weight custom font is forced on every style.
 */
private fun expressiveType(
    size: Int,
    height: Int,
    weight: FontWeight,
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = FontFamily.Default,
    fontSize = size.sp,
    lineHeight = height.sp,
    fontWeight = weight,
    letterSpacing = letterSpacing.sp,
)

val Typography = Typography(
    displayLarge = expressiveType(57, 64, FontWeight.Bold, -0.25),
    displayMedium = expressiveType(45, 52, FontWeight.Bold),
    displaySmall = expressiveType(36, 44, FontWeight.Bold),
    headlineLarge = expressiveType(32, 40, FontWeight.Bold),
    headlineMedium = expressiveType(28, 36, FontWeight.Bold),
    headlineSmall = expressiveType(24, 32, FontWeight.SemiBold),
    titleLarge = expressiveType(22, 28, FontWeight.SemiBold),
    titleMedium = expressiveType(16, 24, FontWeight.Medium, 0.15),
    titleSmall = expressiveType(14, 20, FontWeight.Medium, 0.1),
    bodyLarge = expressiveType(16, 24, FontWeight.Normal, 0.5),
    bodyMedium = expressiveType(14, 20, FontWeight.Normal, 0.25),
    bodySmall = expressiveType(12, 16, FontWeight.Normal, 0.4),
    labelLarge = expressiveType(14, 20, FontWeight.SemiBold, 0.1),
    labelMedium = expressiveType(12, 16, FontWeight.Medium, 0.5),
    labelSmall = expressiveType(11, 16, FontWeight.Medium, 0.5),
)
