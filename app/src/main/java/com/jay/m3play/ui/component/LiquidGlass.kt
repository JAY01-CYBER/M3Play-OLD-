/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jay.m3play.utils.CrashGuard

/**
 * Native Android glass capabilities. Blur uses RenderEffect (API 31+) through
 * Compose's blur modifier and the specular rim uses an AGSL RuntimeShader (API 33+).
 * When SeaGlass is rolled back by [CrashGuard] the glass helpers fall back to plain
 * Material surfaces so the app always opens with a readable UI.
 */
object LiquidGlassConfig {
    val blurSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val shaderSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val blurEnabled: Boolean
        get() = CrashGuard.glassEnabled && CrashGuard.gpuBackdropEnabled && blurSupported

    val shaderEnabled: Boolean
        get() = CrashGuard.glassEnabled && CrashGuard.gpuBackdropEnabled && shaderSupported
}

private const val LIQUID_GLASS_SHADER = """
uniform float2 uSize;
uniform float uSheen;
uniform float3 uTint;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / max(uSize, float2(1.0, 1.0));
    float band = fract(uv.x * 0.72 + uv.y * 0.58 + uSheen * 0.35);
    float sweep = smoothstep(0.68, 0.9, band) * (1.0 - smoothstep(0.9, 1.0, band));
    float2 edge = min(uv, 1.0 - uv);
    float rim = smoothstep(0.16, 0.0, min(edge.x, edge.y));
    float light = sweep * 0.2 + rim * (0.08 + uSheen * 0.12);
    float3 color = mix(uTint, float3(1.0, 1.0, 1.0), 0.6);
    return half4(half3(color * light), half(light));
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createGlassShader(tint: Color): RuntimeShader? = runCatching {
    RuntimeShader(LIQUID_GLASS_SHADER).apply {
        setFloatUniform("uTint", tint.red, tint.green, tint.blue)
    }
}.getOrNull()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun RuntimeShader.updateGlassUniforms(width: Float, height: Float, sheen: Float) {
    setFloatUniform("uSize", width, height)
    setFloatUniform("uSheen", sheen)
}

@Composable
fun rememberGlassShader(tint: Color, enabled: Boolean = true): RuntimeShader? {
    if (!enabled || !LiquidGlassConfig.shaderEnabled) return null
    return remember(tint) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            null
        } else {
            createGlassShader(tint)
        }
    }
}

private fun Outline.toPath(): Path = when (this) {
    is Outline.Rectangle -> Path().apply { addRect(rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
    is Outline.Generic -> path
}

/**
 * Draws the glass material itself: frosted tint gradient, specular sheen,
 * accent edge glow, hairline rim light and (API 33+) an AGSL liquid sheen.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color,
    glow: Color,
    tintAlpha: Float = 0.74f,
    borderWidth: Dp = 1.dp,
    shader: RuntimeShader? = null,
    sheen: Float = 0f,
    shimmer: Float = 1f,
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = outline.toPath()
    val isDark = tint.luminance() < 0.5f
    val topAlpha = (tintAlpha + 0.1f).coerceAtMost(1f)
    val bottomAlpha = (tintAlpha - 0.16f).coerceAtLeast(0.06f)
    val baseBrush = Brush.verticalGradient(
        0f to tint.copy(alpha = topAlpha),
        0.5f to tint.copy(alpha = tintAlpha),
        1f to tint.copy(alpha = bottomAlpha),
        startY = 0f,
        endY = size.height,
    )
    val sheenBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = (if (isDark) 0.2f else 0.44f) * shimmer),
            0.3f to Color.White.copy(alpha = 0.04f),
            0.62f to Color.Transparent,
            1f to glow.copy(alpha = (if (isDark) 0.22f else 0.14f) * shimmer),
        ),
        start = Offset.Zero,
        end = Offset(size.width, size.height),
    )
    val glowBrush = Brush.radialGradient(
        colors = listOf(
            glow.copy(alpha = (if (isDark) 0.28f else 0.16f) * shimmer),
            Color.Transparent,
        ),
        center = Offset(size.width * 0.16f, 0f),
        radius = size.maxDimension * 0.85f,
    )
    val borderBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = (if (isDark) 0.55f else 0.85f) * shimmer),
            0.38f to Color.White.copy(alpha = 0.12f),
            0.75f to glow.copy(alpha = 0.26f * shimmer),
            1f to Color.White.copy(alpha = 0.08f),
        ),
        startY = 0f,
        endY = size.height,
    )
    val strokePx = borderWidth.toPx()
    val shaderBrush = shader?.let { ShaderBrush(it) }
    onDrawBehind {
        clipPath(path) {
            drawRect(brush = baseBrush)
            drawRect(brush = glowBrush)
            drawRect(brush = sheenBrush)
            if (shaderBrush != null && shader != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ) {
                shader.updateGlassUniforms(size.width, size.height, sheen)
                drawRect(brush = shaderBrush)
            }
        }
        if (strokePx > 0f) {
            drawPath(
                path = path,
                brush = borderBrush,
                style = Stroke(width = strokePx),
            )
        }
    }
}

/**
 * A Material 3 Expressive surface finished with native liquid glass.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    tint: Color = MaterialTheme.colorScheme.surfaceContainer,
    glow: Color = MaterialTheme.colorScheme.primary,
    tintAlpha: Float = 0.74f,
    shadowElevation: Dp = 10.dp,
    sheen: Float = 0f,
    shimmer: Float = 1f,
    borderWidth: Dp = 1.dp,
    useShader: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val shader = rememberGlassShader(tint, enabled = useShader)
    val glowColor = if (LiquidGlassConfig.blurEnabled) glow else Color.Transparent
    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                clip = false,
                ambientColor = glowColor.copy(alpha = 0.32f),
                spotColor = glowColor.copy(alpha = 0.38f),
            )
            .clip(shape)
            .liquidGlass(
                shape = shape,
                tint = tint,
                glow = glow,
                tintAlpha = tintAlpha,
                borderWidth = borderWidth,
                shader = shader,
                sheen = sheen,
                shimmer = shimmer,
            ),
        content = content,
    )
}

/**
 * Ambient generative mesh used behind every screen. The orbs are blurred with the
 * native RenderEffect path on Android 12+ and stay as soft radial gradients below it.
 */
@Composable
fun LiquidGlassAmbientBackdrop(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    val seed = seedColor ?: scheme.primary
    val orbOne = seed
    val orbTwo = scheme.tertiary
    val orbThree = scheme.secondary
    val alphaOne = if (isDark) 0.46f else 0.30f
    val alphaTwo = if (isDark) 0.34f else 0.22f
    val alphaThree = if (isDark) 0.26f else 0.16f
    val blurOrbs = LiquidGlassConfig.blurEnabled
    val scrimTop = if (isDark) 0.44f else 0.30f
    val scrimBottom = if (isDark) 0.58f else 0.34f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.surface),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (blurOrbs) {
                        Modifier.blur(radius = 64.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    } else {
                        Modifier
                    }
                ),
        ) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        scheme.surfaceContainerLow,
                        scheme.surface,
                        scheme.surfaceContainerLow,
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orbOne.copy(alpha = alphaOne),
                        orbOne.copy(alpha = alphaOne * 0.4f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.14f, h * 0.08f),
                    radius = w * 0.9f,
                ),
                radius = w * 0.9f,
                center = Offset(w * 0.14f, h * 0.08f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orbTwo.copy(alpha = alphaTwo),
                        orbTwo.copy(alpha = alphaTwo * 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.92f, h * 0.24f),
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.92f, h * 0.24f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        orbThree.copy(alpha = alphaThree),
                        orbThree.copy(alpha = alphaThree * 0.3f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.36f, h * 0.86f),
                    radius = w * 1.05f,
                ),
                radius = w * 1.05f,
                center = Offset(w * 0.36f, h * 0.86f),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to scheme.surface.copy(alpha = scrimTop),
                        0.26f to Color.Transparent,
                        0.74f to Color.Transparent,
                        1f to scheme.surface.copy(alpha = scrimBottom),
                    )
                )
        )
    }
}
