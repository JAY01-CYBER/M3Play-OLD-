/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.innertube.YouTube
import com.jay.innertube.utils.completed
import com.jay.innertube.models.AlbumItem
import com.jay.innertube.models.Artist
import com.jay.innertube.models.PlaylistItem
import com.jay.innertube.models.SongItem
import com.jay.innertube.models.WatchEndpoint
import com.jay.innertube.models.YTItem
import com.jay.innertube.pages.ExplorePage
import com.jay.innertube.pages.HomePage
import com.jay.m3play.constants.InnerTubeCookieKey
import com.jay.m3play.constants.toLocalDateTime
import com.jay.m3play.db.MusicDatabase
import com.jay.m3play.db.entities.Album
import com.jay.m3play.db.entities.LocalItem
import com.jay.m3play.db.entities.Playlist
import com.jay.m3play.db.entities.Song
import com.jay.m3play.models.SimilarRecommendation
import com.jay.m3play.utils.dataStore
import com.jay.m3play.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext context: Context,
    val database: MusicDatabase,
) : ViewModel() {
    val isRefreshing = MutableStateFlow(false)
    val isLoading = MutableStateFlow(false)

    // MEJORA 1: Estado de randomización
    val isRandomizing = MutableStateFlow(false)

    private var homeParams: String? = null
    private val homePager = HomeFeedPager { token ->
        YouTube.home(
            continuation = token,
            params = if (token == null) homeParams else null
        )
    }
    internal val homeFeed = homePager.state

    /** Selected home feed chip, or null for the default home feed. */
    val selectedHomeChip = MutableStateFlow<String?>(null)

    fun selectHomeChip(chip: HomePage.Chip?) {
        val isDeselect = chip == null || chip.title == selectedHomeChip.value
        homeParams = if (isDeselect) null else chip?.endpoint?.params
        selectedHomeChip.value = if (isDeselect) null else chip?.title
        viewModelScope.launch(Dispatchers.IO) {
            isRefreshing.value = true
            try {
                homePager.refresh(clear = true)
                updateRemoteItems()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun loadMore() {
        viewModelScope.launch(Dispatchers.IO) { homePager.loadMore(); updateRemoteItems() }
    }

    fun retryHome() {
        viewModelScope.launch(Dispatchers.IO) {
            if (homeFeed.value.failedRefresh || homeFeed.value.page == null) homePager.refresh() else homePager.loadMore()
            updateRemoteItems()
        }
    }

    val quickPicks = MutableStateFlow<List<Song>?>(null)
    val recap = MutableStateFlow<List<Song>?>(null)
    val forgottenFavorites = MutableStateFlow<List<Song>?>(null)
    val keepListening = MutableStateFlow<List<LocalItem>?>(null)
    val similarRecommendations = MutableStateFlow<List<SimilarRecommendation>?>(null)
    val accountPlaylists = MutableStateFlow<List<PlaylistItem>?>(null)
    val localPlaylists = MutableStateFlow<List<Playlist>?>(null)
    val explorePage = MutableStateFlow<ExplorePage?>(null)
    val recentActivity = MutableStateFlow<List<YTItem>?>(null)
    val recentPlaylistsDb = MutableStateFlow<List<Playlist>?>(null)

    val allLocalItems = MutableStateFlow<List<LocalItem>>(emptyList())
    val allYtItems = MutableStateFlow<List<YTItem>>(emptyList())

    val accountName = MutableStateFlow("Guest")
    val accountImageUrl = MutableStateFlow<String?>(null)

    private suspend fun load(clearHome: Boolean = false) = supervisorScope {
        isLoading.value = true
        val homeRequest = launch { homePager.refresh(clearHome) }
        try {

            quickPicks.value = database.quickPicks()
                .first().shuffled().take(20)

            localPlaylists.value = database.playlistsByNameAsc()
                .first().filter { it.songCount > 0 }.take(10)

            forgottenFavorites.value = database.forgottenFavorites()
                .first().shuffled().take(20)

            val fromTimeStamp = (System.currentTimeMillis() - 86400000 * 7 * 2).toLocalDateTime()

            recap.value = database.mostPlayedSongs(
                (System.currentTimeMillis() - 86400000L * 30).toLocalDateTime(),
                limit = 20,
            ).first().takeIf { it.isNotEmpty() }

            val keepListeningSongs = database.mostPlayedSongs(fromTimeStamp, limit = 15, offset = 5)
                .first().shuffled().take(10)
            val keepListeningAlbums = database.mostPlayedAlbums(fromTimeStamp, limit = 8, offset = 2)
                .first().filter { it.album.thumbnailUrl != null }.shuffled().take(5)
            val keepListeningArtists = database.mostPlayedArtists(fromTimeStamp)
                .first().filter { it.artist.isYouTubeArtist && it.artist.thumbnailUrl != null }
                .shuffled().take(5)
            keepListening.value =
                (keepListeningSongs + keepListeningAlbums + keepListeningArtists).shuffled()

            allLocalItems.value =
                (quickPicks.value.orEmpty() + recap.value.orEmpty() + forgottenFavorites.value.orEmpty() + keepListening.value.orEmpty())
                    .filter { it is Song || it is Album }

            if (YouTube.cookie != null) {
                YouTube.library("FEmusic_liked_playlists").completed().onSuccess {
                    accountPlaylists.value = it.items.filterIsInstance<PlaylistItem>()
                        .filterNot { it.id == "SE" }
                }.onFailure {
                    reportException(it)
                }
            }

            // Similar to artists
            val artistRecommendations =
                database.mostPlayedArtists(fromTimeStamp, limit = 10).first()
                    .filter { it.artist.isYouTubeArtist }
                    .shuffled().take(3)
                    .mapNotNull {
                        val items = mutableListOf<YTItem>()
                        YouTube.artist(it.id).onSuccess { page ->
                            items += page.sections.getOrNull(page.sections.size - 2)?.items.orEmpty()
                            items += page.sections.lastOrNull()?.items.orEmpty()
                        }
                        SimilarRecommendation(
                            title = it,
                            items = items
                                .shuffled()
                                .ifEmpty { return@mapNotNull null }
                        )
                    }
            // Similar to songs
            val songRecommendations =
                database.mostPlayedSongs(fromTimeStamp, limit = 10).first()
                    .filter { it.album != null }
                    .shuffled().take(2)
                    .mapNotNull { song ->
                        val endpoint =
                            YouTube.next(WatchEndpoint(videoId = song.id)).getOrNull()?.relatedEndpoint
                                ?: return@mapNotNull null
                        val page = YouTube.related(endpoint).getOrNull() ?: return@mapNotNull null
                        SimilarRecommendation(
                            title = song,
                            items = (page.songs.shuffled().take(8) +
                                    page.albums.shuffled().take(4) +
                                    page.artists.shuffled().take(4) +
                                    page.playlists.shuffled().take(4))
                                .shuffled()
                                .ifEmpty { return@mapNotNull null }
                        )
                    }
            similarRecommendations.value = (artistRecommendations + songRecommendations).shuffled()

            YouTube.explore().onSuccess { page ->
                val artists: Set<String>
                val favouriteArtists: Set<String>
                database.artistsBookmarkedByCreateDateAsc().first().let { list ->
                    artists = list.map(com.jay.m3play.db.entities.Artist::id).toHashSet()
                    favouriteArtists = list
                        .filter { it.artist.bookmarkedAt != null }
                        .map { it.id }
                        .toHashSet()
                }
                explorePage.value = page.copy(
                    newReleaseAlbums = page.newReleaseAlbums
                        .sortedBy { album ->
                            if (album.artists.orEmpty().any { it.id in favouriteArtists }) 0
                            else if (album.artists.orEmpty().any { it.id in artists }) 1
                            else 2
                        }
                )
            }.onFailure {
                reportException(it)
            }

        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            reportException(error)
        } finally {
            isLoading.value = false
        }
        homeRequest.join()
        updateRemoteItems()
    }

    private fun updateRemoteItems() {
        allYtItems.value = (similarRecommendations.value.orEmpty().flatMap { it.items } +
            homeFeed.value.page?.sections.orEmpty().flatMap { it.items } +
            explorePage.value?.newReleaseAlbums.orEmpty()).distinctBy { it.id }
    }


    // MEJORA 1: Randomización mejorada con inteligencia 80/20
    suspend fun getRandomItem(): YTItem? {
        return try {
            isRandomizing.value = true
            // Delay para feedback visual
            delay(1000)

            val userSongs = mutableListOf<YTItem>()
            val otherSources = mutableListOf<YTItem>()

            // Colectar de Quick Picks
            quickPicks.value?.forEach { song ->
                userSongs.add(SongItem(
                    id = song.id,
                    title = song.title,
                    artists = song.artists.map { Artist(name = it.name, id = it.id) },
                    thumbnail = song.thumbnailUrl ?: "",
                    explicit = false
                ))
            }

            // Colectar de Keep Listening
            keepListening.value?.forEach { item ->
                when (item) {
                    is Song -> userSongs.add(SongItem(
                        id = item.id,
                        title = item.title,
                        artists = item.artists.map { Artist(name = it.name, id = it.id) },
                        thumbnail = item.thumbnailUrl ?: "",
                        explicit = false
                    ))
                    is Album -> otherSources.add(AlbumItem(
                        browseId = item.id,
                        playlistId = item.album.playlistId ?: "",
                        title = item.title,
                        artists = item.artists.map { Artist(name = it.name, id = it.id) },
                        year = item.album.year,
                        thumbnail = item.thumbnailUrl ?: ""
                    ))
                    else -> {}
                }
            }

            // Añadir todas las fuentes de YouTube
            otherSources.addAll(allYtItems.value)

            // Probabilidad: 80% User Songs, 20% Otras Fuentes
            val item = if (userSongs.isNotEmpty() &&
                (otherSources.isEmpty() || Random.nextFloat() < 0.8f)) {
                userSongs.distinctBy { it.id }.shuffled().firstOrNull()
            } else {
                otherSources.distinctBy { it.id }.shuffled().firstOrNull()
            }

            item ?: userSongs.firstOrNull() ?: otherSources.firstOrNull()
        } finally {
            isRandomizing.value = false
        }
    }

    fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch(Dispatchers.IO) {
            isRefreshing.value = true
            try { load() } finally { isRefreshing.value = false }
        }
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            context.dataStore.data.map { it[InnerTubeCookieKey] }
                .distinctUntilChanged().collectLatest { cookie ->
                    YouTube.cookie = cookie
                    accountName.value = "Guest"
                    accountImageUrl.value = null
                    accountPlaylists.value = null
                    supervisorScope {
                        launch {
                            if (!cookie.isNullOrBlank()) {
                                YouTube.accountInfo().onSuccess { accountName.value = it.name }
                                    .onFailure { reportException(it) }
                            }
                        }
                        load(clearHome = true)
                    }
                }
        }
    }
}
