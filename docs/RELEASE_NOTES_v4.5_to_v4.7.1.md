# Ghi Chú Kỹ Thuật & Cẩm Nang Vá Lỗi Chi Tiết (`v4.5.0 → v4.7.1`)

> **Mục đích tài liệu**: Lưu trữ đầy đủ mọi tính năng mới, kiến trúc, tệp mã nguồn, hàm/lớp cốt lõi, khóa DataStore, quyền Android, bất biến thiết kế (invariants) và bản đồ truy vết triệu chứng → điểm sửa cho toàn bộ chuỗi phát hành **`v4.5.0 → v4.7.1`** trên **OPPO A6 Pro 5G (`CPH2781`, Android 15 / ColorOS 15)**.  
> **Định danh bất biến**: `applicationId = "io.personal.dynamicisland"` • `namespace = "com.oppo.dynamicisland"` (TUYỆT ĐỐI không đổi để không làm mất quyền Notification Access / Accessibility / QS Tile khi cài đè).  
> **Khóa ký số cố định**: `keystore/personal-release.jks` (cấu hình trong `signing.properties`, gitignored) — cài đè mọi bản mới qua `scripts\install_to_oppo.ps1` (`adb install -r -d`) giữ nguyên 100% dữ liệu & quyền ADB.

---

## 0. Bản Đồ Phát Hành & Commit (`v4.5.0 → v4.7.1`)

*(Nền tảng trước đó: **`v4.4.5`** — `versionCode = 45`, commit `f3a7eed` — đã bổ sung `IslandLogger` ring buffer 100 dòng ẩn PII và vá 7 lỗi nền từ Gate 1: tách `CATEGORY_ALARM` khỏi Stopwatch, sửa bẫy cache offline của Lyrics, sửa nhận diện `"mưa phùn"` trước `"mưa"`, ký CI release, gắn `Handler(Looper.getMainLooper())` cho MediaSession, mở giới hạn lệch camera `±40dp`, thêm `data_extraction_rules.xml`.)*

| Phiên bản | `versionCode` | Commit | Chủ đề chính | Files thay đổi | Unit Tests |
| :--- | :---: | :---: | :--- | :---: | :---: |
| **`v4.5.0`** | `46` | `7599a3f` | **Gate 2**: Đồng bộ 2 chiều Google Calendar, Báo thức Dual-Engine + Mirror OPPO Clock P0, `HttpClientLite`, lưu `lyricsOffsetMs` theo bài | 25 files (`+2118 / -149`) | `28` PASS |
| **`v4.6.0`** | `47` | `daacf4a` | **Gate 3**: VN Live Activities (Grab/Xanh SM/Be/ShopeeFood/Shopee), Smart OTP 1 chạm, Banking Auto-Pause Routines | 19 files (`+1145 / -2`) | `31` PASS |
| **`v4.6.5`** | `48` | `61187ca` | **Gate 4**: `@Immutable`/`@Stable` 120Hz Compose, ART Baseline Profile, `OemCompatAdapter` chống vỡ ColorOS 16+ | 8 files (`+211 / -23`) | `32` PASS |
| **`v4.7.0`** | `49` | `1d7b58b` | **Gate 5**: Manual DI `AppContainer`, State Machine thuần JVM `IslandStateEngine`, tách i18n thành 4 tệp, mở rộng Coroutines test | 12 files (`+2483 / -1955`) | `42` PASS |
| **`v4.7.1`** | `50` | `501c575` | **Hotfix**: Vá vòng lặp `heads_up_notifications_enabled = 0 -> 0` trong `SafeSettingsManager` & `PreferencesRepository` | 6 files (`+58 / -19`) | **`43` PASS** |

---

## 1. Chi Tiết `v4.5.0` (`versionCode = 46`, Commit `7599a3f`) — Gate 2

### 1.1. Đồng bộ 2 chiều Google Calendar (`WRITE_CALENDAR` + Fallback `ACTION_INSERT`)
- **Mục tiêu**: Nút `+` trên bảng Lịch của Dynamic Island ghi, sửa và xóa sự kiện trực tiếp vào Google Calendar (tự đồng bộ đám mây qua Android SyncAdapter, **0 OAuth, 0 thư viện ngoài**).
- **Quyền bổ sung (`app/src/main/AndroidManifest.xml`)**:
  - `android.permission.WRITE_CALENDAR` (yêu cầu đồng thời cùng `READ_CALENDAR` trong `MainActivity.kt`).
- **Khóa DataStore mới (`core/settings/PreferencesRepository.kt`)**:
  - `Keys.DEFAULT_WRITE_CALENDAR_ID` (`default_write_calendar_id`, mặc định `-1L` → ưu tiên lịch chính `isPrimary` thuộc tài khoản `com.google`).
