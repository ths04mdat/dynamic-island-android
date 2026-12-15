# Script quay ve / cai dat nhanh mot ban APK luu tru (mac dinh: releases/DynamicIsland-v3.3.0-release.apk)
# Cach dung tuy chon: .\scripts\rollback_to_v3.3.0.ps1 -ApkPath .\releases\DynamicIsland-v4.4.4-release.apk
param(
    [string]$ApkPath = ""
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($ApkPath)) {
    $ApkPath = Join-Path $repoRoot "releases\DynamicIsland-v3.3.0-release.apk"
} elseif (-not [System.IO.Path]::IsPathRooted($ApkPath)) {
    $ApkPath = Join-Path $repoRoot $ApkPath
}
$adb = if (Get-Command adb -ErrorAction SilentlyContinue) {
    "adb"
} else {
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
}

Write-Host "=== Dynamic Island OPPO - Cai dat / Rollback APK ===" -ForegroundColor Yellow

if (-not (Test-Path $adb)) {
    Write-Host "[LOI] Khong tim thay adb.exe tai: $adb" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $ApkPath)) {
    Write-Host "[LOI] Khong tim thay file APK tai: $ApkPath" -ForegroundColor Red
    Write-Host "Goi y: Truyen duong dan APK bang tham so -ApkPath (VD: .\scripts\rollback_to_v3.3.0.ps1 -ApkPath .\app\build\outputs\apk\release\app-release.apk)" -ForegroundColor Yellow
    exit 1
}

$devicesOut = (& $adb devices) -join "`n"
Write-Host $devicesOut

if ($devicesOut -notmatch "\s+device(\r|\n|$)") {
    Write-Host "[CHUA THAY THIET BI] Hay bat USB Debugging tam thoi tren OPPO A6 Pro 5G va cam cap USB." -ForegroundColor Yellow
    exit 1
}

Write-Host "Dang cai dat / ha cap $ApkPath ..." -ForegroundColor Cyan
& $adb install -r -d $ApkPath

if ($LASTEXITCODE -eq 0) {
    Write-Host "[THANH CONG] Da cai dat APK tu $ApkPath!" -ForegroundColor Green
    & $adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n io.personal.dynamicisland/com.oppo.dynamicisland.ui.MainActivity | Out-Null
} else {
    Write-Host "[LOI] Khong the cai dat APK. Neu bao xung dot chu ky/phien ban, hay go cai dat app truoc roi thu lai." -ForegroundColor Red
}
