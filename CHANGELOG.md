# Changelog

All notable changes to **Dynamic Island for Android** are documented in this file.

> **Ghi chú kỹ thuật chi tiết & cẩm nang vá lỗi (`v4.5.0 → v4.7.1`)**: Xem [docs/RELEASE_NOTES_v4.5_to_v4.7.1.md](docs/RELEASE_NOTES_v4.5_to_v4.7.1.md) để tra cứu nhanh từng tính năng, tệp mã nguồn, hàm cốt lõi, khóa DataStore, quyền Android và bản đồ triệu chứng → điểm vá.

## [5.3.0] — 2026-12-23 (Rainbow Line Chalk & Tactile Matte OLED Edition)
### Major Design System Overhaul (Built on `v5.2.0` Tactile Bento & 100% Opaque Matte OLED)
- **Chalk-on-Blackboard × ToQGer Rainbow Line Visual Language (`DESIGN.md`, `TactileSurfaceTokens.kt`, `TactileBentoSurface.kt`, `ColorPacks.kt`)**:
  - Replaced translucent glass layers with **100% opaque Matte OLED Blackboard surfaces** (`#000000` Island shell, `#0D0F12` canvas, `#15181E` Bento cards, `#1F242E` inner tiles), **120Hz tactile mochi press physics** (`tactilePressClickable`), deterministic `<= 4.5%` chalk dust texture (never rendered over small text), and WCAG AA verified Dark & Light contrast across all 6 Color Packs (with **Rainbow Line Chalk** ToQGer pastel palette as flagship default).
  - Upgraded `Modifier.chalkDashedBorder` with `drawWithContent` (always crisp over ambient glow) and **round-cap compensated dash intervals** (`TactileSurfaceTokens.computeRoundCapDashIntervals`, default `1.25dp` stroke, `3.0dp` visual dash / `3.2dp` visual gap) so Android AMOLED strokes match the refined fine chalk stitching of the Web Preview instead of over-extending dashes by `+strokeWidth`.
- **Single-Source 129-Icon Pure-Vector Chalk Pipeline (`design-system/chalk-icons-catalog.json`, `scripts/generate_chalk_icons.mjs`, `scripts/validate_chalk_icons.mjs`, `ChalkIcons.kt`, `docs/js/icons.js`)**:
  - Migrated all **30 Android UI files** (`0` leftover Material `Icons.Rounded.*`) and the offline Web Preview to a single pure-vector `<path>` catalog (129 unique icons: 22.5% hero ToQGer Railway motifs + 77.5% crisp chalk system silhouettes; 136 Android symbols, 125 Web keys; `0` SVG `<filter>` / `feTurbulence` / `backdrop-filter`).
  - Isolated `PathParser` node lists per stroke in `ChalkIcons.kt` to prevent multi-path icon distortion.
- **Bundled Vietnamese Display & Tabular Typography (`Typography.kt`, `res/font/patrick_hand_regular.ttf`)**:
  - Bundled offline **Patrick Hand** for display headers, station signs, song/sender titles, and action buttons (`>= 15sp` with Vietnamese stacked-diacritic-safe line heights), paired with **Be Vietnam Pro** & **IBM Plex Sans** via `tabularTextStyle()` so numeric counters keep the selected font family without falling back to system Roboto.
- **Chalk + Train Express Media Deck & ToQGer Station Dispatch Notifications (`MediaOverlay.kt`, `CallAndNotifOverlay.kt`, `OverlayComponents.kt`)**:
  - Rebuilt Expanded Media with ToQGer Station Board chrome, clean matte inner button rims, rainbow **ChalkRailwaySlider** seekbar, and hand-drawn locomotive/semaphore transport icons.
  - Redesigned Expanded Notifications with a deduplicated single-timestamp `[🚂 App] ──╪──╪──╪── ● Now` railway header (dp-scaled round-cap compensated `ChalkRailDivider`), curved flush `3dp` pastel left ticket border (`drawWithCache` crescent `Path` matching CSS `border-left: 3px solid; border-radius: 12px`), and `Patrick Hand` action pills.
  - Upgraded the Companion App shell (`MainScreen.kt`, `UiComponents.kt`) with the **4-Station Floating Bottom Dock** (with bottom scrim), symmetric **ChalkSwitch**, and **ChalkRailwaySlider**.

