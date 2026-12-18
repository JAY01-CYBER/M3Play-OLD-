/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.utils.ExpressiveMotion
import kotlinx.coroutines.delay

/**
 * A premium Material 3 Expressive mood/genre card.
 *
 * Each card glows with the real YouTube stripe colour of its mood: a solid
 * rounded stripe at the start and a soft colour wash across the surface.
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
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.pressSpatial(),
        label = "moodCardPressScale",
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

    val palette = stagePalette()
    val base = palette.surfaceRaised

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier =
            modifier
                .height(height)
                .graphicsLayer {
                    this.alpha = alpha
                    translationY = offset * 24.dp.toPx()
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(StageRadius.card))
                .background(base)
                .drawBehind {
                    drawRect(
                        brush =
                            Brush.linearGradient(
                                colors =
                                    listOf(
                                        stripeColor.copy(alpha = 0.30f),
                                        Color.Transparent,
                                    ),
                                start = Offset(size.width * 0.95f, size.height * 0.05f),
                                end = Offset(size.width * 0.35f, size.height),
                            ),
                    )
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick,
                )
                .padding(horizontal = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .width(4.dp)
                        .height(height * 0.42f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(stripeColor),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.heading,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

val MoodCardHeight = 68.dp
