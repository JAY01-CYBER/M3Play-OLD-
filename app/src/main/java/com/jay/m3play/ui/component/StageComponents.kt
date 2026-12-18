/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette

/** Soft stage wash around the hero: fades in from the top so it never cuts against the app bar. */
@Composable
fun StageHeroBackdrop(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
) {
    val palette = stagePalette()
    val rim = MaterialTheme.colorScheme.tertiary
    val glow = seedColor ?: palette.accentGlow
    val washAlpha = if (palette.isDark) 0.22f else 0.15f
    val glowAlpha = if (palette.isDark) 0.28f else 0.18f
    val rimAlpha = if (palette.isDark) 0.16f else 0.09f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.12f to glow.copy(alpha = washAlpha),
                        0.52f to glow.copy(alpha = washAlpha * 0.32f),
                        1f to Color.Transparent
                    )
                )
                val spotlightCenter = Offset(size.width * 0.5f, size.height * 0.44f)
                val spotlightRadius = size.width * 0.78f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = glowAlpha), Color.Transparent),
                        center = spotlightCenter,
                        radius = spotlightRadius
                    ),
                    radius = spotlightRadius,
                    center = spotlightCenter
                )
                val rimCenter = Offset(size.width * 0.94f, size.height * 0.14f)
                val rimRadius = size.width * 0.58f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(rim.copy(alpha = rimAlpha), Color.Transparent),
                        center = rimCenter,
                        radius = rimRadius
                    ),
                    radius = rimRadius,
                    center = rimCenter
                )
            }
    )
}

/** Centered hero column sitting on the stage backdrop. */
@Composable
fun StageHeroSection(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        StageHeroBackdrop(
            modifier = Modifier.matchParentSize(),
            seedColor = seedColor
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StageSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

/** Small uppercase kicker above the artwork. */
@Composable
fun StageEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = stagePalette().accent,
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Display title on the stage: tight tracking, heading colour, balanced over up to three lines. */
@Composable
fun StageTitle(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 3,
    textAlign: TextAlign = TextAlign.Start,
) {
    val palette = stagePalette()
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 32.sp
        ),
        color = palette.heading,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign
    )
}

/** Metadata line with tabular numerals so song counts and durations stay aligned. */
@Composable
fun StageMeta(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = stagePalette().textSecondary,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFeatureSettings = "tnum",
            lineHeight = 20.sp
        ),
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

/** Shared body style for hero descriptions. */
@Composable
fun stageDescriptionStyle(): TextStyle {
    val palette = stagePalette()
    return MaterialTheme.typography.bodyMedium.copy(
        color = palette.textSecondary,
        lineHeight = 21.sp
    )
}

/**
 * The artwork on the stage: a 24dp rounded cover with a warm accent shadow and
 * glass rim. [content] replaces the default remote image (for custom covers),
 * [overlay] pins actions such as favourite or edit on top of the cover.
 */
@OptIn(ExperimentalFoundationApi::class)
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
    val palette = stagePalette()
    val shape = RoundedCornerShape(StageRadius.hero)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "stageArtworkScale"
    )
    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .fillMaxWidth(0.72f)
            .widthIn(max = 300.dp)
            .aspectRatio(1f)
            .drawBehind {
                val glowRadius = size.minDimension * 0.86f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentGlow.copy(alpha = if (palette.isDark) 0.26f else 0.18f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
                val ringColor = palette.accentGlow.copy(alpha = if (palette.isDark) 0.22f else 0.2f)
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension * 0.62f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.35f),
                    radius = size.minDimension * 0.74f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 28.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = palette.accentGlow.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(palette.surfaceRaised)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.75f),
                        Color.White.copy(alpha = if (palette.isDark) 0.04f else 0.18f)
                    )
                ),
                shape = shape
            )
            .then(clickableModifier),
        contentAlignment = Alignment.Center
    ) {
        if (content != null) {
            content()
        } else if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.surfaceRaised, palette.surface)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.queue_music),
                    contentDescription = null,
                    tint = palette.accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(64.dp)
                )
            }
        }
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(StageSpacing.md)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.graphic_eq),
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        overlay?.invoke(this)
    }
}

/** Glass action pinned on the artwork (favourite, edit cover, save image). */
@Composable
fun StageOverlayButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: Painter,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    val palette = stagePalette()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "stageOverlayScale"
    )
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                if (active) palette.accent.copy(alpha = 0.92f)
                else Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.34f)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.onAccent else Color.White,
            modifier = Modifier.size(21.dp)
        )
    }
}

