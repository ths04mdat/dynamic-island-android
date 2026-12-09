# Script quay ve nhanh phien ban on dinh v3.3.0 (da luu tru tai releases/DynamicIsland-v3.3.0-release.apk)
$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$apkPath = Join-Path $repoRoot "releases\DynamicIsland-v3.3.0-release.apk"
$adb = if (Get-Command adb -ErrorAction SilentlyContinue) {
    "adb"
} else {
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
}

Write-Host "=== Dynamic Island OPPO - Rollback ve v3.3.0 ===" -ForegroundColor Yellow

if (-not (Test-Path $adb)) {
    Write-Host "[LOI] Khong tim thay adb.exe tai: $adb" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $apkPath)) {
    Write-Host "[LOI] Khong tim thay file luu tru v3.3.0 tai: $apkPath" -ForegroundColor Red
    exit 1
}

$devicesOut = (& $adb devices) -join "`n"
Write-Host $devicesOut

if ($devicesOut -notmatch "\s+device(\r|\n|$)") {
    Write-Host "[CHUA THAY THIET BI] Hay bat USB Debugging tam thoi tren OPPO A6 Pro 5G va cam cap USB." -ForegroundColor Yellow
    exit 1
}

Write-Host "Dang ha cap / cai lai $apkPath (v3.3.0)..." -ForegroundColor Cyan
& $adb install -r -d $apkPath

if ($LASTEXITCODE -eq 0) {
    Write-Host "[THANH CONG] Da quay ve Dynamic Island v3.3.0!" -ForegroundColor Green
    & $adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n io.personal.dynamicisland/com.oppo.dynamicisland.ui.MainActivity | Out-Null
} else {
    Write-Host "[LOI] Khong the cai dat v3.3.0. Neu bao xung dot phien ban, hay go cai dat v4.0.0 truoc roi chay lai script." -ForegroundColor Red
}
