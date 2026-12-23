# Dynamic Island — Hệ Thống Thiết Kế "Rainbow Line Chalk" (v5.3.0 Spec)

> **Nền tảng kế thừa:** Nhánh `feat/v5.2.0-tactile-bento-matte-oled` (Tactile Bento & Velvety Matte OLED)  
> **Trường phái thị giác:** Vẽ tay nét phấn trên bảng đen (*Chalk-on-Blackboard*)  
> **Chủ đề liên kết:** Tàu hỏa & Đường ray cầu vồng kiểu *ToQGer* (*Rainbow Line Express*)  
> **Typography đã chốt:** `Patrick Hand` (tiêu đề / đồng hồ / nhãn lớn >= 15sp) + `Be Vietnam Pro` (mô tả / dòng cài đặt / số đếm `tabular-nums`)  
> **Trạng thái:** Đã triển khai hoàn tất `v5.3.0` (Android Native + Web Preview + Vertical Slice [docs/chalk-preview.html](docs/chalk-preview.html))  
> **Phạm vi áp dụng:** Đồng bộ 100% giữa Android Native (Kotlin + Jetpack Compose + `ImageVector`) và Web Preview (`docs/`)  
> **Tài liệu kiến trúc gốc:** Giữ nguyên tại [docs/DESIGN.md](docs/DESIGN.md)

---

## 1. Triết Lý Thị Giác & Cốt Lõi Chủ Đề

### 1.1. Bảng Đen OLED Lì × Nét Phấn Mộc Mạc
Màn hình AMOLED 120Hz của OPPO A6 Pro 5G có khả năng tắt pixel tuyệt đối (`#000000`), biến bề mặt đen lì của nhánh v5.2.0 thành một **tấm bảng đen tự nhiên**. Toàn bộ giao diện được vẽ lên tấm bảng đó bằng phấn màu pastel hạ bão hòa:
- **100% Opaque Matte Surfaces:** Không dùng `blur`, `backdrop-filter`, hay hiệu ứng kính mờ (*Liquid Glass*). Mọi tầng nền phân cấp bằng sắc độ đen/xám bảng đen và đường viền phấn mảnh.
- **Nhịp chạm hữu cơ (Mochi Tactile):** Giữ nguyên cơ chế phản hồi chạm mềm từ v5.2.0 (chuyển sắc độ bề mặt + scale nhẹ `0.97` trong `100–140ms`, tuyệt đối không làm xô lệch bố cục xung quanh).
- **Tương phản cao, không chói mắt:** Nét phấn dùng màu trắng phấn ấm (`#F2EFE9`) thay vì trắng gắt `#FFFFFF`, kết hợp phấn cầu vồng hạ bão hòa (pastel chalk) giúp đọc lâu không mỏi mắt.

### 1.2. Ẩn Dụ Chủ Đề *ToQGer Rainbow Line* (Áp dụng có tiết chế theo luật 80/20)

| Thành phần sản phẩm | Ẩn dụ *Rainbow Line* | Thể hiện trực quan |
| :--- | :--- | :--- |
| **Dynamic Island Pill** | Đoàn tàu / Bảng thông báo nhà ga | Vỏ pill `#000000` hòa nốt ruồi, viền phấn đứt nét `1.5px` đổi màu theo toa/vùng chức năng. |
| **Thanh tiến trình (Media / Slider)** | Đường ray cầu vồng | Hai thanh ray phấn song song + vạch tà vẹt nhỏ + đoạn đã chạy phủ dải phấn cầu vồng pastel + đầu tàu/đèn pha trượt. |
| **4 Tab Điều Hướng Dưới** | 4 Nhà Ga (Station 1–4) | Thanh dock bảng đen có tuyến ray mảnh chạy ngang; 4 ga mang 4 màu phấn ToQGer (Xanh dương → Xanh lá → Hồng → Cam). |
| **Thông báo & Cảnh báo** | Bảng tin điều độ nhà ga | Tiêu đề kiểu bảng ga viết tay, nội dung tin nhắn giữ font bo tròn sạch tuyệt đối, chip trả lời nhanh đóng khung phấn đứt. |
| **Trạng thái rảnh / Trống** | Đầu tàu chờ lệnh tại ga | Phác thảo tối giản đầu tàu nét phấn 24×24. |

---

## 2. Design Tokens — Hệ Màu, Bề Mặt & Tương Phản (WCAG AA)