### Fixed (Overlay Geometry, Real-Device Parity & Anti-Squish Budgets)
- **Escaped Android's `320dp` `WRAP_CONTENT` Overlay Width Cap (`OverlayWindowHost.kt`, `IslandOverlayLayoutPolicy.kt`, `AppearanceTab.kt`)**: Added custom `OverlayRootContainer` signaling `View.MEASURED_STATE_TOO_SMALL` so Expanded Panels resize edge-to-edge across the full physical screen width (`360dp` on 1080p @ 480dpi, up to `440dp` on wider displays) with zero slider dead zone.
- **Dynamic Non-Sagging Expanded Heights & Lyrics Drawer Anti-Squish Budgets (`IslandOverlayLayoutPolicy.kt`, `DynamicIslandOverlay.kt`, `CallAndNotifOverlay.kt`, `MediaOverlay.kt`, `ExpandedQuickPanel.kt`, `OverlayComponents.kt`)**:
  - Replaced bloated static expanded height floors (`156–256dp`) and oversized `+8dp` cutout forehead clearance with `resolveExpandedTopClearanceDp(...)` (trimming OS cutout safe-buffer bloat while staying safely below the punch-hole lens) and `resolveExpandedHeightDp(...)` derived from true tight row sums (`Charging/BT ~91dp`, `Call/Wallet ~133dp`, `VN Live/OTP ~143–149dp`, `Notification ~157–173dp`, `Quick Controls ~203dp`, `Media ~227dp`).
  - Reserved exact `maxStageHeight + gap` budgets for Media drawers (**Sleep Timer `+38dp`**, **Lyrics 1L `+88dp`**, **Lyrics 2L `+114dp`**, **Queue `+112dp`**) so Row 4 (`32dp` Volume + Utility Dock) never squishes vertically when 2-line lyrics wrap.
  - Grouped Notification Dispatch Header + Message Ticket tightly (`spacedBy(5.dp)`) so elements stay cohesive instead of drifting apart.
- **Full Offline Web Preview Parity & 72 Automated JVM Unit Tests (`docs/`, `ChalkDesignSystemTest.kt`, `ChalkIconsRegistryTest.kt`, `TactileBentoTokensTest.kt`, `V53ChalkFixesTest.kt`)**:
  - Synced `docs/index.html`, `docs/css/styles.css`, `docs/js/overlay.js`, `docs/js/companion.js`, `docs/js/icons.js`, `docs/js/themes.js`, and added the standalone vertical slice `docs/chalk-preview.html`.
  - Expanded automated JVM test coverage to **14 suites / 72 tests** covering Chalk WCAG AA contrast, 136-icon `PathParser` validation, round-cap dash compensation, 320dp measure escalation, dynamic expanded heights, and Media drawer anti-squish budgets.

## [5.1.0] — 2026-12-22 (Stabilization, Streamlined Pastel Island & Idle Border Studio)
### Fixed (Real-World Daily-Driver Bugs)
- **Compact Call / Timer / Download Width Compliance (`IslandOverlayLayoutPolicy.kt`, `DynamicIslandOverlay.kt`, `CallAndNotifOverlay.kt`, `LiveActivityOverlay.kt`)**: Removed the hardcoded `218dp` / `232dp` compact width floors that prevented resizing Google Meet / Call / Timer pills, capped Split Dual primary width dynamically by bubble size + gap, and added narrow-pill layouts (`[Pastel Icon] | [16:01]` for Call/Timer, circular progress ring around left icon + full `"30%"` / `"100%"` percentage on right for Download/Upload).
- **Accurate Google Meet Mic State & Privacy Indicator (`OverlayWindowHost.kt`, `CallAndNotifOverlay.kt`)**: Filtered out silenced recording streams (`AudioRecordingConfiguration.isClientSilenced`) and system mic mute (`AudioManager.isMicrophoneMute` + live `ACTION_MICROPHONE_MUTE_CHANGED` listener), suppressed the redundant orange Mic dot during active calls, and hid the Expanded Call Mic button whenever the call app does not expose a real Mute/Unmute notification action (such as Google Meet).
- **Messenger E2EE Auto-Sensitive False Positive (`NotificationSensitivityPolicy.kt`, `IslandNotificationService.kt`)**: Stopped treating Messenger's End-to-End Encryption (`is_encrypted`) extras, `VISIBILITY_SECRET`, and standard lockscreen `publicVersion` placeholders as unlocked-screen App Lock (`forceMaskAlways = true`); pre-filtered App Lock keys safely before reading `Bundle` extras to avoid custom `Parcelable` crashes while preserving lockscreen privacy masking.
- **360 dp Zero-Truncation Companion App (`MainScreen.kt`, `SystemTab.kt`)**: Redesigned `LiquidGlassTopHeader` into 2 breathable rows (`[Mini-Island + Full Tab Title | v5.1.0 · 120Hz]` + `[Device Model | Theme + EN/VI/DE]`) and upgraded the Typography picker to 3-column 2-line glass font cards (`IBM Plex / Sans`, `Be Vietnam / Pro`, `System / Default`) so zero text ellipsizes on `360 dp` screens.
- **Sequential 1→8 Permissions Numbering (`EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt`)**: Renumbered all 8 permissions consistently `1.` through `8.` (including `7. Coarse Location` and `8. NFC`) across all 3 locales and removed the stale `"2. "` prefix from `permAccessibilityTitle`.

