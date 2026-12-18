/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.audio

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jay.m3play.utils.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

class EqualizerRepository(private val context: Context) {

    val settings: Flow<EqualizerSettings> = context.dataStore.data
        .map { readSettings(it) }
        .distinctUntilChanged()

    fun current(): EqualizerSettings = runBlocking {
        readSettings(context.dataStore.data.first())
    }

    suspend fun update(transform: (EqualizerSettings) -> EqualizerSettings) {
        var updated = EqualizerSettings()
        context.dataStore.edit { preferences ->
            updated = transform(readSettings(preferences)).normalized()
            writeSettings(preferences, updated)
        }
        NativeEqController.updateSettings(updated)
    }

    suspend fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    suspend fun applyPreset(preset: EqPreset) = update { it.withPreset(preset) }

    suspend fun setPreampDb(preampDb: Float) = update {
        it.copy(
            preampDb = preampDb.coerceIn(-EQ_MAX_PREAMP_DB, EQ_MAX_PREAMP_DB),
            preset = EqPreset.Custom
        )
    }

    suspend fun setBandGain(index: Int, gainDb: Float) = update { it.withBandGain(index, gainDb) }

    suspend fun reset() = update {
        it.copy(
            preset = EqPreset.Flat,
            preampDb = 0f,
            bandGainsDb = List(EQ_BAND_COUNT) { 0f }
        )
    }

    private fun readSettings(preferences: Preferences): EqualizerSettings {
        val gains = List(EQ_BAND_COUNT) { index ->
            preferences[bandKey(index)] ?: 0f
        }
        return EqualizerSettings(
            enabled = preferences[enabledKey] ?: false,
            preset = EqPreset.fromId(preferences[presetKey]),
            preampDb = preferences[preampKey] ?: 0f,
            bandGainsDb = gains
        ).normalized()
    }

    private fun writeSettings(preferences: MutablePreferences, settings: EqualizerSettings) {
        preferences[enabledKey] = settings.enabled
        preferences[presetKey] = settings.preset.id
        preferences[preampKey] = settings.preampDb
        settings.bandGainsDb.forEachIndexed { index, gain ->
            preferences[bandKey(index)] = gain
        }
    }

    private companion object {
        val enabledKey = booleanPreferencesKey("native_eq_enabled")
        val presetKey = stringPreferencesKey("native_eq_preset")
        val preampKey = floatPreferencesKey("native_eq_preamp_db")

        fun bandKey(index: Int) = floatPreferencesKey("native_eq_band_${index}_db")
    }
}
