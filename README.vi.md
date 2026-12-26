# Dynamic Island cho Android (`v5.3.0` — Rainbow Line Chalk & Matte OLED Edition)

[![Android CI](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml)
[![Version](https://img.shields.io/badge/release-v5.3.0-8ECAE6?style=flat)](https://github.com/ths04mdat/dynamic-island-android/releases/tag/v5.3.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%20%2B%20Compose-CBA6F7?style=flat)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-12%E2%80%9315%20(API%2031--35)-A6E3A1?style=flat)](https://developer.android.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-F9E2AF?style=flat)](LICENSE)

> **Ngôn ngữ:** [English (README.md)](README.md) • **Tiếng Việt** • [Hệ thống Thiết kế (`DESIGN.md`)](DESIGN.md) • [**Kim Chỉ Nam Kiểm Toán & Lộ Trình (`v5.4 → v6.0`)**](docs/NORTH_STAR_AUDIT_AND_ROADMAP.md)

Ứng dụng **Dynamic Island 120Hz viết thuần Native Kotlin 2.0 + Jetpack Compose + Material 3**, siêu nhẹ (`< 5 MB`), không quảng cáo, không theo dõi dữ liệu và không chứa thư viện bên thứ ba nặng. Tối ưu chuyên sâu cho **OPPO / OnePlus / Realme (ColorOS 15)** đồng thời tự động thích ứng lỗ camera đa hãng (**Samsung, Xiaomi, Pixel, AOSP**).

Xây dựng trên nền **v5.2.0 Tactile Bento & 100% Opaque Matte OLED** và nâng tầm trong **v5.3.0** với ngôn ngữ thị giác **Vẽ phấn trên bảng đen × Đường ray cầu vồng ToQGer (*Rainbow Line Chalk*)**, ứng dụng sở hữu **129 icon nét phấn vector thuần** (`0` bộ lọc SVG/blur), **Music Studio phong cách Chalk + Train Express**, **Thông báo Bảng tin Nhà ga ToQGer**, **mở rộng full chiều ngang & chiều cao khít động chống xệ/chống ép nút**, cùng **72 bài kiểm thử JUnit tự động**.

---

## Tính năng Nổi bật

### 0. Hệ thống Thiết kế `v5.3.0` — Rainbow Line Chalk & Matte OLED
- **Bảng đen OLED Lì 100% + Tactile Bento**: Vỏ Island `#000000` và các tầng thẻ `#0D0F12` / `#15181E` / `#1F242E` hoàn toàn không dùng blur/kính mờ, viền phấn đứt nét mảnh đã bù đầu nét bo tròn (`StrokeCap.Round`, `1.25dp`, `3.0dp` nét / `3.2dp` hở) vẽ đè sạch trên nền ambient glow (`drawWithContent`), bụi phấn `<= 4.5%` (tuyệt đối không phủ lên chữ nhỏ) và phản hồi chạm mềm *mochi* 120Hz.
- **129 Icon Nét Phấn Vector Thuần (1 nguồn duy nhất 80/20)**: Quản lý tại [`design-system/chalk-icons-catalog.json`](design-system/chalk-icons-catalog.json), tự kiểm định bằng `scripts/validate_chalk_icons.mjs` và sinh đồng bộ sang `ChalkIcons.kt` (136 biểu tượng Android, cô lập `PathParser` theo từng nét) lẫn `docs/js/icons.js` (125 khóa Web) — 22.5% motif tàu hỏa ToQGer ở mặt tiền + 77.5% icon hệ thống nét phấn dễ nhận diện tức thì.
- **Typography Tiếng Việt & Số Thẳng Hàng (`tnum`)**: Đóng gói offline **Patrick Hand** cho tiêu đề/tên ga/tên bài hát/nút hành động (`>= 15sp`, đủ chiều cao cho dấu kép tiếng Việt) kết hợp **Be Vietnam Pro** & **IBM Plex Sans** (`tabularTextStyle()` không bị rơi về Roboto hệ thống).
- **Bảng Tin Nhà Ga & Động Cơ Hình Học Full-Width / Chiều Cao Khít Động**:
  - **Thanh Dock 4 Nhà Ga** nổi có lớp scrim đáy, công tắc **ChalkSwitch** cân đối hai đầu và thanh trượt đường ray **ChalkRailwaySlider** có tà vẹt nghiêng & dải cầu vồng.
  - **Thông báo Bảng tin Nhà ga**: Thanh điều độ `[🚂 App] ──╪──╪──╪── ● Now` chuẩn `dp`, 1 mốc giờ duy nhất, khung tin nhắn bảng đen có **viền trái `3dp` bo cong ôm sát góc `12dp`** khớp 1:1 bản Web Preview.
  - **Thoát trần rộng `320dp` & Chiều cao khít chống xệ/chống ép nút**: `OverlayRootContainer` báo `MEASURED_STATE_TOO_SMALL` để kéo rộng sát mép màn hình (`360dp`–`440dp`); `resolveExpandedTopClearanceDp` & `resolveExpandedHeightDp` tự tính chiều cao khít theo từng loại panel và chừa đủ chiều cao ngăn **Lyrics 1L/2L, Queue, Sleep Timer** để hàng nút bottom `32dp` không bao giờ bị teo dẹt.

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
# 1. Chạy toàn bộ 72 bài kiểm thử tự động JUnit (Chalk WCAG AA, 136 icon PathParser, Hình học Overlay, Lyrics, Backup, Lịch)
.\gradlew.bat testDebugUnitTest --console=plain

# 2. Biên dịch bản Release APK (~4.9 MB, tự fallback chữ ký debug nếu chưa có signing.properties)
.\gradlew.bat assembleRelease --console=plain

# 3. Cài trực tiếp lên OPPO / Android qua USB Debugging
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1
```
> *Mẹo Banking-Safe*: Sau khi cài xong qua USB, hãy rút cáp và **tắt lại USB Debugging + Tùy chọn nhà phát triển** để mở app ngân hàng và Green SM bình thường.

## Bản Preview Tương tác & Tài liệu Chi tiết
- **[Báo Cáo Kiểm Toán Khoa Học & Kim Chỉ Nam Phát Triển (`docs/NORTH_STAR_AUDIT_AND_ROADMAP.md`)](docs/NORTH_STAR_AUDIT_AND_ROADMAP.md)** — tài liệu định hướng chính thức đã chốt qua `/grill-me` cho OPPO A6 Pro 5G (`CPH2781_16.0.5.1601`), gồm 8 quyết định bất biến, phương án vá 14 lỗi thuật toán (`A1–A14`), ma trận 18 tính năng còn thiếu, đặc tả *Fluid Rail Responsive Engine* và kế hoạch 4 đợt phát hành (`v5.4.0 → v6.0.0`) · [Luật dự án (`AGENTS.md`)](AGENTS.md)
- **[Website Preview Tương tác (`docs/index.html`)](https://ths04mdat.github.io/dynamic-island-android/)** — trải nghiệm trực tiếp 100% giao diện `v5.3.0` Rainbow Line Chalk, thông báo Nhà ga ToQGer, Music Studio Chalk + Train, 6 bộ màu, phông Patrick Hand / Be Vietnam Pro / IBM Plex, 4 tab App Cài đặt & toàn bộ 9 Dialogs offline trên trình duyệt (xem [`docs/PREVIEW.md`](docs/PREVIEW.md) & [`docs/chalk-preview.html`](docs/chalk-preview.html))
- [Hệ thống Thiết kế Rainbow Line Chalk (`DESIGN.md`)](DESIGN.md)
- [Lịch sử thay đổi (`CHANGELOG.md`)](CHANGELOG.md)
- [Đặc tả Kiến trúc ban đầu (`docs/DESIGN.md`)](docs/DESIGN.md)
- [Báo cáo Tổng hợp Kỹ thuật & Sản phẩm (`docs/PROJECT_MASTER_SUMMARY.md`)](docs/PROJECT_MASTER_SUMMARY.md)
- [Lịch sử Tiến hóa chi tiết (`docs/PROJECT_HISTORY.md`)](docs/PROJECT_HISTORY.md)
- [Chính sách Bảo mật & Khôi phục 3 lớp (`SECURITY.md`)](SECURITY.md)

## Giấy phép
Phát hành theo giấy phép [MIT License](LICENSE) © 2026 [ths04mdat](https://github.com/ths04mdat).
