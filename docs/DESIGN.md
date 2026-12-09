# Thiết Kế Ứng Dụng Dynamic Island cho OPPO A6 Pro 5G

> [!NOTE]
> Đây là **tài liệu Đặc tả Kiến trúc Gốc (Phase 0 — 2026-12-07)** định hình toàn bộ nền móng dự án cho **OPPO A6 Pro 5G (ColorOS / Android 15)**.  
> Dự án hiện đã tiến hóa thực tế lên phiên bản **`v4.0.0` (`versionCode = 40`, Banking-Safe Dual-Mode)** với `34 tệp Kotlin • 15.122 LOC • 4.32 MB Release APK`. Xem tài liệu hiện hành tại [PROJECT_MASTER_SUMMARY.md](PROJECT_MASTER_SUMMARY.md) và lịch sử chi tiết tại [PROJECT_HISTORY.md](PROJECT_HISTORY.md).

---

## 1. Đặc Tả Mục Tiêu & Tối Ưu Phần Cứng OPPO A6 Pro 5G

| Hạng mục | Thông số OPPO A6 Pro 5G | Định hướng thiết kế ứng dụng |
| :--- | :--- | :--- |
| **Màn hình** | AMOLED 6.57", FHD+ (~2372 × 1080), **120Hz** | Dùng nền đen tuyền `#000000` (tắt pixel hoàn toàn) hòa liền mạch vào lỗ camera; hoạt ảnh vật lý lò xo khóa nhịp 120Hz; tích hợp chống lưu ảnh (anti-burn-in). |
| **Camera trước** | **Nốt ruồi chính giữa (Centered Punch-Hole)** | Tự động lấy tọa độ từ `WindowInsets.displayCutout` làm gốc tâm `(cx, cy)` + công cụ hiệu chỉnh từng pixel (X, Y, Rộng, Cao, Bo góc). |
| **Pin & Sạc** | 6.500–7.000 mAh, **80W SuperVOOC** | Phát hiện trạng thái sạc nhanh (dòng/công suất qua `BatteryManager` & chuỗi thông báo hệ thống ColorOS) để hiển thị hiệu ứng tia sét xanh lá SuperVOOC. |
| **Hệ điều hành** | Android 15 / **ColorOS** | Hướng dẫn Onboarding riêng cho ColorOS: bật *Allow Restricted Settings*, *Auto-launch*, *Allow background activity*, khóa ứng dụng chống dọn RAM nền. |
| **Phân phối** | **APK cài cá nhân (Sideload)** | Tự do sử dụng `AccessibilityService` (`TYPE_ACCESSIBILITY_OVERLAY`) và `NotificationListenerService` mà không bị ràng buộc kiểm duyệt Play Store. |

---

## 2. Kiến Trúc Tổng Thể (System Architecture)

Ứng dụng xây dựng bằng **Native Android (Kotlin + Jetpack Compose)** theo mô hình **Event-Driven Plugin Architecture**: mọi nguồn dữ liệu (nhạc, thông báo, cuộc gọi, sạc pin, timer, tiện ích) đều phát ra một mô hình chuẩn hóa `IslandItem` đi qua **Bộ điều phối ưu tiên (Priority Coordinator)** trước khi vẽ lên lớp phủ `WindowManager`.