/** Dominant amber pill CTA for the hero: play or pause the collection. */
@Composable
fun StagePrimaryActionButton(
    text: String,
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = stagePalette()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "stagePrimaryScale"
    )
    val container = if (enabled) palette.accent else palette.surfaceRaised
    val contentColor = if (enabled) palette.onAccent else palette.textSecondary.copy(alpha = 0.6f)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        color = container,
        contentColor = contentColor,
        interactionSource = interaction
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = StageSpacing.md),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Circular tonal action beside the primary CTA. */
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
    val palette = stagePalette()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "stageActionScale"
    )
    val container = if (active) palette.accent.copy(alpha = 0.18f) else palette.surfaceRaised
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.45f)
        active -> palette.accent
        else -> tint ?: palette.textPrimary
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        color = container,
        contentColor = contentColor,
        border = BorderStroke(1.dp, palette.outline.copy(alpha = if (palette.isDark) 0.9f else 1f)),
        interactionSource = interaction
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (content != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (content != null) {
                content()
            } else if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/** Single row: amber primary CTA that takes the remaining width, then up to three circular actions. */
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
        content = content
    )
}

/** Uppercase section kicker used above track lists and settings groups. */
@Composable
fun StageSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    StageEyebrow(
        text = text,
        modifier = modifier,
        color = stagePalette().textSecondary
    )
}

/**
 * Full-screen backdrop behind detail screens. The top wash starts at the very top edge
 * (behind the status bar and app bar) so the expressive colour flows seamlessly into the hero.
 */
@Composable
fun StageScreenBackdrop(
    modifier: Modifier = Modifier,
    seedColor: Color? = null,
) {
    val palette = stagePalette()
    val glow = seedColor ?: palette.accentGlow
    val secondary = MaterialTheme.colorScheme.tertiary
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.background,
                        palette.surface.copy(alpha = if (palette.isDark) 0.75f else 0.55f),
                        palette.background
                    )
                )
            )
            .drawBehind {
                val radius = size.width * 1.05f
                val topCenter = Offset(size.width * 0.5f, 0f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glow.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
                            glow.copy(alpha = if (palette.isDark) 0.08f else 0.05f),
                            Color.Transparent
                        ),
                        center = topCenter,
                        radius = radius
                    ),
                    radius = radius,
                    center = topCenter
                )
                val accentCenter = Offset(size.width * 0.02f, size.height * 0.16f)
                val accentRadius = size.width * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = if (palette.isDark) 0.12f else 0.07f),
                            Color.Transparent
                        ),
                        center = accentCenter,
                        radius = accentRadius
                    ),
                    radius = accentRadius,
                    center = accentCenter
                )
            }
    )
}

/** 44dp glass circle for top bars: back, search, overflow and selection actions. */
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
    val palette = stagePalette()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "stageTopBarButtonScale"
    )
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(if (active) palette.accent else palette.glass)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        if (palette.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.7f),
                        palette.glassBorder
                    )
                ),
                shape = shape
            )
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onLongClick = onLongClick,
                        onClick = onClick
                    )
                } else {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick
                    )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.onAccent else palette.textPrimary,
            modifier = Modifier.size(21.dp)
        )
    }
}

/** Top-bar title that fades up once the hero has scrolled away. */
@Composable
fun StageTopBarTitle(
    text: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = stagePalette()
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
        label = "stageTopBarTitleAlpha"
    )
    Text(
        text = text,
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = (1f - alpha) * 14f
        },
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp
        ),
        color = palette.heading,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Shared top-bar colours so every Stage screen switches to the same glass bar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun stageTopBarColors(
    transparent: Boolean = false,
): TopAppBarColors {
    val palette = stagePalette()
    return if (transparent) {
        TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            navigationIconContentColor = palette.textPrimary,
            titleContentColor = palette.heading,
            actionIconContentColor = palette.textPrimary
        )
    } else {
        TopAppBarDefaults.topAppBarColors(
            containerColor = palette.background.copy(alpha = 0.92f),
            scrolledContainerColor = palette.background,
            navigationIconContentColor = palette.textPrimary,
            titleContentColor = palette.heading,
            actionIconContentColor = palette.textPrimary
        )
    }
}

/** Midnight Stage app bar for top-level destinations: amber brand mark, tight wordmark and glass actions. */
@Composable
fun StageAppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = stagePalette()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.background.copy(alpha = 0.98f),
                        palette.background.copy(alpha = 0.86f),
                        Color.Transparent
                    )
                )
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = StageSpacing.lg, end = StageSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = palette.accentGlow.copy(alpha = 0.4f),
                        spotColor = palette.accentGlow.copy(alpha = 0.5f)
                    )
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFFFDC80), palette.accent)))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.music_note),
                    contentDescription = null,
                    tint = palette.onAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(StageSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(3.dp)
                        .background(palette.accent, RoundedCornerShape(2.dp))
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
                content = actions
            )
        }
    }
}

/** Glass metadata chips (track count, runtime, year) that sit under the hero title. */
@Composable
fun StageMetaPills(
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    val palette = stagePalette()
    val visibleItems = items.filter { it.isNotBlank() }
    if (visibleItems.isEmpty()) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visibleItems.forEach { item ->
            Surface(
                shape = CircleShape,
                color = palette.glass,
                border = BorderStroke(1.dp, palette.glassBorder)
            ) {
                Text(
                    text = item,
                    modifier = Modifier.padding(
                        horizontal = StageSpacing.md,
                        vertical = StageSpacing.xs + 2.dp
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
