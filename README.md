# Quest3UdpController (Android Studio project scaffold)

## Important build status

This package is **source scaffold, not a compiled APK**. The current execution environment has Java 21 but no Android SDK, Android NDK, Gradle installation/wrapper, Meta OpenXR loader binaries, or network access to download them. It is therefore not possible to honestly provide a tested/installable APK from this environment.

Also, `questxr.cpp` documents the OpenXR action and UDP integration contract but does not yet contain the complete Android OpenXR instance/session/EGL frame-loop implementation. The settings screen is functional; the immersive capture path is not yet implemented. Do not deploy this scaffold to control a robot.

## Target behavior

- Device: Meta Quest 3 / Touch controllers
- Transport: UDP IPv4, default `192.168.3.250:8765`
- Configuration: Android SharedPreferences
- Intended sample rate: 90 Hz (one datagram per XR frame)
- Pose: controller `grip/pose` in OpenXR `LOCAL` reference space
- Analog: left/right `squeeze/value`, `trigger/value`
- Buttons: left X/Y and right A/B
- Include tracking-valid flags; consumers must ignore pose when not tracked.

## Official references

- Meta OpenXR SDK: https://github.com/meta-quest/Meta-OpenXR-SDK
- Meta controller input paths: https://developers.meta.com/vr/documentation/native/android/mobile-openxr-actions-actionsets-bindings/
- Meta OpenXR input API: https://developers.meta.com/vr/documentation/native/android/mobile-openxr-input/
- Meta native OpenXR sample guide: https://developers.meta.com/vr/documentation/native/native-openxr-sdk-sample/

Use Meta's official `XrInput` sample as the base for the immersive Android NativeActivity/session lifecycle. Integrate the UDP sender into its per-frame action-state update. The current CMake expects the SDK at `Quest3UdpController/MetaOpenXR` with `Include/` and `Libs/Android/arm64-v8a/Release/libopenxr_loader.so`; adjust the imported library path to the actual SDK package layout.

## Build prerequisites

1. Install Android Studio, Android SDK Platform 35, NDK, and CMake.
2. Clone/download Meta OpenXR SDK and its sample project.
3. Complete the NativeActivity + EGL + OpenXR session loop from the official sample; register the immersive intent category `org.khronos.openxr.intent.category.IMMERSIVE_HMD` on the native activity and package `libopenxr_loader.so` for `arm64-v8a`.
4. Implement the listed actions and bindings; call `xrSyncActions` once per frame; use `xrLocateSpace` with the predicted display time.
5. Add UDP `socket(AF_INET, SOCK_DGRAM, 0)` / `sendto()` to the frame loop, with IP/port passed from the saved Android preferences.
6. Build with Android Studio or `gradle assembleDebug`; install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Suggested JSON datagram

```json
{
  "timestamp": 1767168000000,
  "left": {
    "position": [0.12, 0.85, 0.32],
    "rotation": [0.0, 0.0, 0.0, 1.0],
    "grip": 0.0,
    "trigger": 0.0,
    "X": false,
    "Y": false,
    "tracked": true
  },
  "right": {
    "position": [0.25, 0.90, 0.40],
    "rotation": [0.0, 0.0, 0.0, 1.0],
    "grip": 1.0,
    "trigger": 0.6,
    "A": true,
    "B": false,
    "tracked": true
  }
}
```

The `position` is meters in OpenXR LOCAL space. `rotation` is quaternion `[x,y,z,w]`. For safety, validate coordinate convention and establish a calibration/robot-frame transform on the receiver before sending values to robot motion controllers.