```mermaid
flowchart TD
    subgraph Sources["Nguồn Sự Kiện (Island Providers)"]
        P1["MediaProvider (MediaSessionManager)"]
        P2["NotificationProvider (NotificationListenerService)"]
        P3["CallProvider (Telecom / Notification CallStyle)"]
        P4["SystemStateProvider (Battery, Bluetooth, Ringer)"]
        P5["LiveActivityProvider (Timer, Stopwatch, Maps, Download)"]
        P6["QuickActionsProvider (Flashlight, Screenshot, NetSpeed, Sliders)"]
    end

    subgraph Core["Lõi Điều Phối (Island Core Engine)"]
        CTX["ContextGuard (Landscape/Fullscreen, Lockscreen, Blacklist)"]
        PQ["PriorityQueue & StateMachine (Hidden/Idle/Compact/Split/Expanded)"]
        CFG["Calibration & Preferences (DataStore)"]
        SAFE["SafeSettingsManager (Snapshot & Auto-Restore)"]
    end

    subgraph Overlay["Lớp Phủ Hiển Thị (AccessibilityService)"]
        WM["WindowManager (TYPE_ACCESSIBILITY_OVERLAY)"]
        COMP["ComposeOverlayView (120Hz Spring + Metaball/AGSL)"]
        GEST["GestureDetector (Tap, LongPress, Swipe L/R/Down)"]
    end

    subgraph AppUI["Giao Diện Cấu Hình (MainActivity - Compose)"]
        ONB["ColorOS Onboarding Wizard"]
        CAL["Live Punch-Hole Calibrator"]
        MOD["Module Settings & App Blacklist"]
        UNIN["Safe Uninstall & Restore Tool"]
    end

    Sources --> PQ
    CTX --> PQ
    CFG --> COMP
    PQ --> COMP
    COMP --> WM
    GEST --> PQ
    GEST --> Sources
    AppUI --> CFG
    AppUI --> SAFE
    SAFE -.->|"Khôi phục khi tắt/gỡ"| WM
```

### 2.1. Ngăn xếp công nghệ (Tech Stack)

- **Ngôn ngữ**: Kotlin 2.x + Coroutines + `StateFlow` / `SharedFlow`.
- **UI màn hình cấu hình**: Jetpack Compose (Material 3) + Navigation Compose.
- **UI lớp phủ Dynamic Island**: `ComposeView` gắn vào `WindowManager` với `LifecycleOwner` & `SavedStateRegistryOwner` tùy chỉnh bên trong `AccessibilityService`, kết hợp `AndroidView` / `Canvas` (và `RuntimeShader` AGSL của Android 13+) cho hiệu ứng **Metaball lỏng (Gooey Split/Merge)** và **Sóng nhạc 120Hz**.
- **Lưu trữ cấu hình**: Jetpack Proto/Preferences DataStore (nhẹ, bất đồng bộ, an toàn luồng).
- **DI**: Hilt (hoặc Koin nhẹ để giảm kích thước APK và thời gian khởi chạy lạnh).

---

## 3. Máy Trạng Thái & Hệ Thống Ưu Tiên (State Machine & Priority)

Vì app hỗ trợ đầy đủ **6 nhóm tính năng**, bộ điều phối sử dụng 5 bậc ưu tiên cố định để tránh chồng lấn giao diện:

| Bậc ưu tiên | Loại sự kiện | Hành vi hiển thị |
| :---: | :--- | :--- |
| **P0 (Khẩn cấp)** | Cuộc gọi đến / Đang đàm thoại | Luôn giành quyền hiển thị (kể cả khi xoay ngang); hiện nút Nghe / Từ chối hoặc đồng hồ cuộc gọi. |
| **P1 (Tức thời - Transient)** | Cắm sạc SuperVOOC, kết nối Bluetooth, đổi Chuông/Rung/Im lặng, thông báo mới đến | Bung ra trong **3–5 giây**, sau đó tự thu về hoạt động nền (P2/P3) hoặc ẩn. |
| **P2 (Hoạt động trực tiếp)** | Timer đếm ngược, Bấm giờ, Ghi âm, Chỉ đường Google Maps, Tiến trình tải file | Giữ trạng thái viên thuốc (Compact) hoặc tự tách sang bong bóng phụ khi có thêm P3. |
| **P3 (Đa phương tiện)** | Media đang phát (Spotify, YouTube Music, Zing MP3...) | Giữ viên thuốc (ảnh bìa trái + sóng nhạc phải); tự chuyển thành **Split Island** nếu chạy cùng P2. |
| **P4 (Nghỉ / Tiện ích)** | Trạng thái rảnh (Hidden hoặc Always-on Pill) & Quick Actions | Mặc định ẩn vào nốt ruồi; chạm vùng nốt ruồi bung khay **Quick Actions**. |

