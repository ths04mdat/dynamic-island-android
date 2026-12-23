# Dynamic Island — Tactile Bento + Matte OLED Hardware Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the simulated Glassmorphism / Liquid Glass visual styling across the Dynamic Island Companion App, ALL Dynamic Island Overlay panels (including Media Studio with album-art tonal Matte OLED), and Offline Web Preview with a cohesive **Tactile Bento + Matte OLED Hardware** design system while guaranteeing **zero functional, behavioral, or stability regressions**.

**Architecture:** Introduce a pure JVM-testable token engine (`TactileSurfaceTokens.kt`) that derives 100% opaque tonal Bento surfaces and Matte OLED overlay tokens strictly from the existing `IslandZonePalette` (6 Color Packs × 9 Semantic Zones) and album-art accent colors. Implement clean Compose surface primitives in `TactileBentoSurface.kt` and convert `LiquidGlass.kt` into thin 1:1 compatibility delegates so all 9 dialogs inherit the new design automatically with zero edits to dialog state/click logic. Refactor the Companion App chrome (`MainScreen.kt`, `UiComponents.kt`, `HomeTab.kt`) and all Island overlay panels (including `MediaOverlay.kt` visual surfaces) to solid Matte OLED surfaces while keeping `core/`, `providers/`, and `service/` completely untouched.

**Tech Stack:** Kotlin 2.0.21, Jetpack Compose BOM `2024.10.01`, Material 3, Android SDK 31–35, JUnit 4, Vanilla HTML/CSS/JS (`docs/` offline web preview).

**Spec:** `docs/superpowers/specs/2026-12-22-tactile-bento-matte-oled-design.md`

---

## Global Constraints (Ironclad Zero-Regression Firewall)

- **ZERO modifications** allowed in `app/src/main/java/com/oppo/dynamicisland/core/**`, `providers/**`, `service/**`, or `app/build.gradle.kts`.
- **ZERO changes** to DataStore keys, preference schemas, JSON backup format, gesture callbacks, notification/alarm/calendar/weather/lyrics pipelines, or Banking-Safe Dual-Mode behavior.
- **100% opaque structural surfaces (`alpha == 1f`)** on all Bento cards, dialog surfaces, bottom dock, and Matte OLED expanded island base; no full-screen radial mist canvas or white specular glass borders.
- **AMOLED `#000000` purity** preserved on Idle/Compact Island pills and top cutout blend seams.
- **WCAG AA contrast `>= 4.5:1`** verified programmatically across all `6 ColorPacks × 2 Modes (12 Companion Palettes)` and `6 Overlay Palettes`.
- **All 6 Color Packs, 9 Semantic Zones (`Z1..Z9`), 3 Fonts (`IBM Plex Sans tnum`, `Be Vietnam Pro`, `System`), and 3 Languages (`EN`, `VI`, `DE`)** remain 100% functional with zero `360 dp` truncation.
- **Zero new dependencies**; signed R8 Release APK remains `< 5 MB`.
- **Every task** runs `./gradlew testDebugUnitTest` and must pass 100% green before committing.

## Review Focus

- **Light Mode tonal separation across all 6 packs (especially `CatppuccinLatte` and `GraphiteProLight`):** `cardSurface` (`#FFFFFF`) vs `canvasBg` and `tileSurface` must stay visually crisp via tonal step + solid `1.dp` hairline border without looking flat or washed out.
- **Dark Mode AMOLED contrast on `GraphiteProDark` & `PastelOceanDark`:** `cardElevated` and `tileSelected` must never brighten enough to push `textPrimary` below `4.5:1` WCAG AA contrast.
- **All 9 Companion Dialogs (`AlarmManagerDialog`, `AppBlacklistSheet`, `AllowedNotifAppsPickerDialog`, `FloatingAppsPickerDialog`, `OnboardingDialog`, `QuickAppsPickerDialog`, `QuickCalendarEventDialog`, `QuickControlsPickerDialog`, `WeatherCityPickerDialog`):** Must render in Tactile Bento style via `LiquidGlass.kt` delegation without touching a single line of dialog business/click/picker code.
- **Dynamic Island `IDLE_BORDER_RAINBOW` and custom Idle border brightness/color user preferences:** Must continue working identically in `DynamicIslandOverlay.kt`; only non-rainbow glass specular gradients switch to Matte OLED hairline borders.
- **`MediaOverlay.kt` functional preservation:** Visual surfaces switch cleanly to Matte OLED + Album-Art Tonal (no translucent white glass rims or horizon glare), while 100% of Media Studio features (album-art dynamic accent, synced lyrics, queue, multi-session switcher, spinning vinyl, Spotify/YTM controls, Sleep Timer, phone/earbuds battery, volume/seek scrubbers) remain behaviorally untouched.

