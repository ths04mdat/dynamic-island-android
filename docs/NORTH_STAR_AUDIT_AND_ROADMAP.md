# DynamicIsland — Báo Cáo Kiểm Toán Khoa Học & Bản Kế Hoạch Kim Chỉ Nam (`v5.4.0 → v6.0.0`)

> **Trạng thái tài liệu:** **KIM CHỈ NAM CHÍNH THỨC (Official North-Star Blueprint)** — Đã chốt qua phiên kiểm toán mã nguồn toàn diện & phỏng vấn kiến trúc `/grill-me` (`2026-12-26`)  
> **Mốc cơ sở kiểm toán:** `v5.3.0` (`versionCode = 54`, `io.personal.dynamicisland`, commit `3632a14`)  
> **Thiết bị & Firmware chuẩn đích:** **OPPO A6 Pro 5G** · **`CPH2781_16.0.5.1601(EX01C30P01)`** (ColorOS 16.0.5 / Android 16 / API 36 · AMOLED 120Hz `1080×2372 px`, `480 dpi` / `360 dp`, camera nốt ruồi giữa `74×120 px`)  
> **Chuẩn mực áp dụng:** **Superpowers** (*Verification-Before-Completion*, TDD, Spec-First) × **UI/UX Pro Max** (`jetpack-compose`, `app-interface`, `ux-guidelines`, WCAG 2.1 AA) × **Nocturne Chalk × ToQGer** (`DESIGN.md` & `../_shared/nocturne-chalk/`)

---

## 0. Bản Chốt Hiến Chương Dự Án — 8 Quyết Định Bất Biến (`/grill-me`)

Mọi đợt phát triển từ `v5.4.0` đến `v6.0.0` (và mọi phiên làm việc của AI Agent trên repo này) **bắt buộc tuân thủ tuyệt đối** 8 quyết định cốt lõi dưới đây:

| # | Trụ cột | Quyết định chính thức đã chốt | Hệ quả trực tiếp lên kiến trúc & kế hoạch |
| :-: | :--- | :--- | :--- |
| **1** | **Bối cảnh Firmware & Định vị Sản phẩm** | `CPH2781_16.0.5.1601(EX01C30P01)` **không được OPPO hỗ trợ Fluid Cloud / Pill gốc**. Dự án định vị là **Công cụ Cá nhân Nguồn Mở / Portfolio Flagship (MIT, phát hành qua GitHub Releases & USB ADB)** — không bẻ cong kiến trúc để chiều luật Google Play. | DynamicIsland là lớp phủ Island duy nhất trên máy; giữ trọn quyền mạnh của Android 16/ColorOS, đồng thời tận dụng lõi Android 16 (`Notification.ProgressStyle`) ẩn bên dưới. |
| **2** | **Cắt bỏ Tính năng Xung đột / Bất khả thi** | **Ngưng hỗ trợ hoàn toàn NFC Tap-to-Pay** (Bus T10 / Metro BT–ST) và **ngưng hỗ trợ Xanh SM / GreenSM** (`com.gsm.customer`, `com.xanhsm.customer`). Chỉ giữ lại thông báo biên lai thanh toán thật khi Google Wallet / Ngân hàng gửi notification có **số tiền rõ ràng**. | Xóa sạch vòng lặp polling `UsageStats` `1.4s` (`2,570` IPC/giờ), gỡ 2 quyền `NFC` & `PACKAGE_USAGE_STATS` khỏi Manifest → đạt `0%` polling nền đúng nghĩa; giữ Grab, Be, ShopeeFood, Shopee. |
| **3** | **Kiến trúc Host & Màn hình khóa** | **Ưu tiên chế độ Full Accessibility làm mặc định sử dụng hằng ngày** để luôn có Dynamic Island trên Màn hình khóa, nút Chụp MH / Khóa máy & App Blacklist (chấp nhận tắt Trợ năng thủ công khi dùng Ngân hàng/GreenSM). | Bắt buộc **vá triệt để luồng bàn giao `Accessibility → Banking-Safe`** (yêu cầu cấp sẵn `SYSTEM_ALERT_WINDOW` làm lớp đệm để khi tắt Trợ năng pill không chết), **vá lỗ hổng lộ OTP trên Lockscreen (P0)** và **xây dựng Live Lockscreen Calibration Preview**. |
| **4** | **Động cơ Co giãn Kích thước (*Fluid Rail*)** | Chuyển sang **Fluid Rail 2 trục**: giữ thanh kéo Chiều rộng có vạch sàn an toàn theo lỗ camera & tự trả `cameraGap = 0` khi kéo lệch khỏi nốt ruồi; đổi Chiều cao Mở rộng sang **3 mức Mật độ (`Khít / Cân đối / Thoáng`) + đệm `+0..+80 dp`** tự đo theo `fontScale`; thêm **Xem trước Màn khóa trực tiếp** và **Vật lý Lò xo thật**. | Chấm dứt 100% vùng chết thanh kéo (`60%` chiều cao, `71%` Idle, `100%` Damping), lỗi tràn ngang Quick Panel (`378 > 334 dp`), vỡ `10+` pill hẹp, cắt dọc `fontScale` và cắt mép SurfaceFlinger. |
| **5** | **Hệ thống Thiết kế *Nocturne Chalk × ToQGer*** | **Thống nhất 100% luật 80/20** trên đủ **11 Expanded Panel + Split Bubble + 9 Dialog** (Media giữ màu động theo ảnh bìa); tách riêng gói **#1 `Rainbow Line Chalk`** và khôi phục **#2 `Catppuccin` thật**; khóa mặc định **`Be Vietnam Pro`**; chữa **WCAG AA** toàn bộ 7 gói Dark & Light; xóa sạch `LiquidGlass.kt` & `material-icons-extended`. | Chấm dứt bản sắc phân mảnh (chỉ 3/11 panel theo Chalk), lỗi chỏi màu 4 Nhà Ga, đường ray Dock xẹp `0 dp`, `Patrick Hand 9.5 sp`, và `6/6` bảng Light Mode trượt WCAG AA. |
| **6** | **Lấp đầy Toàn bộ Tính năng Dynamic Island** | Chốt triển khai **đủ cả 4 Nhóm tính năng còn thiếu (18 năng lực)** phân kỳ khoa học qua `v5.5 → v5.6 → v6.0` (Cảm biến Cam+Mic/Đèn pin/Quay MH/Hotspot/Pin yếu → Điều khiển HUD Âm lượng/DND/Loa cuộc gọi/Pin L-R-Case/Ghi âm gốc → Android 16 `ProgressStyle`/Đa toa 3–5/Station Log/Quick Share/Maps → Line Modes/Dynamic Shelf/Music Studio v2/Haptics). | Đưa DynamicIsland đạt độ đầy đủ tính năng ngang tầm iPhone iOS 16–26 kết hợp tối ưu sâu hệ sinh thái Android 16 trên `CPH2781`. |
| **7** | **Web App Digital Twin & Đa ngôn ngữ (`EN\|VI\|DE`)** | Nâng Web App (`docs/`) thành **Digital Twin đối chiếu `[Ideal Android 16 HAL ↔ My OPPO A6 Pro 5G CPH2781_16.0.5.1601]`** sinh chung từ `tokens.json` / `layout-policy.json`; **giữ đủ 3 ngôn ngữ `EN | VI | DE`** (thêm `res/values-de/strings.xml`, sửa ngữ pháp & cuộc gọi `DE`, cải tổ văn phong ấm áp gọn `<= 90` ký tự mang hơi thở ToQGer, dời biệt ngữ kỹ sư vào ngăn *Diagnostics*). | Web App vừa phô diễn 100% thiết kế lý tưởng (đèn pin 4 nấc, Lockscreen, ProgressStyle...) vừa giải thích minh bạch giới hạn phần cứng/ROM thực tế trên `CPH2781`; xóa sạch độ lệch mã & CDN ngoài. |
| **8** | **Quản trị Kho Mã & Kỷ luật Tài liệu** | `main` cục bộ đồng bộ `v5.3.0`; báo cáo này đặt tại `docs/NORTH_STAR_AUDIT_AND_ROADMAP.md`, kèm tệp luật nội bộ `AGENTS.md` ở gốc repo và liên kết nổi bật từ `README.md` / `README.vi.md`. | Đảm bảo mọi phiên phát triển kế tiếp đều bám cùng một bản thiết kế, một chuẩn thẩm mỹ và cổng kiểm chứng tự động thống nhất. |

