cmake_minimum_required(VERSION 3.22.1)
project(quest_udp_openxr)

# Supply Meta OpenXR SDK headers and arm64-v8a libopenxr_loader.so as described in README.
set(META_OPENXR_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../../../../MetaOpenXR" CACHE PATH "Meta OpenXR SDK root")
add_library(openxr_loader SHARED IMPORTED)
set_target_properties(openxr_loader PROPERTIES IMPORTED_LOCATION "${META_OPENXR_ROOT}/Libs/Android/arm64-v8a/Release/libopenxr_loader.so")
add_library(questxr SHARED questxr.cpp)
target_include_directories(questxr PRIVATE "${META_OPENXR_ROOT}/Include")
target_link_libraries(questxr openxr_loader android log EGL GLESv3)
