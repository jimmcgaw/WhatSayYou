package com.jimmcgaw.whatsayyou.transcription.whisper

import android.content.res.AssetManager

/**
 * Raw JNI bindings into the whisper.cpp native library built from
 * app/src/main/cpp (source vendored as a git submodule at third_party/whisper.cpp).
 * Callers should go through [com.jimmcgaw.whatsayyou.transcription.WhisperCppTranscriptionEngine]
 * rather than using this object directly.
 */
internal object WhisperLib {
    init {
        System.loadLibrary("whisper_android")
    }

    external fun initContextFromAsset(assetManager: AssetManager, assetPath: String): Long
    external fun freeContext(contextPtr: Long)
    external fun fullTranscribe(contextPtr: Long, numThreads: Int, audioData: FloatArray)
    external fun getFullTranscript(contextPtr: Long): String
}
