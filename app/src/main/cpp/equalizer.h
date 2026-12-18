/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

#pragma once

#include <array>
#include <cstddef>
#include <cstdint>
#include <mutex>
#include <vector>

namespace m3audio {

constexpr int kEqBandCount = 10;
constexpr float kEqBandFrequencies[kEqBandCount] = {
    31.25f, 62.5f, 125.0f, 250.0f, 500.0f,
    1000.0f, 2000.0f, 4000.0f, 8000.0f, 16000.0f
};
constexpr float kMaxBandGainDb = 12.0f;
constexpr float kMaxPreampDb = 12.0f;

struct Biquad {
    float b0 = 1.0f;
    float b1 = 0.0f;
    float b2 = 0.0f;
    float a1 = 0.0f;
    float a2 = 0.0f;

    void setIdentity() {
        b0 = 1.0f;
        b1 = 0.0f;
        b2 = 0.0f;
        a1 = 0.0f;
        a2 = 0.0f;
    }

    void setPeaking(double sampleRate, double frequency, double q, double gainDb);

    inline float process(float x, float& z1, float& z2) const {
        const float y = b0 * x + z1;
        z1 = b1 * x - a1 * y + z2;
        z2 = b2 * x - a2 * y;
        return y;
    }
};

class AudioEngine {
public:
    AudioEngine(int sampleRate, int channels);

    void configure(int sampleRate, int channels);
    void reset();
    void setEnabled(bool enabled);
    bool isEnabled() const;
    void setPreampDb(float db);
    void setBandGains(const float* gains, int count);
    void setBandGain(int index, float db);
    void process(float* interleaved, size_t frames);
    void processInt16(int16_t* interleaved, size_t frames);
    void getResponse(const float* frequencies, float* outDb, int count) const;

    int sampleRate() const;
    int channels() const;

private:
    static constexpr size_t kSmoothingBlockFrames = 32;
    static constexpr double kSmoothingSeconds = 0.12;
    static constexpr float kLimiterKnee = 0.90f;
    static constexpr float kLimiterCeiling = 0.999f;

    void resetLocked();
    void applySmoothingLocked(size_t blockFrames);
    inline float softLimit(float x) const;
    inline float nextNoise();
    double responseAt(double frequency) const;

    mutable std::mutex mutex_;
    int sampleRate_ = 48000;
    int channels_ = 2;
    bool enabled_ = false;

    float preampCurrentLinear_ = 1.0f;
    float preampTargetLinear_ = 1.0f;
    std::array<float, kEqBandCount> targetGainDb_{};
    std::array<float, kEqBandCount> currentGainDb_{};
    std::array<Biquad, kEqBandCount> biquads_{};
    std::array<bool, kEqBandCount> bandActive_{};

    std::vector<float> z1_;
    std::vector<float> z2_;
    std::vector<float> scratch_;

    uint32_t rngState_ = 0x9E3779B9u;
};

}  // namespace m3audio
