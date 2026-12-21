/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.jay.m3play.R
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette

@Composable
fun StageHeroSection(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val halo = seedColor ?: MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                halo.copy(alpha = 0.34f),
                                halo.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.22f),
                            radius = size.maxDimension * 0.62f,
                        )
                    )
                }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StageSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
fun StageEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = color ?: scheme.primary
    LiquidGlassSurface(
        modifier = modifier,
        shape = CircleShape,
        tint = scheme.surfaceContainerHigh,
        glow = accent,
        tintAlpha = 0.5f,
        shadowElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = StageSpacing.md, vertical = 6.dp),
            color = accent,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StageTitle(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 3,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
        ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
    )
}

@Composable
fun StageMeta(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = color ?: MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun stageDescriptionStyle(): TextStyle {
    return MaterialTheme.typography.bodyLarge.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun StageHeroArtwork(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    overlay: (@Composable BoxScope.() -> Unit)? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val motion = MaterialTheme.motionScheme
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "artworkScale",
    )
    val shape = MaterialTheme.shapes.extraLarge
    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = ripple(),
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick,
        )
    } else {
        Modifier
    }
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth(0.72f)
            .widthIn(max = 300.dp)
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 18.dp,
                shape = shape,
                clip = false,
                ambientColor = scheme.primary.copy(alpha = 0.32f),
                spotColor = scheme.primary.copy(alpha = 0.38f),
            )
            .clip(shape),
    ) {
        Surface(
            shape = shape,
            color = scheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxSize()
                .then(clickableModifier),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (content != null) {
                    content()
                } else if (model != null) {
                    AsyncImage(
                        model = model,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.queue_music),
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(64.dp),
                    )
                }
                if (isPlaying) {
                    Surface(
                        shape = CircleShape,
                        color = scheme.primary,
                        contentColor = scheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(StageSpacing.md)
                            .size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.graphic_eq),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                overlay?.invoke(this)
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .liquidGlass(
                    shape = shape,
                    tint = scheme.surfaceContainerHigh,
                    glow = scheme.primary,
                    tintAlpha = 0.12f,
                )
        )
    }
}

@Composable
fun StageOverlayButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: Painter,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    if (active) {
        FilledIconButton(
            onClick = onClick,
            modifier = modifier,
            colors = IconButtonDefaults.filledIconButtonColors(),
        ) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp),
            )
        }
    } else {
        val motion = MaterialTheme.motionScheme
        val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.92f else 1f,
            animationSpec = motion.fastSpatialSpec(),
            label = "overlayButtonScale",
        )
        LiquidGlassSurface(
            modifier = modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            shape = CircleShape,
            tint = MaterialTheme.colorScheme.surfaceContainerHighest,
            glow = MaterialTheme.colorScheme.primary,
            tintAlpha = 0.42f,
            shadowElevation = 4.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        Modifier.combinedClickable(
                            interactionSource = interaction,
                            indication = ripple(bounded = false, radius = 22.dp),
                            role = Role.Button,
                            onClick = onClick,
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun StagePrimaryActionButton(
    text: String,
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = ButtonDefaults.shape,
        colors = ButtonDefaults.buttonColors(),
        contentPadding = PaddingValues(horizontal = 24.dp),
    ) {
        Icon(
            painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StageActionButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: Painter? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    tint: Color? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val contentColor = when {
        active -> MaterialTheme.colorScheme.onPrimary
        else -> tint ?: MaterialTheme.colorScheme.onSecondaryContainer
    }
    val colors = if (active) {
        IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        )
    } else {
        IconButtonDefaults.filledTonalIconButtonColors()
    }
    val body: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (content != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                if (content != null) {
                    content()
                } else if (icon != null) {
                    Icon(
                        painter = icon,
                        contentDescription = contentDescription,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
    if (active) {
        FilledIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
            colors = colors,
            content = body,
        )
    } else {
        FilledTonalIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
            colors = IconButtonDefaults.filledTonalIconButtonColors(),
            content = body,
        )
    }
}

@Composable
fun StageActionRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = StageSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun StageSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun StageScreenBackdrop(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
) {
    Box(modifier = modifier.fillMaxSize()) {
        LiquidGlassAmbientBackdrop(
            modifier = Modifier.matchParentSize(),
            seedColor = seedColor,
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun StageTopBarButton(
    onClick: () -> Unit,
    icon: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val contentColor = if (active) scheme.onPrimary else scheme.onSurface
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = ripple(bounded = false, radius = 24.dp),
            role = Role.Button,
            onLongClick = onLongClick,
            onClick = onClick,
        )
    } else {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = ripple(bounded = false, radius = 24.dp),
            role = Role.Button,
            onClick = onClick,
        )
    }
    LiquidGlassSurface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp),
        shape = CircleShape,
        tint = if (active) scheme.primary else scheme.surfaceContainerHigh,
        glow = scheme.primary,
        tintAlpha = if (active) 0.94f else 0.58f,
        shadowElevation = if (active) 6.dp else 3.dp,
        useShader = !active,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(clickModifier),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun StageTopBarTitle(
    text: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "topBarTitleAlpha",
    )
    Text(
        text = text,
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
        },
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun stageTopBarColors(
    transparent: Boolean = false,
): TopAppBarColors {
    return TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
    )
}

@Composable
fun Modifier.stageGlassTopBar(): Modifier {
    val scheme = MaterialTheme.colorScheme
    return this.liquidGlass(
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        tint = scheme.surfaceContainer,
        glow = scheme.primary,
        tintAlpha = 0.78f,
        borderWidth = 0.dp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageAppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val glassShape = RoundedCornerShape(
        bottomStart = 24.dp,
        bottomEnd = 24.dp,
    )
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .shadow(
                    elevation = 8.dp,
                    shape = glassShape,
                    clip = false,
                    ambientColor = scheme.primary.copy(alpha = 0.2f),
                    spotColor = scheme.primary.copy(alpha = 0.24f),
                )
                .liquidGlass(
                    shape = glassShape,
                    tint = scheme.surfaceContainer,
                    glow = scheme.primary,
                    tintAlpha = 0.78f,
                    borderWidth = 0.dp,
                )
        )
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
            actions = actions,
        )
    }
}

@Composable
fun StageMetaPills(
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    val visibleItems = items.filter { it.isNotBlank() }
    if (visibleItems.isEmpty()) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visibleItems.forEach { item ->
            LiquidGlassSurface(
                shape = CircleShape,
                tint = MaterialTheme.colorScheme.secondaryContainer,
                glow = MaterialTheme.colorScheme.secondary,
                tintAlpha = 0.72f,
                shadowElevation = 0.dp,
                useShader = false,
            ) {
                Text(
                    text = item,
                    modifier = Modifier.padding(
                        horizontal = StageSpacing.md,
                        vertical = StageSpacing.xs + 2.dp,
                    ),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