- **Tệp & hàm cốt lõi**:
  - `providers/calendar/CalendarAgendaProvider.kt`:
    - `hasWriteCalendarPermission()`
    - `getWritableCalendars()`: truy vấn `CalendarContract.Calendars.CONTENT_URI` với điều kiện `CALENDAR_ACCESS_LEVEL >= CAL_ACCESS_CONTRIBUTOR AND VISIBLE = 1`, sắp xếp ưu tiên `isPrimary` → `accountType == "com.google"` → tên hiển thị.
    - `insertSystemEvent(input: SystemCalendarEventInput)`: chèn vào `CalendarContract.Events.CONTENT_URI` + gọi `insertEventReminder(eventId, reminderMinutes)` vào `CalendarContract.Reminders` (`Off / 15m / 30m / 1h`).
    - `updateSystemEvent(eventId, input)` và `deleteSystemEvent(eventId)`.
    - `readSystemEventForEdit(eventId)` → `SystemEventEditDraft` (dùng khi bấm sửa sự kiện hệ thống).
    - `resolveCalendarColorKey(accountName, accountType, preferredArgb)`: ánh xạ màu gần nhất theo khoảng cách RGB trong bảng `CalendarContract.Colors` của tài khoản Google.
    - `buildFallbackInsertIntent(input)`: fallback **không cần quyền** qua `Intent.ACTION_INSERT` mở thẳng ứng dụng Google Calendar đã điền sẵn tiêu đề/thời gian/địa điểm/RRULE.
    - **Bất biến RFC 5545 quan trọng**: Khi có `RRULE` (lặp hằng ngày/tuần), Android CalendarProvider **bắt buộc dùng `DURATION = "PT${safeDurationMin}M"` và để `DTEND = null`** (không được điền đồng thời `RRULE` và `DTEND`, nếu không Provider sẽ ném lỗi hoặc từ chối đồng bộ).
  - `ui/QuickCalendarEventDialog.kt`:
    - Chọn lịch đích (Google Calendar picker), chọn nhắc nhở (`Off / 15m / 30m / 1h`), hỗ trợ sửa/xóa cả sự kiện Google Calendar lẫn sự kiện cục bộ cũ.
    - **Banner Di chuyển 1 chạm (1-Tap Legacy Migration)**: Hiện khi vẫn còn `customCalendarEvents` cục bộ từ `v4.4.4`, gọi `coordinator.migrateLegacyCalendarEventsToGoogle(targetCalId)` để đẩy toàn bộ sang Google Calendar rồi dọn bản cục bộ.
  - `core/coordinator/IslandStateCoordinator.kt`:
    - `saveSystemCalendarEvent(input, editEventId)`, `deleteSystemCalendarEvent(eventId)`, `migrateLegacyCalendarEventsToGoogle(targetCalendarId)` → tự gọi `refreshCalendarToday()` sau khi ghi.
  - `ui/MainActivity.kt` & `ui/MainScreen.kt`:
    - Truyền `editSystemCalendarEventId` & `calendarPermRevision` để dialog cập nhật ngay sau khi người dùng cấp `WRITE_CALENDAR`.
- **Điểm kiểm tra khi có lỗi**:
  - Không thấy lịch Google để chọn → kiểm tra `CalendarAgendaProvider.getWritableCalendars()` (lịch phải `VISIBLE = 1` và đã bật đồng bộ trong app Google Calendar).
  - Lịch lặp không lưu được hoặc bị lệch giờ → kiểm tra `repeatToRrule()`, `computeEventWindowMillis()` và nhánh `RRULE` + `DURATION` trong `insertSystemEvent` / `updateSystemEvent`.
  - Màu sự kiện không khớp trên Google Calendar web → kiểm tra `resolveCalendarColorKey()` (Google chỉ chấp nhận các `COLOR_KEY` có sẵn trong `CalendarContract.Colors`).

---

### 1.2. Báo thức Dual-Engine + Mirror Báo Thức Gốc OPPO Clock lên P0 Island
- **Mục tiêu**: Kết hợp độ tin cậy tuyệt đối của Đồng hồ hệ thống ColorOS (kêu được kể cả khi tắt nguồn hoặc bị dọn RAM) với hiệu ứng báo thức P0 trực quan của Dynamic Island.
- **Quyền bổ sung (`AndroidManifest.xml`)**:
  - `com.android.alarm.permission.SET_ALARM`.
- **Khóa DataStore mới (`PreferencesRepository.kt`)**:
  - `Keys.ALARM_SAVE_TO_SYSTEM_CLOCK` (`alarm_save_to_system_clock`, mặc định `true` — ưu tiên lưu vào Đồng hồ hệ thống).
- **Model mở rộng (`core/model/IslandModels.kt`)**:
  - `AlarmRingingIslandItem`: thêm `notificationKey: String? = null` và `sourcePackage: String = ""` để phân biệt báo thức nội bộ (tự phát nhạc qua `IslandAlarmRingingService`) với báo thức gốc OPPO/Google Clock được mirror.
  - `IslandUiState`: thêm `nextSystemAlarmTriggerMs: Long? = null`.
