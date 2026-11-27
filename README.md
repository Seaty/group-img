# Local Photo Organizer

Local Photo Organizer is a Kotlin and Jetpack Compose Material 3 app for Android 11 and later. Phase 1 reads the device's MediaStore catalog, then shows photo and video counts, known file sizes, folders, and file details.

## Use the app

1. Open Local Photo Organizer and choose **Allow access**.
2. Review the library totals and open a folder to inspect a file's metadata.
3. Use **Refresh** after adding media. On Android 14 and later, use **Change access** to change which media the app can see. Android app settings are also available from the permission screen.

The scan covers media indexed by Android and visible to the app. With limited access, the dashboard totals cover only the visible items. Files with unavailable sizes are counted and reported separately. Recovered files may need to be indexed by Android before they appear.

The app queries metadata on-device and keeps the scan in memory. It has no internet permission, account, analytics, or media modification features.

## Build on macOS

Use JDK 17 and install Android SDK Platform 35 and Build Tools 35.0.0 through Android Studio's SDK Manager or the Android SDK command-line tools. Install Platform Tools if you want to use ADB. Open the repository root in Android Studio to sync or use the checked-in Gradle Wrapper from Terminal.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export ANDROID_HOME="$HOME/Library/Android/sdk" # Set this to your actual SDK location.
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-apk-permissions.sh
```

The first build downloads Gradle and dependencies. The signed debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Connect an Android 11+ test device with USB debugging enabled, then install it with ADB.

```sh
"$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

The **Android CI** workflow runs unit tests and Android lint, builds the debug APK, and checks the packaged permissions. Download the **local-photo-organizer-debug** artifact from a successful workflow run and extract the APK.

## Project documents

- [Phase 1 requirements and device checks](docs/requirements.md)
- [Roadmap](docs/roadmap.md)
- [Repository instructions](AGENTS.md)
