# Script cai dat ban Release APK truc tiep len OPPO A6 Pro 5G qua USB Debugging (chuan Android Studio)
# Luong nay khong bi chan boi co che Internet Sideloading cua Play Protect Enhanced Fraud Protection.

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$apkPath = Join-Path $repoRoot "app\build\outputs\apk\release\app-release.apk"
$adb = if (Get-Command adb -ErrorAction SilentlyContinue) {
    "adb"
} else {
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
}

Write-Host "=== Dynamic Island OPPO - Cai dat qua USB Debugging (ADB) ===" -ForegroundColor Cyan

if (-not (Test-Path $adb)) {
    Write-Host "[LOI] Khong tim thay adb.exe tai: $adb" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $apkPath)) {
    Write-Host "[LOI] Khong tim thay file APK tai: $apkPath" -ForegroundColor Red
    exit 1
}

Write-Host "Dang kiem tra ket noi dien thoai OPPO..." -ForegroundColor Yellow
$devicesOut = (& $adb devices) -join "`n"
Write-Host $devicesOut

if ($devicesOut -notmatch "\s+device(\r|\n|$)") {
    Write-Host ""
    Write-Host "[CHUA THAY THIET BI] Hay kiem tra tren OPPO A6 Pro 5G:" -ForegroundColor Yellow
    Write-Host "  1. Cai dat -> Gioi thieu thiet bi -> Phien ban -> cham 7 lan 'So ban dung' de mo Tuy chon nha phat trien."
    Write-Host "  2. Cai dat bo sung -> Tuy chon nha phat trien -> Bat 'Go loi USB (USB Debugging)'."
    Write-Host "  3. Cam cap USB vao may tinh va bam 'Cho phep' tren man hinh dien thoai."
    Write-Host "  4. Chay lai script nay."
    exit 1
}

Write-Host "Dang cai dat $apkPath len OPPO A6 Pro 5G..." -ForegroundColor Cyan
& $adb install -r -d $apkPath

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "[THANH CONG] Da cai dat Dynamic Island (Release APK)!" -ForegroundColor Green
    Write-Host "Dang tu dong mo ung dung tren dien thoai (giu nguyen cai dat xoay man hinh)..." -ForegroundColor Cyan
    # Use am start instead of monkey so Android NEVER disables auto-rotate (accelerometer_rotation)!
    & $adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n io.personal.dynamicisland/com.oppo.dynamicisland.ui.MainActivity | Out-Null
} else {
    Write-Host "[LOI] Cai dat that bai. Tren ColorOS, hay bat them muc 'Tat giam sat quyen' (Disable Permission Monitoring) trong Tuy chon nha phat trien roi thu lai." -ForegroundColor Red
}