- **Tệp & hàm cốt lõi**:
  - `providers/alarm/SystemAlarmBridge.kt`:
    - `repeatMaskToCalendarDays(mask)`: chuyển bitmask 7 ngày (`bit 0 = T2 .. bit 6 = CN`) sang `ArrayList<Int>` (`Calendar.MONDAY .. Calendar.SUNDAY`).
    - `createSystemAlarm(...)`: bắn `AlarmClock.ACTION_SET_ALARM` (`EXTRA_SKIP_UI = true`).
    - `openSystemClockAlarms(context)`: mở nhanh danh sách báo thức hệ thống qua `AlarmClock.ACTION_SHOW_ALARMS`.
    - `readNextSystemAlarmTriggerMs(context)`: đọc `AlarmManager.nextAlarmClock.triggerTime` (0 quyền đặc biệt) → hiển thị badge giờ báo thức kế tiếp trên header Lịch và nút Báo thức trong `ExpandedQuickPanel.kt`.
  - `providers/notification/NativeAlarmParser.kt` (thuần JVM):
    - `KNOWN_CLOCK_PACKAGES`: `com.coloros.alarmclock`, `com.oplus.alarmclock`, `com.oneplus.deskclock`, `com.google.android.deskclock`, `com.sec.android.app.clockpackage`, `com.android.deskclock`, `com.miui.clock`, `com.asus.deskclock` (cộng khớp hậu tố `alarmclock`/`deskclock`).
    - `isActivelyRingingAlarm(...)`: chỉ nhận diện **báo thức đang reo thật** (`CATEGORY_ALARM` hoặc package đồng hồ có `fullScreenIntent`), **chặn hoàn toàn** thông báo `"báo thức sắp"`, `"sắp reo"`, `"bị nhỡ"`, `"đã hoãn đến"`, `"upcoming"`, `"missed"`, `"snoozed until"` (khi không có `fullScreenIntent`).
    - `classifyAlarmActions(actionTitles)`: ánh xạ chỉ số nút `(dismissIdx, snoozeIdx)` theo từ khóa đa ngôn ngữ EN/VI/DE (`tắt/dừng/bỏ qua/dismiss/stop` vs `báo lại/nhắc lại/hoãn/snooze/+5/+10`) kèm fallback thông minh khi chỉ có 1 hoặc 2 nút.
  - `providers/notification/NotificationActionStore.kt`:
    - Lưu thêm `alarmDismissAction` & `alarmSnoozeAction` trong `StoredNotificationActions`.
  - `service/IslandNotificationService.kt`:
    - `tryHandleNativeSystemAlarm(sbn, notification, extras)` chạy ở bước `2.5` (trước Wallet và Live Activity), lưu `activeNativeAlarmKeys` và gọi `coordinator.onNativeSystemAlarmRinging(...)`. Khi thông báo biến mất ở `onNotificationRemoved`, gọi `coordinator.onNativeSystemAlarmRemoved(key)`.
  - `core/coordinator/IslandStateCoordinator.kt`:
    - `dismissActiveAlarm()` & `snoozeActiveAlarm()`: nếu `item.notificationKey != null` → kích hoạt `PendingIntent` gốc (`alarmDismissAction` / `alarmSnoozeAction`) trong `NotificationActionStore` (hủy thông báo báo thức của OPPO Clock); nếu là báo thức nội bộ → gọi `IslandAlarmRingingService`.
  - `ui/AlarmManagerDialog.kt` & `ui/overlay/ExpandedQuickPanel.kt`:
    - Cho phép chuyển đổi đích lưu (*Đồng hồ hệ thống* / *Báo thức nội bộ*), nút mở nhanh Đồng hồ hệ thống, hiển thị `nextSystemAlarmTriggerMs`.
- **Điểm kiểm tra khi có lỗi**:
  - Báo thức OPPO Clock đang reo nhưng không hiện lên Island → kiểm tra tên package thực tế của OPPO Clock + tiêu đề thông báo trong `NativeAlarmParser.isActivelyRingingAlarm()`.
  - Thông báo "Báo thức sắp reo trong 15 phút" bị hiện nhầm như đang reo → bổ sung từ khóa tiếng Việt/Anh của ColorOS vào `PRE_ALARM_OR_MISSED_KEYWORDS` trong `NativeAlarmParser.kt`.
  - Vuốt tắt hoặc bấm Báo lại trên Island không tắt được tiếng chuông OPPO Clock → kiểm tra nhãn nút tiếng Việt của OPPO Clock trong `DISMISS_KEYWORDS` / `SNOOZE_KEYWORDS` của `NativeAlarmParser.classifyAlarmActions()`.

---

### 1.3. Mạng chống sập (`HttpClientLite`) & Lưu lệch lời bài hát (`track_offsets.json`)
- **Tệp & hàm cốt lõi**:
  - `core/net/HttpClientLite.kt`:
    - Dùng `HttpURLConnection`, timeout `4500ms` (connect & read), User-Agent động `DynamicIslandOppo/${BuildConfig.VERSION_NAME} (Android)`.
    - Thử lại `1` lần (`RETRY_DELAY_MS = 350L`) cho lỗi IO (`statusCode == 0`) hoặc `5xx`; **không bao giờ retry `404` hoặc `429`**.
    - **Circuit Breaker theo host (`CIRCUIT_OPEN_MS = 10 phút`)**: mở ngay khi gặp `HTTP 429` hoặc `FAILURE_THRESHOLD = 3` lỗi liên tiếp. Khi người dùng tự bấm Retry thủ công (`bypassCircuitBreaker = true`), mạch được bỏ qua ngay lập tức.
  - `providers/media/LyricsProvider.kt`:
    - Chuyển toàn bộ request LRCLIB sang `HttpClientLite.shared`.
    - Lưu độ lệch đồng bộ lời (`±0.5s`, kẹp trong `-5_000L..5_000L`) theo từng bài vào `cacheDir/lyrics/track_offsets.json` (tối đa `MAX_SAVED_TRACK_OFFSETS = 200` mục kiểu LRU, xóa khóa nếu người dùng chỉnh về `0ms`).
    - Phương thức: `getTrackOffsetMs(trackKey)`, `saveTrackOffsetMs(trackKey, offsetMs)`.
  - `providers/tools/WeatherProvider.kt`:
    - Chuyển request Open-Meteo sang `HttpClientLite.shared`.
  - `ui/overlay/MediaOverlay.kt`:
    - Hiển thị gợi ý rõ ràng hơn khi ứng dụng phát nhạc (ví dụ trình phát web/nhạc offline) không cung cấp Play Queue cho `MediaController`.
