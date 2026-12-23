# Dynamic Island for Android (`v5.3.0` — Rainbow Line Chalk & Matte OLED Edition) — Interactive Live Preview Guide

> **Live Website (GitHub Pages):** `https://ths04mdat.github.io/dynamic-island-android/`  
> **Local Entry File:** [`docs/index.html`](index.html) *(pure HTML/CSS/JS — opens directly offline or via any static server, zero build step required)*  
> **Design System Vertical Slice:** [`docs/chalk-preview.html`](chalk-preview.html) • **Spec:** [`DESIGN.md`](../DESIGN.md)

## ✨ Điểm mới đại tu UI/UX `v5.3.0` trong Preview Webapp
- **Rainbow Line Chalk × 100% Opaque Matte OLED (kế thừa nền Tactile Bento v5.2.0)** phủ đồng bộ trên toàn bộ 4 tab App Cài đặt, 9 Dialogs và Dynamic Island Overlay (`0` `backdrop-filter`, `0` SVG `<filter>`/`feTurbulence`, bụi phấn thuần CSS `<= 4%`).
- **129 Icon Nét Phấn Vector Thuần (`docs/js/icons.js`, 125 khóa Web)** sinh từ cùng 1 nguồn `design-system/chalk-icons-catalog.json` với Android `ChalkIcons.kt` (tỷ lệ 80/20: 22.5% motif tàu hỏa ToQGer + 77.5% icon hệ thống nét phấn) cùng phông offline **Patrick Hand** + **Be Vietnam Pro** (`tabular-nums`).
- **Music Studio Chalk + Train Express & Thông báo Bảng tin Nhà ga ToQGer**:
  - **Media Panel**: Thanh trượt đường ray cầu vồng, viền nút lì sạch gọn, huy hiệu nhà ga `SPOTIFY ▾`, bộ nút tàu hỏa/tín hiệu, và chiều cao mở rộng đồng bộ ngăn Lyrics `1L/2L`, Queue & Sleep Timer.
  - **Notification Panel**: Thanh điều độ `[🚂 Messenger] ──╪──╪──╪── ● Now`, 1 mốc thời gian duy nhất, hộp tin nhắn bảng đen có viền trái `3px` bo cong ôm góc `12px`, nút `Quick Reply` & `Mark Read` dùng chữ `Patrick Hand`.
- **Hệ thống 9 Vùng Màu Ngữ Nghĩa (`Z1–Z9`) & 4 Nhà Ga trực quan hóa ngay trong App**:
  - Tab **Trang chủ (Home)**: Biểu tượng AMOLED Mini-Island trên thanh tiêu đề, thẻ **Mission Control** với mô phỏng lỗ đục camera sống động, thanh **3 ô Telemetry (`Động cơ Z6 | Bộ màu Z7 | Cốt lõi`)**, và lưới **4×3 Bento Test Studio** phát sáng theo từng vùng màu.
  - Tab **Tính năng (Features)**: Công tắc nét phấn **ChalkSwitch**, huy hiệu nhuộm theo từng vùng ngữ nghĩa (`Z6` Pin, `Z5` Thông báo, `Z4` Hoạt động trực tiếp, `Z7` Hiệu ứng/Cử chỉ), bổ sung **Live Activities VN (`Grab • Xanh SM • Be • Shopee`)** và **Chép nhanh OTP 1 chạm**.
  - Tab **Giao diện & Chuyển động (Style & Motion)**: Thẻ sơ đồ lỗ camera phần cứng, 6 thẻ Accordion hình học (gồm thanh trượt chiều rộng tới `360dp` và chiều cao mở rộng khít động), và **3 thẻ Preset lò xo (`Fluid Silk`, `Snappy`, `Gentle Elastic`) có đồ thị đáp ứng SVG theo phương trình dao động tắt dần thực tế**.
  - Tab **Hệ thống (System)**: 6 thẻ Bộ màu hiển thị đủ **9 chấm `Z1–Z9`** (mặc định **Rainbow Line Chalk**), **Bản đồ 9 Vùng Màu Ngữ Nghĩa đóng/mở trực tiếp trong App**, huy hiệu trạng thái **`Chuẩn Bank`**, **Tự ẩn Bank qua ColorOS Routines** và tiến trình quyền **`X/8 đã cấp`**.
- **9 Dialogs đồng bộ & Mô phỏng trực tiếp Live Activities VN / Smart OTP 1 chạm** trên Dynamic Island.

---

