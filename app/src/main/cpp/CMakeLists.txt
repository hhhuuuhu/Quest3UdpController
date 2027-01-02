
cmake_minimum_required(VERSION 3.22.1)

project(quest_udp_openxr)

# C++ 标准
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# 查找 Android NDK
if(DEFINED CMAKE_ANDROID_NDK)
    set(ANDROID_NDK_ROOT "${CMAKE_ANDROID_NDK}")
elseif(DEFINED ANDROID_NDK)
    set(ANDROID_NDK_ROOT "${ANDROID_NDK}")
else()
    message(FATAL_ERROR "Cannot locate Android NDK")
endif()

# Android NativeActivity Glue
set(NATIVE_APP_GLUE_DIR
    "${ANDROID_NDK_ROOT}/sources/android/native_app_glue"
)

if(NOT EXISTS "${NATIVE_APP_GLUE_DIR}/android_native_app_glue.c")
    message(FATAL_ERROR "android_native_app_glue.c not found")
endif()

# OpenXR Loader
find_package(OpenXR REQUIRED CONFIG)

# 原生采集库
add_library(
    questxr
    SHARED
    questxr.cpp
    "${NATIVE_APP_GLUE_DIR}/android_native_app_glue.c"
)

# NDK Glue 头文件
target_include_directories(
    questxr
    PRIVATE
    "${NATIVE_APP_GLUE_DIR}"
)

# 编译选项
target_compile_options(
    questxr
    PRIVATE
    -Wall
    -Wextra
)

# 链接 OpenXR 和 Android 图形库
target_link_libraries(
    questxr
    PRIVATE
    OpenXR::openxr_loader
    android
    log
    EGL
    GLESv3
)
