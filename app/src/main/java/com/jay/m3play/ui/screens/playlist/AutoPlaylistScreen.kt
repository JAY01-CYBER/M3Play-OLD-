/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens.playlist

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.annotation.SuppressLint
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastSumBy
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.jay.m3play.LocalDatabase
import com.jay.m3play.LocalDownloadUtil
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
import com.jay.m3play.constants.ListItemHeight
import com.jay.m3play.constants.SongSortDescendingKey
import com.jay.m3play.constants.SongSortType
import com.jay.m3play.constants.SongSortTypeKey
import com.jay.m3play.constants.YtmSyncKey
import com.jay.m3play.db.entities.Song
import com.jay.m3play.extensions.toMediaItem
import com.jay.m3play.extensions.togglePlayPause
import com.jay.m3play.playback.ExoDownloadService
import com.jay.m3play.playback.queues.ListQueue
import com.jay.m3play.ui.component.DefaultDialog
import com.jay.m3play.ui.component.EmptyPlaceholder
import com.jay.m3play.ui.component.IconButton
import com.jay.m3play.ui.component.LocalMenuState
import com.jay.m3play.ui.component.YtMusicActionRow
import com.jay.m3play.ui.component.YtMusicCircleActionButton
import com.jay.m3play.ui.component.YtMusicPlayButton
import com.jay.m3play.ui.component.SongListItem
import com.jay.m3play.ui.component.SortHeader
import com.jay.m3play.ui.component.VerticalFastScroller
import com.jay.m3play.ui.menu.SelectionSongMenu
import com.jay.m3play.ui.menu.SongMenu
import com.jay.m3play.ui.utils.ItemWrapper
import com.jay.m3play.ui.utils.backToMain
import com.jay.m3play.utils.makeTimeString
import com.jay.m3play.utils.rememberEnumPreference
import com.jay.m3play.utils.rememberPreference
import com.jay.m3play.viewmodels.AutoPlaylistViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PlaylistType {
    LIKE, DOWNLOAD, UPLOADED, OTHER
}

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun AutoPlaylistScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AutoPlaylistViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val playlist = when (viewModel.playlist) {
        "liked" -> stringResource(R.string.liked)
        "uploaded" -> stringResource(R.string.uploaded_playlist)
        else -> stringResource(R.string.offline)
    }

    val songs by viewModel.likedSongs.collectAsStateWithLifecycle(null)

    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue()) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearching) {
        if (isSearching) {
            focusRequester.requestFocus()
        }
    }

    val (ytmSync) = rememberPreference(YtmSyncKey, true)

    val likeLength = remember(songs) {
        songs?.fastSumBy { it.song.duration } ?: 0
    }

    val playlistId = viewModel.playlist
    val playlistType = when (playlistId) {
        "liked" -> PlaylistType.LIKE
        "downloaded" -> PlaylistType.DOWNLOAD
        "uploaded" -> PlaylistType.UPLOADED
        else -> PlaylistType.OTHER
    }

    val wrappedSongs = remember { mutableStateListOf<ItemWrapper<Song>>() }
    LaunchedEffect(songs) {
        if (songs == null) return@LaunchedEffect
        val wrappers = withContext(Dispatchers.Default) {
            songs!!.map { item -> ItemWrapper(item) }
        }
        wrappedSongs.clear()
        wrappedSongs.addAll(wrappers)
    }

    var selection by remember { mutableStateOf(false) }

    // 🔥 CORRECCIÓN: Limpiar selecciones al salir del modo selección
    LaunchedEffect(selection) {
        if (!selection) {
            wrappedSongs.forEach { it.isSelected = false }
        }
    }

    if (isSearching) {
        BackHandler {
            isSearching = false
            searchQuery = TextFieldValue()
        }
    } else if (selection) {
        BackHandler {
            selection = false
        }
    }


    val downloadUtil = LocalDownloadUtil.current
    var downloadState by remember { mutableIntStateOf(Download.STATE_STOPPED) }

    // Defer sync to background after UI renders
    LaunchedEffect(Unit) {
        if (ytmSync) {
            launch(Dispatchers.IO) {
                delay(300) // Let UI render first
                if (playlistType == PlaylistType.LIKE) viewModel.syncLikedSongs()
            }
        }
    }

    // Defer download state check to avoid blocking UI
    LaunchedEffect(songs) {
        if (songs?.isEmpty() == true) return@LaunchedEffect

        delay(500) // Wait for UI to fully render first

        downloadUtil.downloads.collect { downloads ->
            downloadState =
                if (songs?.all { downloads[it.song.id]?.state == Download.STATE_COMPLETED } == true) {
                    Download.STATE_COMPLETED
                } else if (songs?.all {
                        downloads[it.song.id]?.state == Download.STATE_QUEUED ||
                                downloads[it.song.id]?.state == Download.STATE_DOWNLOADING ||
                                downloads[it.song.id]?.state == Download.STATE_COMPLETED
                    } == true
                ) {
                    Download.STATE_DOWNLOADING
                } else {
                    Download.STATE_STOPPED
                }
        }
    }

    var showRemoveDownloadDialog by remember { mutableStateOf(false) }

    if (showRemoveDownloadDialog) {
        DefaultDialog(
            onDismiss = { showRemoveDownloadDialog = false },
            content = {
                Text(
                    text = stringResource(R.string.remove_download_playlist_confirm, playlist),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            },
            buttons = {
                TextButton(
                    onClick = { showRemoveDownloadDialog = false },
                ) {
                    Text(text = stringResource(android.R.string.cancel))
                }

                TextButton(
                    onClick = {
                        showRemoveDownloadDialog = false
                        songs!!.forEach { song ->
                            DownloadService.sendRemoveDownload(
                                context,
                                ExoDownloadService::class.java,
                                song.song.id,
                                false,
                            )
                        }
                    },
                ) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
        )
    }

    val filteredSongs = remember { mutableStateListOf<ItemWrapper<Song>>() }
    LaunchedEffect(wrappedSongs.size, searchQuery.text) {
        val result = withContext(Dispatchers.Default) {
            if (searchQuery.text.isEmpty()) wrappedSongs.toList()
            else wrappedSongs.filter { wrapper ->
                val song = wrapper.item
                song.song.title.contains(searchQuery.text, true) ||
                        song.artists.any { it.name.contains(searchQuery.text, true) }
            }
        }
        filteredSongs.clear()
        filteredSongs.addAll(result)
    }

    val state = rememberLazyListState()

    val transparentAppBar by remember {
        derivedStateOf {
            state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset < 200
        }
    }

    val (sortType, onSortTypeChange) = rememberEnumPreference(
        SongSortTypeKey,
        SongSortType.CREATE_DATE
    )
    val (sortDescending, onSortDescendingChange) = rememberPreference(SongSortDescendingKey, true)

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalFastScroller(
            listState = state,
            topContentPadding = 16.dp,
            endContentPadding = 0.dp
        ) {
            LazyColumn(
                state = state,
                contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                modifier = Modifier.fillMaxSize()
            ) {
                if (songs != null) {
                    if (songs!!.isEmpty()) {
                        item(key = "empty_placeholder") {
                            EmptyPlaceholder(
                                icon = R.drawable.music_note,
                                text = stringResource(R.string.playlist_is_empty),
                            )
                        }
                    } else {
                        if (!isSearching) {
                            item(key = "playlist_header") {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(Modifier.height(8.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = "Playlist",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    Spacer(Modifier.height(16.dp))

                                    // Centered artwork, like YouTube Music
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 48.dp)
                                    ) {
                                        AsyncImage(
                                            model = songs!![0].song.thumbnailUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }

                                    Spacer(Modifier.height(20.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = playlist,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )

                                        Spacer(Modifier.height(6.dp))

                                        Text(
                                            text = buildString {
                                                append("Playlist")
                                                append(" • ")
                                                append(pluralStringResource(R.plurals.n_song, songs!!.size, songs!!.size))
                                                append(" • ${makeTimeString(likeLength * 1000L)}")
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        Text(
                                            text = when (playlistType) {
                                                PlaylistType.LIKE -> "Your favorite tracks all in one place. Songs you've liked across YouTube Music, automatically synced and ready to play."
                                                PlaylistType.DOWNLOAD -> "All your downloaded songs available offline. Listen anytime, anywhere without an internet connection."
                                                PlaylistType.UPLOADED -> "Your personal music collection. Songs you've uploaded to YouTube Music from your library."
                                                else -> "Your curated collection of songs, perfectly organized for your listening pleasure."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(8.dp))

                                        // YouTube Music style round action row
                                        YtMusicActionRow {
                                            YtMusicCircleActionButton(
                                                onClick = {
                                                    when (downloadState) {
                                                        Download.STATE_COMPLETED, Download.STATE_DOWNLOADING -> {
                                                            showRemoveDownloadDialog = true
                                                        }
                                                        else -> {
                                                            songs!!.forEach { song ->
                                                                val downloadRequest =
                                                                    DownloadRequest
                                                                        .Builder(song.song.id, song.song.id.toUri())
                                                                        .setCustomCacheKey(song.song.id)
                                                                        .setData(song.song.title.toByteArray())
                                                                        .build()
                                                                DownloadService.sendAddDownload(
                                                                    context,
                                                                    ExoDownloadService::class.java,
                                                                    downloadRequest,
                                                                    false,
                                                                )
                                                            }
                                                        }
                                                    }
                                                },
                                                contentDescription = stringResource(R.string.download),
                                            ) {
                                                when (downloadState) {
                                                    Download.STATE_COMPLETED -> Icon(
                                                        painter = painterResource(R.drawable.offline),
                                                        contentDescription = stringResource(R.string.saved),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Download.STATE_DOWNLOADING -> CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(20.dp),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    else -> Icon(
                                                        painter = painterResource(R.drawable.download),
                                                        contentDescription = stringResource(R.string.download),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }

                                            YtMusicPlayButton(
                                                playing = false,
                                                enabled = songs!!.isNotEmpty(),
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        ListQueue(
                                                            title = context.getString(R.string.auto_playlist),
                                                            items = songs!!.map { it.toMediaItem() },
                                                        ),
                                                    )
                                                },
                                                contentDescription = stringResource(R.string.play),
                                            )

                                            YtMusicCircleActionButton(
                                                onClick = {
                                                    playerConnection.playQueue(
                                                        ListQueue(
                                                            title = playlist,
                                                            items = songs!!.shuffled().map { it.toMediaItem() },
                                                        ),
                                                    )
                                                },
                                                contentDescription = stringResource(R.string.shuffle),
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.shuffle),
                                                    contentDescription = stringResource(R.string.shuffle),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }

                                            YtMusicCircleActionButton(
                                                onClick = {
                                                    playerConnection.addToQueue(
                                                        items = songs!!.map { it.toMediaItem() },
                                                    )
                                                },
                                                contentDescription = stringResource(R.string.add_to_queue_content_desc),
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.queue_music),
                                                    contentDescription = stringResource(R.string.add_to_queue_content_desc),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(8.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            SortHeader(
                                                sortType = sortType,
                                                sortDescending = sortDescending,
                                                onSortTypeChange = onSortTypeChange,
                                                onSortDescendingChange = onSortDescendingChange,
                                                sortTypeText = { sortType ->
                                                    when (sortType) {
                                                        SongSortType.CREATE_DATE -> R.string.sort_by_create_date
                                                        SongSortType.NAME -> R.string.sort_by_name
                                                        SongSortType.ARTIST -> R.string.sort_by_artist
                                                        SongSortType.PLAY_TIME -> R.string.sort_by_play_time
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }

                                        Spacer(Modifier.height(8.dp))
                                    }
                                }
                            }
                        }

                        // Songs List con estilo Quick Pick
                        itemsIndexed(
                            items = filteredSongs,
                            key = { _, song -> song.item.song.id },
                        ) { index, songWrapper ->
                            val isFirst = index == 0
                            val isLast = index == filteredSongs.size - 1
                            val isActive = songWrapper.item.song.id == mediaMetadata?.id

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(ListItemHeight)
                                        .background(
                                            if (isActive) MaterialTheme.colorScheme.secondaryContainer
                                            else Color.Transparent
                                        )
                                ) {
                                    SongListItem(
                                        song = songWrapper.item,
                                        isActive = isActive,
                                        isPlaying = isPlaying,
                                        showInLibraryIcon = true,
                                        trailingContent = {
                                            IconButton(
                                                onClick = {
                                                    menuState.show {
                                                        SongMenu(
                                                            originalSong = songWrapper.item,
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
                                        isSelected = songWrapper.isSelected && selection,
                                        inSelectionMode = selection,
                                        onSelectionChange = { songWrapper.isSelected = it },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .combinedClickable(
                                                onClick = {
                                                    if (!selection) {
                                                        if (songWrapper.item.song.id == mediaMetadata?.id) {
                                                            playerConnection.player.togglePlayPause()
                                                        } else {
                                                            playerConnection.playQueue(
                                                                ListQueue(
                                                                    title = playlist,
                                                                    items = songs!!.map { it.toMediaItem() },
                                                                    startIndex = songs!!.indexOfFirst { it.id == songWrapper.item.id }
                                                                ),
                                                            )
                                                        }
                                                    } else {
                                                        songWrapper.isSelected = !songWrapper.isSelected
                                                    }
                                                },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    if (!selection) {
                                                        selection = true
                                                        // ✅ SOLUCIÓN: Solo marcar este ítem como seleccionado
                                                        songWrapper.isSelected = true
                                                    }
                                                },
                                            )
                                    )
                                }

                                // Add 3dp spacer between items (except after last)
                                if (!isLast) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                } else {
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(40.dp))
                        }
                    }
                }
            }
        }

        // Top App Bar
        TopAppBar(
            title = {
                when {
                    selection -> {
                        val count = wrappedSongs.count { it.isSelected }
                        Text(
                            text = pluralStringResource(R.plurals.n_song, count, count),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    isSearching -> {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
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
                    }
                    else -> {
                        Text(
                            text = playlist,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        when {
                            isSearching -> {
                                isSearching = false
                                searchQuery = TextFieldValue()
                                focusManager.clearFocus()
                            }
                            selection -> {
                                selection = false
                            }
                            else -> {
                                navController.navigateUp()
                            }
                        }
                    },
                    onLongClick = {
                        if (!isSearching && !selection) {
                            navController.backToMain()
                        }
                    },
                    animatePress = false,
                ) {
                    Icon(
                        painter = painterResource(
                            if (selection) R.drawable.close else R.drawable.arrow_back
                        ),
                        contentDescription = null
                    )
                }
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
                                SelectionSongMenu(
                                    songSelection = wrappedSongs.filter { it.isSelected }
                                        .map { it.item },
                                    onDismiss = menuState::dismiss,
                                    clearAction = { selection = false },
                                )
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.more_vert),
                            contentDescription = null
                        )
                    }
                } else if (!isSearching) {
                    IconButton(
                        onClick = { isSearching = true }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null
                        )
                    }
                }
            },
            colors = if (transparentAppBar && !selection && !isSearching) {
                TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            } else {
                TopAppBarDefaults.topAppBarColors()
            },
            scrollBehavior = scrollBehavior
        )
    }
}