- **Unit Test bảo vệ**: `app/src/test/java/com/oppo/dynamicisland/Gate2SyncAndAlarmTest.kt`.

---

## 2. Chi Tiết `v4.6.0` (`versionCode = 47`, Commit `daacf4a`) — Gate 3

### 2.1. Vietnam Daily Live Activities (`VnLiveActivityParser` + `VnAndOtpOverlay`)
- **Mục tiêu**: Hiển thị trực tiếp trạng thái xe công nghệ và giao đồ ăn/đơn hàng Việt Nam dưới dạng P2 Live Activity (Pill thu gọn, thẻ mở rộng, và Bong bóng Split Island).
- **Khóa DataStore (`PreferencesRepository.kt`)**:
  - `Keys.VN_LIVE_ACTIVITIES_ENABLED` (`vn_live_activities_enabled`, mặc định `true` — công tắc trong `ui/screens/ModulesTab.kt`).
- **Ứng dụng hỗ trợ (`providers/notification/VnLiveActivityParser.kt`)**:
  - Grab / GrabFood: `com.grabtaxi.passenger` (`0xFF00B14F`, phân biệt Food/Ride qua `FOOD_KEYWORDS`)
  - Xanh SM: `com.gsm.customer`, `com.xanhsm.customer` (`0xFF00C4B4`)
  - Be / beFood: `xyz.be.customer` (`0xFFFFCA28`)
  - ShopeeFood: `com.foody.vn.activity`, `com.shopee.food.vn` (`0xFFEE4D2D`)
  - Shopee: `com.shopee.vn` (`0xFFEE4D2D`, `VnServiceKind.PARCEL_DELIVERY`)
- **Quy tắc trích xuất & lọc spam (`VnLiveActivityParser.kt`)**:
  - **Loại bỏ ngay** nếu chứa `PROMO_OR_ENDED_KEYWORDS`: `voucher`, `mã giảm`, `khuyến mãi`, `ưu đãi`, `flash sale`, `siêu sale`, `miễn phí ship`, `hoàn tất`, `đã giao thành công`, `đã hủy`, `đánh giá`, `chuyến đi đã kết thúc`, `rate your`, `completed`, `cancelled`, `delivered`, `promo`, `discount`.
  - **Tín hiệu đang hoạt động**: cần `isOngoing == true`, HOẶC có biển số VN hợp lệ, HOẶC chứa `ACTIVE_STATUS_KEYWORDS` (`tài xế`, `đang đến`, `đang giao`, `shipper`, `driver`, `arriving`, `preparing`, `out for delivery`, ...).
  - **Regex biển số (`VN_PLATE_REGEX`)**: `\b(\d{2}[A-Z]{1,2}\d?[-.\s]?\d{3,5}(?:\.\d{2})?)\b` kèm điều kiện **`>= 5` chữ số** (tránh nhầm mã đơn ngắn như `12A3`). Khớp chuẩn `51G-123.45`, `59X3-456.78`, `30K-88899`.
  - **Regex ETA**: `ETA_MIN_REGEX` (`5 phút` → `5p`) và `ETA_CLOCK_REGEX` (`\b((?:[01]?\d|2[0-3]):[0-5]\d)\b` → `14:35`).
- **Luồng hiển thị**:
  - `service/IslandNotificationService.kt` (bước `4.0` trong `tryHandleLiveActivity`): tạo `VnLiveActivityIslandItem(id = "live_vn_$pkg", priority = P2_LIVE_ACTIVITY)` và lưu `contentIntent` vào `NotificationActionStore`. Khi thông báo gốc bị gỡ, `activeLiveKeys` tự xóa item khỏi Island.
  - `ui/overlay/VnAndOtpOverlay.kt`: `CompactVnLiveActivityContent` (trái: icon + biển số/hãng; phải: ETA), `ExpandedVnLiveActivityContent` (thẻ chi tiết + nút Mở ứng dụng).
  - `ui/overlay/SplitBubbleOverlay.kt`: hỗ trợ thu gọn thành bong bóng phụ khi nghe nhạc song song đặt xe.
- **Điểm kiểm tra khi có lỗi**:
  - Thông báo khuyến mãi lọt lên Island → thêm cụm từ vào `PROMO_OR_ENDED_KEYWORDS` trong `VnLiveActivityParser.kt`.
  - Chuyến xe đang chạy không hiện (do app đổi format chữ hoặc đổi package name) → kiểm tra `SUPPORTED_PACKAGES` và `ACTIVE_STATUS_KEYWORDS`.
  - Bấm vào thẻ VN Live Activity không mở app → kiểm tra nhánh `is VnLiveActivityIslandItem` trong `IslandStateCoordinator.openSourceAppStrict()`.

---

### 2.2. Smart OTP 1-Tap Copy (`OtpNotificationParser` + `OtpIslandItem`)
- **Mục tiêu**: Tự động tách mã OTP từ tin nhắn SMS/app ngân hàng và hiện pill P1 trong `28 giây` với nút sao chép 1 chạm an toàn.
- **Khóa DataStore (`PreferencesRepository.kt`)**:
  - `Keys.SMART_OTP_COPY_ENABLED` (`smart_otp_copy_enabled`, mặc định **`false` — Opt-in**, bật trong `ui/screens/ModulesTab.kt`).
