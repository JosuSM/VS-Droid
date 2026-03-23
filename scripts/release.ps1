param(
    [string]$VersionName = "",
    [int]$VersionCode = 0,
    [string]$CreateTag = "",
    [switch]$PushTag,
    [switch]$SkipDebug,
    [switch]$SkipInstall,
    [switch]$NoClean
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Require-File([string]$Path) {
    if (-not (Test-Path $Path)) {
        throw "Required file not found: $Path"
    }
}

function Write-Step([string]$Message) {
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Ensure-GitRepo() {
    git rev-parse --is-inside-work-tree *> $null
    if ($LASTEXITCODE -ne 0) {
        throw "Current directory is not a Git repository"
    }
}

$repoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $repoRoot

Require-File "gradlew.bat"
Require-File "app\build.gradle.kts"

if ($PushTag -and [string]::IsNullOrWhiteSpace($CreateTag)) {
    throw "-PushTag requires -CreateTag"
}

if (-not $NoClean) {
    Write-Step "Cleaning previous build outputs"
    .\gradlew.bat clean
}

if (-not [string]::IsNullOrWhiteSpace($VersionName) -or $VersionCode -gt 0) {
    Write-Step "Updating version metadata in app/build.gradle.kts"
    $gradleFile = "app\build.gradle.kts"
    $content = Get-Content $gradleFile -Raw

    if (-not [string]::IsNullOrWhiteSpace($VersionName)) {
        if ($content -match 'versionName\s*=\s*"[^"]+"') {
            $content = [Regex]::Replace(
                $content,
                'versionName\s*=\s*"[^"]+"',
                ('versionName = "{0}"' -f $VersionName)
            )
        } else {
            throw "Could not find versionName assignment in $gradleFile"
        }
    }

    if ($VersionCode -gt 0) {
        if ($content -match 'versionCode\s*=\s*\d+') {
            $content = [Regex]::Replace($content, 'versionCode\s*=\s*\d+', "versionCode = $VersionCode")
        } else {
            throw "Could not find versionCode assignment in $gradleFile"
        }
    }

    Set-Content -Path $gradleFile -Value $content -Encoding UTF8
}

Write-Step "Ensuring signing environment is available"
if (-not $env:VSDROID_RELEASE_STORE_FILE) { $env:VSDROID_RELEASE_STORE_FILE = "vs_droid_release.keystore" }
if (-not $env:VSDROID_RELEASE_KEY_ALIAS) { $env:VSDROID_RELEASE_KEY_ALIAS = "vsdroid" }
if (-not $env:VSDROID_RELEASE_STORE_PASSWORD) {
    throw "Missing VSDROID_RELEASE_STORE_PASSWORD env var"
}
if (-not $env:VSDROID_RELEASE_KEY_PASSWORD) {
    throw "Missing VSDROID_RELEASE_KEY_PASSWORD env var"
}
Require-File $env:VSDROID_RELEASE_STORE_FILE

Write-Step "Building signed release APK + AAB"
.\gradlew.bat :app:assembleRelease :app:bundleRelease

if (-not $SkipDebug) {
    Write-Step "Building debug APK"
    .\gradlew.bat :app:assembleDebug
}

Write-Step "Collecting root artifacts"
$releaseApk = "app\build\outputs\apk\release\app-release.apk"
$releaseAab = "app\build\outputs\bundle\release\app-release.aab"
$debugApk = "app\build\outputs\apk\debug\app-debug.apk"

Require-File $releaseApk
Require-File $releaseAab
Copy-Item $releaseApk "VS_Droid_Release.apk" -Force
Copy-Item $releaseAab "VS_Droid_Release.aab" -Force

if (-not $SkipDebug) {
    Require-File $debugApk
    Copy-Item $debugApk "VS_Droid_Debug.apk" -Force
}

Write-Step "Generating local SHA-256 checksums"
$checksumsPath = "release_artifacts\VS_Droid_SHA256SUMS.txt"
New-Item -ItemType Directory -Path "release_artifacts" -Force | Out-Null
if (Test-Path $checksumsPath) { Remove-Item $checksumsPath -Force }

@("VS_Droid_Release.apk", "VS_Droid_Release.aab") + ($(if (-not $SkipDebug) { "VS_Droid_Debug.apk" })) |
    Where-Object { $_ -ne $null } |
    ForEach-Object {
        $hash = (Get-FileHash $_ -Algorithm SHA256).Hash.ToLowerInvariant()
        "$hash  $_" | Add-Content -Path $checksumsPath -Encoding ASCII
    }

Write-Step "Verifying release signing"
.\gradlew.bat :app:signingReport | Select-String -Pattern "Variant: release|SHA-256"

if (-not $SkipInstall -and -not $SkipDebug) {
    Write-Step "Installing debug APK on connected device (optional)"
    & adb install -r "VS_Droid_Debug.apk"
}

if (-not [string]::IsNullOrWhiteSpace($CreateTag)) {
    Write-Step "Creating release tag $CreateTag"
    Ensure-GitRepo

    $existingTag = git tag --list $CreateTag
    if (-not [string]::IsNullOrWhiteSpace($existingTag)) {
        throw "Tag already exists: $CreateTag"
    }

    git tag -a $CreateTag -m "Release $CreateTag"
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to create tag: $CreateTag"
    }

    if ($PushTag) {
        Write-Step "Pushing tag to origin"
        git push origin $CreateTag
        if ($LASTEXITCODE -ne 0) {
            throw "Failed to push tag: $CreateTag"
        }
    }
}

Write-Step "Done"
Get-Item "VS_Droid_Release.apk", "VS_Droid_Release.aab" | Select-Object Name, Length, LastWriteTime
if (-not $SkipDebug) {
    Get-Item "VS_Droid_Debug.apk" | Select-Object Name, Length, LastWriteTime
}
Get-Item $checksumsPath | Select-Object Name, Length, LastWriteTime