### Redesigned & Added
- **Streamlined Minimal-Rounded Pastel Island Panels (Media Panel Untouched)**: Unified Call, Notification, Charging, Download, Bluetooth, Ringer, Unlock, Timer/Pomodoro, Navigation, VN Live Activities, OTP, and Wallet with reusable `PastelIconBadge`, `ToneMatchedControlsButton` (eliminating clashing hardcoded blue Controls buttons), `ExpressivePillButton`, and relative timestamps (`Now` / `Vừa xong` / `Jetzt`).
- **Live Charging Telemetry & Scalloped Ring (`SystemAlertsOverlay.kt`, `SystemEventReceiver.kt`)**: Upgraded Expanded Charging with a Material 3 Expressive scalloped ring (`Canvas`, 0% idle drain) and real `BatteryManager` live stats (`%`, `V`, `°C`, `A`, `W`).
- **Smooth Flat Download Progress Bar (`LiveActivityOverlay.kt`)**: Clean 1-line `App · %` header with a smooth rounded horizontal progress bar (`SmoothCapsuleProgressBar`).
- **Configurable Notification Duration (1s Default) & 2s System Alerts (`ModulesTab.kt`, `PreferencesRepository.kt`, `SettingsBackupManager.kt`)**: Shortened default app notification display to `1s` (configurable `1s | 2s | 3s | 4.5s` in Features → Notifications, persisted in DataStore & JSON Backup) and trimmed system alerts (Charging, Bluetooth, Ringer, Wallet NFC) to `~2s`.
- **Customizable Idle Island Border Color & Light (`AppearanceTab.kt`, `DynamicIslandOverlay.kt`, `ColorPacks.kt`)**: Pick `Off`, any of the 9 pastel colors (`Z1–Z9`) from the active Color Pack, or a harmonized **7-Color Rainbow** gradient (with optional stationary-pill GPU `SweepGradient` shader rotation auto-paused when screen is off), plus adjustable **Border Thickness (`0.5–2.5 dp`)** and **Border Light (`15%–100%`)** saved in JSON Backup.
- **54 Automated JVM Unit Tests & Updated Offline Web Preview (`docs/`)**: Added `V51StabilizationTest` covering every fix & new policy, and synced `docs/index.html`, `docs/js/overlay.js`, and `docs/js/companion.js` to `v5.1.0`.

