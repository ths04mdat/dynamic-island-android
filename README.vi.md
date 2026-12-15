# Dynamic Island cho Android (`v5.0.0` — Liquid Glass Edition)

[![Android CI](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml)
[![Version](https://img.shields.io/badge/release-v5.0.0-89B4FA?style=flat)](https://github.com/ths04mdat/dynamic-island-android/releases/tag/v5.0.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%20%2B%20Compose-CBA6F7?style=flat)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-12%E2%80%9315%20(API%2031--35)-A6E3A1?style=flat)](https://developer.android.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-F9E2AF?style=flat)](LICENSE)

> **Ngôn ngữ:** [English (README.md)](README.md) • **Tiếng Việt**

Ứng dụng **Dynamic Island 120Hz viết thuần Native Kotlin 2.0 + Jetpack Compose + Material 3**, siêu nhẹ (`< 5 MB`), không quảng cáo, không theo dõi dữ liệu và không chứa thư viện bên thứ ba nặng. Tối ưu chuyên sâu cho **OPPO / OnePlus / Realme (ColorOS 15)** đồng thời tự động thích ứng lỗ camera đa hãng (**Samsung, Xiaomi, Pixel, AOSP**).

---

## Tính năng Nổi bật

### 1. Kiến trúc Dual-Mode An toàn Ngân hàng (Banking-Safe)
- **Mặc định chạy KHÔNG cần Dịch vụ Trợ năng (`AccessibilityService`)**: Sử dụng `TYPE_APPLICATION_OVERLAY` + `WindowContext` Android 15 để tương thích trơn tru với **VietinBank, Techcombank, Vietcombank, Green SM**...
- **Tháo cửa sổ triệt để (`WindowManager.removeView`)**: Khi tạm ẩn hoặc tắt, lớp phủ được tháo hoàn toàn khỏi hệ thống.
- **Ô Quick Settings ColorOS 1 chạm + Tự động bật lại (`Auto-Resume`)**: Tạm ẩn nhanh trong 1 chạm trước khi mở app ngân hàng và tự gắn lại sau `3 / 5 / 10 phút`.
- **Chế độ Full Lockscreen tùy chọn**: Có thể bật Trợ năng (`canRetrieveWindowContent="false"`) bất kỳ lúc nào nếu muốn hiện Island ở màn hình khóa, nút Chụp MH / Khóa máy và tự ẩn theo app — hỗ trợ tắt lại 1 chạm bằng `disableSelf()`.

### 2. Music Studio (Đồng bộ màu bìa album & 0% hao pin nền)
- **Lời bài hát đồng bộ trực tiếp (LRCLIB + Disk Cache offline)**: Hỗ trợ chế độ 1 hoặc 2 dòng, 2 nốt móc đơn, chỉnh lệch nhịp `±0.5s`, lưu offline tới 100 bài (`< 500 KB`), chạm câu hát để sao chép, tắt sạch khi thu gọn.
- **Danh sách chờ (Play Queue) & Chuyển đa phiên nhạc (`SPOTIFY ▾`)**: Xem và chọn bài tiếp theo trực tiếp từ Spotify / YouTube Music.
- **Bộ điều khiển mềm & Hẹn giờ tắt nhạc (Sleep Timer)**: Đồng bộ Shuffle, Loop, Heart/Like, thanh âm lượng, hẹn tắt `15 / 30 / 45p / Hết bài` kèm nhỏ dần âm lượng 5 giây.
- **Bong bóng Đĩa Vinyl xoay & Icon Grayscale**: Tự xoay mượt trong chế độ đa nhiệm Split Island; bài local/audio không có ảnh bìa tự hiển thị **icon ứng dụng dạng Grayscale** hòa mượt với nền đen AMOLED.

### 3. Trợ lý Học tập & Tập trung sâu (Study & Deep Focus)
- **Pomodoro (`25/5`, `50/10`, Tùy chỉnh) + Focus Mute**: Tự ghép Split Island cùng đĩa Vinyl nhạc; chế độ **Focus Mute** chặn popup thông báo trên Island (vẫn giữ nguyên khay thông báo gốc & luôn cho `P0_CALL` qua), đếm số thông báo đã chặn và thống kê tổng số phiên/phút học trong ngày.
- **Lịch Google Calendar + Nút `+` Thêm Lịch Thi & Báo Thức Tích Hợp**: Xem Ngày / Tuần này ↔ Tuần tới kèm số tuần ISO 8601 (`T50` / `W50` / `KW50`), banner đếm ngược `≤ 2 giờ`, nút **`+` Thêm lịch nhanh** chuyên dụng cho lịch thi (3 mục: *Giờ bắt đầu–kết thúc • Tên môn • Phòng thi*, chọn nhanh thời lượng `45p–150p`, lặp lại, màu theo bộ màu app), và trình **Báo thức (`AlarmManager.setAlarmClock`)** hỗ trợ chọn thứ lặp lại, nhạc chuông, rung & hiệu ứng đang reo vuốt trái/phải để tắt trên Island.
- **Quick Study Pin**: Ghi chú/công thức 1 dòng chỉnh sửa trực tiếp ngay trên trang Controls của Island lẫn Trang chủ.

### 4. Hệ thống Thiết kế, Tiện ích & Hỗ trợ Đa hãng
- **3 Bộ Phông chữ (`IBM Plex Sans` • `Be Vietnam Pro` • `System`)**: Hỗ trợ chuẩn dấu tầng tiếng Việt & tiếng Đức (`Ä Ö Ü ß`) cùng số liệu thẳng hàng `tnum`.
- **6 Bộ màu 9 Vùng ngữ nghĩa (Dark AMOLED + Light WCAG AA)**: **Catppuccin Mocha / Latte** *(mặc định)*, **Pastel Ocean**, **Rosé Pine**, **Nord Arctic**, **Matcha Sage**, **Graphite Pro** (Panel Nhạc luôn giữ màu động theo ảnh bìa).
- **3 Ngôn ngữ chuyển nóng**: **Tiếng Anh (`EN`) ↔ Tiếng Việt (`VI`) ↔ Tiếng Đức (`DE`)**.
- **Tiện ích thông minh**:
  - **Tùy biến 4 nút Quick Controls** (Đèn pin đa nấc sáng, Pomodoro, Timer 5p, Máy tính, Tạm ẩn Bank, Hẹn ngủ nhạc, Chụp MH, Khóa máy).
  - **Thời tiết lai (Hybrid Weather)** & **3 chế độ Idle Pill** (`Tốc độ mạng / Thời tiết / Đồng hồ`), nút **Độ sáng Auto**, **Cảnh báo ngưỡng sạc pin (`80%–100%`)**, **Chấm đèn Camera/Micro**, **Ghost Mode** (`FLAG_SECURE` ẩn khỏi chụp/quay màn hình), **Cửa sổ nổi ColorOS (`windowingMode = 100`)**, và **Hiệu ứng quét NFC 4 tầng** (sóng radar NFC → tick xanh hỗ trợ cả quét thẻ Visa `0đ` không biên lai trên máy T10 xe buýt TP.HCM qua quyền Usage Access tùy chọn an toàn ngân hàng).
- **Sao lưu & Khôi phục JSON (Android SAF — `0` quyền bộ nhớ)** + **Trình hướng dẫn Onboarding 3 bước**.

---

## Cài đặt & Biên dịch

```powershell
# 1. Chạy toàn bộ bộ kiểm thử tự động JUnit
.\gradlew.bat testDebugUnitTest --console=plain

# 2. Biên dịch bản Release APK (~4.9 MB, tự fallback chữ ký debug nếu chưa có signing.properties)
.\gradlew.bat assembleRelease --console=plain

# 3. Cài trực tiếp lên OPPO / Android qua USB Debugging
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1
```
> *Mẹo Banking-Safe*: Sau khi cài xong qua USB, hãy rút cáp và **tắt lại USB Debugging + Tùy chọn nhà phát triển** để mở app ngân hàng và Green SM bình thường.

## Bản Preview Tương tác & Tài liệu Chi tiết
- **[Website Preview Tương tác (`docs/index.html`)](https://ths04mdat.github.io/dynamic-island-android/)** — trải nghiệm trực tiếp 100% tính năng, hiệu ứng, cử chỉ, 6 bộ màu, phông chữ, 4 tab App Cài đặt & toàn bộ 9 Dialogs trên trình duyệt (chi tiết tại [`docs/PREVIEW.md`](docs/PREVIEW.md))
- [Lịch sử thay đổi (`CHANGELOG.md`)](CHANGELOG.md)
- [Đặc tả Kiến trúc ban đầu (`docs/DESIGN.md`)](docs/DESIGN.md)
- [Báo cáo Tổng hợp Kỹ thuật & Sản phẩm (`docs/PROJECT_MASTER_SUMMARY.md`)](docs/PROJECT_MASTER_SUMMARY.md)
- [Lịch sử Tiến hóa chi tiết (`docs/PROJECT_HISTORY.md`)](docs/PROJECT_HISTORY.md)
- [Chính sách Bảo mật & Khôi phục 3 lớp (`SECURITY.md`)](SECURITY.md)

## Giấy phép
Phát hành theo giấy phép [MIT License](LICENSE) © 2026 [ths04mdat](https://github.com/ths04mdat).
