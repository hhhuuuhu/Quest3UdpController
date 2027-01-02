
#include <jni.h>
#include <android/log.h>
#include <android_native_app_glue.h>
#include <android/native_activity.h>
#include <android/looper.h>

#define LOG_TAG "QuestUdpXR"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static void HandleAppCommand(
    android_app* app,
    int32_t command
) {
    switch (command) {

        case APP_CMD_START:
            LOGI("APP_CMD_START");
            break;

        case APP_CMD_RESUME:
            LOGI("APP_CMD_RESUME");
            break;

        case APP_CMD_PAUSE:
            LOGI("APP_CMD_PAUSE");
            break;

        case APP_CMD_STOP:
            LOGI("APP_CMD_STOP");
            break;

        case APP_CMD_INIT_WINDOW:
            LOGI("APP_CMD_INIT_WINDOW");
            break;

        case APP_CMD_TERM_WINDOW:
            LOGI("APP_CMD_TERM_WINDOW");
            break;

        case APP_CMD_DESTROY:
            LOGI("APP_CMD_DESTROY");
            break;

        default:
            break;
    }
}

void android_main(android_app* app) {

    app_dummy();

    LOGI("Quest UDP NativeActivity started");

    app->onAppCmd = HandleAppCommand;

    while (!app->destroyRequested) {

        int events = 0;
        android_poll_source* source = nullptr;

        int result = ALooper_pollAll(
            -1,
            nullptr,
            &events,
            reinterpret_cast<void**>(&source)
        );

        if (result >= 0) {

            if (source != nullptr) {
                source->process(app, source);
            }
        }
    }

    LOGI("Quest UDP NativeActivity stopped");
}

