/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

#include <jni.h>
#include <android/log.h>

#include <algorithm>
#include <cstdint>
#include <cstring>
#include <new>
#include <string>

#include "equalizer.h"

namespace {

constexpr const char* kLogTag = "M3AudioEngine";

m3audio::AudioEngine* fromHandle(jlong handle) {
    return reinterpret_cast<m3audio::AudioEngine*>(static_cast<intptr_t>(handle));
}

void logError(const char* message) {
    __android_log_print(ANDROID_LOG_ERROR, kLogTag, "%s", message);
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeCreate(
    JNIEnv*, jclass, jint sampleRate, jint channels) {
    auto* engine = new (std::nothrow) m3audio::AudioEngine(sampleRate, channels);
    return static_cast<jlong>(reinterpret_cast<intptr_t>(engine));
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeDestroy(JNIEnv*, jclass, jlong handle) {
    delete fromHandle(handle);
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeConfigure(
    JNIEnv*, jclass, jlong handle, jint sampleRate, jint channels) {
    if (auto* engine = fromHandle(handle)) {
        engine->configure(sampleRate, channels);
    }
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeReset(JNIEnv*, jclass, jlong handle) {
    if (auto* engine = fromHandle(handle)) {
        engine->reset();
    }
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeSetEnabled(
    JNIEnv*, jclass, jlong handle, jboolean enabled) {
    if (auto* engine = fromHandle(handle)) {
        engine->setEnabled(enabled == JNI_TRUE);
    }
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeSetPreampDb(
    JNIEnv*, jclass, jlong handle, jfloat db) {
    if (auto* engine = fromHandle(handle)) {
        engine->setPreampDb(static_cast<float>(db));
    }
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeSetBandGains(
    JNIEnv* env, jclass, jlong handle, jfloatArray gains) {
    if (!gains) {
        return;
    }
    auto* engine = fromHandle(handle);
    if (!engine) {
        return;
    }
    const jsize length = env->GetArrayLength(gains);
    std::vector<float> values(static_cast<size_t>(length));
    env->GetFloatArrayRegion(gains, 0, length, values.data());
    engine->setBandGains(values.data(), static_cast<int>(values.size()));
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeSetBandGain(
    JNIEnv*, jclass, jlong handle, jint index, jfloat db) {
    if (auto* engine = fromHandle(handle)) {
        engine->setBandGain(static_cast<int>(index), static_cast<float>(db));
    }
}

JNIEXPORT jint JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeProcessFloat(
    JNIEnv* env, jclass, jlong handle, jobject buffer, jint frames) {
    auto* engine = fromHandle(handle);
    if (!engine || !buffer || frames <= 0) {
        return -1;
    }
    void* address = env->GetDirectBufferAddress(buffer);
    if (!address) {
        return -2;
    }
    const jlong capacity = env->GetDirectBufferCapacity(buffer);
    const size_t channels = static_cast<size_t>(engine->channels());
    const size_t required = static_cast<size_t>(frames) * channels * sizeof(float);
    if (capacity < static_cast<jlong>(required)) {
        return -3;
    }
    engine->process(static_cast<float*>(address), static_cast<size_t>(frames));
    return 0;
}

JNIEXPORT jint JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeProcessShort(
    JNIEnv* env, jclass, jlong handle, jobject buffer, jint frames) {
    auto* engine = fromHandle(handle);
    if (!engine || !buffer || frames <= 0) {
        return -1;
    }
    void* address = env->GetDirectBufferAddress(buffer);
    if (!address) {
        return -2;
    }
    const jlong capacity = env->GetDirectBufferCapacity(buffer);
    const size_t channels = static_cast<size_t>(engine->channels());
    const size_t required = static_cast<size_t>(frames) * channels * sizeof(int16_t);
    if (capacity < static_cast<jlong>(required)) {
        return -3;
    }
    engine->processInt16(static_cast<int16_t*>(address), static_cast<size_t>(frames));
    return 0;
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeProcessFloatArray(
    JNIEnv* env, jclass, jlong handle, jfloatArray samples, jint frames) {
    auto* engine = fromHandle(handle);
    if (!engine || !samples || frames <= 0) {
        return;
    }
    const size_t channels = static_cast<size_t>(engine->channels());
    const jsize length = env->GetArrayLength(samples);
    const size_t required = static_cast<size_t>(frames) * channels;
    if (static_cast<size_t>(length) < required) {
        return;
    }
    std::vector<float> values(required);
    env->GetFloatArrayRegion(samples, 0, static_cast<jsize>(required), values.data());
    engine->process(values.data(), static_cast<size_t>(frames));
    env->SetFloatArrayRegion(samples, 0, static_cast<jsize>(required), values.data());
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeProcessShortArray(
    JNIEnv* env, jclass, jlong handle, jshortArray samples, jint frames) {
    auto* engine = fromHandle(handle);
    if (!engine || !samples || frames <= 0) {
        return;
    }
    const size_t channels = static_cast<size_t>(engine->channels());
    const jsize length = env->GetArrayLength(samples);
    const size_t required = static_cast<size_t>(frames) * channels;
    if (static_cast<size_t>(length) < required) {
        return;
    }
    std::vector<int16_t> values(required);
    env->GetShortArrayRegion(samples, 0, static_cast<jsize>(required), values.data());
    engine->processInt16(values.data(), static_cast<size_t>(frames));
    env->SetShortArrayRegion(samples, 0, static_cast<jsize>(required), values.data());
}

JNIEXPORT void JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeGetResponse(
    JNIEnv* env, jclass, jlong handle, jfloatArray frequencies, jfloatArray outDb) {
    auto* engine = fromHandle(handle);
    if (!engine || !frequencies || !outDb) {
        return;
    }
    const jsize count = env->GetArrayLength(frequencies);
    if (env->GetArrayLength(outDb) < count) {
        return;
    }
    std::vector<float> freqs(static_cast<size_t>(count));
    std::vector<float> response(static_cast<size_t>(count));
    env->GetFloatArrayRegion(frequencies, 0, count, freqs.data());
    engine->getResponse(freqs.data(), response.data(), static_cast<int>(count));
    env->SetFloatArrayRegion(outDb, 0, count, response.data());
}

JNIEXPORT jstring JNICALL
Java_com_jay_m3play_audio_NativeAudioEngine_nativeGetVersion(JNIEnv* env, jclass) {
    const std::string version = "M3 Audio Engine 1.0 (float32, 10-band EQ, soft limiter)";
    return env->NewStringUTF(version.c_str());
}

}  // extern "C"
