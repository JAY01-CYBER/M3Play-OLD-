/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder

@OptIn(UnstableApi::class)
class NativeEqAudioProcessor(
    private val engine: Engine = NativeEngine,
) : BaseAudioProcessor() {

    interface Engine {
        fun configure(sampleRate: Int, channelCount: Int): Boolean
        fun reset()
        fun processFloat(buffer: ByteBuffer, frames: Int): Boolean
        fun processShort(buffer: ByteBuffer, frames: Int): Boolean
    }

    private object NativeEngine : Engine {
        override fun configure(sampleRate: Int, channelCount: Int): Boolean =
            NativeEqController.configure(sampleRate, channelCount)

        override fun reset() = NativeEqController.reset()

        override fun processFloat(buffer: ByteBuffer, frames: Int): Boolean =
            NativeEqController.processFloat(buffer, frames)

        override fun processShort(buffer: ByteBuffer, frames: Int): Boolean =
            NativeEqController.processShort(buffer, frames)
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT &&
            inputAudioFormat.encoding != C.ENCODING_PCM_FLOAT
        ) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        engine.configure(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytesPerFrame = inputAudioFormat.bytesPerFrame
        if (bytesPerFrame <= 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }
        val frameCount = inputBuffer.remaining() / bytesPerFrame
        val bytes = frameCount * bytesPerFrame
        if (frameCount <= 0 || bytes <= 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }

        val output = replaceOutputBuffer(bytes)
        val inputSlice = inputBuffer.duplicate()
        inputSlice.limit(inputSlice.position() + bytes)
        output.put(inputSlice)
        inputBuffer.position(inputBuffer.position() + bytes)
        output.flip()
        output.order(ByteOrder.nativeOrder())

        when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_FLOAT -> engine.processFloat(output, frameCount)
            C.ENCODING_PCM_16BIT -> engine.processShort(output, frameCount)
        }
    }

    override fun onFlush(metadata: AudioProcessor.StreamMetadata) {
        super.onFlush(metadata)
        engine.reset()
    }

    override fun onReset() {
        super.onReset()
        engine.reset()
    }
}
