/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.navigation.NavController
import coil3.asDrawable
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import com.jay.m3play.LocalDatabase
import com.jay.m3play.LocalDownloadUtil
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
import com.jay.m3play.db.entities.Album
import com.jay.m3play.extensions.togglePlayPause
import com.jay.m3play.playback.ExoDownloadService
import com.jay.m3play.playback.queues.LocalAlbumRadio
import com.jay.m3play.ui.component.LocalMenuState
import com.jay.m3play.ui.component.NavigationTitle
import com.jay.m3play.ui.component.SongListItem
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
import com.jay.m3play.ui.component.YouTubeGridItem
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.menu.AlbumMenu
import com.jay.m3play.ui.menu.SelectionSongMenu
import com.jay.m3play.ui.menu.SongMenu
import com.jay.m3play.ui.menu.YouTubeAlbumMenu
import com.jay.m3play.ui.utils.ItemWrapper
import com.jay.m3play.utils.makeTimeString
import com.jay.m3play.viewmodels.AlbumViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.io.IOException

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun AlbumScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AlbumViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val database = LocalDatabase.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current ?: return
    val scope = rememberCoroutineScope()

    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val playlistId by viewModel.playlistId.collectAsStateWithLifecycle()
    val albumWithSongs by viewModel.albumWithSongs.collectAsStateWithLifecycle()
    val otherVersions by viewModel.otherVersions.collectAsStateWithLifecycle()

    val wrappedSongs = albumWithSongs?.songs?.map { item -> ItemWrapper(item) }?.toMutableList()
    var selection by remember {
        mutableStateOf(false)
    }

    if (selection) {
        BackHandler {
            selection = false
        }
    }

    val downloadUtil = LocalDownloadUtil.current
    var downloadState by remember {
        mutableIntStateOf(Download.STATE_STOPPED)
    }

    LaunchedEffect(albumWithSongs) {
        val songs = albumWithSongs?.songs?.map { it.id }
        if (songs.isNullOrEmpty()) return@LaunchedEffect
        downloadUtil.downloads.collect { downloads ->
            downloadState =
                if (songs.all { downloads[it]?.state == Download.STATE_COMPLETED }) {
                    Download.STATE_COMPLETED
                } else if (songs.all {
                        downloads[it]?.state == Download.STATE_QUEUED ||
                                downloads[it]?.state == Download.STATE_DOWNLOADING ||
                                downloads[it]?.state == Download.STATE_COMPLETED
                    }
                ) {
                    Download.STATE_DOWNLOADING
                } else {
                    Download.STATE_STOPPED
                }
        }
    }

    val lazyListState = rememberLazyListState()

    val transparentAppBar by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset < 200
        }
    }

    com.jay.m3play.ui.theme.ArtworkExpressiveTheme(
        model = albumWithSongs?.album?.thumbnailUrl,
        initialSeed = albumWithSongs?.album?.themeColor?.let { Color(it) },
    ) {
        val artworkPalette = stagePalette()
        Box(modifier = Modifier.fillMaxSize()) {
            StageScreenBackdrop(seedColor = artworkPalette.accentGlow)

        LazyColumn(
            state = lazyListState,
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
            modifier = Modifier.fillMaxSize()
        ) {
            val albumWithSongs = albumWithSongs
            if (albumWithSongs != null && albumWithSongs.songs.isNotEmpty()) {
                item(key = "album_header") {
                    val isThisAlbumPlaying =
                        isPlaying && mediaMetadata?.album?.id == albumWithSongs.album.id
                    val totalDuration = albumWithSongs.songs.sumOf { it.song.duration }
                    val staticDescription = "${albumWithSongs.album.title} is an album by ${
                        albumWithSongs.artists.joinToString { it.name }
                    }${
                        if (albumWithSongs.album.year != null) ", released in ${albumWithSongs.album.year}" else ""
                    }. This collection features ${albumWithSongs.songs.size} tracks showcasing their musical artistry."
                    var showDescriptionDialog by remember { mutableStateOf(false) }
                    var isDescriptionTruncated by remember { mutableStateOf(false) }

                    val palette = stagePalette()
                    StageHeroSection(
                        modifier = Modifier.animateItem(),
                        seedColor = palette.accentGlow
                    ) {
                        Spacer(Modifier.height(StageSpacing.sm))

                        StageEyebrow(
                            text = buildString {
                                append(stringResource(R.string.album_text))
                                if (albumWithSongs.album.year != null) {
                                    append(" • ${albumWithSongs.album.year}")
                                }
                            }
                        )

                        Spacer(Modifier.height(StageSpacing.lg))

                        StageHeroArtwork(
                            model = albumWithSongs.album.thumbnailUrl,
                            contentDescription = albumWithSongs.album.title,
                            overlay = {
                                StageOverlayButton(
                                    onClick = {
                                        database.query {
                                            update(albumWithSongs.album.toggleLike())
                                        }
                                    },
                                    contentDescription = if (albumWithSongs.album.bookmarkedAt != null) {
                                        stringResource(R.string.saved)
                                    } else {
                                        stringResource(R.string.save)
                                    },
                                    icon = painterResource(
                                        if (albumWithSongs.album.bookmarkedAt != null) {
                                            R.drawable.favorite
                                        } else {
                                            R.drawable.favorite_border
                                        }
                                    ),
                                    active = albumWithSongs.album.bookmarkedAt != null,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(StageSpacing.md)
                                )
                                StageOverlayButton(
                                    onClick = {
                                        CoroutineScope(Dispatchers.IO).launch {
                                            albumWithSongs.album.thumbnailUrl?.let {
                                                saveAlbumImageToGallery(
                                                    context,
                                                    it,
                                                    albumWithSongs.album.title
                                                )
                                            }
                                        }
                                    },
                                    contentDescription = "Guardar imagen en galería",
                                    icon = painterResource(R.drawable.download),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(StageSpacing.md)
                                )
                            }
                        )

                        Spacer(Modifier.height(StageSpacing.xl))

                        Text(
                            text = buildAnnotatedString {
                                albumWithSongs.artists.fastForEachIndexed { index, artist ->
                                    val link = LinkAnnotation.Clickable(artist.id) {
                                        navController.navigate("artist/${artist.id}")
                                    }
                                    withLink(link) {
                                        append(artist.name)
                                    }
                                    if (index != albumWithSongs.artists.lastIndex) {
                                        append(", ")
                                    }
                                }
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.accent,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(StageSpacing.xs))

                        StageTitle(
                            text = albumWithSongs.album.title,
                            maxLines = 3
                        )

                        Spacer(Modifier.height(StageSpacing.sm))

                        StageMetaPills(
                            items = listOf(
                                pluralStringResource(
                                    R.plurals.n_song,
                                    albumWithSongs.songs.size,
                                    albumWithSongs.songs.size
                                ),
                                makeTimeString(totalDuration * 1000L)
                            )
                        )

                        Spacer(Modifier.height(StageSpacing.md))

                        Text(
                            text = staticDescription,
                            style = stageDescriptionStyle(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    if (isDescriptionTruncated) {
                                        showDescriptionDialog = true
                                    }
                                }
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { textLayoutResult ->
                                isDescriptionTruncated = textLayoutResult.hasVisualOverflow
                            }
                        )

                        StageActionRow {
                            StagePrimaryActionButton(
                                text = if (isThisAlbumPlaying) {
                                    stringResource(R.string.pause_action)
                                } else {
                                    stringResource(R.string.play)
                                },
                                playing = isThisAlbumPlaying,
                                onClick = {
                                    if (isThisAlbumPlaying) {
                                        playerConnection.player.pause()
                                    } else if (mediaMetadata?.album?.id == albumWithSongs.album.id) {
                                        playerConnection.player.play()
                                    } else {
                                        playerConnection.service.getAutomix(playlistId)
                                        playerConnection.playQueue(
                                            LocalAlbumRadio(albumWithSongs),
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            StageActionButton(
                                onClick = {
                                    playerConnection.service.getAutomix(playlistId)
                                    playerConnection.playQueue(
                                        LocalAlbumRadio(
                                            albumWithSongs.copy(songs = albumWithSongs.songs.shuffled())
                                        ),
                                    )
                                },
                                contentDescription = stringResource(R.string.shuffle),
                                icon = painterResource(R.drawable.shuffle)
                            )

                            StageActionButton(
                                onClick = {
                                    when (downloadState) {
                                        Download.STATE_COMPLETED, Download.STATE_DOWNLOADING -> {
                                            albumWithSongs.songs.forEach { song ->
                                                DownloadService.sendRemoveDownload(
                                                    context,
                                                    ExoDownloadService::class.java,
                                                    song.id,
                                                    false,
                                                )
                                            }
                                        }
                                        else -> {
                                            albumWithSongs.songs.forEach { song ->
                                                val downloadRequest =
                                                    DownloadRequest
                                                        .Builder(song.id, song.id.toUri())
                                                        .setCustomCacheKey(song.id)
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
                                icon = painterResource(
                                    if (downloadState == Download.STATE_COMPLETED) {
                                        R.drawable.offline
                                    } else {
                                        R.drawable.download
                                    }
                                ),
                                active = downloadState == Download.STATE_COMPLETED,
                                content = if (downloadState == Download.STATE_DOWNLOADING) {
                                    {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp),
                                            color = palette.accent
                                        )
                                    }
                                } else {
                                    null
                                }
                            )

                            StageActionButton(
                                onClick = {
                                    menuState.show {
                                        AlbumMenu(
                                            originalAlbum = Album(
                                                albumWithSongs.album,
                                                albumWithSongs.artists
                                            ),
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                                contentDescription = stringResource(R.string.more_options),
                                icon = painterResource(R.drawable.more_vert)
                            )
                        }

                        Spacer(Modifier.height(StageSpacing.lg))
                    }

                    if (showDescriptionDialog) {
                        AlertDialog(
                            onDismissRequest = { showDescriptionDialog = false },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AsyncImage(
                                        model = albumWithSongs.album.thumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Text(
                                        text = albumWithSongs.album.title,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            },
                            text = {
                                Text(
                                    text = staticDescription,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = { showDescriptionDialog = false },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(stringResource(android.R.string.ok))
                                }
                            },
                        )
                    }
                }

                // Songs list with index numbers, like YouTube Music album tracks
                if (wrappedSongs != null && wrappedSongs.isNotEmpty()) {
                    itemsIndexed(
                        items = wrappedSongs,
                        key = { _, song -> song.item.id },
                    ) { index, songWrapper ->
                        SongListItem(
                            song = songWrapper.item,
                            albumIndex = index + 1,
                            isActive = songWrapper.item.id == mediaMetadata?.id,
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .combinedClickable(
                                    onClick = {
                                        if (!selection) {
                                            if (songWrapper.item.id == mediaMetadata?.id) {
                                                playerConnection.player.togglePlayPause()
                                            } else {
                                                playerConnection.service.getAutomix(playlistId)
                                                playerConnection.playQueue(
                                                    LocalAlbumRadio(
                                                        albumWithSongs,
                                                        startIndex = index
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
                                        }
                                        wrappedSongs.forEach {
                                            it.isSelected = false
                                        }
                                        songWrapper.isSelected = true
                                    },
                                ),
                        )
                    }

                    item(key = "album_footer") {
                        val totalDuration = albumWithSongs.songs.sumOf { it.song.duration }
                        Text(
                            text = buildString {
                                append(pluralStringResource(
                                    R.plurals.n_song,
                                    albumWithSongs.songs.size,
                                    albumWithSongs.songs.size
                                ))
                                append(" • ")
                                append(makeTimeString(totalDuration * 1000L))
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }

                // Other versions
                if (otherVersions.isNotEmpty()) {
                    item(key = "other_versions_title") {
                        NavigationTitle(
                            title = stringResource(R.string.other_versions),
                            modifier = Modifier.animateItem()
                        )
                    }
                    item(key = "other_versions_list") {
                        LazyRow(
                            contentPadding = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).asPaddingValues(),
                        ) {
                            items(
                                items = otherVersions.distinctBy { it.id },
                                key = { it.id },
                            ) { item ->
                                YouTubeGridItem(
                                    item = item,
                                    isActive = mediaMetadata?.album?.id == item.id,
                                    isPlaying = isPlaying,
                                    coroutineScope = scope,
                                    modifier = Modifier
                                        .combinedClickable(
                                            onClick = { navController.navigate("album/${item.id}") },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuState.show {
                                                    YouTubeAlbumMenu(
                                                        albumItem = item,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        )
                                        .animateItem(),
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "loading_indicator") {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(bottom = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ContainedLoadingIndicator()
                    }
                }
            }
        }

        // Top App Bar
        TopAppBar(
            modifier = Modifier.stageGlassTopBar(),
            title = {
                if (selection) {
                    val count = wrappedSongs?.count { it.isSelected } ?: 0
                    Text(
                        text = pluralStringResource(R.plurals.n_song, count, count),
                        style = MaterialTheme.typography.titleLarge
                    )
                } else {
                    StageTopBarTitle(
                        text = albumWithSongs?.album?.title.orEmpty(),
                        visible = !transparentAppBar
                    )
                }
            },
            navigationIcon = {
                StageTopBarButton(
                    onClick = {
                        if (selection) {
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
                    val count = wrappedSongs?.count { it.isSelected } ?: 0
                    IconButton(
                        onClick = {
                            if (count == wrappedSongs?.size) {
                                wrappedSongs.forEach { it.isSelected = false }
                            } else {
                                wrappedSongs?.forEach { it.isSelected = true }
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (count == wrappedSongs?.size) R.drawable.deselect else R.drawable.select_all
                            ),
                            contentDescription = null
                        )
                    }

                    IconButton(
                        onClick = {
                            menuState.show {
                                SelectionSongMenu(
                                    songSelection = wrappedSongs?.filter { it.isSelected }!!.map { it.item },
                                    onDismiss = menuState::dismiss,
                                    clearAction = { selection = false }
                                )
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.more_vert),
                            contentDescription = null
                        )
                    }
                }
            },
            colors = stageTopBarColors(transparent = transparentAppBar && !selection),
            scrollBehavior = scrollBehavior
        )
    }
    }
}

suspend fun saveAlbumImageToGallery(context: Context, imageUrl: String, albumTitle: String) {
    try {
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .build()

        val drawable = context.imageLoader.execute(request).image?.asDrawable(context.resources)

        if (drawable != null) {
            val bitmap = drawable.toBitmap()

            val displayName = "${albumTitle.replace(" ", "_")}.png"
            val mimeType = "image/png"

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }

            val contentResolver = context.contentResolver
            val uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            uri?.let {
                contentResolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Save Picture Success",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    } catch (e: IOException) {
        withContext(Dispatchers.Main) {
            Toast.makeText(
                context,
                "X",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