---

## 1. Hồ Sơ Định Lượng Xác Minh Thực Nghiệm (`v5.3.0` Baseline)

Toàn bộ số liệu nền được đo trực tiếp bằng chạy tươi công cụ trên bản `v5.3.0` (`3632a14`):

| Hạng mục đo | Phương pháp xác minh | Kết quả thực tế | Đánh giá |
| :--- | :--- | :--- | :--- |
| **Mã nguồn Android chính** | Đếm `app/src/main/java/**/*.kt` | **73 tệp · `33,343` SLOC** | 2 lớp lớn nhất (`IslandStateCoordinator.kt` `2,833` + `IslandNotificationService.kt` `1,900`) chiếm `52.9%` tầng lõi |
| **Kiểm thử JVM chạy tươi** | `.\gradlew.bat testDebugUnitTest --rerun` | **PASS `72 / 72`** (`14` suite, `0.88s`) | Tốc độ tốt nhưng `0` UI/Snapshot test & có 1 test tự chứng minh (`Gate5StateEngineTest.kt:308`) |
| **Phân tích tĩnh Android Lint** | `.\gradlew.bat lintDebug` | **`0` Errors · `20` Warnings** | Gồm `3 × UseOfNonLambdaOffsetOverload`, `4 × ObsoleteSdkInt`, `2 × MonochromeLauncherIcon`, `1 × DiscouragedApi`, `10 × GradleDependency` |
| **Pipeline Icon Chalk** | `node scripts/validate_chalk_icons.mjs` | **PASS**: `129` unique (`29` hero20 = `22.5%`, `100` sys80), `136` Android, `125` Web, `0` filter | Điểm sáng chuẩn mực về quản trị 1 nguồn duy nhất |
| **Web App (`docs/`)** | Đếm `.html/.css/.js` trong `docs/` | **11 tệp · `13,092` dòng** (`10,744` chính + `2,348` `chalk-preview.html`) | Lệch sâu so với Android, `25+` `!important`, `chalk-preview.html` gọi Google Fonts CDN ngoài |
| **Dung lượng APK thực tế** | `releases/DynamicIsland-v5.3.0-release.apk` | **`5,657,611 bytes` (`5.40 MiB` / `5.66 MB`)** | Debug APK phình tới `65.21 MB` vì `material-icons-extended` chưa gỡ |
| **Quét tĩnh A11y & Compose** | Regex trên toàn bộ 73 tệp `.kt` | `ANIMATOR_DURATION_SCALE` = **`0`** · `collectAsStateWithLifecycle` = **`0`** (vs `5` `collectAsState`) · `semantics/Role` trên 9 tệp Overlay = **`0`** · `contentDescription = null` = **`110`** · `LiquidGlass*` = **`138` lệnh gọi (14 tệp)** | Lỗ hổng A11y và nợ chuyển đổi kỹ thuật lớn |

---

## 2. Những Ưu Điểm & Tài Sản Kỹ Nghệ Cốt Lõi Cần Kế Thừa

1. **Giải pháp thực địa xuất sắc cho hệ sinh thái Việt Nam & `CPH2781`:** Kiến trúc Dual-Mode (`OverlayWindowHost.kt`) dùng chung 1 động cơ Compose 120Hz cho cả `TYPE_ACCESSIBILITY_OVERLAY` (Full Lockscreen) lẫn `TYPE_APPLICATION_OVERLAY` qua `WindowContext` (Banking-Safe tháo view triệt để bằng `WindowManager.removeView()`), kèm Quick Settings Tile 1 chạm và `canRetrieveWindowContent="false"`.
2. **Kỷ luật Zero-Telemetry & Zero-Bloat SDK:** Không quảng cáo, không analytics, không Firebase/OkHttp/Retrofit/Glide/Coil/Gson/Hilt; chỉ kết nối mạng theo yêu cầu đến 2 API công khai (`lrclib.net`, `open-meteo.com`).
3. **Kỹ thuật Android Framework tầng sâu:**
   - Phát hiện và vượt trần đo `320 dp` `WRAP_CONTENT` (`config_prefDialogWidth`) bằng `OverlayRootContainer` (`View.MEASURED_STATE_TOO_SMALL`).
   - Cơ chế **Khôi phục an toàn 3 lớp** chống vòng lặp `0 → 0` (`SafeSettingsManager.resolveSafeRestoreTarget`).
   - Ngủ sâu `Recomposer` khi tắt màn hình (`OverlayLifecycleOwner`), chống burn-in AMOLED (`±2 px`/3p), cô lập recomposition tốc độ mạng ở composable lá, và lọc triệt để Bluetooth `ACL_*` lạ.
4. **Trải nghiệm Music Studio & Học tập có chiều sâu vượt trội:** Multi-session switcher, Live Synced Lyrics LRCLIB + Disk Cache 100 bài + offset `±0.5s`, Play Queue tương tác Spotify/YT Music, Sleep Timer fade-out 5s, đĩa Vinyl xoay, nhận diện bìa trống lưới `5×5` chuyển icon app Grayscale, Pomodoro + Focus Mute + Google Calendar 2 chiều + Oplus Zoom Window (`windowingMode = 100`).
5. **Hệ sinh thái Thiết kế & Công cụ nội bộ hiện đại:** Pipeline `129` icon vector thuần 1 nguồn (`chalk-icons-catalog.json` + JVM `PathParser` validation), toán học bù đầu nét tròn `StrokeCap.Round` (`computeRoundCapDashIntervals`), Dark Mode `RainbowChalkDarkPalette` đạt tương phản `8.5:1–18.2:1`, i18n `interface` (`0` overhead DEX), và Web App Digital Twin mô phỏng đầy đủ không cần cài APK.

---

## 3. Giải Phẫu 4 Vấn Đề Thực Địa Trên `CPH2781_16.0.5.1601` & Quyết Định Kỹ Thuật

### 3.1. Lỗi Quay Video (Camera + Micro Hoạt Động Đồng Thời)
- **Nguyên nhân trong mã nguồn (4 lỗi xếp chồng):**
  1. [`SystemAlertsOverlay.kt:94–110`](../app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt) dùng `if (cameraActive) PhotoCamera else Mic` ở vế trái → khi bật cả 2, **vế trái nuốt mất Micro** trong khi vế phải vẫn vẽ 2 chấm (`PrivacyGlowDots`).
  2. [`DynamicIslandOverlay.kt:340`](../app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt) viền pill cũng chọn độc quyền 1 màu xanh lá.
  3. [`DynamicIslandOverlay.kt:795–813`](../app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt) dán nổi `PrivacyGlowDots` ở góc `Alignment.TopEnd` khi pill đang bận → **đè trực tiếp lên đồng hồ `16:01`, sóng nhạc, `% pin`** (như ảnh phản hồi thực tế `feedback/1.jpg`).
  4. [`OverlayWindowHost.kt:214`](../app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt) dễ báo chấm xanh giả khi bật Đèn pin do lệch logical/physical Camera ID trên cụm nhiều ống kính OPPO; chạm vào pill riêng tư không mở bảng thông tin cảm biến.
