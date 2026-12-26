# Dynamic Island for Android (`v5.3.0` — Rainbow Line Chalk & Matte OLED Edition)

[![Android CI](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml/badge.svg)](https://github.com/ths04mdat/dynamic-island-android/actions/workflows/android-ci.yml)
[![Version](https://img.shields.io/badge/release-v5.3.0-8ECAE6?style=flat)](https://github.com/ths04mdat/dynamic-island-android/releases/tag/v5.3.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%20%2B%20Compose-CBA6F7?style=flat)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-12%E2%80%9315%20(API%2031--35)-A6E3A1?style=flat)](https://developer.android.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-F9E2AF?style=flat)](LICENSE)

> **Languages:** **English** • [Tiếng Việt (README.vi.md)](README.vi.md) • [Design System (`DESIGN.md`)](DESIGN.md) • [**North-Star Audit & Roadmap (`v5.4 → v6.0`)**](docs/NORTH_STAR_AUDIT_AND_ROADMAP.md)

A **native, zero-bloat, 120Hz Dynamic Island** built with **Kotlin 2.0 + Jetpack Compose + Material 3**, engineered from the ground up for centered and off-center punch-hole AMOLED Android devices (first-class tuning for **OPPO / OnePlus / Realme ColorOS 15** with Multi-OEM support for Samsung, Xiaomi, and Pixel).

Built on the **v5.2.0 Tactile Bento & 100% Opaque Matte OLED** foundation and elevated in **v5.3.0** into the **Chalk-on-Blackboard × ToQGer Rainbow Line** design language, **Dynamic Island for Android** features a **Banking-Safe Dual-Mode Architecture** (runs smoothly with **zero Accessibility Service**), **129 hand-drawn pure-vector Chalk Icons** (100% `<path>` — zero SVG `<filter>` / `feTurbulence` / `backdrop-filter`), a **Chalk + Train Express Music Studio**, **ToQGer Station Dispatch Notifications**, **true edge-to-edge full-width Expanded Panels** (escaping Android's 320dp `WRAP_CONTENT` dialog cap), **Study & Deep Focus tools**, **6 curated 9-zone pastel palettes** (defaulting to **Rainbow Line Chalk** + **Patrick Hand** / **Be Vietnam Pro** / **IBM Plex Sans**), and **zero third-party network/analytics/ad SDKs** (`< 5 MB` signed R8 Release APK).

---

## Highlights

### v5.3.0 Rainbow Line Chalk & Matte OLED Design System
- **100% Opaque Matte OLED Blackboard + Tactile Bento**: True `#000000` Island shell and `#0D0F12` / `#15181E` / `#1F242E` layered cards with round-cap compensated fine chalk dashed borders (`drawWithContent`, `1.25dp` stroke, `3.0dp` dash / `3.2dp` gap), `<= 4.5%` deterministic chalk dust (never over small text), 120Hz tactile mochi press physics, and zero blur/glass overdraw.
- **129 Pure-Vector Chalk Icons (Single-Source 80/20 Pipeline)**: Authored in [`design-system/chalk-icons-catalog.json`](design-system/chalk-icons-catalog.json), validated with `scripts/validate_chalk_icons.mjs`, and compiled into `ChalkIcons.kt` (136 Android symbols, isolated `PathParser` per stroke) and `docs/js/icons.js` (125 Web keys) — 22.5% hero ToQGer Railway motifs + 77.5% crisp chalk system silhouettes.
- **Vietnamese Display & Tabular Typography**: Bundled offline **Patrick Hand** (`>= 15sp` headers, station signs, song/sender titles, action labels) paired with **Be Vietnam Pro** / **IBM Plex Sans** (`tabularTextStyle()` enforcing `tnum` without falling back to system Roboto).
- **ToQGer Station Dispatch & Full-Width / Snug-Height Overlay Engine**:
  - **4-Station Floating Bottom Dock** with bottom scrim, symmetric **ChalkSwitch** toggles, and **ChalkRailwaySlider** tracks with slanted sleepers & rainbow chalk progress.
  - **Station Dispatch Notification Panel**: `[🚂 App] ──╪──╪──╪── ● Now` dp-scaled railway header, single timestamp, curved flush `3dp` pastel left ticket border (`drawWithCache` crescent matching Web Preview), and `Patrick Hand` action pills.
  - **True Edge-to-Edge Width & Dynamic Anti-Squish Heights**: Custom `OverlayRootContainer` escapes Android's 320dp `WRAP_CONTENT` cap (`360dp` edge-to-edge on 1080p @ 480dpi, up to `440dp` on wider displays), while `resolveExpandedTopClearanceDp` & `resolveExpandedHeightDp` collapse every panel to its true snug height when pulled down (eliminating sagging floors and ensuring Media's `32dp` bottom dock never squishes with 1L/2L Lyrics or Queue open).

### Banking-Safe Dual-Mode Engine
- **Banking-Safe Mode (Default — Zero Accessibility)**: Renders via `TYPE_APPLICATION_OVERLAY` + Android 15 `WindowContext` inside a silent foreground keep-alive host, keeping strict banking and ride-hailing apps (VietinBank, Techcombank, Vietcombank, Green SM, etc.) happy.
- **True `WindowManager.removeView()`**: Detaches the overlay window completely when paused or hidden so zero invisible overlay remains active.
- **1-Tap ColorOS / Android Quick Settings Tile + Auto-Resume Timer**: Pause the overlay in 1 tap before opening a banking app and let it automatically resume after `3 / 5 / 10 min`.
- **Optional Full Lockscreen Mode**: Switch to `AccessibilityService` (`canRetrieveWindowContent="false"`) anytime for lockscreen Island, instant Screenshot/Lock tiles, and per-app hide rules — and disable it back in 1 tap via `disableSelf()`.

### Music Studio (Album-Synced & Zero Background Drain)
- **Live Synced Lyrics (LRCLIB + Offline Disk Cache)**: 1-line or 2-line preview with `±0.5s` sync offset, eighth-note accents, 100-track offline disk cache (`< 500 KB`), tap-to-copy lyric line, and instant shutdown when collapsed.
- **Interactive Play Queue & Multi-Session Switcher**: Browse and jump to upcoming Spotify / YouTube Music tracks right inside the Island, or switch between active audio apps (`SPOTIFY ▾`).
- **Chalk + Train Express Controls & Sleep Timer**: Hand-drawn railway transport icons (Locomotive Play, Semaphore Pause, Buffer-Stop Prev/Next, X-Switch Shuffle, Turnaround Loop Repeat + Patrick Hand `"1"`), clean matte inner button rims, rainbow railway seekbar, Heart/Like (`CustomAction`), volume rail, and gentle `15 / 30 / 45m / End of Track` Sleep Timer with 5-second audio fade-out.
- **Spinning Vinyl Split Bubble & Grayscale App Fallback**: Smooth GPU-rotated album vinyl bubble in Split Island multitasking; local audio without album art renders a sleek **grayscale app icon** that blends cleanly into AMOLED black.

### Study & Deep Focus
- **Pomodoro Timer + Focus Mute**: Presets (`25/5`, `50/10`, Custom) pair automatically with your Music vinyl bubble; **Focus Mute** blocks distracting Island popups during focus phases while preserving them in Android's notification shade (always letting incoming `P0_CALL` through) and tracking your daily focus sessions.
- **Google Calendar Day / Week / Next-Week + Quick Exam Schedule (`+`) & Alarm Clock**: Zero-polling on-demand reader showing ISO 8601 week numbers (`W50` / `T50` / `KW50`), `This Week ↔ Next Week` switcher, a highlighted `≤ 2h` countdown banner, a dedicated **`+` Quick Schedule Creator** (3-item card: *Start–End Time • Subject • Room*, Date/Time + exam presets + quick duration, compact *Once / Weekly / Daily* repeat, active App Color Pack swatches), and a built-in **Alarm Clock** (`AlarmManager.setAlarmClock()`, custom weekday repeat, ringtone picker, vibration, and pulsing P0 Island ringing effect with horizontal swipe-to-dismiss).
- **Quick Study Pin**: 1-line note/formula/to-do editable both on the Home screen and inline directly inside Dynamic Island Controls.

### Design System, Daily Utilities & Multi-OEM Polish
- **IBM Plex Sans, Be Vietnam Pro & System Typography**: Bundled **IBM Plex Sans** (Variable + `tnum` tabular numerals) and **Be Vietnam Pro** (Regular/Medium/SemiBold/Bold — crafted for Vietnamese & Latin) with 1-tap switching to **System**.
- **6 Curated 9-Zone Semantic Color Packs (Dark AMOLED + Light WCAG AA)**: **Catppuccin (Mocha / Latte)** *(default)*, **Pastel Ocean**, **Rosé Pine**, **Nord Arctic**, **Matcha Sage**, and **Graphite Pro** — Media Panel stays exempt and adapts dynamically to album art.
- **3 Live Languages**: Instant hot-switch across **English (`EN`)**, **Vietnamese (`VI`)**, and **German (`DE`)** for both app and overlay.
- **Daily Controls & Smart Alerts**:
  - Customizable **4 Quick Controls** (Torch with multi-step brightness, Pomodoro, 5m Timer, Calculator, Bank Safe, Sleep Timer, Screenshot, Lock).
  - **Hybrid Weather** (passive Weather notification capture + on-demand Open-Meteo cache, 0% GPS drain) & **3 Idle Pill Info Modes** (`Network / Weather / Clock`).
  - **Auto-Brightness toggle**, **Charge Limit Alert** (`80%–100%`), **Camera & Mic Privacy Glow Dots**, **Ghost Mode** (`FLAG_SECURE` hidden in screenshots/recordings), **Landscape Game Auto-Hide**, **Floating Window notifications** (ColorOS `windowingMode = 100` / AOSP Freeform fallback), and **4-Layer Contactless NFC / Transit Tap Detection** (animated radar waves → checkmark even for `0đ` no-receipt transit taps like HCMC Bus T10 Visa in Google Wallet).
- **Zero-Permission JSON Backup & 3-Step Onboarding**: Export/import all preferences and `6 × 2` Home/Lock calibration profiles via Android SAF (`0` storage permissions).

---

## Architecture

```mermaid
flowchart TD
    subgraph Providers["1. Event & Data Providers"]
        N_SVC["IslandNotificationService\nMulti-Session Media • Queue • Allowlist Notifs\nCalls/Meet • Wallet/NFC • Maps • Passive Weather"]
        S_RCV["SystemEventReceiver\nSuperVOOC 80W • BT Audio Profiles • NFC State • Ringer"]
        LYR["LyricsProvider\nLRCLIB 3-Tier • L1 RAM + L2 Disk Cache"]
        CAL["CalendarAgendaProvider\nToday • This Week • Next Week • <=2h Countdown"]
        ENG["InternalTimerEngine & WeatherProvider\nPomodoro + Focus Mute • Open-Meteo 45m Cache"]
    end

    subgraph Core["2. State Coordinator, Theme & Storage"]
        COORD["IslandStateCoordinator\nP0..P4 Priorities • Split Dual • Deferred Queue\nBanking Auto-Resume • Charge Alert • Daily Stats"]
        PREFS["PreferencesRepository + SettingsBackupManager\nJetpack DataStore + SAF JSON Export/Import"]
        OEM["DeviceOemProfile + SafeSettingsManager\nMulti-OEM Cutout & Floating Mode • 3-Layer Safe Restore"]
        THEME["Rainbow Line Chalk + 6 9-Zone Packs\n129 ChalkIcons • Patrick Hand / Be Vietnam Pro / IBM Plex (tnum)"]
    end

    subgraph Services["3. Dual-Mode Overlay Engine"]
        HOST["OverlayWindowHost + OverlayRootContainer\nBANKING_SAFE (WindowContext) | FULL_ACCESSIBILITY\nEscapes 320dp Cap • True removeView() • Ghost Mode • NFC Watcher"]
        KEEP["IslandKeepAliveService (Default Host) & IslandQuickTileService"]
        ACC["IslandAccessibilityService (Optional Full Mode)"]
    end

    subgraph UI["4. Modular 120Hz Overlay & 4-Tab Compose App"]
        OVL["DynamicIslandOverlay • MediaOverlay • CallAndNotifOverlay\nLiveActivityOverlay • SystemAlertsOverlay • SplitBubbleOverlay\nExpandedQuickPanel • OverlayComponents"]
        APP["MainScreen (Home • Features • Style • System)\n+ Onboarding Wizard • QuickControls / QuickApps / Rules Pickers"]
    end

    Providers --> COORD
    PREFS --> COORD
    OEM --> COORD
    COORD --> HOST
    KEEP --> HOST
    ACC --> HOST
    HOST --> OVL
    THEME --> OVL
    THEME --> APP
    APP --> PREFS
    APP --> COORD
```

---

## Build & Installation

### Requirements
- **JDK 17** & **Android SDK 35** (`minSdk = 31` / Android 12+)
- **Zero external secrets needed**: if `signing.properties` is absent, Release builds automatically fall back to local debug signing. To sign with your own keystore, copy [`signing.properties.example`](signing.properties.example) to `signing.properties` (gitignored).

### Build, Test & Install via ADB
```bash
# 1. Run all 72 JVM unit tests (Chalk WCAG AA, 136-icon PathParser, Overlay geometry, Lyrics, Backup, Calendar, StateEngine)
./gradlew testDebugUnitTest

# 2. Build minified & shrunk Release APK (~4.9 MB)
./gradlew assembleRelease
```

On Windows PowerShell with an OPPO / Android device connected via USB Debugging:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\install_to_oppo.ps1
```
> **Banking-Safe tip**: After installing the APK over USB, unplug the cable and turn **Developer Options & USB Debugging OFF** so strict banking apps run without warnings.

---

## Documentation & Interactive Preview
- **[North-Star Scientific Audit & Master Roadmap (`docs/NORTH_STAR_AUDIT_AND_ROADMAP.md`)](docs/NORTH_STAR_AUDIT_AND_ROADMAP.md)** — official engineering & UI/UX Pro Max audit for OPPO A6 Pro 5G (`CPH2781_16.0.5.1601`), locked `/grill-me` decisions, complete bug-fix playbook (`A1–A14`), 18-feature gap matrix, *Fluid Rail* responsive spec, and 4-release plan (`v5.4.0 → v6.0.0`) · [Project AI Rules (`AGENTS.md`)](AGENTS.md)
- **[Interactive Live Web Preview (`docs/index.html`)](https://ths04mdat.github.io/dynamic-island-android/)** — experience 100% of v5.3.0 Rainbow Line Chalk states, ToQGer Station Dispatch notifications, Chalk + Train Media Deck, 6 Color Packs, Patrick Hand / Be Vietnam Pro / IBM Plex fonts, 4-Station Companion App & all 9 Dialogs live offline in your browser (see [`docs/PREVIEW.md`](docs/PREVIEW.md) & [`docs/chalk-preview.html`](docs/chalk-preview.html))
- [Rainbow Line Chalk Design System (`DESIGN.md`)](DESIGN.md)
- [Vietnamese README (`README.vi.md`)](README.vi.md)
- [Release Changelog (`CHANGELOG.md`)](CHANGELOG.md)
- [Initial Architecture Spec (`docs/DESIGN.md`)](docs/DESIGN.md)
- [Full Engineering & Product Summary (`docs/PROJECT_MASTER_SUMMARY.md`)](docs/PROJECT_MASTER_SUMMARY.md)
- [Complete Version History (`docs/PROJECT_HISTORY.md`)](docs/PROJECT_HISTORY.md)
- [Security & Privacy Policy (`SECURITY.md`)](SECURITY.md) • [Contributing (`CONTRIBUTING.md`)](CONTRIBUTING.md)

## Acknowledgments
- [Catppuccin](https://catppuccin.com/), [Rosé Pine](https://rosepinetheme.com/), and [Nord](https://www.nordtheme.com/) for open color design inspiration.
- [IBM Plex Sans](https://github.com/IBM/plex) (SIL OFL 1.1) for crisp multi-script typography.
- [LRCLIB](https://lrclib.net/) and [Open-Meteo](https://open-meteo.com/) for free, key-free public APIs.

## License
Released under the [MIT License](LICENSE) © 2026 [ths04mdat](https://github.com/ths04mdat).