```mermaid
stateDiagram-v2
    [*] --> Hidden: "Mặc định khi rảnh"
    Hidden --> AlwaysOnPill: "Bật chế độ Luôn hiển thị"
    AlwaysOnPill --> Hidden: "Tắt chế độ Luôn hiển thị"

    Hidden --> TransientAlert: "Có sạc / Bluetooth / Thông báo mới"
    Hidden --> CompactSingle: "Bắt đầu 1 hoạt động (Nhạc / Timer)"
    Hidden --> Expanded: "Chạm vùng nốt ruồi (Quick Actions)"

    CompactSingle --> SplitDual: "Thêm hoạt động thứ 2 (Nhạc + Timer)"
    SplitDual --> CompactSingle: "Kết thúc 1 trong 2 hoạt động"

    CompactSingle --> Expanded: "Chạm ngắn / Vuốt xuống"
    SplitDual --> Expanded: "Chạm ngắn viên chính hoặc bong bóng phụ"
    TransientAlert --> Expanded: "Chạm ngắn (xem & trả lời nhanh)"
    TransientAlert --> CompactSingle: "Hết 3-5s (có hoạt động nền)"
    TransientAlert --> Hidden: "Hết 3-5s (không có hoạt động nền)"

    Expanded --> CompactSingle: "Chạm ra ngoài / Vuốt lên"
    Expanded --> Hidden: "Chạm ra ngoài (nếu là Quick Actions)"

    CompactSingle --> Hidden: "Vuốt ngang ẩn hoặc hoạt động kết thúc"
```

---

## 4. Thiết Kế Chi Tiết 6 Nhóm Tính Năng

### 4.1. Media Player (Nhạc & Video)
- **Nguồn dữ liệu**: `MediaSessionManager.getActiveSessions()` (thông qua `NotificationListenerService`), hỗ trợ Spotify, YouTube Music, Zing MP3, NhacCuaTui, SoundCloud, YouTube, TikTok...
- **Trạng thái Compact**: Ảnh bìa vuông bo góc bên trái nốt ruồi + sóng nhạc 4–6 cột động bên phải (lấy màu chủ đạo tự động bằng `androidx.palette` từ ảnh bìa album).
- **Trạng thái Expanded**: Ảnh bìa lớn, tên bài hát (marquee chạy chữ nếu dài), tên nghệ sĩ, thanh tua thời gian thực (Seekbar kéo trực tiếp gọi `transportControls.seekTo`), nút Lùi / Phát-Tạm dừng / Tiến, nút đổi thiết bị xuất âm thanh.

### 4.2. Thông Báo Thông Minh & Cuộc Gọi
- **Nguồn dữ liệu**: `NotificationListenerService` phân tích `StatusBarNotification`, lọc bỏ các nhóm thông báo rỗng/hệ thống ồn ào.
- **Nhắn tin (Zalo, Messenger, Telegram, SMS)**:
  - Compact/Transient: Icon app + tên người gửi + 1 dòng trích đoạn.
  - Expanded: Nội dung tin nhắn đầy đủ + nút hành động đọc trực tiếp từ `Notification.Action` (**Đánh dấu đã đọc**, **Trả lời nhanh** qua `RemoteInput` với ô nhập text ngay trong Island hoặc gửi nhanh các câu mẫu như *"Đang bận, gọi lại sau"*).
- **Cuộc gọi đến (Phone, Zalo Call, Messenger Call)**:
  - Nhận diện qua `Notification.CATEGORY_CALL` / `CallStyle`.
  - Hiện avatar, tên người gọi, nút **Nghe** (xanh lá) và **Từ chối** (đỏ) kích hoạt trực tiếp `PendingIntent` hành động của hệ thống.

### 4.3. Trạng Thái Hệ Thống Đặc Thù OPPO
- **Sạc pin & SuperVOOC 80W**:
  - Lắng nghe `ACTION_POWER_CONNECTED`, `ACTION_BATTERY_CHANGED`, đọc dòng điện (`BATTERY_PROPERTY_CURRENT_NOW`), điện áp (`EXTRA_VOLTAGE`) để tính công suất ước lượng (W) và nhận diện sạc nhanh SuperVOOC.
  - Hiệu ứng: Viên thuốc bung ra kèm **tia sét xanh lá đặc trưng OPPO**, % pin tăng động và nhãn `SuperVOOC` / `Sạc nhanh` / `Đang sạc` + công suất (W).