- **Giải pháp kỹ thuật đã chốt:**
  - Tạo **`DualPrivacyLeftCluster(cameraActive, micActive, sizeClass)`**: khi cả 2 cùng bật, vẽ cụm gộp `[📷 xanh | 🎙 cam]` trong 1 nền matte có viền phấn đứt chuyển sắc Xanh → Cam (tự thu về 1 icon gộp `ChalkIcons.Videocam` + chấm cam ở mức `MICRO`).
  - Xóa hoàn toàn lớp dán nổi `Alignment.TopEnd`; cấp **slot riêng không đè chữ** bên trong vế phải `CutoutSafeSplitRow` (Compact) và trên thanh tiêu đề (Expanded).
  - Thêm **`ExpandedPrivacyInspectorContent`** (xem trạng thái Camera/Micro, thời lượng phiên đang ghi, nút tắt tiếng nhanh/nhảy Cài đặt Quyền riêng tư) và đối chiếu `FLASH_INFO_AVAILABLE` để loại trừ báo giả từ đèn pin.

### 3.2. Thất Bại NFC Tại Máy T10 Xe Buýt & Cổng Visa Metro BT–ST → Ngưng Hỗ Trợ NFC Tap-to-Pay
- **Bằng chứng khoa học (5 nguyên nhân bất khả kháng trên Android 16 không Root):**
  1. Bus T10 & Metro BT–ST dùng **EMV Open-Loop Mass Transit (`0đ` ODA / Deferred Auth)**: Google Wallet **không phát thông báo tại thời điểm táp cổng** (biên lai gộp chỉ về sau nhiều giờ).
  2. `com.oplus.nfc` / `com.android.nfc` không phát `StatusBarNotification` cho giao dịch HCE.
  3. Google Wallet thực thi APDU qua **`TpHceService` (`HostApduService` — Service nền, KHÔNG mở `Activity`)**, nên cả `TYPE_WINDOW_STATE_CHANGED` lẫn `UsageStatsManager.queryEvents()` tìm `ACTIVITY_RESUMED` ([`OverlayWindowHost.kt:381`](../app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt)) đều nhận kết quả rỗng.
  4. Vòng watcher còn tự tắt cứng khi khóa màn hình (`!st.isLocked` ở `L335`), tịt ngòi khi máy để Rung/Im lặng, bị Android 15/16 siết *Restricted Settings*, lại đốt **~2,570 IPC/giờ** (`1.4s` polling + Main-thread `audioPlaybackCallback`) và **báo giả NFC + rung mỗi khi tự mở app Wallet**.
  5. `android.nfc.action.TRANSACTION_DETECTED` bị Android giới hạn đặc quyền nhà mạng/chủ AID — app ngoài không thể lắng nghe HCE của Google Wallet nếu không Root/Xposed.
- **Quyết định thực thi (`v5.4.0`):**
  - **Xóa sạch Tầng 2–3–4 NFC**: xóa `startBankingSafeNfcWatcherIfEligible`, `probeRecentWalletNfcTap`, `audioPlaybackCallback`, `isWalletNfcTapComponent`, `ACTION_ADAPTER_STATE_CHANGED`; gỡ **`PACKAGE_USAGE_STATS`** và **`NFC`** khỏi `AndroidManifest.xml`; rút danh sách quyền từ `8 → 7` mục.
  - **Giữ tối giản biên lai thanh toán thật (Tầng 1 sạch):** chỉ kích hoạt `WalletPaymentIslandItem` khi Google Wallet hoặc app Ngân hàng gửi thông báo có **số tiền giao dịch rõ ràng** (`amountMatch.isNotBlank() && !zeroAmount`), tuyệt đối không phỏng đoán *"NFC Transit Tap"*.

### 3.3. Xung Đột GreenSM (Xanh SM) & Lỗi Rớt Pill Khi Tắt Trợ Năng
- **Truy vết gốc rễ:** SDK chống gian lận của GreenSM quét toàn cục `AccessibilityService` và buộc tắt hoàn toàn Trợ năng Dynamic Island mới cho vào app. Khi bạn tắt Trợ năng, [`IslandAccessibilityService.kt:112–123`](../app/src/main/java/com/oppo/dynamicisland/service/IslandAccessibilityService.kt) gặp 2 bẫy: (1) nếu chưa cấp `SYSTEM_ALERT_WINDOW`, nó gọi thẳng `IslandKeepAliveService.stop(this)` làm **chết hẳn pill**; (2) nếu `IslandKeepAliveService` bị RAM Cleaner dọn trước đó, lệnh `startForegroundService()` từ nền bị Android 15/16 chặn bằng `ForegroundServiceStartNotAllowedException` nhưng bị nuốt trắng tại [`IslandKeepAliveService.kt:50`](../app/src/main/java/com/oppo/dynamicisland/service/IslandKeepAliveService.kt).
- **Quyết định thực thi (`v5.4.0`):**
  - **Ngưng hỗ trợ Xanh SM** (`com.gsm.customer`, `com.xanhsm.customer`) khỏi `VnLiveActivityParser` & `DefaultAllowedNotificationPackages` (giữ Grab, Be, ShopeeFood, Shopee).
  - **Bọc thép luồng bàn giao `Full Accessibility ↔ Banking-Safe`:** luôn yêu cầu cấp sẵn quyền `SYSTEM_ALERT_WINDOW` ngay cả khi dùng chế độ Full Accessibility mặc định; đảm bảo `IslandKeepAliveService` chạy song song an toàn và chuyển ngay sang `BANKING_SAFE` trong `0ms` khi tắt Trợ năng (không nuốt ngoại lệ, phát thông báo chạm-để-khôi-phục nếu OS chặn FGS nền).

### 3.4. Web App (`docs/`) Trong Vai Trò Digital Twin Đối Chiếu `Ideal ↔ CPH2781`
- **Tái kiến trúc Web App (`v5.6.0`):**
  - Thêm bộ chuyển đổi **Device Reality Toggle** ở thanh đầu trang: **`Ideal Android 16 (Full HAL)`** *(đèn pin 4 nấc, Màn khóa Full, Pin L/R/Case, Android 16 ProgressStyle)* ↔ **`My OPPO A6 Pro 5G (CPH2781_16.0.5.1601)`** *(tự đánh dấu rõ từng giới hạn thực tế: HAL Đèn pin cố định 100%, không có Fluid Cloud gốc, chế độ dự phòng khi tắt Trợ năng cho Ngân hàng/GreenSM, NFC HCE đã gỡ)*.
  - Sinh đồng bộ hằng số từ **`design-system/tokens.json`** & **`design-system/layout-policy.json`** (giống `chalk-icons-catalog.json`), đồng bộ đủ `Idle Border Studio`, `Notif Duration`, thông số sạc thực (bỏ hằng số giả `"4.3 V"/"34.8°C"`), sửa lỗi copy sai lệnh ADB `com.oppo.dynamicisland` → `io.personal.dynamicisland` (`ACTION_SET_BANKING_PAUSE`), xóa CDN Google Fonts trong `docs/chalk-preview.html` và gỡ `25+` cờ `!important`.

---

## 4. Toàn Bộ Danh Mục Lỗi Tồn Tại & Phương Pháp Xử Lý Kỹ Thuật (A1–A14, UI/UX, Bảo Mật, Văn Phong)

### 4.1. 14 Lỗi Thuật Toán & Hệ Thống Lõi (`A1–A14`)

