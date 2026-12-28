# Fuji Drift for Android

Android WebView wrapper for the Fuji Drift browser game.

- **Game URL:** https://fuji-drift.vercel.app
- **Application ID:** `com.raviprakash.fujidrift`
- **Orientation:** Landscape
- **Minimum Android version:** Android 6.0 (API 23), as configured in the current project
- **Build:** Gradle / Android Gradle Plugin

## Build locally

1. Install Android Studio or the Android SDK command-line tools.
2. Install JDK 21 and Android SDK Platform 35.
3. Open this project folder in Android Studio, or run from the project root:

   ```powershell
   .\gradlew.bat :app:clean :app:assembleDebug
   ```

4. The debug APK is created at:

   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

5. Install to a connected Android device:

   ```powershell
   $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
   & $adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"
   ```

## Release APK

Release APKs should be published under **GitHub Releases**, not committed to the source tree. A signed release build requires a private signing keystore and passwords. Keep those credentials outside Git and never commit them.

The Android wrapper requires an internet connection to load the hosted game.

## Repository contents

The Android Studio project source and release APK still need to be uploaded from the Windows build machine. Build outputs, local SDK settings, signing credentials, and caches should not be committed.

## Notes

This repository contains the Android wrapper project. The hosted game frontend is deployed separately at https://fuji-drift.vercel.app.
