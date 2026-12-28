param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$GradleArgs
)

$ErrorActionPreference = 'Stop'
$GradleVersion = '8.9'
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

# Locate an Android SDK installed by Android Studio.
$SdkCandidates = @(
    $env:ANDROID_HOME,
    $env:ANDROID_SDK_ROOT,
    (Join-Path $env:LOCALAPPDATA 'Android\Sdk')
) | Where-Object { $_ -and (Test-Path $_) }
$Sdk = $SdkCandidates | Select-Object -First 1
if (-not $Sdk) {
    Write-Host ''
    Write-Host 'Android SDK not found.' -ForegroundColor Yellow
    Write-Host 'Install Android Studio, then open SDK Manager and install:'
    Write-Host '  - Android SDK Platform 35'
    Write-Host '  - Android SDK Build-Tools 35.0.0 (or a newer 35.x version)'
    Write-Host '  - Android SDK Command-line Tools (latest)'
    Write-Host 'Then run this command again.'
    exit 2
}
$env:ANDROID_HOME = $Sdk
$env:ANDROID_SDK_ROOT = $Sdk
if (-not (Test-Path (Join-Path $Sdk 'platforms\android-35\android.jar'))) {
    Write-Host "Android SDK Platform 35 is missing under: $Sdk" -ForegroundColor Yellow
    Write-Host 'Install Android SDK Platform 35 through Android Studio > Tools > SDK Manager.'
    exit 2
}

# Prefer Android Studio's bundled JDK when JAVA_HOME is not configured.
if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $StudioJbrCandidates = @(
        (Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'),
        (Join-Path $env:ProgramFiles 'Android\Android Studio\jbr\Contents\Home')
    )
    $Jbr = $StudioJbrCandidates | Where-Object { Test-Path (Join-Path $_ 'bin\java.exe') } | Select-Object -First 1
    if ($Jbr) { $env:JAVA_HOME = $Jbr }
}
if (-not (Get-Command java -ErrorAction SilentlyContinue) -and
    (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe')))) {
    Write-Host 'Java 17 or newer was not found. Install Android Studio (which includes a JDK) and retry.' -ForegroundColor Yellow
    exit 2
}

$GradleHome = Join-Path $env:USERPROFILE ".gradle\fuji-drift\gradle-$GradleVersion"
$GradleBat = Join-Path $GradleHome 'bin\gradle.bat'
if (-not (Test-Path $GradleBat)) {
    $CacheDir = Split-Path -Parent $GradleHome
    New-Item -ItemType Directory -Force -Path $CacheDir | Out-Null
    $ZipPath = Join-Path $CacheDir "gradle-$GradleVersion-bin.zip"
    $Url = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
    Write-Host "Downloading Gradle $GradleVersion (first build only)..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $Url -OutFile $ZipPath -UseBasicParsing
    Expand-Archive -LiteralPath $ZipPath -DestinationPath $CacheDir -Force
    Remove-Item $ZipPath -Force
}

if (-not $GradleArgs -or $GradleArgs.Count -eq 0) { $GradleArgs = @('assembleDebug') }
Push-Location $ProjectRoot
try {
    & $GradleBat @GradleArgs
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