| Mã | Mức độ | Tệp & dòng mã nguồn | Lỗi gốc & Phương pháp vá chính xác |
| :-: | :---: | :--- | :--- |
| **A1** | **P0** | [`IslandAlarmRingingService.kt:120–208`](../app/src/main/java/com/oppo/dynamicisland/providers/alarm/IslandAlarmRingingService.kt), [`AndroidManifest.xml:124`](../app/src/main/AndroidManifest.xml) | **WakeLock tự hủy ngay trước khi reo** (`L139` `stopAlarmPlayback()` nhả luôn `wakeLock` vừa cấp ở `L120`); thiếu `AudioFocus`, rò rỉ `MediaPlayer` khi `prepare()` lỗi, thiếu `MY_PACKAGE_REPLACED` (mất sạch báo thức mỗi lần cài đè APK!) & `LOCKED_BOOT_COMPLETED`.<br>**Cách vá:** Tách `stopAudioAndVibrationOnly()` khỏi `releaseWakeLock()`, thêm `AudioFocusRequest(USAGE_ALARM)`, `mp.release()` trong `catch`, `setFullScreenIntent`, đăng ký `MY_PACKAGE_REPLACED` + `LOCKED_BOOT_COMPLETED`, và kiểm `canScheduleExactAlarms()`. |
| **A2** | **P0** | [`CalendarAgendaProvider.kt:202–250, 422–438, 567`](../app/src/main/java/com/oppo/dynamicisland/providers/calendar/CalendarAgendaProvider.kt), [`IslandStateCoordinator.kt:798`](../app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt) | **Sửa sự kiện Google Calendar phá hủy vĩnh viễn `RRULE` phức tạp** (`BYDAY`/`MONTHLY`/`UNTIL` bị ép thành `FREQ=WEEKLY` hoặc `null`); sai ranh giới ngày DST (`+24h` cứng); `DURATION` bỏ qua `P1D/P1W`; bấm đúp Migrate tạo trùng sự kiện.<br>**Cách vá:** Lưu `originalRrule` + cờ `repeatModifiedByUser` để bảo toàn 100% quy tắc gốc khi không đổi Lặp lại; dùng `localDate.plusDays(1).atStartOfDay(zoneId)` cho DST; query đệm `±24h`; lọc `STATUS_CANCELED`; khóa `AtomicBoolean` & xóa từng mục ngay sau khi insert thành công. |
| **A3** | **P0** | [`VnAndOtpOverlay.kt:189–299`](../app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt), [`IslandStateCoordinator.kt:1464`](../app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt) | **Lộ mã OTP rõ (plaintext) trên Màn hình khóa** *(đặc biệt nguy hiểm vì bạn dùng Full Accessibility Lockscreen hằng ngày!)*: khóa máy khi OTP đang hiện (`28s`) hoặc đang nằm chờ trong `deferredTransients` (`90s`) không ẩn OTP.<br>**Cách vá:** Xóa ngay `OtpIslandItem` khỏi cả `activeTransientItem` và `deferredTransients` ngay trong `updateContext(locked = true)`, thêm che trực tiếp trong Composable khi `maskOnLockscreen`, và tự xóa clipboard OTP sau `45s` trên Android 12. |
| **A4** | **P0** | [`SystemEventReceiver.kt:71–116, 364–395`](../app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt) | **Bẫy 1.000× dòng sạc & báo giả SuperVOOC khi đang xả pin:** `rawToAmps()` cắt µA/mA tại `50_000` biến sạc nhỏ giọt `45,000 µA` (`0.19W`) thành `45A → 120W`; `abs(raw)` biến dòng tụt pin `-4.5A` thành SuperVOOC; `chg_type >= 1` nhầm sạc thường 5V.<br>**Cách vá:** Chuẩn hóa đơn vị µA theo CDD Android 12+, kiểm `EXTRA_STATUS == BATTERY_STATUS_CHARGING` + dấu dòng điện tương đối (không dùng `abs()` mù quáng), kiểm đúng giá trị Oplus VOOC và không tự nhân đôi công suất trên máy đơn cell. |
| **A5** | **P0** | [`IslandStateCoordinator.kt:582, 739, 994, 1036, 2081`](../app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt) | **Lỗi BAL khi mở App ở chế độ Banking-Safe:** Gọi `collapse(force = true)` (tháo cửa sổ `wm.removeView()`) TRƯỚC `launchIntentFromOverlay()` → Android 15/16 chặn mở app.<br>**Cách vá:** Luôn chạy `launchIntentFromOverlay()` trước khi gỡ cửa sổ, trì hoãn `collapse(force = true)` `180ms` sau đó; dùng `MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS` trên API 36. |
| **A6** | **P1** | [`IslandNotificationService.kt:1443–1479`](../app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt), [`LiveActivityOverlay.kt:67, 290`](../app/src/main/java/com/oppo/dynamicisland/ui/overlay/LiveActivityOverlay.kt) | **Đồng hồ đếm ngược / Bấm giờ / Ghi âm gốc OPPO ĐỨNG HÌNH không nhảy giây & 0 nút điều khiển:** Lưu ảnh chụp `delta` tĩnh, ghi đè `totalDurationMs` làm vòng tròn đứng 100%, và ẩn nút khi `isInternal == false`.<br>**Cách vá:** Lưu `chronometerBaseEpochMs` + `isCountDown`, chạy ticker `1000ms` theo `elapsedRealtime()`, giữ nguyên `initialTotalDurationMs`, và nối các `Notification.Action` (Pause/Stop/+1m) từ `NotificationActionStore` lên UI. |
| **A7** | **P1** | [`LyricsProvider.kt:64–112, 214–345, 431–478`](../app/src/main/java/com/oppo/dynamicisland/providers/media/LyricsProvider.kt) | **Pruner tự xóa `track_offsets.json`** khi >100 bài; race ghi đĩa không atomic; bước tìm #4 ghép sai bài hát khác nghệ sĩ; `retryLyricsFetch()` không xóa cache `NotFound`; thiếu `<mm:ss.xx>`, `[offset:]`, `(Remix)`, CJK `【】`, `Đen x JustaTee`, `- Topic`.<br>**Cách vá:** Chuyển `track_offsets.json` sang `filesDir` + `Mutex` + ghi atomic `.tmp → rename`; bước mờ yêu cầu `Δduration <= 6s` + khớp nghệ sĩ; `evictCached()` khi Retry; nâng cấp parser LRC & bộ lọc tiêu đề đa ngôn ngữ. |
| **A8** | **P1** | [`IslandNotificationService.kt:827–1234`](../app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt) | **Bão hòa điểm Media sau 11,57 ngày uptime** (`999_999L`); callback `Palette` bất đồng bộ ghi đè Track A lên Track B; `manualSelectedToken` kẹt trên app tạm dừng; `getBitmap` + `scaleDown` trên Main Thread.<br>**Cách vá:** Chấm điểm theo hiệu tương đối `(nowElapsed - updated)`; xác minh `currentTrackSignature` trong callback `Palette`; cache bitmap trên `Dispatchers.Default`; tự nhả `manualSelectedToken` khi phiên khác chủ động phát. |
| **A9** | **P1** | [`IslandStateEngine.kt:104–183`](../app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateEngine.kt), [`IslandNotificationService.kt:1299–1331`](../app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt) | **`preferredPrimaryId` cho Media (P3) đè P0 Ongoing Call / P2 Maps**; P1 OTP che P0 Call `28s`; `DeferredTransientBuffer` không tự xả lại sau khi thoát game & xả vô hình khi `HIDDEN`; VN Live hoàn tất **dính chết** trên Island và không vuốt ẩn được.<br>**Cách vá:** Chỉ cho `preferredPrimaryId` đảo trong cùng tier hoặc `P2↔P3`; xếp phụ theo `timestampMs DESC`; gỡ `snoozedMediaSignature` khi chuyển `PAUSED → PLAYING`; gọi `scheduleDeferredDrainIfReady()` khi rời game/mở màn & khóa khi `HIDDEN`; khóa VN Live theo `sbn.key`, xóa ngay khi `parseNotification() == null` và hỗ trợ vuốt ngang. |
| **A10** | **P1** | [`OtpNotificationParser.kt:13–59`](../app/src/main/java/com/oppo/dynamicisland/providers/notification/OtpNotificationParser.kt), [`IslandNotificationService.kt:1605`](../app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt) | **OTP bỏ sót SMS ngân hàng VN không dấu** (`"Ma xac thuc"`), bắt nhầm `"mã giao dịch"`, bị bộ lọc burst `1800ms` nuốt sau SMS trừ tiền, thiếu `com.coloros.mms`/VPBank/TPBank/ACB trong Allowlist.<br>**Cách vá:** Chạy `OtpNotificationParser` **trước** burst filter; đổi khóa burst theo `$pkg|$sender|$messageHash`; bỏ dấu ASCII + biên từ `\b`, bỏ `"mã giao dịch"`, hỗ trợ `123-456`; thêm `com.coloros.mms` & các ngân hàng VN còn thiếu. |
| **A11** | **P1** | [`QuickControlsHelper.kt:59–208`](../app/src/main/java/com/oppo/dynamicisland/providers/tools/QuickControlsHelper.kt) | **Độ sáng OLED kẹt `6%`** nếu mở lần đầu ban đêm (`maxScale` khóa `255` trên màn `4095`); **Âm lượng chạy tới `17` IPC đồng bộ trên Main Thread** và làm nháy HUD gốc ColorOS.<br>**Cách vá:** Ưu tiên `screen_brightness_float` (`0f..1f`); debounce kéo âm lượng `35ms` trên `Dispatchers.IO`, bỏ vòng lặp kiểm đồng bộ sau `setVolumeTo()`, tắt `FLAG_SHOW_UI` khi Sleep Timer fade-out. |
| **A12** | **P1** | [`InternalTimerEngine.kt:59–224`](../app/src/main/java/com/oppo/dynamicisland/providers/live/InternalTimerEngine.kt) | **Trôi đồng hồ wall-clock (`currentTimeMillis`) & bị Doze treo khi tắt màn.**<br>**Cách vá:** Đổi 100% sang `SystemClock.elapsedRealtime()`, đặt 1 `AlarmManager` dự phòng chống Doze kèm rung/âm nhẹ khi kết thúc, sửa race nút `+1m`. |
| **A13** | **P1** | [`NativeAlarmParser.kt`](../app/src/main/java/com/oppo/dynamicisland/providers/notification/NativeAlarmParser.kt), [`SystemEventReceiver.kt:455`](../app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt), [`IslandNotificationService.kt:1344, 1804`](../app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt) | **Báo thức OPPO báo giả sớm** (*"Sắp báo thức / Tắt ngay"*), **Bluetooth kẹt kết nối** khi `AudioManager` trễ 50ms, **Cuộc gọi & Maps thiếu tiếng Đức (`DE`)**.<br>**Cách vá:** Chặn chuỗi sắp reo/tạm hoãn + đọc `EXTRA_BIG_TEXT` + `\baus\b` + 12h AM/PM; Bluetooth kiểm lại sau `300ms` & dọn `lastBluetoothAlertByKey`; bổ sung đầy đủ từ khóa `DE` cho Call (`Annehmen/Ablehnen/Auflegen/Stumm`) & Maps (`links/rechts/Kreisverkehr/Ziel`). |
| **A14** | **P1** | [`PreferencesRepository.kt:541–662`](../app/src/main/java/com/oppo/dynamicisland/core/settings/PreferencesRepository.kt), [`OverlayWindowHost.kt:256–357`](../app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt), [`NetworkSpeedMonitor.kt:80`](../app/src/main/java/com/oppo/dynamicisland/providers/tools/NetworkSpeedMonitor.kt), [`WeatherProvider.kt:68, 240`](../app/src/main/java/com/oppo/dynamicisland/providers/tools/WeatherProvider.kt) | **Mất 5 cài đặt khi khôi phục JSON**, **rò rỉ bộ nhớ `systemActionHandler` + Service/WindowContext** ở `OverlayWindowHost.stop()`, `NetworkSpeedMonitor` dùng wall-clock & gắn cứng `"5G"`, `WeatherProvider` cắt `104°F → -16°C` & giấu lỗi mạng/429.<br>**Cách vá:** Hợp nhất serializer calibration, xóa `systemActionHandler` trong `stop()`, dùng `elapsedRealtime()` & phân biệt 4G/5G, sửa regex `(-?\d{1,3})\s*°` và hiển thị rõ trạng thái lỗi mạng trong `WeatherCityPickerDialog`. |