## 1. Cách mở & Xuất bản công khai (GitHub Pages / Offline)

### Mở trực tiếp trên máy (Offline — 0 cài đặt)
- Mở trực tiếp file [`docs/index.html`](index.html) bằng Chrome / Edge / Firefox / Safari.
- Toàn bộ ảnh nền [`topOppoPhoneScreen.jpg`](assets/topOppoPhoneScreen.jpg), phông chữ gốc (`Patrick Hand`, `Be Vietnam Pro`, `IBM Plex Sans Variable`) và toàn bộ 125 khóa icon nét phấn SVG thuần đều được đóng gói sẵn trong `docs/assets/` & `docs/js/icons.js`.

### Xuất bản công khai trên GitHub Pages (2 bước)
1. Push thư mục `docs/` lên nhánh `main` của repo `ths04mdat/dynamic-island-android`.
2. Vào **GitHub Repository → Settings → Pages → Build and deployment**:
   - **Source:** `Deploy from a branch`
   - **Branch:** `main` • **Folder:** `/docs` → nhấn **Save**.
3. Sau ~30 giây, website tương tác công khai sẽ hoạt động tại `https://ths04mdat.github.io/dynamic-island-android/`.

---

## 2. Hai góc nhìn khung điện thoại & Môi trường giả lập

Website tích hợp trọn bộ 3 ảnh thật của máy OPPO: [`fullScreen.jpg`](assets/fullScreen.jpg) (`1080×2372`), [`topOppoPhoneScreen.jpg`](assets/topOppoPhoneScreen.jpg) (`1080×1035`) và [`wallpaper.jpg`](assets/wallpaper.jpg) cùng lỗ camera đục lỗ căn giữa chuẩn OPPO A6 Pro 5G (`360dp`):

| Góc nhìn / Ngữ cảnh | Mô tả trải nghiệm |
|---|---|
| **OPPO Toàn Máy (`Full OPPO` — `fullScreen.jpg`)** | Hiển thị ảnh màn hình chính OPPO đầy đủ cùng **10 vùng chạm tương tác trực tiếp ngay trên các icon thật**: chạm icon **Dynamic Island** góc phải dưới để mở App Cài đặt, **Spotify** mở Music Studio, **Messenger** hiện tin nhắn + Trả lời nhanh, **Chrome** chạy vòng tải file, **TikTok** thử Cửa sổ nổi, **Liên Quân** vào chế độ Game Ngang, **Finance - Travel** mở App Ngân hàng, **Google** mở Maps, **Tools** mở Bảng Nhanh. |
| **Ảnh Nền Trơn (`Clean Wallpaper` — `wallpaper.jpg`)** | Chuyển sang ảnh nền gốc không chữ/icon để trải nghiệm Dynamic Island trên nền hoàng hôn ga tàu sạch tối giản. |
| **Cận Cảnh Phần Đầu (`Top Close-Up` — `topOppoPhoneScreen.jpg`)** | Khung cắt cận cảnh theo đúng tỷ lệ `1080×1035` để soi chi tiết từng hiệu ứng, viền sáng, bóng Ambient Glow và lỗ camera. |
| **Màn Hình Khóa (`Lock Screen` — `wallpaper.jpg`)** | Nền `wallpaper.jpg` sắc nét, kích hoạt hồ sơ hình học độc lập `calibration.lock`, kiểm chứng ẩn Island ở Banking-Safe vs hiện ở Full Mode, ẩn nội dung nhạy cảm & chạm cảm biến vân tay để kích hoạt **Unlock Morph**. |
| **App Ngân Hàng (`VietinBank iPay`)** | Kiểm chứng trực tiếp kiến trúc **Banking-Safe Dual-Mode** (0 Trợ năng), nút tạm ẩn 1 chạm `WindowManager.removeView()`, nút `disableSelf()` và tin nhắn OTP bị khóa ẩn bởi **App-Lock Sensitive Masking**. |
| **Game Ngang (`Liên Quân Mobile`)** | Kiểm chứng tự ẩn trong chế độ xoay ngang / danh sách đen (`Hide in Landscape`) nhưng vẫn luôn cho **Cuộc gọi đến P0** đi qua. |
| **Ô Quick Settings (`ColorOS QS Tile`)** | Kéo bảng cài đặt nhanh ColorOS 15 với ô **Dynamic Island** tạm ẩn 1 chạm kèm đồng hồ đếm ngược **Auto-Resume** (`3 / 5 / 10 phút`). |
| **Chụp Màn Hình (`Screenshot + Ghost Mode`)** | Kiểm chứng trực quan cờ `FLAG_SECURE`: khi bật **Ghost Mode**, Dynamic Island biến mất hoàn toàn trong khung chụp màn hình. |
| **Phím cứng cạnh viền** | Nút **Nguồn** (Khóa / Mở khóa + Unlock Morph), **Tăng / Giảm âm lượng** (về 0% tự bật hiệu ứng Im lặng). |

