/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.jay.innertube.models.AlbumItem
import com.jay.innertube.models.ArtistItem
import com.jay.innertube.models.EpisodeItem
import com.jay.innertube.models.PlaylistItem
import com.jay.innertube.models.PodcastItem
import com.jay.innertube.models.SongItem
import com.jay.innertube.models.WatchEndpoint
import com.jay.innertube.models.YTItem
import com.jay.innertube.utils.parseCookieString
import com.jay.m3play.LocalDatabase
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
import com.jay.m3play.constants.AccountNameKey
import com.jay.m3play.constants.HapticsEnabledKey
import com.jay.m3play.constants.InnerTubeCookieKey
import com.jay.m3play.constants.ListItemHeight
import com.jay.m3play.constants.ListThumbnailSize
import com.jay.m3play.constants.ThumbnailCornerRadius
import com.jay.m3play.db.entities.Album
import com.jay.m3play.db.entities.Artist
import com.jay.m3play.db.entities.LocalItem
import com.jay.m3play.db.entities.Playlist
import com.jay.m3play.db.entities.Song
import com.jay.m3play.extensions.togglePlayPause
import com.jay.m3play.extensions.toMediaItem
import com.jay.m3play.models.toMediaMetadata
import com.jay.m3play.playback.queues.ListQueue
import com.jay.m3play.playback.queues.LocalAlbumRadio
import com.jay.m3play.playback.queues.YouTubeAlbumRadio
import com.jay.m3play.playback.queues.YouTubeQueue
import com.jay.m3play.ui.component.AlbumGridItem
import com.jay.m3play.ui.component.ArtistGridItem
import com.jay.m3play.ui.component.HideOnScrollFAB
import com.jay.m3play.ui.component.LocalMenuState
import com.jay.m3play.ui.component.NavigationTitle
import com.jay.m3play.ui.component.PlaylistGridItem
import com.jay.m3play.ui.component.SongGridItem
import com.jay.m3play.ui.component.SongListItem
import com.jay.m3play.ui.component.StageScreenBackdrop
import com.jay.m3play.ui.component.TimeGreetingCard
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.component.YouTubeGridItem
import com.jay.m3play.ui.component.YouTubeListItem
import com.jay.m3play.ui.component.shimmer.GridItemPlaceHolder
import com.jay.m3play.ui.component.shimmer.ShimmerHost
import com.jay.m3play.ui.component.shimmer.TextPlaceholder
import com.jay.m3play.ui.menu.AlbumMenu
import com.jay.m3play.ui.menu.ArtistMenu
import com.jay.m3play.ui.menu.SongMenu
import com.jay.m3play.ui.menu.YouTubeAlbumMenu
import com.jay.m3play.ui.menu.YouTubeArtistMenu
import com.jay.m3play.ui.menu.YouTubePlaylistMenu
import com.jay.m3play.ui.menu.YouTubeSongMenu
import com.jay.m3play.ui.utils.SnapLayoutInfoProvider
import com.jay.m3play.utils.Haptics
import com.jay.m3play.utils.rememberPreference
import com.jay.m3play.viewmodels.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.random.Random

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
    onOpenSearch: () -> Unit = {},
) {
    val menuState = LocalMenuState.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val hapticsEnabled by rememberPreference(HapticsEnabledKey, defaultValue = true)

    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val recap by viewModel.recap.collectAsStateWithLifecycle()
    val forgottenFavorites by viewModel.forgottenFavorites.collectAsStateWithLifecycle()
    val keepListening by viewModel.keepListening.collectAsStateWithLifecycle()
    val similarRecommendations by viewModel.similarRecommendations.collectAsStateWithLifecycle()
    val accountPlaylists by viewModel.accountPlaylists.collectAsStateWithLifecycle()
    val localPlaylists by viewModel.localPlaylists.collectAsStateWithLifecycle()
    val homeFeed by viewModel.homeFeed.collectAsStateWithLifecycle()
    val homePage = homeFeed.page
    val selectedHomeChip by viewModel.selectedHomeChip.collectAsStateWithLifecycle()
    val explorePage by viewModel.explorePage.collectAsStateWithLifecycle()

    val allLocalItems by viewModel.allLocalItems.collectAsStateWithLifecycle()
    val allYtItems by viewModel.allYtItems.collectAsStateWithLifecycle()

    val isLoading: Boolean by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullRefreshState = rememberPullToRefreshState()

    val quickPicksLazyGridState = rememberLazyGridState()
    val recapLazyGridState = rememberLazyGridState()
    val forgottenFavoritesLazyGridState = rememberLazyGridState()
    val remoteGridStates = remember { mutableMapOf<String, LazyGridState>() }

    val accountName by rememberPreference(AccountNameKey, "")
    val accountImageUrl by viewModel.accountImageUrl.collectAsStateWithLifecycle()
    val innerTubeCookie by rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) {
        "SAPISID" in parseCookieString(innerTubeCookie)
    }
    val url = if (isLoggedIn) accountImageUrl else null

    val scope = rememberCoroutineScope()
    val lazylistState = rememberLazyListState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop =
        backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsStateWithLifecycle()

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            lazylistState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    val localGridItem: @Composable (LocalItem) -> Unit = {
        when (it) {
            is Song -> SongGridItem(
                song = it,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            if (hapticsEnabled) Haptics.click(haptic, context)
                            if (it.id == mediaMetadata?.id) {
                                playerConnection.player.togglePlayPause()
                            } else {
                                playerConnection.playQueue(
                                    YouTubeQueue.radio(it.toMediaMetadata()),
                                )
                            }
                        },
                        onLongClick = {
                            if (hapticsEnabled) Haptics.longPress(haptic, context)
                            menuState.show {
                                SongMenu(
                                    originalSong = it,
                                    navController = navController,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                    ),
                isActive = it.id == mediaMetadata?.id,
                isPlaying = isPlaying,
            )

            is Album -> AlbumGridItem(
                album = it,
                isActive = it.id == mediaMetadata?.album?.id,
                isPlaying = isPlaying,
                coroutineScope = scope,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            if (hapticsEnabled) Haptics.click(haptic, context)
                            navController.navigate("album/${it.id}")
                        },
                        onLongClick = {
                            if (hapticsEnabled) Haptics.longPress(haptic, context)
                            menuState.show {
                                AlbumMenu(
                                    originalAlbum = it,
                                    navController = navController,
                                    onDismiss = menuState::dismiss
                                )
                            }
                        }
                    )
            )

            is Artist -> ArtistGridItem(
                artist = it,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            if (hapticsEnabled) Haptics.click(haptic, context)
                            navController.navigate("artist/${it.id}")
                        },
                        onLongClick = {
                            if (hapticsEnabled) Haptics.longPress(haptic, context)
                            menuState.show {
                                ArtistMenu(
                                    originalArtist = it,
                                    coroutineScope = scope,
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                    ),
            )

            is Playlist -> {}
        }
    }

    val onYtItemClick: (YTItem) -> Unit = { item ->
        if (hapticsEnabled) Haptics.click(haptic, context)
        when (item) {
            is SongItem -> playerConnection.playQueue(
                YouTubeQueue(
                    item.endpoint ?: WatchEndpoint(videoId = item.id),
                    item.toMediaMetadata()
                )
            )

            is AlbumItem -> navController.navigate("album/${item.id}")
            is ArtistItem -> navController.navigate("artist/${item.id}")
            is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
            else -> Unit
        }
    }

    val onYtItemLongClick: (YTItem) -> Unit = { item ->
        if (hapticsEnabled) Haptics.longPress(haptic, context)
        menuState.show {
            when (item) {
                is SongItem -> YouTubeSongMenu(
                    song = item,
                    navController = navController,
                    onDismiss = menuState::dismiss
                )

                is AlbumItem -> YouTubeAlbumMenu(
                    albumItem = item,
                    navController = navController,
                    onDismiss = menuState::dismiss
                )

                is ArtistItem -> YouTubeArtistMenu(
                    artist = item,
                    onDismiss = menuState::dismiss
                )

                is PlaylistItem -> YouTubePlaylistMenu(
                    playlist = item,
                    coroutineScope = scope,
                    onDismiss = menuState::dismiss
                )

                else -> Unit
            }
        }
    }

    val ytGridItem: @Composable (YTItem) -> Unit = { item ->
        YouTubeGridItem(
            item = item,
            isActive = item.id in listOf(mediaMetadata?.album?.id, mediaMetadata?.id),
            isPlaying = isPlaying,
            coroutineScope = scope,
            thumbnailRatio = if (item is SongItem) 16f / 9f else 1f,
            modifier = Modifier.combinedClickable(
                onClick = { onYtItemClick(item) },
                onLongClick = { onYtItemLongClick(item) }
            )
        )
    }

    LaunchedEffect(quickPicks) {
        quickPicksLazyGridState.scrollToItem(0)
    }

    LaunchedEffect(forgottenFavorites) {
        forgottenFavoritesLazyGridState.scrollToItem(0)
    }

    LaunchedEffect(lazylistState, homePage?.continuation, homeFeed.loadingMore, homeFeed.failed) {
        if (homeFeed.failed || homeFeed.refreshing || homeFeed.loadingMore || homePage?.continuation == null) return@LaunchedEffect
        snapshotFlow {
            val layout = lazylistState.layoutInfo
            layout.totalItemsCount > 0 &&
                (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) >= layout.totalItemsCount - 5
        }.distinctUntilChanged().collect { nearEnd ->
            if (nearEnd) viewModel.loadMore()
        }
    }

    PullToRefreshBox(
        state = pullRefreshState,
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refresh,
        indicator = {
            Indicator(
                isRefreshing = isRefreshing,
                state = pullRefreshState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(LocalPlayerAwareWindowInsets.current.asPaddingValues()),
            )
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopStart
        ) {
            StageScreenBackdrop()

            val horizontalLazyGridItemWidthFactor = if (maxWidth * 0.475f >= 320.dp) 0.475f else 0.9f
            val horizontalLazyGridItemWidth = maxWidth * horizontalLazyGridItemWidthFactor
            val compactRows = 4
            val compactGridHeight = ListItemHeight * compactRows

            val quickPicksSnapLayoutInfoProvider = remember(quickPicksLazyGridState) {
                SnapLayoutInfoProvider(
                    lazyGridState = quickPicksLazyGridState,
                    positionInLayout = { layoutSize, itemSize ->
                        (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                    }
                )
            }
            val recapSnapLayoutInfoProvider = remember(recapLazyGridState) {
                SnapLayoutInfoProvider(
                    lazyGridState = recapLazyGridState,
                    positionInLayout = { layoutSize, itemSize ->
                        (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                    }
                )
            }
            val forgottenFavoritesSnapLayoutInfoProvider = remember(forgottenFavoritesLazyGridState) {
                SnapLayoutInfoProvider(
                    lazyGridState = forgottenFavoritesLazyGridState,
                    positionInLayout = { layoutSize, itemSize ->
                        (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                    }
                )
            }

            val quickPicksFlingBehavior = rememberSnapFlingBehavior(quickPicksSnapLayoutInfoProvider)
            val recapFlingBehavior = rememberSnapFlingBehavior(recapSnapLayoutInfoProvider)
            val forgottenFavoritesFlingBehavior = rememberSnapFlingBehavior(forgottenFavoritesSnapLayoutInfoProvider)

            val localSongCompactGrid: @Composable (
                title: String,
                songs: List<Song>,
                gridState: LazyGridState,
                flingBehavior: FlingBehavior,
                modifier: Modifier,
            ) -> Unit = { title, songs, gridState, snapFlingBehavior, modifier ->
                val rows = min(compactRows, songs.size)
                val uniqueSongs = songs.distinctBy { it.id }
                LazyHorizontalGrid(
                    state = gridState,
                    rows = GridCells.Fixed(rows),
                    flingBehavior = snapFlingBehavior,
                    contentPadding = WindowInsets.systemBars
                        .only(WindowInsetsSides.Horizontal)
                        .asPaddingValues(),
                    modifier = modifier
                        .fillMaxWidth()
                        .height(ListItemHeight * rows)
                ) {
                    items(
                        items = uniqueSongs,
                        key = { it.id }
                    ) { originalSong ->
                        val song by database.song(originalSong.id)
                            .collectAsStateWithLifecycle(initialValue = originalSong)

                        SongListItem(
                            song = song!!,
                            showInLibraryIcon = true,
                            isActive = song!!.id == mediaMetadata?.id,
                            isPlaying = isPlaying,
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        if (hapticsEnabled) Haptics.click(haptic, context)
                                        menuState.show {
                                            SongMenu(
                                                originalSong = song!!,
                                                navController = navController,
                                                onDismiss = menuState::dismiss
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.more_vert),
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier
                                .width(horizontalLazyGridItemWidth)
                                .combinedClickable(
                                    onClick = {
                                        if (hapticsEnabled) Haptics.click(haptic, context)
                                        if (song!!.id == mediaMetadata?.id) {
                                            playerConnection.player.togglePlayPause()
                                        } else {
                                            playerConnection.playQueue(YouTubeQueue.radio(song!!.toMediaMetadata()))
                                        }
                                    },
                                    onLongClick = {
                                        if (hapticsEnabled) Haptics.longPress(haptic, context)
                                        menuState.show {
                                            SongMenu(
                                                originalSong = song!!,
                                                navController = navController,
                                                onDismiss = menuState::dismiss
                                            )
                                        }
                                    }
                                )
                        )
                    }
                }
            }

            LazyColumn(
                state = lazylistState,
                contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()
            ) {
                item {
                    TimeGreetingCard(
                        onSearchClick = onOpenSearch,
                        modifier = Modifier.animateItem()
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                            .fillMaxWidth()
                            .animateItem()
                    ) {
                        com.jay.m3play.ui.component.ChipsRow(
                            chips = listOfNotNull(
                                Pair("history", stringResource(R.string.history)),
                                Pair("stats", stringResource(R.string.stats)),
                                Pair("liked", stringResource(R.string.liked)),
                                Pair("downloads", stringResource(R.string.offline)),
                                if (isLoggedIn) Pair(
                                    "account",
                                    stringResource(R.string.account)
                                ) else null
                            ),
                            currentValue = "",
                            onValueUpdate = { value ->
                                when (value) {
                                    "history" -> navController.navigate("history")
                                    "stats" -> navController.navigate("stats")
                                    "liked" -> navController.navigate("auto_playlist/liked")
                                    "downloads" -> navController.navigate("auto_playlist/downloaded")
                                    "account" -> if (isLoggedIn) navController.navigate("account")
                                }
                            },
                            containerColor = stagePalette().surfaceRaised
                        )
                    }
                }

                // Server home feed chips (Mood, Workout, Energize, ...) like YouTube Music.
                homePage?.chips?.takeIf { it.isNotEmpty() }?.let { chips ->
                    item(key = "home_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .animateItem(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            chips.forEach { chip ->
                                val selected = selectedHomeChip == chip.title
                                val palette = stagePalette()
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectHomeChip(chip) },
                                    label = {
                                        Text(
                                            text = chip.title,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, if (selected) Color.Transparent else palette.glassBorder),
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = palette.glass,
                                        labelColor = palette.textSecondary,
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.onAccent,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Quick picks (local library based, like YouTube Music)
                quickPicks?.takeIf { it.isNotEmpty() }?.let { quickPicks ->
                    item {
                        val quickPicksTitle = stringResource(R.string.quick_picks)
                        NavigationTitle(
                            title = quickPicksTitle,
                            modifier = Modifier.animateItem(),
                            onPlayAllClick = {
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = quickPicksTitle,
                                        items = quickPicks.distinctBy { it.id }.map { it.toMediaItem() }
                                    )
                                )
                            }
                        )
                    }

                    item {
                        localSongCompactGrid(
                            stringResource(R.string.quick_picks),
                            quickPicks,
                            quickPicksLazyGridState,
                            quickPicksFlingBehavior,
                            Modifier.animateItem()
                        )
                    }
                }

                // Recap (most played songs in the last 30 days)
                recap?.takeIf { it.isNotEmpty() }?.let { recap ->
                    item {
                        val recapTitle = stringResource(R.string.recap)
                        NavigationTitle(
                            title = recapTitle,
                            modifier = Modifier.animateItem(),
                            onPlayAllClick = {
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = recapTitle,
                                        items = recap.distinctBy { it.id }.map { it.toMediaItem() }
                                    )
                                )
                            }
                        )
                    }

                    item {
                        localSongCompactGrid(
                            stringResource(R.string.recap),
                            recap,
                            recapLazyGridState,
                            recapFlingBehavior,
                            Modifier.animateItem()
                        )
                    }
                }

                // Listen again
                keepListening?.takeIf { it.isNotEmpty() }?.let { keepListening ->
                    item {
                        NavigationTitle(
                            title = stringResource(R.string.keep_listening),
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        val rows = if (keepListening.size > 6) 2 else 1
                        LazyHorizontalGrid(
                            state = rememberLazyGridState(),
                            rows = GridCells.Fixed(rows),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((160.dp + 12.dp + with(LocalDensity.current) {
                                    MaterialTheme.typography.bodyMedium.lineHeight.toDp() +
                                            MaterialTheme.typography.bodySmall.lineHeight.toDp()
                                }) * rows)
                                .animateItem()
                        ) {
                            items(keepListening) {
                                localGridItem(it)
                            }
                        }
                    }
                }

                // YouTube Music home feed sections (Quick picks, Recap, Mixed for you, ...)
                homePage?.sections?.forEachIndexed { sectionIndex, section ->
                    val isSongSection = section.items.isNotEmpty() && section.items.all { it is SongItem }
                    item(key = "section_title_${sectionIndex}_${section.title}") {
                        NavigationTitle(
                            title = section.title,
                            label = section.label,
                            thumbnail = section.thumbnail?.let { thumbnailUrl ->
                                {
                                    val shape =
                                        if (section.endpoint?.isArtistEndpoint == true) CircleShape else RoundedCornerShape(
                                            ThumbnailCornerRadius
                                        )
                                    AsyncImage(
                                        model = thumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(ListThumbnailSize)
                                            .clip(shape)
                                    )
                                }
                            },
                            onClick = section.endpoint?.let { endpoint ->
                                {
                                    navController.navigate(
                                        "youtube_browse/${endpoint.browseId}?params=${java.net.URLEncoder.encode(endpoint.params.orEmpty(), "UTF-8")}"
                                    )
                                }
                            },
                            onPlayAllClick = if (isSongSection) {
                                {
                                    playerConnection.playQueue(
                                        ListQueue(
                                            title = section.title,
                                            items = section.items.filterIsInstance<SongItem>()
                                                .map { it.toMediaMetadata().toMediaItem() }
                                        )
                                    )
                                }
                            } else null,
                            modifier = Modifier.animateItem()
                        )
                    }

                    item(key = "section_items_${sectionIndex}_${section.title}") {
                        if (isSongSection) {
                            // Compact 2-column song list like YouTube Music Quick picks.
                            val rows = min(compactRows, section.items.size)
                            val gridState = remoteGridStates.getOrPut("${sectionIndex}_${section.title}") { LazyGridState() }
                            LazyHorizontalGrid(
                                state = gridState,
                                rows = GridCells.Fixed(rows),
                                contentPadding = WindowInsets.systemBars
                                    .only(WindowInsetsSides.Horizontal)
                                    .asPaddingValues(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(ListItemHeight * rows)
                                    .animateItem()
                            ) {
                                items(
                                    items = section.items.distinctBy { it.id },
                                    key = { it.id }
                                ) { item ->
                                    YouTubeListItem(
                                        item = item,
                                        isActive = item.id == mediaMetadata?.id,
                                        isPlaying = isPlaying,
                                        trailingContent = {
                                            IconButton(onClick = { onYtItemLongClick(item) }) {
                                                Icon(
                                                    painter = painterResource(R.drawable.more_vert),
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .width(horizontalLazyGridItemWidth)
                                            .combinedClickable(
                                                onClick = { onYtItemClick(item) },
                                                onLongClick = { onYtItemLongClick(item) }
                                            )
                                    )
                                }
                            }
                        } else {
                            LazyRow(
                                contentPadding = WindowInsets.systemBars
                                    .only(WindowInsetsSides.Horizontal)
                                    .asPaddingValues(),
                                modifier = Modifier.animateItem()
                            ) {
                                items(items = section.items) { item ->
                                    ytGridItem(item)
                                }
                            }
                        }
                    }
                }

                accountPlaylists?.takeIf { it.isNotEmpty() }?.let { accountPlaylists ->
                    item {
                        NavigationTitle(
                            label = stringResource(R.string.your_ytb_playlists),
                            title = accountName,
                            thumbnail = {
                                if (url != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(url)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .diskCacheKey(url)
                                            .crossfade(false)
                                            .build(),
                                        placeholder = painterResource(id = R.drawable.person),
                                        error = painterResource(id = R.drawable.person),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(ListThumbnailSize)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(id = R.drawable.person),
                                        contentDescription = null,
                                        modifier = Modifier.size(ListThumbnailSize)
                                    )
                                }
                            },
                            onClick = {
                                navController.navigate("account")
                            },
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        LazyRow(
                            contentPadding = WindowInsets.systemBars
                                .only(WindowInsetsSides.Horizontal)
                                .asPaddingValues(),
                            modifier = Modifier.animateItem()
                        ) {
                            items(
                                items = accountPlaylists.distinctBy { it.id },
                                key = { it.id },
                            ) { item ->
                                ytGridItem(item)
                            }
                        }
                    }
                }

                localPlaylists?.takeIf { it.isNotEmpty() }?.let { playlists ->
                    item {
                        NavigationTitle(
                            title = stringResource(R.string.playlists),
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        LazyRow(
                            contentPadding = WindowInsets.systemBars
                                .only(WindowInsetsSides.Horizontal)
                                .asPaddingValues(),
                            modifier = Modifier.animateItem()
                        ) {
                            items(
                                items = playlists,
                                key = { it.id },
                            ) { playlist ->
                                PlaylistGridItem(
                                    playlist = playlist,
                                    context = context,
                                    modifier = Modifier.clickable {
                                        val browseId = playlist.playlist.browseId
                                        if (!playlist.playlist.isEditable && playlist.songCount == 0 && browseId != null && playlist.playlist.remoteSongCount != 0) {
                                            navController.navigate("online_playlist/$browseId")
                                        } else {
                                            navController.navigate("local_playlist/${playlist.id}")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                explorePage?.moodAndGenres?.takeIf { it.isNotEmpty() }?.let { moods ->
                    item {
                        NavigationTitle(
                            title = stringResource(R.string.mood_and_genres),
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.animateItem()
                        ) {
                            items(
                                items = moods,
                                key = { it.endpoint.browseId + it.title },
                            ) { mood ->
                                MoodAndGenresButton(
                                    title = mood.title,
                                    stripeColor = Color(mood.stripeColor),
                                    onClick = {
                                        navController.navigate("youtube_browse/${mood.endpoint.browseId}?params=${mood.endpoint.params}")
                                    },
                                    modifier = Modifier.width(220.dp),
                                )
                            }
                        }
                    }
                }

                similarRecommendations?.forEach {
                    item {
                        NavigationTitle(
                            label = stringResource(R.string.similar_to),
                            title = it.title.title,
                            thumbnail = it.title.thumbnailUrl?.let { thumbnailUrl ->
                                {
                                    val shape =
                                        if (it.title is Artist) CircleShape else RoundedCornerShape(
                                            ThumbnailCornerRadius
                                        )
                                    AsyncImage(
                                        model = thumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(ListThumbnailSize)
                                            .clip(shape)
                                    )
                                }
                            },
                            onClick = {
                                when (it.title) {
                                    is Song -> navController.navigate("album/${it.title.album!!.id}")
                                    is Album -> navController.navigate("album/${it.title.id}")
                                    is Artist -> navController.navigate("artist/${it.title.id}")
                                    is Playlist -> {}
                                }
                            },
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        LazyRow(
                            contentPadding = WindowInsets.systemBars
                                .only(WindowInsetsSides.Horizontal)
                                .asPaddingValues(),
                            modifier = Modifier.animateItem()
                        ) {
                            items(it.items) { item ->
                                ytGridItem(item)
                            }
                        }
                    }
                }

                explorePage?.newReleaseAlbums?.let { newReleaseAlbums ->
                    item {
                        NavigationTitle(
                            title = stringResource(R.string.new_release_albums),
                            onClick = {
                                navController.navigate("new_release")
                            },
                            modifier = Modifier.animateItem()
                        )
                    }

                    item {
                        LazyRow(
                            contentPadding = WindowInsets.systemBars
                                .only(WindowInsetsSides.Horizontal)
                                .asPaddingValues(),
                            modifier = Modifier.animateItem()
                        ) {
                            items(
                                items = newReleaseAlbums,
                                key = { it.id }
                            ) { album ->
                                YouTubeGridItem(
                                    item = album,
                                    isActive = mediaMetadata?.album?.id == album.id,
                                    isPlaying = isPlaying,
                                    coroutineScope = scope,
                                    modifier = Modifier.combinedClickable(
                                        onClick = {
                                            navController.navigate("album/${album.id}")
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            menuState.show {
                                                YouTubeAlbumMenu(
                                                    albumItem = album,
                                                    navController = navController,
                                                    onDismiss = menuState::dismiss
                                                )
                                            }
                                        }
                                    )
                                    .animateItem()
                                )
                            }
                        }
                    }
                }

                if (isLoading && homePage?.sections.isNullOrEmpty()) {
                    item(key = "loading_shimmer") {
                        ShimmerHost(
                            modifier = Modifier.animateItem()
                        ) {
                            TextPlaceholder(
                                height = 36.dp,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .width(250.dp),
                            )
                            LazyRow {
                                items(4) {
                                    GridItemPlaceHolder()
                                }
                            }
                        }
                    }
                }

                forgottenFavorites?.takeIf { it.isNotEmpty() }?.let { forgottenFavorites ->
                    item {
                        val forgottenFavoritesTitle = stringResource(R.string.forgotten_favorites)
                        NavigationTitle(
                            title = forgottenFavoritesTitle,
                            modifier = Modifier.animateItem(),
                            onPlayAllClick = {
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = forgottenFavoritesTitle,
                                        items = forgottenFavorites.distinctBy { it.id }.map { it.toMediaItem() }
                                    )
                                )
                            }
                        )
                    }

                    item {
                        localSongCompactGrid(
                            stringResource(R.string.forgotten_favorites),
                            forgottenFavorites,
                            forgottenFavoritesLazyGridState,
                            forgottenFavoritesFlingBehavior,
                            Modifier.animateItem()
                        )
                    }
                }

                if (homeFeed.loadingMore || homeFeed.refreshing || homeFeed.failed) {
                    item(key = "home_feed_status") {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (homeFeed.failed) {
                                Text(
                                    stringResource(R.string.home_feed_error),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                androidx.compose.material3.FilledTonalButton(onClick = viewModel::retryHome) {
                                    Text(stringResource(R.string.retry_loading))
                                }
                            } else {
                                androidx.compose.material3.ContainedLoadingIndicator()
                            }
                        }
                    }
                }
            }

            HideOnScrollFAB(
                visible = allLocalItems.isNotEmpty() || allYtItems.isNotEmpty(),
                lazyListState = lazylistState,
                icon = R.drawable.shuffle,
                onClick = {
                    val local = when {
                        allLocalItems.isNotEmpty() && allYtItems.isNotEmpty() -> Random.nextFloat() < 0.5
                        allLocalItems.isNotEmpty() -> true
                        else -> false
                    }
                    scope.launch(Dispatchers.Main) {
                        if (local) {
                            when (val luckyItem = allLocalItems.random()) {
                                is Song -> playerConnection.playQueue(YouTubeQueue.radio(luckyItem.toMediaMetadata()))
                                is Album -> {
                                    val albumWithSongs = withContext(Dispatchers.IO) {
                                        database.albumWithSongs(luckyItem.id).first()
                                    }
                                    albumWithSongs?.let {
                                        playerConnection.playQueue(LocalAlbumRadio(it))
                                    }
                                }

                                is Artist -> {}
                                is Playlist -> {}
                            }
                        } else {
                            when (val luckyItem = allYtItems.random()) {
                                is SongItem -> playerConnection.playQueue(YouTubeQueue.radio(luckyItem.toMediaMetadata()))
                                is AlbumItem -> playerConnection.playQueue(YouTubeAlbumRadio(luckyItem.playlistId))
                                is ArtistItem -> luckyItem.radioEndpoint?.let {
                                    playerConnection.playQueue(YouTubeQueue(it))
                                }

                                is PlaylistItem -> luckyItem.playEndpoint?.let {
                                    playerConnection.playQueue(YouTubeQueue(it))
                                }

                                is EpisodeItem -> luckyItem.endpoint?.let {
                                    playerConnection.playQueue(
                                        YouTubeQueue(it, luckyItem.asSongItem().toMediaMetadata())
                                    )
                                }

                                is PodcastItem -> luckyItem.playEndpoint?.let {
                                    playerConnection.playQueue(YouTubeQueue(it))
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}