### 4.2. Kiến Trúc, Bảo Mật Dữ Liệu, Vận Hành & Văn Phong

- **Kiến trúc & Kho mã:**
  - Phân tách 2 God-Class (`IslandStateCoordinator.kt` `2,833` LOC & `IslandNotificationService.kt` `1,900` LOC) thành **5 Coordinator mô-đun** (`Media`, `NotificationLive`, `Utility`, `OverlayWindow`, `DemoStudio`) tiêm qua `AppContainer` khởi tạo lười.
  - Xóa `androidx.compose.material:material-icons-extended` (`app/build.gradle.kts:136`), xóa lớp bọc `LiquidGlass.kt` (`138` lệnh gọi trên `14` tệp), thay `5/5` `collectAsState()` → `collectAsStateWithLifecycle()`, xóa test tự chứng minh (`Gate5StateEngineTest.kt:308`).
- **Bảo mật & Vận hành:**
  - `HttpClientLite`: chặn trần đọc tối đa `1 MB` (chống OOM), xác thực `https://`, tắt redirect chéo, thêm `networkSecurityConfig`, đồng bộ hóa `HostCircuit`.
  - `WeatherProvider`: làm tròn GPS `%.2f` (≈ `1.1 km`) trước khi gửi `open-meteo.com`.
  - `BankingAutomationReceiver`: gắn `EXTRA_IS_SENSITIVE` khi copy token (`SystemTab.kt:670`), nâng token lên `128-bit`, dùng `MessageDigest.isEqual`, chống spam log, dùng `goAsync()` xử lý cold-start, gắn nút xoay vòng token lên UI.
  - `SettingsBackupManager`: tách **Sao lưu riêng tư** vs **Chia sẻ cấu hình cộng đồng** (lọc sạch GPS, ghi chú, lịch, báo thức, danh sách app khóa); chặn dung lượng đọc SAF và kiểm giao thức `ringtoneUri`; dọn `recentPkgBurstMs` (đang giữ vĩnh viễn lịch sử tên liên hệ); nâng `IslandLogger` che OTP 4–5 số, SĐT/thẻ, MAC, URL query.
  - `SafeSettingsManager` & `scripts/restore_oppo_defaults.ps1`: **bổ sung khôi phục `disable_front_finger_sound = 0`**.
  - `scripts/install_to_oppo.ps1` & `rollback`: sửa `(Get-Command adb).Source` (chữa lỗi dừng khi `adb` nằm trên `PATH`).
  - `.github/workflows/android-ci.yml`: thu hẹp `permissions: contents: read` ở job build/PR, tách `contents: write` sang job release tag, ghim commit SHA các action, không gán nhãn bản ký debug là `release-apk`, và chạy `node scripts/validate_chalk_icons.mjs` trong CI.
