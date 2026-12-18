/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.audio

import java.nio.ByteBuffer
import java.nio.ByteOrder

object NativeEqController {
    private const val DEFAULT_SAMPLE_RATE = 48000
    private const val DEFAULT_CHANNELS = 2

    private val lock = Any()
    private var handle = 0L
    private var sampleRate = 0
    private var channels = 0
    private var settings = EqualizerSettings()
    private var nativeAvailable = true

    fun configure(sampleRate: Int, channelCount: Int): Boolean = synchronized(lock) {
        if (!nativeAvailable) {
            return false
        }
        if (handle != 0L && this.sampleRate == sampleRate && this.channels == channelCount) {
            NativeAudioEngine.nativeReset(handle)
            return true
        }
        recreateEngineLocked(sampleRate, channelCount)
        NativeAudioEngine.nativeReset(handle)
        handle != 0L
    }

    fun updateSettings(newSettings: EqualizerSettings): Unit = synchronized(lock) {
        settings = newSettings.normalized()
        if (!nativeAvailable) {
            return@synchronized
        }
        if (handle == 0L) {
            recreateEngineLocked(DEFAULT_SAMPLE_RATE, DEFAULT_CHANNELS)
        }
        applySettingsLocked()
    }

    fun updateSettingsBlocking(newSettings: EqualizerSettings) = updateSettings(newSettings)

    fun reset(): Unit = synchronized(lock) {
        if (handle != 0L && nativeAvailable) {
            NativeAudioEngine.nativeReset(handle)
        }
    }

    fun processFloat(buffer: ByteBuffer, frames: Int): Boolean = synchronized(lock) {
        if (handle == 0L || frames <= 0 || !nativeAvailable) {
            return false
        }
        val result = NativeAudioEngine.nativeProcessFloat(handle, buffer, frames)
        if (result == 0) {
            return true
        }
        if (result == -2) {
            processFloatArrayLocked(buffer, frames)
            return true
        }
        false
    }

    fun processShort(buffer: ByteBuffer, frames: Int): Boolean = synchronized(lock) {
        if (handle == 0L || frames <= 0 || !nativeAvailable) {
            return false
        }
        val result = NativeAudioEngine.nativeProcessShort(handle, buffer, frames)
        if (result == 0) {
            return true
        }
        if (result == -2) {
            processShortArrayLocked(buffer, frames)
            return true
        }
        false
    }

    fun responseDb(frequencies: FloatArray): FloatArray = synchronized(lock) {
        val out = FloatArray(frequencies.size)
        if (!nativeAvailable) {
            return out
        }
        if (handle == 0L) {
            recreateEngineLocked(DEFAULT_SAMPLE_RATE, DEFAULT_CHANNELS)
        }
        if (handle != 0L) {
            NativeAudioEngine.nativeGetResponse(handle, frequencies, out)
        }
        out
    }

    fun nativeVersion(): String = synchronized(lock) {
        if (!nativeAvailable) {
            return@synchronized "Native engine unavailable"
        }
        runCatching { NativeAudioEngine.nativeGetVersion() }.getOrDefault("M3 Audio Engine")
    }

    private fun recreateEngineLocked(newSampleRate: Int, newChannels: Int) {
        runCatching {
            if (handle != 0L) {
                NativeAudioEngine.nativeDestroy(handle)
                handle = 0L
            }
            handle = NativeAudioEngine.nativeCreate(newSampleRate, newChannels)
            sampleRate = newSampleRate
            channels = newChannels
            if (handle != 0L) {
                applySettingsLocked()
            }
        }.onFailure {
            nativeAvailable = false
            handle = 0L
        }
    }

    private fun applySettingsLocked() {
        if (handle == 0L) {
            return
        }
        NativeAudioEngine.nativeSetEnabled(handle, settings.enabled)
        NativeAudioEngine.nativeSetPreampDb(handle, settings.preampDb)
        NativeAudioEngine.nativeSetBandGains(handle, settings.bandGainsDb.toFloatArray())
    }

    private fun processFloatArrayLocked(buffer: ByteBuffer, frames: Int) {
        val samples = FloatArray(frames * channels)
        val duplicate = buffer.duplicate().order(ByteOrder.nativeOrder())
        duplicate.position(0)
        duplicate.asFloatBuffer().get(samples)
        NativeAudioEngine.nativeProcessFloatArray(handle, samples, frames)
        duplicate.position(0)
        duplicate.asFloatBuffer().put(samples)
    }

    private fun processShortArrayLocked(buffer: ByteBuffer, frames: Int) {
        val samples = ShortArray(frames * channels)
        val duplicate = buffer.duplicate().order(ByteOrder.nativeOrder())
        duplicate.position(0)
        duplicate.asShortBuffer().get(samples)
        NativeAudioEngine.nativeProcessShortArray(handle, samples, frames)
        duplicate.position(0)
        duplicate.asShortBuffer().put(samples)
    }
}
