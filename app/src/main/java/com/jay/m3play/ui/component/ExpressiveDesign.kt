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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jay.m3play.R
import com.jay.m3play.constants.NavigationBarHeight
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.utils.ExpressiveMotion
import kotlin.math.abs
import kotlin.math.roundToInt

/** One item shown in the floating [FloatingNavigationBar]. */
data class FloatingNavItem(
    val title: String,
    val iconActive: Painter,
    val iconInactive: Painter,
    val selected: Boolean,
    val onClick: () -> Unit,
)

/**
 * Floating Material 3 Expressive navigation bar. A pill-shaped tonal surface
 * with an animated selection indicator per item; icons and labels are drawn
 * explicitly so every destination always renders, selected or not.
 */
@Composable
fun FloatingNavigationBar(
    items: List<FloatingNavItem>,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        modifier = modifier.height(NavigationBarHeight),
        shape = MaterialTheme.shapes.extraLarge,
        tint = MaterialTheme.colorScheme.surfaceContainer,
        glow = MaterialTheme.colorScheme.primary,
        tintAlpha = 0.82f,
        shadowElevation = 14.dp,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEach { item ->
                FloatingNavigationBarItem(item = item, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FloatingNavigationBarItem(
    item: FloatingNavItem,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ExpressiveMotion.fastSpatial(),
        label = "navPressScale",
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (item.selected) 1.06f else 1f,
        animationSpec = ExpressiveMotion.defaultSpatial(),
        label = "navSelectedScale",
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (item.selected) colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "navIndicatorColor",
    )
    val iconColor by animateColorAsState(
        targetValue = if (item.selected) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "navIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (item.selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = ExpressiveMotion.fastEffects(),
        label = "navLabelColor",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = item.onClick,
            )
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .clip(CircleShape)
                .then(
                    if (item.selected) {
                        Modifier.liquidGlass(
                            shape = CircleShape,
                            tint = colorScheme.secondaryContainer,
                            glow = colorScheme.primary,
                            tintAlpha = 0.88f,
                            shader = rememberGlassShader(colorScheme.secondaryContainer),
                        )
                    } else {
                        Modifier.background(indicatorColor)
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = if (item.selected) item.iconActive else item.iconInactive,
                contentDescription = item.title,
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        scaleX = selectedScale
                        scaleY = selectedScale
                    },
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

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
