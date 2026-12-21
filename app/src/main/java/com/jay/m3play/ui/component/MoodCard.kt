/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jay.m3play.ui.utils.ExpressiveMotion
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Material 3 Expressive mood/genre card. Container and content colours come from
 * the active Material 3 scheme (primary, secondary or tertiary container), finished
 * with native liquid glass and a blurred accent orb from the mood's stripe colour.
 */
@Composable
fun MoodCard(
    title: String,
    stripeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = MoodCardHeight,
    entranceIndex: Int = -1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = ExpressiveMotion.pressSpatial(),
        label = "moodCardPressScale",
    )
    val sheen by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "moodCardSheen",
    )

    var alpha by remember { mutableFloatStateOf(if (entranceIndex >= 0) 0f else 1f) }
    var offset by remember { mutableFloatStateOf(if (entranceIndex >= 0) 1f else 0f) }
    if (entranceIndex >= 0) {
        LaunchedEffect(Unit) {
            delay(minOf(entranceIndex, 10) * 35L)
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 320,
                    easing = ExpressiveMotion.EmphasizedDecelerate,
                ),
            ) { value, _ ->
                alpha = value
                offset = 1f - value
            }
        }
    }

    val scheme = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    when (abs(title.hashCode()) % 3) {
        0 -> {
            container = scheme.primaryContainer
            content = scheme.onPrimaryContainer
        }
        1 -> {
            container = scheme.secondaryContainer
            content = scheme.onSecondaryContainer
        }
        else -> {
            container = scheme.tertiaryContainer
            content = scheme.onTertiaryContainer
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                this.alpha = alpha
                translationY = offset * 24.dp.toPx()
                scaleX = scale
                scaleY = scale
            },
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            tint = container,
            glow = stripeColor,
            tintAlpha = 0.86f,
            shadowElevation = 6.dp,
            sheen = sheen,
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(88.dp)
                    .then(
                        if (LiquidGlassConfig.blurEnabled) {
                            Modifier.blur(28.dp, BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        }
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    stripeColor.copy(alpha = 0.6f),
                                    stripeColor.copy(alpha = 0.18f),
                                    Color.Transparent,
                                ),
                                radius = size.minDimension * 0.62f,
                            ),
                            radius = size.minDimension * 0.55f,
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, radius = 28.dp),
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    color = content,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

val MoodCardHeight = 68.dp
