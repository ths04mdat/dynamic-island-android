# Dynamic Island — Tactile Bento + Matte OLED Hardware UI Redesign Spec

**Date:** 2026-12-22
**Status:** Proposed (Awaiting User Approval)
**Target Release:** `v5.2.0` — *Tactile Bento & Matte OLED Edition*
**Scope:** Visual surface & styling architecture ONLY (Companion App + Dynamic Island Overlay + Offline Web Preview). **Zero functional, behavioral, or stability changes.**

---

## 1. Vision & Design Rationale

Replacing **Glassmorphism / Liquid Glass** with **Tactile Bento + Matte OLED Hardware** solves two Android-specific constraints while giving the project an unmistakable native flagship identity:

1. **Physical AMOLED Cutout Fusion (Overlay):** The Dynamic Island physically surrounds an opaque `#000000` camera punch-hole. Translucent frosted gradients expose a seam against the black hardware cutout and add GPU alpha overdraw without real OEM-consistent `WindowManager` backdrop blur. An **Obsidian Matte OLED** surface (`#000000` compact pill + 100% opaque stepped dark matte expanded shell) fuses invisibly with the cutout, improves 120Hz frame pacing, and saves AMOLED power.
2. **High-Contrast Native Android Identity (Companion App):** Replacing simulated glass gradients (`alpha < 1f` + white specular rim gradients + multi-layer radial mist) with **100% opaque Tonal Bento Surfaces** (`bg → surface → elevatedSurface → tile`) maximizes WCAG AA/AAA text legibility across all **6 Color Packs × 2 Modes (Dark + Light)** and cleanly differentiates the app from iOS clones.

---

## 2. Ironclad Zero-Regression Contract

This redesign is strictly a **presentation-layer refactor**. The following guarantees are mandatory and mechanically verified in CI/local verification before completion:

### 2.1 Strictly Untouched Subsystems (0 Lines Modified)
- `app/src/main/java/com/oppo/dynamicisland/core/**` — State coordinator, state engine, layout width policy, models, DataStore `PreferencesRepository`, `SafeSettingsManager`, `SettingsBackupManager`, `DeviceOemProfile`, `OemCompatAdapter`, and all `i18n` keys/strings.
- `app/src/main/java/com/oppo/dynamicisland/providers/**` — Alarm scheduler/receiver, Calendar agenda, Pomodoro/InternalTimerEngine, LyricsProvider, WeatherProvider, NetworkSpeedMonitor, QuickControlsHelper, SystemEventReceiver, OTP & VN Live parsers, NotificationSensitivityPolicy.
- `app/src/main/java/com/oppo/dynamicisland/service/**` — `OverlayWindowHost` (Banking-Safe Dual-Mode & `removeView()`), `IslandKeepAliveService`, `IslandNotificationService`, `IslandAccessibilityService`, `IslandQuickTileService`, `BankingAutomationReceiver`.
- `app/build.gradle.kts` — Zero new dependencies; signed R8 Release APK remains `< 5 MB`.

> **Media Studio (`MediaOverlay.kt`) Policy:** Synchronized visually to **Obsidian Matte OLED + Album-Art Tonal Hardware** (opaque matte base, album-tinted stepped tonal containers, crisp hairline borders, zero white glass horizon sheen or milky frosted gradients), while preserving **100% of Media Studio features and behavior** (dynamic album-art accent extraction, synced LRCLIB lyrics, interactive play queue, multi-session switcher, spinning vinyl, Spotify/YTM controls, Sleep Timer, phone & earbuds battery telemetry).

### 2.2 Preserved Runtime & UX Invariants
- All 6 Color Packs (`CATPPUCCIN`, `PASTEL_OCEAN`, `ROSE_PINE`, `NORD_ARCTIC`, `MATCHA_SAGE`, `GRAPHITE_PRO`) and all 9 Semantic Zones (`Z1..Z9`) remain 100% intact.
- All 3 font presets (`IBM_PLEX_SANS`, `BE_VIETNAM_PRO`, `SYSTEM`) and `tnum` tabular numerals remain intact.
- All 3 live languages (`EN`, `VI`, `DE`) and the `360 dp` 2-row Top Header no-truncation guarantee from `v5.1.0` remain intact.
- All touch targets remain `>= 44.dp`, all gesture handlers (`onShortTap`, `onLongPress`, `onHorizontalSwipe`, `onSwipeDown`, `onSwipeUp`) remain untouched, and all 9 Companion Dialogs preserve exact click/search/save/dismiss behavior via source-compatible delegation.
- All 10 existing JVM unit test suites pass with zero modifications to existing functional assertions.

