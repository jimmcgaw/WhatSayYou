cmake_minimum_required(VERSION 3.22.1)

project(whatsayyou_whisper)

set(CMAKE_CXX_STANDARD 17)

# Vendored as a git submodule at third_party/whisper.cpp (see .gitmodules).
set(WHISPER_LIB_DIR ${CMAKE_SOURCE_DIR}/../../../../third_party/whisper.cpp)

find_library(LOG_LIB log)

# Pixel devices/emulators are moving to 16 KB memory pages. NDK r27's default linker still
# emits 4 KB-aligned LOAD segments; NDK r28+ defaults to 16 KB, but until that's installed
# here this must be forced explicitly. Must come before FetchContent_MakeAvailable so ggml's
# own shared library targets (ggml, ggml-base, ggml-cpu) inherit it too.
add_link_options(-Wl,-z,max-page-size=16384)

include(FetchContent)
FetchContent_Declare(ggml SOURCE_DIR ${WHISPER_LIB_DIR}/ggml)
FetchContent_MakeAvailable(ggml)

add_library(
    whisper_android
    SHARED
    ${WHISPER_LIB_DIR}/src/whisper.cpp
    whisper_jni.cpp
)

target_compile_definitions(whisper_android PUBLIC GGML_USE_CPU WHISPER_VERSION="1.9.1")

target_include_directories(
    whisper_android
    PRIVATE
    ${WHISPER_LIB_DIR}
    ${WHISPER_LIB_DIR}/include
    ${WHISPER_LIB_DIR}/ggml/include
)

target_link_libraries(whisper_android ${LOG_LIB} android ggml)