---

## File Structure

| File | Action | Responsibility |
| :--- | :--- | :--- |
| `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileSurfaceTokens.kt` | **Create** | Pure JVM-testable data class & resolver producing 100% opaque Tactile Bento + Matte OLED color tokens from `IslandZonePalette`. |
| `app/src/test/java/com/oppo/dynamicisland/TactileBentoTokensTest.kt` | **Create** | Exhaustive JVM unit tests enforcing opacity (`alpha == 1f`), tonal tier separation, AMOLED `#000000` purity, and WCAG AA `>= 4.5:1` across all 12 Companion + 6 Overlay palettes. |
| `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileBentoSurface.kt` | **Create** | Compose Tactile Bento primitives (`TactileBentoCanvas`, `TactileBentoCard`, `TactileBentoDialogSurface`, `TactileIconBadge`, `TactileZoneBadge`, `TactileActionButton`, `TactileSearchField`). |
| `app/src/main/java/com/oppo/dynamicisland/ui/theme/LiquidGlass.kt` | **Modify** | Convert into thin 1:1 compatibility delegates forwarding all `LiquidGlass*` composables/helpers to `TactileBentoSurface.kt` + `TactileSurfaceTokens.kt` (keeps all 9 dialogs zero-touch & zero-risk). |
| `app/src/main/java/com/oppo/dynamicisland/ui/screens/UiComponents.kt` | **Modify** | Align `SettingsGroupCard`, rows, sliders, and selection tiles to opaque Tactile Bento geometry (`24.dp`/`16.dp`) and crisp tonal hairlines. |
| `app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt` | **Modify** | Swap `LiquidGlassBackdrop` → `TactileBentoCanvas`, `LiquidGlassTopHeader` → `TactileTopHeader` (preserving v5.1.0 2-row 360dp layout), and `LiquidGlassBottomDock` → `TactileBottomDock`. |
| `app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt` | **Modify** | Polish Mission Control Hero + modular Bento cards to solid opaque tonal tiles (zero state/handler edits). |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt` | **Modify** | Add `MatteOledPanelBackdrop`, `MatteQuickTile`, `MatteCircleIconButton`; update `SlimDraggableBar` track to opaque Matte OLED surface while preserving `AmbientPanelBackdrop` & `FrostedCircleIconButton` compatibility for untouched `MediaOverlay.kt`. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt` | **Modify** | Replace expanded white specular rim gradient with Matte OLED hairline border; route non-Media expanded items to `MatteOledPanelBackdrop` while keeping `MediaIslandItem` on `AmbientPanelBackdrop` and preserving `IDLE_BORDER_RAINBOW`. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/MediaOverlay.kt` | **Modify** | Align Media Studio artwork frame, close/volume buttons, utility dock capsule, lyrics/queue/sleep-timer containers, and session pills to opaque **Matte OLED + Album-Art Tonal** surfaces while preserving 100% of Media Studio features & album-art accent adaptation. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt` | **Modify** | Replace `FrostedQuickTile` / `FrostedCircleIconButton` and inline white glass borders with Matte OLED tonal tiles/buttons. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt` | **Modify** | Replace inline white glass call/notification action borders with solid Matte OLED tonal pills. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt` | **Modify** | Replace inline glass rims on charging/bluetooth/alarm cards with solid Matte OLED tonal containers. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt` | **Modify** | Align OTP copy pill & VN Live card borders to Matte OLED tonal borders. |
| `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SplitBubbleOverlay.kt` | **Modify** | Replace white specular rim gradient on split bubble with crisp Matte OLED hairline border. |
| `app/src/main/baseline-prof.txt` | **Modify** | Add `TactileBentoSurfaceKt` and `TactileSurfaceTokensKt` hot-path rules alongside `LiquidGlassKt`. |
| `docs/css/styles.css`, `docs/js/companion.js`, `docs/js/overlay.js`, `docs/js/i18n.js` | **Modify** | Remove `backdrop-filter: blur(...)` glass chrome from phone app/island preview so the offline simulator matches **Tactile Bento + Matte OLED** 1:1. |

---

### Task 1: Pure Tactile Bento & Matte OLED Token Engine (TDD)

**Files:**
- Create: `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileSurfaceTokens.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/TactileBentoTokensTest.kt`

**Interfaces:**
- Consumes: `IslandZonePalette`, `AppColorPack`, `resolveAppZonePalette`, `resolveOverlayZonePalette`, `blendColor`, `contrastRatio` (existing in `ColorPacks.kt` and `LiquidGlass.kt`).
- Produces:
  - `@Immutable data class TactileSurfaceSet(val canvasBg: Color, val cardSurface: Color, val cardElevated: Color, val tileSurface: Color, val tileSelected: Color, val dialogSurface: Color, val dockSurface: Color, val hairlineBorder: Color, val focusBorder: Color, val iconBadgeBg: Color, val zoneBadgeBg: Color, val matteOverlayBase: Color, val matteOverlayTile: Color, val matteOverlayTileActive: Color, val matteOverlayBorder: Color)`
  - `object TactileSurfaceTokens { const val CARD_CORNER_DP = 24f; const val TILE_CORNER_DP = 16f; const val DIALOG_CORNER_DP = 26f; const val DOCK_CORNER_DP = 26f; fun resolve(palette: IslandZonePalette, zoneAccent: Color = palette.z1System): TactileSurfaceSet }`

- [ ] **Step 1: Write failing unit tests in `TactileBentoTokensTest.kt`**

```kotlin
package com.oppo.dynamicisland