- **Cơ chế bảo mật & chống nhầm lẫn**:
  - **Yêu cầu ngữ cảnh (`OTP_CONTEXT_KEYWORDS`)**: Bắt buộc có từ khóa OTP VI/EN/DE (`otp`, `mã xác thực`, `mã xác nhận`, `mã bảo mật`, `mã đăng nhập`, `mã kích hoạt`, `mã giao dịch`, `verification code`, `security code`, `2fa`, `bestätigungscode`, ...).
  - **Ứng viên mã**: `4–8` chữ số liền mạch (`(?<!\d)(\d{4,8})(?!\d)`), ưu tiên chuỗi số gần (và đứng sau) từ khóa OTP nhất.
  - **Loại trừ nhiễu**: từ chối số đứng ngay trước đơn vị tiền/thời gian (`đ`, `vnd`, `vnđ`, `usd`, `$`, `%`, `k`, `tr`, `triệu`, `giây`, `phút`, `giờ`, `sec`, `min`, `hr`) và từ chối số 4 chữ số nằm trong dải năm `1990..2035`.
  - **Bảo vệ quyền riêng tư (`IslandNotificationService.kt` + `IslandStateCoordinator.kt`)**:
    - Tự động **bỏ qua** nếu thông báo bị App-Lock che (`forceMask == true`) hoặc màn hình đang khóa kèm bật `maskSensitiveOnLockscreen`.
    - **Không bao giờ ghi mã OTP ra Logcat hay `IslandLogger`**.
    - Khi người dùng bấm sao chép (`coordinator.copyOtpCode(code)`): gắn `ClipDescription.EXTRA_IS_SENSITIVE = true` vào `ClipData.description.extras` để bàn phím Android 13+ không lưu mã OTP vào lịch sử clipboard, rồi tự đóng pill OTP.
- **Điểm kiểm tra khi có lỗi**:
  - OTP không hiện dù đã bật → kiểm tra (1) công tắc `smartOtpCopyEnabled` trong Tab Tính năng, (2) app nhắn tin có đang nằm trong App-Lock/Sensitive list không, (3) tiêu đề/nội dung tin nhắn có chứa từ khóa trong `OTP_CONTEXT_KEYWORDS` không.
  - Bắt nhầm số tiền/số tài khoản làm OTP → kiểm tra `DISALLOWED_TRAILING_UNIT` và trọng số khoảng cách trong `OtpNotificationParser.extractOtp()`.

---

### 2.3. Banking Auto-Pause Automation (`BankingAutomationReceiver`)
- **Mục tiêu**: Cho phép **ColorOS Routines / Tasker / MacroDroid** tự động tạm dừng (`removeView()`) khi mở app ngân hàng và bật lại khi thoát với **0% hao pin nền**, không cần bật Accessibility hay quét UsageStats liên tục.
- **Khai báo Manifest (`AndroidManifest.xml`)**:
  - `<receiver android:name=".service.BankingAutomationReceiver" android:exported="true" tools:ignore="ExportedReceiver">` lắng nghe `io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE`.
- **Khóa DataStore (`PreferencesRepository.kt`)**:
  - `Keys.BANKING_AUTOMATION_ENABLED` (`banking_automation_enabled`, mặc định `false`).
  - `Keys.BANKING_AUTOMATION_TOKEN` (`banking_automation_token`, tự sinh ngẫu nhiên 8 ký tự bằng `SecureRandom` khi bật lần đầu; hỗ trợ tạo lại qua `regenerateBankingAutomationToken()`).
- **Bảo mật & Tham số (`service/BankingAutomationReceiver.kt`)**:
  - Chặn mọi intent khi `bankingAutomationEnabled == false` hoặc `token` (extra `token`, độ dài tối thiểu 4) không khớp chính xác với token hiển thị trong **Hệ thống → Tự động tạm dừng Ngân hàng** (`ui/screens/SystemTab.kt`).
  - Extra `paused`: chấp nhận cả Boolean (`true`/`false`) và String (`"true"`, `"1"`, `"on"`, `"pause"`, `"yes"` / `"false"`, `"0"`, `"off"`, `"resume"`, `"no"`).
- **Lệnh ADB test nhanh**:
  ```powershell
  # Thay <TOKEN> bằng mã 8 ký tự trong Tab Hệ thống
  adb shell am broadcast -a io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE -n io.personal.dynamicisland/com.oppo.dynamicisland.service.BankingAutomationReceiver --ez paused true --es token <TOKEN>
  adb shell am broadcast -a io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE -n io.personal.dynamicisland/com.oppo.dynamicisland.service.BankingAutomationReceiver --ez paused false --es token <TOKEN>
  ```
- **Unit Test bảo vệ**: `app/src/test/java/com/oppo/dynamicisland/Gate3VnFeaturesTest.kt`.

---

## 3. Chi Tiết `v4.6.5` (`versionCode = 48`, Commit `61187ca`) — Gate 4

### 3.1. Ổn định Recomposition 120Hz (`@Immutable` / `@Stable` + Compose Compiler Reports)
- **Thay đổi trong `core/model/IslandModels.kt`**:
  - Gắn chú thích `@Immutable` / `@Stable` lên toàn bộ 31 model/enum/sealed class trạng thái (`IslandUiState`, `IslandPreferences`, `IslandCalibration`, `MediaIslandItem`, `CallIslandItem`, `NotificationIslandItem`, `AlarmRingingIslandItem`, `VnLiveActivityIslandItem`, `OtpIslandItem`, v.v.) để Jetpack Compose Strong Skipping bỏ qua recompose thừa trên màn hình AMOLED 120Hz.
