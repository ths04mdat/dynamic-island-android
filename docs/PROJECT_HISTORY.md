# Báo Cáo Tổng Hợp Dự Án: Dynamic Island cho OPPO A6 Pro 5G

> **Từ bước Lập kế hoạch (`DESIGN.md`) đến Phiên bản phát hành GitHub `v4.4.4` (`versionCode = 44`)**  
> **Nền tảng**: Native Android (Kotlin + Jetpack Compose + Material 3) • **Thiết bị mục tiêu**: OPPO A6 Pro 5G (`CPH2781`, Android 15 / ColorOS 15) • **Cập nhật**: `2026-12-09`

---

## 1. Tổng Quan Dự Án & Thông Số Kỹ Thuật Thực Tế

Dự án **Dynamic Island** được xây dựng riêng cho mục đích sử dụng cá nhân trên **OPPO A6 Pro 5G**, tận dụng tối đa màn hình AMOLED 120Hz, cụm camera nốt ruồi đặt chính giữa, sạc nhanh 80W SuperVOOC và các cơ chế đặc thù của **ColorOS 15** — đồng thời tuân thủ nguyên tắc **an toàn hệ thống (3-Layer Safe Restore)**, **vượt kiểm duyệt bảo mật hợp lệ (Signed R8 Release APK)** và **siêu tiết kiệm pin nền**.

### 1.1. Hồ sơ Phần cứng & Hệ điều hành đã xác minh trên thiết bị thật (ADB)

| Thông số | Giá trị đo thực tế trên máy (`<DEVICE_SERIAL>`) |
| :--- | :--- |
| **Model / Mã máy** | OPPO A6 Pro 5G (`CPH2781`) |
| **Hệ điều hành** | Android 15 (API 35) / ColorOS 15 |
| **Màn hình** | AMOLED 6.57", độ phân giải `1080 × 2372 px`, `480 dpi` (`density = 3.0`, rộng `360 dp`), tần số quét **120Hz** |
| **Tọa độ Camera đục lỗ (`DisplayCutout`)** | `Rect(503, 0 - 577, 120)` (chính giữa ngang, cao `40 dp`) |
| **Chế độ Cửa sổ nổi gốc ColorOS** | Oplus Flexible / Zoom Window (`android.activity.windowingMode = 100`, `mScenario = 1`; bỏ qua chuẩn AOSP `5`) |
| **Định danh gói ứng dụng** | `applicationId = "io.personal.dynamicisland"` • `namespace = "com.oppo.dynamicisland"` |

### 1.2. Quy mô Mã nguồn hiện tại (`v4.4.4`)

| Chỉ số | Giá trị |
| :--- | :--- |
| **Phiên bản phát hành GitHub** | `v4.4.4` (`versionCode = 44` — `ths04mdat/dynamic-island-android`, MIT License) |
| **SDK** | `minSdk = 31` (Android 12) • `compileSdk = 35` • `targetSdk = 35` (Android 15) |
| **Tổng số tệp mã nguồn Kotlin** | **49 tệp `.kt` chính** + **4 tệp JUnit Unit Tests** |
| **Tổng số dòng mã Kotlin (LOC)** | **22.116 dòng chính** + **317 dòng kiểm thử tự động** |
| **Script vận hành PowerShell** | **4 tệp** chuẩn đường dẫn tương đối (`install_to_oppo.ps1`, `rollback_to_v3.3.0.ps1`, `grant_adb_optional.ps1`, `restore_oppo_defaults.ps1`) |
| **Kích thước APK phát hành (R8 + Resource Shrink + Signed)** | **4.90 MB** (`5,142,447 bytes`, `0` lỗi & `0` cảnh báo Kotlin/Lint) • Bản lưu trữ cục bộ tại `releases/` |
| **Ngôn ngữ & Phông chữ mặc định** | **English (`en-US`) ↔ Tiếng Việt (`VI`) ↔ Deutsch (`DE`)** • **IBM Plex Sans Variable Font** (chuẩn dấu Việt & Đức + `tnum` thẳng hàng; tùy chọn đổi về System Roboto) |
| **Chủ đề & Hệ 9 vùng màu** | **6 Bộ màu Curated (`Catppuccin Mocha/Latte` [mặc định], `Pastel Ocean`, `Rosé Pine`, `Nord Arctic`, `Matcha Sage`, `Graphite Pro`)** qua **9 vùng màu ngữ nghĩa (`Z1–Z9`)** + Dark/Light/System; Island thu gọn giữ đen AMOLED `#000000` & Panel Nhạc luôn lấy màu động theo ảnh bìa album |

---

## 2. Kiến Trúc Hệ Thống Hiện Tại (`v4.0.0` — Banking-Safe Dual-Mode)

Trải qua 11 giai đoạn phát triển từ bản đặc tả [DESIGN.md](DESIGN.md) đến cột mốc lớn `v4.0.0`, hệ thống hiện vận hành theo kiến trúc **Dual-Mode Event-Driven** tối ưu riêng cho **ColorOS 15** — mặc định chạy **Banking-Safe (`TYPE_APPLICATION_OVERLAY` + `WindowContext`)** không cần Accessibility để tương thích VietinBank, Techcombank, Vietcombank và Green SM, đồng thời vẫn cho phép chuyển sang **Full Lockscreen (`Accessibility`)** bất kỳ lúc nào:

```mermaid
flowchart TD
    subgraph Providers["1. Nguồn Sự Kiện & Dữ Liệu"]
        N_SVC["IslandNotificationService\n(Multi-Session Media + Play Queue +\nArt Fallback + Smart Notif/RemoteInput +\nCallStyle/Meet + Wallet + Maps + App Lock)"]
        S_RCV["SystemEventReceiver\n(SuperVOOC 80W + Audio-Only BT Profiles\nA2DP/HFP/LE_Audio + % Pin + Ringer + Unlock)"]
        LYR["LyricsProvider\n(LRCLIB 3 tầng + LRC Parser + LruCache)"]
        CAL["CalendarAgendaProvider\n(Google Calendar Hôm nay & Nguyên tuần)"]
        TIMER["InternalTimerEngine & Tools\n(Timer 1s • TrafficStats • Vol/Bright/Calc)"]
    end

    subgraph Core["2. Lõi Điều Phối, Lưu Trữ & Đa Ngôn Ngữ"]
        COORD["IslandStateCoordinator\n(P0→P4 • Deferred Notif Queue • Auto-Collapse 10s\nLooping Carousel • Banking Pause • Split Dual)"]
        PREFS["PreferencesRepository\n(DataStore + Home/Lock 6-Type Profiles)"]
        SAFE["SafeSettingsManager\n(Snapshot + 3-Layer Safe Restore)"]
        STORE["NotificationActionStore\n(PendingIntent BAL + ColorOS Mode 100)"]
        I18N["AppStrings (EN ↔ VI Live Interface)"]
    end

    subgraph Services["3. Lớp Dịch Vụ Dual-Mode & Bảo Vệ Tiến Trình"]
        HOST["OverlayWindowHost\n(Dùng chung WindowContext/Accessibility +\nTrue WindowManager.removeView() +\nDisplayListener + Ghost Mode FLAG_SECURE)"]
        KEEP["IslandKeepAliveService\n(Host mặc định Banking-Safe +\nFGS specialUse chống RAM Cleaner)"]
        ACC["IslandAccessibilityService\n(Tùy chọn Full Lockscreen + disableSelf())"]
        TILE["IslandQuickTileService\n(Ô Quick Settings ColorOS Tạm ẩn 1 chạm)"]
        LIFE["OverlayLifecycleOwner\n(Ngủ sâu Recomposer khi tắt màn hình)"]
    end

    subgraph UI["4. Giao Diện Lớp Phủ 120Hz & Ứng Dụng 4 Tab"]
        OVERLAY["DynamicIslandOverlay + ExpandedQuickPanel\n+ OverlayComponents\n(Fluid Silk • Media Deluxe Lyrics/Queue/Vinyl\nSoft Spotify/YTM Controls • Day/Week Calendar)"]
        APP["MainActivity (excludeFromRecents)\nHome • Features • Style (Home/Lock/Motion) • System\n+ AppRules / QuickApps / FloatingApps Pickers"]
    end

    Providers --> COORD
    PREFS --> COORD
    SAFE --> COORD
    STORE --> N_SVC
    STORE --> HOST
    COORD --> HOST
    KEEP --> HOST
    ACC --> HOST
    TILE --> COORD
    LIFE --> HOST
    HOST --> OVERLAY
    I18N --> OVERLAY
    I18N --> APP
    APP --> PREFS
    APP --> COORD
    APP --> SAFE
```

### Hệ thống 5 bậc ưu tiên (`PriorityTier`)
1. **`P0_CALL` (Khẩn cấp)**: Cuộc gọi đến / đang đàm thoại (Phone, Zalo Call, Messenger Call) — luôn cắt ngang kể cả khi đang xoay ngang chơi game.
2. **`P1_TRANSIENT` (Tức thời)**: Thông báo tin nhắn mới, sạc nhanh SuperVOOC, kết nối tai nghe Bluetooth Audio, đổi chế độ Chuông/Rung/Im lặng, hiệu ứng mở khóa vân tay (`1.35s – 6.5s`).
3. **`P2_LIVE_ACTIVITY` (Hoạt động trực tiếp)**: Bộ đếm ngược / Bấm giờ nội bộ, đồng hồ/ghi âm hệ thống, chỉ đường Google Maps, tiến trình tải file.
4. **`P3_MEDIA` (Đa phương tiện)**: Spotify, YouTube Music, Zing MP3, TikTok, SoundCloud... tự tách sang bong bóng phụ **Split Island** nếu chạy song song với `P2`.
5. **`P4_IDLE` (Nghỉ & Tiện ích)**: Viên thuốc rảnh quanh camera (hỗ trợ tốc độ mạng + `% pin` kèm dịch điểm ảnh chống burn-in AMOLED), chạm để mở **Quick Actions / Quick Apps**.

---

## 3. Bảng Tổng Hợp Lịch Sử Phiên Bản (Release Matrix)

