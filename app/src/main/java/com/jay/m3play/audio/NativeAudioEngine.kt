/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.audio

import java.nio.ByteBuffer

object NativeAudioEngine {
    init {
        System.loadLibrary("m3audioengine")
    }

    @JvmStatic
    external fun nativeCreate(sampleRate: Int, channels: Int): Long

    @JvmStatic
    external fun nativeDestroy(handle: Long)

    @JvmStatic
    external fun nativeConfigure(handle: Long, sampleRate: Int, channels: Int)

    @JvmStatic
    external fun nativeReset(handle: Long)

    @JvmStatic
    external fun nativeSetEnabled(handle: Long, enabled: Boolean)

    @JvmStatic
    external fun nativeSetPreampDb(handle: Long, db: Float)

    @JvmStatic
    external fun nativeSetBandGains(handle: Long, gains: FloatArray)

    @JvmStatic
    external fun nativeSetBandGain(handle: Long, index: Int, db: Float)

    @JvmStatic
    external fun nativeProcessFloat(handle: Long, buffer: ByteBuffer, frames: Int): Int

    @JvmStatic
    external fun nativeProcessShort(handle: Long, buffer: ByteBuffer, frames: Int): Int

    @JvmStatic
    external fun nativeProcessFloatArray(handle: Long, samples: FloatArray, frames: Int)

    @JvmStatic
    external fun nativeProcessShortArray(handle: Long, samples: ShortArray, frames: Int)

    @JvmStatic
    external fun nativeGetResponse(handle: Long, frequencies: FloatArray, outDb: FloatArray)

    @JvmStatic
    external fun nativeGetVersion(): String
}