- **Thay đổi trong `app/build.gradle.kts`**:
  - Bật báo cáo Compose Compiler theo cờ tùy chọn (không làm chậm build thường):
    ```powershell
    .\gradlew.bat assembleRelease -PenableComposeReports=true
    ```
    Xuất báo cáo vào `app/build/compose_compiler/` để kiểm tra class/composable nào bị `unstable`.

### 3.2. ART Baseline Profile (`androidx.profileinstaller:1.4.1`)
- **Tệp mới**: `app/src/main/baseline-prof.txt` (24 quy tắc HSPL) phủ các đường dẫn nóng: `DynamicIslandApp`, `MainActivity`, `MainScreenKt`, `IslandKeepAliveService`, `OverlayWindowHost`, `OverlayLifecycleOwner`, `IslandNotificationService`, `IslandStateCoordinator`, `PreferencesRepository`, `IslandUiState`, `IslandPreferences`, `ColorPacksKt`, và toàn bộ 9 tệp `ui/overlay/*Kt`.
- **Tác dụng**: Android ART biên dịch AOT sẵn ngay khi cài đặt APK, giảm giật khung hình lần mở đầu (cold start & first expand jank).

### 3.3. Bộ đệm tương thích ColorOS 16 / Android 16+ (`OemCompatAdapter`)
- **Tệp mới**: `core/util/OemCompatAdapter.kt`.
- **Cơ chế Circuit Breaker (`TRIP_THRESHOLD = 2`)**:
  - `Capability.OPLUS_ZOOM_WINDOW`: ưu tiên `COLOROS_WINDOWING_MODE_ZOOM = 100` (`android.activity.windowingMode`) trên máy Oplus/OPPO; nếu bị từ chối 2 lần liên tiếp (ví dụ trên bản nâng cấp ColorOS 16+) → tự mở mạch và hạ cấp sạch sang `AOSP_WINDOWING_MODE_FREEFORM = 5` (gọi tại `providers/notification/NotificationActionStore.kt`).
  - `Capability.BLUETOOTH_BATTERY_REFLECTION`: bọc lời gọi reflection ẩn `BluetoothDevice.getBatteryLevel()` (gọi tại `providers/system/SystemEventReceiver.kt`); nếu Android chặn hidden API → mở mạch và trả `null` sạch sẽ thay vì ném exception lặp lại mỗi khi đổi trạng thái Bluetooth.
- **Unit Test bảo vệ**: `app/src/test/java/com/oppo/dynamicisland/Gate4PerfAndCompatTest.kt`.

---

## 4. Chi Tiết `v4.7.0` (`versionCode = 49`, Commit `1d7b58b`) — Gate 5

### 4.1. Manual DI Container (`core/di/AppContainer.kt`)
- Tập trung hóa khởi tạo và sở hữu singleton (`applicationContext`, `preferencesRepository`, `safeSettingsManager`, `coordinator`) vào `AppContainer` mà không kéo Hilt/Koin vào APK.
- `DynamicIslandApp.kt` giữ lại các getter tương thích ngược (`container`, `prefsRepo`, `safeSettingsManager`, `coordinator`) để không phá vỡ các Service/Receiver hiện có.

### 4.2. State Machine thuần JVM (`core/coordinator/IslandStateEngine.kt`)
- Tách toàn bộ logic phân xử trạng thái ra khỏi `IslandStateCoordinator.kt` thành hàm thuần `IslandStateEngine.resolve(input: EngineInput): EngineResolution` (0 phụ thuộc Android Framework, chạy test JVM dưới 1 giây).
- **Thứ tự ưu tiên bất biến (P0 → P4)**:
  1. `masterEnabled == false` hoặc `isBankingPaused == true` → **`HIDDEN` ngay lập tức** (`hiddenEarlyExit = true`, ưu tiên cao nhất tuyệt đối).
  2. Kiểm tra P0 Override: `ringingCall` (`!isOngoing && hasAnswerAction`) hoặc `ringingAlarm` (`AlarmRingingIslandItem`).
  3. Nếu đang quay ngang (`isLandscape && hideInLandscape`) hoặc app foreground nằm trong `hiddenInAppPackages` **VÀ không có `hasP0RingingOverride`** → **`HIDDEN`** (tức cuộc gọi đến và báo thức đang reo **luôn xuyên qua chế độ ẩn game/toàn màn hình**).
  4. Thứ tự hiển thị khi được phép hiện:
     `ringingCall (P0)` > `ringingAlarm (P0)` > `isQuickActionsOpen` > `activeTransientItem (P1)` > `sortedPersistent (P2–P4, hỗ trợ Split Island & thu nhỏ 1 mục thành bong bóng)` > `alwaysOnPill || hasPrivacyDotActive` > `HIDDEN`.
  5. **Snoozed Media Signature**: bỏ qua `MediaIslandItem` có `"${sourcePackage}|${title}" == snoozedMediaSignature` cho tới khi đổi bài hát khác.
- **`DeferredTransientBuffer`**:
  - Hàng đợi FIFO cho thông báo P1 đến khi người dùng đang mở rộng Island: giới hạn **`maxSize = 5`**, **TTL `90_000L` (90 giây)**, chống trùng lặp theo `item.id` (thay thế mục cũ và đưa xuống cuối).