- **Văn phong & Đa ngôn ngữ (`EN | VI | DE`):**
  - Xóa biệt ngữ kỹ sư (`restore_oppo_defaults.ps1`, `Recomposer`, `P0/P2`, `heads_up = $v`, `0đ` trong EN) và chuỗi cá nhân hóa cứng (`"OPPO A6 Pro 5G"`, `"xe buýt T10"`, `"Đang học"`, `"Động cơ"`) khỏi UI thường ngày; dồn thông số kỹ thuật vào ngăn *Diagnostics*.
  - Nén mô tả cài đặt xuống **`<= 90` ký tự** (2 dòng gọn trên `360 dp`), đưa chất kể chuyện *ToQGer* tinh tế vào đúng 20% mặt tiền.
  - Bổ sung `app/src/main/res/values-de/strings.xml`, sửa lỗi số ít/số nhiều & quá tải `"Aus"` trong `DeStrings.kt`, nối lại 18 khóa `IslandStrings` bỏ hoang (nhất là thông báo `IslandKeepAliveService`).

---

## 5. Đặc Tả Động Cơ Hiển Thị Thích Ứng (*Fluid Rail Responsive Engine*) & Chuẩn UI/UX Pro Max

### 5.1. Nguyên Lý Co Giãn 2 Trục Không Vùng Chết — Không Cắt Chữ

```mermaid
flowchart TD
    IN["Ho so nguoi dung + Phan cung thuc\n(Home/Lock Profile, DisplayCutout, Screen W/H,\nfontScale, isSplitDual, activeItem)"] --> GAP["1. activeCameraGapDp Dong\nChi tru cutout khi Pill giao cat thuc su\nvoi boundingRectTop (ve 0dp khi keo lech X/Y)"]
    GAP --> WING["2. Chieu rong kha dung moi canh\nwingDp = (pillW - activeCameraGapDp - 2*hPad) / 2\nSan an toan: minSafeW = activeCameraGapDp + 2*hPad + 48dp"]
    WING --> CLASS["3. 4 Bac Thich Ung (IslandPillSizeClass)\nMICRO 22-34dp | COMPACT 35-56dp\nSTANDARD 57-84dp | WIDE >=85dp"]
    CLASS --> PILL["4. Render dong nhat 100% loai Pill\nKhong loai nao bo qua sizeClass;\nSlot Privacy rieng khong de chu"]
    IN --> EXP["5. Expanded Intrinsic + 3 Breakpoints\nBoxWithConstraints (Narrow <280 | Std | Wide >=330)\nDensity (Khít/Can doi/Thoang) + bu (+0..+80dp)\nheightIn(min, 48% screenH) + verticalScroll du phong"]
    EXP --> WIN["6. WindowManager Zero-Clip\nWidth tuong minh co headroom vuot ngang\n+ Compose animate padding(top) xoa giat params.y"]
```

- **Quy tắc hiển thị trên 4 bậc `IslandPillSizeClass` (áp dụng cho MỌI Compact/Transient Pill):**
  - **`MICRO` (`wingDp = 22–34 dp`):** Trái = 1 badge `20 dp` (vòng tiến độ bọc quanh icon cho Sạc/Tải/BT; `Videocam` khi quay Cam+Mic); Phải = tối đa 4 ký tự tabular (`"85%"`, `"5p"`, `"16:01"`) hoặc sóng 3 cột `16 dp`. *(Riêng Cuộc gọi đến & OTP tự đặt sàn tối thiểu `STANDARD` khi bung cảnh báo để không bao giờ chặt cụt nút Nghe hay 6 số OTP.)*
  - **`COMPACT` (`wingDp = 35–56 dp`):** Trái = Badge + ký hiệu ngắn (`"VOOC"`, cụm `[📷|🎙]`, mũi tên rẽ); Phải = Giá trị tabular đầy đủ hoặc OTP dạng viên thuốc gọn chỉ hiện mã số chạm-để-chép.
  - **`STANDARD` (`wingDp = 57–84 dp`):** Trái = Icon + Tên người gửi / Biển số VN (`maxLines=1, Ellipsis`); Phải = Vòng `%`, Sóng + Thời gian, hoặc 2 nút Nghe/Từ chối (`38–42 dp` chạm, cách nhau `>= 12 dp`).
  - **`WIDE` (`wingDp >= 85 dp`):** Trích đoạn tin nhắn, tên tai nghe, thanh thông tin Idle đầy đủ.
- **Quy tắc 3 Breakpoint Ngang cho 11 Expanded Panel:**
  - `ExpandedQuickPanel` Header đặt `weight(1f)` cho cụm tab trái; ở `< 330 dp` tự thu nhãn tab phụ hoặc ưu tiên hiển thị chip Pin `%`, **chấm dứt lỗi `378 > 334 dp` đẩy `% pin` khỏi mép phải**.
  - `ExpandedMediaContent` ở `< 314 dp` thu Shuffle & Close vào nút `⋯`, giữ 4 nút cốt lõi không bao giờ cắt mép.
  - `ExpandedNotificationContent` đổi Quick Reply presets thành **`LazyRow` cuộn ngang** (không bao giờ tràn EN/DE).
  - `ExpandedChargingContent` ở `< 280 dp` gộp 3 cột thành **2 cột gọn** (`%+W` và `V+°C`).
  - Toàn bộ 6 Dialog đổi từ `height(550–600dp)` cứng sang `fillMaxHeight(0.82f)` + `OnboardingDialog` bọc `verticalScroll`.
- **Xóa sạch vùng chết & lỗi hiệu chỉnh:**
  - Thay thanh kéo Chiều cao Mở rộng `76–320 dp` (vùng chết 60%) bằng **3 chip Mật độ (`Khít` · `Cân đối` · `Thoáng`) + thanh bù `+0..+80 dp`** luôn phản hồi tức thì từ mức 0.
  - Thêm chế độ **Xem trước Màn khóa trực tiếp (`previewProfileOverride = LOCK`)** khi đang chỉnh tab con *Màn hình khóa* trong `AppearanceTab`.
  - Đấu nối thật `springDamping` (`0.72..1.00`) & `springStiffness` cho cả Compact lẫn Expanded (tùy chọn *Fluid Silk* vs *Elastic Spring*).

