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
3. Run from the project root:

   ```powershell
   .\gradlew.bat :app:clean :app:assembleDebug
   ```

4. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Publish an APK release

The workflow in `.github/workflows/android-release.yml` builds an installable **debug-signed APK** and attaches it to a GitHub Release whenever a version tag matching `v*` is pushed.

After the Android project source has been uploaded to this repository:

```powershell
git tag v1.0.0
git push origin v1.0.0
```

The workflow then builds and publishes the APK under the repository's Releases page. This first workflow produces a debug-signed build for testing. For production distribution and reliable in-place upgrades, configure a private release keystore through GitHub Actions secrets and a release signing configuration. Never commit the keystore or passwords.

## Install a locally built debug APK

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"
```

## Important

The Android wrapper needs an internet connection to load the hosted game at https://fuji-drift.vercel.app. The hosted game frontend is deployed separately.

Build outputs, local SDK settings, signing credentials, and caches should not be committed to the source tree.
