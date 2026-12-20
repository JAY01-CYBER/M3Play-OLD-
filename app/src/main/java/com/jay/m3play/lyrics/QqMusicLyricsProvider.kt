/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.lyrics

import android.content.Context
import com.jay.m3play.constants.EnableQqMusicLyricsKey
import com.jay.m3play.utils.dataStore
import com.jay.m3play.utils.get
import com.jay.m3play.shared.lyrics.QqMusicLyricsProvider as SharedQqMusicLyrics

object QqMusicLyricsProvider : LyricsProvider {
    override val name = "QQ Music"

    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableQqMusicLyricsKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = SharedQqMusicLyrics.getLyrics(title, artist, duration, album)
}
