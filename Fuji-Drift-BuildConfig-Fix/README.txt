Fuji Drift Android BuildConfig fix

Extract this ZIP directly into your existing Fuji-Drift-Android project folder and choose to overwrite app/build.gradle.
Then run .\build-apk.ps1 from that folder.

This enables Android Gradle Plugin BuildConfig generation, required because MainActivity references BuildConfig.DEBUG.