- **Tai nghe Bluetooth**:
  - Lắng nghe `BluetoothDevice.ACTION_ACL_CONNECTED` + `BluetoothHeadset` / phản chiếu trường `EXTRA_BATTERY_LEVEL` (nếu tai nghe hỗ trợ) để hiện hình tai nghe xoay nhẹ + vòng tròn % pin.
- **Chuyển chế độ âm thanh**:
  - Lắng nghe `AudioManager.RINGER_MODE_CHANGED_ACTION` hiển thị hiệu ứng rung lắc chuông (Chuông / Rung / Im lặng).

### 4.4. Live Activities (Hoạt Động Trực Tiếp)
- **Timer / Đồng hồ bấm giờ / Ghi âm**:
  - **Tích hợp 2 nguồn**: (1) Bắt thông báo đang chạy từ app Đồng hồ / Ghi âm gốc của OPPO (đọc `Chronometer` / `when` & `usesChronometer`), VÀ (2) cung cấp sẵn **Bộ đếm ngược / Bấm giờ nội bộ** ngay trong Quick Actions để luôn hoạt động chuẩn xác 100% từng giây.
- **Chỉ đường Google Maps**:
  - Phân tích thông báo điều hướng của `com.google.android.apps.maps` (trích xuất biểu tượng mũi tên rẽ + khoảng cách + tên đường) để hiển thị mũi tên rẽ gọn ở Compact và chỉ dẫn đầy đủ ở Expanded.
- **Tiến trình tải xuống (Download Progress)**:
  - Đọc `EXTRA_PROGRESS` và `EXTRA_PROGRESS_MAX` từ các thông báo tải file (Chrome, Play Store, Telegram...) hiển thị vòng tròn tiến độ % bên phải nốt ruồi.

### 4.5. Đa Nhiệm Split Island (Viên Thuốc + Bong Bóng Tách)
- Khi có **2 hoạt động đồng thời** (ví dụ: Spotify + Timer hoặc Google Maps + Ghi âm):
  - **Viên thuốc chính (Center Pill)**: Bao quanh nốt ruồi, hiển thị hoạt động ưu tiên cao hơn.
  - **Bong bóng tròn phụ (Detached Circle)**: Tách mượt sang bên phải (hoặc trái) cách viên chính ~8dp, hiển thị biểu tượng/vòng tiến độ của hoạt động thứ 2.
- **Hiệu ứng tách/gộp lỏng (Metaball / Gooey)**:
  - Trên Android 13–15 của OPPO A6 Pro 5G, sử dụng **AGSL `RuntimeShader` (RenderEffect)** tạo hiệu ứng cầu nối lỏng (alpha-threshold blur) khi bong bóng tách ra hoặc nhập lại vào viên thuốc ở 120fps.
- **Tương tác**: Chạm bong bóng phụ để mở rộng trực tiếp hoạt động phụ hoặc vuốt để hoán đổi vị trí chính ↔ phụ.

### 4.6. Tiện Ích Truy Cập Nhanh (Quick Actions)
- Gọi nhanh bằng cách **chạm vào vùng nốt ruồi khi rảnh** (hoặc vuốt sang trang Quick Actions).
- Gồm 2 hàng điều khiển gọn gàng:
  - **Hàng nút nhanh**: Bật/tắt **Đèn pin** (`CameraManager.setTorchMode`), **Chụp ảnh màn hình** (`AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT`), **Đếm ngược nhanh** (1p / 5p / 15p), **Khóa màn hình** (`GLOBAL_ACTION_LOCK_SCREEN`).
  - **Thông số & Thanh trượt**: Hiển thị **Tốc độ mạng 5G/Wi-Fi trực tiếp** (`TrafficStats`), thanh trượt **Âm lượng Media** (`AudioManager`) và **Độ sáng màn hình** (`Settings.System.SCREEN_BRIGHTNESS`).

---

## 5. Thiết Kế UI/UX, Cử Chỉ & Ngữ Cảnh