---

## 3. Visual Token Architecture ("Tactile Bento + Matte OLED")

### 3.1 Companion App — Modular Bento Tonal Layering

All structural surfaces are **100% opaque (`alpha = 1.0f`)** — zero frosted translucency, zero radial mesh mist, zero white specular rim gradients.

| Token | Dark Mode Derivation (from `IslandZonePalette`) | Light Mode Derivation (from `IslandZonePalette`) | Role |
| :--- | :--- | :--- | :--- |
| `canvasBg` | `palette.bg` (100% opaque) | `palette.bg` (100% opaque) | Screen backdrop (flat solid, 0 radial Canvas draws) |
| `cardSurface` | `palette.surface` (100% opaque) | `palette.surface` (`#FFFFFF`, 100% opaque) | Primary Bento container (`24.dp` radius) |
| `cardElevated` | `blendColor(palette.surface, palette.surfaceVariant, 0.35f)` tinted `0.05f` by `zoneAccent` | `blendColor(Color.White, zoneAccent, 0.045f)` | Hero / Mission Control Bento card (`24.dp` radius) |
| `tileSurface` | `blendColor(palette.surfaceVariant, palette.surface, 0.45f)` | `blendColor(palette.bg, palette.surfaceVariant, 0.35f)` | Inner Bento sub-tiles (`16.dp` radius) |
| `tileSelected` | `blendColor(palette.surfaceVariant, zoneAccent, 0.24f)` | `blendColor(Color.White, zoneAccent, 0.14f)` | Active / Selected Bento chip or tile |
| `dialogSurface` | `blendColor(palette.surface, palette.surfaceVariant, 0.22f)` | `palette.surface` (`#FFFFFF`) | All 9 modal dialogs (`26.dp` radius, crisp `1.dp` border) |
| `dockSurface` | `blendColor(palette.surface, palette.bg, 0.15f)` | `palette.surface` (`#FFFFFF`) | Floating Bottom Navigation Dock (`26.dp` radius) |
| `hairlineBorder` | `palette.surfaceVariant` (`0.75.dp` solid) | `blendColor(palette.surfaceVariant, palette.bg, 0.30f)` (`1.dp` solid) | Crisp structural separation without drop shadows |
| `focusBorder` | `blendColor(palette.surfaceVariant, zoneAccent, 0.58f)` (`1.dp` solid) | `blendColor(palette.surfaceVariant, zoneAccent, 0.52f)` (`1.dp` solid) | Focused / Active card or dock outline |
| `iconBadgeBg` | `blendColor(palette.surfaceVariant, zoneAccent, 0.18f)` | `blendColor(palette.surface, zoneAccent, 0.12f)` | Squircle (`12.dp`) tonal icon container (100% opaque) |
| `zoneBadgeBg` | `blendColor(palette.surface, zoneAccent, 0.18f)` | `blendColor(palette.surface, zoneAccent, 0.12f)` | Status pill (`9.dp` radius) with optional `6.dp` LED status dot |

**Geometry Rules:**
- **Outer Bento Card:** `24.dp` rounded corners, `16.dp` horizontal / `14.dp` vertical padding (or caller-specified `contentPadding`).
- **Inner Bento Tile / Button:** `14.dp`–`16.dp` rounded corners, `>= 44.dp` min touch height.
- **Zero Gaussian Shadow Bloat:** Avoid heavy translucent glow shadows; rely on opaque tonal step contrast + crisp `0.75.dp`–`1.dp` solid hairline borders. (Modal dialogs keep a restrained `8.dp` Material elevation strictly to separate from dimmed scrim.)

### 3.2 Dynamic Island Overlay — Obsidian Matte OLED Hardware