## [5.0.0] — 2026-12-15 (Liquid Glass & 9-Zone Semantic UI Overhaul)
### Major UI/UX Redesign (`Liquid Glass + Blue Pastel + Dark Mode + WCAG AA Light Mode`)
- **Unified Liquid Glass Design System (`LiquidGlass.kt`)**: Built a reusable zero-bloat glass token & surface engine (`LiquidGlassBackdrop`, `LiquidGlassCard`, `LiquidGlassDialogSurface`, `LiquidGlassIconBadge`, `LiquidGlassZoneBadge`, `LiquidGlassActionButton`, `LiquidGlassSearchField`) with directional specular borders, layered radial auras, and full Light Mode WCAG AA parity across all 6 Color Packs while keeping `#000000` AMOLED cutout blending and dynamic album-art extraction for Music Studio.
- **Redesigned Companion App Shell (`MainScreen.kt`)**: Added an atmospheric radial backdrop synced per active tab, AMOLED Mini-Island status emblem beside the header title, glass Theme/Language capsules, and a **Floating Liquid Glass Bottom Dock** with per-tab semantic accents (`Z1` Home • `Z5` Features • `Z7` Style • `Z6` System).
- **Home Mission Control (`HomeTab.kt`)**: Added centered live **AMOLED Cutout Silhouette Preview Strip**, **3-Column Live Telemetry Strip** (`Engine Z6 | Palette Z7 | Core Perms`), 1-tap Banking Pause/Resume glass bar, and a **4×3 9-Zone Glass Bento Test Studio**.
- **9-Zone Semantic Features, Geometry & System (`ModulesTab.kt`, `AppearanceTab.kt`, `SystemTab.kt`)**:
  - Zone-tinted card rims, icon badges, switches, sliders, and test pills across every module and all 6 geometry accordions.
  - Added hardware punch-hole lens schematic card and **live damped-oscillator Canvas spring step-response curves** on all 3 Spring Preset cards (`Fluid Silk`, `Snappy`, `Gentle Elastic`).
  - Upgraded Color Pack cards to full **9-dot `Z1–Z9` spectrum strips**, added an **interactive collapsible 9-Zone Semantic Color System Map** right inside System settings (with Music Studio album-art exemption note), Banking Readiness badge (`Banking Ready` / `Action Needed`), and `X/8` Permissions progress badge.
  - Unified all **9 Companion Dialogs** into zone-tinted Liquid Glass modal surfaces with clearable glass search inputs.
- **Full `v5.0.0` Interactive Offline Webapp Preview (`docs/`)**: Updated `docs/` (`index.html`, CSS & JS) to 1:1 parity with every redesigned screen, 9-Zone Map, live SVG spring curves, VN Live Activities, and Smart OTP 1-Tap Copy.

### Fixed & Ergonomic Overlay Polish
- **Thicker, Easier-to-Drag Island Sliders (`OverlayComponents.kt`, `MediaOverlay.kt`, `ExpandedQuickPanel.kt`)**: Upgraded `SlimDraggableBar` on Expanded Media (seekbar & volume) and Expanded Quick Controls (volume & brightness) from thin `4dp` tracks / `4.8–5.5dp` thumbs to ergonomic `6.5–7dp` frosted pill tracks with `6.8–7.5dp` active glowing thumbs (`26–28dp` touch height) matching the Companion App sliders.
- **Real-Time Live Volume & Brightness Sync (`ObserveSystemVolumeLive`, `ObserveSystemBrightnessLive`, `QuickControlsHelper.kt`)**: Added zero-idle-drain `BroadcastReceiver` + `ContentObserver` hooks active only while an Expanded panel is open so pressing hardware Volume keys, muting, or adjusting ColorOS Control Center Brightness / Auto-Brightness updates slider position and `%` labels instantaneously in real time without collapsing/reopening the Island. Also improved OPPO/ColorOS hardware brightness scale auto-detection via `config_screenBrightnessSettingMaximum`.

## [4.7.1] — 2026-12-15 (Hotfix — SafeSettingsManager Heads-Up Snapshot Trap)
### Fixed
- **Heads-Up `0 -> 0` Loop Trap (`SafeSettingsManager`)**: Prevented `saveHeadsUpSnapshot()` from recording `0` as the original factory value (which occurred after reinstalling while `heads_up_notifications_enabled` was still `0`) and ensured `restoreOriginalSettings()` always restores `1` when no valid non-zero snapshot exists.

## [4.7.0] — 2026-12-15 (Gate 5 — Modular Core Architecture, Clean i18n Split & Expanded Test Suite)
### Architecture & Quality
- **Zero-Bloat Manual DI Container (`AppContainer`)**: Centralized core service & repository ownership in `core/di/AppContainer.kt` while keeping `DynamicIslandApp` cleanly backward-compatible.
- **Pure JVM-Testable State Machine Core (`IslandStateEngine`)**: Extracted P0–P4 priority arbitration (including P0 Ringing Alarm override over landscape games/blacklists), Split Island dual-item pairing/swap/minimize, bounded TTL `DeferredTransientBuffer`, and Auto-Collapse eligibility out of `IslandStateCoordinator` into a deterministic pure-Kotlin module.
- **Modular i18n Split**: Split monolithic `AppStrings.kt` (1,804 LOC) into 4 cohesive files (`IslandStrings.kt`, `EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt`) while preserving 0-dependency reactive hot-switching.
- **Expanded Automated Test Suite (`42` Unit Tests)**: Added `kotlinx-coroutines-test` (`testImplementation` only, 0 bytes added to Release APK) and `Gate5StateEngineTest.kt` covering P0 preemption, Banking Pause, Split Island, Deferred Transient TTL/eviction, Auto-Collapse, Alarm next-trigger scheduling, and EN/VI/DE string completeness.