---

## 3. Danh mục 100% Tính năng, Hiệu ứng & Nút bấm có trong Preview

### A. Toàn bộ trạng thái & hiệu ứng Dynamic Island Overlay

| Nhóm / Ưu tiên | Trạng thái & Hiệu ứng đã mô phỏng đầy đủ | Tương tác & Nút bấm trực tiếp trên Đảo |
|---|---|---|
| **P4 — Idle Pill & Riêng tư** | Viên thuốc AMOLED trống • 3 chế độ Info Strip (**Tốc độ mạng**, **Thời tiết**, **Đồng hồ** + % Pin) • Chấm đèn **Camera** (xanh lá) & **Micro** (hổ phách) | Chạm mở Bảng Nhanh (hoặc mở App ở chế độ iOS), nhấn giữ mở App Cài đặt, bấm chip Thời tiết để xoay nhanh các thành phố |
| **P3 — Music Studio** | **3 phiên nhạc nóng**: `SPOTIFY` (bìa Midnight City xanh dương), `YT MUSIC` (bìa Synthwave hoàng hôn ấm), `LOCAL AUDIO` (**không ảnh bìa → Icon Grayscale hòa nền đen**) • **Ambient Glow đồng bộ ảnh bìa** • Sóng nhạc Visualizer theo Power Mode • Chữ chạy Marquee tùy tốc độ | Chuyển nguồn `SPOTIFY ▾` • Chip Tai nghe (`92%`) & Pin đồng bộ màu bìa • Nút Cài đặt • **Ngăn Lời bài hát** (2 nốt móc đơn, `-0.5s / 0.0s / +0.5s`, `1L / 2L` tự gói 3 dòng cho câu dài, chạm để sao chép) • **Ngăn Danh sách chờ** (chọn nhảy bài trực tiếp) • **Ngăn Hẹn giờ ngủ** (`Tắt / Hết bài / 15p / 30p / 45p` kèm nhỏ dần âm lượng 5s) • Thanh tua kéo mượt • **Shuffle**, **Trước**, **Play/Pause biến hình Tròn ↔ Vuông bo**, **Tiếp**, **Repeat (`OFF / 1 / ALL`)**, **Nút Đóng trình phát (`✕` mới v4.4.4)** • Thanh âm lượng + Tắt tiếng • **Tim (Like)** |
| **Đa nhiệm Split Island** | **Pomodoro + Đĩa Vinyl xoay** • **Timer + Đĩa Vinyl xoay** • **Thu nhỏ 1 hoạt động thành Bong bóng phụ** • Cầu nối lỏng **SVG Metaball** • Đảo bên **Trái / Phải** lỗ camera • Vòng tròn tiến trình trên bong bóng | Vuốt ngang trên viên thuốc thu gọn để thu thành bong bóng hoặc hoán đổi hoạt động chính/phụ; chạm trực tiếp Bong bóng để mở rộng ngay |
| **P0 — Cuộc gọi & Google Meet** | Cuộc gọi đến (nổi trên pill lẫn mở rộng) • Cuộc gọi / Google Meet đang diễn ra với bộ đếm thời gian `tnum` | **Nghe máy** (chuyển mượt sang Đang gọi), **Từ chối**, **Quay lại cuộc gọi**, **Tắt/Bật Mic**, **Kết thúc**, nút **Bảng Nhanh** & **Cài đặt** |
| **P0 — Báo thức đang reo (Mới v4.4.4)** | Vòng radar đồng tâm kép + chuông lắc nhịp + đồng hồ lớn `tnum` + dạng thu gọn (Compact) | **Báo lại 5 phút (Snooze)** • **Vuốt Trái / Phải trực tiếp trên bảng** (có phản hồi kéo trượt + mờ dần thời gian thực) hoặc chạm thanh để tắt báo thức |
| **P1 — Thông báo thông minh** | Tin nhắn thường • Ẩn trên **Màn hình khóa** • Ép ẩn bởi **App-Lock Sensitive** (VietinBank OTP) • Biểu tượng **Cửa sổ nổi ColorOS (`PiP`)** thích ứng theo danh sách app | **Trả lời nhanh (Quick Reply)** với 3 câu gợi ý + ô nhập gửi trực tiếp • **Đánh dấu đã đọc** • **Mở cửa sổ nổi** • **Vuốt Trái / Phải để xóa hoàn toàn** |
| **P2 — Live Activities** | **Pomodoro Focus** (`25/5`, `50/10`, Tùy chỉnh) + **Focus Mute** (chặn popup tin nhắn trên Island và đếm số thông báo đã chặn!) • **Pomodoro Break** • **Đếm ngược** • **Bấm giờ** • **Ghi âm** • **Google Maps chỉ đường** (5 hướng rẽ) • **Tải xuống (Chrome)** & **Tải lên (Drive)** với icon nhún + vòng tròn `%` | Tạm dừng / Tiếp tục • `+1m` • Chuyển nhanh Nghỉ/Học • Bật/tắt Focus Mute • Đổi hướng rẽ Maps • Dừng / Mở ứng dụng |
| **P1 — Sự kiện Hệ thống** | **Mở khóa (Unlock Morph)** • **OPPO SuperVOOC 80W** • **Cảnh báo ngưỡng sạc (80–100%)** • **Tai nghe Bluetooth (Enco Air4 Pro 92%)** • **Google Wallet NFC 4 tầng** (*NFC Ready* / *Xe buýt T10 0đ sóng radar → tick xanh* / *Biên lai $6.45*) • **Chuông / Rung / Im lặng** | Chạm để mở bảng chi tiết hoặc chuyển nhanh sang Bảng Điều khiển |
| **Bảng Nhanh 3 Trang (`Quick Panel`)** | **Trang 1 — Điều khiển**: Chip Thời tiết / Tốc độ mạng / Pin + **4 nút tùy biến từ 9 công cụ** (tự thích ứng Banking-Safe) + **Thanh chỉnh Đèn pin 4 mức (`Tắt/1/2/3/4`)** + **Quick Study Pin chỉnh sửa trực tiếp** + Thanh Âm lượng + Thanh Độ sáng & nút **Tự động** • **Trang 2 — Ứng dụng**: lưới tối đa 8 app • **Trang 3 — Lịch**: Ngày / Tuần này ↔ Tuần tới + Huy hiệu Tuần ISO (`W50`/`T50`/`KW50`) + Banner đếm ngược `≤ 2 giờ` + Nút **`+` Thêm lịch thi** + Nút **Báo thức** + Làm mới + Mở Lịch | Vuốt ngang vòng tròn liền mạch (`Nhạc/Gọi ↔ Điều khiển ↔ Ứng dụng ↔ Lịch`), kéo trượt âm lượng/độ sáng trực tiếp, thêm/sửa/xóa lịch thi & báo thức ngay trên Island |

