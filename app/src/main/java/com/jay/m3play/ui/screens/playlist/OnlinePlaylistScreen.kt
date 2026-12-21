/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens.playlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.jay.innertube.models.SongItem
import com.jay.innertube.models.WatchEndpoint
import com.jay.m3play.LocalDatabase
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
import com.jay.m3play.constants.HideExplicitKey
import com.jay.m3play.db.entities.PlaylistEntity
import com.jay.m3play.db.entities.PlaylistSongMap
import com.jay.m3play.extensions.metadata
import com.jay.m3play.extensions.toMediaItem
import com.jay.m3play.extensions.togglePlayPause
import com.jay.m3play.models.toMediaMetadata
import com.jay.m3play.playback.queues.YouTubeQueue
import com.jay.m3play.ui.component.LocalMenuState
import com.jay.m3play.ui.component.VerticalFastScroller
import com.jay.m3play.ui.component.StageActionButton
import com.jay.m3play.ui.component.StageActionRow
import com.jay.m3play.ui.component.StageEyebrow
import com.jay.m3play.ui.component.StageHeroArtwork
import com.jay.m3play.ui.component.StageHeroSection
import com.jay.m3play.ui.component.StageMetaPills
import com.jay.m3play.ui.component.StageOverlayButton
import com.jay.m3play.ui.component.StagePrimaryActionButton
import com.jay.m3play.ui.component.StageScreenBackdrop
import com.jay.m3play.ui.component.StageTitle
import com.jay.m3play.ui.component.StageTopBarButton
import com.jay.m3play.ui.component.StageTopBarTitle
import com.jay.m3play.ui.component.stageGlassTopBar
import com.jay.m3play.ui.component.stageTopBarColors
import com.jay.m3play.ui.component.stageDescriptionStyle
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.component.YouTubeListItem
import com.jay.m3play.ui.component.shimmer.ButtonPlaceholder
import com.jay.m3play.ui.component.shimmer.ListItemPlaceHolder
import com.jay.m3play.ui.component.shimmer.ShimmerHost
import com.jay.m3play.ui.component.shimmer.TextPlaceholder
import com.jay.m3play.ui.menu.SelectionMediaMetadataMenu
import com.jay.m3play.ui.menu.YouTubePlaylistMenu
import com.jay.m3play.ui.menu.YouTubeSongMenu
import com.jay.m3play.ui.utils.ItemWrapper
import com.jay.m3play.utils.makeTimeString
import com.jay.m3play.utils.rememberPreference
import com.jay.m3play.viewmodels.OnlinePlaylistViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun OnlinePlaylistScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: OnlinePlaylistViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val database = LocalDatabase.current
    val haptic = LocalHapticFeedback.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val songs by viewModel.playlistSongs.collectAsStateWithLifecycle()
    val dbPlaylist by viewModel.dbPlaylist.collectAsStateWithLifecycle()

    var selection by remember {
        mutableStateOf(false)
    }
    val hideExplicit by rememberPreference(key = HideExplicitKey, defaultValue = false)

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isSearching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    val filteredSongs =
        remember(songs, query) {
            if (query.text.isEmpty()) {
                songs.mapIndexed { index, song -> index to song }
            } else {
                songs
                    .mapIndexed { index, song -> index to song }
                    .filter { (_, song) ->
                        song.title.contains(query.text, ignoreCase = true) ||
                                song.artists.fastAny {
                                    it.name.contains(
                                        query.text,
                                        ignoreCase = true
                                    )
                                }
                    }
            }
        }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isSearching) {
        if (isSearching) {
            focusRequester.requestFocus()
        }
    }
    if (isSearching) {
        BackHandler {
            isSearching = false
            query = TextFieldValue()
        }
    }

    LaunchedEffect(playlist?.id) {
        if (playlist?.id != null) {
            lazyListState.scrollToItem(0)
        }
    }

    val showTopBarTitle by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0
        }
    }

    val contentPadding = LocalPlayerAwareWindowInsets.current.union(WindowInsets.ime)
        .asPaddingValues()
    val wrappedSongs = filteredSongs.map { item -> ItemWrapper(item) }.toMutableList()

    com.jay.m3play.ui.theme.ArtworkExpressiveTheme(
        model = playlist?.thumbnail,
    ) {
        val artworkPalette = stagePalette()
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            StageScreenBackdrop(seedColor = artworkPalette.accentGlow)

        VerticalFastScroller(
            listState = lazyListState,
            topContentPadding = contentPadding.calculateTopPadding(),
            endContentPadding = 0.dp
        ) {
            LazyColumn(
                state = lazyListState,
                contentPadding = contentPadding,
                flingBehavior = ScrollableDefaults.flingBehavior(),
                userScrollEnabled = true,
            ) {
                playlist.let { playlist ->
                    if (playlist != null) {
                        if (!isSearching) {
                            item(key = "playlist_header") {
                                val isThisPlaylistPlaying =
                                    isPlaying && songs.any { it.id == mediaMetadata?.id }

                                fun PlayPlaylist() {
                                    val firstSong = songs.firstOrNull()
                                    when {
                                        playlist.playEndpoint != null -> {
                                            playerConnection.playQueue(
                                                YouTubeQueue(playlist.playEndpoint!!)
                                            )
                                        }
                                        firstSong != null -> {
                                            playerConnection.playQueue(
                                                YouTubeQueue(
                                                    firstSong.endpoint
                                                        ?: WatchEndpoint(videoId = firstSong.id),
                                                    firstSong.toMediaMetadata(),
                                                ),
                                            )
                                        }
                                    }
                                }

                                val palette = stagePalette()
                                StageHeroSection(
                                    modifier = Modifier.animateItem(),
                                    seedColor = palette.accentGlow
                                ) {
                                    Spacer(Modifier.height(StageSpacing.sm))

                                    StageEyebrow(text = "Playlist")

                                    Spacer(Modifier.height(StageSpacing.lg))

                                    StageHeroArtwork(
                                        model = playlist.thumbnail,
                                        contentDescription = playlist.title,
                                        isPlaying = isThisPlaylistPlaying,
                                        overlay = if (playlist.id != "LM") {
                                            {
                                                StageOverlayButton(
                                                    onClick = {
                                                        if (dbPlaylist?.playlist == null) {
                                                            database.transaction {
                                                                val playlistEntity =
                                                                    PlaylistEntity(
                                                                        name = playlist.title,
                                                                        browseId = playlist.id,
                                                                        isEditable = playlist.isEditable,
                                                                        playEndpointParams = playlist.playEndpoint?.params,
                                                                        shuffleEndpointParams = playlist.shuffleEndpoint?.params,
                                                                        radioEndpointParams = playlist.radioEndpoint?.params
                                                                    ).toggleLike()
                                                                insert(playlistEntity)
                                                                songs.map(SongItem::toMediaMetadata)
                                                                    .onEach(::insert)
                                                                    .mapIndexed { index, song ->
                                                                        PlaylistSongMap(
                                                                            songId = song.id,
                                                                            playlistId = playlistEntity.id,
                                                                            position = index
                                                                        )
                                                                    }
                                                                    .forEach(::insert)
                                                            }
                                                        } else {
                                                            database.transaction {
                                                                update(dbPlaylist!!.playlist.toggleLike())
                                                            }
                                                        }
                                                    },
                                                    contentDescription = if (dbPlaylist?.playlist?.bookmarkedAt != null) {
                                                        stringResource(R.string.saved)
                                                    } else {
                                                        stringResource(R.string.save)
                                                    },
                                                    icon = painterResource(
                                                        if (dbPlaylist?.playlist?.bookmarkedAt != null) {
                                                            R.drawable.favorite
                                                        } else {
                                                            R.drawable.favorite_border
                                                        }
                                                    ),
                                                    active = dbPlaylist?.playlist?.bookmarkedAt != null,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(StageSpacing.md)
                                                )
                                            }
                                        } else {
                                            null
                                        }
                                    )

                                    Spacer(Modifier.height(StageSpacing.xl))

                                    playlist.author?.let { artist ->
                                        Text(
                                            text = buildAnnotatedString {
                                                val artistId = artist.id
                                                if (artistId != null) {
                                                    val link = LinkAnnotation.Clickable(artistId) {
                                                        navController.navigate("artist/$artistId")
                                                    }
                                                    withLink(link) {
                                                        append(artist.name)
                                                    }
                                                } else {
                                                    append(artist.name)
                                                }
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = palette.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(StageSpacing.xs))
                                    }

                                    StageTitle(
                                        text = playlist.title,
                                        maxLines = 3
                                    )

                                    Spacer(Modifier.height(StageSpacing.sm))

                                    StageMetaPills(
                                        items = buildList {
                                            add(
                                                playlist.songCountText ?: pluralStringResource(
                                                    R.plurals.n_song,
                                                    songs.size,
                                                    songs.size
                                                )
                                            )
                                            val totalDuration = songs.sumOf { it.duration ?: 0 }
                                            if (totalDuration > 0) {
                                                add(makeTimeString(totalDuration * 1000L))
                                            }
                                        }
                                    )

                                    playlist.description?.takeIf { it.isNotBlank() }?.let { description ->
                                        Spacer(Modifier.height(StageSpacing.md))
                                        Text(
                                            text = description,
                                            style = stageDescriptionStyle(),
                                            textAlign = TextAlign.Center,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    StageActionRow {
                                        StagePrimaryActionButton(
                                            text = if (isThisPlaylistPlaying) {
                                                stringResource(R.string.pause_action)
                                            } else {
                                                stringResource(R.string.play)
                                            },
                                            playing = isThisPlaylistPlaying,
                                            enabled = playlist.playEndpoint != null || songs.isNotEmpty(),
                                            onClick = {
                                                if (isThisPlaylistPlaying) {
                                                    playerConnection.player.pause()
                                                } else {
                                                    PlayPlaylist()
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )

                                        playlist.shuffleEndpoint?.let { shuffleEndpoint ->
                                            StageActionButton(
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        YouTubeQueue(shuffleEndpoint)
                                                    )
                                                },
                                                contentDescription = stringResource(R.string.shuffle),
                                                icon = painterResource(R.drawable.shuffle)
                                            )
                                        }

                                        playlist.radioEndpoint?.let { radioEndpoint ->
                                            StageActionButton(
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        YouTubeQueue(radioEndpoint)
                                                    )
                                                },
                                                contentDescription = stringResource(R.string.radio),
                                                icon = painterResource(R.drawable.radio)
                                            )
                                        }

                                        StageActionButton(
                                            onClick = {
                                                menuState.show {
                                                    YouTubePlaylistMenu(
                                                        playlist = playlist,
                                                        songs = songs,
                                                        coroutineScope = coroutineScope,
                                                        onDismiss = menuState::dismiss,
                                                        selectAction = { selection = true },
                                                        canSelect = true,
                                                    )
                                                }
                                            },
                                            contentDescription = stringResource(R.string.more_options),
                                            icon = painterResource(R.drawable.more_vert)
                                        )
                                    }

                                    Spacer(Modifier.height(StageSpacing.lg))
                                }
                            }
                        }

                        items(
                            items = wrappedSongs,
                        ) { song ->
                            YouTubeListItem(
                                item = song.item.second,
                                albumIndex = null,
                                isActive = mediaMetadata?.id == song.item.second.id,
                                isPlaying = isPlaying,
                                isSelected = song.isSelected && selection,
                                trailingContent = {
                                    IconButton(
                                        onClick = {
                                            menuState.show {
                                                YouTubeSongMenu(
                                                    song = song.item.second,
                                                    navController = navController,
                                                    onDismiss = menuState::dismiss,
                                                )
                                            }
                                        },
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.more_vert),
                                            contentDescription = null,
                                        )
                                    }
                                },
                                modifier =
                                    Modifier
                                        .combinedClickable(
                                            enabled = !hideExplicit || !song.item.second.explicit,
                                            onClick = {
                                                if (!selection) {
                                                    if (song.item.second.id == mediaMetadata?.id) {
                                                        playerConnection.player.togglePlayPause()
                                                    } else {
                                                        playerConnection.service.getAutomix(
                                                            playlistId = playlist.id
                                                        )
                                                        playerConnection.playQueue(
                                                            YouTubeQueue(
                                                                song.item.second.endpoint
                                                                    ?: WatchEndpoint(
                                                                        videoId =
                                                                            song.item.second.id,
                                                                    ),
                                                                song.item.second.toMediaMetadata(),
                                                            ),
                                                        )
                                                    }
                                                } else {
                                                    song.isSelected = !song.isSelected
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (!selection) {
                                                    selection = true
                                                }
                                                wrappedSongs.forEach { it.isSelected = false }
                                                song.isSelected = true
                                            },
                                        )
                                        .alpha(if (hideExplicit && song.item.second.explicit) 0.3f else 1f)
                                        .animateItem(),
                            )
                        }
                    } else {
                        item(key = "shimmer") {
                            ShimmerHost {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 56.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        TextPlaceholder(modifier = Modifier.width(120.dp))
                                        Spacer(Modifier.height(4.dp))
                                        TextPlaceholder(modifier = Modifier.width(80.dp))
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 48.dp)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainer),
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        TextPlaceholder()
                                        Spacer(Modifier.height(8.dp))
                                        TextPlaceholder(modifier = Modifier.width(120.dp))
                                        Spacer(Modifier.height(16.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            ButtonPlaceholder(Modifier.size(44.dp))
                                            Spacer(Modifier.width(16.dp))
                                            ButtonPlaceholder(Modifier.size(56.dp))
                                            Spacer(Modifier.width(16.dp))
                                            ButtonPlaceholder(Modifier.size(44.dp))
                                        }
                                    }
                                }

                                repeat(6) {
                                    ListItemPlaceHolder()
                                }
                            }
                        }
                    }
                }
            }
        }

        TopAppBar(
            modifier = Modifier.stageGlassTopBar(),
            title = {
                if (selection) {
                    val count = wrappedSongs.count { it.isSelected }
                    Text(
                        text = pluralStringResource(R.plurals.n_song, count, count),
                        style = MaterialTheme.typography.titleLarge
                    )
                } else if (isSearching) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                } else {
                    StageTopBarTitle(
                        text = playlist?.title.orEmpty(),
                        visible = showTopBarTitle
                    )
                }
            },
            colors = stageTopBarColors(transparent = !showTopBarTitle && !selection && !isSearching),
            navigationIcon = {
                StageTopBarButton(
                    onClick = {
                        if (isSearching) {
                            isSearching = false
                            query = TextFieldValue()
                        } else if (selection) {
                            selection = false
                        } else {
                            navController.navigateUp()
                        }
                    },
                    icon = painterResource(
                        if (selection) R.drawable.close else R.drawable.arrow_back
                    ),
                    contentDescription = null
                )
            },
            actions = {
                if (selection) {
                    val count = wrappedSongs.count { it.isSelected }
                    IconButton(
                        onClick = {
                            if (count == wrappedSongs.size) {
                                wrappedSongs.forEach { it.isSelected = false }
                            } else {
                                wrappedSongs.forEach { it.isSelected = true }
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (count == wrappedSongs.size) R.drawable.deselect else R.drawable.select_all
                            ),
                            contentDescription = null
                        )
                    }
                    IconButton(
                        onClick = {
                            menuState.show {
                                SelectionMediaMetadataMenu(
                                    songSelection = wrappedSongs.filter { it.isSelected }
                                        .map { it.item.second.toMediaItem().metadata!! },
                                    onDismiss = menuState::dismiss,
                                    clearAction = { selection = false },
                                    currentItems = emptyList()
                                )
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.more_vert),
                            contentDescription = null
                        )
                    }
                } else {
                    if (!isSearching) {
                        IconButton(
                            onClick = { isSearching = true }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.search),
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.union(WindowInsets.ime))
                    .align(Alignment.BottomCenter),
        )
        }
    }
}
