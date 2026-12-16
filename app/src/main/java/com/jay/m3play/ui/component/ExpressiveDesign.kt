/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jay.m3play.R
import com.jay.m3play.ui.utils.ExpressiveMotion

/**
 * Shared spacing for album, artist and playlist headers.
 * The header content is shown directly on the surface, like YouTube Music,
 * instead of inside a tonal card.
 */
@Composable
fun Modifier.expressiveCollectionHeader(): Modifier {
    return this.padding(horizontal = 16.dp)
}

/**
 * Centered row of round actions under a YouTube Music style header.
 */
@Composable
fun YtMusicActionRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Round tonal action used in YouTube Music style album, playlist and artist headers.
 * Uses Material 3 Expressive press scale and color motion.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun YtMusicCircleActionButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = ExpressiveMotion.fastSpatial(),
        label = "actionPressScale",
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "actionContainerColor",
    )
    val animatedContentColor by animateColorAsState(
        targetValue = contentColor,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "actionContentColor",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        color = animatedContainerColor,
        contentColor = animatedContentColor,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}

/**
 * Large filled play/pause control, centered in [YtMusicActionRow].
 * The icon swaps with Material 3 Expressive fade and scale motion.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun YtMusicPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = ExpressiveMotion.fastSpatial(),
        label = "playPressScale",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = playing,
                transitionSpec = {
                    (
                        fadeIn(ExpressiveMotion.fastEffects()) +
                            scaleIn(
                                initialScale = 0.6f,
                                animationSpec = ExpressiveMotion.fastSpatial(),
                            )
                        ) togetherWith (
                        fadeOut(ExpressiveMotion.fastEffects()) +
                            scaleOut(
                                targetScale = 0.6f,
                                animationSpec = ExpressiveMotion.fastSpatial(),
                            )
                        )
                },
                label = "playPauseIcon",
            ) { isPlaying ->
                Icon(
                    painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