### 5.2. Chuẩn Mực UI/UX Pro Max & Thống Nhất *Nocturne Chalk × ToQGer*
- **A11y & Vùng chạm:** Triển khai `LocalReducedMotion` đọc `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` (tắt toàn bộ vòng lặp động & Marquee); mở rộng vùng chạm vô hình `>= 44–48 dp` cho mọi nút nhỏ; đổi `ChalkSwitch`/`SettingSwitchRow` sang `.toggleable`; gắn `progressBarRangeInfo` + `setProgress` cho `ChalkRailwaySlider`/`SlimDraggableBar`; gán đầy đủ `semantics/Role` & `contentDescription` bản địa hóa trên đủ 9 tệp Overlay.
- **WCAG 2.1 AA 100% Dark & Light:** Tách `AppColorPack.RAINBOW_CHALK` (#1 mặc định) và khôi phục `AppColorPack.CATPPUCCIN` (#2 Mocha/Latte thật); làm tối sắc độ Light Mode trên cả 7 gói đạt `>= 4.5:1` cho cả `textSecondary` và 9 vùng `Z1–Z9` trên thẻ lẫn badge; đổi `onError` & nút Từ chối cuộc gọi Dark Mode sang `#111318` (`2.09:1 → 8.53:1`).
- **Đồng bộ 100% *Nocturne Chalk × ToQGer* & Hiệu năng 120Hz:** Áp dụng đồng bộ `ChalkStationBoardBadge`, `ChalkRailDivider`, `chalkDashedBorder` và `Patrick Hand >= 16 sp` (line-height `>= 1.28×`) cho cả 11 Expanded Panel + `SplitBubble` + 9 Dialog; khóa mặc định `Be Vietnam Pro`; xóa kính mờ ở `QuickAppsDockPage`, `HomeTab`, `SystemTab`; sửa màu 4 Nhà Ga ở `TactileTopHeader` & đảo thứ tự `.padding(top = 20.dp).height(2.dp)` ở đường ray `TactileBottomDock`; đưa `SweepGradient`, `AmbientPanelBackdrop`, `ScallopedChargingRing`, `MetaballBridgeSpacer`, `ChalkRailwaySlider` vào `drawWithCache` + thay 3 `Modifier.offset(dp)` bằng lambda `Modifier.offset { IntOffset(...) }` + nâng `chalkDashedBorder` / `tactilePressClickable` sang `Modifier.Node`.

---

## 6. Ma Trận 18 Năng Lực Dynamic Island Hoàn Chỉnh Trên `CPH2781_16.0.5.1601`

| Nhóm | Tính năng & Mốc phát hành | Cơ chế kỹ thuật trên `CPH2781_16.0.5.1601` (Không Root) |
| :--- | :--- | :--- |
| **Nhóm 1**<br>*(Cảm biến & Phần cứng — `v5.5.0`)* | 1. **Gộp Camera + Micro quay video + Privacy Inspector**<br>2. **Pill Đèn pin đang bật (iOS 18)**<br>3. **Pill Quay màn hình (chấm đỏ + nút Dừng)**<br>4. **Pill Điểm phát Wi-Fi (Hotspot)**<br>5. **Pin yếu (`20%/10%/5%`), Pin đầy & Quá nhiệt (`>43°C`)** | `DualPrivacyLeftCluster` + `Videocam` + `ExpandedPrivacyInspectorContent`; P2 `FlashlightIslandItem` từ `TorchCallback` (chạm tắt 1 chạm trên HAL 1 nấc); P2 `ScreenRecordingIslandItem` từ `com.oplus.screenrecorder` + `PendingIntent` Dừng; P2 `HotspotIslandItem` từ `WIFI_AP_STATE_CHANGED`; P1 `BatteryHealthAlertItem` từ `ACTION_BATTERY_LOW` & nhiệt độ sạc. |
| **Nhóm 2**<br>*(Hệ thống & Âm thanh — `v5.6.0`)* | 6. **HUD Âm lượng phím cứng (opt-in `1.4s`)**<br>7. **Pill DND / Chế độ Máy bay / VPN**<br>8. **Chuyển Loa ngoài / Tai nghe trên Expanded Call**<br>9. **Bluetooth Đa thiết bị + Pin L / R / Hộp sạc**<br>10. **Ghi âm & Đồng hồ hệ thống nhảy giây thật + Pause/Stop + Sóng âm** | `VOLUME_CHANGED_ACTION` → đường ray phấn gọn; `ACTION_INTERRUPTION_FILTER_CHANGED`, `ACTION_AIRPLANE_MODE_CHANGED`, `TRANSPORT_VPN`; Audio Output Switcher trên `ExpandedCallContent`; `BluetoothDevice.getMetadata(METADATA_UNTETHERED_*)`; ticker `elapsedRealtime` + `Notification.Action` cho `isInternal == false`. |
| **Nhóm 3**<br>*(Đa nhiệm & Android 16 — `v5.6 → v6.0`)* | 11. **Cầu nối Android 16 `Notification.ProgressStyle`**<br>12. **Đoàn Tàu Đa Toa (`3–5` hoạt động song song)**<br>13. **Khay nhắc lại thông báo gần đây (*Mini Station Log*)**<br>14. **Quick Share / O+ Connect tiến trình gửi file**<br>15. **Nâng cấp Google Maps (Vòng xoay, `DE`, ETA thật, nút Thoát)** | Nâng `compileSdk/targetSdk = 36`, ánh xạ `ProgressStyle` `segments/points` thành Đường ray Cầu vồng ToQGer nhiều ga; chấm toa tàu `● ○ ○` xoay vòng `orderedPersistent`; bộ nhớ 3–5 thông báo còn sống trong Quick Panel; nhận diện `gms` Quick Share/O+ Connect; bóc tách ETA & `Notification.Action` Maps. |
| **Nhóm 4**<br>*(Cá nhân hóa & Năng suất — `v6.0.0`)* | 16. **Tuyến Tàu Ngữ Cảnh (*Line Modes*: Study / Commute / Night)**<br>17. **Kệ thả nhanh Ảnh chụp MH / Clipboard (*Dynamic Shelf*, opt-in)**<br>18. **Music Studio v2 (Enhanced LRC `<mm:ss.xx>`, `[offset:]`, `Đen x JustaTee`, CJK) + Xúc giác phân tầng (Haptics)** | Chuyển nhanh preset tính năng/độ sáng viền trong 1 chạm hoặc qua ColorOS Routines; `ContentObserver` màn hình sáng (tuyệt đối bỏ qua `EXTRA_IS_SENSITIVE`/OTP); nâng cấp `LyricsProvider`; `HapticFeedbackConstants` phân tầng (`CONFIRM`, `REJECT`, `SEGMENT_TICK`). |

---

## 7. Kế Hoạch Triển Khai Chi Tiết 4 Đợt Phát Hành (`v5.4.0 → v6.0.0`)

```mermaid
flowchart LR
    V54["v5.4.0 — Stabilization & Hygiene\n(Va A1-A14, cat NFC/Xanh SM,\nban giao Acc->BankSafe, WCAG AA,\ngom 7 Color Packs, don no ma)"]
    V55["v5.5.0 — Fluid Rail & Sensor Parity\n(Dong co co gian 2 truc, Cam+Mic gop,\nDen pin/Quay MH/Hotspot/Pin yeu,\n11/11 Panel Chalk, A11y & Snapshot Tests)"]
    V56["v5.6.0 — System Polish & Digital Twin\n(HUD Am luong, DND/VPN/BT L-R-Case,\nCall Speaker, Da toa 3-5, Station Log,\nVan phong EN/VI/DE, Web Digital Twin)"]
    V60["v6.0.0 — Android 16 Native & Modular\n(targetSdk 36 + ProgressStyle ToQGer,\nTach 5 Coordinator DI, Line Modes,\nDynamic Shelf, Music Studio v2)"]
    V54 --> V55 --> V56 --> V60
```

### Đợt 1 — `v5.4.0` (*Stabilization, Core Fixes & Repo Hygiene*)
- [ ] **P0 Bugs:** Vá **A1** (Alarm WakeLock + AudioFocus + `MY_PACKAGE_REPLACED` + `LOCKED_BOOT_COMPLETED`), **A2** (bảo toàn `RRULE` + DST + chống bấm đúp Migrate), **A3** (xóa OTP khi khóa máy + che trong `VnAndOtpOverlay`), **A4** (công suất sạc µA + dấu dòng điện + Oplus VOOC chuẩn), **A5** (đảo thứ tự BAL mở app trước `collapse`).
- [ ] **Deprecations & Host Handoff:** Xóa NFC Tap-to-Pay Tầng 2–4 + polling `1.4s` + quyền `NFC` & `PACKAGE_USAGE_STATS` (chỉ giữ biên lai thanh toán có số tiền thật); xóa Xanh SM (`com.gsm.customer`, `com.xanhsm.customer`); vá luồng bàn giao `IslandAccessibilityService.teardownSafely()` → `IslandKeepAliveService` (yêu cầu cấp sẵn `SYSTEM_ALERT_WINDOW`, không nuốt lỗi FGS).
- [ ] **P1 Bugs & Security:** Vá **A6–A14** (External Timer nhảy giây, `LyricsProvider` `track_offsets.json` sang `filesDir` + atomic + fuzzy artist check, Media 11.57 ngày + `Palette` race, Priority/Snooze/Deferred/VN Live kết thúc tự gỡ, OTP không dấu + chạy trước burst `1800ms`, OLED `screen_brightness_float` + Volume IO debounce, `InternalTimerEngine` `elapsedRealtime` + Doze, `NativeAlarmParser` + Bluetooth `300ms` verify + `DE` Call/Maps, JSON Import đủ 5 khóa, xóa leak `systemActionHandler`, `HttpClientLite` max `1 MB` + HTTPS + GPS `%.2f`, `BankingAutomationReceiver` `EXTRA_IS_SENSITIVE` + `128-bit` + `goAsync()`, `SafeSettingsManager` trả `disable_front_finger_sound = 0`, sửa `install_to_oppo.ps1` PATH & thu hẹp quyền CI).
- [ ] **Design Hygiene & WCAG AA:** Xóa `material-icons-extended` & `LiquidGlass.kt`; tách `AppColorPack.RAINBOW_CHALK` (#1) khỏi `CATPPUCCIN` (#2 thật); sửa WCAG AA toàn bộ 7 gói Light & Dark (`2.09:1 → 8.53:1`); sửa màu 4 Nhà Ga ở `TactileTopHeader` & đường ray `0 dp` ở `TactileBottomDock`; đổi mặc định font về `Be Vietnam Pro`.
- **Cổng nghiệm thu (`v5.4.0` Gate):** `.\gradlew.bat testDebugUnitTest --rerun` (`95+` tests PASS, xóa test tự chứng minh), `lintDebug` (`0` Error, `0` `ObsoleteSdkInt`), `validate_chalk_icons.mjs` PASS, APK Release `< 5.0 MB`, kiểm thử thực địa trên `CPH2781_16.0.5.1601` (Báo thức Doze, sửa lịch lặp Google, tắt Trợ năng không chết pill, khóa máy không lộ OTP).

### Đợt 2 — `v5.5.0` (*Fluid Rail Responsive Engine, Cam+Mic & UI/UX Pro Max*)
- [ ] **Fluid Rail Engine:** Triển khai `IslandPillSizeClass` (`MICRO/COMPACT/STANDARD/WIDE`) cho 100% loại pill, `activeCameraGapDp` chỉ trừ khi giao cắt cutout, `BoxWithConstraints` 3 breakpoint cho 11 Expanded Panel (`LazyRow` Quick Reply, Quick Panel Header `weight(1f)` hết tràn `334 dp`, Media Deck `< 314 dp` thu gọn thông minh), đổi Height sang 3 mức Mật độ (`Khít/Cân đối/Thoáng`) + đệm `+0..+80 dp`, sửa Zero-Clip WindowHost & animate `padding(top)`, thêm **Live Lockscreen Calibration Preview** & nối thật **Spring Physics**.
- [ ] **Nhóm tính năng 1:** Gộp **Camera + Micro quay video** (`DualPrivacyLeftCluster` + `Videocam` + xóa chấm nổi `TopEnd` + `ExpandedPrivacyInspectorContent`), **Pill Đèn pin đang bật**, **Pill Quay màn hình (nút Dừng)**, **Pill Điểm phát Wi-Fi**, **Cảnh báo Pin yếu `20%/10%` & Quá nhiệt `>43°C`**.
- [ ] **Thống nhất Chalk & UI/UX Pro Max:** Phủ 100% *Nocturne Chalk × ToQGer* lên đủ `11/11` Expanded Panel + `SplitBubble` + 9 Dialog (xóa kính mờ `QuickAppsDockPage`, xóa `9.5 sp` `Patrick Hand`); triển khai `LocalReducedMotion` (`ANIMATOR_DURATION_SCALE`), vùng chạm `>= 44–48 dp`, `ChalkSwitch.toggleable`, TalkBack semantics đủ 9 tệp Overlay; tối ưu `drawWithCache` + lambda `Modifier.offset` + `Modifier.Node` (xóa sạch 3 cảnh báo Lint `UseOfNonLambdaOffsetOverload` & cấp phát `SweepGradient` 50fps).
- **Cổng nghiệm thu (`v5.5.0` Gate):** Bổ sung bộ **Snapshot UI Tests (Paparazzi / Roborazzi)** quét `{320, 360, 412 dp} × {1.0×, 1.5×} × {EN, VI, DE}` = `0` lỗi cắt chữ/chồng nút; kiểm thử quay video thật & chỉnh kích thước mọi cỡ trên `CPH2781`.

### Đợt 3 — `v5.6.0` (*Complete Dynamic Island Utilities, Clean Copy & Web Digital Twin*)
- [ ] **Nhóm tính năng 2 & 3A:** **HUD Âm lượng phím cứng** (opt-in), **Pill DND / Máy bay / VPN**, **Chuyển Loa ngoài/Tai nghe** trên Expanded Call, **Bluetooth Đa thiết bị + Pin L/R/Case**, **Sóng âm & nút Pause/Stop** cho Ghi âm/Đồng hồ gốc, **Đoàn Tàu Đa Toa (`3–5` hoạt động)**, **Mini Station Log** (nhắc lại 3–5 thông báo gần đây), **Quick Share / O+ Connect**, và **Google Maps đầy đủ** (vòng xoay, `DE`, ETA thật, nút Thoát).
- [ ] **Cải tổ Văn phong & Đa ngôn ngữ:** Viết lại toàn bộ `EnStrings` / `ViStrings` / `DeStrings` (`<= 90` ký tự, dời biệt ngữ vào ngăn *Diagnostics*, bỏ chuỗi cá nhân hóa cứng, thêm `res/values-de/strings.xml`, nối 18 khóa bỏ hoang).
- [ ] **Web App Digital Twin (`docs/`):** Sinh tự động `design-system/tokens.json` & `layout-policy.json` cho cả Kotlin và JS; thêm thanh chuyển **`Ideal Android 16 HAL ↔ CPH2781_16.0.5.1601 Thực tế`**; bổ sung đủ Idle Border Studio, Notif Duration, thông số sạc thực, tính năng v5.5–v5.6; sửa lệnh ADB sang `io.personal.dynamicisland`; loại bỏ hoàn toàn Google Fonts CDN ở `chalk-preview.html`; thêm bước kiểm tra tự động trong CI.
- **Cổng nghiệm thu (`v5.6.0` Gate):** `0` chuỗi cắt cụt ở `DE` trên `360 dp`, Web App chạy 100% offline không lỗi console & đối chiếu chính xác hai hồ sơ thiết bị.

### Đợt 4 — `v6.0.0` (*Android 16 Native Engine & Modular Architecture*)
- [ ] **Android 16 API 36 (`compileSdk = 36 / targetSdk = 36`):** Xây dựng **Cầu nối `Notification.ProgressStyle`** tự động chuyển mọi Live Updates (chặng/mốc) thành **Đường Ray Cầu Vồng ToQGer nhiều nhà ga** trên `CPH2781_16.0.5.1601`.
- [ ] **Tái cấu trúc Kiến trúc Sạch:** Phân tách hoàn toàn `IslandStateCoordinator.kt` và `IslandNotificationService.kt` thành 5 Coordinator mô-đun có Constructor DI trong `AppContainer` + `100%` `collectAsStateWithLifecycle()` + test coroutine tích hợp thật cho từng Coordinator.
- [ ] **Nhóm tính năng 4:** Ra mắt **Tuyến Tàu Ngữ Cảnh (*Line Modes*: Study / Commute / Night / Banking Bypass)**, tùy chọn **Dynamic Clipboard/Screenshot Shelf** (tôn trọng `EXTRA_IS_SENSITIVE`), **Music Studio v2** (Karaoke Enhanced LRC `<mm:ss.xx>`, `[offset:]`, `Đen x JustaTee`, CJK) và **Xúc giác phân tầng (Haptic Choreography)**.
- **Cổng nghiệm thu (`v6.0.0` Gate):** Không còn tệp Kotlin nào vượt `1,000` LOC, `100%` test & Lint sạch, hợp nhất tài liệu cũ (`PROJECT_MASTER_SUMMARY.md`, `PROJECT_HISTORY.md`, `docs/DESIGN.md`) gọn về bộ tài liệu sống thống nhất.
