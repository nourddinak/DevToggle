<#
.SYNOPSIS
    Automated Release Builder for DevToggle (APK & Google Play Bundle AAB).
#>

[CmdletBinding()]
param (
    [string]$VersionName,
    [int]$VersionCode = 0,
    [switch]$BumpPatch,
    [switch]$BumpMinor,
    [switch]$BuildApk,
    [switch]$BuildAab,
    [switch]$BuildBoth,
    [switch]$Clean,
    [switch]$NoPrompt,
    [switch]$OpenFolder
)

$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

function Write-Step([string]$Text) { Write-Host "`n>>> $Text" -ForegroundColor Cyan }
function Write-Success([string]$Text) { Write-Host "[SUCCESS] $Text" -ForegroundColor Green }
function Write-Warn([string]$Text) { Write-Host "[WARNING] $Text" -ForegroundColor Yellow }
function Write-Err([string]$Text) { Write-Host "[ERROR] $Text" -ForegroundColor Red }

Write-Step "Checking DevToggle Build Environment..."

$gradlew = Join-Path $scriptDir "gradlew.bat"
if (-not (Test-Path $gradlew)) {
    Write-Err "gradlew.bat not found in $scriptDir"
    exit 1
}

$buildGradlePath = Join-Path $scriptDir "app\build.gradle.kts"
if (-not (Test-Path $buildGradlePath)) {
    Write-Err "app/build.gradle.kts was not found!"
    exit 1
}

$buildGradleContent = [System.IO.File]::ReadAllText($buildGradlePath)
$currentCodeMatch = [regex]::Match($buildGradleContent, 'versionCode\s*=\s*(\d+)')
$currentNameMatch = [regex]::Match($buildGradleContent, 'versionName\s*=\s*"([^"]+)"')

$currentCode = if ($currentCodeMatch.Success) { [int]$currentCodeMatch.Groups[1].Value } else { 3 }
$currentName = if ($currentNameMatch.Success) { $currentNameMatch.Groups[1].Value } else { "2.0.0" }

Write-Host "Current Version: v$currentName (versionCode: $currentCode)" -ForegroundColor Yellow

$targetName = $currentName
$targetCode = $currentCode
$versionUpdated = $false

if ($VersionName -and $VersionCode -gt 0) {
    $targetName = $VersionName
    $targetCode = $VersionCode
    $versionUpdated = $true
} elseif ($BumpPatch) {
    $parts = $currentName.Split('.')
    $targetName = if ($parts.Length -ge 3) { "$($parts[0]).$($parts[1]).$([int]$parts[2] + 1)" } else { "$currentName.1" }
    $targetCode = $currentCode + 1
    $versionUpdated = $true
} elseif ($BumpMinor) {
    $parts = $currentName.Split('.')
    $targetName = if ($parts.Length -ge 2) { "$($parts[0]).$([int]$parts[1] + 1).0" } else { "$currentName.1.0" }
    $targetCode = $currentCode + 1
    $versionUpdated = $true
}

if ($versionUpdated) {
    Write-Step "Updating $buildGradlePath to v$targetName (Code: $targetCode)..."
    $newContent = [regex]::Replace($buildGradleContent, 'versionCode\s*=\s*\d+', "versionCode = $targetCode")
    $newContent = [regex]::Replace($newContent, 'versionName\s*=\s*"[^"]+"', "versionName = `"$targetName`"")
    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($buildGradlePath, $newContent, $utf8NoBom)
    Write-Success "Updated app/build.gradle.kts"
}

$buildBothFinal = $BuildBoth -or ($BuildApk -and $BuildAab) -or (-not $BuildApk -and -not $BuildAab)

$tasks = @()
if ($Clean) { $tasks += "clean" }
$tasks += "testDebugUnitTest"
if ($buildBothFinal) {
    $tasks += "assembleRelease"
    $tasks += "bundleRelease"
} elseif ($BuildApk) {
    $tasks += "assembleRelease"
} elseif ($BuildAab) {
    $tasks += "bundleRelease"
}

Write-Step "Running Gradle: .\gradlew $($tasks -join ' ')"
$buildStart = Get-Date
& "$gradlew" $tasks --console=plain
if ($LASTEXITCODE -ne 0) {
    Write-Err "Gradle build failed with exit code $LASTEXITCODE"
    exit $LASTEXITCODE
}

$buildDuration = [math]::Round(((Get-Date) - $buildStart).TotalSeconds, 1)
Write-Success "Gradle build completed in ${buildDuration}s"

$releasesDir = Join-Path $scriptDir "releases"
if (-not (Test-Path $releasesDir)) {
    New-Item -ItemType Directory -Path $releasesDir | Out-Null
}

$outputFiles = @()

$builtApk = Join-Path $scriptDir "app\build\outputs\apk\release\app-release.apk"
if (Test-Path $builtApk) {
    $destVersioned = Join-Path $releasesDir "DevToggle-v$targetName-code$targetCode-release.apk"
    $destShort = Join-Path $releasesDir "DevToggle-v$targetName.apk"
    $destStable = Join-Path $releasesDir "DevToggle.apk"
    Copy-Item $builtApk $destVersioned -Force
    Copy-Item $builtApk $destShort -Force
    Copy-Item $builtApk $destStable -Force
    $outputFiles += $destVersioned
    $outputFiles += $destStable
}

$builtAab = Join-Path $scriptDir "app\build\outputs\bundle\release\app-release.aab"
if (Test-Path $builtAab) {
    $destAab = Join-Path $releasesDir "DevToggle-v$targetName-code$targetCode-release.aab"
    Copy-Item $builtAab $destAab -Force
    $outputFiles += $destAab
}

Write-Host "`nVersion: v$targetName (Code: $targetCode)" -ForegroundColor Cyan
foreach ($file in $outputFiles) {
    $info = Get-Item $file
    $sizeMB = [math]::Round(($info.Length / 1MB), 2)
    $hash = (Get-FileHash -Path $file -Algorithm SHA256).Hash
    Write-Host "File: $($info.Name) | Size: ${sizeMB} MB | SHA256: $hash"
}

if ($OpenFolder) { explorer.exe "$releasesDir" }
Write-Success "All DevToggle release artifacts ready!"