| Phiên bản | `versionCode` | Thời điểm | Kích thước APK | Trọng tâm phát triển |
| :--- | :---: | :---: | :---: | :--- |
| **Plan (`DESIGN.md`)** | — | 2026-12-07 | — | Phỏng vấn yêu cầu (`/grill-me`), chốt đặc tả kỹ thuật, kiến trúc 6 module, cơ chế Safe Restore 3 lớp. |
| **Phase 1 (`0.1.0`)** | 1–2 | 2026-12-07 | `60.91 MB` (Debug) → **`3.53 MB`** (Release) | Dựng toàn bộ khung dự án, cài đặt Android SDK 35 + Gradle + Keystore; xử lý vượt Play Protect (đổi `applicationId`, R8 Shrink, bỏ quyền thừa); cài ADB thành công lần đầu lên `CPH2781`. |
| **Phase 2 (`0.2.0-phase2`)** | 3 | 2026-12-07 | `3.87 MB` | Thông báo thông minh + Trả lời nhanh (`RemoteInput`) + Cuộc gọi `P0_CALL` + Danh sách đen ứng dụng + Safe Restore + Tinh chỉnh Vật lý Lò xo & kích thước 3 trạng thái. |
| **`0.2.1-phase2-fix`** | 4 | 2026-12-07 | `3.89 MB` | Thiết kế `CutoutSafeSplitRow` chừa lỗ camera cho mọi thanh 1 hàng, sửa lỗi nhấn giữ không mở app (BAL Android 15), tắt âm thanh mở khóa vân tay ColorOS (`disable_front_finger_sound = 1`), gỡ giới hạn co nhỏ. |
| **Phase 3 (`0.3.0-phase3`)** | 5 | 2026-12-08 | `3.95 MB` | Tái cấu trúc app thành **4 Tab tối giản**; triển khai **Live Activities** (Timer nội bộ, Maps, Downloads) và **Split Island (Metaball)** đa nhiệm 2 hoạt động. |
| **`0.3.1-phase3-polish`** | 6 | 2026-12-08 | `3.95 MB` | Sửa triệt để lỗi nhấp nháy bộ đếm giờ giống đèn LED (`AnimatedContent` key + chu kỳ 1s); bổ sung tùy chỉnh vị trí (Trái/Phải), kích thước và khoảng cách bong bóng Split Island. |
| **Phase 4 (`v1.0.0`)** | 10 | 2026-12-08 | `3.97 MB` | Hoàn thiện trọn bộ **6/6 nhóm tính năng**: **Quick Actions** (Đèn pin, Chụp màn hình, Khóa màn, Timer nhanh, Tốc độ mạng 5G/Wi-Fi, thanh trượt Âm lượng & Độ sáng), Anti-burn-in AMOLED. |
| **`v1.0.1`** | 11 | 2026-12-08 | `3.97 MB` | Viết lại bộ đa phiên `MediaController` trong `IslandNotificationService` — sửa lỗi Spotify không bắt nhạc tức thì do phiên Cast từ xa (`com.google.android.gms`) chiếm vị trí đầu. |
| **`v1.1.0`** | 12 | 2026-12-08 | `4.02 MB` | Bo góc riêng cho Expanded Panel; hiệu chỉnh vị trí/kích thước **độc lập Màn chính & Màn khóa**; bỏ lỗi ẩn/nảy khi bật màn hình; hiệu ứng **Mở khóa vân tay**; trang **Quick Apps** (vuốt phải, tối đa 8 app). |
| **`v1.1.1`** | 13 | 2026-12-08 | `4.02 MB` | Vuốt từ Media Panel về Idle / mở nhanh Quick Actions khi đang phát nhạc; thêm **`% Pin`** cạnh tốc độ Wi-Fi/5G; gỡ tính năng khóa xoay màn hình dư thừa. |
| **`v1.2.0`** | 14 | 2026-12-08 | `4.00 MB` | Hợp nhất bộ bắt cử chỉ khóa trục (`detectDragGestures`), chống thu gọn nhầm khi vuốt qua 3 trang (**Nhạc • Tiện ích • App**); giữ Media bằng cơ chế snooze; đổi toàn app sang chủ đề **Pastel Blue (`#8FD3FE`)**. |
| **`v1.2.1`** | 15 | 2026-12-08 | `4.02 MB` | Thêm `IslandKeepAliveService` + `excludeFromRecents` chống mất Island khi dọn RAM ColorOS; tích hợp `DisplayManager.DisplayListener` + `FLAG_NOT_TOUCHABLE` tự ẩn & xuyên cảm ứng khi chơi game ngang (Liên Quân). |
| **`v2.0.0`** | 20 | 2026-12-08 | `4.02 MB` | **Đại tu Tiết kiệm Pin & Khoảng thở UI**: loại bỏ 7 nguồn hao pin nền (sóng nhạc 120fps, `FLAG_WATCH_OUTSIDE_TOUCH` 24/7, `ACTION_BATTERY_CHANGED` 24/7, ngủ Recomposer khi tắt màn...), thêm 3 chế độ Pin (`ECO / BALANCED / SMOOTH`), nới padding toàn hệ thống. |
| **`v2.0.1`** | 21 | 2026-12-08 | `4.05 MB` | Thiết kế lại **Expanded Media Panel** với nền **Ambient Album Glow** (GPU gradient tĩnh từ `Palette` bìa nhạc, `0%` hao pin thêm), nút kính mờ, thanh tua mảnh và thanh âm lượng trực tiếp. |
| **`v2.0.2`** | 22 | 2026-12-08 | `4.05 MB` | Đổi nút Ghim thành nút **Quick Panel chính** (`Widgets`), nút bánh răng mở Cài đặt Island; bỏ khung lyrics giữa để tiết kiệm pin; căn giữa cụm nút nhạc (`38/46/38dp`) và đặt thanh âm lượng căn giữa bên dưới. |
| **`v2.0.3`** | 23 | 2026-12-08 | `4.05 MB` | Sửa triệt để lỗi nhảy ngắt/nối liên tục thiết bị Bluetooth lạ (điện thoại, laptop) khi đang nghe nhạc: bỏ `ACTION_ACL_*`, chỉ lắng nghe **Audio Profile** (`A2DP/HFP/HearingAid/LE Audio`), chặn lớp `PHONE/COMPUTER` và đối chiếu `AudioManager`. |
| **`v2.1.0`** | 24 | 2026-12-09 | `4.06 MB` | **Cửa sổ nổi ColorOS (Floating Window)**: mở thông báo tin nhắn (**Messages, Messenger, Instagram, TikTok** mặc định + hộp thoại tùy chọn app) bằng chế độ **Oplus Zoom Window (`windowingMode = 100`)**, chạm trực tiếp nội dung thông báo đã bung để mở. |
| **`v3.0.0`** | 30 | 2026-12-09 | `4.23 MB` | **Đại tu Major v3.0.0**: Mặc định **EN (en-US)** + đổi **EN/VI tức thì** (chuyển `IslandStrings` sang `interface` tránh vượt giới hạn 255 thanh ghi DEX); sửa màu Media Pastel, sửa Google Meet/Call, **Shuffle & Loop**, chip **Earbuds**, **3 trang Expanded (Controls • Apps • Google Calendar)**, Frosted Ambient Glass, chỉnh vị trí X/Y riêng từng chế độ, lọc im lặng & App Lock, vuốt 1 trạng thái sang bong bóng, Google Wallet NFC, chấm đèn Camera/Mic, độ sáng đèn pin, sửa lỗi tắt xoay màn (`am start`). |
| **`v3.1.0`** | 31 | 2026-12-09 | `4.23 MB` | **Tinh chỉnh Cử chỉ, Ghost Mode & Control Center**: Sửa hướng vuốt tự nhiên (`Phải → Trái` chuyển `Controls → Apps → Calendar`); thêm công tắc **Ghost Mode** (`FLAG_SECURE` ẩn khỏi chụp/quay màn hình); **nhấn giữ Idle mở thẳng app Dynamic Island**; mở rộng Quick Controls với **Wi-Fi • Data • Hotspot • Bluetooth • Calculator** (thay Countdown); sửa triệt để lỗi panel nửa chiều cao & đơ hiệu ứng khi chạm vào Unlock/Download/Ringer. |
| **`v3.1.1`** | 32 | 2026-12-09 | `4.25 MB` | Thử nghiệm bật/tắt 4 nút kết nối qua tự động kéo Quick Settings (`AccessibilityService`); gặp hạn chế Android 15 khóa API toggle trực tiếp ở tiến trình app thường nên phải bật nhanh thanh Quick Settings. |
| **`v3.2.0`** | 33 | 2026-12-09 | `4.23 MB` | **Tinh gọn Quick Controls & Quyền riêng tư tối đa**: Thu hồi sạch 4 nút Wi-Fi / Data / Hotspot / Bluetooth cùng toàn bộ mã điều khiển Quick Settings (trả `canRetrieveWindowContent="false"`, `capabilities=0`); giữ lại hàng 4 tiện ích gọn đẹp (**Torch • Screenshot • Calculator • Lock**) + thanh sáng đèn pin, âm lượng và độ sáng với chiều cao cân đối (`248dp`). |
| **`v3.3.0`** | 34 | 2026-12-09 | `4.29 MB` | **Nâng cấp Trải nghiệm Nghe nhạc Deluxe & Đại tu Style/Hiệu ứng**: Live Synced Lyrics 1 dòng (LRCLIB + cache, tắt hoàn toàn khi đóng panel, tạm ngưng auto-collapse khi đang bật), **Open Queue** danh sách chờ tương tác trực tiếp Spotify/YT Music, nút nhạc mềm mại chuẩn Spotify/YT Music, **Marquee** chạy chữ tiêu đề, **bong bóng Split Media xoay đĩa vinyl**, bìa nhạc bo tròn hơn + **fallback icon ứng dụng** (Spotify local files...), **tự thu gọn Expanded Panel** (mặc định 10s, tùy chỉnh 0–60s), **hoãn thông báo** khi đang mở panel, **vuốt lặp vòng tròn** (`Media → Controls → Apps → Calendar → Panel 1`), thay hiệu ứng bounce bằng **Fluid Silk** mượt êm, **Lịch xem nguyên tuần (Thứ 2 – CN)**, bỏ chữ vàng *Fixed 100%* trên đèn pin 1 nấc ColorOS (hỗ trợ 4 nấc + Tắt trên HAL hỗ trợ), tách độc lập **Màn chính & Màn khóa cho cả 6 loại Island** (gồm mục **Trạng thái hệ thống** riêng cho Charge/Wallet/Unlock/BT/Ringer), gom nút Test vào từng heading mục Style và làm dịu **Pastel Mint (`#8BE5B5`)** toàn bộ tông xanh lá. *(Lưu trữ an toàn tại `releases/DynamicIsland-v3.3.0-release.apk`)* |
| **`v4.0.0`** | **40** | 2026-12-09 | `4.32 MB` | **Kiến trúc Major Dual-Mode Banking-Safe (Tương thích VietinBank, Techcombank, Vietcombank & Green SM)**: Tách `OverlayWindowHost` dùng chung hỗ trợ **Chế độ An toàn Ngân hàng** (`TYPE_APPLICATION_OVERLAY` qua Android 15 `WindowContext` trên `IslandKeepAliveService`, **KHÔNG cần bật AccessibilityService** — giữ trọn 100% Nghe nhạc Deluxe, Lyrics, Queue, Vinyl Spin, Cửa sổ nổi ColorOS, Lịch tuần, tự khởi chạy sau reboot qua `NotificationListenerService`); bổ sung **tháo cửa sổ triệt để (`WindowManager.removeView`)** khi Tạm ẩn/HIDDEN (không còn lớp phủ ngầm); thêm **ColorOS Quick Settings Tile (`IslandQuickTileService`)** tạm ẩn/bật 1 chạm; tự thích ứng hàng nút Controls (`Torch • 5m Timer • Calc • Tạm ẩn` khi không bật Trợ năng); bảng kiểm tra sẵn sàng Ngân hàng + nút **Tắt Trợ năng 1 chạm (`disableSelf`)**; giữ song song bản dự phòng `v3.3.0` + script rollback. |
| **`v4.1.0`** | **41** | 2026-12-09 | `4.44 MB` | **Music Studio, Hybrid Weather, Smart Allowlist & Dark/Light/System**: Số tuần **ISO 8601 (`W50`/`T50`)** ở panel Calendar; **Thời tiết lai (Hybrid)** (ưu tiên đọc thụ động thông báo Weather + Open-Meteo cache 45p, 0 GPS drain, hỗ trợ chọn Thành phố) đồng bộ cạnh `% pin` & tốc độ mạng ở Controls; nút **Độ sáng Auto** ngay tại icon thanh độ sáng; **2 icon nốt móc đơn (`♪`)** 2 bên dòng Lyrics (0% hao pin thêm); lọc thông báo dạng **Allowlist App quan trọng** (kèm danh sách mặc định 29 app + hộp thoại chọn app trong Settings + chống spam); **vuốt trái/phải xóa hẳn thông báo** khỏi cả Island lẫn thanh trạng thái khi Expanded; **đại tu Panel Nhạc** (bỏ nút Controls, thay bằng `% pin máy` + dời `% pin tai nghe` lên hàng trên mở rộng tối đa tên bài/nghệ sĩ, đồng bộ 100% màu album cho nút Cài đặt & thanh Âm lượng); **trọn bộ Music Studio** (Disk LRC Cache 100 bài offline, chỉnh lệch nhịp Lyrics `±0.5s`, Lyrics 2 dòng, Heart/Like, chuyển đa phiên `SPOTIFY ▾`, Sleep Timer `15/30/45p / Hết bài` kèm fade-out 5s, chỉnh cường độ Ambient Glow & tốc độ Marquee); và nút chuyển **Dark / Light / System** dạng 3 icon ngay cạnh `EN\|VI`. *(Lưu trữ tại `releases/DynamicIsland-v4.1.0-release.apk`)* |
| **`v4.2.0`** | **42** | 2026-12-09 | `4.78 MB` | **IBM Plex Sans + 9-Zone Catppuccin Design System & Study Deep Focus**: Đóng gói **IBM Plex Sans Variable Font** (`res/font/ibm_plex_sans_var.ttf`, chuẩn dấu tiếng Việt & Đức + OpenType `tnum` thẳng hàng chữ số, có nút chuyển về System Roboto); tái cấu trúc toàn bộ màu sắc ứng dụng & overlay (ngoại trừ Panel Nhạc) sang **Hệ thống 9 vùng màu ngữ nghĩa (`Z1–Z9`)** với **Catppuccin Mocha / Latte** làm bộ mặc định + tùy chọn **Pastel Ocean** cổ điển (nền Expanded glass Mocha Crust `#11111B` hòa viền camera `#000000`, tự động sinh Ambient Glow theo từng vùng); **Pomodoro Study Mode** (`25/5`, `50/10`, Tùy chỉnh) ghép đôi Split Island với đĩa Vinyl nhạc + **Focus Mute** chặn popup thông báo trên Island (giữ nguyên khay thông báo gốc & luôn cho `P0_CALL` qua, đếm số thông báo đã chặn + tự tắt khi nghỉ); **Calendar Tuần tới (`W50 ↔ W51`) & Đếm ngược tiết học kế tiếp (`<= 2h`)** kèm chấm báo nhẹ trên tab Lịch (`0%` polling nền); và **Quick Study Pin** ghi chú 1 dòng đồng bộ 2 chiều chỉnh sửa trực tiếp ngay trên Controls của Island lẫn Trang chủ App. *(Lưu trữ tại `releases/DynamicIsland-v4.2.0-release.apk`)* |
| **`v4.3.0`** | **43** | 2026-12-09 | `4.90 MB` | **Feature-Complete & Pre-GitHub Polish**: Mở rộng từ 2 lên **6 Bộ màu 9 vùng** (*Catppuccin [mặc định], Pastel Ocean, Rosé Pine, Nord Arctic, Matcha Sage, Graphite Pro*); bổ sung hoàn chỉnh **Ngôn ngữ thứ 3 Tiếng Đức (`DE`)** chuẩn DIN 5008 kèm tuần `KW 50` (`EN \| VI \| DE`); **Banking Auto-Resume Timer** (`Thủ công / 3p / 5p / 10p`); **Tùy biến 4 nút Quick Controls**; **Export / Import JSON** qua Android SAF (`0` quyền bộ nhớ); **3 chế độ Idle Pill** (`Mạng / Thời tiết / Đồng hồ`); **Thống kê phiên học Pomodoro trong ngày**; **Cảnh báo ngưỡng sạc pin (`80%–100%`)**; **Quản lý Cache Lyrics Offline & chạm chép lời**; **Icon dự phòng Media dạng Grayscale** hòa nền Island; **Động cơ bắt quét NFC 4 tầng cho thẻ Visa/xe buýt T10 (`0đ`, không biên lai)** kèm hiệu ứng sóng radar NFC động + dấu tick xanh (hỗ trợ cả Banking-Safe qua Usage Access tùy chọn); **Multi-OEM Auto-Cutout & `Build.MODEL`**; **Onboarding tương tác 3 bước**; và vệ sinh bảo mật trước GitHub. *(Lưu trữ tại `releases/DynamicIsland-v4.3.0-release.apk`)* |
| **`v4.4.4`** *(GitHub Flagship)* | **44** | 2026-12-09 | **`4.90 MB`** | **GitHub Public Flagship Edition (`ths04mdat/dynamic-island-android`)**: Tách `DynamicIslandOverlay.kt` (`3.364` dòng) thành **6 module chuyên biệt** (`DynamicIslandOverlay`, `MediaOverlay`, `CallAndNotifOverlay`, `LiveActivityOverlay`, `SystemAlertsOverlay`, `SplitBubbleOverlay`); dọn sạch cảnh báo deprecation (`0` warning Kotlin); bổ sung bộ **4 tệp JUnit Unit Tests** (`LyricsParserTest`, `SettingsBackupManagerTest`, `ColorPacksAndOemTest`, `CalendarAndLocaleTest` — pass 100%); đóng gói hoàn chỉnh kho mã nguồn mở chuẩn GitHub (**MIT License**, `README.md` + `README.vi.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `SECURITY.md`, `docs/`, **GitHub Actions CI & Auto-Release**, Issue Templates) và khởi tạo Git sạch với tag **`v4.4.4`**. |

---

## 4. Chi Tiết Quá Trình Phát Triển Theo Từng Giai Đoạn

### Giai đoạn 0: Lập Kế Hoạch & Đặc Tả Kiến Trúc (`/grill-me` → `DESIGN.md`)
- Thực hiện phiên phỏng vấn yêu cầu chi tiết để chốt phạm vi sản phẩm trước khi viết dòng code đầu tiên:
  - Chọn **Native Android (Kotlin + Jetpack Compose)** thay vì Flutter/React Native để đạt hiệu năng lớp phủ 120Hz và can thiệp sâu `WindowManager` / `AccessibilityService`.
  - Xác định lộ trình **4 Phase tăng tiến**, mỗi Phase đều xuất ra file APK chạy kiểm chứng trực tiếp trên OPPO A6 Pro 5G.
  - Thiết kế cơ chế **Khôi phục an toàn 3 lớp (3-Layer Safe Restore)** giải quyết giới hạn Android không cho app chạy code khi bị gỡ cài đặt: (1) Tự khôi phục khi tắt công tắc/dịch vụ, (2) Nút *Gỡ cài đặt an toàn* trong app, (3) Script dự phòng `restore_oppo_defaults.ps1`.
- Kết quả được người dùng phê duyệt và lưu cố định tại [DESIGN.md](DESIGN.md).

---

### Giai đoạn 1 (Phase 1): Nền Tảng, Môi Trường Build & MVP (`0.1.0`)
- **Thiết lập hạ tầng build cục bộ từ con số 0**:
  - Tải và cấu hình Android SDK 35 (`platform-tools`, `platforms;android-35`, `build-tools;35.0.0`), Gradle Wrapper `8.11.1`, cấu hình `local.properties` và tạo khóa ký số cục bộ `keystore/personal-release.jks`.
  - Xây dựng bộ 3 script tự động hóa PowerShell trong [scripts/](scripts/).
- **Xây dựng kiến trúc lõi MVP**:
  - `IslandAccessibilityService` sử dụng `TYPE_ACCESSIBILITY_OVERLAY` + `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` để bọc đúng cụm camera nốt ruồi `Rect(503, 0 - 577, 120)`.
  - `OverlayLifecycleOwner` cung cấp `LifecycleOwner`, `ViewModelStoreOwner` và `SavedStateRegistryOwner` cho `ComposeView` gắn trong Service.
  - `IslandStateCoordinator`, `PreferencesRepository` (DataStore), `SystemEventReceiver` (sạc SuperVOOC 80W, Bluetooth, Chuông/Rung), `IslandNotificationService` (Media Player cơ bản + Palette màu bìa album), công cụ hiệu chỉnh nốt ruồi trực tiếp (*Live Punch-Hole Calibrator*).
- **Giải quyết rào cản Google Play Protect (Chống lừa đảo nâng cao tại Việt Nam)**:
  - Bản `app-debug.apk` đầu tiên (`60.91 MB`) mang tên gói `com.oppo.dynamicisland` bị Play Protect chặn khi cài qua Trình quản lý tệp vì kết hợp tên gói giống hãng OEM + `AccessibilityService` + `NotificationListenerService` + chưa ký Release.
  - **Giải pháp triệt để**: đổi `applicationId` thành `io.personal.dynamicisland`, bật `isMinifyEnabled = true` & `isShrinkResources = true` (R8 nén từ `60.91 MB` xuống còn **`3.53 MB`**), gỡ quyền nhạy cảm thừa (`QUERY_ALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`), ký bằng keystore riêng và cài trực tiếp qua USB Debugging bằng [install_to_oppo.ps1](scripts/install_to_oppo.ps1) (đồng thời sửa lỗi PowerShell `-notmatch` trên mảng dòng của `adb devices`).

---

### Giai đoạn 2 (Phase 2): Thông Báo Thông Minh, Cuộc Gọi P0 & Vật Lý Lò Xo (`0.2.0` → `0.2.1`)
- **Tính năng mới (`0.2.0-phase2`)**:
  - `NotificationActionStore`: lưu `PendingIntent` và `RemoteInput` để hỗ trợ **Trả lời nhanh trực tiếp trên Island** (có ô gõ phím lẫn nút trả lời mẫu *"OK nhé"*, *"Đang bận"*, *"Lát gọi lại"*), **Đánh dấu đã đọc**, và nút **Nghe / Từ chối** cho cuộc gọi đến (`P0_CALL`).
  - `ContextGuard`: che nội dung nhạy cảm ở màn hình khóa, hộp thoại **Danh sách đen ứng dụng** ([AppBlacklistSheet.kt](app/src/main/java/com/oppo/dynamicisland/ui/AppBlacklistSheet.kt)) cho phép chọn riêng *Ẩn Island* (Camera/Game) và *Tắt thông báo*.
  - `SafeSettingsManager`: snapshot giá trị gốc `heads_up_notifications_enabled` trước khi tắt thông báo nổi ColorOS qua quyền tùy chọn `WRITE_SECURE_SETTINGS`, đảm bảo khôi phục an toàn 3 lớp.
  - Bổ sung thanh trượt tinh chỉnh **Vật lý Lò xo** (`stiffness`, `damping`) và kích thước độc lập cho từng trạng thái (`Compact`, `Transient`, `Expanded`).
- **Khắc phục thực địa (`0.2.1-phase2-fix`)**:
  - **Lỗi đè nội dung lên camera**: tạo thành phần `CutoutSafeSplitRow` chia đôi Trái / Phải với khoảng trống đen `cameraGapDp` ở chính giữa cho mọi thanh 1 hàng + vùng đệm trên `expandedTopClearance` cho mọi khung mở rộng.
  - **Lỗi nhấn giữ không mở app trên Android 15 (BAL)**: chuyển luồng mở app qua `IslandAccessibilityService` (được miễn trừ Background Activity Launch) kèm `ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED`.
  - **Âm thanh mở khóa vân tay ColorOS**: hỗ trợ tắt qua `Settings.Secure.disable_front_finger_sound = 1`.
  - Gỡ giới hạn co nhỏ tối thiểu của các trạng thái kích thước theo góp ý người dùng.

---

### Giai đoạn 3 (Phase 3): Tái Cấu Trúc UI 4 Tab, Live Activities & Split Island (`0.3.0` → `0.3.1`)
- **Tái cấu trúc toàn bộ giao diện ứng dụng (`0.3.0-phase3`)**:
  - Gộp giao diện dàn trải cũ thành **4 Tab tối giản, chuẩn Material 3 AMOLED**:
    1. **Trang chủ** ([HomeTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt)): Công tắc tổng, trạng thái quyền, khởi chạy nhanh Timer/Stopwatch, bảng Demo tương tác.
    2. **Tính năng** ([ModulesTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/ModulesTab.kt)): Nhóm rõ ràng theo *Tối ưu Pin*, *Thông báo & Cuộc gọi*, *Live Activities & Đa nhiệm*, *Hiệu ứng*, *Cử chỉ & Ngữ cảnh*.
    3. **Hình dáng** ([AppearanceTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/AppearanceTab.kt)): Thanh phân đoạn 3 mục (*Nốt ruồi*, *Kích thước*, *Lò xo 120Hz*).
    4. **Hệ thống** ([SystemTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/SystemTab.kt)): Checklist quyền ColorOS, cấu hình ADB tùy chọn & Khôi phục/Gỡ cài đặt an toàn.
- **Live Activities & Đa nhiệm Split Island**:
  - `InternalTimerEngine`: bộ đếm ngược (1p / 5p / 15p / +1p) & đồng hồ bấm giờ nội bộ chính xác, kết hợp đọc thông báo Đồng hồ/Ghi âm hệ thống, chỉ đường **Google Maps** (`NavDirection`) và tiến trình **Tải xuống** (`DownloadProgressIslandItem`).
  - **Split Island (Metaball 120Hz)**: khi chạy song song 2 hoạt động (VD: Spotify + Timer), tách bong bóng phụ tròn (`SecondarySplitBubble`) nối bằng cầu lỏng `MetaballBridgeSpacer` vẽ bằng `Canvas` bậc hai mượt ở 120Hz; chạm bong bóng phụ để bung, vuốt ngang để hoán đổi chính ↔ phụ.
- **Sửa lỗi nhấp nháy LED & tinh chỉnh Split (`0.3.1-phase3-polish`)**:
  - **Nguyên nhân nhấp nháy**: `AnimatedContent` trước đây gắn khóa theo toàn bộ `state.primaryItem` nên mỗi lần số giây thay đổi lại kích hoạt fade-out/fade-in 4 lần/giây.
  - **Cách sửa**: khóa `AnimatedContent` chặt theo `Pair(state.displayMode, state.primaryItem?.id)` và đồng bộ nhịp cập nhật của `InternalTimerEngine` đúng `1000ms` mỗi giây.
  - Thêm tùy chỉnh bong bóng tách: vị trí **Trái / Phải**, kích thước (`20–56dp`) và khoảng cách cầu nối (`0–28dp`).

---

### Giai đoạn 4 (Phase 4): Hoàn Thiện 6 Nhóm Tính Năng (`v1.0.0`)
- Triển khai [NetworkSpeedMonitor.kt](app/src/main/java/com/oppo/dynamicisland/providers/tools/NetworkSpeedMonitor.kt) đọc `TrafficStats` thời gian thực (phân biệt Wi-Fi / 5G-4G) và [QuickControlsHelper.kt](app/src/main/java/com/oppo/dynamicisland/providers/tools/QuickControlsHelper.kt) điều khiển âm lượng Media & độ sáng màn hình.
- Nâng cấp khay **Quick Actions** đầy đủ: Đèn pin (`CameraManager.setTorchMode`), Chụp màn hình (`GLOBAL_ACTION_TAKE_SCREENSHOT`), Khóa màn hình (`GLOBAL_ACTION_LOCK_SCREEN`), Hẹn giờ nhanh, Tốc độ mạng, thanh trượt Âm lượng & Độ sáng.
- Bổ sung cơ chế **chống lưu ảnh AMOLED (Anti Burn-in)**: dịch điểm ảnh vi mô (`±2px` mỗi 3 phút) khi bật viên thuốc rảnh.

---

### Giai đoạn 5: Chuỗi Tinh Chỉnh Thực Chiến Trên ColorOS 15 (`v1.0.1` → `v1.2.1`)
Các bản cập nhật này xuất phát trực tiếp từ trải nghiệm sử dụng hằng ngày trên OPPO A6 Pro 5G:

1. **`v1.0.1` — Bắt nhạc Spotify tức thì**:
   - Phân tích `dumpsys media_session` phát hiện phiên Cast từ xa (`com.google.android.gms`, `PLAYBACK_TYPE_REMOTE`) luôn đứng ở vị trí `0` khiến bộ đọc đơn phiên bỏ lỡ Spotify.
   - Viết lại hoàn toàn bộ quản lý đa phiên `MediaController`: gắn callback cho **tất cả** phiên hoạt động, chấm điểm ưu tiên nhạc nội bộ (`PLAYBACK_TYPE_LOCAL`) và trạng thái `STATE_PLAYING`, đồng thời lắng nghe `EXTRA_MEDIA_SESSION` ngay khi thông báo Media xuất hiện.
2. **`v1.1.0` — Bo góc Mở rộng, Màn khóa độc lập, Hiệu ứng mở khóa & Quick Apps**:
   - Thêm thanh chỉnh **Bo góc riêng** cho trạng thái `Expanded` (`8–48dp`).
   - Tách riêng toàn bộ 5 thông số hình học (`X, Y, Rộng, Cao, Bo góc`) cho **Màn hình chính** và **Màn hình khóa** vì thanh trạng thái ColorOS ở hai màn lệch nhau.
   - Sửa lỗi Island ẩn rồi nảy giật khi bật máy bằng cách giữ view gắn cố định thay vì trả về `Box(1.dp)` lúc tắt màn; thêm hiệu ứng **Mở khóa vân tay** (`UnlockIslandItem`, biểu tượng ổ khóa xanh ngọc `1.35s`).
   - Thêm trang **Quick Apps** (vuốt phải trong Quick Actions) cùng hộp thoại [QuickAppsPickerDialog.kt](app/src/main/java/com/oppo/dynamicisland/ui/QuickAppsPickerDialog.kt) chọn tối đa 8 app hay dùng.
3. **`v1.1.1` — Điều hướng Nhạc ↔ Tiện ích & Hiển thị % Pin**:
   - Cho phép vuốt từ Media Panel về Idle và thêm lối tắt vào Quick Actions ngay cả khi đang phát nhạc.
   - Bổ sung **% Pin** (đổi màu xanh khi sạc, cam khi ≤ 20%) cạnh tốc độ Wi-Fi/5G trên cả viên thuốc nghỉ lẫn thanh tiêu đề Quick Actions.
   - Gỡ bỏ tính năng khóa xoay màn hình dư thừa khi mở app.
4. **`v1.2.0` — Đại tu Cử chỉ Vuốt 3 Trang & Chủ đề Pastel Blue**:
   - **Sửa xung đột cử chỉ**: trước đây 3 khối `pointerInput` tách rời (tap / horizontal drag / vertical drag) khiến thao tác vuốt hơi chéo bị hiểu nhầm thành vuốt lên thu gọn panel và mất Media.
   - Hợp nhất thành **1 bộ bắt kéo khóa trục (`detectDragGestures`)** so sánh tỷ lệ `|dx|` vs `|dy|`, bảo vệ không cho chạm bên trong panel đang bung tự thu gọn, bổ sung thanh chuyển nhanh 3 trang **Nhạc • Tiện ích • App**, và chuyển hành động vuốt ẩn nhạc sang cơ chế **`snoozedMediaSignature`** (giữ nguyên phiên nhạc để vuốt quay lại bất kỳ lúc nào).
   - Đổi toàn bộ bảng màu nhấn của app và Island sang **Pastel Blue (`#8FD3FE`)** dịu mắt trên nền AMOLED đen.
5. **`v1.2.1` — Bất tử trước RAM Cleaner ColorOS & Ẩn xuyên cảm ứng trong Liên Quân**:
   - **Chống mất Island khi "Giải phóng bộ nhớ / Đóng tất cả"**: thêm [IslandKeepAliveService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandKeepAliveService.kt) (`FOREGROUND_SERVICE_SPECIAL_USE`, kênh thông báo `IMPORTANCE_MIN` không tiếng không icon), đặt `android:stopWithTask="false"` cho cả 3 Service và `android:excludeFromRecents="true"` cho `MainActivity`.
   - **Ẩn sạch khi vào game xoay ngang (Liên Quân Mobile)**: đăng ký `DisplayManager.DisplayListener` kiểm tra đồng thời `currentWindowMetrics.bounds`, `Display.rotation` (`ROTATION_90/270`) và `Configuration.orientation`; khi ẩn tự động gắn cờ `FLAG_NOT_TOUCHABLE` giúp khu vực camera xuyên cảm ứng 100%, không cản thao tác game.

---

### Giai đoạn 6: Đại Tu Lớn `v2.0.0` — Siêu Tiết Kiệm Pin & Khoảng Thở Giao Diện
Kiểm toán toàn bộ mã nguồn phát hiện và triệt tiêu đồng loạt **7 nguồn gây hao pin lớn nhất** trên màn hình AMOLED 120Hz:

| # | Nguồn hao pin trước `v2.0.0` | Giải pháp tối ưu trong `v2.0.0` |
| :---: | :--- | :--- |
| 1 | `FLAG_WATCH_OUTSIDE_TOUCH` bật 24/7 làm **mọi cú chạm/cuộn màn hình** đều đánh thức tiến trình app. | Chỉ gắn động `FLAG_WATCH_OUTSIDE_TOUCH` trong lúc Panel đang `isExpanded = true`, gỡ ngay khi thu gọn. |
| 2 | `rememberInfiniteTransition` vẽ sóng nhạc ở **120fps** liên tục (kể cả khi tạm dừng hoặc tắt màn), khóa màn hình ở 120Hz. | Thay bằng `BatteryFriendlyVisualizerBars` tự nghỉ `0fps` khi tạm dừng/tắt màn, và giới hạn nhịp theo `PowerMode`: **ECO ~5.5fps**, **BALANCED ~10.5fps**, **SMOOTH ~18fps** (giảm 6.5x–22x khung hình GPU). |
| 3 | Compose `Recomposer` & `FrameClock` vẫn chạy nền khi màn hình đã tắt. | `OverlayLifecycleOwner` chuyển xuống `ON_PAUSE`/`ON_STOP` ngay khi nhận `ACTION_SCREEN_OFF` → ~0% CPU khi khóa máy tắt màn. |
| 4 | Đăng ký `ACTION_BATTERY_CHANGED` 24/7 (bắn hàng chục lần/phút do dao động điện áp/nhiệt độ). | Gỡ bỏ hoàn toàn; chỉ lắng nghe `POWER_CONNECTED/DISCONNECTED` và đọc snapshot pin lười biếng `60s/lần` khi viên thuốc rảnh đang bật hiển thị. |
| 5 | `flagRetrieveInteractiveWindows` trong `accessibility_service_config.xml` + xử lý sự kiện cửa sổ ngay cả khi danh sách đen rỗng. | Gỡ bỏ cờ nặng và bỏ qua `TYPE_WINDOW_STATE_CHANGED` ngay lập tức nếu `hiddenInAppPackages` trống. |
| 6 | Thu thập `networkSpeedMonitor.speedState` ở gốc `DynamicIslandOverlay` gây recompose toàn cây overlay mỗi giây. | Cô lập xuống các composable lá (`AlwaysOnPillContent`, `ExpandedQuickActionsContent`) và giãn chu kỳ đo lên `3000ms` ở chế độ `ECO`. |
| 7 | Giải mã icon app và trích xuất `Palette` lặp lại nhiều lần trên ảnh bìa độ phân giải cao. | Thêm `LruCache(48)` cho icon/màu app và thu nhỏ ảnh bìa nhạc xuống tối đa `144px` trước khi xử lý. |

- Đồng thời **nới rộng khoảng thở giao diện** trên toàn bộ Panel & viên thuốc (`ExpandedHorizontalPadding = 20dp`, `ExpandedBottomPadding = 16dp`, tăng khoảng đệm dưới nốt ruồi, căn chỉnh lại tỷ lệ chữ/khung) và thêm thanh chọn **3 chế độ Pin** trong tab *Tính năng*.

---

### Giai đoạn 7: Tinh Chỉnh Media Player & Sửa Lỗi Bluetooth (`v2.0.1` → `v2.0.3`)
- **`v2.0.1` — Ambient Album Glow Media Panel**:
  - Thiết kế lại hoàn toàn `ExpandedMediaContent` theo mẫu giao diện hiện đại: nền **Ambient Album Glow** vẽ bằng 2 vòng `Brush.radialGradient` tĩnh (lấy từ `Palette` màu `Muted` / `DarkMuted` 1 lần duy nhất mỗi bài → **0% hao pin thêm**), phủ lớp chuyển sắc đen tuyền phía trên để giấu camera đục lỗ.
  - Tạo hệ nút tròn kính mờ `FrostedCircleIconButton` và thanh kéo mảnh `SlimDraggableBar` (dùng `rememberUpdatedState` tránh stale closure khi đổi bài và `change.consume()` tránh xung đột cử chỉ vuốt trang).
  - Thêm công tắc bật/tắt **Ambient Album Glow** trong tab *Tính năng*.
- **`v2.0.2` — Cân đối bố cục Media Panel tối giản**:
  - Thay nút Ghim bằng nút **Quick Panel chính** (`Icons.Rounded.Widgets`, điểm nhấn Pastel Blue), chuyển nút Bánh răng sang mở thẳng ứng dụng Cài đặt Dynamic Island (`openIslandAppSettings()`).
  - Lược bỏ khung lyrics giữa để tiết kiệm pin và gọn chiều cao (`232dp`), đưa sóng nhạc 4 cột lên cạnh thẻ nguồn (`SPOTIFY`), **căn giữa** cụm nút điều khiển nhạc cỡ lớn (`38dp / 46dp / 38dp`) và đặt **thanh âm lượng + nút tắt tiếng + `%`** ngay bên dưới ở chính giữa Island.
- **`v2.0.3` — Diệt tận gốc lỗi nhảy ngắt/nối Bluetooth lạ khi đang nghe nhạc**:
  - **Nguyên nhân**: lắng nghe sự kiện tầng thấp `ACTION_ACL_CONNECTED / DISCONNECTED` bắt nhầm toàn bộ phiên bắt tay BLE / Phone Link / Quick Share / Multi-Screen Connect từ laptop và điện thoại xung quanh.
  - **4 lớp khắc phục trong [SystemEventReceiver.kt](app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt) & [IslandAccessibilityService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandAccessibilityService.kt)**:
    1. Bỏ hẳn `ACTION_ACL_*`, chỉ đăng ký đúng **Bluetooth Audio Profiles**: `BluetoothA2dp`, `BluetoothHeadset (HFP)`, `BluetoothHearingAid`, `BluetoothLeAudio` (API 33+) và `BluetoothAdapter.ACTION_STATE_CHANGED`.
    2. Chặn tuyệt đối các lớp thiết bị `PHONE`, `COMPUTER`, `NETWORKING`, `IMAGING`, `PERIPHERAL`, `HEALTH`, `TOY`, `WEARABLE` không phát âm thanh và thiết bị chưa ghép đôi (`BOND_BONDED`).
    3. Theo dõi tập profile đang kết nối theo địa chỉ MAC (khởi tạo sẵn qua `AudioManager.GET_DEVICES_OUTPUTS`), gộp thông báo kép `A2DP + HFP`, không bao giờ báo ngắt nếu 1 profile còn lại hoặc tuyến `AudioManager` vẫn đang hoạt động.
    4. Khóa chống lặp `8 giây` cho mỗi thiết bị và tôn trọng trạng thái `masterEnabled`.

---

### Giai đoạn 8: Phiên Bản `v2.1.0` — Cửa Sổ Nổi ColorOS (Floating Window)
- **Khảo sát thực tế trên OPPO A6 Pro 5G (`CPH2781`)**:
  - Thử nghiệm trực tiếp trên máy cho thấy ColorOS 15 bỏ qua chuẩn AOSP `windowingMode = 5` (mở toàn màn hình `Rect(0, 0 - 1080, 2372)`, `mScenario = 0`), trong khi **`windowingMode = 100`** kích hoạt đúng **Cửa sổ nổi gốc ColorOS (Oplus Flexible / Zoom Window)** với khung nổi `Rect(104, 273 - 1184, 2193)` và `mScenario = 1` nổi ngay trên Launcher.
- **Triển khai đầy đủ trong `v2.1.0`**:
  - `NotificationActionStore.buildLaunchOptions(asFloatingWindow = true)`: gắn `"android.activity.windowingMode" = 100` cùng cờ cho phép BAL Android 15 vào cả `PendingIntent.send(...)` (giữ nguyên deep-link vào đúng cuộc trò chuyện) lẫn `startActivity(...)` trong `IslandAccessibilityService`, kèm cơ chế tự dự phòng mở thường nếu ứng dụng từ chối.
  - Danh sách ứng dụng mặc định (`DefaultFloatingWindowPackages`): **Messages** (`com.google.android.apps.messaging`, `com.android.mms`), **Messenger** (`com.facebook.orca`), **Instagram** (`com.instagram.android`), **TikTok** (`com.ss.android.ugc.trill` bản VN/Châu Á & `com.zhiliaoapp.musically` bản quốc tế).
  - Giao diện quản lý mới: công tắc **"Mở thông báo dạng Cửa sổ nổi (Floating)"** trong `ModulesTab` + hộp thoại tìm kiếm & tùy chọn app [FloatingAppsPickerDialog.kt](app/src/main/java/com/oppo/dynamicisland/ui/FloatingAppsPickerDialog.kt) (có nút khôi phục *Mặc định*).
  - UX mở thông báo tự nhiên hơn trong `ExpandedNotificationContent`: toàn bộ khung nội dung tin nhắn có thể chạm trực tiếp để mở cửa sổ nổi, kèm nút biểu tượng `PictureInPictureAlt` màu Pastel Blue ở góc phải và nâng cấp nút **Demo Thông báo** dùng Messenger để kiểm thử nhanh.

### Giai đoạn 9: Phiên Bản Lớn `v3.0.0` → `v3.2.0` — Đại Tu Trải Nghiệm, Đa Ngôn Ngữ EN/VI, Ghost Mode & Quyền Riêng Tư Tối Đa
- **Đa ngôn ngữ `EN (en-US)` mặc định ↔ `VI` tức thì**: Xây dựng [AppStrings.kt](app/src/main/java/com/oppo/dynamicisland/core/i18n/AppStrings.kt) (`CompositionLocal`) + `res/values/strings.xml` (EN) & `res/values-vi/strings.xml` (VI) kèm nút gạt nhanh `EN | VI` ngay trên TopAppBar và tab Hệ thống.
- **Sửa lỗi Media & nâng cấp trình phát nhạc**:
  - Sửa triệt để lỗi màu nâu ở sóng nhạc/thanh tiến độ bằng thuật toán `extractPastelAlbumColors()` đồng bộ tông pastel cùng Ambient Album Glow (fallback **Pastel Blue `#8FD3FE`**).
  - Gỡ nút Loa trên thanh tiêu đề để tăng không gian tên bài hát/nghệ sĩ; bổ sung chip **Earbuds & % pin** (`ACTION_BATTERY_LEVEL_CHANGED`) hiển thị gọn ở Media Panel lẫn Quick Panel.
  - Bổ sung nút **Shuffle & Loop** tích hợp `MediaControllerCompat` (`androidx.media:media:1.7.0`) + `PlaybackState.CustomAction`: đồng bộ đúng trạng thái queue hiện tại, bấm Loop 1 lần → **Loop One**, 2 lần → **Loop Queue**, 3 lần → **Tắt**.
- **Sửa triệt để lỗi Google Meet & Cuộc gọi đang diễn ra**:
  - Tách biệt cuộc gọi đang đổ chuông (`ringingCall`) và cuộc gọi/phòng họp đang diễn ra (`ongoing`), luôn cho phép chuyển sang Quick Panel và quay lại cuộc gọi qua chip `Call`.
  - Thiết kế lại `ExpandedCallContent` có nút **Về Menu Quick Panel (`Widgets`)**, nút **Cài đặt**, nút **Return to Call** hoạt động thật (BAL Android 15 + fallback package), nút **Tắt/Bật Mic** và **Kết thúc/Rời khỏi (`Leave`)**.
- **Đa nhiệm Vuốt sang Bong bóng (kể cả 1 trạng thái) & Tối ưu né cụm camera**:
  - Khi chỉ có 1 hoạt động (nhạc, cuộc gọi, timer, tải file...), vuốt ngang sẽ đưa hoạt động đó ra **Split Bubble** (cầu Metaball lỏng) để trả Island chính về **Idle**; chạm bong bóng để bung lại, chạm Idle để mở Quick Actions.
  - Tính `cameraGapDp` động theo `cutoutWidthPx` thực tế (`~39dp`) và tinh gọn hiệu ứng né camera cho **Unlock** (chuyển động ổ khóa), **Earbuds** (icon tai nghe + vòng pin), **Downloading / Sending** (icon động + vòng `%`), **Charging** (SuperVOOC + vòng pin).
- **Mở rộng Expanded Panel Frosted Ambient Glass (3 trang: Controls • Apps • Calendar)**:
  - Nâng cấp toàn bộ Expanded Panel (Controls, Apps, Calendar, Call, Notification, Wallet) dùng nền GPU tĩnh **Ambient Glow** (`0%` hao pin thêm) và thanh trượt `SlimDraggableBar` mượt không cấn vuốt trang.
  - Thêm trang **Calendar** thứ 3 liên kết trực tiếp lịch Google Calendar đã đồng bộ qua [CalendarAgendaProvider.kt](app/src/main/java/com/oppo/dynamicisland/providers/calendar/CalendarAgendaProvider.kt) (`CalendarContract.Instances`, `0%` chạy nền).
  - Thêm thanh điều chỉnh **độ sáng đèn pin** (`CameraManager.turnOnTorchWithStrengthLevel` API 33+, tự động hiển thị trạng thái cố định 100% phần cứng trên HAL 1 mức của `CPH2781`).
- **Hiệu ứng Google Wallet, Chấm đèn Camera/Mic, Lọc im lặng & App Lock, Vị trí riêng từng chế độ & Sửa lỗi xoay màn hình**:
  - Thêm phát hiện **Google Wallet NFC Tap-to-Pay** (`WalletPaymentIslandItem`), chấm đèn phát sáng **Camera (xanh lá) / Micro (cam)** hướng sự kiện (`AvailabilityCallback` + `TorchCallback` + `AudioRecordingCallback`, `0%` polling).
  - Lọc bỏ thông báo **chế độ im lặng** (`importance <= LOW`, `isAmbient`, kênh ColorOS `sound == null && !shouldVibrate()`), và che nhạy cảm vĩnh viễn cho ứng dụng **App Lock** (tự động nhận diện `VISIBILITY_SECRET`/extras ColorOS + cột thứ 3 `Lock` trong bảng Quy tắc ứng dụng).
  - Bổ sung thanh chỉnh **Offset X & Offset Y độc lập** cho Compact (Nhạc/Live), Transient (Thông báo) và Expanded Panel (tự động điều chỉnh `expandedTopClearance`).
  - Thay `adb shell monkey` bằng `adb shell am start` trong [install_to_oppo.ps1](scripts/install_to_oppo.ps1), chấm dứt hoàn toàn lỗi tự tắt Auto-Rotate mỗi khi cập nhật phiên bản mới.
- **`v3.1.0` → `v3.2.0`**: Đổi chiều vuốt tự nhiên (`Phải → Trái`), bổ sung **Ghost Mode (`FLAG_SECURE`)**, nhấn giữ Idle mở thẳng app, và thu hồi sạch mã chạm Quick Settings để trả `canRetrieveWindowContent="false"` (`capabilities=0`) — tinh gọn Controls về 4 nút sạch đẹp (**Torch • Screenshot • Calculator • Lock**).

### Giai đoạn 10: Phiên Bản `v3.3.0` (`versionCode = 34`, Đã Lưu Trữ Dự Phòng) — Nâng Cấp Nghe Nhạc Deluxe, Lịch Tuần & Đại Tu Style
- **Trải nghiệm Nghe nhạc Deluxe**:
  - [LyricsProvider.kt](app/src/main/java/com/oppo/dynamicisland/providers/media/LyricsProvider.kt): tra lời đồng bộ LRC qua LRCLIB 3 tầng + làm sạch tên bài nhạc Việt/OST + `LruCache(24)`, hiển thị **1 dòng tại một thời điểm** trong Expanded Media Panel, tạm ngưng auto-collapse khi bật Lyrics và tắt sạch hoàn toàn khi đóng panel (`0%` chạy ngầm).
  - **In-Island Play Queue**: đọc `MediaController.queue` trực tiếp từ Spotify (`Play Queue`) & YouTube Music (`Up next`) cho phép chạm nhảy bài ngay trên Island (`skipToQueueItem`).
  - **Nút Media mềm mại chuẩn Spotify / YT Music**: vẽ bằng `Canvas` (`SoftSpotifyShuffleButton`, `SoftSpotifyRepeatButton`, `SoftMorphPlayPauseButton`), chạy chữ **Marquee** cho tiêu đề/nghệ sĩ dài, **bong bóng Split Media xoay đĩa vinyl** trên GPU layer, bìa nhạc bo tròn hơn + **fallback icon ứng dụng gốc** cho bài local (Spotify local files...).
- **Cử chỉ, Chuyển động & Chống gián đoạn**:
  - **Auto-Collapse Expanded Panel** (mặc định `10s`, tùy chỉnh `0–60s` trong *Tính năng*, tự reset khi chạm/kéo).
  - **Hoãn thông báo (`DeferredTransient`)** khi đang mở bất kỳ Panel nào (không chen ngang giữa chừng, tự hiện lại sau khi đóng nếu còn mới trong `90s`).
  - **Vuốt lặp vòng tròn 2 chiều** (`Media/Call ↔ Controls ↔ Apps ↔ Calendar ↔ Panel 1`) và thay hiệu ứng bounce bằng **Fluid Silk Easing (`CubicBezier(0.22, 1, 0.36, 1)`)**.
- **Style, Màn khóa, Lịch tuần & Đèn pin**:
  - Tách độc lập **Màn hình chính & Màn hình khóa cho cả 6 loại Island** (`ScreenCalibrationProfile × 2`, tạo mục riêng cho **System Events**: Sạc, Wallet Pay, Unlock, Earbuds, Ringer).
  - Sắp xếp lại [AppearanceTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/AppearanceTab.kt) theo 3 tab `Home | Lock | Motion` với nút Test đặt ngay tại heading từng mục; chuyển toàn bộ tông xanh lá sang **Pastel Mint (`#8BE5B5` / `#9EEAC2`)**.
  - Thêm chế độ **Calendar Nguyên tuần (Thứ 2 – Chủ Nhật)** tự cuộn sẵn tới *Hôm nay*; kiểm chứng HAL `CPH2781` trả `strengthMaximumLevel = 1` nên bỏ dòng vàng *Fixed 100%* (giữ 4 nấc + Tắt cho HAL hỗ trợ).
  - Sao lưu nguyên vẹn bản `v3.3.0` (`4.29 MB`) tại [releases/DynamicIsland-v3.3.0-release.apk](releases/DynamicIsland-v3.3.0-release.apk).

### Giai đoạn 11: Phiên Bản Lớn Hiện Tại `v4.0.0` (`versionCode = 40`) — Kiến Trúc Dual-Mode Banking-Safe
- **Giải quyết triệt để rào cản Ngân hàng VN & Green SM (VietinBank, Techcombank, Vietcombank, Xanh SM)**:
  - Tách toàn bộ động cơ cửa sổ phủ ra thành [OverlayWindowHost.kt](app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt) dùng chung cho cả 2 chế độ:
    1. **Banking-Safe Mode (Mặc định `v4.0.0`)**: chạy bằng `TYPE_APPLICATION_OVERLAY` thông qua **Android 15 `WindowContext`** gắn trên [IslandKeepAliveService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandKeepAliveService.kt) — **KHÔNG cần bật `AccessibilityService`**, tự khởi chạy sau reboot thông qua `IslandNotificationService.onListenerConnected()`, giữ trọn 100% tính năng Nghe nhạc Deluxe, Cửa sổ nổi ColorOS, Lịch tuần, Tự ẩn game ngang.
    2. **Full Lockscreen Mode (Tùy chọn)**: bàn giao mượt cho [IslandAccessibilityService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandAccessibilityService.kt) khi người dùng cần thêm màn hình khóa & nút Screenshot/Lock (không bao giờ xuất hiện 2 lớp phủ song song).
  - **Tháo cửa sổ triệt để (`WindowManager.removeView`)**: gỡ hoàn toàn `ComposeView` khỏi `WindowManager` khi bật Tạm ẩn Ngân hàng, tắt công tắc tổng, hoặc khi rảnh (`HIDDEN` ở Banking-Safe Mode) → không còn hộp trong suốt ngầm gây cảnh báo Tapjacking.
  - **Ô Điều khiển nhanh ColorOS 1 chạm** ([IslandQuickTileService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandQuickTileService.kt)) + nút Controls tự thích ứng (`Torch • 5m Timer • Calc • Tạm ẩn` khi không bật Trợ năng) + bảng kiểm tra sẵn sàng Ngân hàng trong `SystemTab` kèm nút **Tắt Trợ năng 1 chạm (`disableSelf()`)**.
  - Lưu trữ bản `v4.0.0` (`4.32 MB`) tại [releases/DynamicIsland-v4.0.0-release.apk](releases/DynamicIsland-v4.0.0-release.apk) kèm script quay về nhanh [scripts/rollback_to_v3.3.0.ps1](scripts/rollback_to_v3.3.0.ps1).

---

## 5. Tổng Hợp Các Bài Học Kỹ Thuật Đặc Thù Trên OPPO / ColorOS 15

| Thách thức thực tế gặp phải | Nguyên nhân kỹ thuật trên ColorOS 15 / Android 15 | Giải pháp đã áp dụng thành công |
| :--- | :--- | :--- |
| **Play Protect chặn sideload APK** | Tên gói giả mạo hãng (`com.oppo.*`) + APK Debug chưa ký + quyền nhạy cảm dư thừa. | Đổi `applicationId` → `io.personal.dynamicisland`, ký Release R8 (`~4.3 MB`), bỏ quyền thừa, cài qua USB ADB. |
| **Nhấn giữ không mở được app** | Chính sách chặn Background Activity Launch (BAL) siết chặt trên Android 14–15. | Gọi khởi chạy từ ngữ cảnh `AccessibilityService` hoặc cửa sổ `SYSTEM_ALERT_WINDOW` + `MODE_BACKGROUND_ACTIVITY_START_ALLOWED`. |
| **Spotify không hiện ngay lập tức** | Phiên GMS Cast (`PLAYBACK_TYPE_REMOTE`) đứng đầu danh sách `getActiveSessions()`. | Gắn callback cho mọi `MediaController` và chấm điểm ưu tiên `PLAYBACK_TYPE_LOCAL` + `STATE_PLAYING`. |
| **Mất Island khi dọn RAM ColorOS** | Dọn tác vụ trong Đa nhiệm kéo theo tiến trình chứa Service nếu gắn chung Task. | `IslandKeepAliveService` (`specialUse`, `IMPORTANCE_MIN`) + `stopWithTask="false"` + `excludeFromRecents="true"`. |
| **Che màn hình & cản chạm trong Liên Quân** | `onConfigurationChanged` đôi khi trễ hoặc không bắt được xoay ngang game toàn màn hình. | `DisplayManager.DisplayListener` kết hợp `currentWindowMetrics` + `Display.rotation` + tháo view / `FLAG_NOT_TOUCHABLE` khi ẩn. |
| **Ngốn pin mạnh ở bản v1.x** | `FLAG_WATCH_OUTSIDE_TOUCH` 24/7 + `rememberInfiniteTransition` 120fps + `ACTION_BATTERY_CHANGED` liên tục. | Bật outside-touch động khi Expanded, visualizer/vinyl giới hạn FPS (`5.5–30fps`), ngủ `OverlayLifecycleOwner` khi tắt màn. |
| **Nhảy ngắt/nối laptop & điện thoại lạ** | `ACTION_ACL_CONNECTED/DISCONNECTED` bắt mọi kết nối tầng thấp BLE/Link. | Chỉ lắng nghe `A2DP / HFP / HearingAid / LE Audio`, chặn `Major.PHONE / COMPUTER`, đối chiếu `AudioManager`. |
| **Mở cửa sổ nổi trên ColorOS 15** | ColorOS 15 bỏ qua chuẩn AOSP `WINDOWING_MODE_FREEFORM (5)`. | Sử dụng mã `android.activity.windowingMode = 100` (Oplus Zoom Window) kèm fallback mở thường an toàn. |
| **Đèn pin 4 nấc ColorOS hiện `Fixed 100%`** | Camera2 HAL `CPH2781` trả `strengthMaximumLevel = 1` cho app ngoài (4 nấc khóa trong vendor HAL SystemUI). | Ẩn sạch dòng vàng *Fixed 100%* trên HAL 1 nấc; tự hiện bộ chọn 4 nấc + Tắt trên HAL hỗ trợ `>1`. |
| **Ngân hàng VN & Green SM chặn app** | Quét `AccessibilityService` bên thứ ba, `Developer Options / USB Debugging` và lớp phủ bám trên màn hình. | Kiến trúc Dual-Mode `v4.0.0` (`TYPE_APPLICATION_OVERLAY` + `WindowContext`, tắt Trợ năng `disableSelf()`, `removeView()` triệt để + Quick Settings Tile 1 chạm). |

---

## 6. Cấu Trúc Mã Nguồn Chi Tiết (`34` tệp Kotlin • `15.122` dòng)

### 6.1. Lõi điều phối, Cấu hình & Đa ngôn ngữ (`core/`)
| Tệp | Số dòng | Vai trò chính |
| :--- | :---: | :--- |
| [DynamicIslandApp.kt](app/src/main/java/com/oppo/dynamicisland/DynamicIslandApp.kt) | 24 | Khởi tạo singleton `PreferencesRepository`, `SafeSettingsManager` và `IslandStateCoordinator`. |
| [IslandStateCoordinator.kt](app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt) | 1.766 | Bộ não trung tâm: ưu tiên P0–P4, Dual-Mode host handoff, Banking Pause, hoãn thông báo, auto-collapse 10s, looping carousel, Lyrics/Queue, Calendar, Torch, Demo. |
| [AppStrings.kt](app/src/main/java/com/oppo/dynamicisland/core/i18n/AppStrings.kt) | 1.047 | Bảng chuỗi đa ngôn ngữ `EN (US) ↔ VI` dạng `interface` chuyển nóng tức thì (0 overhead DEX). |
| [PreferencesRepository.kt](app/src/main/java/com/oppo/dynamicisland/core/settings/PreferencesRepository.kt) | 435 | Jetpack DataStore lưu cấu hình, `OverlayHostMode`, auto-collapse & bộ hình học `6 loại × Home/Lock` tương thích ngược. |
| [IslandModels.kt](app/src/main/java/com/oppo/dynamicisland/core/model/IslandModels.kt) | 422 | Định nghĩa `IslandItem`, `OverlayHostMode`, `ScreenCalibrationProfile`, `LyricsUiState`, `MediaQueueTrack`, `CalendarDayAgenda`, `IslandPreferences`, `IslandUiState`. |
| [SafeSettingsManager.kt](app/src/main/java/com/oppo/dynamicisland/core/settings/SafeSettingsManager.kt) | 149 | Snapshot & 3-Layer Safe Restore cho `heads_up_notifications_enabled` & âm mở khóa vân tay ColorOS. |

### 6.2. Dịch vụ hệ thống Dual-Mode (`service/`)
| Tệp | Số dòng | Vai trò chính |
| :--- | :---: | :--- |
| [IslandNotificationService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt) | 1.387 | Multi-Session `MediaController` + Play Queue + Fallback icon bài local + Call/Meet + Wallet + Maps + App Lock + lọc im lặng + tự khởi chạy Banking-Safe sau reboot. |
| [OverlayWindowHost.kt](app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt) | 533 | Động cơ lớp phủ dùng chung cho cả `TYPE_APPLICATION_OVERLAY` (`WindowContext`) & `TYPE_ACCESSIBILITY_OVERLAY`, Cutout, DisplayListener, Privacy dots, Ghost Mode và `removeView()` triệt để. |
| [IslandKeepAliveService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandKeepAliveService.kt) | 164 | ForegroundService `specialUse` chống RAM Cleaner ColorOS kiêm **Host mặc định Banking-Safe** (tự nhường sạch nếu bật Accessibility). |
| [IslandAccessibilityService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandAccessibilityService.kt) | 110 | Host tùy chọn cho Full Lockscreen, Screenshot/Lock, App Blacklist tức thì & nút tự tắt 1 chạm `requestDisableSelf()`. |
| [IslandQuickTileService.kt](app/src/main/java/com/oppo/dynamicisland/service/IslandQuickTileService.kt) | 62 | Ô Điều khiển nhanh ColorOS (`TileService`) tạm ẩn/bật lớp phủ trong 1 chạm khi dùng ứng dụng ngân hàng. |
| [OverlayLifecycleOwner.kt](app/src/main/java/com/oppo/dynamicisland/service/OverlayLifecycleOwner.kt) | 54 | Cầu nối vòng đời `ComposeView`, đưa Recomposer vào trạng thái ngủ sâu khi tắt màn hình. |

### 6.3. Bộ cung cấp sự kiện & Tiện ích (`providers/`)
| Tệp | Số dòng | Vai trò chính |
| :--- | :---: | :--- |
| [SystemEventReceiver.kt](app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt) | 388 | SuperVOOC 80W, Bluetooth Audio Profiles (`A2DP/HFP/LE Audio` + `% pin`), Ringer, Screen On/Off & Unlock. |
| [LyricsProvider.kt](app/src/main/java/com/oppo/dynamicisland/providers/media/LyricsProvider.kt) | 206 | Tra cứu LRCLIB 3 tầng on-demand + làm sạch tiêu đề nhạc Việt/OST + bộ phân tích LRC + `LruCache(24)`. |
| [CalendarAgendaProvider.kt](app/src/main/java/com/oppo/dynamicisland/providers/calendar/CalendarAgendaProvider.kt) | 179 | Đọc lịch Google Calendar Hôm nay & Nguyên tuần (Thứ 2 – CN) qua `CalendarContract.Instances` (`0%` chạy nền). |
| [NetworkSpeedMonitor.kt](app/src/main/java/com/oppo/dynamicisland/providers/tools/NetworkSpeedMonitor.kt) | 166 | Đo tốc độ tải Wi-Fi/5G theo `TrafficStats` với chu kỳ co giãn theo `PowerMode`. |
| [InternalTimerEngine.kt](app/src/main/java/com/oppo/dynamicisland/providers/live/InternalTimerEngine.kt) | 146 | Động cơ Đếm ngược & Bấm giờ nội bộ cập nhật chuẩn từng giây (`1000ms`). |
| [NotificationActionStore.kt](app/src/main/java/com/oppo/dynamicisland/providers/notification/NotificationActionStore.kt) | 119 | Lưu `PendingIntent`/`RemoteInput`; xây dựng `ActivityOptions` hỗ trợ BAL Android 15 & ColorOS Floating Window (`100`). |
| [QuickControlsHelper.kt](app/src/main/java/com/oppo/dynamicisland/providers/tools/QuickControlsHelper.kt) | 77 | Điều chỉnh âm lượng Media (`AudioManager`), độ sáng màn hình (`Settings.System`) & mở Máy tính ColorOS. |

### 6.4. Giao diện Lớp phủ 120Hz & Ứng dụng cấu hình (`ui/`)
| Tệp | Số dòng | Vai trò chính |
| :--- | :---: | :--- |
| [DynamicIslandOverlay.kt](app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt) | 2.591 | UI chính 120Hz: Fluid Silk morph, Media Deluxe (Live Lyrics 1 dòng, Play Queue, Marquee, App Icon fallback), Vinyl Spin Split Bubble, Call/Meet, Notif, System Alerts. |
| [ExpandedQuickPanel.kt](app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt) | 987 | 3 trang lặp vòng: Controls (tự thích ứng Banking-Safe vs Full Mode), Quick Apps (8 app) & Google Calendar Ngày/Tuần. |
| [OverlayComponents.kt](app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt) | 805 | Bảng màu Pastel, `FluidSilkEasing`, nút Spotify/YTM (`Canvas`), `AmbientPanelBackdrop`, `SlimDraggableBar`, `BatteryFriendlyVisualizerBars`. |
| [AppearanceTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/AppearanceTab.kt) | 600 | Tab Style (`Home | Lock | Motion`), 6 thẻ Island đóng/mở kèm nút Test đặt ngay tại heading từng mục. |
| [SystemTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/SystemTab.kt) | 504 | Chuyển chế độ **Banking-Safe ↔ Full Mode**, bảng kiểm tra sẵn sàng Ngân hàng, nút `disableSelf()`, Checklist quyền ColorOS, ADB & Gỡ cài đặt an toàn. |
| [HomeTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt) | 388 | Công tắc tổng, badge trạng thái Banking-Safe, nút **Tạm ẩn Ngân hàng 1 chạm**, Timer nhanh & 12 nút Demo. |
| [ModulesTab.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/ModulesTab.kt) | 349 | 3 chế độ Pin, Thông báo, Floating Window, Live Activities, Split, Ghost Mode, hiệu ứng & thanh chỉnh **Auto-Collapse (mặc định 10s)**. |
| [MainScreen.kt](app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt) | 315 | Khung 4 Tab, chuyển nóng `EN | VI`, đồng bộ quyền & khởi động Banking-Safe host khi quay lại app. |
| [UiComponents.kt](app/src/main/java/com/oppo/dynamicisland/ui/screens/UiComponents.kt) | 261 | Bộ thành phần Material 3 AMOLED tái sử dụng. |
| [QuickAppsPickerDialog.kt](app/src/main/java/com/oppo/dynamicisland/ui/QuickAppsPickerDialog.kt) | 220 | Hộp thoại chọn tối đa 8 ứng dụng mở nhanh. |
| [AppBlacklistSheet.kt](app/src/main/java/com/oppo/dynamicisland/ui/AppBlacklistSheet.kt) | 211 | Bảng quy tắc từng app 3 cột (*Ẩn Island / Tắt TB / App Lock*). |
| [FloatingAppsPickerDialog.kt](app/src/main/java/com/oppo/dynamicisland/ui/FloatingAppsPickerDialog.kt) | 200 | Hộp thoại chọn ứng dụng mở dạng Cửa sổ nổi ColorOS (`windowingMode = 100`). |
| [PermissionChecker.kt](app/src/main/java/com/oppo/dynamicisland/ui/util/PermissionChecker.kt) | 147 | Kiểm tra quyền Overlay, Accessibility, Notification, Battery, Bluetooth, WriteSettings, Calendar, Developer Mode & USB Debugging. |
| [MainActivity.kt](app/src/main/java/com/oppo/dynamicisland/ui/MainActivity.kt) | 71 | Entry Activity (`excludeFromRecents`), tự kích hoạt Banking-Safe host onResume & xin quyền BT/Calendar. |
| [Theme.kt](app/src/main/java/com/oppo/dynamicisland/ui/theme/Theme.kt) | 39 | Bảng màu AMOLED Dark + **Pastel Blue (`#8FD3FE`)** & **Pastel Mint (`#8BE5B5`)**. |

---

## 7. Hướng Dẫn Build, Cài Đặt, Rollback & Khôi Phục An Toàn (PowerShell)

### 7.1. Biên dịch Release APK & cài lên thiết bị Android qua USB Debugging
```powershell
.\gradlew.bat assembleRelease --console=plain
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1
```
> *Lưu ý Banking-Safe*: Sau khi cài xong, rút cáp USB và **tắt hẳn USB Debugging + Tùy chọn nhà phát triển** để VietinBank, Techcombank, Vietcombank và Green SM chạy hoàn toàn bình thường.

### 7.2. Quay về nhanh bản dự phòng `v3.3.0` (nếu cần)
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\rollback_to_v3.3.0.ps1
```

### 7.3. Cấp quyền ADB tùy chọn & Khôi phục khẩn cấp ColorOS
```powershell
# Tắt banner thông báo nổi gốc ColorOS (chỉ cần chạy 1 lần, giữ nguyên sau khi tắt USB Debugging)
powershell -ExecutionPolicy Bypass -File .\scripts\grant_adb_optional.ps1

# Khôi phục khẩn cấp cài đặt gốc ColorOS (nếu gỡ APK mà quên tắt công tắc)
powershell -ExecutionPolicy Bypass -File .\scripts\restore_oppo_defaults.ps1
```

---

## 8. Trạng Thái Hiện Tại (`v4.0.0`) & Lộ Trình Bước Nhảy Tiếp Theo (`v4.1 → v5.0`)

- **Trạng thái hoàn thiện (`v4.0.0`)**: Hoàn tất kiến trúc **Dual-Mode Banking-Safe** (`OverlayWindowHost` + `IslandQuickTileService` + tháo `WindowManager.removeView` triệt để + nút tắt Trợ năng 1 chạm `disableSelf()`) tương thích VietinBank, Techcombank, Vietcombank và Green SM mà vẫn giữ nguyên 100% trải nghiệm Nghe nhạc Deluxe & Học tập của `v3.3.0`. Biên dịch R8 Release (`4.32 MB`, `0` lỗi), cài đặt kiểm chứng chạy mượt không crash trên `CPH2781`, đồng thời lưu trữ an toàn bản `v3.3.0` tại [releases/DynamicIsland-v3.3.0-release.apk](releases/DynamicIsland-v3.3.0-release.apk) kèm script rollback [scripts/rollback_to_v3.3.0.ps1](scripts/rollback_to_v3.3.0.ps1).
- **Lộ trình phát triển tiếp theo từ nền tảng `v4.0.0`** *(chi tiết kiến trúc & tác động xem thêm tại mục 9.2 của [PROJECT_MASTER_SUMMARY.md](PROJECT_MASTER_SUMMARY.md))*:
  1. **`v4.1.0` — Music Studio**: **Disk LRC Cache** (lưu offline ~100 bài < 500 KB, mở lại 0ms không cần mạng), chỉnh lệch nhịp **Lyrics Offset (`±0.5s`)**, chế độ **Dual-Line Lyrics tùy chọn**, nút **Heart / Like** đồng bộ trực tiếp Spotify & YT Music (`CustomAction`), **Chuyển đổi đa phiên nhạc** khi mở nhiều app audio, **Sleep Timer** hẹn giờ tắt nhạc êm ái (fade-out volume trước khi pause), và tùy chỉnh độ sáng Ambient Glow / tốc độ Marquee.
  2. **`v4.2.0` — Study & Deep Focus Companion**: **Pomodoro Study Mode (`25/5` & `50/10`)** kết hợp Split Vinyl Bubble + **Focus Mute** tự hoãn thông báo mạng xã hội trong giờ học; **Next-Class Countdown** trên Calendar nhắc lớp học/lịch thi sắp tới và chuyển xem **Tuần này / Tuần tới**.
  3. **`v4.3.0` — Seamless Banking & Portability**: **Banking Auto-Resume Timer** (tự bật lại Island sau 3p / 5p tạm ẩn khi chuyển khoản xong), **Export / Import cấu hình JSON** qua Storage Access Framework (sao lưu trọn bộ 6×2 profile Home/Lock không cần quyền bộ nhớ), và **Tùy biến 4 nút Quick Controls** theo thói quen cá nhân.
  4. **`v4.4.0` — Engineering Refactor & Quality Gate**: Tách `DynamicIslandOverlay.kt` (`2.591 LOC`) thành các module UI chuyên biệt (`MediaOverlay`, `CallNotifOverlay`, `SystemAlertsOverlay`, `SplitBubbleOverlay`), khởi tạo **Git repository** + bộ **Unit Tests** cho Coordinator / Lyrics / Calendar + GitHub Actions CI.
  5. **`v5.0.0` — Multi-OEM & Public-Ready Ecosystem**: Hồ sơ cutout tự động theo `Build.MODEL` (OPPO / OnePlus / Realme / Xiaomi / Samsung / Pixel) + Onboarding 3 bước tương tác sẵn sàng mở rộng cộng đồng hoặc thương mại hóa Open-Core.

---

## 9. Chuỗi Phát Hành Personal Flagship (`v4.4.5 → v4.7.1`)

*(Xem bản ghi chú kỹ thuật chuyên sâu từng file, từng hàm, khóa DataStore và bảng tra cứu vá lỗi nhanh tại [RELEASE_NOTES_v4.5_to_v4.7.1.md](RELEASE_NOTES_v4.5_to_v4.7.1.md)).*

- **`v4.4.5` (`versionCode = 45`, `f3a7eed`) — Gate 1 Bug Fixes & Diagnostics**: Vá 7 lỗi nền (tách `CATEGORY_ALARM` khỏi Stopwatch, lỗi cache offline Lyrics, `"mưa phùn"` trước `"mưa"`, CI Release Signing, `Handler(Looper.getMainLooper())` MediaSession, mở rộng clamp lệch camera `±40dp`, thêm `data_extraction_rules.xml`), bổ sung `IslandLogger` 100 dòng ẩn PII và dọn ~6.85 MB ảnh trùng lặp.
- **`v4.5.0` (`versionCode = 46`, `7599a3f`) — Gate 2 Sync, Dual-Engine Alarm & Resilience**: Đồng bộ 2 chiều Google Calendar (`WRITE_CALENDAR`, RFC 5545 `RRULE`+`DURATION`, `CalendarContract.Colors`, fallback `ACTION_INSERT`, di chuyển 1 chạm sự kiện cũ); Báo thức Dual-Engine (`SystemAlarmBridge` + `NativeAlarmParser` mirror OPPO Clock lên P0 + badge báo thức kế tiếp); `HttpClientLite` (retry + circuit breaker 10p); lưu `lyricsOffsetMs` theo từng bài (`track_offsets.json`).
- **`v4.6.0` (`versionCode = 47`, `daacf4a`) — Gate 3 Vietnam Daily Ecosystem**: VN Live Activities (`VnLiveActivityParser` + `VnAndOtpOverlay` cho Grab/GrabFood, Xanh SM, Be/beFood, ShopeeFood, Shopee kèm biển số & ETA); Smart OTP 1 chạm (`OtpNotificationParser`, `EXTRA_IS_SENSITIVE`, opt-in, tôn trọng App-Lock & khóa màn hình); Banking Auto-Pause Routines (`BankingAutomationReceiver` xác thực token 8 ký tự, 0% pin nền).
- **`v4.6.5` (`versionCode = 48`, `61187ca`) — Gate 4 120Hz Perf & ColorOS 16 Resilience**: `@Immutable`/`@Stable` toàn bộ model `IslandModels.kt` + `-PenableComposeReports=true`; ART Baseline Profile (`androidx.profileinstaller:1.4.1`, `baseline-prof.txt`); `OemCompatAdapter` circuit breaker cho Oplus Zoom Window (`100 → 5`) và Bluetooth battery reflection.
- **`v4.7.0` (`versionCode = 49`, `1d7b58b`) — Gate 5 Modular Core Architecture**: Manual DI `AppContainer`, tách State Machine thuần JVM `IslandStateEngine` (P0–P4, Split Island, `DeferredTransientBuffer`, Auto-Collapse), tách `AppStrings.kt` (1,804 LOC) thành `IslandStrings` + `EnStrings` + `ViStrings` + `DeStrings`, bổ sung `kotlinx-coroutines-test` và `Gate5StateEngineTest` (`42` unit tests).
- **`v4.7.1` (`versionCode = 50`, `501c575`) — Hotfix Heads-Up Snapshot Trap**: Vá triệt để vòng lặp `heads_up_notifications_enabled = 0 -> 0` trong `SafeSettingsManager` (`resolveSafeRestoreTarget`, xác minh sau ghi + log `IslandLogger.warn`) và `PreferencesRepository` (tự chữa lành snapshot `<= 0 -> 1`), mở rộng bộ test lên **`43/43` PASS**.