### 5.1. Phong cách thị giác & Vật lý 120Hz
- **Màu nền**: Đen tuyền `#000000` kết hợp bo góc liên tục (Squircle / RoundedCornerShape với bán kính biến thiên động theo trạng thái).
- **Chuyển động vật lý**: Dùng `SpringSpec` có độ nảy tinh tế (`dampingRatio = 0.72f`, `stiffness = 380f` khi mở rộng; `dampingRatio = 0.85f` khi thu gọn) bám sát màn hình 120Hz.
- **Viền sáng tùy chọn (Adaptive Glow Border)**: Đường viền siêu mảnh `1dp` phát sáng nhẹ đổi màu theo màu chủ đạo của ảnh bìa nhạc, màu icon app thông báo, hoặc xanh lá ngọc khi sạc SuperVOOC (có công tắc tắt/mở).
- **Chống Burn-in AMOLED**: Khi người dùng bật chế độ *"Luôn hiển thị viên thuốc"*, dịch chuyển vi mô nội dung hiển thị (pixel-shift 1–2px mỗi 3 phút) và tự động giảm độ sáng nội dung tĩnh sau 15 giây.

### 5.2. Bảng Cử Chỉ Tương Tác (Gestures)

| Cử chỉ | Chế độ mặc định (Tối ưu 1 tay Android) | Chế độ "Chuẩn iOS" (Bật trong Cài đặt) |
| :--- | :--- | :--- |
| **Chạm ngắn (Tap)** | Bung **Panel mở rộng (Expanded)** (hoặc gọi Quick Actions khi rảnh) | Mở trực tiếp **ứng dụng gốc** |
| **Nhấn giữ (Long Press)** | Mở trực tiếp **ứng dụng gốc** | Bung **Panel mở rộng (Expanded)** |
| **Vuốt xuống (Swipe Down)** | Bung **Panel mở rộng (Expanded)** | Bung **Panel mở rộng (Expanded)** |
| **Vuốt trái / phải** | Ẩn tạm thông báo / Chuyển vòng qua các hoạt động đang chạy | Ẩn tạm thông báo / Chuyển vòng qua các hoạt động đang chạy |
| **Chạm ra ngoài / Vuốt lên** | Thu gọn từ Expanded về Compact / Hidden | Thu gọn từ Expanded về Compact / Hidden |

### 5.3. Xử Lý Ngữ Cảnh (Context Awareness)

1. **Xoay ngang & Chơi game / Xem video toàn màn hình**:
   - Lắng nghe `Configuration.ORIENTATION_LANDSCAPE` và cờ `WindowInsets` toàn màn hình.
   - Tự động ẩn hoàn toàn Island để không che nút game hay video — **ngoại trừ P0 (Cuộc gọi đến)** sẽ hiện dạng viên thuốc thu nhỏ gọn ở giữa mép trên màn hình ngang.
2. **Màn hình khóa (Lockscreen) & Bảo mật**:
   - Kiểm tra `KeyguardManager.isKeyguardLocked`.
   - Khi máy đang khóa: vẫn cho hiển thị **Media Player**, **Timer**, **Sạc pin**, nhưng **ẩn nội dung chi tiết tin nhắn** (chỉ hiện icon app + *"Tin nhắn mới — Mở khóa để xem"*). Ngay khi mở khóa bằng vân tay dưới màn hình của OPPO A6 Pro 5G, nội dung tự động hiển thị lại.
3. **Danh sách đen ứng dụng (Per-App Blacklist)**:
   - Cho phép người dùng tick chọn các ứng dụng không muốn hiện Island (ví dụ: app ngân hàng, camera, game cụ thể). Phát hiện app đang mở qua `AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED`.

---

## 6. Tối Ưu Đặc Thù ColorOS & Cơ Chế Khôi Phục An Toàn (Safe Restore)

### 6.1. Xử lý trùng lặp thông báo Heads-up & Khôi phục nguyên trạng khi gỡ APK

> [!IMPORTANT]
> **Ràng buộc nền tảng Android**: Khi người dùng gỡ cài đặt một ứng dụng trực tiếp từ màn hình chính/Settings, Android sẽ chấm dứt tiến trình của ứng dụng đó ngay lập tức — **ứng dụng không thể tự chạy code trong lúc đang bị gỡ**. Do đó, tính năng khôi phục nguyên trạng cài đặt gốc cần cơ chế bảo vệ đa lớp.