Mọi màu chữ và icon mang nghĩa bắt buộc đạt chuẩn tương phản WCAG 2.1 (`>= 4.5:1` cho văn bản thường, `>= 3.0:1` cho icon & đường viền điều khiển).

### 2.1. Tầng Bề Mặt Bảng Đen (100% Opaque — Alpha = 1.0)

| Token CSS | Token Compose (`ChalkSurfaceTokens`) | Hex | Vai trò |
| :--- | :--- | :--- | :--- |
| `--oled-black` | `oledBlack` | `#000000` | Nền vỏ Dynamic Island (Compact, Split, Expanded) hòa liền lỗ camera |
| `--chalk-board` | `canvasBg` | `#0D0F12` | Nền bảng đen lì chính của Companion App |
| `--chalk-card` | `cardSurface` | `#15181E` | Thẻ nhóm Bento cấp 1 (Settings Group Card) |
| `--chalk-card-elev` | `cardElevated` | `#1B1F27` | Thẻ nổi bật / Hộp thoại (Dialog Surface) |
| `--chalk-tile` | `tileSurface` | `#1F242E` | Ô con lồng bên trong thẻ Bento, rãnh slider, nút phụ |
| `--chalk-tile-active` | `tileSelected` | `#272D3A` | Trạng thái nhấn / chọn (không đổi layout bounds) |
| `--chalk-dock` | `dockSurface` | `#13161C` | Thanh điều hướng 4 Nhà Ga nổi phía dưới |

### 2.2. Hệ Mực Phấn (Text & Stroke Ink)

| Token CSS | Hex | Tương phản trên `#15181E` | Tương phản trên `#000000` | Vai trò |
| :--- | :--- | :---: | :---: | :--- |
| `--chalk-white` | `#F2EFE9` | **15.6 : 1** | **18.2 : 1** | Chữ chính, tiêu đề, nét phấn mặc định |
| `--chalk-dust` | `#B8B4AC` | **8.7 : 1** | **10.1 : 1** | Phụ đề, mô tả cài đặt, nhãn phụ |
| `--chalk-faint` | `#8E8B84` | **5.3 : 1** | **6.1 : 1** | Metadata, nhãn vô hiệu hóa, vạch chia phụ |
| `--chalk-on-accent` | `#111318` | — | — | Chữ/icon đặt trên nút tô nền phấn pastel (tương phản `>= 8.5:1`) |

### 2.3. Bảng Màu Phấn Cầu Vồng ToQGer (Ánh xạ chuẩn vào 9 Zone Z1–Z9)

Tương thích trực tiếp với kiến trúc 9-Zone (`IslandZonePalette`) của `ColorPacks.kt`:

| Zone | Tên Phấn ToQGer | Token CSS | Hex | Tương phản trên `#15181E` | Vai trò trong Dynamic Island |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **Z1** | ToQ 2gou Blue (Phấn Lam) | `--chalk-blue` | `#8ECAE6` | **10.4 : 1** | Ga 1 (Trang chủ), Switch chính, Mở khóa, Tốc độ mạng |
| **Z2** | Sky Mint (Phấn Ngọc) | `--chalk-sky` | `#93E1D8` | **12.5 : 1** | Media, Âm lượng, Tai nghe Bluetooth, Tải xuống |
| **Z3** | ToQ 3gou Yellow (Phấn Vàng) | `--chalk-yellow` | `#F6D88C` | **12.9 : 1** | Độ sáng, Đèn pin, Đèn pha tàu, Pin yếu |
| **Z4** | Station Lavender (Phấn Tím Nhạt) | `--chalk-lavender` | `#C5B8F6` | **10.1 : 1** | Lịch, Timer, Pomodoro, Giờ tàu |
| **Z5** | ToQ 5gou Pink (Phấn Hồng) | `--chalk-pink` | `#F4A7B9` | **9.6 : 1** | Ga 3 (Giao diện), Thông báo, Trả lời nhanh, Cửa sổ nổi |
| **Z6** | ToQ 4gou Green (Phấn Lục) | `--chalk-green` | `#9BE0A5` | **12.0 : 1** | Ga 2 (Tính năng), Sạc SuperVOOC 80W, Cuộc gọi, Google Maps |
| **Z7** | Rainbow Orchid (Phấn Hoa Lan) | `--chalk-mauve` | `#D8B4F8` | **10.2 : 1** | Hiệu chỉnh hình học, Split Bubble, Ghost Mode |
| **Z8** | ToQ 6gou Orange (Phấn Cam) | `--chalk-orange` | `#F7B28B` | **10.3 : 1** | Ga 4 (Hệ thống), Thời tiết, Báo thức |
| **Z9** | ToQ 1gou Red (Phấn Đỏ Đô Nhạt) | `--chalk-red` | `#F49BA4` | **8.5 : 1** | Từ chối/Tắt cuộc gọi, Im lặng, Dừng Timer, Gỡ an toàn |