## [4.6.5] — 2026-12-15 (Gate 4 — 120Hz Compose Stability, Baseline Profile & ColorOS 16 Resilience)
### Performance & Resilience
- **120Hz Compose Stability Annotations**: Annotated all models in `IslandModels.kt` with `@Immutable` / `@Stable` so Jetpack Compose Strong Skipping eliminates redundant recompositions across `DynamicIslandOverlay`, `MediaOverlay`, and `ExpandedQuickPanel`, plus opt-in `composeCompiler` stability metrics (`-PenableComposeReports=true`).
- **ART Baseline Profile (`androidx.profileinstaller`)**: Bundled `app/src/main/baseline-prof.txt` covering startup, overlay window host, state coordinator, and all 120Hz overlay composables for AOT compilation on install.
- **ColorOS 16 / Android 16+ OEM Circuit Breaker (`OemCompatAdapter`)**: Wrapped Oplus Zoom Window (`windowingMode = 100`) and `BluetoothDevice.getBatteryLevel()` reflection behind per-capability failure circuit breakers so OS updates degrade cleanly to AOSP without repeated exceptions.

## [4.6.0] — 2026-12-15 (Gate 3 — Vietnam Daily Live Activities, Smart OTP & Banking Routines)
### Added
- **VN Live Activities (`VnLiveActivityParser` + `VnAndOtpOverlay`)**: Dedicated P2 live activity pill, expanded card, and Split Bubble support for **Grab / GrabFood**, **Xanh SM**, **Be / beFood**, **ShopeeFood**, and **Shopee** — extracts Vietnamese license plates (`51G-123.45`, `59X3-456.78`), ETA, and delivery status while filtering out promotional/voucher/completed spam.
- **Smart OTP 1-Tap Copy (`OtpNotificationParser`)**: Opt-in privacy-hardened OTP extractor (4–8 digits, VI/EN/DE context-gated so transaction amounts/years/phone numbers are ignored); shows a 28s transient Island pill with 1-tap `ClipDescription.EXTRA_IS_SENSITIVE` clipboard copy (hidden from Android 13+ keyboard history), automatically skipping App-Locked apps and masked lockscreens.
- **Zero-Drain Banking Auto-Pause Automation (`BankingAutomationReceiver`)**: Token-protected broadcast receiver (`io.personal.dynamicisland.ACTION_SET_BANKING_PAUSE`) with 1-tap setup instructions in System settings so ColorOS Routines, Tasker, or MacroDroid can instantly `removeView()` / resume Dynamic Island on banking apps with 0% background polling.

## [4.5.0] — 2026-12-15 (Gate 2 — Google Calendar Sync, Dual-Engine Alarm & Music Studio Resilience)
### Added
- **Google Calendar-First Quick Creator (`WRITE_CALENDAR` + Fallback `ACTION_INSERT`)**: The `+` button in the Island Calendar panel now writes, edits, and deletes events directly in your chosen Google Calendar via `CalendarContract.Events` + `CalendarContract.Reminders` (`Off / 15m / 30m / 1h`), maps app color swatches cleanly to `CalendarContract.Colors`, handles RFC 5545 `DURATION` + `RRULE` recurrence properly, offers a zero-permission `Intent.ACTION_INSERT` fallback, and includes a **1-Tap Legacy Migration Banner** to push old v4.4.4 local schedules straight to Google Calendar.
- **Dual-Engine Alarm + Native OPPO Clock Mirror (`CATEGORY_ALARM`)**:
  - Added `SystemAlarmBridge` (`com.android.alarm.permission.SET_ALARM`) so `AlarmManagerDialog` lets you save directly into **OPPO / Google System Clock** (default, preserving ColorOS power-off alarm & RAM-cleaner immunity) or manage built-in Island alarms, plus a 1-tap **"Open System Clock"** shortcut (`ACTION_SHOW_ALARMS`) and a live **Next Alarm Badge** (`AlarmManager.nextAlarmClock`) on the Island Calendar header.
  - Added `NativeAlarmParser` so actively ringing OPPO/Google/Samsung Clock alarms automatically mirror onto **P0 Dynamic Island** with live **swipe-to-dismiss** and **Snooze** wired directly to the native clock's `Notification.Actions` (EN/VI/DE), while strictly ignoring upcoming/missed alarm banners.
