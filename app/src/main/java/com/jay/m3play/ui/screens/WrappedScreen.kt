/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.jay.m3play.db.entities.Album
import com.jay.m3play.db.entities.Artist
import com.jay.m3play.db.entities.SongWithStats
import com.jay.m3play.ui.component.IconButton
import com.jay.m3play.ui.utils.ExpressiveMotion
import com.jay.m3play.ui.utils.backToMain
import com.jay.m3play.viewmodels.WrappedViewModel
import kotlinx.coroutines.delay
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WrappedScreen(navController: NavController) {
    val viewModel: WrappedViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val availableYears by viewModel.availableYears.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val colorScheme = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                if (availableYears.size > 1) {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                        ) {
                            itemsIndexed(availableYears) { _, year ->
                                FilterChip(
                                    selected = year == selectedYear,
                                    onClick = { viewModel.selectYear(year) },
                                    label = { Text(year.toString()) },
                                )
                            }
                        }
                    }
                }

                if (!uiState.hasData) {
                    item {
                        WrappedEmptyState(
                            year = uiState.year,
                            onExplore = { navController.navigate(Screens.Explore.route) },
                        )
                    }
                } else {
                    item {
                        WrappedHeroCard(uiState = uiState)
                    }

                    item {
                        WrappedStatGrid(uiState = uiState, entranceDelayMillis = 80)
                    }

                    uiState.topArtists.firstOrNull()?.let { artist ->
                        item {
                            WrappedSectionTitle(stringResource(R.string.wrapped_top_artist))
                            Spacer(Modifier.height(12.dp))
                            WrappedTopArtistCard(artist = artist, entranceDelayMillis = 140)
                        }
                    }

                    uiState.topSongs.firstOrNull()?.let { song ->
                        item {
                            WrappedSectionTitle(stringResource(R.string.wrapped_top_song))
                            Spacer(Modifier.height(12.dp))
                            WrappedTopSongCard(song = song, entranceDelayMillis = 200)
                        }
                    }

                    if (uiState.topAlbums.isNotEmpty()) {
                        item {
                            WrappedSectionTitle(
                                title = stringResource(R.string.wrapped_top_albums),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                            ) {
                                itemsIndexed(uiState.topAlbums, key = { _, album -> album.id }) { index, album ->
                                    WrappedAlbumCard(rank = index + 1, album = album)
                                }
                            }
                        }
                    }

                    item {
                        WrappedMonthlyChart(
                            monthlyPlayTimeMs = uiState.monthlyPlayTimeMs,
                            topMonthIndex = uiState.topMonthIndex,
                            entranceDelayMillis = 260,
                        )
                    }

                    if (uiState.topSongs.isNotEmpty()) {
                        item {
                            WrappedSectionTitle(stringResource(R.string.wrapped_top_songs))
                            Spacer(Modifier.height(12.dp))
                            WrappedTopSongsList(songs = uiState.topSongs)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }

        TopAppBar(
            title = { Text(stringResource(R.string.wrapped)) },
            navigationIcon = {
                IconButton(
                    onClick = navController::navigateUp,
                    onLongClick = navController::backToMain,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = null,
                    )
                }
            },
        )
    }
}

@Composable
private fun Modifier.wrappedEntrance(delayMillis: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, animationSpec = tween(durationMillis = 450, easing = ExpressiveMotion.FluidEasing))
    }
    val value = progress.value
    return graphicsLayer {
        alpha = value
        translationY = (1f - value) * 24.dp.toPx()
    }
}