**Dải Cầu Vồng 6 Màu Đường Ray (`--rainbow-chalk-gradient`):**
```css
linear-gradient(90deg, #F49BA4 0%, #F7B28B 20%, #F6D88C 40%, #9BE0A5 60%, #8ECAE6 80%, #F4A7B9 100%)
```

---

## 3. Quy Chuẩn Bề Mặt, Viền Phấn & Nhiễu Bụi Phấn (<= 5%)

1. **Viền phấn đứt & nét đôi nhẹ (Đã bù đầu nét bo tròn `StrokeCap.Round`):**
   - **Thẻ Bento cấp 1, Hộp thoại, Pill Mở Rộng:** Dùng viền đứt nét mảnh `1.25dp` (`1.5px` trên CSS) với nhịp đứt thực tế `3.0dp` nét / `3.2dp` hở (`computeRoundCapDashIntervals` trừ bù `strokeWidth` vào đoạn nét và cộng bù vào khoảng hở để đầu tròn `StrokeCap.Round` không làm nét bị dài thô), vẽ bằng `drawWithContent` đè sạch trên nền ambient glow ở độ mờ `28%–56%`.
   - **Badge, vòng Avatar & nút hành động phụ:** Dùng nét mảnh `1.0–1.1dp`, nhịp `2.2–2.6dp` nét / `2.6–3.0dp` hở để đồng bộ độ tinh xảo 1:1 với bản Web Preview.
   - **Nét đôi nhẹ (Double-stroke tùy chọn cho thẻ Hero / Pill Expanded):** Lớp viền thứ 2 cách `3.5dp` vào trong, nét `0.85dp dashed` ở độ mờ `<= 11%`, mô phỏng vết phấn lướt kép trên bảng.
   - **Khung tin nhắn bảng đen (Notification Ticket):** Nền lì `#13171F`, viền phụ `1dp` (`#F2EFE9` 14%), kèm **viền nhấn trái `3dp` màu Zone bo cong ôm sát góc `12dp`** (vẽ bằng `Path` hình lưỡi liềm trong `drawWithCache` khớp 1:1 CSS `border-left: 3px solid; border-radius: 12px`).
   - **Ô con lồng bên trong (Inner Tiles / Setting Rows):** Không kẻ viền đứt rối mắt; chỉ phân tách bằng chênh lệch màu nền lì (`#15181E` → `#1F242E`) và đường kẻ phân cách mảnh `1px dashed` ở độ mờ `14%`.
2. **Độ nhiễu bụi phấn (Chalk Dust Texture — Bắt buộc `opacity <= 5%`):**
   - Chỉ phủ trên lớp nền của **Thẻ Bento, Hộp thoại và vỏ Dynamic Island Mở Rộng**.
   - **Cấm tuyệt đối** áp dụng họa tiết nhiễu đè lên vùng chứa chữ nhỏ (`<= 14px`) hoặc vùng nhập liệu.
   - **Kỹ thuật tương thích đa nền tảng (KHÔNG dùng SVG `<filter>` / `feTurbulence`):**
     - *Web CSS:* Dùng `radial-gradient` chấm bụi phấn siêu mịn lặp bất đối xứng với `opacity: 0.038` (`<= 5%`), `pointer-events: none`.
     - *Android Compose:* Vẽ một lần vào bộ đệm `ImageBitmap` nhỏ (`64×64px`) gồm các hạt phấn bán kính `0.6–1.1px` phân bố cố định (seeded PRNG), lặp bằng `ImageShader` ở `alpha = 0.04f` → **0% hao pin GPU động**.

---

## 4. Hệ Thống Typography Tiếng Việt