- **Resilient Zero-Bloat Network Client (`HttpClientLite`)**: Unified `HttpURLConnection` layer for Lyrics & Weather with 1x backoff retry on transient IO/5xx errors and a per-host 10-minute circuit breaker on HTTP 429/repeated outages (instant bypass on manual Retry).
- **Per-Track Lyrics Offset Persistence**: Adjusting `±0.5s` lyric sync now remembers your exact offset per track (`track_offsets.json` in cacheDir) across song changes and app restarts.
- **Clearer Play Queue Status**: Added explicit hint when a media app does not expose a live queue to Android.

## [4.4.5] — 2026-12-15 (Gate 1 — Stability, Bug Fixes & Diagnostic Polish)
### Fixed
- **BUG-01 (OPPO Clock Alarm Misclassification)**: Excluded `Notification.CATEGORY_ALARM` and non-chronometer clock notifications from the P2 `TimerKind.STOPWATCH` live-activity branch so ringing/upcoming OPPO Clock alarms are no longer shown as a stopwatch.
- **BUG-02 (Lyrics Offline Cache Trap)**: Separated transient network/timeout errors (`LyricsUiState.NetworkError`) from true `404 NotFound`; network errors are never cached in RAM and tapping the status line retries immediately once connectivity returns.
- **BUG-03 (Vietnamese Drizzle Weather Parsing)**: Reordered `"mưa phùn"` (`DRIZZLE`) ahead of `"mưa"` (`RAIN`) in `WeatherProvider` so drizzle notifications classify accurately.
- **BUG-04 (CI Release Signing)**: Wired `RELEASE_KEYSTORE_BASE64` + `ISLAND_KEYSTORE_*` secrets, fail-fast release signing gate on version tags, and automatic `SHA256SUMS.txt` generation in GitHub Actions CI.
- **BUG-05 (Thread Safety & Coroutine Cancellation)**: Explicitly bound `MediaSessionManager` and `MediaController` callbacks to `Handler(Looper.getMainLooper())` and ensured `CancellationException` is always rethrown inside coroutine catches.
- **BUG-06 (Off-Center Cutout `±40dp` Clamp)**: Replaced hardcoded `±40dp` horizontal clamps across `DeviceOemProfile`, `OverlayWindowHost`, `AppearanceTab` (5 sliders), and `SettingsBackupManager` (5 JSON fields) with screen-width-aware dynamic bounds.
- **BUG-07 (Android 12+ Backup Exclusion Rules)**: Added `data_extraction_rules.xml` and `backup_rules.xml` to prevent local DataStore/private study notes from being silently uploaded by Android Auto Backup.

### Added & Cleaned
- **Privacy-Safe Diagnostic Logger (`IslandLogger`)**: Added a 100-entry in-memory ring buffer with automatic PII redaction (emails/long digit sequences), Debug-only Logcat output, and a 1-tap **"Copy Diagnostic Log"** button in System settings.
- **Dynamic Network User-Agent**: Updated `LyricsProvider` and `WeatherProvider` User-Agent headers to use `BuildConfig.VERSION_NAME`.
- **Repository & Offline Preview Hygiene**: Removed ~6.85 MB of duplicate root `.jpg` assets (canonical copies remain in `docs/assets/`), removed external Google Fonts CDN links from `docs/index.html` for true 100% offline preview, parameterized `scripts/rollback_to_v3.3.0.ps1` via `-ApkPath`, and expanded unit test coverage.