App hỗ trợ **2 chế độ hoạt động**:
- **Chế độ Tiêu chuẩn (Không cần ADB)**: Chạy đầy đủ 100% tính năng qua quyền Android tiêu chuẩn. App cung cấp màn hình hướng dẫn 1 chạm để người dùng tự tắt Banner cho từng app muốn chuyển hẳn sang Dynamic Island (hoặc tắt Live Alerts gốc trong Cài đặt ColorOS).
- **Chế độ Nâng cao (Tùy chọn cấp ADB 1 lần)**:
  - Người dùng chạy 1 lệnh duy nhất từ PC:
    `adb shell pm grant <package_name> android.permission.WRITE_SECURE_SETTINGS`
  - Khi bật công tắc **"Tắt thông báo nổi hệ thống"**, `SafeSettingsManager` sẽ:
    1. **Snapshot** giá trị gốc của `Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED` (mặc định là `1`) vào DataStore.
    2. Đặt giá trị về `0` để ColorOS không hiện banner trùng lặp với Dynamic Island.
  - **Cơ chế Khôi phục nguyên trạng 3 lớp (3-Layer Safe Restore)**:
    1. **Tự động khôi phục khi tắt công tắc / tắt dịch vụ**: Bất cứ khi nào người dùng tắt công tắc tổng trong app, tắt mục "Tắt thông báo nổi hệ thống", hoặc hệ thống gọi `AccessibilityService.onUnbind()` / `onDestroy()`, app lập tức ghi lại `heads_up_notifications_enabled = 1`.
    2. **Nút "Gỡ cài đặt an toàn (Khôi phục & Gỡ APK)" ngay trong ứng dụng**: Người dùng bấm 1 nút → app khôi phục toàn bộ `Settings.Global` / `Settings.Secure` về đúng snapshot gốc → xác nhận đọc lại bằng `1` → tự động mở hộp thoại gỡ cài đặt Android (`Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))`).
    3. **Script khôi phục dự phòng (Emergency Fallback)**: Kèm file `restore_oppo_defaults.ps1` (và hiển thị lệnh ADB 1 dòng trong app) để khôi phục lập tức trong trường hợp người dùng lỡ gỡ APK trực tiếp ngoài màn hình chính mà quên tắt dịch vụ trước.

### 6.2. Onboarding Checklist dành riêng cho ColorOS (OPPO A6 Pro 5G)

