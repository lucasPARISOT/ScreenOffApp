# Launch locally on an Android phone

## Prerequisites

- Android Studio or the Android SDK installed.
- A USB cable or another way to transfer a file to the phone.
- Android device debugging or APK installation enabled.
- The app's Android device-administration permission enabled on the phone.

## Build a debug APK

From the repository root, run:

```bash
./gradlew assembleDebug
```

On systems where the Gradle wrapper is not executable, use:

```bash
sh gradlew assembleDebug
```

The debug APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Install on a phone

1. Transfer `app-debug.apk` to the phone.
2. Open the APK using a file manager.
3. Approve installation from that source if Android asks.
4. Launch **Screen Off App**.
5. When prompted, open Android's device-administration settings and enable the app.