| Surface / Element | Specification | Rationale |
| :--- | :--- | :--- |
| **Idle / Compact Pill** | Pure AMOLED `#000000` (`AmoledBlack`) | Seamless fusion with hardware camera punch-hole + 0 mW pixel draw |
| **Expanded Base (Non-Media)** | 100% opaque `palette.overlayExpandedBg` (e.g., `#11111B` Mocha Crust) with `#000000` top cutout seam | Matte hardware obsidian block — no translucent halo or white horizon sheen |
| **Expanded Zone Wash (Subtle)** | Optional subtle top-corner tonal tint (`0.08f * intensity`, capped `<= 0.14f`) honoring user's existing `prefs.ambientGlowIntensity` slider | Preserves user customization slider without looking like frosted glass |
| **Expanded Outer Border** | Solid `0.85.dp`–`1.dp` hairline border `blendColor(palette.overlayExpandedBg, borderColor, 0.42f)` (never white specular gradient) | Crisp hardware bezel look; preserves user's `IDLE_BORDER_RAINBOW` and custom Idle border presets |
| **Overlay Action Tiles & Buttons** | Opaque Matte OLED stepped surfaces: Inactive `blendColor(palette.overlayExpandedBg, palette.surfaceVariant, 0.55f)` + `0.75.dp` solid tonal border; Active `blendColor(palette.overlayExpandedBg, accent, 0.24f)` + `1.dp` solid `accent` border (or solid filled `accent` + `onPrimary` for primary CTA like Answer/Play) | High-contrast thumb targets at 120Hz; eliminates milky white `Color.White.copy(alpha = ...)` borders |
| **Sliders (Volume / Brightness / Download)** | Opaque stepped matte trough (`palette.surfaceVariant` blended into `overlayExpandedBg`) + solid pastel zone fill (smooth flat/rounded, never wavy) | Clear legibility in bright sunlight and dark rooms alike |
| **Status LEDs & Telemetry** | 9-Zone pastel `6.dp` solid dots + `IBM Plex Sans (tnum)` numerals | Instant 0.2s glanceability without decorative clutter |
| **Media Studio (`MediaOverlay.kt`)** | **Obsidian Matte OLED + Album-Art Tonal** — solid `#0E0F14` / `overlayExpandedBg` matte base + subtle album-art tonal wash (no white glass horizon glare), opaque stepped album-tinted containers (`blendColor(overlayExpandedBg, albumAccent, ...)`), crisp solid hairline borders on artwork, utility dock, lyrics/queue cards, and Sleep Timer pills | Unifies 100% of Dynamic Island (including Music Studio) under Matte OLED while preserving album-art identity and all Media Studio features |

---

## 4. Accessibility & Performance Targets

1. **WCAG AA `>= 4.5:1` Automated Gate:** Verified by JVM unit tests for every single one of the **12 Companion Palettes** (`6 Color Packs × Dark/Light`) across `cardSurface`, `cardElevated`, `tileSurface`, `tileSelected`, `dialogSurface`, `dockSurface`, and filled buttons (`onPrimary` on `z1System`..`z9Danger` where used as filled primary/danger actions), plus **6 Matte OLED Overlay Palettes** (`textPrimary` on `matteOverlayBase` and `matteOverlayTile`).
2. **Strict Tonal Separation Gate:** Programmatically assert `cardSurface != canvasBg` and `cardElevated != cardSurface` across all 12 palettes so no Bento tier ever collapses visually.
3. **120Hz GPU Efficiency:** Removing 3 full-screen radial gradients from `LiquidGlassBackdrop` and removing per-card `drawBehind` radial lens glows reduces GPU fragment overdraw across every scrolled frame in all 4 tabs.

---

## 5. Rollout Strategy & Safety Gates

1. **Isolated Git Worktree:** Execute on a dedicated branch (e.g., `feat/v5.2.0-tactile-bento-matte-oled`) via `superpowers:using-git-worktrees` so `main` remains untouched until full verification passes.
2. **Compatibility-First Refactoring:** Build `TactileSurfaceTokens.kt` (pure JVM) and `TactileBentoSurface.kt` first, then delegate `LiquidGlass.kt` to `TactileBentoSurface.kt` so all 9 dialogs immediately adopt Tactile Bento with **zero edits to dialog logic**.
3. **Incremental Verification:** Every task ends with `./gradlew testDebugUnitTest` passing green; final gate requires full unit tests + `./gradlew assembleRelease` (`< 5 MB` APK) + `git diff --stat` scope audit proving 0 lines modified outside UI/docs.
