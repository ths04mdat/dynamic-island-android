# Tổng Kết Toàn Diện Dự Án: Dynamic Island Suite cho OPPO / ColorOS 15

> **Tài liệu Tổng hợp Kỹ thuật (Tech), Sản phẩm & Kinh doanh (Business / Product), Trải nghiệm (UX) và Vận hành**  
> **Phiên bản hiện tại**: `v4.7.1` (`versionCode = 50` — Personal Flagship Edition, OPPO A6 Pro 5G / ColorOS 15) • **Định danh gói**: `io.personal.dynamicisland`  
> **Nền tảng**: Native Android (Kotlin 2.0 + Jetpack Compose + Material 3) • **Thiết bị chuẩn hóa**: OPPO A6 Pro 5G (`CPH2781`, Android 15 / ColorOS 15)  
> **Cập nhật lần cuối**: `2026-12-15`

---

## Mục Lục Nhanh
1. [Tóm tắt Điều hành (Executive Summary)](#1-tóm-tắt-điều-hành-executive-summary)
2. [Chiến lược Sản phẩm & Góc nhìn Kinh doanh (Product & Business)](#2-chiến-lược-sản-phẩm--góc-nhìn-kinh-doanh-product--business)
3. [Kiến trúc Kỹ thuật Chuyên sâu (Deep Technical Architecture)](#3-kiến-trúc-kỹ-thuật-chuyên-sâu-deep-technical-architecture)
4. [Trải nghiệm Nghe nhạc & Học tập (Core Experience Deep-Dive)](#4-trải-nghiệm-nghe-nhạc--học-tập-core-experience-deep-dive)
5. [Cẩm nang Kỹ thuật Thực chiến OPPO / ColorOS 15 & Android 15](#5-cẩm-nang-kỹ-thuật-thực-chiến-oppo--coloros-15--android-15)
6. [Bảo mật, Quyền riêng tư & Cơ chế An toàn Hệ thống](#6-bảo-mật-quyền-riêng-tư--cơ-chế-an-toàn-hệ-thống)
7. [Hiệu năng & Kỹ thuật Siêu Tiết Kiệm Pin AMOLED 120Hz](#7-hiệu-năng--kỹ-thuật-siêu-tiết-kiệm-pin-amoled-120hz)
8. [Bản đồ Mã nguồn & Lịch sử Tiến hóa (v0.1.0 → v4.0.0)](#8-bản-đồ-mã-nguồn--lịch-sử-tiến-hóa-v010--v400)
9. [Vận hành, Quy trình Build & Lộ trình Phát triển (v4.1 → v5.0)](#9-vận-hành-quy-trình-build--lộ-trình-phát-triển-v41--v50)
10. [Giá trị Hồ sơ Năng lực (Portfolio & Engineering Highlights)](#10-giá-trị-hồ-sơ-năng-lực-portfolio--engineering-highlights)

---

## 1. Tóm tắt Điều hành (Executive Summary)

**Dynamic Island Suite** là một ứng dụng lớp phủ hệ thống (System Overlay) viết hoàn toàn bằng **Native Kotlin + Jetpack Compose**, được kiến trúc từ đầu cho màn hình AMOLED 120Hz đục lỗ chính giữa của **OPPO A6 Pro 5G (ColorOS 15 / Android 15)**. Khác với các ứng dụng "nhái giao diện" thông thường trên Play Store, dự án lấy **trải nghiệm nghe nhạc cá nhân** làm trung tâm (Live Synced Lyrics, Play Queue tương tác trực tiếp Spotify/YouTube Music, bong bóng đĩa vinyl xoay, Ambient Album Glow), kết hợp **trợ lý học tập & thao tác nhanh** (Lịch học ngày/tuần đồng bộ Google Calendar, Quick Apps, Cửa sổ nổi ColorOS, bộ đếm giờ) trong khi đạt mức tiêu thụ tài nguyên cực nhẹ và **0% theo dõi dữ liệu**.

### Chỉ số Dự án Thực tế (`v4.7.1`)

| Hạng mục | Thông số xác minh thực tế |
| :--- | :--- |
| **Phiên bản phát hành** | `v4.7.1` (`versionCode = 50` — **Personal Flagship Edition**, MIT License) |
| **Quy mô mã nguồn** | **65 tệp `.kt` chính** (đã tách Modular: `AppContainer`, `IslandStateEngine`, `OemCompatAdapter`, `HttpClientLite`, `SystemAlarmBridge`, `NativeAlarmParser`, `VnLiveActivityParser`, `OtpNotificationParser`, `BankingAutomationReceiver`, `VnAndOtpOverlay`, 4 tệp i18n `IslandStrings/En/Vi/De`) + **9 tệp JUnit Unit Tests** (`43` tests) |
| **Dung lượng APK Release** | **`~5.6 MB`** (R8 Minify + Resource Shrink + ART Baseline Profile `profileinstaller` + ký bằng `personal-release.jks`) |
| **Mục tiêu SDK** | `minSdk = 31` (Android 12) • `compileSdk = 35` • `targetSdk = 35` (Android 15) |
| **Thiết bị kiểm chứng thật** | OPPO A6 Pro 5G (`CPH2781`, `1080×2372 px`, `480 dpi` / `360 dp`, 120Hz) + Auto-Cutout biên động không kẹp `±40dp` |
| **Đa ngôn ngữ & Phông chữ** | **English (`en-US`) ↔ Tiếng Việt (`VI`) ↔ Deutsch (`DE`)** • **IBM Plex Sans** & **Be Vietnam Pro** (OpenType `tnum`, tùy chọn System) |
| **Hệ thẩm mỹ 9 vùng màu** | **6 Bộ màu Curated** (*Catppuccin Mocha/Latte [mặc định], Pastel Ocean, Rosé Pine, Nord Arctic, Matcha Sage, Graphite Pro*) qua 9 vùng `Z1–Z9`; Panel Nhạc giữ màu động theo bìa album |
| **Phụ thuộc bên thứ ba** | **0 thư viện mạng/ảnh/JSON/DI nặng** (không OkHttp, Retrofit, Glide, Coil, Gson, Hilt, Firebase, Ads SDK) |
| **Chi phí vận hành hạ tầng** | **\$0 / tháng** (100% xử lý cục bộ trên thiết bị + API công khai LRCLIB / Open-Meteo theo yêu cầu) |

---

## 2. Chiến lược Sản phẩm & Góc nhìn Kinh doanh (Product & Business)

### 2.1. Bài toán & Nỗi đau Thị trường (Problem Statement)
Dù Apple Dynamic Island đã tạo ra chuẩn mực tương tác mới quanh cụm camera đục lỗ, người dùng Android — đặc biệt trên hệ sinh thái **OPPO / ColorOS, OnePlus / OxygenOS, Realme / RealmeUI** — đang đối mặt với 4 khoảng trống lớn:
1. **Tính năng gốc (ColorOS Live Alerts / Fluid Cloud) quá khép kín**: Chỉ hỗ trợ một số ít ứng dụng đối tác (Grab, một số dịch vụ nội địa Trung Quốc), tùy biến vị trí/kích thước gần như bằng không, thiếu hẳn điều khiển nhạc chuyên sâu (Lyrics, Queue, Shuffle/Loop đồng bộ).
2. **Các app bên thứ ba trên Play Store (dynamicSpot, Dynamic Island Pro...) đánh đổi trải nghiệm**: Chứa quảng cáo, khóa tính năng cơ bản sau paywall thuê bao đắt đỏ, gây **hao pin nền mạnh** (giữ màn hình 120Hz, lắng nghe chạm ngoài 24/7), không tương thích ColorOS RAM Cleaner, và không biết dùng **ColorOS Floating Window (`windowingMode = 100`)**.
3. **Ngắt quãng tập trung (Context Switching Tax)**: Khi đang học tập hoặc làm việc, người dùng thường phải rời màn hình hiện tại chỉ để xem lời bài hát, chọn bài tiếp theo trong hàng chờ Spotify, kiểm tra lịch học tuần trên Google Calendar, hay trả lời nhanh 1 tin nhắn.
4. **Cảm giác "chắp vá" về thẩm mỹ & vật lý**: Đa số app ngoài dùng hiệu ứng lò xo nảy quá đà (overshoot), lệch thanh trạng thái giữa màn hình chính và màn hình khóa, màu sắc chói gắt trên nền AMOLED.

### 2.2. Định vị Giá trị Cốt lõi (Value Proposition)
Dự án giải quyết trực diện các vấn đề trên qua **3 trụ cột giá trị**:
- **Music-First Delight (Trải nghiệm Nghe nhạc Cao cấp)**: Biến vùng camera nốt ruồi thành một mini-player chuẩn mực cho Spotify & YouTube Music — có **Live Synced Lyrics 1 dòng**, **Play Queue tương tác thật**, nút bấm mềm mại theo ngôn ngữ Spotify/YT Music, **bong bóng vinyl xoay**, chữ chạy marquee, tự nhận diện bài local để hiện icon app gốc, và nền **Ambient Album Glow** `0%` hao pin thêm.
- **Zero-Friction Study & Daily Utility (Trợ lý Học tập & Thao tác nhanh)**: Truy cập tức thì **Lịch học Ngày & Tuần** (Google Calendar), khay **8 Quick Apps**, điều khiển nhanh (Đèn pin, Chụp màn hình, Máy tính, Khóa máy, Âm lượng, Độ sáng), mở tin nhắn ngay bằng **Cửa sổ nổi ColorOS**, và **hoãn thông báo** để không bao giờ bị chen ngang giữa chừng.
- **Native-Grade Engineering (Chất lượng như Phần mềm Gốc)**: Chuyển động **Fluid Silk** không giật nảy, kích thước & vị trí độc lập cho **6 loại Island × 2 màn hình (Màn chính / Màn khóa)**, kiến trúc **Banking-Safe Dual-Mode** (chạy đầy đủ không cần Accessibility để tương thích VietinBank, Techcombank, Vietcombank & Green SM), siêu tiết kiệm pin, ẩn tuyệt đối trong game xoay ngang & ảnh chụp màn hình (**Ghost Mode**), và cơ chế **Khôi phục an toàn 3 lớp**.

### 2.3. Phân tích Đối thủ Cạnh tranh (Competitive Matrix)

| Tiêu chí | **Dynamic Island Suite (`v4.0.0`)** | ColorOS Live Alerts (Gốc) | dynamicSpot (Play Store) | Các app Island phổ thông khác |
| :--- | :---: | :---: | :---: | :---: |
| **Tương thích Ngân hàng VN & Green SM (0 Accessibility)** | **Có (Dual-Mode + QS Tile 1 chạm)** | Có | Bị chặn Accessibility | Bị chặn Accessibility |
| **Live Synced Lyrics (tắt sạch khi đóng)** | **Có (LRCLIB + Cache)** | Không | Không | Không |
| **Play Queue tương tác Spotify / YT Music** | **Có (chọn bài trực tiếp)** | Không | Không | Không |
| **Mở thông báo bằng Cửa sổ nổi ColorOS** | **Có (Mode 100 gốc)** | Tùy app | Chỉ AOSP (lỗi trên ColorOS) | Không |
| **Lịch Google Calendar (Ngày + Tuần)** | **Có (0% chạy nền)** | Không | Không | Không |
| **Hoãn thông báo khi đang mở Panel** | **Có (Queue TTL 90s)** | Không | Không | Không |
| **Tách độc lập Home & Lock (6 loại Island)** | **Có đầy đủ 6×2** | Không | Rất hạn chế | Chỉ chỉnh chung 1 cỡ |
| **Chống RAM Cleaner ColorOS & Game ngang** | **Chuyên biệt ColorOS 15** | Có | Hay bị kill nền | Rất hay bị kill |
| **Ghost Mode (ẩn khỏi chụp/quay màn hình)** | **Có (`FLAG_SECURE`)** | Không | Không | Không |
| **Quảng cáo / Thu thập dữ liệu** | **0 quảng cáo / 0 tracking** | 0 quảng cáo | Có Paywall / Analytics | Rất nhiều quảng cáo |
| **Dung lượng APK** | **`4.32 MB`** | Tích hợp ROM | ~8–15 MB | 15–40 MB |

### 2.4. Phân khúc Khách hàng & Chân dung Người dùng (Nếu thương mại hóa)
1. **Nhóm hạt nhân — Music-First Gen Z & Sinh viên (Primary Persona)**: Nghe Spotify / YouTube Music 2–6 tiếng/ngày khi học bài, đi lại; dùng Google Calendar quản lý lịch học; đề cao thẩm mỹ tối giản, pastel, mượt 120Hz và cực kỳ ghét quảng cáo hay hao pin.
2. **Nhóm mở rộng — Cộng đồng Oplus Ecosystem (OPPO / OnePlus / Realme)**: Thị phần lớn tại Đông Nam Á (Việt Nam, Indonesia, Thái Lan, Philippines), Ấn Độ và Châu Âu — nơi hàng trăm triệu máy dùng chung nền tảng ColorOS / OxygenOS / RealmeUI (cùng cơ chế `windowingMode = 100`, RAM Cleaner, DisplayCutout).
3. **Nhóm Power-User / Tech Enthusiasts**: Người dùng yêu thích tùy biến sâu (Home/Lock calibration, Ghost Mode, ADB heads-up suppression, mã nguồn minh bạch).

### 2.5. Mô hình Kinh doanh, Unit Economics & Chiến lược Go-To-Market (GTM)
Hiện tại dự án phục vụ **mục đích cá nhân (Personal Flagship Tool)**, nhưng kiến trúc nhẹ và bài toán thực tế mở ra **tiềm năng thương mại hóa rất cao** nếu phát hành rộng rãi:

- **Mô hình Doanh thu khuyến nghị — Ethical Freemium + One-Time Pro Unlock**:
  - **Bản Miễn phí (Free Forever — Không quảng cáo)**: Idle Pill, Compact Media, Smart Notifications + Quick Reply, Quick Controls, Split Bubble cơ bản, Home Screen calibration.
  - **Bản Pro (Mua đứt 1 lần `~$2.99 – $4.99` / `~49.000 – 79.000đ` hoặc gói Supporter)**: Mở khóa trọn bộ *Music Deluxe* (Live Synced Lyrics + In-Island Play Queue + Spinning Vinyl), *Lockscreen 6-Profile Calibration*, *Weekly Calendar*, *ColorOS Floating Window*, *Ghost Mode*, *Export/Import Profile JSON*.
  - *Lý do chọn Mua đứt thay vì Thuê bao*: Chi phí biến đổi trên mỗi người dùng gần như bằng `$0`, mô hình mua đứt tạo niềm tin cao hơn hẳn đối thủ và thúc đẩy lan truyền tự nhiên (Word-of-Mouth) trong cộng đồng sinh viên & diễn đàn Android.
- **Cấu trúc Chi phí (Unit Economics)**:
  - **Fixed Cost**: Phí tài khoản Google Play Developer (`$25` một lần), tên miền/landing page (`~$12/năm` hoặc miễn phí qua GitHub Pages).
  - **Variable Cost / User**: **`$0.00`** — không cần backend server, không tốn chi phí cloud database hay băng thông CDN (trừ khi tự host proxy caching cho lyrics ở quy mô >100.000 DAU, khi đó Cloudflare Workers miễn phí/rất rẻ ~$5/tháng).
  - **Biên lợi nhuận gộp (Gross Margin)**: **~85%** sau phí nền tảng Google Play (15% cho $1M doanh thu đầu tiên).
- **Chiến lược Kênh phân phối (Dual-Channel GTM)**:
  - **Kênh 1 — Cộng đồng & Sideload sạch (GitHub Releases / Telegram / Reddit r/Oppo, r/OnePlus, r/AndroidApps / TikTok demo ngắn)**: Showcase video 15 giây hiệu ứng **Lyrics + Queue + Vinyl Spin + Cửa sổ nổi** trên nền nhạc hot; đây là dạng nội dung visual có tỷ lệ viral tự nhiên rất cao.
  - **Kênh 2 — Google Play Store**: Phiên bản tuân thủ nghiêm chính sách `AccessibilityService` (không thu thập nội dung cửa sổ `canRetrieveWindowContent="false"`, giải trình rõ mục đích hỗ trợ thao tác một tay / lớp phủ trợ năng không cản trở).

### 2.6. Phân tích SWOT & Quản trị Rủi ro

| **Điểm mạnh (Strengths)** | **Điểm yếu (Weaknesses)** |
| :--- | :--- |
| • Chuyên sâu vượt trội cho trải nghiệm nghe nhạc & học tập.<br>• **Kiến trúc Dual-Mode Banking-Safe**: chạy không cần `AccessibilityService`, tương thích app Ngân hàng VN & vượt qua rào cản lớn nhất của Play Store.<br>• Siêu nhẹ (`4.32 MB`), 0 dependency nặng, siêu tiết kiệm pin.<br>• Tối ưu tới tận lõi ColorOS 15 (`windowingMode = 100`, BAL, RAM Cleaner).<br>• Kiến trúc sạch, đa ngôn ngữ EN/VI nóng, không quảng cáo. | • Chưa có bộ Automated Unit / UI Tests & Git CI.<br>• `DynamicIslandOverlay.kt` (`2.591 LOC`) cần tách nhỏ thành các module UI chuyên biệt.<br>• Tinh chỉnh tối ưu nhất trên OPPO/ColorOS; cần thêm profile mặc định cho Samsung/Xiaomi/Pixel nếu mở rộng.<br>• Chưa có Export/Import sao lưu cài đặt khi đổi máy. |

| **Cơ hội (Opportunities)** | **Thách thức & Rủi ro (Threats & Mitigations)** |
| :--- | :--- |
| • Hàng trăm triệu thiết bị OPPO/OnePlus/Realme có cùng nền tảng Oplus.<br>• Lợi thế cạnh tranh hiếm có tại thị trường Việt Nam/ĐNA: **Dynamic Island không làm lỗi app Ngân hàng / gọi xe**.<br>• Nhu cầu rất cao về Music Lyrics/Queue gọn trên màn hình mà không phải mở app.<br>• Chi phí vận hành `$0` cho phép duy trì lâu dài & linh hoạt. | • **Chính sách Google Play về `AccessibilityService`**: Đã giải quyết tận gốc bằng chế độ mặc định **Banking-Safe (`SYSTEM_ALERT_WINDOW`)** không cần Accessibility; chế độ tùy chọn vẫn giữ chặt `canRetrieveWindowContent="false"`.<br>• **Giới hạn OEM/Android mới** (VD: HAL đèn pin 1 nấc, thay đổi `windowingMode = 100` ở ColorOS 16): Giảm thiểu bằng cơ chế fallback an toàn tự động.<br>• **Bản quyền thương hiệu / API Lyrics**: Tránh dùng tên thương hiệu nhạy cảm nếu lên Store; LRCLIB là nguồn mở miễn phí, cần bổ sung Disk Cache offline & tôn trọng rate-limit. |

---

## 3. Kiến trúc Kỹ thuật Chuyên sâu (Deep Technical Architecture)

### 3.1. Công nghệ & Nguyên tắc "Zero-Bloat Stack"

| Lớp công nghệ | Phiên bản / Thành phần | Lý do lựa chọn kiến trúc |
| :--- | :--- | :--- |
| **Ngôn ngữ & Build** | Kotlin `2.0.21` • AGP `8.7.3` • Gradle `8.11.1` • JVM `17` | Tối ưu biên dịch Compose compiler plugin mới, sinh bytecode gọn. |
| **UI & Animation** | Jetpack Compose BOM `2024.10.01` • Material 3 • `material-icons-extended` | Khả năng vẽ `Canvas` 120Hz (Metaball, nút Spotify/YTM, Ambient Glow, Ring) & animation hủy giữa chừng mượt. |
| **State & Concurrency** | Kotlin Coroutines `1.9.0` • `StateFlow` • `SupervisorJob` | Kiến trúc Reactive 1 chiều (UDF), cô lập lỗi và hủy tác vụ tức thì khi đóng panel/tắt màn. |
| **Lưu trữ cấu hình** | Jetpack Preferences DataStore `1.1.1` | Bất đồng bộ, an toàn luồng, tương thích ngược hoàn toàn khi nâng cấp schema qua nhiều phiên bản. |
| **Media & Màu sắc** | `androidx.media:media:1.7.0` (`MediaControllerCompat`) • `androidx.palette:palette-ktx:1.0.0` | Đồng bộ Shuffle/Loop/Queue đa player + trích màu pastel ảnh bìa không cần thư viện ngoài. |
| **Networking (Lyrics)** | `java.net.HttpURLConnection` + `org.json` có sẵn của Android | **Tránh thêm OkHttp/Gson/Retrofit**, giữ APK chỉ tăng ~60 KB khi thêm cả hệ thống Lyrics! |
| **Tối ưu đóng gói** | R8 Full Minification + Resource Shrinking + ART Baseline Profile (`profileinstaller`) + `@Immutable`/`@Stable` 120Hz | Nén gọn `~5.6 MB` (Release ký `personal-release.jks`), biên dịch AOT luồng nóng ngay khi cài đặt. |

### 3.2. Sơ đồ Kiến trúc Tổng thể (`v4.0.0` — Banking-Safe Dual-Mode)

```mermaid
flowchart TD
    subgraph Providers["1. Lớp Thu thập Sự kiện & Dữ liệu (Providers)"]
        N_SVC["IslandNotificationService (1,387 LOC)\nMulti-Session MediaController + Play Queue\nSmart Notif + RemoteInput + CallStyle/Meet\nWallet NFC + Maps + Downloads + App Lock\n+ Auto-Start Banking-Safe Host sau Reboot"]
        S_RCV["SystemEventReceiver (388 LOC)\n80W SuperVOOC + BT Audio Profiles\n(A2DP/HFP/LE Audio + % Pin)\nRinger + Screen On/Off + Unlock"]
        LYR["LyricsProvider (206 LOC)\nLRCLIB On-Demand + Title Cleaner\nLRC Parser + LruCache(24)"]
        CAL["CalendarAgendaProvider (179 LOC)\nCalendarContract.Instances\nToday + Mon–Sun Weekly View"]
        TIMER["InternalTimerEngine (146 LOC)\nCountdown & Stopwatch 1s"]
        TOOLS["NetworkSpeedMonitor & QuickControlsHelper\nTrafficStats + Volume + Brightness + Calc"]
    end

    subgraph Core["2. Lớp Điều phối Trạng thái & Cấu hình (Core)"]
        COORD["IslandStateCoordinator (1,766 LOC)\n• 5 bậc ưu tiên P0→P4 & Split Dual\n• Dual-Mode Host Handoff & Banking Pause\n• Deferred Notif Queue (chống chen ngang)\n• Auto-Collapse Timer (mặc định 10s)\n• Looping Carousel & Lyrics/Queue State"]
        PREFS["PreferencesRepository (435 LOC)\nDataStore + OverlayHostMode +\nHome/Lock 6-Type Profiles"]
        SAFE["SafeSettingsManager (149 LOC)\nSnapshot + 3-Layer Safe Restore"]
        STORE["NotificationActionStore (119 LOC)\nPendingIntent BAL + ColorOS Mode 100"]
        I18N["AppStrings (1,047 LOC)\nInterface-based EN / VI Live Switch"]
    end

    subgraph Services["3. Lớp Dịch vụ Dual-Mode (Services)"]
        HOST["OverlayWindowHost (533 LOC)\nĐộng cơ dùng chung WindowContext/Accessibility\nTrue WindowManager.removeView() khi Pause/Hidden\nDisplayListener Landscape Guard + Ghost Mode"]
        KEEP["IslandKeepAliveService (164 LOC)\nHost mặc định Banking-Safe (0 Accessibility)\n+ FGS specialUse chống RAM Cleaner"]
        ACC["IslandAccessibilityService (110 LOC)\nHost tùy chọn Full Lockscreen\n+ Tắt 1 chạm disableSelf()"]
        TILE["IslandQuickTileService (62 LOC)\nÔ Quick Settings ColorOS Tạm ẩn 1 chạm"]
        LIFE["OverlayLifecycleOwner (54 LOC)\nNgủ sâu Recomposer khi Screen Off"]
    end

    subgraph UI["4. Lớp Giao diện 120Hz & Ứng dụng 4 Tab (UI)"]
        OVERLAY["DynamicIslandOverlay + ExpandedQuickPanel\n+ OverlayComponents (4,383 LOC)\nFluid Silk Easing • Soft Media Controls\nLive Lyrics • Play Queue • Spinning Vinyl\nAdaptive Controls • Day/Week Calendar"]
        APP["MainActivity (excludeFromRecents)\nHome (Banking Pause) • Features • Style • System\n+ AppRules / QuickApps / FloatingApps Pickers"]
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

### 3.3. Máy Trạng Thái 5 Bậc Ưu Tiên & Các Cơ Chế Điều Phối Cốt Lõi
1. **Hệ thống ưu tiên `PriorityTier`**:
   - **`P0_CALL`**: Cuộc gọi đến đang đổ chuông (luôn cắt ngang kể cả khi đang xoay ngang chơi game); riêng cuộc gọi/Google Meet *đang diễn ra (`isOngoing`)* được tách riêng để người dùng vẫn vuốt sang Quick Panel bất cứ lúc nào.
   - **`P1_TRANSIENT`**: Thông báo tin nhắn, Sạc nhanh SuperVOOC, Google Wallet Pay, Tai nghe Bluetooth, Đổi chế độ chuông, Mở khóa vân tay.
   - **`P2_LIVE_ACTIVITY`**: Hẹn giờ / Bấm giờ nội bộ, Ghi âm/Đồng hồ hệ thống, Dẫn đường Google Maps, Tải/Gửi file %.
   - **`P3_MEDIA`**: Trình phát nhạc đa phiên; tự tách sang **Split Bubble** khi chạy song song với `P2` hoặc khi vuốt thu gọn đơn nhiệm.
   - **`P4_IDLE`**: Viên thuốc nghỉ quanh camera (tốc độ mạng + `% pin` + chấm đèn riêng tư Camera/Mic + chống burn-in AMOLED).
2. **Hàng đợi Hoãn thông báo (`DeferredTransient`)**: Khi `isExpanded || isQuickActionsOpen || isReplyInputFocused` đang bật, mọi cảnh báo mới không chen ngang phá vỡ thao tác mà được xếp gọn vào `ArrayDeque` tối đa 5 mục (khử trùng theo `item.id`). Khi panel đóng xong (`delay 260ms`), mục mới nhất còn hạn trong `90 giây` sẽ nảy ra mượt mà.
3. **Bộ đếm Tự thu gọn thông minh (`Auto-Collapse`)**: Mặc định `10s` (tùy chỉnh `0 = Tắt` hoặc `3–60s`). Mọi thao tác chạm (`MotionEvent.ACTION_DOWN` trong `OverlayWindowHost` và các tương tác nút/thanh trượt) tự động gia hạn đếm ngược. Tự động **tạm ngưng** khi đang bật **Live Lyrics**, đang nhập **Quick Reply**, đang **Ghim**, hoặc có **cuộc gọi đổ chuông**.
4. **Carousel Vòng tròn 2 Chiều**: Luồng chuyển trang liên tục `Media/Call ↔ Controls ↔ Apps ↔ Calendar ↔ Panel 1`, kèm biến `panelTransitionDir` (`+1` tiến / `-1` lùi) để khi cuộn vòng từ `Calendar → Panel 1` hoạt ảnh vẫn trượt đúng chiều tay vuốt.
5. **Hệ thống Hiệu chỉnh Độc lập `6 Loại × 2 Màn hình`**: `ScreenCalibrationProfile` đóng gói trọn bộ 6 nhóm hình học (**Idle • Media/Live • Notif Alerts • System Events • Expanded Panel • Split Bubble**) và nhân bản độc lập cho `home` và `lock`, giúp căn khớp tuyệt đối cả màn hình chính lẫn thanh trạng thái màn hình khóa ColorOS.
6. **Kiến trúc Dual-Mode Banking-Safe & Tháo Cửa sổ Triệt để (`OverlayWindowHost`)**: Hỗ trợ chạy mặc định bằng `TYPE_APPLICATION_OVERLAY` (qua Android 15 `WindowContext` trong `IslandKeepAliveService`, **không cần AccessibilityService**) và bàn giao mượt nếu người dùng chủ động bật `AccessibilityService` cho Full Lockscreen (chống vẽ trùng 2 lớp phủ). Khi tạm ẩn cho Ngân hàng (`isPausedForBanking`), tắt công tắc tổng, hoặc về trạng thái `HIDDEN` ở chế độ Banking-Safe, hệ thống gọi thẳng **`WindowManager.removeView()`** để không còn bất kỳ cửa sổ trong suốt nào tồn tại trên màn hình.

---

## 4. Trải nghiệm Nghe nhạc & Học tập (Core Experience Deep-Dive)

### 4.1. Bộ Máy Media Cao Cấp (Music Engineering)
- **Chấm điểm Multi-Session (`scoreMediaController`)**: Chấm điểm ưu tiên `+10M` cho phát cục bộ (`PLAYBACK_TYPE_LOCAL`), `+5M` cho `STATE_PLAYING`, `+2M` cho app không phải GMS Cast — giải quyết dứt điểm lỗi Spotify bị phiên Cast nền chiếm quyền.
- **Nhận diện ảnh bìa trống & Fallback Icon Ứng dụng**: Với các file nhạc local trên Spotify (không có cover art hoặc trả bitmap xám/trong suốt), hàm `isBlankOrPlaceholderArt()` lấy mẫu lưới `5×5` điểm ảnh để phát hiện ảnh trống và tự động hiển thị **icon gốc của ứng dụng nhạc** trong khung bo tròn mượt (`9dp` compact / `18dp` squircle expanded).
- **Thuật toán Màu Pastel Tự động (`extractPastelAlbumColors`)**: Chuyển không gian màu sang HSV, loại bỏ các swatch xám/bùn tối, nén bão hòa về dải pastel (`0.28–0.48`) với độ sáng cao (`0.94–0.96`), đảm bảo sóng nhạc, thanh tua và **Ambient Album Glow** luôn dịu mắt trên nền AMOLED (fallback về **Pastel Blue `#8FD3FE`**).
- **Nút Điều khiển chuẩn Spotify / YouTube Music**: Vẽ trực tiếp bằng `Canvas` (`SoftSpotifyShuffleButton`, `SoftSpotifyRepeatButton`) với đầu mũi tên bo tròn, chấm báo trạng thái đang bật phía dưới, nhãn `"1"` khi Loop One, và nút Play/Pause chuyển dáng mềm mại giữa tròn ↔ squircle.
- **Live Synced Lyrics (1 dòng tối giản)**: Tra cứu LRCLIB theo chuỗi 3 bước (*Exact Get → Cleaned Title/Primary Artist Get → Fuzzy Search khớp độ dài bài hát*), đồng bộ theo `playbackSpeed` thực tế ở nhịp `250ms` **chỉ khi đang bật Lyrics & màn hình sáng**, và cắt sạch hoàn toàn khi đóng panel.
- **In-Island Play Queue**: Đọc trực tiếp `MediaController.queue` (đã kiểm chứng hoạt động với `Play Queue` 50 bài của Spotify và `Up next` 25 bài của YouTube Music), đánh dấu bài đang phát và cho phép chạm nhảy bài ngay trên Island.
- **Bong bóng Đĩa Vinyl Xoay & Chữ chạy Marquee**: Xoay tròn trên GPU `graphicsLayer { rotationZ }` kèm tâm đĩa nhỏ tinh tế khi nhạc chạy; tiêu đề và nghệ sĩ dài tự động chạy chữ êm (`34dp/s` & `28dp/s`).

### 4.2. Bộ Công cụ Phụ trợ Học tập & Năng suất
- **Google Calendar Ngày & Tuần**: Đọc trực tiếp `CalendarContract.Instances` (mở rộng chính xác sự kiện lặp lại & sự kiện cả ngày múi giờ UTC), chuyển tức thì giữa **Ngày hôm nay** và **Nguyên tuần (Thứ 2 – Chủ Nhật)** dạng danh sách cuộn dọc, tự động cuộn sẵn đến **Hôm nay**.
- **Hẹn giờ / Bấm giờ nội bộ (`InternalTimerEngine`)**: Chạy chính xác từng giây (`1000ms`), kết hợp Split Island để vừa nghe nhạc vừa đếm giờ học Pomodoro mà không cần mở ứng dụng đồng hồ.
- **Cửa sổ nổi ColorOS (`windowingMode = 100`)**: Chạm tin nhắn Messenger / Messages / Instagram / TikTok ngay trên Island để trả lời nhanh trong cửa sổ nổi mà không thoát khỏi tài liệu/ứng dụng đang học.
- **Tiện ích nhanh gọn sạch**: Đèn pin, Chụp màn hình, Máy tính (tự tìm `com.coloros.calculator`), Khóa màn hình, thanh trượt Âm lượng & Độ sáng, và khay **8 Quick Apps**.

---

## 5. Cẩm nang Kỹ thuật Thực chiến OPPO / ColorOS 15 & Android 15

Đây là **tài sản tri thức kỹ thuật giá trị nhất** rút ra từ quá trình đo đạc & gỡ lỗi trực tiếp qua ADB trên máy thật `CPH2781`:

| # | Thách thức đặc thù trên OPPO / ColorOS 15 | Nguyên nhân gốc rễ | Giải pháp kỹ thuật đã triển khai & xác minh |
| :-: | :--- | :--- | :--- |
| 1 | **Play Protect (VN) chặn cài APK sideload** | Tên gói giả hãng (`com.oppo.*`) + Debug APK chưa ký (`~64 MB`) + quyền nhạy cảm dư thừa. | Đổi `applicationId` → `io.personal.dynamicisland`, bật R8 Shrink (`4.32 MB`), ký keystore riêng, bỏ `QUERY_ALL_PACKAGES`, cài qua USB ADB. |
| 2 | **Mở app từ Island thất bại trên Android 15** | Chính sách chặn Background Activity Launch (BAL) siết chặt ở API 34–35. | Định tuyến khởi chạy từ ngữ cảnh `AccessibilityService` hoặc cửa sổ `SYSTEM_ALERT_WINDOW` + `ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED`. |
| 3 | **Cửa sổ nổi AOSP (`mode=5`) bị bỏ qua** | ColorOS 15 không dùng chuẩn AOSP Freeform mà dùng Oplus Flexible/Zoom Window. | Gắn `"android.activity.windowingMode" = 100` vào `ActivityOptions` (kèm fallback mở thường nếu app từ chối). |
| 4 | **Mất Island khi "Đóng tất cả" trong Đa nhiệm** | ColorOS RAM Cleaner tiêu diệt tiến trình gắn chung Task khi người dùng vuốt dọn RAM. | Bổ sung `IslandKeepAliveService` (`foregroundServiceType="specialUse"`, `IMPORTANCE_MIN`) + `stopWithTask="false"` + `excludeFromRecents="true"`. |
| 5 | **Cản cảm ứng khi chơi game ngang (Liên Quân)** | `onConfigurationChanged` đôi khi không bắt kịp xoay ngang toàn màn hình. | `DisplayManager.DisplayListener` kết hợp `currentWindowMetrics.bounds` + `Display.rotation` và gắn `FLAG_NOT_TOUCHABLE` khi ẩn. |
| 6 | **Nhảy ngắt/nối liên tục laptop/điện thoại lạ** | `ACTION_ACL_CONNECTED/DISCONNECTED` bắt mọi gói bắt tay BLE / Phone Link / Quick Share. | Bỏ hẳn `ACL_*`, chỉ lắng nghe Audio Profiles (`A2DP/HFP/HearingAid/LE Audio`), chặn lớp `PHONE/COMPUTER`, khóa chống lặp `8s`. |
| 7 | **Đèn pin 4 nấc ColorOS báo `Fixed 100%`** | `dumpsys media.camera` xác minh HAL `CPH2781` trả `android.flash.info.strengthMaximumLevel = 1` cho app ngoài (4 nấc nằm trong vendor service riêng `com.oplus.flashStrengthEnable`). | Ẩn hoàn toàn dòng vàng *Fixed 100%* trên HAL 1 nấc để khay Controls gọn sạch; tự động hiện bộ chọn **Tắt • 1 • 2 • 3 • 4** trên thiết bị HAL hỗ trợ `>1`. |
| 8 | **DEX vượt giới hạn 255 thanh ghi** | Lớp `data class` chuỗi i18n có quá nhiều tham số constructor. | Chuyển `IslandStrings` sang `interface` (0 tham số constructor, 0 overhead) giúp dịch nóng EN/VI tức thì. |
| 9 | **Mất Auto-Rotate mỗi khi cài lại APK** | Dùng `adb shell monkey` để khởi chạy app sau khi cài làm hệ thống tắt `accelerometer_rotation`. | Thay bằng `adb shell am start -n ...MainActivity` trong [install_to_oppo.ps1](scripts/install_to_oppo.ps1). |
| 10 | **Nhấp nháy bộ đếm giờ & hiệu ứng bounce xấu** | `AnimatedContent` key thay đổi theo từng giây + spring damping thấp gây overshoot. | Khóa `AnimatedContent` theo `Pair(displayMode, primaryItem?.id)` + chuyển sang đường cong `FluidSilkEasing (0.22, 1, 0.36, 1)` & damping mặc định `0.96`. |
| 11 | **App Ngân hàng VN (VietinBank, Techcombank, Vietcombank) & Green SM chặn app** | Quét `AccessibilityService` bên thứ ba, `Developer Options / USB Debugging`, và lớp phủ `TYPE_APPLICATION_OVERLAY` đang bám màn hình (chống Tapjacking/độc hại). | Kiến trúc **Dual-Mode Banking-Safe (`v4.0.0`)**: chạy bằng `TYPE_APPLICATION_OVERLAY` (`WindowContext`) không cần Trợ năng, nút tắt Trợ năng `disableSelf()`, gọi **`WindowManager.removeView()`** triệt để khi Pause/Hidden + **ColorOS Quick Settings Tile** tạm ẩn 1 chạm. |

---

## 6. Bảo mật, Quyền riêng tư & Cơ chế An toàn Hệ thống

### 6.1. Nguyên tắc Quyền Tối thiểu (Least Privilege) & Minh bạch
- **Chế độ Mặc định Banking-Safe (0 Accessibility)**: Ở `v4.0.0`, Dynamic Island vận hành trọn vẹn bằng quyền hợp lệ `SYSTEM_ALERT_WINDOW` + `WindowContext` mà **không cần bật `AccessibilityService`**. Khi tạm ẩn cho ngân hàng (qua nút trên Home / Controls / ColorOS QS Tile) hoặc khi rảnh `HIDDEN`, cửa sổ bị tháo hoàn toàn bằng `WindowManager.removeView()` — không để lại bất kỳ hộp trong suốt ngầm nào.
- **Không đọc nội dung màn hình (nếu bật Full Lockscreen Mode)**: `accessibility_service_config.xml` giữ chặt `android:canRetrieveWindowContent="false"` và `capabilities = 0` — dịch vụ Trợ năng tùy chọn chỉ dùng để gắn `TYPE_ACCESSIBILITY_OVERLAY` trên màn hình khóa, lắng nghe tên gói ứng dụng đang mở (`TYPE_WINDOW_STATE_CHANGED`), và thực hiện `GLOBAL_ACTION_TAKE_SCREENSHOT` / `LOCK_SCREEN`, kèm nút tự tắt 1 chạm `disableSelf()`.
- **Ghost Mode (`FLAG_SECURE`)**: Tùy chọn ẩn hoàn toàn Dynamic Island khỏi ảnh chụp màn hình, quay màn hình và chia sẻ màn hình học trực tuyến.
- **Bảo vệ nội dung nhạy cảm & App Lock**: Che tin nhắn ở màn hình khóa, đồng thời nhận diện tự động ứng dụng có **App Lock** (qua `VISIBILITY_SECRET`, cờ ColorOS, và cột `Lock` tùy chỉnh) để che vĩnh viễn kể cả khi đã mở khóa.
- **Zero Telemetry / Local-First**: Không chứa SDK quảng cáo, không analytics, không gửi dữ liệu cá nhân ra ngoài. Quyền `INTERNET` duy nhất chỉ gửi tên bài hát/nghệ sĩ đến LRCLIB **khi và chỉ khi** người dùng chủ động bấm nút bật Lyrics.
- **Chấm đèn Riêng tư Camera / Micro**: Theo dõi hướng sự kiện qua `CameraManager.AvailabilityCallback` (trừ đèn pin để không báo giả) và `AudioManager.AudioRecordingCallback`.

### 6.2. Cơ chế Khôi phục An toàn 3 Lớp (3-Layer Safe Restore)
Giải quyết triệt để rủi ro khi dùng quyền tùy chọn ADB `WRITE_SECURE_SETTINGS` để tắt banner thông báo nổi gốc ColorOS (`heads_up_notifications_enabled`):
1. **Lớp 1 — Tự động khôi phục**: Snapshot giá trị gốc trước khi sửa; tự trả về nguyên trạng ngay khi tắt công tắc tổng hoặc khi `AccessibilityService` bị ngắt (`onUnbind` / `onDestroy`).
2. **Lớp 2 — Gỡ cài đặt an toàn trong ứng dụng**: Nút *Safe Uninstall* trong tab Hệ thống khôi phục cài đặt gốc, tắt Island, rồi mới mở trang gỡ APK.
3. **Lớp 3 — Script cứu hộ khẩn cấp**: [restore_oppo_defaults.ps1](scripts/restore_oppo_defaults.ps1) khôi phục bằng 1 lệnh ADB từ máy tính ngay cả khi đã gỡ ứng dụng.

---

## 7. Hiệu năng & Kỹ thuật Siêu Tiết Kiệm Pin AMOLED 120Hz

Toàn bộ kiến trúc được kiểm toán và tối ưu để đạt mức tiêu thụ nền gần bằng `0%`:

| Cơ chế tối ưu | Tác động kỹ thuật thực tế |
| :--- | :--- |
| **Ngủ sâu Compose Recomposer (`OverlayLifecycleOwner`)** | Chuyển xuống `ON_PAUSE/ON_STOP` ngay khi `ACTION_SCREEN_OFF` → **~0% CPU** lúc tắt màn hình. |
| **`FLAG_WATCH_OUTSIDE_TOUCH` động** | Chỉ bật trong vài giây khi Panel đang mở rộng (`isExpanded = true`), gỡ ngay khi thu gọn → **0 wakeup nền** khi lướt TikTok/Facebook. |
| **Sóng nhạc & Đĩa xoay điều tiết FPS theo `PowerMode`** | `ECO` (~5.5fps sóng / 12fps đĩa), `BALANCED` (~10.5fps / 20fps), `SMOOTH` (~18fps / 30fps) — dừng `0fps` ngay khi tạm dừng/tắt màn. |
| **Ambient Panel Glow tĩnh trên GPU** | Vẽ 2 lớp `Brush.radialGradient` tĩnh trích 1 lần/bài (không vòng lặp animation) → **0% hao pin thêm**. |
| **Tắt sạch Lyrics & Queue khi đóng Panel** | Hủy toàn bộ `lyricsFetchJob` và ticker `250ms` ngay thời điểm thu gọn → **0% mạng / CPU nền**. |
| **Gỡ `ACTION_BATTERY_CHANGED` 24/7** | Thay bằng lắng nghe cắm/rút sạc + đọc snapshot pin lười biếng `60s/lần` chỉ khi Idle Pill đang hiển thị tốc độ mạng. |
| **Cô lập State xuống Leaf Composables** | Tốc độ mạng (`NetworkSpeedMonitor`) chỉ recompose đúng badge nhỏ thay vì toàn cây overlay. |
| **LruCache đa tầng + Downscale ảnh bìa** | Cache `48` icon/màu app, `24` kết quả Lyrics, thu nhỏ ảnh bìa tối đa `144px` trước khi chạy `Palette`. |
| **Chống lưu ảnh AMOLED (Anti Burn-in)** | Dịch vi mô `±2px` mỗi 3 phút khi bật Always-On Idle Pill. |
| **Tháo hẳn `WindowManager.removeView()` khi rảnh/Tạm ẩn** | Gỡ sạch layer Compose khỏi SurfaceFlinger khi `isPausedForBanking`, tắt app, hoặc `HIDDEN` ở Banking-Safe Mode → **0% render overhead** & không gây cảnh báo Tapjacking. |

---

## 8. Bản đồ Mã nguồn & Lịch sử Tiến hóa (`v0.1.0 → v4.0.0`)

### 8.1. Bản đồ Cây Thư Mục Toàn Dự Án (`dynamic-island-android`)

```text
dynamic-island-android/
├── README.md / README.vi.md                         # Tài liệu tổng quan công khai (EN / VI)
├── LICENSE / CHANGELOG.md / CONTRIBUTING.md / SECURITY.md
├── docs/
│   ├── DESIGN.md                                    # Đặc tả kiến trúc gốc (Phase 0)
│   ├── PROJECT_HISTORY.md                           # Nhật ký tiến hóa chi tiết qua từng bản phát hành
│   ├── RELEASE_NOTES_v4.5_to_v4.7.1.md              # Ghi chú kỹ thuật & cẩm nang vá lỗi chi tiết v4.5.0 → v4.7.1
│   └── PROJECT_MASTER_SUMMARY.md                    # Báo cáo tổng kết Tech + Business + Product (tài liệu này)
├── build.gradle.kts                                 # Cấu hình plugin gốc (AGP 8.7.3, Kotlin 2.0.21, Compose)
├── settings.gradle.kts                              # Định nghĩa module :app & kho lưu trữ Gradle
├── gradle.properties                                # Cờ JVM / AndroidX / Compose build
├── local.properties                                 # Đường dẫn Android SDK cục bộ (không commit)
├── gradlew / gradlew.bat                            # Gradle Wrapper 8.11.1 (Linux/macOS & Windows)
├── .gitignore                                       # Loại trừ build cache, local.properties, keystore...
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
├── keystore/
│   └── personal-release.jks                         # Khóa ký số Release cục bộ (vượt Play Protect)
│
├── releases/                                        # Kho lưu trữ APK Release các cột mốc lớn
│   ├── DynamicIsland-v3.3.0-release.apk             # Bản ổn định v3.3.0 lưu giữ để rollback bất kỳ lúc nào (4.29 MB)
│   └── DynamicIsland-v4.0.0-release.apk             # Bản Banking-Safe Dual-Mode v4.0.0 (4.32 MB)
│
├── scripts/                                         # Bộ 4 script tự động hóa PowerShell + ADB
│   ├── install_to_oppo.ps1                          # Cài Release APK qua USB Debugging & mở bằng am start
│   ├── rollback_to_v3.3.0.ps1                       # Quay về nhanh bản v3.3.0 trong 1 lệnh nếu cần
│   ├── grant_adb_optional.ps1                       # Cấp quyền WRITE_SECURE_SETTINGS 1 lần (tắt heads-up gốc)
│   └── restore_oppo_defaults.ps1                    # Script cứu hộ khôi phục cài đặt gốc ColorOS (Lớp 3)
│
└── app/
    ├── build.gradle.kts                             # v4.0.0 (code 40), applicationId, R8 shrink, signingConfigs
    ├── proguard-rules.pro                           # Giữ entry points Service/Receiver/Activity & BT reflection
    │
    ├── build/outputs/apk/
    │   ├── release/
    │   │   ├── app-release.apk                      # APK phát hành đã ký & tối ưu R8 (4.32 MB)
    │   │   ├── output-metadata.json                 # Metadata phiên bản phát hành
    │   │   └── baselineProfiles/{0,1}/app-release.dm # Baseline Profiles AOT tăng tốc khởi động
    │   └── debug/
    │       └── app-debug.apk                        # APK debug phục vụ kiểm thử nội bộ
    │
    └── src/main/
        ├── AndroidManifest.xml                      # 12 quyền tối giản, 4 Services (KeepAlive/Notif/Acc/QS Tile), MainActivity
        │
        ├── java/com/oppo/dynamicisland/
        │   ├── DynamicIslandApp.kt                  # Application singleton (Prefs, SafeSettings, Coordinator)
        │   │
        │   ├── core/                                # ── LÕI ĐIỀU PHỐI, DỮ LIỆU, CÀI ĐẶT & ĐA NGÔN NGỮ ──
        │   │   ├── coordinator/
        │   │   │   └── IslandStateCoordinator.kt    # Bộ não trạng thái: P0–P4, hoãn TB, auto-collapse, loop, Lyrics/Queue
        │   │   ├── model/
        │   │   │   └── IslandModels.kt              # Sealed IslandItem, Home/Lock 6-type profiles, Lyrics/Queue/Calendar
        │   │   ├── settings/
        │   │   │   ├── PreferencesRepository.kt     # Jetpack DataStore lưu cấu hình & hình học tương thích ngược
        │   │   │   └── SafeSettingsManager.kt       # Snapshot & 3-Layer Safe Restore cho ColorOS
        │   │   └── i18n/
        │   │       └── AppStrings.kt                # Bộ chuỗi EN (US) ↔ VI dạng interface chuyển nóng tức thì
        │   │
        │   ├── providers/                           # ── NGUỒN DỮ LIỆU & CẢM BIẾN HỆ THỐNG ──
        │   │   ├── media/
        │   │   │   └── LyricsProvider.kt            # Tra LRCLIB 3 tầng, làm sạch tiêu đề, parser LRC & LruCache(24)
        │   │   ├── calendar/
        │   │   │   └── CalendarAgendaProvider.kt    # Đọc Google Calendar Hôm nay & Nguyên tuần (Thứ 2 – CN)
        │   │   ├── notification/
        │   │   │   └── NotificationActionStore.kt   # Lưu PendingIntent/RemoteInput, BAL Android 15 & ColorOS Mode 100
        │   │   ├── system/
        │   │   │   └── SystemEventReceiver.kt       # SuperVOOC 80W, BT Audio Profiles + % pin, Ringer, Unlock
        │   │   ├── live/
        │   │   │   └── InternalTimerEngine.kt       # Đếm ngược & Bấm giờ nội bộ chuẩn nhịp 1 giây
        │   │   └── tools/
        │   │       ├── NetworkSpeedMonitor.kt       # Đo tốc độ Wi-Fi/5G theo TrafficStats & PowerMode
        │   │       └── QuickControlsHelper.kt       # Âm lượng Media, Độ sáng màn hình & mở Máy tính ColorOS
        │   │
        │   ├── service/                             # ── DỊCH VỤ HỆ THỐNG & VÒNG ĐỜI LỚP PHỦ (DUAL-MODE v4.0) ──
        │   │   ├── OverlayWindowHost.kt             # Động cơ lớp phủ dùng chung (WindowContext + removeView triệt để)
        │   │   ├── IslandKeepAliveService.kt        # FGS specialUse chống RAM Cleaner + Host Banking-Safe (không Accessibility)
        │   │   ├── IslandAccessibilityService.kt    # Host tùy chọn Full Lockscreen + nút tắt 1 chạm disableSelf()
        │   │   ├── IslandNotificationService.kt     # Multi-Session Media + Queue + Art fallback + tự khởi chạy sau reboot
        │   │   ├── IslandQuickTileService.kt        # Ô Điều khiển nhanh ColorOS tạm ẩn/bật 1 chạm khi dùng app ngân hàng
        │   │   └── OverlayLifecycleOwner.kt         # Cầu nối Lifecycle đưa Compose Recomposer ngủ khi tắt màn hình
        │   │
        │   └── ui/                                  # ── GIAO DIỆN LỚP PHỦ 120HZ & ỨNG DỤNG 4 TAB ──
        │       ├── MainActivity.kt                  # Entry Activity (excludeFromRecents), xin quyền BT/Calendar
        │       ├── MainScreen.kt                    # Khung điều hướng 4 Tab & nút gạt ngôn ngữ EN | VI
        │       ├── AppBlacklistSheet.kt             # Bảng quy tắc từng app (Ẩn Island • Tắt TB • App Lock)
        │       ├── QuickAppsPickerDialog.kt         # Bộ chọn tối đa 8 ứng dụng cho trang Quick Apps
        │       ├── FloatingAppsPickerDialog.kt      # Bộ chọn ứng dụng mở dạng ColorOS Floating Window
        │       │
        │       ├── overlay/                         # Lớp phủ Dynamic Island 120Hz trực tiếp trên màn hình
        │       │   ├── DynamicIslandOverlay.kt      # Toàn bộ các trạng thái Island, Media Deluxe, Vinyl Bubble, Transitions
        │       │   ├── ExpandedQuickPanel.kt        # 3 trang Controls tự thích ứng Banking-Safe, Quick Apps & Calendar Ngày/Tuần
        │       │   └── OverlayComponents.kt         # Màu Pastel, FluidSilkEasing, nút Spotify/YTM, Ambient Glow, Sliders
        │       │
        │       ├── screens/                         # 4 Màn hình cài đặt trong ứng dụng
        │       │   ├── HomeTab.kt                   # Công tắc tổng, Tạm ẩn Ngân hàng 1 chạm, Timer nhanh & 12 nút Demo
        │       │   ├── ModulesTab.kt                # Pin, Thông báo, Floating Window, Hiệu ứng & Auto-Collapse 10s
        │       │   ├── AppearanceTab.kt             # Style tái cấu trúc (Home | Lock | Motion), 6 thẻ + nút Test tại heading
        │       │   ├── SystemTab.kt                 # Dual-Mode Banking-Safe/Full, chẩn đoán Ngân hàng, disableSelf(), ADB & Safe Uninstall
        │       │   └── UiComponents.kt              # Bộ thành phần Material 3 AMOLED tái sử dụng
        │       │
        │       ├── theme/
        │       │   └── Theme.kt                     # Bảng màu AMOLED Dark + Pastel Blue (#8FD3FE) & Pastel Mint (#8BE5B5)
        │       │
        │       └── util/
        │           └── PermissionChecker.kt         # Kiểm tra Overlay/Acc/Notif/DevMode/USB Debugging & mở nhanh cài đặt ColorOS
        │
        └── res/                                     # ── TÀI NGUYÊN ANDROID & CẤU HÌNH XML ──
            ├── drawable/
            │   ├── ic_launcher_background.xml       # Nền biểu tượng ứng dụng (Adaptive Icon)
            │   └── ic_launcher_foreground.xml       # Tiền cảnh biểu tượng viên thuốc Dynamic Island
            ├── mipmap-anydpi-v26/
            │   ├── ic_launcher.xml                  # Icon launcher chuẩn API 26+
            │   └── ic_launcher_round.xml            # Icon launcher dạng tròn
            ├── values/
            │   ├── strings.xml                      # Chuỗi hệ thống mặc định (English US)
            │   └── themes.xml                       # Theme cửa sổ gốc AMOLED Dark
            ├── values-vi/
            │   └── strings.xml                      # Chuỗi hệ thống tiếng Việt (tên dịch vụ & mô tả)
            └── xml/
                └── accessibility_service_config.xml # Cấu hình Trợ năng tối giản (canRetrieveWindowContent=false)
```

### 8.2. Bản đồ Chi tiết 34 Tệp Mã Nguồn Kotlin (`15.122 LOC`)

| Lớp | Tệp mã nguồn | LOC | Vai trò chính |
| :--- | :--- | :---: | :--- |
| **App** | `DynamicIslandApp.kt` | 24 | Khởi tạo singleton `PreferencesRepository`, `SafeSettingsManager`, `IslandStateCoordinator`. |
| **Core** | `core/coordinator/IslandStateCoordinator.kt` | 1.766 | Bộ não trung tâm: ưu tiên P0–P4, Dual-Mode host handoff, Banking Pause, hoãn thông báo, auto-collapse, looping swipe, Lyrics/Queue, Calendar, Torch, Demo. |
| **Core** | `core/i18n/AppStrings.kt` | 1.047 | Bảng ngôn ngữ dạng `interface` chuyển nóng `EN (US) ↔ VI`. |
| **Core** | `core/settings/PreferencesRepository.kt` | 435 | Jetpack DataStore lưu cấu hình, `OverlayHostMode` & 6-type Home/Lock profiles tương thích ngược. |
| **Core** | `core/model/IslandModels.kt` | 422 | Toàn bộ sealed `IslandItem`, `OverlayHostMode`, `ScreenCalibrationProfile`, `LyricsUiState`, `MediaQueueTrack`, `CalendarDayAgenda`, `IslandUiState`. |
| **Core** | `core/settings/SafeSettingsManager.kt` | 149 | Quản lý snapshot & khôi phục an toàn `heads_up` + âm vân tay ColorOS. |
| **Provider** | `providers/system/SystemEventReceiver.kt` | 388 | SuperVOOC 80W, Bluetooth Audio Profiles & % pin tai nghe, Ringer, Screen/Unlock. |
| **Provider** | `providers/media/LyricsProvider.kt` | 206 | Tra cứu LRCLIB 3 tầng + làm sạch tiêu đề + bộ phân tích LRC + `LruCache(24)`. |
| **Provider** | `providers/calendar/CalendarAgendaProvider.kt` | 179 | Đọc lịch Google Calendar hôm nay & nguyên tuần (Thứ 2 – CN) qua `CalendarContract.Instances`. |
| **Provider** | `providers/tools/NetworkSpeedMonitor.kt` | 166 | Đo tốc độ Wi-Fi/5G theo `TrafficStats` co giãn theo `PowerMode`. |
| **Provider** | `providers/live/InternalTimerEngine.kt` | 146 | Bộ đếm ngược & đồng hồ bấm giờ nội bộ chính xác 1s. |
| **Provider** | `providers/notification/NotificationActionStore.kt` | 119 | Lưu `PendingIntent`/`RemoteInput` + `ActivityOptions` BAL & ColorOS Floating Window (`100`). |
| **Provider** | `providers/tools/QuickControlsHelper.kt` | 77 | Điều khiển âm lượng, độ sáng màn hình & mở ứng dụng Máy tính. |
| **Service** | `service/IslandNotificationService.kt` | 1.387 | Multi-Session MediaController + Play Queue + Fallback icon app + Call/Meet + Wallet + Maps + App Lock + tự khởi chạy Banking-Safe sau reboot. |
| **Service** | `service/OverlayWindowHost.kt` | 533 | Động cơ lớp phủ dùng chung cho `TYPE_APPLICATION_OVERLAY` (`WindowContext`) & `TYPE_ACCESSIBILITY_OVERLAY`, Cutout, Home/Lock X/Y, Landscape guard, Ghost Mode & `removeView()` triệt để. |
| **Service** | `service/IslandKeepAliveService.kt` | 164 | ForegroundService `specialUse` chống RAM Cleaner ColorOS kiêm **Host mặc định Banking-Safe** (tự nhường sạch nếu bật Accessibility). |
| **Service** | `service/IslandAccessibilityService.kt` | 110 | Host tùy chọn cho Full Lockscreen, Screenshot/Lock, App Blacklist tức thì & nút tắt 1 chạm `disableSelf()`. |
| **Service** | `service/IslandQuickTileService.kt` | 62 | Ô Điều khiển nhanh ColorOS (`TileService`) tạm ẩn/bật lớp phủ trong 1 chạm cho ứng dụng Ngân hàng. |
| **Service** | `service/OverlayLifecycleOwner.kt` | 54 | Quản lý vòng đời `ComposeView` & ngủ Recomposer khi tắt màn hình. |
| **Overlay** | `ui/overlay/DynamicIslandOverlay.kt` | 2.591 | UI chính 120Hz: Fluid Silk morph, Media Deluxe (Lyrics, Queue, Marquee), Vinyl Split Bubble, Call, Notif, System Alerts. |
| **Overlay** | `ui/overlay/ExpandedQuickPanel.kt` | 987 | Khay 3 trang lặp vòng: Controls tự thích ứng Banking-Safe vs Full Mode, Quick Apps, Calendar Ngày/Tuần. |
| **Overlay** | `ui/overlay/OverlayComponents.kt` | 805 | Bảng màu Pastel, `FluidSilkEasing`, nút Spotify/YTM (`SoftSpotifyShuffleButton`, `SoftSpotifyRepeatButton`, `SoftMorphPlayPauseButton`), `SlimDraggableBar`, `AmbientPanelBackdrop`. |
| **App UI** | `ui/screens/AppearanceTab.kt` | 600 | Tab Style tái cấu trúc (`Home | Lock | Motion`), 6 thẻ Island đóng/mở kèm nút Test ngay tại heading. |
| **App UI** | `ui/screens/SystemTab.kt` | 504 | Chuyển chế độ **Banking-Safe ↔ Full Mode**, chẩn đoán sẵn sàng Ngân hàng, nút `disableSelf()`, Checklist quyền ColorOS, ADB & Gỡ cài đặt an toàn. |
| **App UI** | `ui/screens/HomeTab.kt` | 388 | Công tắc tổng, badge Banking-Safe, nút **Tạm ẩn Ngân hàng 1 chạm**, khởi chạy Timer nhanh & Phòng thử nghiệm 12 hiệu ứng. |
| **App UI** | `ui/screens/ModulesTab.kt` | 349 | 3 chế độ Pin, bật/tắt tính năng, quy tắc app, và thanh chỉnh **Tự thu gọn Panel (mặc định 10s)**. |
| **App UI** | `ui/MainScreen.kt` | 315 | Khung điều hướng 4 Tab, nút chuyển nhanh `EN | VI` & đồng bộ quyền/host Banking-Safe. |
| **App UI** | `ui/screens/UiComponents.kt` | 261 | Bộ linh kiện Material 3 AMOLED tái sử dụng. |
| **App UI** | `ui/QuickAppsPickerDialog.kt` | 220 | Hộp thoại tìm & chọn tối đa 8 ứng dụng mở nhanh. |
| **App UI** | `ui/AppBlacklistSheet.kt` | 211 | Bảng quy tắc từng ứng dụng 3 cột (*Ẩn Island / Tắt TB / App Lock*). |
| **App UI** | `ui/FloatingAppsPickerDialog.kt` | 200 | Hộp thoại chọn ứng dụng mở bằng ColorOS Floating Window. |
| **App UI** | `ui/util/PermissionChecker.kt` | 147 | Kiểm tra quyền Overlay, Accessibility, Notification, Battery, Bluetooth, WriteSettings, Calendar, Developer Mode & USB Debugging. |
| **App UI** | `ui/MainActivity.kt` | 71 | Activity điểm vào (`excludeFromRecents`), tự kích hoạt Banking-Safe host onResume & xin quyền Calendar/Bluetooth/QuickApps. |
| **App UI** | `ui/theme/Theme.kt` | 39 | Định nghĩa bảng màu AMOLED Pastel Blue (`#8FD3FE`) & Pastel Mint (`#8BE5B5`). |

### 8.3. Lịch sử Tiến hóa Ngắn gọn (`DESIGN.md → v4.0.0`)

| Cột mốc | Phiên bản | APK | Đột phá chính |
| :--- | :---: | :---: | :--- |
| **Giai đoạn 0–1** | `DESIGN` → `0.1.0` | `3.53 MB` | Đặc tả kiến trúc, dựng SDK/Gradle/Keystore, vượt Play Protect VN bằng R8 Signed Release + USB ADB. |
| **Giai đoạn 2–3** | `0.2.0` → `0.3.1` | `3.95 MB` | Thông báo thông minh + Trả lời nhanh, Cuộc gọi P0, Safe Restore 3 lớp, `CutoutSafeSplitRow`, Live Activities & Split Metaball 120Hz. |
| **Giai đoạn 4–5** | `v1.0.0` → `v1.2.1` | `4.02 MB` | Quick Actions + Quick Apps, Multi-Session Spotify, Home/Lock Idle, cử chỉ khóa trục, KeepAlive chống RAM Cleaner & ẩn game ngang. |
| **Giai đoạn 6–8** | `v2.0.0` → `v2.1.0` | `4.06 MB` | Đại tu **Siêu tiết kiệm pin** (triệt 7 nguồn hao pin), **Ambient Album Glow**, sửa triệt để lỗi Bluetooth lạ, **ColorOS Floating Window (`mode=100`)**. |
| **Giai đoạn 9** | `v3.0.0` → `v3.2.0` | `4.23 MB` | Đa ngôn ngữ `EN ↔ VI`, Shuffle & Loop, Google Meet, Google Wallet NFC, chấm Camera/Mic, Calendar hôm nay, **Ghost Mode**, quyền riêng tư `canRetrieveWindowContent="false"`. |
| **Giai đoạn 10** | `v3.3.0` | `4.29 MB` | **Music Deluxe** (Live Synced Lyrics 1 dòng không chạy ngầm, Play Queue tương tác, nút mềm Spotify/YTM, Marquee, bong bóng đĩa xoay, fallback icon app local), **tự thu gọn 10s**, **hoãn thông báo khi mở panel**, **vuốt lặp vòng tròn**, **Fluid Silk** bỏ bounce, **Lịch tuần**, tách **6 loại Island × Home/Lock**, gỡ *Fixed 100%* đèn pin & Pastel hóa toàn bộ tông xanh lá. *(Lưu trữ tại `releases/DynamicIsland-v3.3.0-release.apk`)* |
| **Giai đoạn 11** | `v4.0.0` | `4.32 MB` | **Banking-Safe Dual-Mode Architecture**: Chạy hoàn chỉnh bằng `TYPE_APPLICATION_OVERLAY` (`WindowContext`) không cần Accessibility để tương thích VietinBank, Techcombank, Vietcombank & Green SM; tháo `WindowManager.removeView` triệt để khi Pause/Hidden; ColorOS Quick Settings Tile 1 chạm; tự thích ứng nút Controls + chẩn đoán sẵn sàng ngân hàng + nút tắt Trợ năng 1 chạm `disableSelf()`. |
| **Giai đoạn 12** | `v4.1.0` | `4.44 MB` | **Music Studio, Hybrid Weather, Smart Allowlist & Dark/Light/System**: ISO 8601 Week (`W50`/`T50`) ở Calendar; Thời tiết lai (Thông báo Weather + Open-Meteo cache 45p) ở Controls; Độ sáng Auto 1 chạm; 2 nốt móc đơn 2 bên Lyrics; Lọc Allowlist app quan trọng + hộp thoại chọn app; Vuốt trái/phải xóa thông báo khỏi hệ thống; Media Panel đồng bộ 100% màu album (xóa nút Controls, thay bằng `% pin máy` + dời `% pin tai nghe` lên hàng trên); trọn bộ Music Studio (Disk LRC Cache offline, Offset `±0.5s`, Lyrics 2 dòng, Heart/Like, đổi đa phiên `SPOTIFY ▾`, Sleep Timer fade-out 5s, chỉnh Glow & Marquee); Dark/Light/System 3 icon cạnh `EN\|VI`. |
| **Giai đoạn 13** | `v4.2.0` | `4.78 MB` | **IBM Plex Sans + 9-Zone Catppuccin Design System & Study Deep Focus**: Bộ font **IBM Plex Sans Variable** mặc định toàn App & Overlay (hỗ trợ chuẩn Việt/Đức + `tnum`, tùy chọn System Roboto); **Hệ 9 vùng màu ngữ nghĩa (`Z1–Z9`)** với 2 gói **Catppuccin Mocha / Latte** (mặc định) ↔ **Pastel Ocean** cổ điển (nền Expanded Mocha Crust `#11111B` hòa lỗ camera `#000000`, Media Panel giữ màu động theo bìa nhạc); **Pomodoro Study Mode** (`25/5`, `50/10`, Tùy chỉnh) tự ghép Split Island cùng đĩa Vinyl + **Focus Mute** chặn popup thông báo (giữ `P0_CALL`, đếm thông báo đã chặn); **Calendar Tuần tới (`W50 ↔ W51`) & Đếm ngược tiết học kế tiếp (`<= 2h`)** (`0%` polling nền); và **Quick Study Pin** chỉnh sửa trực tiếp ngay trên Island lẫn App. |
| **Giai đoạn 14** | `v4.3.0` | `4.90 MB` | **Feature-Complete & Pre-GitHub Polish**: Mở rộng **6 Bộ màu 9 vùng** (*Catppuccin, Pastel Ocean, Rosé Pine, Nord Arctic, Matcha Sage, Graphite Pro*); thêm **Tiếng Đức (`DE`)** chuẩn DIN 5008 + tuần `KW 50` (`EN \| VI \| DE`); **Banking Auto-Resume Timer** (`3p/5p/10p`); **Tùy biến 4 nút Quick Controls**; **Export/Import JSON (Android SAF — 0 quyền bộ nhớ)**; **3 chế độ Idle Pill** (`Mạng/Thời tiết/Đồng hồ`); **Thống kê phiên học Pomodoro trong ngày**; **Cảnh báo ngưỡng sạc pin (`80–100%`)**; **Quản lý Cache Lyrics & chạm chép lời**; **Icon dự phòng Media dạng Grayscale**; **Động cơ bắt quét NFC 4 tầng cho thẻ Visa/xe buýt T10 (`0đ`, không biên lai)** kèm hiệu ứng sóng radar NFC động; **Multi-OEM Auto-Cutout & `Build.MODEL`**; **Onboarding 3 bước**; và vệ sinh bảo mật hoàn chỉnh chuẩn bị cho cột mốc đóng gói lên GitHub **`v4.4.4`**. |
| **Giai đoạn 15** *(GitHub Flagship)* | **`v4.4.4`** | **`4.90 MB`** | **GitHub Public Flagship Edition (`ths04mdat/dynamic-island-android`)**: Tách `DynamicIslandOverlay.kt` thành **6 module chuyên biệt**, dọn sạch `0` cảnh báo Kotlin, bổ sung bộ **JUnit Unit Tests** tự động (100% pass), tạo **GitHub Actions CI & Auto-Release**, `MIT LICENSE`, `README.md` / `README.vi.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `SECURITY.md`, di chuyển 3 báo cáo vào `docs/` và đóng gói Git sạch kèm tag **`v4.4.4`**. |
| **Giai đoạn 16** *(Gate 1 — Bug Fixes)* | **`v4.4.5`** | **`5.41 MB`** | **Stability & Diagnostics**: Vá 7 lỗi cốt lõi (OPPO Clock `CATEGORY_ALARM`, Lyrics offline cache, `"mưa phùn"` Drizzle, CI signing, `Handler` MediaSession, dynamic camera offset clamp, `data_extraction_rules.xml`), thêm `IslandLogger` ring buffer 100 dòng ẩn PII và dọn 6.85 MB ảnh trùng. |
| **Giai đoạn 17** *(Gate 2 — Sync & Alarm)* | **`v4.5.0`** | **`5.52 MB`** | **Google Calendar 2 chiều, Dual-Engine Alarm & Resilience**: `WRITE_CALENDAR` + `CalendarContract.Events`/`Reminders`/`Colors` + RFC 5545 `DURATION` + fallback `ACTION_INSERT` + di chuyển 1 chạm lịch cũ; `SystemAlarmBridge` (`SET_ALARM`) + `NativeAlarmParser` mirror OPPO Clock lên P0; `HttpClientLite` (retry + circuit breaker 10p); lưu `lyricsOffsetMs` theo từng bài (`track_offsets.json`). |
| **Giai đoạn 18** *(Gate 3 — VN Daily)* | **`v4.6.0`** | **`5.55 MB`** | **VN Live Activities, Smart OTP & Banking Routines**: `VnLiveActivityParser` + `VnAndOtpOverlay` (Grab/GrabFood, Xanh SM, Be/beFood, ShopeeFood, Shopee); Smart OTP 1 chạm (`OtpNotificationParser`, `EXTRA_IS_SENSITIVE`, opt-in, tôn trọng App-Lock); `BankingAutomationReceiver` xác thực token 8 ký tự cho ColorOS Routines/Tasker. |
| **Giai đoạn 19** *(Gate 4 — 120Hz & OEM)* | **`v4.6.5`** | **`5.57 MB`** | **120Hz Stability, Baseline Profile & ColorOS 16 Resilience**: `@Immutable`/`@Stable` toàn bộ `IslandModels.kt` + `-PenableComposeReports=true`; ART Baseline Profile (`profileinstaller:1.4.1`, `baseline-prof.txt`); `OemCompatAdapter` circuit breaker cho Oplus Zoom Window & Bluetooth battery reflection. |
| **Giai đoạn 20** *(Gate 5 + Hotfix)* | **`v4.7.0` → `v4.7.1`** | **`5.59 MB`** | **Modular Core + Heads-Up Hotfix**: Manual DI `AppContainer`, State Machine thuần JVM `IslandStateEngine`, tách i18n thành 4 tệp (`IslandStrings/En/Vi/De`), `kotlinx-coroutines-test`, vá triệt để vòng lặp `heads_up = 0 -> 0` trong `SafeSettingsManager` & `PreferencesRepository` (**43/43 tests PASS**). *(Chi tiết vá lỗi xem [RELEASE_NOTES_v4.5_to_v4.7.1.md](RELEASE_NOTES_v4.5_to_v4.7.1.md))* |

---

## 9. Vận hành, Quy trình Build & Lộ trình Phát triển (`v4.1 → v5.0`)

### 9.1. Quy trình Build, Triển khai & Rollback Chuẩn (PowerShell)
```powershell
# 1. Biên dịch bản Release đã ký số + R8 Minify (~4.90 MB)
.\gradlew.bat assembleRelease --console=plain

# 2. Cài đặt trực tiếp lên thiết bị Android qua USB Debugging (giữ nguyên Auto-Rotate)
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1

# 3. (Dự phòng nhanh) Quay về bản v3.3.0 lưu trữ nếu muốn so sánh hoặc quay lui
powershell -ExecutionPolicy Bypass -File .\scripts\rollback_to_v3.3.0.ps1

# 4. (Tùy chọn 1 lần) Cấp quyền tắt banner gốc ColorOS (giữ nguyên sau khi tắt USB Debugging)
powershell -ExecutionPolicy Bypass -File .\scripts\grant_adb_optional.ps1

# 5. (Cứu hộ khẩn cấp) Khôi phục cài đặt gốc ColorOS
powershell -ExecutionPolicy Bypass -File .\scripts\restore_oppo_defaults.ps1
```
> *Lưu ý Banking-Safe*: Sau bước cài đặt bằng ADB, rút cáp USB và **tắt hẳn USB Debugging + Tùy chọn nhà phát triển** trên máy để VietinBank, Techcombank, Vietcombank và Green SM hoạt động bình thường.

### 9.2. Lộ trình Phát triển Bước Nhảy Tiếp Theo (`v4.1.0 → v5.0.0`)

Toàn bộ các bản nâng cấp tiếp theo phát triển trực tiếp trên nền tảng **Banking-Safe Dual-Mode `v4.0.0`** — lấy **Nghe nhạc** làm trục chính, **Học tập & Tập trung** làm trục phụ trợ, giữ nguyên kỷ luật **0% hao pin nền & 0 dependency nặng**:

| Giai đoạn | Hạng mục ưu tiên & Chi tiết kỹ thuật | Giá trị mang lại (User & Business) |
| :--- | :--- | :--- |
| **`v4.1.0`**<br>*(Music Studio)* | • **Disk LRC Cache bền vững**: Lưu file `.lrc` gọn trong `cacheDir/lyrics/` (tối đa ~100 bài, `<500 KB`) → bài hát nghe lặp lại hiện lời tức thì `0ms`, dùng tốt cả khi offline.<br>• **Chỉnh lệch nhịp Lyrics (`±0.5s`) & Chế độ 2 dòng tùy chọn**: Bù lệch nhạc remix/YouTube Music ngay trong panel; tùy chọn hiện thêm dòng kế tiếp mờ nhẹ bên dưới.<br>• **Nút Thả tim / Lưu bài hát (Heart/Like)**: Kích hoạt trực tiếp qua `PlaybackState.CustomAction` của Spotify (*Add/Remove from collection*) và YouTube Music (*Like*).<br>• **Bộ chuyển đổi Đa phiên Media**: Chạm vào nhãn nguồn (`SPOTIFY ▾`) để đổi nhanh giữa nhiều trình phát nhạc/podcast đang mở.<br>• **Sleep Timer Hẹn giờ tắt nhạc êm ái**: Hẹn `15 / 30 / 45 phút` hoặc *Hết bài này* kèm hiệu ứng giảm âm lượng dần (`fade-out`) trong 5 giây trước khi pause.<br>• **Tùy chỉnh độ sáng Ambient Glow & tốc độ Marquee** trong tab Style. | Nâng cấp trải nghiệm nghe nhạc cốt lõi lên tầm "mini-player hoàn hảo nhất trên Android" mà không tốn thêm pin hay dung lượng APK. |
| **`v4.2.0`**<br>*(Study & Deep Focus)* | • **Pomodoro Study Mode tích hợp (`25/5`, `50/10`, tùy chọn)**: Tự ghép đôi viên thuốc đếm ngược + bong bóng đĩa Vinyl xoay; hỗ trợ **Focus Mute** tự động hoãn toàn bộ thông báo mạng xã hội trong phiên học (chỉ giữ `P0_CALL`).<br>• **Calendar Next-Class Countdown & Tuần tới**: Hiện đồng hồ đếm ngược nhẹ đến tiết học/lịch thi sắp diễn ra trong 2 giờ tới (`0%` polling nền) + nút chuyển nhanh *Tuần này ↔ Tuần tới*.<br>• **Ghi chú nhanh 1 dòng (Quick Study Pin)**: Ghim công thức ngắn hoặc việc cần làm ngay trong tab Controls khi học bài. | Biến Dynamic Island thành trợ lý học tập thực thụ, giúp duy trì trạng thái tập trung sâu (Deep Work) cùng âm nhạc. |
| **`v4.3.0`**<br>*(Seamless Banking & Portability)* | • **Banking Auto-Resume Timer**: Khi bấm *Tạm ẩn Ngân hàng* (qua QS Tile hoặc Controls), cho phép chọn tự động bật lại sau `3 phút` / `5 phút` (hoặc bật thủ công) — không bao giờ quên bật lại Island sau khi chuyển khoản.<br>• **Export / Import toàn bộ cấu hình JSON (Android SAF)**: Sao lưu & khôi phục trọn bộ 6×2 profile Home/Lock, danh sách app Floating/Quick/Lock mà **không cần xin quyền đọc bộ nhớ**.<br>• **Tùy biến 4 nút Quick Controls**: Cho phép người dùng chọn 4 nút yêu thích nhất từ danh sách (*Đèn pin, Timer 5p, Pomodoro, Máy tính, Sleep Timer, Tạm ẩn Ngân hàng, Chụp màn hình, Khóa máy*). | Hoàn thiện độ tiện dụng hàng ngày với app ngân hàng VN và bảo vệ toàn bộ công sức tinh chỉnh khi nâng cấp hoặc đổi máy. |
| **`v4.4.0`**<br>*(Engineering Refactor & Quality Gate)* | • **Tách module `DynamicIslandOverlay.kt` (`2.591 LOC`)**: Tách gọn thành `MediaOverlay.kt`, `CallAndNotifOverlay.kt`, `SystemAlertsOverlay.kt`, `SplitBubbleOverlay.kt` dễ bảo trì & tăng tốc biên dịch tăng dần.<br>• **Khởi tạo Git Repository & Release Tags (`v3.3.0`, `v4.0.0`, ...)** kèm **GitHub Actions CI** tự động build & kiểm tra biên dịch.<br>• **Bộ JUnit Unit Tests**: Kiểm thử tự động máy trạng thái `IslandStateCoordinator` (ưu tiên P0–P4, Deferred Queue, Banking Pause), bộ phân tích `LyricsProvider` (LRC & làm sạch tiêu đề), và mở rộng sự kiện `CalendarAgendaProvider`. | Đặt nền móng kỹ thuật sạch, ngăn ngừa hồi quy (regression) khi mở rộng nhanh các tính năng mới. |
| **`v5.0.0`**<br>*(Multi-OEM & Public Ready)* | • **Preset Cutout tự động theo `Build.MODEL`**: Nhận diện & tối ưu sẵn vị trí camera cho **OPPO / OnePlus / Realme / Xiaomi / Samsung / Pixel**.<br>• **Onboarding tương tác 3 bước**: Hướng dẫn trực quan chọn chế độ *Banking-Safe* hay *Full Lockscreen*, cấp quyền & căn camera cho người dùng mới.<br>• **Sẵn sàng phát hành cộng đồng / Open-Core**: Tách rõ lõi miễn phí & bộ tính năng cao cấp nếu phân phối công khai trên GitHub Releases / Google Play. | Mở rộng từ công cụ cá nhân xuất sắc thành sản phẩm đạt chuẩn thương mại & phân phối đa thiết bị. |

---

## 10. Giá trị Hồ sơ Năng lực (Portfolio & Engineering Highlights)

Ngoài giá trị sử dụng cá nhân hàng ngày, **Dynamic Island Suite (`v4.0.0`)** là một dự án mẫu mực chứng minh năng lực toàn diện từ **Product Thinking → System-Level Android Engineering → UI/UX Craftsmanship**:
- **Làm chủ tầng sâu Android 15 & Kiến trúc Bảo mật thực chiến**: `WindowManager` Dual-Mode (`TYPE_APPLICATION_OVERLAY` qua Android 15 `WindowContext` + `TYPE_ACCESSIBILITY_OVERLAY`, `DisplayCutout`, `FLAG_SECURE`, dynamic `FLAG_WATCH_OUTSIDE_TOUCH`, `removeView()` triệt để), `TileService` Quick Settings, `MediaSessionManager` đa phiên, `NotificationListenerService` + `RemoteInput`, `DisplayManager`, `CameraManager`, `AudioManager` callbacks, và kỹ thuật reverse-verify hành vi OEM ColorOS 15 bằng `dumpsys` / ADB.
- **Tư duy Hiệu năng & Pin chuẩn Production**: Tối ưu thực chứng từ kiến trúc (ngủ Recomposer, tháo hẳn view khi rảnh/tạm ẩn, cô lập recomposition, Zero-Bloat `4.32 MB` R8 APK, không rò rỉ coroutine/mạng nền).
- **Tư duy Sản phẩm Lấy Người dùng Làm Trung tâm**: Liên tục lặp vòng phản hồi thực địa qua 17 phiên bản để vừa tinh lọc tối đa trải nghiệm nghe nhạc (Lyrics, Queue, Vinyl Spin, Marquee, Soft Controls) và chống phiền nhiễu (hoãn thông báo khi mở panel, tự đóng 10s, hiệu ứng Fluid Silk không bounce, bảng màu Pastel dịu mắt), vừa giải quyết triệt để rào cản thực tế của hệ sinh thái ngân hàng Việt Nam & Green SM bằng kiến trúc **Banking-Safe Dual-Mode**.
