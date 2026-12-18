/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jay.m3play.R
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette

/**
 * Midnight Stage settings group: an uppercase section kicker over a 24dp rounded card.
 * Icon tiles rotate through the Material 3 Expressive primary, secondary and tertiary
 * containers so groups carry the album-art palette without shouting.
 */
@Composable
fun SettingsCategory(
    title: String? = null,
    items: List<SettingsCategoryItem>
) {
    val palette = stagePalette()
    val cardShape = RoundedCornerShape(StageRadius.card)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StageSpacing.xl)
    ) {
        title?.let {
            StageEyebrow(
                text = it,
                color = palette.accent,
                modifier = Modifier.padding(
                    start = StageSpacing.xs,
                    top = StageSpacing.xl,
                    bottom = StageSpacing.sm
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.surfaceRaised.copy(alpha = if (palette.isDark) 0.55f else 0.45f),
                            palette.surface
                        )
                    )
                )
                .border(1.dp, palette.outline.copy(alpha = 0.65f), cardShape)
        ) {
            items.forEachIndexed { index, item ->
                SettingsItemRow(
                    item = item,
                    accentIndex = index,
                    showDivider = index < items.size - 1
                )
            }
        }
    }
}

@Composable
fun SettingsGeneralCategory(
    title: String? = null,
    items: List<@Composable () -> Unit>
) {
    val palette = stagePalette()
    val cardShape = RoundedCornerShape(StageRadius.card)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StageSpacing.xl)
    ) {
        title?.let {
            StageEyebrow(
                text = it,
                color = palette.accent,
                modifier = Modifier.padding(
                    start = StageSpacing.xs,
                    top = StageSpacing.xl,
                    bottom = StageSpacing.sm
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.surfaceRaised.copy(alpha = if (palette.isDark) 0.55f else 0.45f),
                            palette.surface
                        )
                    )
                )
                .border(1.dp, palette.outline.copy(alpha = 0.65f), cardShape)
        ) {
            items.forEachIndexed { index, item ->
                item()
                if (index < items.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            start = 70.dp,
                            end = StageSpacing.lg
                        ),
                        thickness = 1.dp,
                        color = palette.outline.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

/** Individual settings row: expressive icon tile, title, optional description and chevron. */
@Composable
private fun SettingsItemRow(
    item: SettingsCategoryItem,
    accentIndex: Int,
    showDivider: Boolean
) {
    val palette = stagePalette()
    val scheme = MaterialTheme.colorScheme
    val tiles = listOf(
        scheme.primaryContainer to scheme.onPrimaryContainer,
        scheme.secondaryContainer to scheme.onSecondaryContainer,
        scheme.tertiaryContainer to scheme.onTertiaryContainer
    )
    val (tileColor, tileContent) = if (item.isHighlighted) {
        palette.accent to palette.onAccent
    } else {
        tiles[accentIndex % tiles.size]
    }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clickable(
                    enabled = item.onClick != null,
                    onClick = { item.onClick?.invoke() }
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item.icon?.let { icon ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(StageRadius.tile))
                        .background(tileColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.showBadge) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = scheme.error)
                            }
                        ) {
                            Icon(
                                painter = icon,
                                contentDescription = null,
                                tint = tileContent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            tint = tileContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                ProvideTextStyle(
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                ) {
                    item.title()
                }

                item.description?.let { desc ->
                    Spacer(modifier = Modifier.size(2.dp))
                    CompositionLocalProvider(LocalContentColor provides palette.textSecondary) {
                        ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                            desc()
                        }
                    }
                }
            }

            val trailing = item.trailingContent
            if (trailing != null) {
                Spacer(modifier = Modifier.width(StageSpacing.sm))
                trailing()
            } else if (item.onClick != null) {
                Spacer(modifier = Modifier.width(StageSpacing.sm))
                Icon(
                    painter = painterResource(R.drawable.chevron_right),
                    contentDescription = null,
                    tint = palette.textSecondary.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(
                    start = if (item.icon != null) 70.dp else 14.dp,
                    end = StageSpacing.lg
                ),
                thickness = 1.dp,
                color = palette.outline.copy(alpha = 0.5f)
            )
        }
    }
}

/** Data class for a Midnight Stage settings item. */
data class SettingsCategoryItem(
    val icon: Painter? = null,
    val title: @Composable () -> Unit,
    val description: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
    val showBadge: Boolean = false,
    val isHighlighted: Boolean = false,
    val onClick: (() -> Unit)? = null
)