| Vai trò | Font Family | Cỡ chữ | Line Height | Quy tắc dấu tiếng Việt |
| :--- | :--- | :--- | :---: | :--- |
| **Display / Tên Ga / Đồng hồ / Tiêu đề lớn** | **`'Patrick Hand'`** (đã chốt làm font chính thức, bundle offline `.ttf` cho cả Android & Web), fallback `cursive` | `17px – 28px` | `1.25` | Hỗ trợ đầy đủ dấu kép tiếng Việt (`ệ, ử, ẫ, ờ, đ`). **Không dùng dưới `15px`.** |
| **Nhãn mục Bento / Tiêu đề bài hát / Tên người gửi** | **`'Patrick Hand'`** | `15px – 19px` | `1.30` | `letter-spacing: 0.015em` để dấu mũ và dấu thanh không dính nhau. |
| **Tiêu đề dòng cài đặt & Nút hành động** | `'Be Vietnam Pro'` (600) | `13.5px – 14.5px` | `1.35` | Giữ nét bo tròn gọn, dễ quét nhanh khi dùng một tay. |
| **Mô tả cài đặt / Nội dung tin nhắn / Nhãn nhỏ** | `'Be Vietnam Pro'` (400–500) | `11.5px – 13px` | `1.45` | Tuyệt đối không dùng font viết tay ở tầng này. |
| **Số đếm, giờ phát, % pin, tốc độ mạng** | `'Be Vietnam Pro'` (`tabular-nums`) | `11px – 14px` | `1.20` | Bật `font-variant-numeric: tabular-nums` tránh rung chữ khi nhảy giây. |

---

## 5. Bộ Luật Vẽ 125 Icon Vector Thuần (SVG ↔ Android VectorDrawable)

### 5.1. Ràng Buộc Kỹ Thuật Tuyệt Đối (Zero-Filter Contract)
- **Khung vẽ chuẩn:** `viewBox="0 0 24 24"`, vùng nội dung quang học `20×20` (chừa lề an toàn `2px` mỗi cạnh).
- **100% Vector Path Thuần:** Chỉ sử dụng `<path d="...">` (với tập lệnh tương thích chuẩn Android `VectorDrawable`: `M, L, H, V, Q, C, A, Z` — ưu tiên `M, L, Q, Z`).
- **CẤM TUYỆT ĐỐI:** `<filter>`, `feTurbulence`, `feDisplacementMap`, `feGaussianBlur`, `<mask>`, `style="filter:..."`, ảnh bitmap/PNG, hoặc dùng emoji thay cho icon cấu trúc.
- **Tương thích 1-đổi-1:** Mọi thuộc tính `d` trong `docs/js/icons.js` đều copy thẳng sang `android:pathData` trong `res/drawable/ic_chalk_*.xml` hoặc `ImageVector.Builder` trong Compose mà không cần biên dịch lại.

### 5.2. Giải Phẫu Nét Phấn (Chalk Stroke Grammar)

| Thuộc tính | Giá trị chuẩn | Ghi chú kỹ thuật |
| :--- | :--- | :--- |
| `fill` | `none` | Trừ các chấm phấn điểm nhấn (`r = 0.85–1.1px`, ví dụ bánh tàu, hạt sao, đèn báo). |
| `stroke` | `currentColor` | Nhận màu trực tiếp từ 9-Zone Token (`--chalk-*` / `LocalIslandZoneColors`). |
| `stroke-width` (Nét chính) | **`1.85`** (trong khung `1.75–2.0px`) | Dày vừa đủ giữ độ mịn nét phấn ở cả `16px`, `20px` và `24px`. |
| `stroke-width` (Chi tiết phụ) | **`1.45 – 1.55`** | Dùng cho chi tiết bên trong (tà vẹt, tia sáng, gạch nối nhỏ). |
| `stroke-linecap` | **`round`** | Bắt buộc đầu nét bo tròn như đầu viên phấn. |
| `stroke-linejoin` | **`round`** | Bắt buộc góc bo mềm, không có góc nhọn sắc cạnh. |
| **Độ cong hữu cơ (Organic Q-Curve)** | Lệch điểm điều khiển `0.25 – 0.55px` | Thay vì đường thẳng cứng `H`/`V`, dùng nhẹ `Q` để nét có hơi thở vẽ tay nhưng vẫn cân đối. |
| **Khe hở khớp nối (Open-Path Gap)** | **1 – 2 khe hở**, độ rộng `1.8 – 2.6px` | Ngắt nhẹ tại 1 góc nối tự nhiên (mái–tường, vòng tròn khép kín, vành chuông) tạo cảm giác nhấc phấn khỏi bảng. |

### 5.3. Quy Tắc 80 / 20 Cho Toàn Bộ 125 Icon

