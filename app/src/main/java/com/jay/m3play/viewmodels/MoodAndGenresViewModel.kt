/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jay.innertube.YouTube
import com.jay.innertube.pages.MoodAndGenres
import com.jay.m3play.utils.reportException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoodAndGenresViewModel
@Inject
constructor() : ViewModel() {
    private val _moodAndGenres = MutableStateFlow<List<MoodAndGenres>?>(null)
    val moodAndGenres: StateFlow<List<MoodAndGenres>?> = _moodAndGenres

    val isRefreshing = MutableStateFlow(false)
    val error = MutableStateFlow<Throwable?>(null)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            isRefreshing.value = true
            error.value = null
            YouTube
                .moodAndGenres()
                .onSuccess {
                    _moodAndGenres.value = it
                }.onFailure {
                    reportException(it)
                    error.value = it
                }
            isRefreshing.value = false
        }
    }
}