### B. Toàn bộ 4 Tab App Cài đặt & 9 Dialogs (+ 2 Hộp thoại phụ)

1. **Tab Trang chủ (`Home`)**: Công tắc tổng, nút Tạm ẩn Ngân hàng + đếm ngược, cảnh báo quyền/ngân hàng, Pomodoro (`25/5`, `50/10`, Tùy chỉnh + hộp thoại **Custom Pomodoro**), **Focus Mute**, thống kê phiên học trong ngày, **Quick Study Pin** đồng bộ 2 chiều, bộ khởi chạy nhanh (`1p/5p/15p/Bấm giờ/Bảng nhanh/Dừng`) và lưới **Test Studio 4×3 (đủ 12 nút)**.
2. **Tab Tính năng (`Features`)**: 3 chế độ Pin (`Eco / Cân bằng / Mượt 120Hz`), ngưỡng sạc pin (`Tắt / 80–100%`), xóa bộ đệm lời offline, tất cả công tắc Thông báo/Allowlist/Cửa sổ nổi/Cuộc gọi/Màn khóa/Live Activities/Split Island/Study Pin/Thời tiết/Chấm đèn riêng tư/Ghost Mode/Wallet NFC/Ambient Glow/Adaptive Glow/SuperVOOC/Unlock/Always-On Pill/3 chế độ Idle Strip/Cử chỉ iOS/Ẩn khi xoay ngang & thanh trượt tự thu gọn.
3. **Tab Giao diện (`Style & Motion`)**: 3 sub-tab (`Màn chính` • `Màn khóa` • `Chuyển động`), **đủ 6 thẻ Accordion hình học độc lập** kèm thanh trượt X/Y/W/H/Bo góc, nút sao chép vị trí & nút **`Thử`** ngay đầu mỗi thẻ, 3 bộ vật lý lò xo (**Fluid Silk `0.96•460`**, **Snappy `0.98•660`**, **Gentle Elastic `0.86•440`**), thanh trượt cường độ Ambient Glow (`25–150%`), tốc độ chữ chạy Marquee (`18–60 dp/s`), bật/tắt lời 2 dòng và nút đặt lại mặc định.
4. **Tab Hệ thống (`System`)**: Chuyển nóng 3 ngôn ngữ (`EN / VI / DE`), 3 chế độ Sáng/Tối/Hệ thống, **6 bộ màu 9 vùng**, **3 bộ font chữ**, động cơ **Banking-Safe vs Full Lockscreen**, danh sách 8 quyền ColorOS (bấm bật/tắt kiểm thử trực tiếp), Auto-Resume (`Thủ công / 3m / 5m / 10m`), lệnh ADB copy được, **Xuất/Nhập file JSON Backup thật**, mở lại Onboarding, khôi phục cài đặt gốc & hộp thoại **Gỡ cài đặt An toàn**.
5. **Đủ 9 Dialogs tương tác**:
   - `1.` **Quick Calendar Exam Creator (`+`)** — thẻ preview AMOLED 3 mục trực tiếp, giờ bắt đầu–kết thúc, preset giờ thi (`07:30–15:30`), thời lượng (`45–150p`), lặp lại & 8 màu theo bộ màu app.
   - `2.` **Alarm Manager** — thêm/sửa/xóa/bật-tắt báo thức, chọn thứ lặp, nhạc chuông, rung & nút **Thử đang reo**.
   - `3.` **3-Step Onboarding Wizard** — trọn bộ 3 bước chọn ngôn ngữ/màu/chế độ → quyền → căn Y & thử trực tiếp.
   - `4.` **Quick Controls Picker (`4 / 9`)** — chọn 4 vị trí có số thứ tự `1..4`, tự fallback khi tắt Full Mode.
   - `5.` **Quick Apps Picker (`0–8`)** — tìm kiếm & chọn ứng dụng ghim lên trang Apps.
   - `6.` **Allowed Notification Apps Picker** — bộ lọc Allowlist thông minh.
   - `7.` **Floating Window Apps Picker** — danh sách ứng dụng mở cửa sổ nổi ColorOS.
   - `8.` **Per-App Rules (`Hide / Mute / Lock`)** — bảng 3 cột quy tắc theo ứng dụng.
   - `9.` **Weather City & Passive Location Picker** — 6 thành phố mẫu + vị trí thụ động.

