# Script khoi phuc khan cap cai dat thong bao goc tren OPPO / ColorOS
# Dung khi ban lo go cai dat APK truc tiep ngoai man hinh chinh ma quen tat app truoc.

$adb = if (Get-Command adb -ErrorAction SilentlyContinue) { "adb" } else { "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" }
Write-Host "=== Dynamic Island OPPO - Khoi phuc cai dat goc ColorOS ===" -ForegroundColor Cyan
& $adb shell settings put global heads_up_notifications_enabled 1
$val = & $adb shell settings get global heads_up_notifications_enabled

if ($val.Trim() -eq "1") {
    Write-Host "[OK] Da khoi phuc heads_up_notifications_enabled = 1 (Nguyen trang mac dinh)." -ForegroundColor Green
} else {
    Write-Host "[CANH BAO] Gia tri hien tai: $val. Hay kiem tra ket noi USB Debugging." -ForegroundColor Red
}