- **`isAutoCollapseEligible(...)`**:
  - Tự gập bị **tạm dừng** khi: `autoCollapseSec <= 0`, `isPinnedExpanded == true`, `isReplyInputFocused == true`, đang bật lời bài hát (`isLyricsEnabled && primary is MediaIslandItem`), đang có cuộc gọi đến, hoặc đang có báo thức reo.

### 4.3. Tách mô-đun Đa ngôn ngữ i18n (EN / VI / DE)
- Xóa tệp đơn khối cũ `AppStrings.kt` (1,804 LOC), tách thành 4 tệp rõ ràng trong `core/i18n/`:
  - `IslandStrings.kt` (interface + `stringsFor(AppLanguage)` + `LocalIslandStrings`)
  - `EnStrings.kt`
  - `ViStrings.kt`
  - `DeStrings.kt`
- **Lưu ý bảo trì**: Khi thêm bất kỳ chuỗi UI mới nào, thêm vào `IslandStrings.kt` thì trình biên dịch Kotlin sẽ bắt buộc bổ sung đủ cả 3 tệp `EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt` (không bao giờ quên dịch).

### 4.4. Mở rộng kiểm thử Coroutines (`Gate5StateEngineTest.kt`)
- Bổ sung `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0` chỉ ở phạm vi `testImplementation` (**0 byte** thêm vào APK Release).
- `Gate5StateEngineTest.kt` kiểm thử toàn diện: Banking Pause / Master OFF, P0 Call & Alarm xuyên Landscape/Blacklist, Split Island swap/minimize, Always-On & Privacy Dots, Snoozed Media, `DeferredTransientBuffer` (max 5 + dedup + TTL 90s), Auto-Collapse eligibility, `IslandAlarmScheduler.computeNextTriggerMillis`, kiểm tra đủ chuỗi EN/VI/DE, và virtual-time `runTest`.

---

## 5. Chi Tiết `v4.7.1` (`versionCode = 50`, Commit `501c575`) — Hotfix Heads-Up `0 -> 0`

### 5.1. Nguyên nhân gốc rễ (Root Cause)
- Trước khi gỡ bản cũ `v4.4.4` để cài bản ký số mới `v4.7.0`, giá trị hệ thống `Settings.Global.heads_up_notifications_enabled` trên máy đang ở mức `0`.
- Khi bật công tắc **Tắt thông báo nổi gốc ColorOS** lần đầu trên `v4.7.0`, hàm cũ gọi `prefsRepo.saveHeadsUpSnapshot(current)` với `current = 0`, khiến DataStore lưu cứng `hasSnapshotHeadsUp = true, originalHeadsUpValue = 0`.
- Từ đó, kể cả sau khi chạy lệnh ADB đặt lại `heads_up_notifications_enabled = 1`, hễ người dùng gạt công tắc sang **TẮT**, `restoreOriginalSettings()` lại ghi giá trị snapshot `0` đè ngược xuống hệ thống → mắc kẹt vĩnh viễn ở vòng lặp **`0 -> 0`**.

### 5.2. Bản vá đã áp dụng
- **`core/settings/SafeSettingsManager.kt`**:
  - Thêm hàm thuần JVM `resolveSafeRestoreTarget(hasSnapshot: Boolean, savedOriginal: Int): Int` → trả về `savedOriginal` chỉ khi `hasSnapshot && savedOriginal > 0`, ngược lại **luôn trả về `1`**.
  - `setNativeHeadsUpSuppressed(true)`: luôn chuẩn hóa snapshot `if (current > 0) current else 1`; sau khi gọi `Settings.Global.putInt(..., 0)` sẽ đọc lại `getCurrentSystemHeadsUpValue() == 0` để xác minh thực tế trước khi bật cờ UI, đồng thời ghi `IslandLogger.warn` nếu có bất thường.
  - `setNativeHeadsUpSuppressed(false)`: gọi `restoreOriginalSettings()` và trả về đúng `res.success`.
- **`core/settings/PreferencesRepository.kt`**:
  - `saveHeadsUpSnapshot(originalValue)`: tự kẹp `safeOriginal = if (originalValue > 0) originalValue else 1` và **tự chữa lành** nếu snapshot cũ đang bị `<= 0`.
  - `clearHeadsUpSnapshot()`: đặt lại đồng thời `HAS_SNAPSHOT_HEADS_UP = false`, `ORIG_HEADS_UP_VAL = 1`, `SUPPRESS_HEADS_UP = false`.
- **Unit Test hồi quy**: `safeSettingsManager_neverRestoresPoisonedZeroHeadsUpSnapshot` trong `Gate5StateEngineTest.kt` (nâng tổng lên **43/43 tests PASS**).

---

## 6. Cẩm Nang Truy Vết & Vá Lỗi Nhanh (Quick-Fix Playbook)

### 6.1. Bảng Triệu Chứng → Tệp Cần Sửa → Test Tương Ứng

