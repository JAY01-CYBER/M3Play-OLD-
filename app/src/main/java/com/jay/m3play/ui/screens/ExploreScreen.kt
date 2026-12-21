/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.R
import com.jay.m3play.ui.component.LiquidGlassSurface
import com.jay.m3play.ui.component.MoodCard
import com.jay.m3play.ui.component.MoodCardHeight
import com.jay.m3play.ui.component.StageEyebrow
import com.jay.m3play.ui.component.StageHeroSection
import com.jay.m3play.ui.component.StagePrimaryActionButton
import com.jay.m3play.ui.component.StageScreenBackdrop
import com.jay.m3play.ui.component.StageTitle
import com.jay.m3play.ui.component.stageDescriptionStyle
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.viewmodels.ExploreViewModel
import com.jay.m3play.viewmodels.MoodAndGenresViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: MoodAndGenresViewModel = hiltViewModel(),
    exploreViewModel: ExploreViewModel = hiltViewModel(),
) {
    val localConfiguration = LocalConfiguration.current
    val itemsPerRow = if (localConfiguration.orientation == ORIENTATION_LANDSCAPE) 3 else 2
    val moodAndGenresList by viewModel.moodAndGenres.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val explorePage by exploreViewModel.explorePage.collectAsStateWithLifecycle()
    val palette = stagePalette()
    val newReleaseAlbums = explorePage?.newReleaseAlbums.orEmpty()
    val firstMood = moodAndGenresList?.firstOrNull()?.items?.firstOrNull()
    val pullRefreshState = rememberPullToRefreshState()
    val contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StageScreenBackdrop(
            modifier = Modifier.matchParentSize(),
            seedColor = firstMood?.let { Color(it.stripeColor) } ?: palette.accent
        )
        PullToRefreshBox(
            state = pullRefreshState,
            isRefreshing = isRefreshing,
            onRefresh = {
                viewModel.load()
                exploreViewModel.refresh()
            },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "explore_hero") {
                    StageHeroSection(
                        seedColor = firstMood?.let { Color(it.stripeColor) } ?: palette.accent
                    ) {
                        Spacer(Modifier.height(StageSpacing.xxl))
                        StageEyebrow(text = stringResource(R.string.explore))
                        Spacer(Modifier.height(StageSpacing.md))
                        StageTitle(
                            text = stringResource(R.string.explore_headline),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(StageSpacing.sm))
                        Text(
                            text = stringResource(R.string.explore_hero_body),
                            style = stageDescriptionStyle(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = StageSpacing.sm)
                        )
                        Spacer(Modifier.height(StageSpacing.xl))
                        StagePrimaryActionButton(
                            text = stringResource(R.string.explore_start_listening),
                            playing = false,
                            enabled = firstMood != null,
                            onClick = {
                                firstMood?.let { mood ->
                                    navController.navigate(
                                        "youtube_browse/${mood.endpoint.browseId}?params=${mood.endpoint.params}"
                                    )
                                }
                            },
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .fillMaxWidth()
                        )
                        Spacer(Modifier.height(StageSpacing.lg))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(
                                StageSpacing.sm,
                                Alignment.CenterHorizontally
                            ),
                            verticalArrangement = Arrangement.spacedBy(StageSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExploreHighlightPill(
                                text = stringResource(R.string.explore_highlight_trending),
                                accent = palette.accent
                            )
                            ExploreHighlightPill(
                                text = stringResource(R.string.explore_highlight_moods),
                                accent = MaterialTheme.colorScheme.tertiary
                            )
                            ExploreHighlightPill(
                                text = stringResource(R.string.explore_highlight_releases),
                                accent = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(Modifier.height(StageSpacing.lg))
                    }
                }

                if (moodAndGenresList == null && error == null) {
                    item(key = "loading") {
                        ExploreLoadingState(itemsPerRow = itemsPerRow)
                    }
                }

                if (error != null && moodAndGenresList == null) {
                    item(key = "error") {
                        ExploreMessageState(
                            iconRes = R.drawable.error,
                            message = stringResource(R.string.explore_error),
                            actionText = stringResource(R.string.retry_loading),
                            onAction = viewModel::load
                        )
                    }
                }

                if (moodAndGenresList != null && moodAndGenresList!!.isEmpty()) {
                    item(key = "empty") {
                        ExploreMessageState(
                            iconRes = R.drawable.queue_music,
                            message = stringResource(R.string.explore_empty),
                            actionText = stringResource(R.string.retry_loading),
                            onAction = viewModel::load
                        )
                    }
                }

                moodAndGenresList?.forEachIndexed { sectionIndex, moodAndGenres ->
                    item(key = "section_${sectionIndex}_${moodAndGenres.title}") {
                        ExploreSectionHeader(title = moodAndGenres.title)
                    }

                    moodAndGenres.items.chunked(itemsPerRow).forEachIndexed { rowIndex, row ->
                        item(key = "row_${sectionIndex}_$rowIndex") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = StageSpacing.lg, vertical = 6.dp)
                            ) {
                                row.forEachIndexed { columnIndex, mood ->
                                    MoodCard(
                                        title = mood.title,
                                        stripeColor = Color(mood.stripeColor),
                                        entranceIndex = rowIndex * itemsPerRow + columnIndex,
                                        onClick = {
                                            navController.navigate(
                                                "youtube_browse/${mood.endpoint.browseId}?params=${mood.endpoint.params}",
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                repeat(itemsPerRow - row.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                if (newReleaseAlbums.isNotEmpty()) {
                    item(key = "new_releases_header") {
                        ExploreSectionHeader(
                            title = stringResource(R.string.explore_new_releases),
                            topPadding = StageSpacing.xl
                        )
                    }

                    item(key = "new_releases_row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
                            contentPadding = PaddingValues(
                                horizontal = StageSpacing.lg,
                                vertical = StageSpacing.xs
                            )
                        ) {
                            items(
                                items = newReleaseAlbums,
                                key = { it.id }
                            ) { album ->
                                LiquidGlassSurface(
                                    modifier = Modifier.width(164.dp),
                                    shape = RoundedCornerShape(StageRadius.card),
                                    tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    glow = MaterialTheme.colorScheme.primary,
                                    tintAlpha = 0.55f,
                                    shadowElevation = 8.dp,
                                ) {
                                    val interaction = remember { MutableInteractionSource() }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(
                                                interactionSource = interaction,
                                                indication = ripple(bounded = true, radius = 28.dp),
                                                role = Role.Button,
                                            ) {
                                                navController.navigate("album/${album.id}")
                                            }
                                            .padding(8.dp)
                                    ) {
                                        AsyncImage(
                                            model = album.thumbnail,
                                            contentDescription = album.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(148.dp)
                                                .clip(MaterialTheme.shapes.large)
                                                .background(palette.surfaceRaised)
                                        )
                                        Spacer(Modifier.height(StageSpacing.sm))
                                        Text(
                                            text = album.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = palette.heading,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        album.artists?.firstOrNull()?.let { artist ->
                                            Text(
                                                text = artist.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(
                                                    horizontal = 4.dp,
                                                    vertical = 2.dp
                                                )
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(StageSpacing.xxl))
                }
            }
        }
    }
}

@Composable
private fun ExploreSectionHeader(
    title: String,
    topPadding: androidx.compose.ui.unit.Dp = StageSpacing.xl,
) {
    val palette = stagePalette()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = StageSpacing.lg,
                end = StageSpacing.lg,
                top = topPadding,
                bottom = StageSpacing.sm
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(palette.accent.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(palette.accent)
            )
        }
        Spacer(Modifier.width(StageSpacing.sm))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.heading,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ExploreHighlightPill(
    text: String,
    accent: Color,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(percent = 50),
        tint = MaterialTheme.colorScheme.surfaceContainerHigh,
        glow = accent,
        tintAlpha = 0.55f,
        shadowElevation = 0.dp,
        useShader = false,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(accent)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ExploreLoadingState(itemsPerRow: Int) {
    val transition = rememberInfiniteTransition(label = "exploreSkeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "exploreSkeletonPulse",
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(StageSpacing.sm),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.sm)
    ) {
        repeat(2) { rowIndex ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(itemsPerRow) { columnIndex ->
                    val shimmer = if ((rowIndex + columnIndex) % 2 == 0) {
                        pulse
                    } else {
                        (1.1f - pulse).coerceIn(0.2f, 1f)
                    }
                    LiquidGlassSurface(
                        modifier = Modifier
                            .weight(1f)
                            .height(MoodCardHeight),
                        shape = RoundedCornerShape(StageRadius.card),
                        tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glow = MaterialTheme.colorScheme.primary,
                        tintAlpha = 0.5f,
                        shadowElevation = 0.dp,
                        shimmer = shimmer,
                        useShader = false,
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun ExploreMessageState(
    iconRes: Int,
    message: String,
    actionText: String,
    onAction: () -> Unit,
) {
    val palette = stagePalette()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(StageSpacing.sm),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.xxl)
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(StageRadius.card),
            tint = MaterialTheme.colorScheme.surfaceContainerHigh,
            glow = palette.accent,
            tintAlpha = 0.55f,
            shadowElevation = 6.dp,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(Modifier.height(StageSpacing.xs))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = palette.accent
            )
        }
    }
}

@Composable
fun MoodAndGenresButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stripeColor: Color? = null,
) {
    MoodCard(
        title = title,
        stripeColor = stripeColor ?: MaterialTheme.colorScheme.secondaryContainer,
        onClick = onClick,
        modifier = modifier,
    )
}

val MoodAndGenresButtonHeight = MoodCardHeight
