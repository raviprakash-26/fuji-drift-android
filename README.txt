FUJI DRIFT ANDROID RESOURCE RESTORE

This patch restores the complete app/src/main/res directory, including:
- Launcher icon files for mdpi through xxxhdpi
- Adaptive launcher icon XML and layers
- Fuji Drift splash image
- app_name string
- AppTheme and colors

It also replaces build-apk.ps1 with a script that runs the correct task:
:app:assembleDebug

Apply:
1. Extract the contents of this ZIP directly into your existing
   Fuji-Drift-Android project folder.
2. Allow the app folder and build-apk.ps1 to overwrite existing items.
3. Do NOT replace MainActivity.java, settings.gradle, or app/build.gradle.
4. In PowerShell at the project root, run:
   .\build-apk.ps1

Expected output:
app\build\outputs\apk\debug\app-debug.apk