| Triệu chứng gặp trên máy | Tệp & hàm cần kiểm tra đầu tiên | Bài test chạy lại |
| :--- | :--- | :--- |
| Công tắc tắt Heads-up gốc luôn báo `0` hoặc không đổi | `core/settings/SafeSettingsManager.kt` (`setNativeHeadsUpSuppressed`, `restoreOriginalSettings`), `PreferencesRepository.kt` (`saveHeadsUpSnapshot`), `ui/screens/SystemTab.kt` | `Gate5StateEngineTest` |
| Không tạo/sửa/xóa được lịch trên Google Calendar | `providers/calendar/CalendarAgendaProvider.kt` (`getWritableCalendars`, `insertSystemEvent`, `updateSystemEvent`), `ui/QuickCalendarEventDialog.kt` | `Gate2SyncAndAlarmTest`, `CalendarAndLocaleTest` |
| Báo thức OPPO Clock không lên Island / báo thức sắp reo hiện nhầm / vuốt tắt không dừng chuông | `providers/notification/NativeAlarmParser.kt` (`isActivelyRingingAlarm`, `classifyAlarmActions`, `PRE_ALARM_OR_MISSED_KEYWORDS`), `service/IslandNotificationService.kt` (`tryHandleNativeSystemAlarm`), `NotificationActionStore.kt` | `Gate2SyncAndAlarmTest`, `Gate1FixesTest` |
| Báo thức tạo từ Island không xuất hiện trong OPPO Clock | `providers/alarm/SystemAlarmBridge.kt` (`createSystemAlarm`, `repeatMaskToCalendarDays`), `ui/AlarmManagerDialog.kt` | `Gate2SyncAndAlarmTest` |
| Lời bài hát báo lỗi mạng kéo dài hoặc không nhớ lệch `±0.5s` | `core/net/HttpClientLite.kt` (circuit 10m), `providers/media/LyricsProvider.kt` (`getTrackOffsetMs`, `saveTrackOffsetMs`, `track_offsets.json`) | `Gate2SyncAndAlarmTest`, `LyricsParserTest` |
| Grab / Xanh SM / Be / ShopeeFood / Shopee không hiện Live Activity hoặc lọt quảng cáo | `providers/notification/VnLiveActivityParser.kt` (`SUPPORTED_PACKAGES`, `PROMO_OR_ENDED_KEYWORDS`, `ACTIVE_STATUS_KEYWORDS`, `VN_PLATE_REGEX`), `ui/overlay/VnAndOtpOverlay.kt` | `Gate3VnFeaturesTest` |
| Smart OTP không tách mã hoặc tách nhầm số tiền/số điện thoại | `providers/notification/OtpNotificationParser.kt` (`OTP_CONTEXT_KEYWORDS`, `DISALLOWED_TRAILING_UNIT`), `service/IslandNotificationService.kt` (chỗ check `forceMask` & `isLockedAndMasked`) | `Gate3VnFeaturesTest` |
| ColorOS Routines / Tasker gửi lệnh Banking Auto-Pause không tác dụng | `service/BankingAutomationReceiver.kt` (`shouldAcceptAutomationCommand`, `parsePausedExtra`), `ui/screens/SystemTab.kt` (token & công tắc) | `Gate3VnFeaturesTest` |
| Cửa sổ nổi Zoom Window hoặc pin tai nghe Bluetooth lỗi sau khi cập nhật ColorOS | `core/util/OemCompatAdapter.kt` (`resolveFloatingWindowMode`, `readBluetoothBatteryPercent`), `NotificationActionStore.kt`, `SystemEventReceiver.kt` | `Gate4PerfAndCompatTest` |
| Island bị ẩn sai trong game/app, sai ưu tiên P0–P4, Split Bubble hoặc Auto-Collapse lỗi | `core/coordinator/IslandStateEngine.kt` (`resolve`, `DeferredTransientBuffer`, `isAutoCollapseEligible`), `core/coordinator/IslandStateCoordinator.kt` | `Gate5StateEngineTest` |
| Giật lag 120Hz khi kéo thanh nhạc / mở rộng panel | `core/model/IslandModels.kt` (`@Immutable`/`@Stable`), `app/src/main/baseline-prof.txt`, chạy `-PenableComposeReports=true` | `Gate4PerfAndCompatTest` |
| Thiếu hoặc sai chữ dịch EN / VI / DE | `core/i18n/IslandStrings.kt`, `EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt` | `Gate5StateEngineTest` |

### 6.2. Các Lệnh Kiểm Chứng & Cài Đè Chuẩn (Windows PowerShell)

```powershell
# 1. Chạy toàn bộ 43 unit tests + Lint + Build APK Release có ký số
.\gradlew.bat testDebugUnitTest lintDebug assembleRelease -PrequireReleaseSigning=true --console=plain

# 2. Chạy riêng 1 lớp test nhanh khi đang vá lỗi (ví dụ Gate3 hoặc Gate5)
.\gradlew.bat testDebugUnitTest --tests "com.oppo.dynamicisland.Gate5StateEngineTest" --console=plain

# 3. Cài đè trực tiếp lên OPPO A6 Pro 5G (GIỮ NGUYÊN cài đặt & quyền ADB)
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1

# 4. Kiểm tra nhanh trạng thái Heads-up & quyền WRITE_SECURE_SETTINGS qua ADB
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb shell settings get global heads_up_notifications_enabled
& $adb shell dumpsys package io.personal.dynamicisland | Select-String "versionCode|versionName|WRITE_SECURE_SETTINGS"
```

### 6.3. Thu thập Log Khi Báo Lỗi Thực Tế Trên Máy
- Mở **Dynamic Island → Tab Hệ thống → Sao chép nhật ký chẩn đoán (`IslandLogger`)**: tự động xuất 100 dòng cảnh báo gần nhất kèm mã thiết bị, phiên bản app và đã che toàn bộ email/dãy số dài (an toàn không lộ OTP hay nội dung tin nhắn).