1. **Nhóm 20% — Icon Mặt Tiền (~25 icon) — Có Motif *ToQGer Railway*:**
   - **4 Tab Điều Hướng (4 Nhà Ga):**
     - `station_home` (Ga 1 · Trang chủ): Mái nhà ga cong nhẹ + cửa vòm mở nét + thanh ray nhỏ ở chân đế.
     - `station_modules` (Ga 2 · Tính năng): 4 toa/khối tiện ích 2×2 bo mềm kiểu toa tàu ghép nối + khớp hở.
     - `station_appearance` (Ga 3 · Giao diện): 3 vòng cung cầu vồng nét phấn mở đuôi + tia sao phấn nhỏ.
     - `station_system` (Ga 4 · Hệ thống): Trụ đèn tín hiệu đường sắt / cần gạt chuyển ray với 2 chấm tín hiệu.
   - **Bộ điều khiển Media & Trạng thái rảnh:**
     - `media_play_train` (Chạy tàu): Tam giác Play hơi cong kiểu mũi tàu cao tốc + 1 nét gió phấn ngắn.
     - `media_pause_signal` (Dừng ga): Hai trụ thanh chắn/tín hiệu song song bo tròn mềm.
     - `media_prev_track` / `media_next_track`: Mũi tên chuyển toa hướng về cột chặn ray.
     - `island_train_idle`: Đầu tàu mặt trước tối giản với 2 đèn pha chấm phấn.
   - Các icon mặt tiền khác (Quick Actions header, Pomodoro study train, Onboarding badge).

2. **Nhóm 80% — Icon Hệ Thống (~100 icon) — Giữ Form Quen Thuộc, Đổi Nét Phấn:**
   - Giữ **100% hình dáng tiêu chuẩn** để người dùng nhận ra trong `< 200ms` (chuông thông báo, tia sét SuperVOOC, đèn pin, Wi-Fi, khóa bảo mật, loa, độ sáng, cuộc gọi, bluetooth, tải xuống, tìm kiếm, thùng rác...).
   - **Chỉ áp dụng** ngữ pháp nét phấn (`1.85px`, round cap/join, cong nhẹ hữu cơ `Q`, chừa `1–2` khe hở open-path) — **KHÔNG** nhồi hình bánh xe hay đầu tàu vào các icon hệ thống nhỏ.

### 5.4. Kích Thước Icon & Vùng Chạm (UI/UX Pro Max Compliance)

| Token Kích Thước | Giá trị | Vùng chạm tối thiểu (Hit Area) | Ứng dụng |
| :--- | :---: | :---: | :--- |
| `--icon-xs` | `16px / 16dp` | `36–44dp` (trong pill nhỏ) | Badge trạng thái, chevron phụ, pill Compact |
| `--icon-sm` | `20px / 20dp` | `48dp` (Android) / `44px` (Web) | Dòng cài đặt, nút hành động phụ |
| `--icon-md` | `24px / 24dp` | `48dp` (Android) / `44px` (Web) | 4 Tab Nhà Ga, nút điều khiển Media chính |
| `--icon-lg` | `32px / 32dp` | `48dp+` | Nút Play chính, trạng thái trống, hộp thoại |

---

## 6. Quy Chuẩn Component & Tương Tác (Vertical Slice Blueprint)

### 6.1. Công Tắc Nét Phấn (Chalk Toggle Switch)
- Kích thước hiển thị `50×28px`, vùng chạm bao quanh tối thiểu `48px` chiều cao.
- **Tắt (OFF):** Rãnh `#1F242E`, viền phấn đứt `1.5px` màu `--chalk-dust` (42%), nút tròn viền phấn rỗng/nhạt bên trái.
- **Bật (ON):** Rãnh tô màu Zone pastel (ví dụ `#8ECAE6` ở mức 26% pha nền lì) với viền phấn liền `1.5px` màu Zone, nút tròn đặc màu Zone có chấm phấn sáng ở tâm, dịch chuyển mượt không làm thay đổi kích thước container.

### 6.2. Thanh Trượt Đường Ray (Chalk Railway Slider & Media Seekbar)
- **Đường ray nền:** 2 thanh ray song song + các vạch tà vẹt nhỏ đều nhau (màu `--chalk-white` 20%).
- **Phần đã chạy:** Tô đặc bằng **dải phấn cầu vồng ToQGer** (khi bật chế độ Rainbow Track) hoặc màu phấn Zone hiện tại.
- **Nút kéo (Thumb):** Huy hiệu đầu đèn pha / viên phấn tròn có viền tối tách biệt trên nền đen, kích thước vùng chạm `>= 44×44px`, hỗ trợ cả kéo chuột/tay và phím mũi tên (`role="slider"` / `aria-valuenow`).