## [4.4.4] — 2026-12-09 (GitHub Public Flagship Edition)
### Added
- **Quick Calendar Schedule Creator (`+` in Calendar Panel)**: Dedicated 1-tap `+` button right in the Island Calendar header tailored for exam schedules & quick reminders — displays a compact 3-item card (*Start–End Time • Subject/Title • Room/Location*) with native Date/Time pickers (Start → End) + exam start presets (`07:30`, `09:30`, `13:30`, `15:30`) + quick duration presets (`45 / 60 / 90 / 120 / 150m`), compact repeat toggle (*Once* default / *Weekly* / *Daily*), 8 harmonious swatches pulled directly from the active App Color Pack, live AMOLED preview, zero extra permissions, works even without Google Calendar permission, 1-tap edit/delete, and full JSON Backup/Restore support.
- **Built-in Alarm Clock & Dynamic Island Ringing Effect**: Exact `AlarmManager.setAlarmClock()` scheduling with optional label, 24h time + morning presets, 7-day repeat bitmask (*Once / Mon–Fri / Daily / custom weekdays*), native Android alarm ringtone picker, vibration toggle, `USAGE_ALARM` foreground ringing service (auto-reschedules across reboot), and pulsing P0 Dynamic Island alarm effect with **horizontal swipe-to-dismiss** & 5-minute snooze.
- **Close Media Player Button**: Dedicated close/stop button to the right of Loop on the Media panel to pause/stop playback and cleanly dismiss the player from Dynamic Island.
- **Be Vietnam Pro Typography Pack**: Bundled official **Be Vietnam Pro** (`Regular / Medium / SemiBold / Bold`, SIL OFL) alongside **IBM Plex Sans** and **System** (renamed cleanly from *System Roboto*).

### Fixed & Polished
- **ColorOS 14/15 Background Volume Control**: Added `MODIFY_AUDIO_SETTINGS` and a 4-tier background-safe volume engine (`MediaController.setVolumeTo` → `setStreamVolume` → `adjustStreamVolume` / idle transient focus → `FLAG_SHOW_UI` fallback) so both Controls & Media volume sliders and mute buttons work from any app without opening Dynamic Island in the foreground.
- **OPPO SuperVOOC Handshake Detection**: Inspects Oplus vendor charging extras, Android negotiated `max_charging_current/voltage`, dual-cell current, and runs a zero-idle-drain 3-shot handshake re-probe (`1.2s / 2.6s / 4.2s` after plug-in) so SuperVOOC upgrades live once MCU negotiation ramps up.
- **Flexible 3-Line Wrapping in 2-Line Lyrics Mode**: Long active lyric lines now wrap cleanly across 2 lines above the dimmed next line (3 lines total) instead of clipping with `...`.
- **Cleaner Controls Sliders & Unified Style Test Label**: Removed the Quick Study Pin button from beside the Volume slider (now toggled cleanly via Features → *Quick Study Pin on Controls*, off by default) and unified Appearance Section 4's header button to `Test` (`Thử`).

### Architecture & Quality
- Modularized `DynamicIslandOverlay.kt` (3,364 LOC) into 6 cohesive Compose overlay modules: `DynamicIslandOverlay.kt`, `MediaOverlay.kt`, `CallAndNotifOverlay.kt`, `LiveActivityOverlay.kt`, `SystemAlertsOverlay.kt`, and `SplitBubbleOverlay.kt`.
- Removed deprecated `UsageEvents.Event.MOVE_TO_FOREGROUND` usage in `OverlayWindowHost.kt` (clean `0`-warning Kotlin compilation on API 31–35).
- Added automated **JUnit unit test suite** (`app/src/test/`) covering LRC lyrics parsing & title cleaning, SAF JSON backup round-trip & clamping, WCAG AA contrast across all 6 color packs (Dark & Light), Multi-OEM cutout centering, Banking-Safe Quick Controls fallback, Wallet NFC component matching, Calendar 2-hour countdown, and `EN/VI/DE` ISO week formatting.
- Added GitHub Actions CI & Tag Auto-Release workflow (`.github/workflows/android-ci.yml`), issue templates, `MIT LICENSE`, bilingual `README.md` / `README.vi.md`, `CONTRIBUTING.md`, `SECURITY.md`, and organized project docs under `docs/`.

