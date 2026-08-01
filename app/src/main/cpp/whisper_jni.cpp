#include <jni.h>
#include <android/asset_manager.h>
#include <android/asset_manager_jni.h>
#include <android/log.h>
#include <string>
#include "whisper.h"

#define TAG "WhisperJNI"
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, TAG, __VA_ARGS__)

extern "C" {

static size_t asset_read(void *ctx, void *output, size_t read_size) {
    return AAsset_read((AAsset *) ctx, output, read_size);
}

static bool asset_is_eof(void *ctx) {
    return AAsset_getRemainingLength64((AAsset *) ctx) <= 0;
}

static void asset_close(void *ctx) {
    AAsset_close((AAsset *) ctx);
}

JNIEXPORT jlong JNICALL
Java_com_jimmcgaw_whatsayyou_transcription_whisper_WhisperLib_initContextFromAsset(
        JNIEnv *env, jobject thiz, jobject asset_manager, jstring asset_path_str) {
    (void) thiz;

    AAssetManager *native_asset_manager = AAssetManager_fromJava(env, asset_manager);
    const char *asset_path_chars = env->GetStringUTFChars(asset_path_str, nullptr);
    AAsset *asset = AAssetManager_open(native_asset_manager, asset_path_chars, AASSET_MODE_STREAMING);
    if (!asset) {
        LOGW("Failed to open model asset '%s'", asset_path_chars);
        env->ReleaseStringUTFChars(asset_path_str, asset_path_chars);
        return 0;
    }
    env->ReleaseStringUTFChars(asset_path_str, asset_path_chars);

    whisper_model_loader loader{};
    loader.context = asset;
    loader.read = &asset_read;
    loader.eof = &asset_is_eof;
    loader.close = &asset_close;

    struct whisper_context *context = whisper_init_with_params(&loader, whisper_context_default_params());
    return (jlong) context;
}

JNIEXPORT void JNICALL
Java_com_jimmcgaw_whatsayyou_transcription_whisper_WhisperLib_freeContext(
        JNIEnv *env, jobject thiz, jlong context_ptr) {
    (void) env;
    (void) thiz;
    whisper_free((struct whisper_context *) context_ptr);
}

JNIEXPORT void JNICALL
Java_com_jimmcgaw_whatsayyou_transcription_whisper_WhisperLib_fullTranscribe(
        JNIEnv *env, jobject thiz, jlong context_ptr, jint num_threads, jfloatArray audio_data) {
    (void) thiz;

    auto *context = (struct whisper_context *) context_ptr;
    jfloat *audio_data_arr = env->GetFloatArrayElements(audio_data, nullptr);
    const jsize audio_data_length = env->GetArrayLength(audio_data);

    struct whisper_full_params params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
    params.print_realtime = false;
    params.print_progress = false;
    params.print_timestamps = false;
    params.print_special = false;
    params.translate = false;
    params.language = "en";
    params.n_threads = num_threads;
    params.no_context = true;
    params.single_segment = false;

    if (whisper_full(context, params, audio_data_arr, audio_data_length) != 0) {
        LOGW("whisper_full failed");
    }

    env->ReleaseFloatArrayElements(audio_data, audio_data_arr, JNI_ABORT);
}

JNIEXPORT jstring JNICALL
Java_com_jimmcgaw_whatsayyou_transcription_whisper_WhisperLib_getFullTranscript(
        JNIEnv *env, jobject thiz, jlong context_ptr) {
    (void) thiz;

    auto *context = (struct whisper_context *) context_ptr;
    const int segment_count = whisper_full_n_segments(context);

    std::string transcript;
    for (int i = 0; i < segment_count; i++) {
        transcript += whisper_full_get_segment_text(context, i);
    }

    return env->NewStringUTF(transcript.c_str());
}

}
