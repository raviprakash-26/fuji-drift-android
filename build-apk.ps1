$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Gradle = Join-Path $Root 'gradlew.bat'
if (-not (Test-Path $Gradle)) {
    throw "Gradle wrapper not found: $Gradle. Run this script from the Fuji-Drift-Android project."
}
& $Gradle ':app:assembleDebug'
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$Apk = Join-Path $Root 'app\build\outputs\apk\debug\app-debug.apk'
if (Test-Path $Apk) {
    Write-Host ''
    Write-Host 'APK created successfully:' -ForegroundColor Green
    Write-Host $Apk -ForegroundColor Cyan
} else {
    Write-Error 'Gradle completed but the expected APK was not found.'
    exit 3
}
