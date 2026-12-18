/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jay.m3play.R
import com.jay.m3play.constants.ChipSortTypeKey
import com.jay.m3play.constants.LibraryFilter
import com.jay.m3play.ui.component.ExpressiveFilterChipsRow
import com.jay.m3play.ui.component.ExpressiveLibraryHeader
import com.jay.m3play.ui.component.VerticalFastScroller
import com.jay.m3play.utils.rememberEnumPreference

@Composable
fun LibraryScreen(navController: NavController) {
    var filterType by rememberEnumPreference(ChipSortTypeKey, LibraryFilter.LIBRARY)

    val lazyListState = rememberLazyListState()

    val filterContent = @Composable {
        Column {
            ExpressiveLibraryHeader(
                title = stringResource(R.string.filter_library),
            )
            ExpressiveFilterChipsRow(
                chips =
                    listOf(
                        Triple(LibraryFilter.PLAYLISTS, stringResource(R.string.filter_playlists), R.drawable.queue_music),
                        Triple(LibraryFilter.SONGS, stringResource(R.string.filter_songs), R.drawable.music_note),
                        Triple(LibraryFilter.ALBUMS, stringResource(R.string.filter_albums), R.drawable.album),
                        Triple(LibraryFilter.ARTISTS, stringResource(R.string.filter_artists), R.drawable.person),
                    ),
                selectedValue = filterType,
                onValueSelect = { value ->
                    filterType =
                        if (filterType == value) {
                            LibraryFilter.LIBRARY
                        } else {
                            value
                        }
                },
                modifier = Modifier,
            )
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        VerticalFastScroller(
            listState = lazyListState,
            topContentPadding = 16.dp,
            endContentPadding = 0.dp
        ) {
            when (filterType) {
                LibraryFilter.LIBRARY -> LibraryMixScreen(navController, filterContent)
                LibraryFilter.PLAYLISTS -> LibraryPlaylistsScreen(navController, filterContent)
                LibraryFilter.SONGS -> LibrarySongsScreen(
                    navController,
                    { filterType = LibraryFilter.LIBRARY })
                LibraryFilter.ALBUMS -> LibraryAlbumsScreen(
                    navController,
                    { filterType = LibraryFilter.LIBRARY })
                LibraryFilter.ARTISTS -> LibraryArtistsScreen(
                    navController,
                    { filterType = LibraryFilter.LIBRARY })
            }
        }
    }
}
