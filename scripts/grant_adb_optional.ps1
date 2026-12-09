# Script cap quyen ADB tuy chon (1 lan duy nhat) cho Dynamic Island OPPO
# Muc dich: Cho phep app tu dong tat thong bao noi Heads-up goc cua ColorOS
# de khong bi hien trung 2 banner voi Dynamic Island.

$packageName = "io.personal.dynamicisland"
$adb = if (Get-Command adb -ErrorAction SilentlyContinue) { "adb" } else { "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" }
Write-Host "=== Dynamic Island OPPO - Cap quyen ADB tuy chon ===" -ForegroundColor Cyan
Write-Host "Dang kiem tra thiet bi ket noi qua USB Debugging..."

& $adb devices
& $adb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS

if ($LASTEXITCODE -eq 0) {
    Write-Host "[OK] Da cap quyen WRITE_SECURE_SETTINGS thanh cong!" -ForegroundColor Green
    Write-Host "Luu y: App se tu dong khoi phuc cai dat goc khi tat cong tac hoac bam 'Go cai dat an toan'." -ForegroundColor Yellow
} else {
    Write-Host "[LOI] Khong the cap quyen. Hay kiem tra USB Debugging & 'Disable Permission Monitoring' trong Developer Options tren ColorOS." -ForegroundColor Red
}
