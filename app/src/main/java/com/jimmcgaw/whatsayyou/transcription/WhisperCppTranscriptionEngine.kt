package com.jimmcgaw.whatsayyou.transcription

import android.content.Context
import com.jimmcgaw.whatsayyou.transcription.whisper.WhisperLib
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/**
 * Wraps whisper.cpp's native (JNI) inference running the base.en model, bundled as an asset at
 * assets/models/ggml-base.en.bin. base.en is English-only, so [transcribe]'s `language` parameter
 * is accepted for interface compatibility but not passed to the native call. whisper.cpp requires
 * all calls against a given context to happen on a single thread, so native work is confined to a
 * dedicated single-thread dispatcher rather than the shared IO dispatcher.
 */
class WhisperCppTranscriptionEngine(private val context: Context) : TranscriptionEngine {

    private val whisperDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    private val contextPtr: Long by lazy {
        val ptr = WhisperLib.initContextFromAsset(context.assets, MODEL_ASSET_PATH)
        check(ptr != 0L) { "Failed to load whisper.cpp model from $MODEL_ASSET_PATH" }
        ptr
    }

    override suspend fun transcribe(audioFile: File, language: String): TranscriptionResult =
        withContext(whisperDispatcher) {
            val samples = decodeWaveFile(audioFile)
            val numThreads = Runtime.getRuntime().availableProcessors().coerceAtMost(MAX_THREADS)
            WhisperLib.fullTranscribe(contextPtr, numThreads, samples)
            val text = WhisperLib.getFullTranscript(contextPtr).trim()
            if (text.isBlank()) TranscriptionResult.NoSpeechDetected else TranscriptionResult.Success(text)
        }

    private fun decodeWaveFile(file: File): FloatArray {
        val buffer = ByteBuffer.wrap(file.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
        buffer.position(WAV_HEADER_SIZE_BYTES)
        val shortBuffer = buffer.asShortBuffer()
        val samples = ShortArray(shortBuffer.remaining())
        shortBuffer.get(samples)
        return FloatArray(samples.size) { i -> (samples[i] / 32768.0f).coerceIn(-1f, 1f) }
    }

    companion object {
        private const val MODEL_ASSET_PATH = "models/ggml-base.en.bin"
        private const val WAV_HEADER_SIZE_BYTES = 44
        private const val MAX_THREADS = 4
    }
}
