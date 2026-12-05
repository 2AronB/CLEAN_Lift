param(
    [switch]$DatabaseTests,
    [switch]$SkipRelease,
    [string]$EmulatorSerial = 'emulator-5554'
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$studioRuntime = 'C:\Program Files\Android\Android Studio\jbr'
if (-not (Test-Path -LiteralPath "$studioRuntime\bin\java.exe")) {
    throw 'Android Studio Java runtime not found. Update studioRuntime in this script for the installed Studio location.'
}
$env:JAVA_HOME = $studioRuntime
$env:GRADLE_USER_HOME = "$env:USERPROFILE\.gradle"
$env:GRADLE_OPTS = "-Duser.home=$env:USERPROFILE"
$env:ANDROID_USER_HOME = "$env:USERPROFILE\.android"
$targets = @(':app:assembleDebug', ':app:testDebugUnitTest', ':app:lintDebug')
if ($DatabaseTests) {
    $env:ANDROID_SERIAL = $EmulatorSerial
    $targets += ':app:connectedDebugAndroidTest'
}
$Release = -not $SkipRelease
if ($Release) { $targets += ':app:assembleRelease' }
Push-Location -LiteralPath $projectRoot
try {
    & .\gradlew.bat @targets --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Verification failed with exit code $LASTEXITCODE. See Gradle output above." }
    if ($Release) {
        # The shipped manifest must never gain networking, even through a library.
        $manifest = Get-ChildItem -LiteralPath 'app\build\intermediates\merged_manifest\release' -Recurse -Filter AndroidManifest.xml | Select-Object -First 1
        if (-not $manifest) { throw 'Release merged manifest not found.' }
        $permissions = @(Select-String -LiteralPath $manifest.FullName -Pattern 'uses-permission[^>]*android:name="([^"]+)"' -AllMatches |
            ForEach-Object { $_.Matches } | ForEach-Object { $_.Groups[1].Value })
        Write-Host "Release manifest permissions: $(if ($permissions.Count) { $permissions -join ', ' } else { 'none' })"
        if ($permissions -contains 'android.permission.INTERNET') { throw 'Release manifest contains android.permission.INTERNET.' }
        Get-ChildItem -LiteralPath 'app\build\outputs\apk\release' -Filter *.apk | ForEach-Object { Write-Host "Release APK: $($_.Name) ($([math]::Round($_.Length / 1MB, 2)) MB)" }
    }
} finally { Pop-Location }
