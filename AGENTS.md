# DynamicIsland — Project Rules & North-Star Invariants

## 1. Định Vị & Thiết Bị Chuẩn Đích
- **Định vị:** Công cụ cá nhân nguồn mở / Portfolio Flagship (`MIT`, gói cố định `io.personal.dynamicisland`, `namespace = com.oppo.dynamicisland` — tuyệt đối không đổi `applicationId` để giữ nguyên quyền & dữ liệu khi cài đè). Phát hành qua GitHub Releases & USB ADB — **không** cắt giảm tính năng cốt lõi để chiều luật Google Play.
- **Thiết bị & Firmware thực tế:** **OPPO A6 Pro 5G** · **`CPH2781_16.0.5.1601(EX01C30P01)`** (ColorOS 16.0.5 / Android 16 · AMOLED 120Hz `1080×2372 px`, `480 dpi` / `360 dp`, camera nốt ruồi giữa `74×120 px`).
  - Firmware này **không có Fluid Cloud / Pill gốc của OPPO** → `DynamicIsland` là lớp phủ Island duy nhất trên máy; tận dụng trực tiếp Android 16 API (`Notification.ProgressStyle`) khi nâng lên `targetSdk = 36`.
  - Camera2 HAL trả `maxStrength = 1` (đèn pin cố định 100% trên máy thật; chế độ 4 nấc chỉ hiển thị trên HAL `> 1` và trên Web App Digital Twin ở chế độ *Ideal*).
- **Chế độ vận hành ưu tiên:** **Full Accessibility Mode làm mặc định hằng ngày** để luôn có Dynamic Island trên Màn hình khóa, nút Chụp/Khóa MH & App Blacklist — **nhưng luôn giữ lớp đệm `SYSTEM_ALERT_WINDOW` + bàn giao `Accessibility → Banking-Safe` mượt** để khi tắt Trợ năng dùng Ngân hàng/GreenSM pill không bị mất tương tác.
- **Tính năng đã chốt ngưng hỗ trợ (từ `v5.4.0`):** Ngưng hoàn toàn **NFC Tap-to-Pay** (xóa polling `UsageStats` `1.4s` & quyền `NFC`/`PACKAGE_USAGE_STATS`, chỉ giữ biên lai thông báo thanh toán có số tiền rõ ràng) và ngưng hỗ trợ **Xanh SM / GreenSM** (`com.gsm.customer`, `com.xanhsm.customer`).

## 2. Aesthetic Direction (*Nocturne Chalk × ToQGer*)
- **Nền tảng bắt buộc:** Chất liệu **nét vẽ phấn thủ công** + **màu phấn pastel trên nền tối lì (100% opaque matte `#000000` / `#0D0F12` / `#15181E` / `#1F242E`)**, tuyệt đối không dùng glassmorphism/blur, `feTurbulence`, SVG `<filter>` hay neon chói.
- **Concept duy nhất của dự án:** **`ToQGer`** (*Imagination Line* — 4 Nhà Ga, đường ray cầu vồng phấn pastel, bảng tin điều độ nhà ga, nhịp dứt khoát). Không pha tạp concept khác (`Nemo`/`Chemistry`/`Minecraft`).
- **Luật 80/20 & Đồng bộ toàn diện:** Thống nhất 100% ngôn ngữ *Rainbow Line Chalk × ToQGer* trên cả **11 Expanded Panel + Split Bubble + 9 Dialog + Companion App** (Panel Nhạc giữ màu động theo bìa album); tách riêng gói **#1 `Rainbow Line Chalk`** và **#2 `Catppuccin`** thật.
- **Tương phản, Chữ & A11y (UI/UX Pro Max):**
  - Đạt chuẩn **WCAG 2.1 AA** (`>= 4.5:1` cho chữ chính & phụ, `>= 3.0:1` cho icon/viền) trên **cả Dark Mode lẫn Light Mode** của toàn bộ 7 gói màu.
  - Ghép cặp **`Patrick Hand`** (`>= 15 sp`, `lineHeight >= 1.28×` cho dấu kép tiếng Việt — **cấm dùng `< 15 sp`**) với **`Be Vietnam Pro`** (mặc định UI & `tabular-nums`). Hỗ trợ đầy đủ 3 ngôn ngữ **`EN | VI | DE`** (bao gồm `res/values-de/strings.xml`, văn phong ấm áp `<= 90` ký tự, dời biệt ngữ kỹ sư vào ngăn *Diagnostics*).
  - Tôn trọng **`Settings.Global.ANIMATOR_DURATION_SCALE`** (Reduced Motion), vùng chạm `>= 44–48 dp`, `.toggleable` cho `ChalkSwitch`, và `semantics`/`contentDescription` đầy đủ trên cả Overlay lẫn Companion App.
  - Kỹ thuật vẽ phấn bằng vector thuần 1 nguồn (`design-system/chalk-icons-catalog.json` + `scripts/validate_chalk_icons.mjs`); bụi phấn `opacity <= 4.5%` chỉ đặt ở bề mặt lớn; không cấp phát `Brush`/`Shader`/`Path` mỗi khung hình ở 120Hz.

## 3. Tài Liệu Kim Chỉ Nam & Cổng Kiểm Chứng
- **Kim chỉ nam kiến trúc, kiểm toán & lộ trình `v5.4.0 → v6.0.0`:** [`docs/NORTH_STAR_AUDIT_AND_ROADMAP.md`](docs/NORTH_STAR_AUDIT_AND_ROADMAP.md) — **bắt buộc đọc trước khi lập kế hoạch hoặc chỉnh sửa tính năng**.
- **Đặc tả hệ thống thiết kế:** [`DESIGN.md`](DESIGN.md).
- **Web App Digital Twin (`docs/`):** Đối chiếu trực tiếp **`Ideal Android 16 HAL ↔ My OPPO A6 Pro 5G (CPH2781_16.0.5.1601)`**, 100% offline (cấm CDN ngoài), đồng bộ từ 1 nguồn token/icon chung.
- **Cổng xác minh bắt buộc trước khi kết thúc mọi thay đổi:** Chạy tươi `.\gradlew.bat testDebugUnitTest --rerun lintDebug` và `node scripts/validate_chalk_icons.mjs` (kèm kiểm tra Snapshot UI khi đã tích hợp ở `v5.5.0`).
- Khi mở trong workspace tổng `d:\4_Projects`, tham chiếu thêm `../_shared/nocturne-chalk/foundation.md`, `../_shared/nocturne-chalk/concepts.md` và bộ skill tại `../.agents/skills/`.
