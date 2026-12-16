/**
 * Glossy Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.jay.innertube.models.body

import com.jay.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class LikeBody(
    val context: Context,
    val target: Target,
) {
    /**
     * Target for like/unlike operations.
     * Note: Only one of videoId or playlistId should be set.
     * Using a flat structure instead of sealed class to avoid type discriminator in serialization.
     */
    @Serializable
    data class Target(
        val videoId: String? = null,
        val playlistId: String? = null,
    ) {
        companion object {
            fun video(id: String) = Target(videoId = id)
            fun playlist(id: String) = Target(playlistId = id)
        }
    }
}
