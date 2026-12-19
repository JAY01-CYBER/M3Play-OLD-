/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.m3play.db.MusicDatabase
import com.jay.m3play.db.entities.Album
import com.jay.m3play.db.entities.Artist
import com.jay.m3play.db.entities.SongWithStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

data class WrappedUiState(
    val year: Int = LocalDate.now().year,
    val loading: Boolean = true,
    val totalPlayTimeMs: Long = 0L,
    val totalPlays: Int = 0,
    val uniqueSongs: Int = 0,
    val uniqueArtists: Int = 0,
    val uniqueAlbums: Int = 0,
    val topSongs: List<SongWithStats> = emptyList(),
    val topArtists: List<Artist> = emptyList(),
    val topAlbums: List<Album> = emptyList(),
    val monthlyPlayTimeMs: List<Long> = List(12) { 0L },
) {
    val hasData: Boolean get() = totalPlayTimeMs > 0L || totalPlays > 0

    val topMonthIndex: Int?
        get() = monthlyPlayTimeMs.indices
            .maxByOrNull { monthlyPlayTimeMs[it] }
            ?.takeIf { monthlyPlayTimeMs[it] > 0L }
}

private data class WrappedTotals(
    val totalPlayTimeMs: Long,
    val totalPlays: Int,
    val uniqueSongs: Int,
    val uniqueArtists: Int,
    val uniqueAlbums: Int,
    val monthlyPlayTimeMs: List<Long>,
)

private data class WrappedTops(
    val songs: List<SongWithStats>,
    val artists: List<Artist>,
    val albums: List<Album>,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WrappedViewModel
@Inject
constructor(
    private val database: MusicDatabase,
) : ViewModel() {

    private val _selectedYear = MutableStateFlow(LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    val availableYears: StateFlow<List<Int>> = database.firstEvent()
        .map { first ->
            val currentYear = LocalDate.now().year
            val firstYear = first?.event?.timestamp?.year ?: currentYear
            (minOf(firstYear, currentYear)..currentYear).toList().reversed()
        }
        .catch { emit(listOf(LocalDate.now().year)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = listOf(LocalDate.now().year),
        )

    val uiState: StateFlow<WrappedUiState> = _selectedYear
        .flatMapLatest { year -> wrappedStateForYear(year) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WrappedUiState(year = LocalDate.now().year),
        )

    fun selectYear(year: Int) {
        _selectedYear.value = year
    }

    private fun wrappedStateForYear(year: Int): Flow<WrappedUiState> {
        val startOfYear = LocalDateTime.of(year, 1, 1, 0, 0)
        val endOfYear = LocalDateTime.of(year + 1, 1, 1, 0, 0).minusSeconds(1)

        val totals: Flow<WrappedTotals> = combine(
            database.getTotalPlayTimeInRange(startOfYear, endOfYear),
            database.getUniqueSongCountInRange(startOfYear, endOfYear),
            database.getUniqueArtistCountInRange(startOfYear, endOfYear),
            database.getUniqueAlbumCountInRange(startOfYear, endOfYear),
            database.eventsInRange(startOfYear, endOfYear),
        ) { totalTime, songs, artists, albums, events ->
            val monthly = LongArray(12)
            for (event in events) {
                val monthIndex = event.timestamp.monthValue - 1
                if (monthIndex in monthly.indices) {
                    monthly[monthIndex] += event.playTime
                }
            }
            WrappedTotals(
                totalPlayTimeMs = totalTime ?: 0L,
                totalPlays = events.size,
                uniqueSongs = songs,
                uniqueArtists = artists,
                uniqueAlbums = albums,
                monthlyPlayTimeMs = monthly.toList(),
            )
        }

        val tops: Flow<WrappedTops> = combine(
            database.mostPlayedSongsStats(startOfYear, limit = 5, toTimeStamp = endOfYear),
            database.mostPlayedArtists(startOfYear, limit = 5, toTimeStamp = endOfYear),
            database.mostPlayedAlbums(startOfYear, limit = 5, toTimeStamp = endOfYear),
        ) { songs, artists, albums ->
            WrappedTops(songs = songs, artists = artists, albums = albums)
        }

        return combine(totals, tops) { t, top ->
            WrappedUiState(
                year = year,
                loading = false,
                totalPlayTimeMs = t.totalPlayTimeMs,
                totalPlays = t.totalPlays,
                uniqueSongs = t.uniqueSongs,
                uniqueArtists = t.uniqueArtists,
                uniqueAlbums = t.uniqueAlbums,
                topSongs = top.songs,
                topArtists = top.artists,
                topAlbums = top.albums,
                monthlyPlayTimeMs = t.monthlyPlayTimeMs,
            )
        }.catch { emit(WrappedUiState(year = year, loading = false)) }
    }
}