### C. Phòng Thử Nghiệm Màu Sắc, Phông Chữ & Cử Chỉ (Studio Workbench)

- **6 Bộ màu gốc (`ColorPacks.kt` chuẩn từng mã hex Dark AMOLED + Light WCAG AA)**: *Catppuccin*, *Pastel Ocean*, *Rosé Pine*, *Nord Arctic*, *Matcha Sage*, *Graphite Pro*.
- **Bản đồ 9 vùng ngữ nghĩa (`Z1–Z9`) tương tác** + **Phòng phối màu tự do (Custom Color Lab)**: bấm trực tiếp ô màu bất kỳ của `Z1–Z9` để phối màu thời gian thực hoặc chọn nhanh 4 preset Lab (*Cyber Neon*, *Sunset Amber*, *Sakura Bloom*, *Royal Indigo*).
- **7 Bộ phông chữ**: **3 font gốc v4.4.4** (`IBM Plex Sans` nhúng `.ttf`, `Be Vietnam Pro` nhúng 4 weights `.ttf`, `System`) + **4 font Preview Lab** (`Plus Jakarta Sans`, `Inter`, `Space Grotesk`, `JetBrains Mono`) kèm khung kiểm thử dấu tầng tiếng Việt (`ấ ệ ỗ ữ`), tiếng Đức (`Ä Ö Ü ß`) và số liệu thẳng hàng `tnum`.
- **Trình mô phỏng Cử chỉ & Thông số thời gian thực**: thử trực tiếp bằng chuột/cảm ứng trên Dynamic Island hoặc bằng các nút mô phỏng (Tap, Long-Press/Right-Click, Swipe Up/Down/Left/Right, Tap Split Bubble) và theo dõi trực tiếp Priority Tier, Display Mode & Geometry.
