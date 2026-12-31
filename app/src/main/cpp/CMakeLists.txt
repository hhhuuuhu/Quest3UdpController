cmake_minimum_required(VERSION 3.22.1)

project(quest_udp_openxr)

# 查找通过 Gradle Prefab 引入的 Khronos OpenXR
find_package(OpenXR REQUIRED CONFIG)

# 创建 Native C++ 库
add_library(
    questxr
    SHARED
    questxr.cpp
)

# 链接 OpenXR Loader 和 Android 系统库
target_link_libraries(
    questxr
    OpenXR::openxr_loader
    android
    log
    EGL
    GLESv3
)