import androidx.compose.ui.graphics.Color
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.contrastRatio
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.theme.resolveOverlayZonePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TactileBentoTokensTest {

    @Test
    fun allTwelveCompanionPalettes_areOpaqueDistinctAndMeetWcagAA() {
        for (pack in AppColorPack.entries) {
            for (dark in listOf(true, false)) {
                val pal = resolveAppZonePalette(pack, dark)
                val tokens = TactileSurfaceTokens.resolve(pal, pal.z1System)

                // 1. Strict 100% opacity (zero translucent glass alpha)
                listOf(
                    tokens.canvasBg,
                    tokens.cardSurface,
                    tokens.cardElevated,
                    tokens.tileSurface,
                    tokens.tileSelected,
                    tokens.dialogSurface,
                    tokens.dockSurface,
                    tokens.hairlineBorder,
                    tokens.focusBorder,
                    tokens.iconBadgeBg,
                    tokens.zoneBadgeBg
                ).forEach { color ->
                    assertEquals("Pack=$pack dark=$dark must be 100% opaque", 1f, color.alpha, 0.0001f)
                }

                // 2. Distinct tonal layering so cards never collapse into canvas
                assertNotEquals("Pack=$pack dark=$dark cardSurface == canvasBg", tokens.canvasBg, tokens.cardSurface)
                assertNotEquals("Pack=$pack dark=$dark cardElevated == cardSurface", tokens.cardSurface, tokens.cardElevated)
                assertNotEquals("Pack=$pack dark=$dark tileSurface == cardSurface", tokens.cardSurface, tokens.tileSurface)

                // 3. WCAG AA >= 4.5:1 text legibility across every container surface
                val surfaces = mapOf(
                    "canvasBg" to tokens.canvasBg,
                    "cardSurface" to tokens.cardSurface,
                    "cardElevated" to tokens.cardElevated,
                    "tileSurface" to tokens.tileSurface,
                    "tileSelected" to tokens.tileSelected,
                    "dialogSurface" to tokens.dialogSurface,
                    "dockSurface" to tokens.dockSurface
                )
                for ((name, bg) in surfaces) {
                    val ratio = contrastRatio(pal.textPrimary, bg)
                    assertTrue(
                        "Pack=$pack dark=$dark $name contrast=$ratio < 4.5",
                        ratio >= 4.5
                    )
                }
            }
        }
    }

    @Test
    fun allSixOverlayPalettes_matteOledSurfacesAreOpaqueAndLegible() {
        for (pack in AppColorPack.entries) {
            val ovl = resolveOverlayZonePalette(pack)
            val tokens = TactileSurfaceTokens.resolve(ovl, ovl.z1System)

            assertEquals(1f, tokens.matteOverlayBase.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayTile.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayTileActive.alpha, 0.0001f)
            assertEquals(1f, tokens.matteOverlayBorder.alpha, 0.0001f)

            assertNotEquals("Overlay tile must step above matte base", tokens.matteOverlayBase, tokens.matteOverlayTile)
            assertTrue(
                "Overlay $pack matte base contrast < 7.0",
                contrastRatio(ovl.textPrimary, tokens.matteOverlayBase) >= 7.0
            )
            assertTrue(
                "Overlay $pack matte tile contrast < 4.5",
                contrastRatio(ovl.textPrimary, tokens.matteOverlayTile) >= 4.5
            )
            assertTrue(
                "Overlay $pack matte active tile contrast < 4.5",
                contrastRatio(ovl.textPrimary, tokens.matteOverlayTileActive) >= 4.5
            )
        }
    }

    @Test
    fun geometryConstants_matchTactileBentoSpec() {
        assertEquals(24f, TactileSurfaceTokens.CARD_CORNER_DP, 0.01f)
        assertEquals(16f, TactileSurfaceTokens.TILE_CORNER_DP, 0.01f)
        assertEquals(26f, TactileSurfaceTokens.DIALOG_CORNER_DP, 0.01f)
        assertEquals(26f, TactileSurfaceTokens.DOCK_CORNER_DP, 0.01f)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.oppo.dynamicisland.TactileBentoTokensTest"`
Expected: FAIL with unresolved reference `TactileSurfaceTokens`.

- [ ] **Step 3: Implement `TactileSurfaceTokens.kt`**

Create `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileSurfaceTokens.kt` with `@Immutable data class TactileSurfaceSet` and `object TactileSurfaceTokens` deriving every opaque token strictly from `IslandZonePalette` and `blendColor(...)` per Section 3.1 & 3.2 of the Spec (ensuring `blendColor` always returns `alpha = 1f` and every Dark/Light ratio satisfies `contrastRatio >= 4.5` on all 12 Companion palettes and `>= 7.0` on all 6 Overlay matte bases).

- [ ] **Step 4: Run full JVM unit tests to verify green**

Run: `./gradlew testDebugUnitTest`
Expected: PASS (all existing 10 test classes + `TactileBentoTokensTest` green).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileSurfaceTokens.kt app/src/test/java/com/oppo/dynamicisland/TactileBentoTokensTest.kt
git commit -m "feat(theme): add pure Tactile Bento and Matte OLED surface token engine with WCAG tests"
```

---

### Task 2: Tactile Bento Compose Primitives, Zero-Touch Dialog Delegation & `UiComponents.kt`

**Files:**
- Create: `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileBentoSurface.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/theme/LiquidGlass.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/screens/UiComponents.kt`
- Modify: `app/src/main/baseline-prof.txt`

**Interfaces:**
- Consumes: `TactileSurfaceTokens.resolve(palette, zoneAccent)` from Task 1; `LocalIslandZoneColors`, `TABULAR_NUMS`, `blendColor`.
- Produces:
  - `TactileBentoCanvas(modifier: Modifier = Modifier)` — flat 100% opaque `palette.bg` backdrop (0 radial GPU loops/draws).
  - `TactileBentoCard(modifier, zoneAccent, cornerRadius = 24.dp, elevated = false, focused = false, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp), content)`
  - `TactileBentoDialogSurface(modifier, zoneAccent, cornerRadius = 26.dp, content)`
  - `TactileIconBadge(icon, tint, modifier, size = 34.dp, iconSize = 18.dp, cornerRadius = 12.dp, contentDescription = null)`
  - `TactileZoneBadge(text, tint, modifier, showDot = false, tabular = false)`
  - `TactileActionButton(label, modifier, icon = null, accent, filled = false, danger = false, enabled = true, onClick)`
  - `TactileSearchField(value, onValueChange, placeholder, modifier, accent)`
  - Preserved forwarding aliases in `LiquidGlass.kt` with identical signatures so all 9 Dialogs (`AlarmManagerDialog` .. `WeatherCityPickerDialog`) and all 4 Tabs compile with zero edits to dialog logic.

- [ ] **Step 1: Create `TactileBentoSurface.kt`**

Implement all 7 Tactile Bento composables using `TactileSurfaceTokens.resolve(palette, zoneAccent)`:
- Solid opaque fills (`Modifier.background(color)` — no multi-stop translucent gradients, no `drawBehind` radial corner lens).
- Crisp solid hairline borders (`0.75.dp` Dark / `1.dp` Light; `1.dp` when `focused = true`).
- `TactileActionButton`: `heightIn(min = 44.dp)`, `RoundedCornerShape(14.dp)`, solid `effectiveAccent` when `filled`, solid opaque tonal `blendColor(palette.surface, effectiveAccent, if (palette.isDark) 0.18f else 0.12f)` when `danger`, solid `tokens.tileSurface` otherwise.
- `TactileSearchField`: opaque `tokens.tileSurface` container fill, `15.dp` corner radius, crisp solid border.

- [ ] **Step 2: Convert `LiquidGlass.kt` into clean 1:1 compatibility delegates**

Keep `SemanticZone`, `colorFor`, `allNineZoneColors`, and `blendColor` untouched at their exact package/signatures so `ColorPacksAndOemTest` and all 15 callers continue compiling without churn. Delegate `LiquidGlassBackdrop`, `LiquidGlassCard`, `LiquidGlassDialogSurface`, `LiquidGlassIconBadge`, `LiquidGlassZoneBadge`, `LiquidGlassActionButton`, and `LiquidGlassSearchField` directly to their `TactileBento*` counterparts; update `liquidGlassCardFillBrush`, `liquidGlassBorderBrush`, and `liquidGlassTileFill` to return opaque tonal solid brushes/colors derived from `TactileSurfaceTokens.resolve`.

- [ ] **Step 3: Update `UiComponents.kt` and `baseline-prof.txt`**

Update `SettingsGroupCard` (use `TactileBentoCard` with `24.dp` radius), tile fills, and section dividers in `UiComponents.kt` to use opaque `TactileSurfaceTokens` (preserving exact touch heights, switch callbacks, slider ranges, and `FloatingDockBottomClearance = 104.dp`). Add `HSPLcom/oppo/dynamicisland/ui/theme/TactileBentoSurfaceKt;->**(**)**` and `HSPLcom/oppo/dynamicisland/ui/theme/TactileSurfaceTokensKt;->**(**)**` to `app/src/main/baseline-prof.txt`.

- [ ] **Step 4: Run full unit tests + debug compile verification**

Run: `./gradlew testDebugUnitTest compileDebugKotlin`
Expected: PASS with 0 errors and 0 new warnings.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileBentoSurface.kt app/src/main/java/com/oppo/dynamicisland/ui/theme/LiquidGlass.kt app/src/main/java/com/oppo/dynamicisland/ui/screens/UiComponents.kt app/src/main/baseline-prof.txt
git commit -m "feat(ui): implement Tactile Bento surface primitives and delegate companion dialogs"
```

---

### Task 3: Companion App Shell (`MainScreen.kt`) & Modular Bento `HomeTab.kt`

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt`

**Interfaces:**
- Consumes: `TactileBentoCanvas`, `TactileBentoCard`, `TactileSurfaceTokens.resolve`, `TactileIconBadge`, `TactileZoneBadge`, `TactileActionButton`.
- Produces: Solid Tactile Bento Top Header, Floating Tonal Bottom Dock, and Hero/Bento cards on HomeTab with zero edits to tab state, permissions, onboarding triggers, or coordinator calls.

- [ ] **Step 1: Refactor `MainScreen.kt` Backdrop, Top Header & Bottom Dock**

- Replace `LiquidGlassBackdrop(...)` with `TactileBentoCanvas()` (flat solid `palette.bg`).
- Refactor `LiquidGlassTopHeader` → `TactileTopHeader`:
  - Replace translucent vertical fade gradient with opaque `palette.bg` + subtle bottom `0.75.dp` `tokens.hairlineBorder`.
  - Keep the exact `v5.1.0` **2-row 360dp zero-truncation layout** (Row 1: Mini-Island `#000000` emblem with solid `1.dp` `accent` hairline border + Full Tab Title + Version/Hz badge; Row 2: Device Model + opaque `tokens.cardSurface` Theme & `EN/VI/DE` capsules).
- Refactor `LiquidGlassBottomDock` → `TactileBottomDock`:
  - Replace translucent gradient + `drawBehind` radial catchlight with 100% opaque `tokens.dockSurface`, `RoundedCornerShape(26.dp)`, crisp `1.dp` solid `tokens.hairlineBorder` (subtle `4.dp` elevation in Light mode).
  - Active tab pill uses opaque `tokens.tileSelected` + solid `0.85.dp` `tab.accent` hairline border (zero vertical white specular gradient).

- [ ] **Step 2: Refine `HomeTab.kt` Hero & Bento Cards (Visual Only)**

Inspect `HomeTab.kt` for any inline `Brush.radialGradient` / `Brush.linearGradient` glass washes or `Color.White.copy(...)` borders on the Mission Control Hero card, Banking-Safe / Quick Pin Bento tiles, and 9-Zone Test Studio 4×3 grid. Replace them with opaque `TactileSurfaceTokens` tonal fills + crisp `0.75.dp`/`1.dp` borders while keeping every `onClick`, switch, pin editor, and test trigger byte-for-byte intact.

- [ ] **Step 3: Run full unit tests + debug compile verification**

Run: `./gradlew testDebugUnitTest compileDebugKotlin`
Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt
git commit -m "feat(ui): migrate MainScreen shell and HomeTab to Tactile Bento tonal styling"
```

---

### Task 4: Obsidian Matte OLED Island Shell & Shared Overlay Primitives

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/TactileBentoTokensTest.kt` (add Matte OLED backdrop intensity bounds test if needed)

**Interfaces:**
- Consumes: `TactileSurfaceTokens.resolve(overlayZones, accent)`.
- Produces:
  - `internal fun MatteOledPanelBackdrop(zoneAccent: Color, intensity: Float = 1.0f, baseColor: Color = LocalIslandZoneColors.current.overlayExpandedBg, blendTopCutout: Boolean = true)` in `OverlayComponents.kt`
  - `internal fun MatteQuickTile(...)` and `internal fun MatteCircleIconButton(...)` in `OverlayComponents.kt` (while preserving `AmbientPanelBackdrop` and `FrostedCircleIconButton` intact so `MediaOverlay.kt` stays 100% untouched!).

- [ ] **Step 1: Add Matte OLED overlay primitives to `OverlayComponents.kt`**

- Add `MatteOledPanelBackdrop`: draws 100% opaque `baseColor` (`overlayExpandedBg`), optional ultra-subtle top-corner zone wash (`alpha = (0.08f * scale).coerceIn(0.0f, 0.14f)` — ZERO white glass horizon sheen!), and pure `#000000` top cutout blend strip when `blendTopCutout = true`.
- Add `MatteCircleIconButton` and `MatteQuickTile`: 100% opaque stepped matte OLED surfaces (`tokens.matteOverlayTile` inactive / `tokens.matteOverlayTileActive` active) + crisp `0.75.dp`–`1.dp` solid tonal borders (no `Brush.verticalGradient` white reflection rims).
- Update `SlimDraggableBar` inactive trough track to opaque stepped matte (`tokens.matteOverlayTile`), keeping smooth flat/rounded progress fill (`trơn ngang`) and drag gestures untouched.
- Leave `AmbientPanelBackdrop` and `FrostedCircleIconButton` untouched so `MediaOverlay.kt` requires 0 edits.

- [ ] **Step 2: Update `DynamicIslandOverlay.kt` outer rim & non-Media backdrop routing**

- Keep Compact/Idle pill strictly `#000000` (`AmoledBlack`).
- Keep `IDLE_BORDER_RAINBOW` shader branch 100% untouched.
- In the non-rainbow border branch (lines ~479–504): replace the white specular `Brush.linearGradient(Color.White.copy(alpha = 0.28f), ...)` with a crisp solid **Matte OLED hairline border**:
  - `isExpandedNow`: solid `blendColor(overlayZones.overlayExpandedBg, borderColor, 0.44f)` at `1.dp`.
  - `isPureIdleVisual`: honor user's `idleBorderBrightness` & `borderColor` directly as a clean solid hairline border (`borderColor.copy(alpha = idleBorderBrightness.coerceIn(0.18f, 1f))`) — no artificial white specular glint.
  - Other compact active states: solid `blendColor(AmoledBlack, borderColor, 0.58f)` at `0.9.dp`.
- In expanded content backdrop (lines ~558–565): route `state.primaryItem is MediaIslandItem` to existing `AmbientPanelBackdrop(...)` (preserving album-art Media Studio!) and all non-Media items to `MatteOledPanelBackdrop(zoneAccent = ambientColor1, intensity = prefs.ambientGlowIntensity, blendTopCutout = ...)`.
- Do NOT touch any `pointerInput`, `detectTapGestures`, `detectDragGestures`, `IslandOverlayLayoutPolicy`, or `AnimatedContent` transition logic.

- [ ] **Step 3: Run full unit tests + compile verification**

Run: `./gradlew testDebugUnitTest compileDebugKotlin`
Expected: PASS. Verify `git diff app/src/main/java/com/oppo/dynamicisland/ui/overlay/MediaOverlay.kt` is completely empty.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt
git commit -m "feat(overlay): apply Obsidian Matte OLED surface and hairline bezel to Dynamic Island"
```

---

### Task 5: Align All Non-Media Overlay Panels to Matte OLED Hardware

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SplitBubbleOverlay.kt`

**Interfaces:**
- Consumes: `MatteQuickTile`, `MatteCircleIconButton`, `TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, accent)`.
- Produces: Uniform Obsidian Matte OLED styling across Quick Controls, Calendar/Study Pin, Call/Meet, Notifications, Charging/Bluetooth/Alarm, VN Live/OTP, and Split Bubble.

- [ ] **Step 1: Migrate `ExpandedQuickPanel.kt` to `MatteQuickTile` & `MatteCircleIconButton`**

- Switch the 3-page top tab bar container from `Brush.verticalGradient` + white rim to solid opaque `tokens.matteOverlayTile` + `0.75.dp` `tokens.matteOverlayBorder`; active tab uses opaque `tokens.matteOverlayTileActive` + `1.dp` solid accent border.
- Switch all `FrostedQuickTile` → `MatteQuickTile` and `FrostedCircleIconButton` → `MatteCircleIconButton` (preserving all 8 `QuickControlAction` cases, Banking-Safe filtering, Calendar week/next-week switcher, Quick Study Pin editor, and Volume/Brightness bars identically).

- [ ] **Step 2: Align `CallAndNotifOverlay.kt`, `SystemAlertsOverlay.kt`, `VnAndOtpOverlay.kt`, and `SplitBubbleOverlay.kt`**

- `CallAndNotifOverlay.kt`: Replace inline `Brush.verticalGradient` + `Color.White.copy(alpha = 0.28f/0.42f)` on Call action buttons and notification reply/action pills with solid Matte OLED tonal fills (`tokens.matteOverlayTile` / filled `SuperVoocGreen` / filled `CallRed`) + crisp `0.75.dp` solid borders. Replace `FrostedCircleIconButton` with `MatteCircleIconButton`.
- `SystemAlertsOverlay.kt`: Replace inline glass gradients/white borders on Charging telemetry pills, Bluetooth cards, and Alarm snooze/dismiss controls with solid Matte OLED stepped containers + solid zone hairline borders.
- `VnAndOtpOverlay.kt`: Replace translucent copy/card rims with solid Matte OLED tonal fill + `0.85.dp` solid zone hairline border.
- `SplitBubbleOverlay.kt`: Replace `Brush.linearGradient` white specular rim on the split bubble with solid `0.85.dp` Matte OLED hairline border over `#000000` AMOLED fill.

- [ ] **Step 3: Run full unit tests + compile verification**

Run: `./gradlew testDebugUnitTest compileDebugKotlin`
Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/SplitBubbleOverlay.kt
git commit -m "feat(overlay): unify non-Media Island panels with Matte OLED tonal tiles and buttons"
```

---

### Task 6: Sync Offline Web Preview (`docs/`) & Full Zero-Regression Verification Gate

**Files:**
- Modify: `docs/css/styles.css`
- Modify: `docs/js/companion.js`
- Modify: `docs/js/overlay.js`
- Modify: `docs/js/i18n.js`
- Modify: `README.md` (optional edition badge line if desired; keep docs truthful)

**Interfaces:**
- Consumes: Visual tokens finalized in Tasks 1–5 (`TactileSurfaceTokens.kt`).
- Produces: Synchronized offline web preview (`docs/index.html`) demonstrating Tactile Bento + Matte OLED across all 6 Color Packs × Dark/Light modes, plus verified Release APK `< 5 MB`.

- [ ] **Step 1: Sync `docs/css/styles.css`, `docs/js/companion.js`, `docs/js/overlay.js`, and `docs/js/i18n.js`**

- Remove `backdrop-filter: blur(...)` and translucent white specular `box-shadow: inset 0 1px 0 rgba(255,255,255,...)` from the phone Companion App cards, Top Header, Floating Bottom Dock, Modal Dialogs, and non-Media Dynamic Island shell in `docs/css/styles.css`.
- Replace with 100% opaque CSS variables matching `TactileSurfaceTokens` (`--bg`, `--surface`, `--surface-elevated`, `--tile`, `--hairline-border`, `--ov-bg`).
- Update `docs/js/i18n.js` edition labels from `"Liquid Glass v5.0.0"` → `"Tactile Bento & Matte OLED v5.2.0"` across `EN`, `VI`, `DE`.

- [ ] **Step 2: Run the Ironclad Zero-Regression Firewall Audit**

Run:
```powershell
git diff --name-only main...HEAD
```
Expected: ZERO paths under `app/src/main/java/com/oppo/dynamicisland/core/`, `providers/`, `service/`, `ui/overlay/MediaOverlay.kt`, or `app/build.gradle.kts`.

- [ ] **Step 3: Run full JVM Test Suite & Release APK Build**

Run:
```powershell
./gradlew testDebugUnitTest assembleRelease
```
Expected:
- `testDebugUnitTest`: **100% PASS** (all 11 unit test suites green).
- `assembleRelease`: **BUILD SUCCESSFUL**, APK size `< 5 MB` (`Get-Item app/build/outputs/apk/release/*.apk`).

- [ ] **Step 4: Commit & Final Handoff**

```bash
git add docs/ README.md
git commit -m "docs(preview): sync offline web preview to Tactile Bento and Matte OLED v5.2.0"
```

---

## Live Device Smoke Checklist (Optional Post-Build on OPPO CPH2781)

1. Switch through all **6 Color Packs × Dark/Light** (`12` combinations) — verify crisp card separation and readable text on `360 dp` width with zero header/label truncation.
2. Open 3 representative dialogs (`AlarmManagerDialog`, `AllowedNotifAppsPickerDialog`, `OnboardingDialog`) — verify Tactile Bento styling + identical search/toggle/save behavior.
3. Trigger Compact & Expanded Island states (**Idle**, **Charging**, **Pomodoro**, **Call**, **Quick Controls**, **Media Studio**) — verify `#000000` cutout fusion, Matte OLED opaque surface on non-Media panels, and untouched Media Studio album-art behavior.
4. Toggle **Banking-Safe Quick Settings Tile** — verify instant `removeView()` hide and auto-resume behavior remain 100% unchanged.