### 6.3. Thanh Điều Hướng 4 Nhà Ga (Floating 4-Station Dock)
- Thẻ nổi bo góc `30px` (`--chalk-dock: #13161C`), viền phấn đứt `1.5px`, có 1 đường ray mảnh chạy ngầm nối 4 điểm ga.
- **Tab đang chọn:** Nền pill lì pha 14% màu ga tương ứng + gạch chân phấn nét vẽ tay phía dưới (không thay đổi chiều rộng tab gây nhảy chữ) + icon và nhãn ga sáng đúng màu ToQGer.
- **Accessibility:** `role="tablist"`, `aria-selected`, điều hướng bàn phím đầy đủ, `aria-hidden="true"` cho icon trang trí đi kèm chữ.

### 6.4. Quy Chuẩn Chuyển Động & Giảm Chuyển Động
- Thời lượng chuyển đổi: `120ms` cho phản hồi nhấn, `220ms cubic-bezier(0.22, 1, 0.36, 1)` cho co giãn Dynamic Island và trượt ga.
- Bắt buộc tôn trọng `@media (prefers-reduced-motion: reduce)` trên Web và `Settings.Global.ANIMATOR_DURATION_SCALE` trên Android (tắt animation sóng nhạc và đổi trạng thái trực tiếp, không phụ thuộc `transitionend` để cập nhật state).

---

## 7. Danh Sách Anti-Patterns Bắt Buộc Tránh

1. **KHÔNG dùng SVG `<filter>` / `feTurbulence` / CSS `blur()`** — gây vỡ hiệu năng 120Hz và không biên dịch được sang Android `VectorDrawable`.
2. **KHÔNG phủ nhiễu bụi phấn `> 5%` hoặc phủ lên vùng chữ nhỏ** — làm giảm độ tương phản và gây bẩn màn hình OLED.
3. **KHÔNG dùng font viết tay (`Patrick Hand`/`Mali`) cho văn bản mô tả nhỏ (`< 15px`)** — chữ tiếng Việt nhiều dấu sẽ khó đọc.
4. **KHÔNG nhồi motif tàu hỏa vào 80% icon hệ thống** — gây rối nhận diện tức thời khi nhìn nhanh trên thanh thông báo.
5. **KHÔNG dùng emoji làm icon giao diện** — lệch phong cách giữa các máy và không tuân theo design tokens.
6. **KHÔNG chỉ dùng màu sắc để báo trạng thái** — luôn đi kèm hình dạng/icon hoặc nhãn chữ (ví dụ bật/tắt, đang phát/tạm dừng, lỗi/an toàn).
7. **KHÔNG tạo nút nhỏ dưới vùng chạm chuẩn (`< 44px` trên Web / `< 48dp` trên Android)** và không để hiệu ứng nhấn làm xô lệch bố cục.

---

## 8. Trạng Thái Triển Khai (`v5.3.0` — Hoàn Tất)

1. **Bước 1 (Hoàn tất):** Chốt `DESIGN.md` + bản mẫu thử Vertical Slice tại [docs/chalk-preview.html](docs/chalk-preview.html).
2. **Bước 2 (Hoàn tất):** Hoàn thiện bộ **129 icon nét phấn vector thuần** dùng chung một nguồn tại `design-system/chalk-icons-catalog.json`, sinh tự động sang `ChalkIcons.kt` (136 biểu tượng Android) và `docs/js/icons.js` (125 khóa Web), `0` icon Material cũ còn sót, `0` `<filter>`/`feTurbulence`.
3. **Bước 3 (Hoàn tất):** Đồng bộ 100% bề mặt Bảng đen OLED lì, Typography tiếng Việt (`Patrick Hand` + `Be Vietnam Pro` + `tabular-nums`), Thanh Dock 4 Nhà Ga, đường ray cầu vồng, Thông báo Nhà ga ToQGer, viền đứt bù `StrokeCap.Round`, chiều cao Expanded khít động & chống ép nút Lyrics trên cả Android Native lẫn Web Preview (`docs/`), xác minh bằng **72/72 JUnit tests** và bản Release APK ký sẵn trên OPPO A6 Pro 5G.
