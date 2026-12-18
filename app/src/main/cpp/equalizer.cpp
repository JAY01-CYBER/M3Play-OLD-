/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

#include "equalizer.h"

#include <algorithm>
#include <cmath>
#include <complex>

namespace m3audio {

namespace {
constexpr double kPi = 3.14159265358979323846;
constexpr double kBandQ = 1.41;
constexpr float kGainEpsilonDb = 0.001f;
constexpr float kBandFloorDb = 0.005f;
constexpr float kOutputClamp = 0.9999f;
}  // namespace

void Biquad::setPeaking(double sampleRate, double frequency, double q, double gainDb) {
    if (std::fabs(gainDb) < kGainEpsilonDb) {
        setIdentity();
        return;
    }
    const double clampedFreq = std::clamp(frequency, 10.0, sampleRate * 0.45);
    const double a = std::pow(10.0, gainDb / 40.0);
    const double w0 = 2.0 * kPi * clampedFreq / sampleRate;
    const double cosW0 = std::cos(w0);
    const double alpha = std::sin(w0) / (2.0 * q);

    const double a0 = 1.0 + alpha / a;
    b0 = static_cast<float>((1.0 + alpha * a) / a0);
    b1 = static_cast<float>((-2.0 * cosW0) / a0);
    b2 = static_cast<float>((1.0 - alpha * a) / a0);
    a1 = static_cast<float>((-2.0 * cosW0) / a0);
    a2 = static_cast<float>((1.0 - alpha / a) / a0);
}

AudioEngine::AudioEngine(int sampleRate, int channels) {
    for (int i = 0; i < kEqBandCount; ++i) {
        biquads_[i].setIdentity();
        bandActive_[i] = false;
    }
    configure(sampleRate, channels);
}

void AudioEngine::configure(int sampleRate, int channels) {
    std::lock_guard<std::mutex> lock(mutex_);
    sampleRate_ = std::clamp(sampleRate, 8000, 384000);
    channels_ = std::clamp(channels, 1, 8);
    z1_.assign(static_cast<size_t>(channels_ * kEqBandCount), 0.0f);
    z2_.assign(static_cast<size_t>(channels_ * kEqBandCount), 0.0f);
    for (int i = 0; i < kEqBandCount; ++i) {
        biquads_[i].setPeaking(
            static_cast<double>(sampleRate_),
            static_cast<double>(kEqBandFrequencies[i]),
            kBandQ,
            static_cast<double>(currentGainDb_[i])
        );
        bandActive_[i] = std::fabs(currentGainDb_[i]) >= kBandFloorDb;
    }
}

void AudioEngine::reset() {
    std::lock_guard<std::mutex> lock(mutex_);
    resetLocked();
}

void AudioEngine::resetLocked() {
    std::fill(z1_.begin(), z1_.end(), 0.0f);
    std::fill(z2_.begin(), z2_.end(), 0.0f);
}

void AudioEngine::setEnabled(bool enabled) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (enabled_ == enabled) {
        return;
    }
    enabled_ = enabled;
    if (!enabled_) {
        resetLocked();
        preampCurrentLinear_ = preampTargetLinear_;
        currentGainDb_ = targetGainDb_;
        for (int i = 0; i < kEqBandCount; ++i) {
            biquads_[i].setPeaking(
                static_cast<double>(sampleRate_),
                static_cast<double>(kEqBandFrequencies[i]),
                kBandQ,
                static_cast<double>(currentGainDb_[i])
            );
            bandActive_[i] = std::fabs(currentGainDb_[i]) >= kBandFloorDb;
        }
    }
}

bool AudioEngine::isEnabled() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return enabled_;
}

void AudioEngine::setPreampDb(float db) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float clamped = std::clamp(db, -kMaxPreampDb, kMaxPreampDb);
    preampTargetLinear_ = std::pow(10.0f, clamped / 20.0f);
}

void AudioEngine::setBandGains(const float* gains, int count) {
    if (!gains || count <= 0) {
        return;
    }
    std::lock_guard<std::mutex> lock(mutex_);
    const int limit = std::min(count, kEqBandCount);
    for (int i = 0; i < limit; ++i) {
        targetGainDb_[i] = std::clamp(gains[i], -kMaxBandGainDb, kMaxBandGainDb);
    }
}

void AudioEngine::setBandGain(int index, float db) {
    if (index < 0 || index >= kEqBandCount) {
        return;
    }
    std::lock_guard<std::mutex> lock(mutex_);
    targetGainDb_[index] = std::clamp(db, -kMaxBandGainDb, kMaxBandGainDb);
}

void AudioEngine::applySmoothingLocked(size_t blockFrames) {
    const float blockSeconds = static_cast<float>(blockFrames) / static_cast<float>(sampleRate_);
    const float maxDeltaDb = static_cast<float>(
        (2.0 * kMaxBandGainDb) * blockSeconds / kSmoothingSeconds
    );
    const float preampRatio = preampTargetLinear_ / std::max(preampCurrentLinear_, 1e-6f);
    const float maxPreampStep = preampCurrentLinear_ * maxDeltaDb * 0.115f;

    if (std::fabs(preampTargetLinear_ - preampCurrentLinear_) <= maxPreampStep) {
        preampCurrentLinear_ = preampTargetLinear_;
    } else {
        preampCurrentLinear_ += (preampTargetLinear_ > preampCurrentLinear_ ? 1.0f : -1.0f) * maxPreampStep;
    }
    (void) preampRatio;

    for (int i = 0; i < kEqBandCount; ++i) {
        const float delta = targetGainDb_[i] - currentGainDb_[i];
        bool changed = false;
        if (std::fabs(delta) <= kGainEpsilonDb) {
            if (currentGainDb_[i] != targetGainDb_[i]) {
                currentGainDb_[i] = targetGainDb_[i];
                changed = true;
            }
        } else {
            const float step = std::clamp(delta, -maxDeltaDb, maxDeltaDb);
            currentGainDb_[i] += step;
            changed = true;
        }
        if (changed) {
            const bool active = std::fabs(currentGainDb_[i]) >= kBandFloorDb;
            bandActive_[i] = active;
            biquads_[i].setPeaking(
                static_cast<double>(sampleRate_),
                static_cast<double>(kEqBandFrequencies[i]),
                kBandQ,
                active ? static_cast<double>(currentGainDb_[i]) : 0.0
            );
        }
    }
}

