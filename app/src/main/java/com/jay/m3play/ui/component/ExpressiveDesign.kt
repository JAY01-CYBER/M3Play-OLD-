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
 * Floating Material 3 navigation bar with Glossy-Dsp physics.
 * All items stay visible. The tonal pill indicator slides between tabs with a
 * spring, follows the finger while dragging, and squashes and stretches with
 * velocity. Tapping a tab still triggers the normal navigation action.
 */
@Composable
fun FloatingNavigationBar(
    items: List<FloatingNavItem>,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = items.indexOfFirst { it.selected }
    var lastSelectedIndex by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) lastSelectedIndex = selectedIndex
    }

    val animationScope = rememberCoroutineScope()
    val currentItems by rememberUpdatedState(items)
    val draggedFlag = remember { booleanArrayOf(false) }
    val totalDragDistance = remember { floatArrayOf(0f) }

    val palette = stagePalette()
    Surface(
        modifier = modifier.height(NavigationBarHeight),
        shape = CircleShape,
        color = palette.glass,
        contentColor = palette.textPrimary,
        border = BorderStroke(1.dp, palette.glassBorder),
        shadowElevation = 14.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterStart,
        ) {
            val tabCount = items.size.coerceAtLeast(1)
            val tabWidth = maxWidth / tabCount
            val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }

            val dampedDrag = remember(animationScope, items.size, tabWidthPx) {
                DampedDragAnimation(
                    animationScope = animationScope,
                    initialValue = lastSelectedIndex.coerceIn(0, tabCount - 1).toFloat(),
                    valueRange = 0f..(tabCount - 1).toFloat(),
                    visibilityThreshold = 0.001f,
                    initialScale = 1f,
                    pressedScale = 1.15f,
                    onDragStarted = {
                        draggedFlag[0] = false
                        totalDragDistance[0] = 0f
                    },
                    onDragStopped = {
                        if (draggedFlag[0]) {
                            val target = targetValue.roundToInt().coerceIn(0, currentItems.lastIndex)
                            animateToValue(target.toFloat())
                            currentItems.getOrNull(target)?.onClick?.invoke()
                        }
                    },
                    onDrag = { _, dragAmount ->
                        totalDragDistance[0] += abs(dragAmount.x)
                        // Small touch threshold keeps plain taps from acting like drags.
                        if (totalDragDistance[0] > 8f) draggedFlag[0] = true
                        updateValue(
                            (targetValue + dragAmount.x / tabWidthPx)
                                .coerceIn(0f, (tabCount - 1).toFloat())
                        )
                    },
                )
            }

            LaunchedEffect(lastSelectedIndex, dampedDrag) {
                dampedDrag.animateToValue(lastSelectedIndex.toFloat())
            }

            val indicatorOpacity by animateFloatAsState(
                targetValue = if (selectedIndex >= 0) 1f else 0f,
                label = "navIndicatorOpacity",
            )

            // Sliding pill indicator with squash and stretch.
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = dampedDrag.value * tabWidthPx
                        scaleX = dampedDrag.scaleX
                        scaleY = dampedDrag.scaleY

                        val velocity = dampedDrag.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).coerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).coerceIn(-0.2f, 0.2f)
                        alpha = indicatorOpacity
                    }
                    .width(tabWidth)
                    .height(60.dp)
                    .padding(horizontal = 6.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (palette.isDark) 0.26f else 0.35f),
                        shape = CircleShape
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(dampedDrag.modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { position, item ->
                    val isSelected = selectedIndex == position
                    val contentColor = if (isSelected) {
                        palette.onAccent
                    } else {
                        palette.textSecondary
                    }
                    val animatedColor by animateColorAsState(
                        targetValue = contentColor,
                        animationSpec = ExpressiveMotion.defaultEffects(),
                        label = "navItemColor",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.1f else 1f,
                        animationSpec = ExpressiveMotion.defaultSpatial(),
                        label = "navItemIconScale",
                    )

                    Column(
                        modifier = Modifier
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = null,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    if (!draggedFlag[0]) {
                                        currentItems.getOrNull(position)?.onClick?.invoke()
                                    }
                                },
                            ),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            painter = if (isSelected) item.iconActive else item.iconInactive,
                            contentDescription = null,
                            tint = animatedColor,
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                letterSpacing = 0.2.sp
                            ),
                            color = animatedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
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
