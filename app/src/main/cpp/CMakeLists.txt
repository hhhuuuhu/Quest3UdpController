cmake_minimum_required(VERSION 3.22.1)

project(quest_udp_openxr C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)

if(NOT DEFINED CMAKE_ANDROID_NDK)
    message(FATAL_ERROR "CMAKE_ANDROID_NDK is not defined")
endif()

set(NATIVE_APP_GLUE_DIR
    "${CMAKE_ANDROID_NDK}/sources/android/native_app_glue"
)

if(NOT EXISTS "${NATIVE_APP_GLUE_DIR}/android_native_app_glue.c")
    message(FATAL_ERROR "android_native_app_glue.c not found")
endif()

find_package(OpenXR REQUIRED CONFIG)

add_library(
    questxr
    SHARED
    questxr.c
    "${NATIVE_APP_GLUE_DIR}/android_native_app_glue.c"
)

target_include_directories(
    questxr
    PRIVATE
    "${NATIVE_APP_GLUE_DIR}"
    "${CMAKE_CURRENT_SOURCE_DIR}"
    "${CMAKE_CURRENT_SOURCE_DIR}/meta_openxr_preview"
    "${CMAKE_CURRENT_SOURCE_DIR}/openxr_common"
)

target_compile_options(questxr PRIVATE -Wall -Wextra)

target_link_libraries(
    questxr
    PRIVATE
    OpenXR::openxr_loader
    android
    log
    EGL
    GLESv3
)

# NativeActivity looks up ANativeActivity_onCreate in the shared library.
target_link_options(questxr PRIVATE "-u" "ANativeActivity_onCreate")