float AudioEngine::softLimit(float x) const {
    const float ax = std::fabs(x);
    if (ax <= kLimiterKnee) {
        return x;
    }
    const float range = kLimiterCeiling - kLimiterKnee;
    const float shaped = kLimiterKnee + range * std::tanh((ax - kLimiterKnee) / range);
    return std::copysign(std::min(shaped, kOutputClamp), x);
}

float AudioEngine::nextNoise() {
    rngState_ = rngState_ * 1664525u + 1013904223u;
    const float a = static_cast<float>((rngState_ >> 8) & 0xFFFFu) / 65536.0f;
    rngState_ = rngState_ * 1664525u + 1013904223u;
    const float b = static_cast<float>((rngState_ >> 8) & 0xFFFFu) / 65536.0f;
    return a - b;
}

void AudioEngine::process(float* interleaved, size_t frames) {
    if (!interleaved || frames == 0) {
        return;
    }
    std::lock_guard<std::mutex> lock(mutex_);
    if (!enabled_) {
        return;
    }
    const int channels = channels_;
    size_t processed = 0;
    while (processed < frames) {
        const size_t block = std::min(kSmoothingBlockFrames, frames - processed);
        applySmoothingLocked(block);
        const float preamp = preampCurrentLinear_;
        for (size_t f = 0; f < block; ++f) {
            float* frame = interleaved + (processed + f) * static_cast<size_t>(channels);
            for (int ch = 0; ch < channels; ++ch) {
                float sample = frame[ch] * preamp;
                const int base = ch * kEqBandCount;
                for (int band = 0; band < kEqBandCount; ++band) {
                    if (bandActive_[band]) {
                        sample = biquads_[band].process(
                            sample,
                            z1_[static_cast<size_t>(base + band)],
                            z2_[static_cast<size_t>(base + band)]
                        );
                    }
                }
                frame[ch] = softLimit(sample);
            }
        }
        processed += block;
    }
}

void AudioEngine::processInt16(int16_t* interleaved, size_t frames) {
    if (!interleaved || frames == 0) {
        return;
    }
    {
        std::lock_guard<std::mutex> lock(mutex_);
        if (!enabled_) {
            return;
        }
    }
    const int channels = channels_;
    const size_t samples = frames * static_cast<size_t>(channels);
    if (scratch_.size() < samples) {
        scratch_.resize(samples);
    }
    for (size_t i = 0; i < samples; ++i) {
        scratch_[i] = static_cast<float>(interleaved[i]) * (1.0f / 32768.0f);
    }
    process(scratch_.data(), frames);
    for (size_t i = 0; i < samples; ++i) {
        float value = scratch_[i];
        value = std::clamp(value, -0.999969f, 0.999969f);
        float scaled = value * 32767.0f;
        {
            std::lock_guard<std::mutex> lock(mutex_);
            scaled += nextNoise();
        }
        const long rounded = std::lrint(scaled);
        interleaved[i] = static_cast<int16_t>(std::clamp(rounded, -32768L, 32767L));
    }
}

double AudioEngine::responseAt(double frequency) const {
    const double w = 2.0 * kPi * frequency / static_cast<double>(sampleRate_);
    const std::complex<double> z = std::polar(1.0, -w);
    const std::complex<double> z2 = z * z;
    std::complex<double> h(preampTargetLinear_, 0.0);
    for (int band = 0; band < kEqBandCount; ++band) {
        const float gainDb = targetGainDb_[band];
        if (std::fabs(gainDb) < kBandFloorDb) {
            continue;
        }
        Biquad coeff;
        coeff.setPeaking(
            static_cast<double>(sampleRate_),
            static_cast<double>(kEqBandFrequencies[band]),
            kBandQ,
            static_cast<double>(gainDb)
        );
        const std::complex<double> num =
            std::complex<double>(static_cast<double>(coeff.b0)) +
            static_cast<double>(coeff.b1) * z +
            static_cast<double>(coeff.b2) * z2;
        const std::complex<double> den =
            std::complex<double>(1.0) +
            static_cast<double>(coeff.a1) * z +
            static_cast<double>(coeff.a2) * z2;
        h *= num / den;
    }
    return 20.0 * std::log10(std::max(std::abs(h), 1e-9));
}

void AudioEngine::getResponse(const float* frequencies, float* outDb, int count) const {
    if (!frequencies || !outDb || count <= 0) {
        return;
    }
    std::lock_guard<std::mutex> lock(mutex_);
    for (int i = 0; i < count; ++i) {
        outDb[i] = static_cast<float>(responseAt(static_cast<double>(frequencies[i])));
    }
}

int AudioEngine::sampleRate() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return sampleRate_;
}

int AudioEngine::channels() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return channels_;
}

}  // namespace m3audio
