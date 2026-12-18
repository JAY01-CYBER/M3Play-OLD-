/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.audio

const val EQ_BAND_COUNT = 10
const val EQ_MAX_GAIN_DB = 12f
const val EQ_MAX_PREAMP_DB = 12f

val EQ_BAND_FREQUENCIES = floatArrayOf(
    31.25f, 62.5f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
)

val EQ_BAND_LABELS = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

enum class EqPreset(
    val id: String,
    val label: String,
    val bandGainsDb: List<Float>,
    val preampDb: Float,
) {
    Flat("flat", "Flat", List(EQ_BAND_COUNT) { 0f }, 0f),
    BassBoost(
        "bass",
        "Bass",
        listOf(6f, 5.5f, 4.5f, 3f, 1.5f, 0f, 0f, 0f, 0f, 0f),
        -3f
    ),
    Vocal(
        "vocal",
        "Vocal",
        listOf(-2f, -1.5f, 0f, 2f, 4f, 4.5f, 3f, 1.5f, 0f, -1f),
        -1f
    ),
    Rock(
        "rock",
        "Rock",
        listOf(4f, 3.5f, 2.5f, 0f, -1f, -1.5f, 0.5f, 2.5f, 3.5f, 4f),
        -2f
    ),
    Jazz(
        "jazz",
        "Jazz",
        listOf(3f, 2.5f, 1.5f, 2f, -1f, -1f, 0f, 1.5f, 2.5f, 3f),
        -1.5f
    ),
    Pop(
        "pop",
        "Pop",
        listOf(-1.5f, -1f, 0f, 2f, 3.5f, 3.5f, 2f, 0f, -1f, -1.5f),
        -1.5f
    ),
    Classical(
        "classical",
        "Classical",
        listOf(3.5f, 3f, 2f, 0f, -0.5f, -0.5f, 0f, 1.5f, 2.5f, 3f),
        -1.5f
    ),
    Electronic(
        "electronic",
        "Electronic",
        listOf(5f, 4f, 2f, 0f, -1.5f, 1.5f, 1f, 2f, 4f, 4.5f),
        -2.5f
    ),
    Custom("custom", "Custom", List(EQ_BAND_COUNT) { 0f }, 0f);

    companion object {
        fun fromId(id: String?): EqPreset = entries.firstOrNull { it.id == id } ?: Flat
    }
}

data class EqualizerSettings(
    val enabled: Boolean = false,
    val preset: EqPreset = EqPreset.Flat,
    val preampDb: Float = 0f,
    val bandGainsDb: List<Float> = List(EQ_BAND_COUNT) { 0f },
) {
    fun normalized(): EqualizerSettings {
        val gains = List(EQ_BAND_COUNT) { index ->
            bandGainsDb.getOrElse(index) { 0f }.coerceIn(-EQ_MAX_GAIN_DB, EQ_MAX_GAIN_DB)
        }
        return copy(
            preampDb = preampDb.coerceIn(-EQ_MAX_PREAMP_DB, EQ_MAX_PREAMP_DB),
            bandGainsDb = gains
        )
    }

    fun withBandGain(index: Int, gainDb: Float): EqualizerSettings {
        if (index !in 0 until EQ_BAND_COUNT) {
            return this
        }
        val gains = bandGainsDb.toMutableList()
        while (gains.size < EQ_BAND_COUNT) {
            gains.add(0f)
        }
        gains[index] = gainDb.coerceIn(-EQ_MAX_GAIN_DB, EQ_MAX_GAIN_DB)
        return copy(preset = EqPreset.Custom, bandGainsDb = gains)
    }

    fun withPreset(newPreset: EqPreset): EqualizerSettings = copy(
        preset = newPreset,
        preampDb = newPreset.preampDb,
        bandGainsDb = newPreset.bandGainsDb
    )
}