@Composable
private fun WrappedHeroCard(uiState: com.jay.m3play.viewmodels.WrappedUiState) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .wrappedEntrance(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = colorScheme.onPrimary,
        ),
    ) {
        Box(
            modifier = Modifier.background(
                Brush.linearGradient(
                    listOf(
                        colorScheme.primary,
                        colorScheme.tertiary,
                    ),
                ),
            ),
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = stringResource(R.string.wrapped_eyebrow),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(
                        painter = painterResource(R.drawable.auto_awesome),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.wrapped_year_in_music, uiState.year),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = listenTimeString(uiState.totalPlayTimeMs),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.wrapped_listened_this_year),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.wrapped_summary, uiState.totalPlays, uiState.uniqueSongs),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun WrappedStatGrid(uiState: com.jay.m3play.viewmodels.WrappedUiState, entranceDelayMillis: Int = 0) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .wrappedEntrance(entranceDelayMillis),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WrappedStatCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.music_note,
                value = uiState.uniqueSongs.toString(),
                label = stringResource(R.string.wrapped_stat_songs),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            WrappedStatCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.artist,
                value = uiState.uniqueArtists.toString(),
                label = stringResource(R.string.wrapped_stat_artists),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WrappedStatCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.album,
                value = uiState.uniqueAlbums.toString(),
                label = stringResource(R.string.wrapped_stat_albums),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
            WrappedStatCard(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.play,
                value = uiState.totalPlays.toString(),
                label = stringResource(R.string.wrapped_stat_plays),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun WrappedStatCard(
    modifier: Modifier = Modifier,
    iconRes: Int,
    value: String,
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun WrappedSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun WrappedTopArtistCard(artist: Artist, entranceDelayMillis: Int = 0) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .wrappedEntrance(entranceDelayMillis),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!artist.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.artist),
                        contentDescription = null,
                        tint = colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = artist.artist.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.wrapped_listened_time,
                        listenTimeString((artist.timeListened ?: 0).toLong()),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.wrapped_song_count, artist.songCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WrappedTopSongCard(song: SongWithStats, entranceDelayMillis: Int = 0) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .wrappedEntrance(entranceDelayMillis),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.secondaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WrappedArtwork(
                url = song.thumbnailUrl,
                size = 80,
                shape = MaterialTheme.shapes.large,
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = song.artistName ?: song.artists.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.wrapped_plays_count, song.songCountListened),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun WrappedAlbumCard(rank: Int, album: Album) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.width(150.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box {
                WrappedArtwork(
                    url = album.thumbnailUrl,
                    size = 130,
                    shape = MaterialTheme.shapes.medium,
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                ) {
                    Text(
                        text = rank.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = album.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = colorScheme.onSurface,
            )
            Text(
                text = album.artists.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = listenTimeString(album.timeListened ?: 0L),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
            )
        }
    }
}

@Composable
private fun WrappedMonthlyChart(
    monthlyPlayTimeMs: List<Long>,
    topMonthIndex: Int?,
    entranceDelayMillis: Int = 0,
) {
    val colorScheme = MaterialTheme.colorScheme
    val maxValue = monthlyPlayTimeMs.maxOrNull() ?: 0L
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .wrappedEntrance(entranceDelayMillis),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.wrapped_monthly),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
            )
            topMonthIndex?.let { index ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.wrapped_monthly_caption,
                        Month.of(index + 1).getDisplayName(TextStyle.FULL, Locale.getDefault()),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                monthlyPlayTimeMs.forEachIndexed { index, value ->
                    val fraction = if (maxValue > 0L) (value.toFloat() / maxValue.toFloat()) else 0f
                    val isTop = index == topMonthIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
                                    .fillMaxHeight(fraction.coerceAtLeast(if (value > 0L) 0.06f else 0.02f))
                                    .clip(MaterialTheme.shapes.small)
                                    .background(
                                        when {
                                            isTop -> colorScheme.primary
                                            value > 0L -> colorScheme.primaryContainer
                                            else -> colorScheme.outlineVariant
                                        },
                                    ),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = Month.of(index + 1).getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isTop) colorScheme.primary else colorScheme.onSurfaceVariant,
                            fontWeight = if (isTop) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedTopSongsList(songs: List<SongWithStats>) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            songs.forEachIndexed { index, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                        modifier = Modifier.width(28.dp),
                    )
                    WrappedArtwork(
                        url = song.thumbnailUrl,
                        size = 48,
                        shape = MaterialTheme.shapes.small,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = song.artistName ?: song.artists.joinToString(", ") { it.name },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.wrapped_plays_count, song.songCountListened),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WrappedArtwork(
    url: String?,
    size: Int,
    shape: androidx.compose.ui.graphics.Shape,
) {
    val colorScheme = MaterialTheme.colorScheme
    if (!url.isNullOrBlank()) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size.dp)
                .clip(shape)
                .background(colorScheme.surfaceVariant),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(shape)
                .background(colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.music_note),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size((size / 2).dp),
            )
        }
    }
}

@Composable
private fun WrappedEmptyState(
    year: Int,
    onExplore: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 32.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ) {
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.auto_awesome),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.wrapped_empty_title, year),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.wrapped_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onExplore,
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Text(stringResource(R.string.wrapped_explore))
            }
        }
    }
}

@Composable
private fun listenTimeString(ms: Long): String {
    val totalMinutes = ms / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L -> stringResource(R.string.wrapped_time_hours, hours, minutes)
        totalMinutes > 0L -> stringResource(R.string.wrapped_time_minutes, totalMinutes)
        else -> stringResource(R.string.wrapped_time_seconds, (ms / 1000L).coerceAtLeast(1L))
    }
}
