# This file is part of M3 Play.
# License information: see LICENSE in the repository root.
# Copyright and authorship: see Git history and any notices below.

cmake_minimum_required(VERSION 3.22.1)
project(m3audio C CXX)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(ffmpeg_location "${CMAKE_CURRENT_SOURCE_DIR}/ffmpeg")
set(ffmpeg_binaries "${ffmpeg_location}/android-libs/${ANDROID_ABI}")

foreach(ffmpeg_lib avutil swresample avcodec)
    set(ffmpeg_lib_filename lib${ffmpeg_lib}.a)
    set(ffmpeg_lib_file_path ${ffmpeg_binaries}/${ffmpeg_lib_filename})
    add_library(${ffmpeg_lib} STATIC IMPORTED)
    set_target_properties(${ffmpeg_lib} PROPERTIES IMPORTED_LOCATION ${ffmpeg_lib_file_path})
endforeach()

find_library(android_log_lib log)
find_library(android_lib android)

# Media3 FFmpeg audio decoder JNI (official decoder_ffmpeg native bridge).
add_library(ffmpegJNI SHARED ffmpeg_jni.cc)
set_target_properties(ffmpegJNI PROPERTIES
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN ON)
target_include_directories(ffmpegJNI PRIVATE ${ffmpeg_location}/include)
target_link_libraries(ffmpegJNI
    PRIVATE ${android_lib}
    PRIVATE swresample
    PRIVATE avcodec
    PRIVATE avutil
    PRIVATE ${android_log_lib}
    PRIVATE m)
if(ANDROID_ABI STREQUAL "arm64-v8a")
    target_link_options(ffmpegJNI PRIVATE "-Wl,-Bsymbolic")
endif()

# M3 Play native audio engine: float32 10-band equalizer, preamp, soft limiter.
add_library(m3audioengine SHARED
    equalizer.cpp
    m3_audio_engine_jni.cpp)
target_link_libraries(m3audioengine PRIVATE ${android_log_lib} m)
target_compile_options(m3audioengine PRIVATE -O3 -ffunction-sections -fdata-sections)
target_link_options(m3audioengine PRIVATE "-Wl,--gc-sections")
