# Dynamic Island for Android (`v5.1.0`) — Stabilization, Bug Fixes & Streamlined Pastel Island Redesign

**Date:** 2026-12-22  
**Target Device (Primary Hardware Verification):** OPPO A6 Pro 5G (`CPH2781`, `1080×2372 px`, `480 dpi / 3.0x` → `360×791 dp`, centered punch-hole `74×120 px ≈ 25×40 dp`, `font_scale = 0.9–1.15`)  
**Target Version:** `v5.1.0` (`versionCode = 52`)  
**Chosen Delivery Strategy:** **Two-Stage Delivery (Approach B)** — Stage 1 delivers all Android bug fixes, Island UI overhaul, Companion App 360dp responsive fixes, unit tests, and USB install/testing on OPPO `CPH2781`; Stage 2 (after user's live phone approval) synchronizes `docs/index.html` web preview and performs repository cleanup (`releases/`, `.gitignore`, `docs/`).

---

## 1. Intent & Why

Real-world testing of `v5.0.0` surfaced severe usability regressions during daily use (especially Google Meet calls and settings readability on the `360 dp` OPPO screen) and a visual mismatch on non-Media Island panels (overloaded buttons, clashing blue Controls icons, duplicate call copy, and inconsistent chrome).  

The user wants a **rock-solid, long-term daily-driver release** that:
1. Eliminates every reported real-world bug at its root cause.
2. Focuses visual craft on the **Dynamic Island overlay itself** (what the user interacts with every day) using a **streamlined, minimal-rounded pastel aesthetic** inspired by Material Capsule (`feedback/6.jpg`–`10.jpg`), while preserving **Media Panel** intact.
3. Adapts the Companion App cleanly to `360 dp` screens with zero text truncation (`...`) and coherent numbering.
4. Organizes the repository cleanly and verifies everything live on the connected OPPO `CPH2781`.

---

## 2. Goals, Non-Goals & Anti-Goals

### Goals
- **Respect user geometry settings everywhere:** Compact Call and Compact Timer pills must honor `profile.compactWidthDp` without hidden `218dp`/`232dp` floors.
- **Accurate Call Mic & Privacy Indicator behavior:** Never display an unmuted Mic button when a call app (like Google Meet) does not expose a Mute/Unmute notification action; never show a misleading orange Mic privacy dot when silenced/muted or redundantly on top of an active Call Island.
- **Streamlined, pastel-harmonized Island panels (excluding Media):** Redesign Call, Notification, Charging, Download, and lightly unify Bluetooth, Ringer, Unlock, Timer/Pomodoro, Navigation, VN Live Activities, OTP, Wallet NFC, and Quick Panel with soft rounded pastel badges and **background/accent-matched Quick Controls buttons** (eliminating clashing hardcoded blue buttons).
- **Live Charging Telemetry:** Upgrade Charging panel with real `BatteryManager` metrics (`%`, `V`, `°C`, `A`, `W`) and a Material 3 Expressive scalloped/circular charging ring.
- **Zero-Truncation Companion App on `360 dp` (`CPH2781`):** Fix Top Header (`Dynamic.` / `System ...` / `OPPO CPH2781 ...`), Font Selector (`IBM Plex Sa...` / `Be Vietnam ...`), and Permissions numbering (`1 → 8` across `EN`, `VI`, `DE`).
- **Two-Stage Verified Delivery:** Verify Stage 1 live on OPPO `CPH2781` via ADB + unit tests before Stage 2 (`docs/index.html` sync & repo cleanup).

### Non-Goals
- **Do NOT redesign or strip features from Media Panel (`MediaOverlay.kt`):** Keep Media Panel, including phone battery and earbuds battery indicators, intact.
- **Do NOT rewrite the core Overlay Window Host / Dual-Mode Banking-Safe engine** or break 120Hz Compose `@Immutable` stability.
- **Do NOT add cartoon/novelty faces** (e.g., Wi-Fi smiley faces or overly cartoonish characters) — keep icons minimal, rounded, and pastel.
- **Do NOT use a wavy/squiggly progress bar for Download** — user explicitly requested a **clean, smooth horizontal bar** (`trơn ngang`).

### Anti-Goals (Failure Conditions Even If Build Succeeds)
- Any text truncation (`...`) in Top Header or Font Selector on `360 dp` width at `font_scale` `0.9` or `1.0`.
- Call Compact pill ignoring user's Compact Width slider.
- Any Expanded panel still showing a clashing hardcoded `PastelBlueAccent` Quick Controls button when the panel's accent is green/peach/mint/etc.
- Regression in Media Panel, Banking-Safe Mode, or any of the existing 42+ JVM unit tests.

---

## 3. Constraints

- **Stack:** Native Android (Kotlin 2.0.21, Jetpack Compose BOM `2024.10.01`, Material 3, `minSdk = 31`, `compileSdk/targetSdk = 35`).
- **Zero-Bloat Rule:** Zero new third-party dependencies. All custom shapes/rings/progress bars drawn with Compose `Canvas`.
- **Battery & 120Hz Discipline:** Zero background polling loops; all battery telemetry comes from existing `BatteryManager` / `ACTION_BATTERY_CHANGED` broadcasts; static GPU radial glows and lightweight `Canvas` draws only while visible.
- **Three-Language Parity:** All UI copy changes must be synchronized across `EnStrings.kt`, `ViStrings.kt`, and `DeStrings.kt`.
- **AMOLED Blend:** Overlay base surface stays `#000000` AMOLED pure black around the punch-hole cutout; accent tints come from the active 9-Zone Color Pack (`LocalIslandZoneColors`).

---

## 4. Approaches Considered & Selected

| Approach | Summary | Trade-offs | Decision |
|---|---|---|---|
| **Approach B (Selected)** | **2-Stage Modular Upgrade:** Stage 1 fixes all 4 bugs + adds shared pastel overlay primitives + redesigns non-Media Island panels + fixes `360dp` Companion App + adds unit tests + installs to OPPO `CPH2781` for live verification. Stage 2 (after user's on-device confirmation) syncs `docs/index.html` and cleans up `releases/` / `.gitignore` / `docs/`. | Adds one real-device verification checkpoint before updating the static web preview, preventing double-work if live visual tweaks are desired on `CPH2781`. | **Picked by User** |
| **Approach A** | Single continuous pass implementing Android App, Unit Tests, `docs/index.html`, and Repo Cleanup before first on-device test. | Faster single pass, but any visual tweak discovered on the physical phone would require updating `docs/index.html` twice. | Rejected |
| **Approach C** | Deep rewrite of `DynamicIslandOverlay` and `ExpandedQuickPanel` layout engine from scratch. | High regression risk to stable Media Panel, Banking-Safe engine, Split Bubble, and 120Hz performance. | Rejected |

---

## 5. Detailed Design Decisions (User-Approved)

### 5.1 Bug Fix #1 — Compact Call & Timer Width Compliance (`DynamicIslandOverlay.kt`, `CallAndNotifOverlay.kt`, `LiveActivityOverlay.kt`)
- **Root Cause:** `DynamicIslandOverlay.kt` lines 164–170 hardcode `minItemCompactW = 218f` for `CallIslandItem` and `232f` for `TimerIslandItem` when not in `SPLIT_DUAL`, overriding `profile.compactWidthDp`.
- **Design:**
  - Remove the `218f`/`232f` floors so `targetWidth` strictly respects `profile.compactWidthDp.coerceIn(84f, maxSplitPrimaryW).dp` (same floor `84f` as other compact items).
  - Extract a pure, JVM-testable helper (e.g., `resolveCompactPillWidthDp(...)`) so unit tests verify user width compliance for Call, Timer, and Split Dual.
  - **Adaptive Compact Call layout (`CompactCallContent`):**
    - Pass `pillWidthDp: Dp` (or `isCompactNarrow = targetWidth < 180.dp`) into `CompactCallContent`.
    - When narrow (`< 180.dp` or `isSplitDual`): left side shows **only the pastel rounded Call/MicOff icon badge**; right side shows **only the tabular elapsed time (`16:01`)** — hiding caller name and visualizer bars so nothing clips or pushes past the cutout.
    - When wider (`>= 180.dp`): optionally reveal compact caller name (left) and small visualizer bars (right) cleanly within bounds.
  - **Adaptive Compact Timer layout (`CompactTimerContent`):**
    - Similarly hide text label when pill width `< 185.dp`, showing `[Rounded Pastel Icon Badge] | [MM:SS]` cleanly without ellipsis.

### 5.2 Bug Fix #2 — Accurate Call Mic State & Privacy Indicator Dot (`OverlayWindowHost.kt`, `IslandNotificationService.kt`, `DynamicIslandOverlay.kt`, `CallAndNotifOverlay.kt`)
- **Root Cause:**
  1. `OverlayWindowHost` sets `micInUse = !configs.isNullOrEmpty()`, ignoring `AudioRecordingConfiguration.isClientSilenced` (API 29+) and `audioManager.isMicrophoneMute`.
  2. `DynamicIslandOverlay` overlays the orange Mic privacy dot on top of an active `CallIslandItem` even when the user muted Meet in-app.
  3. `CallAndNotifOverlay` unconditionally renders the Mic toggle button even when `item.hasMuteAction == false` (Google Meet's ongoing notification has no Mute action, so `isMuted` falsely defaults to `false`).
- **Design:**
  - **Privacy Mic detection (`OverlayWindowHost.kt`):** Compute `isMicTrulyActive(configs, isMicrophoneMute)` as:
    - `false` if `audioManager.isMicrophoneMute == true`, otherwise
    - `configs.any { !it.isClientSilenced }` (only count non-silenced active recording configurations).
  - **Call Privacy Dot suppression (`DynamicIslandOverlay.kt`):** When `state.primaryItem is CallIslandItem` (whether compact or expanded), suppress the redundant orange Mic privacy dot (`effectiveMicActive = state.isMicInUse && state.primaryItem !is CallIslandItem`); Camera green dot continues to display if camera hardware is genuinely open (non-torch).
  - **Call Panel Mic Button (`CallAndNotifOverlay.kt`):** Only render the Mic mute/unmute button when `item.hasMuteAction` is `true` (or `item.isDemo`). For Google Meet and other apps that omit a notification Mute action, hide the Mic button completely so it never shows a false "Mic ON" state.

### 5.3 Island Visual Overhaul — Streamlined Minimal-Rounded Pastel Language (All Non-Media Panels)

#### Shared Reusable Primitives (`OverlayComponents.kt`)
To enforce visual consistency across every non-Media panel without bloat:
1. **`PastelIconBadge`**: Clean circular or squircle (`RoundedCornerShape(14.dp)` / `CircleShape`) soft-tinted container (`accent.copy(alpha = 0.18f)`, hairline `0.75.dp` border `accent.copy(alpha = 0.34f)`, crisp rounded icon tinted `accent`) — replaces heavy multi-ring halos and clashing raw launcher icons.
2. **`ToneMatchedControlsButton`**: Quick Controls shortcut (`Icons.Rounded.Widgets`) that accepts the **host panel's `accent: Color`** (tinted `accent.copy(alpha = 0.16f)` fill, `accent.copy(alpha = 0.38f)` border, `accent` icon tint) instead of hardcoded `PastelBlueAccent`. Every panel that exposes Quick Controls uses this so it blends seamlessly with the panel background.
3. **`ScallopedChargingRing`**: Lightweight `Canvas`-drawn Material 3 Expressive scalloped/organic circular progress ring (subtle 10–12 soft lobes around the circle with smooth progress sweep + center lightning bolt) inspired by `feedback/9.jpg`, 0% idle animation loop (updates cleanly on battery % change).
4. **`SmoothCapsuleProgressBar`**: Clean, flat, rounded horizontal progress bar (`height = 6.dp`, full pill caps, `accent` active fill on `Color.White.copy(alpha = 0.14f)` track) — explicitly **not wavy** per user request.
5. **`ExpressivePillButton`**: Soft pastel rounded pill action button (`height = 38.dp`, `RoundedCornerShape(19.dp)`), primary variant uses soft pastel fill (`accent`) with dark contrast ink (`OverlayOnAccent`), secondary variant uses subtle `accent.copy(alpha = 0.18f)` fill with crisp `accent`/white text — inspired by `feedback/8.jpg`.

#### Panel-by-Panel Redesign

1. **Expanded Call Panel (`CallAndNotifOverlay.kt`):**
   - **Remove:** Duplicate `"Tap to return to..."` text line (for ongoing calls, show clean `Meet · 16:43` badge/meta line instead of duplicating `Return to Call`), remove the **Settings gear button** completely, and remove the bright white/yellow unstyled Meet launcher icon halo.
   - **Header Row:** Soft pastel circular icon/avatar container (`44.dp`, dimmed/toned smoothly into AMOLED dark when using app icon, or clean cropped contact avatar when a real person avatar exists) + `appName · 16:43` (or `Incoming call`) in pastel green/red + bold `callerName` + **`ToneMatchedControlsButton(accent = callAccent)`** on top-right.
   - **Action Row:**
     - *Incoming call:* `[Decline]` (soft pastel coral pill) + `[Answer]` (soft pastel mint pill).
     - *Ongoing call:* `[Return to Call]` (soft pastel green-tinted pill) + `[Mic]` (**only if `item.hasMuteAction || item.isDemo`**) + `[End]` (soft pastel coral/red pill if `item.hasDeclineAction`).

2. **Compact & Expanded Notification Panel (`CallAndNotifOverlay.kt`) — Inspired by `feedback/8.jpg`:**
   - **Compact (`TransientNotificationContent`):**
     - Pass active pill width (`notifWidthDp`).
     - When compact/narrow (`< 190.dp`): ultra-clean around the punch-hole like `8.jpg` — Left: soft pastel rounded app icon (`24.dp`); Right: circular sender avatar (or pastel notification dot if no avatar).
     - When wider (`>= 190.dp`): smoothly includes truncated sender name (left) and concise message preview (right).
   - **Expanded (`ExpandedNotificationContent`):**
     - Pure AMOLED dark card with subtle pastel accent tint.
     - **Top Row (tap anywhere on row to open app or ColorOS Floating Window):** Circular sender avatar (`42.dp`) with a tiny bottom-end circular app icon badge (`16.dp`, dark ring cutout) + Sender Name (`14.sp` bold) on left, relative timestamp (`Now` / `1m` formatted cleanly in `EN/VI/DE`) on top-right (replaces the extra Floating/Open button chrome — keeps Floating Window tap behavior seamlessly!) + message body (`2–3` lines, clean readability).
     - **Bottom Action Row:** Clean centered/balanced pastel pill buttons (`[Reply]` + `[Mark as read]`) styled after `8.jpg`, switching smoothly to the inline quick-reply bar when `[Reply]` is tapped.

3. **Compact & Expanded Charging Panel (`SystemAlertsOverlay.kt`, `SystemEventReceiver.kt`, `IslandModels.kt`) — Inspired by `feedback/9.jpg`:**
   - **Data Model (`ChargingIslandItem`):** Add optional real telemetry fields (defaulting to `null` for backward compatibility):
     - `voltageVolts: Float? = null` (from `BatteryManager.EXTRA_VOLTAGE / 1000f`)
     - `temperatureC: Float? = null` (from `BatteryManager.EXTRA_TEMPERATURE / 10f`)
     - `currentAmps: Float? = null` (from `abs(BATTERY_PROPERTY_CURRENT_NOW)` normalized to Amps)
   - **Compact (`TransientChargingContent`):** Clean pastel circular plug/bolt badge on left + crisp `%` (with optional `VOOC`/`W` when wide enough) on right.
   - **Expanded (`ExpandedChargingContent`):**
     - Left: **`ScallopedChargingRing`** (`48.dp`, pastel green/mint) with centered lightning icon.
     - Middle: Clean 2-row × 3-column tabular stats grid (matching `9.jpg`):
       - Col 1: `SuperVOOC` / `Charging` (top) & **`85%`** (bottom, bold pastel accent)
       - Col 2: **`3.9 V`** (top) & **`36.5°C`** (bottom) *(gracefully hides/falls back cleanly if unavailable)*
       - Col 3: **`≈ 4.2 A`** (top) & **`33 W`** (bottom)
     - Right: **`ToneMatchedControlsButton(accent = SuperVoocGreen)`**.

4. **Compact & Expanded Download Panel (`LiveActivityOverlay.kt`) — Inspired by `feedback/10.jpg` (with Smooth Horizontal Bar):**
   - **Compact (`CompactDownloadContent`):** Soft pastel squircle download/upload icon badge on left + clean circular progress ring & `%` on right.
   - **Expanded (`ExpandedDownloadContent`):**
     - Clean single-header row: Soft pastel squircle badge (`40.dp`) + single-line `AppName · 68%` (or `Title · 68%`) + **`ToneMatchedControlsButton(accent = accent)`** on right.
     - Directly beneath: **`SmoothCapsuleProgressBar`** (`trơn ngang`, smooth rounded ends, pastel fill, zero wave).

5. **Light Pastel & Tone-Match Unification for Remaining Non-Media Panels:**
   - **Bluetooth (`SystemAlertsOverlay.kt`):** Soft pastel squircle/circle headphone badge, clean 1-line device name + battery %, **`ToneMatchedControlsButton(accent = ZoneAudioAccent)`** (no longer hardcoded blue).
   - **Ringer & Unlock (`SystemAlertsOverlay.kt`):** Clean soft pastel circular/pill icon badges on compact pills (minimal rounded icons, zero visual clutter).
   - **Timer / Pomodoro, Navigation, VN Live Activities, OTP, Wallet NFC (`LiveActivityOverlay.kt`, `VnAndOtpOverlay.kt`, `SystemAlertsOverlay.kt`):** Consistent `PastelIconBadge` + `ExpressivePillButton` styling so every panel feels like one cohesive family.
   - **Expanded Quick Panel (`ExpandedQuickPanel.kt`):** Keep existing 3-page layout (`Controls / Apps / Calendar`) intact; polish only spacing, accent alignment, and any minor text clipping.
   - **Media Panel (`MediaOverlay.kt`):** **Untouched** (battery & earbuds indicators and all Music Studio controls remain intact).

### 5.4 Bug Fix #3 — Permissions Numbering (`EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt`, `SystemTab.kt`)
- **Root Cause:** `permAccessibilityTitle` (`"2. ..."`) is no longer in the 8-item permissions checklist, while `permLocationTitle` had no numeric prefix, resulting in `1, 3, 4, 5, 6, 7, [none], 8`.
- **Design:**
  - Renumber the 8 checklist items sequentially `1.` through `8.` identically across `EnStrings.kt`, `ViStrings.kt`, and `DeStrings.kt`:
    1. Restricted Settings (`1. ...`)
    2. Notification & Media Access (`2. ...`)
    3. Unrestricted Battery & Auto-Launch (`3. ...`)
    4. Bluetooth Earbuds Info (`4. ...`)
    5. Quick Brightness Slider (`5. ...`)
    6. Google Calendar Agenda (`6. ...`)
    7. Coarse Location — Weather (`7. ...`)
    8. NFC Contactless Tap Detection (`8. ...`)
  - Clean `permAccessibilityTitle` (used standalone in the Banking-Safe / Onboarding context) by removing the stale `"2. "` prefix.
  - Add a unit test asserting that all 8 checklist permission titles start with `"1. "` through `"8. "` in all 3 locales (`EN`, `VI`, `DE`).

### 5.5 Bug Fix #4 — Zero-Truncation Companion App Layout for `360 dp` (`MainScreen.kt`, `SystemTab.kt`)
- **Root Cause:** On OPPO `CPH2781` (`360 dp` logical width), placing Mini-Island + Title + Subtitle + 3-button Theme Capsule + 3-button Language Capsule on a single horizontal row leaves only ~`96 dp` for Title/Subtitle. Placing `"IBM Plex Sans"` / `"Be Vietnam Pro"` / `"System"` in a 3-column single-line `SegmentedPillBar` leaves only ~`98 dp` per item.
- **Design (preserving all buttons at full usability, adapting cleanly to device width & font scale):**
  - **2-Row `LiquidGlassTopHeader` (`MainScreen.kt`):**
    - **Row 1:** `[Mini-Island AMOLED Emblem]` + `[Full Tab Title]` (`weight(1f)`, `maxLines = 1`, `17–18.sp` bold) on the left + compact glass badge `[v5.1.0 · 120Hz]` (`9.5.sp` tabular) on the right — fits even longer `VI` / `DE` tab titles without truncation.
    - **Row 2:** `[Device Model: OPPO CPH2781]` (`DeviceOemProfile.deviceDisplayName`, `weight(1f)`, full text visible) on the left + full `[Dark | Light | Auto]` Theme capsule & `[EN | VI | DE]` Language capsule on the right.
    - Verified width budget on `360 dp`: Row 1 gives ~`198 dp` for tab title alongside Mini-Island (`~42 dp`) + `v5.1.0 · 120Hz` pill (`~80 dp`); Row 2 gives ~`155 dp` for `OPPO CPH2781` alongside full Theme (`~84 dp`) + Language (`~86 dp`) capsules → **100% of information preserved with 0% ellipsis** at `font_scale = 0.9`, `1.0`, and `1.15`.
  - **2-Line Selectable Font Cards (`SystemTab.kt`):**
    - Replace the single-line `SegmentedPillBar` for fonts with a **3-column selectable glass card row** (`Row` with `spacedBy(8.dp)`), where each card displays the full font name cleanly across 2 balanced centered lines (`IBM Plex` / `Sans`, `Be Vietnam` / `Pro`, `System` / `Default`) rendered in its own respective typeface! Zero ellipsis on `360 dp` at any normal font scale.

### 5.6 Bug Fix #5 — Messenger / E2EE Auto-Sensitive False Positives (`IslandNotificationService.kt`)
- **Root Cause:** `shouldForceMaskSensitive()` (`IslandNotificationService.kt:535-594`) sets `forceMaskAlways = true` ("App Lock protected", masking even on unlocked screens!) on four false-positive heuristics:
  1. `kl.contains("encrypt")` in notification extras — triggers on Facebook Messenger End-to-End Encryption (E2EE) keys (`is_encrypted`, etc.).
  2. `notification.publicVersion` containing `"sensitive notification"` / `"nội dung nhạy cảm"` / `"đã bị ẩn"` — triggers on standard Android lockscreen placeholders even while the phone is unlocked.
  3. `notification.visibility == Notification.VISIBILITY_SECRET` — a lockscreen visibility flag, NOT an unlocked-screen App Lock signal (`isSensitive` already masks it on lockscreen when `maskSensitiveOnLockscreen = true`).
  4. `ranking.hasSensitiveContent()` — Android 15 system heuristic for OTP/sensitive lockscreen redaction, not ColorOS App Lock.
- **Design:**
  - Extract a pure JVM-testable helper `NotificationSensitivityPolicy.shouldForceMaskAlways(...)` so unit tests verify every case.
  - `forceMaskAlways = true` ONLY when:
    1. User explicitly enabled Lock/Sensitive for that package in Per-App Rules (`prefs.sensitiveNotificationPackages.contains(pkg)`), OR
    2. Notification extras explicitly carry an OEM App Lock flag (`applock`, `app_lock`, `oplus_hide_content`, `coloros_hide_content` — NOT generic `"encrypt"` or `"sensitive_content"`), OR
    3. `publicVersion` explicitly names App Lock (`"app lock"`, `"ứng dụng bị khóa"` — NOT generic Android lockscreen redaction text `"sensitive notification"` / `"nội dung nhạy cảm"`).
  - Keep lockscreen privacy intact: `isSensitive = forceMask || notification.visibility != Notification.VISIBILITY_PUBLIC` still hides `VISIBILITY_PRIVATE`/`VISIBILITY_SECRET` notifications **only while the device is locked** and `maskSensitiveOnLockscreen` is enabled.

### 5.7 Stage 2 (After User's On-Device Approval on OPPO `CPH2781`)
1. **Sync Web Preview (`docs/index.html`, `docs/css/`, `docs/js/`):** Update interactive preview panels (Call, Notification, Charging with live stats & scalloped ring, Download with smooth horizontal bar, Companion App 2-row Header, 2-line Font cards, 1→8 Permissions) to match `v5.1.0`.
2. **Repository Cleanup & Hygiene:**
   - Add `feedback/` (and `.agents/` if untracked local tooling) to `.gitignore` so user test artifacts are never accidentally committed.
   - `releases/` policy: Keep **only `DynamicIsland-v4.7.1-release.apk` (latest stable fallback) + the newly built `DynamicIsland-v5.1.0-release.apk`** and remove the 9 older untracked APKs (`v3.3.0`–`v4.7.0`). (`releases/*.apk` remains in `.gitignore`.)
   - `docs/` policy: **Keep all existing markdown file paths intact** (`DESIGN.md`, `PREVIEW.md`, `PROJECT_HISTORY.md`, `PROJECT_MASTER_SUMMARY.md`, `RELEASE_NOTES_v4.5_to_v4.7.1.md`) so zero README/external links break; update `CHANGELOG.md`, `README.md`, and `docs/index.html` (+ CSS/JS) for `v5.1.0`.

---

## 6. Verification & Testing Strategy

- **Unit Tests (`./gradlew testDebugUnitTest`):**
  - Compact width arbitration test: Call & Timer honor `profile.compactWidthDp` (no `218dp`/`232dp` override), Split Dual behaves accurately, narrow-mode threshold triggers cleanly.
  - Mic privacy & mute test: silenced recording config (`isClientSilenced = true`) or `isMicrophoneMute = true` yields `micActive = false`; Call active suppresses redundant orange mic dot.
  - Battery telemetry parsing test: `voltageV`, `temperatureC`, `currentA`, `estimatedWatts` extraction & clamping.
  - Permissions numbering test: all 8 permission titles are numbered `1.`–`8.` sequentially in `EN`, `VI`, and `DE`.
- **Build & Live On-Device Verification (OPPO `CPH2781` via USB):**
  - Run `./gradlew testDebugUnitTest` (0 failures) and `./gradlew assembleRelease` (0 errors/warnings).
  - Install updated APK to `CPH2781` via ADB (`adb install -r`) and verify live:
    - Compact Call width scaling (narrow & wide) + Expanded Call (no duplicate text, no Settings gear, color-matched Controls, no false Mic button on Meet).
    - Notification Compact & Expanded (Ảnh 8 style).
    - Charging Expanded (scalloped ring + real `V / °C / A / W` stats) & Download Expanded (smooth horizontal bar).
    - Companion App Top Header, Font Selector, and Permissions `1–8` on `360 dp` screen with zero `...`.

---

## 7. Left to the Builder

- Exact dp micro-adjustments (within `±2 dp`) and color alpha tuning (within `±0.06f`) for visual balance on the `360×791 dp` OPPO AMOLED screen.
- Helper naming and internal file placement within existing packages (`ui/overlay/OverlayComponents.kt`, `core/coordinator/IslandStateEngine.kt` or `ui/overlay/`, `app/src/test/`).
- Exact relative timestamp formatter implementation for Notification Expanded (`Now` / `Vừa xong` / `Jetzt`, `1m`, etc.).
