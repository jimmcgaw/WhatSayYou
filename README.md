# What Say You

A playground for Android App development using Kotlin.

The app I'm building here is a basic "Voice Memo" recording type app, that allows me to try different speech-to-text transcription engines.

## Whisper.cpp Setup

Transcription runs on-device via [whisper.cpp](https://github.com/ggerganov/whisper.cpp) (base.en model), vendored as a git submodule and built in-app via NDK/CMake.

After cloning, initialize the submodule:

```
git submodule update --init --recursive
```

This pulls whisper.cpp into `third_party/whisper.cpp`, pinned to tag `v1.9.1`.

Build requirements:

- **NDK + CMake** — `app/build.gradle.kts` pins `ndkVersion` (currently `27.0.12077973`). Android Studio will prompt to install both on first Gradle sync if missing; alternatively install via SDK Manager → SDK Tools.
- The whisper.cpp binary is too large to store on Github, so to create `ggml-base.en.bin` at `app/src/main/assets/models/` you'll need to run the build steps.

Once the submodule is initialized and NDK/CMake are installed, a normal `./gradlew assembleDebug` (or Android Studio build) compiles the native library alongside the rest of the app.