## [4.3.0] — 2026-12-09 (Feature-Complete & Pre-GitHub Polish)
### Added
- **6 Curated 9-Zone Color Packs** (Dark AMOLED + Light WCAG AA): Catppuccin *(default)*, Pastel Ocean, Rosé Pine, Nord Arctic, Matcha Sage, and Graphite Pro.
- **3rd Live Language — German (`Deutsch / DE`)** with DIN 5008 typography and ISO week `KW` badges (`EN | VI | DE`).
- **Banking Auto-Resume Timer** (`Manual / 3m / 5m / 10m`) with live countdown banner on Home.
- **Customizable 4 Quick Controls** picker (8 actions with automatic Banking-Safe adaptation).
- **Zero-Permission JSON Backup & Restore** via Android SAF (`CreateDocument` / `OpenDocument`).
- **3 Idle Pill Info Modes** (`Network / Weather / Clock`) with automatic 0% network polling shutdown in Weather/Clock modes.
- **Daily Pomodoro Focus Stats**, **Battery Charge Limit Alert** (`80%–100%`), **Offline Lyrics Cache Manager + Tap-to-Copy Lyric Line**.
- **Grayscale App Icon Fallback** for local Media/Audio without album art across Compact, Expanded, and Vinyl Split Bubble.
- **4-Layer Contactless NFC / Transit Tap Detection** with animated concentric NFC radar waves → checkmark morph (supports `0đ` no-receipt transit taps like HCMC Bus T10 Visa in Google Wallet via Banking-Safe optional Usage Access).
- **Multi-OEM Auto-Cutout & Device Intelligence** (`Build.MODEL`, refresh rate, off-center camera centering, Oplus Zoom vs AOSP Freeform fallback) and **3-Step First-Launch Onboarding Wizard**.
- **Pre-GitHub Security Hygiene**: moved release keystore credentials to gitignored `signing.properties` (with graceful debug fallback), relative `$PSScriptRoot` PowerShell scripts, and anonymized device serials.

## [4.2.0] — 2026-12-09 (Design System & Study Deep Focus)
- Bundled **IBM Plex Sans Variable Font** (`tnum` tabular numerals) as default typography across app & overlay (optional System Roboto toggle).
- Introduced **9-Zone Semantic Color System (`Z1–Z9`)** with **Catppuccin Mocha / Latte** default and Mocha Crust translucent Expanded glass (Media Panel exempt — dynamic album colors).
- Added **Pomodoro Study Mode** (`25/5`, `50/10`, Custom) + **Focus Mute** (blocks Island popups during focus, keeps `P0_CALL` and Android shade intact, live muted counter).
- Added **Calendar Next-Week (`This Week ↔ Next Week`)** + **Next-Class Countdown (`<= 2h`)** and **Quick Study Pin** (bidirectional inline editing on Island & Home).

## [4.1.0] — 2026-12-09 (Music Studio, Hybrid Weather & Smart Allowlist)
- Added ISO 8601 week badge on Calendar, Hybrid Weather badge (passive Weather notification + on-demand Open-Meteo 45m cache), Auto-Brightness 1-tap toggle, eighth-note accents on Lyrics, Smart Notification Allowlist + app picker, horizontal swipe-to-dismiss notifications, album-synced Media Panel with phone battery + earbuds relocation, Disk LRC Cache (100 tracks), `±0.5s` lyric offset, 2-line lyrics mode, Heart/Like, multi-session switcher, Sleep Timer with 5s fade-out, and Dark/Light/System toggle.

## [4.0.0] — 2026-12-09 (Banking-Safe Dual-Mode Architecture)
- Split shared `OverlayWindowHost` supporting default **Banking-Safe Mode** (`TYPE_APPLICATION_OVERLAY` via Android 15 `WindowContext` with zero Accessibility Service) and optional Full Lockscreen Mode, true `WindowManager.removeView()`, ColorOS Quick Settings Tile, and Banking Readiness diagnostics.

## [3.0.0 – 3.3.0] — 2026-12-09 (Music Deluxe, i18n & Fluid Silk)
- Added live EN/VI localization, Live Synced Lyrics, Interactive Play Queue, spinning Vinyl Split Bubble, Fluid Silk non-bouncy motion, Weekly Google Calendar, Ghost Mode (`FLAG_SECURE`), Google Wallet NFC, Camera/Mic privacy glow dots, and independent 6-type Home/Lock geometry profiles.

## [0.1.0 – 2.1.0] — 2026-12-07 to 2026-12-09 (Foundation & Ultra Battery Saver)
- Built native 120Hz punch-hole overlay engine, Smart Notifications + Direct Reply, P0 Calls, 3-Layer Safe Restore, Split Island Metaball, Quick Actions & Quick Apps, ColorOS Floating Window (`windowingMode = 100`), Audio-only Bluetooth profile tracking, Ambient Album Glow, and Eco Battery overhaul.
