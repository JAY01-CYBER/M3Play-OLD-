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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jay.m3play.R
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette

/**
 * Midnight Stage settings group: an uppercase section kicker over a 24dp rounded
 * card with amber icon tiles and chevrons for navigable rows.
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
                color = palette.textSecondary,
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
                .background(palette.surface)
                .border(1.dp, palette.outline.copy(alpha = 0.75f), cardShape)
        ) {
            items.forEachIndexed { index, item ->
                SettingsItemRow(
                    item = item,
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
                color = palette.textSecondary,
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
                .background(palette.surface)
                .border(1.dp, palette.outline.copy(alpha = 0.75f), cardShape)
        ) {
            items.forEachIndexed { index, item ->
                item()
                if (index < items.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            start = 68.dp,
                            end = StageSpacing.lg
                        ),
                        thickness = 1.dp,
                        color = palette.outline.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

/** Individual settings row: amber icon tile, title, optional description and chevron. */
@Composable
private fun SettingsItemRow(
    item: SettingsCategoryItem,
    showDivider: Boolean
) {
    val palette = stagePalette()
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(StageRadius.tile))
                        .background(
                            if (item.isHighlighted) {
                                palette.accent
                            } else {
                                palette.accent.copy(alpha = if (palette.isDark) 0.16f else 0.12f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val iconTint = if (item.isHighlighted) palette.onAccent else palette.accent
                    if (item.showBadge) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.error)
                            }
                        ) {
                            Icon(
                                painter = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                ProvideTextStyle(
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
                ) {
                    item.title()
                }

                item.description?.let { desc ->
                    Spacer(modifier = Modifier.size(2.dp))
                    desc()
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
                    tint = palette.textSecondary.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(
                    start = if (item.icon != null) 68.dp else 14.dp,
                    end = 14.dp
                ),
                thickness = 1.dp,
                color = palette.outline.copy(alpha = 0.55f)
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
