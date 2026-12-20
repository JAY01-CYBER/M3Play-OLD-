/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.lyrics

import android.content.Context
import com.jay.m3play.constants.EnableNetEaseLyricsKey
import com.jay.m3play.utils.dataStore
import com.jay.m3play.utils.get
import com.jay.m3play.shared.lyrics.NetEaseLyricsProvider as SharedNetEaseLyrics

object NetEaseLyricsProvider : LyricsProvider {
    override val name = "NetEase"

    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableNetEaseLyricsKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = SharedNetEaseLyrics.getLyrics(title, artist, duration, album)
}