Màn hình thiết lập lần đầu sẽ hiển thị tiến trình kiểm tra trực quan (mỗi bước có nút mở thẳng đúng mục Cài đặt trên ColorOS):
1. **Mở khóa Cài đặt bị hạn chế (Android 13–15 Sideload)**: Mở thẳng `ACTION_APPLICATION_DETAILS_SETTINGS` kèm minh họa chạm dấu 3 chấm góc phải → *"Cho phép cài đặt bị hạn chế"*.
2. **Bật Dịch vụ Trợ năng (Accessibility Overlay)**: Mở `ACTION_ACCESSIBILITY_SETTINGS`.
3. **Cấp quyền Đọc thông báo (Notification Listener)**: Mở `ACTION_NOTIFICATION_LISTENER_SETTINGS`.
4. **Giữ app sống bền bỉ trên ColorOS**:
   - Bỏ tối ưu hóa pin (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`).
   - Hướng dẫn bật **Tự khởi chạy (Auto-launch)** và **Cho phép hoạt động nền** trong *Thông tin ứng dụng → Mức sử dụng pin* của ColorOS + **Khóa ứng dụng trong Đa nhiệm (Recents Lock)**.
5. **Hiệu chỉnh Camera Nốt Ruồi trực tiếp (Live Calibrator)**:
   - Tự động nhận diện `displayCutout` của OPPO A6 Pro 5G, cho phép kéo thanh trượt tinh chỉnh `X / Y / Rộng / Cao` trong khi nhìn trực tiếp viên thuốc ôm sát camera thật.

---

## 7. Cấu Trúc Dự Án Đề Xuất (`dynamic-island-android`)

```text
dynamic-island-android/
├── app\
│   └── src\main\
│       ├── java\com\oppo\dynamicisland\
│       │   ├── core\
│       │   │   ├── model\          # IslandItem, PriorityTier, IslandUiState
│       │   │   ├── coordinator\    # IslandStateCoordinator, PriorityQueue, SplitLogic
│       │   │   ├── context\        # ContextGuard (Orientation, Lockscreen, Blacklist)
│       │   │   └── settings\       # PreferencesRepo, SafeSettingsManager
│       │   ├── service\
│       │   │   ├── IslandAccessibilityService.kt   # TYPE_ACCESSIBILITY_OVERLAY host
│       │   │   ├── IslandNotificationService.kt    # NotificationListener + MediaSession
│       │   │   └── SystemEventReceiver.kt          # Charging/SuperVOOC, Bluetooth, Ringer
│       │   ├── providers\
│       │   │   ├── media\          # MediaProvider + AudioVisualizer + AlbumPalette
│       │   │   ├── notification\   # MessageProvider + QuickReply + CallProvider
│       │   │   ├── system\         # SuperVoocDetector, BluetoothProvider, RingerProvider
│       │   │   ├── live\           # TimerEngine, MapsNavParser, DownloadParser
│       │   │   └── tools\          # QuickActions (Torch, Screenshot, NetSpeed, Sliders)
│       │   └── ui\
│       │       ├── overlay\        # DynamicIslandRoot, MetaballLayer (AGSL), Compact/Split/Expanded UI
│       │       ├── calibration\    # Live Punch-Hole Calibrator + Cutout Detector
│       │       ├── onboarding\     # ColorOS Setup Checklist
│       │       └── settings\       # Module toggles, Blacklist, ADB & Safe Uninstall screen
│       └── res\xml\
│           └── accessibility_service_config.xml
├── scripts\
│   ├── grant_adb_optional.ps1      # Script tùy chọn cấp WRITE_SECURE_SETTINGS
│   └── restore_oppo_defaults.ps1   # Script khôi phục khẩn cấp cài đặt gốc ColorOS
└── DESIGN.md
```

---

## 8. Lộ Trình Triển Khai Theo Giai Đoạn (Phased Implementation)

> [!TIP]
> Triển khai theo từng pha giúp bạn sớm có file APK cài thực tế lên **OPPO A6 Pro 5G** để kiểm tra độ khớp camera nốt ruồi và độ mượt 120Hz ngay từ Phase 1.

- **Phase 1 — Nền tảng & MVP chạy thực tế trên OPPO A6 Pro 5G**:
  - Khởi tạo dự án Kotlin + Jetpack Compose + Gradle (minSdk 31 / targetSdk 35).
  - `IslandAccessibilityService` (`TYPE_ACCESSIBILITY_OVERLAY`) + `ComposeOverlayView` với hoạt ảnh lò xo 120Hz.
  - Màn hình **Onboarding ColorOS** + **Live Punch-Hole Calibrator** tự đọc `DisplayCutout`.
  - Module đầu tiên: **Trạng thái Sạc pin (SuperVOOC) / Bluetooth / Chuông-Rung** + **Media Player** cơ bản.
- **Phase 2 — Thông báo thông minh, Cuộc gọi & Safe Restore**:
  - `IslandNotificationService`: pop-up thông báo Zalo/Messenger/SMS, Trả lời nhanh (`RemoteInput`), Cuộc gọi đến (`CallStyle`).
  - `ContextGuard`: ẩn khi xoay ngang/chơi game, che nội dung trên màn hình khóa, danh sách đen ứng dụng.
  - `SafeSettingsManager`: Chế độ ADB tùy chọn tắt Heads-up gốc + nút **Gỡ cài đặt an toàn** + script PowerShell khôi phục.
- **Phase 3 — Live Activities & Đa nhiệm Split Island (Metaball)**:
  - Bộ đếm ngược / Bấm giờ nội bộ + bắt đồng hồ/ghi âm hệ thống + parser Google Maps & tiến trình tải xuống.
  - Cơ chế **Split Island** (viên thuốc chính + bong bóng phụ) với hiệu ứng tách/gộp lỏng **AGSL Shader** 120fps.
- **Phase 4 — Quick Actions, Viền sáng thích ứng & Tinh chỉnh hoàn thiện**:
  - Khay **Quick Actions** (Đèn pin, Chụp màn hình, Tốc độ mạng 5G/Wi-Fi, thanh trượt Âm lượng/Độ sáng).
  - Viền sáng thích ứng màu album/app, chống burn-in AMOLED cho chế độ Always-on Pill, tối ưu mức tiêu thụ pin nền.

---

## 9. Đối Chiếu Thiết Kế Gốc (Phase 0) vs Kiến Trúc Thực Tế (`v4.0.0`) & Định Hướng Tiếp Theo

Quá trình triển khai thực địa trên **OPPO A6 Pro 5G (`CPH2781`)** đã xác minh, tinh gọn và nâng cấp nhiều quyết định ban đầu trong bản thiết kế gốc:

| Hạng mục trong `DESIGN.md` (Phase 0) | Thực tế đã hoàn thiện tại `v4.0.0` | Lý do kỹ thuật & trải nghiệm |
| :--- | :--- | :--- |
| **DI bằng Hilt / Koin** | **Zero-Bloat Manual Singleton** (`DynamicIslandApp`) | Giảm độ phức tạp & giữ APK Release siêu nhẹ (`4.32 MB`), 0 overhead khởi chạy lạnh. |
| **Chỉ dùng `AccessibilityService` làm Host duy nhất** | **Dual-Mode Architecture (`OverlayWindowHost`)**: Mặc định **Banking-Safe (`TYPE_APPLICATION_OVERLAY` + Android 15 `WindowContext`)**, tùy chọn **Full Lockscreen (`Accessibility`)** | Tương thích trực tiếp app ngân hàng VN (**VietinBank, Techcombank, Vietcombank**) & **Green SM** vốn chặn `AccessibilityService`; kèm **ColorOS Quick Settings Tile** & `removeView()` triệt để. |
| **AGSL Shader cho Metaball & Sóng nhạc 120fps** | **Canvas Quadratic Metaball + PowerMode-gated Visualizer/Vinyl (`5.5–30fps`) + Static GPU Ambient Glow** | Giảm 6.5x–22x khung hình GPU nền, ngủ sâu Recomposer khi tắt màn → siêu tiết kiệm pin AMOLED. |
| **Vật lý lò xo nảy (`damping = 0.72`)** | **Fluid Silk Easing (`CubicBezier(0.22, 1, 0.36, 1)`) + `damping = 0.96`** | Loại bỏ overshoot/bounce gắt khi bung panel; hiệu ứng vuốt vòng tròn parallax êm mắt hơn. |
| **Media Player cơ bản** | **Music Deluxe**: Multi-Session chấm điểm (chống GMS Cast), **Live Synced Lyrics 1 dòng (LRCLIB)**, **Play Queue tương tác (Spotify/YT Music)**, nút mềm Spotify/YTM, Marquee, bong bóng đĩa Vinyl xoay, Fallback icon app cho bài local. | Tập trung tối đa vào mục tiêu cốt lõi của dự án: nâng cao trải nghiệm nghe nhạc cá nhân. |
| **2 trang Quick Actions** | **3 trang lặp vòng tròn**: Controls (tự thích ứng Banking-Safe) • Quick Apps (8 app) • **Google Calendar (Ngày & Tuần)** + **Cửa sổ nổi ColorOS (`windowingMode = 100`)** + Hoãn thông báo khi mở panel + Auto-Collapse 10s. | Phục vụ học tập & đa nhiệm không ngắt quãng ngay trên màn hình chính. |
| **Định hướng tiếp theo (`v4.1 → v5.0`)** | **Music Studio** (Disk LRC Cache + Offset + Heart/Like + Sleep Timer) → **Study Focus** (Pomodoro 25/5 + Focus Mute) → **Banking Auto-Resume + JSON Export/Import + Tùy biến 4 nút Controls** → **Refactor Modular + Unit Tests + Git CI + Multi-OEM `v5.0`**. | Chi tiết đầy đủ tại mục **9.2** của [PROJECT_MASTER_SUMMARY.md](PROJECT_MASTER_SUMMARY.md). |
