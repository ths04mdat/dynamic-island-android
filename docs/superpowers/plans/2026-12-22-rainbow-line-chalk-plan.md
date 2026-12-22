# Rainbow Line Chalk (v5.3.0) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign all 134 Android icons + 126 Web Preview icons, 4-Station navigation dock, chalk buttons/switches/railway sliders, typography (`Patrick Hand` + `Be Vietnam Pro`), and Dynamic Island overlays on the `feat/v5.2.0-tactile-bento-matte-oled` branch to follow the approved **Chalk-on-Blackboard × ToQGer Rainbow Line** design system.

**Architecture:** Use a single-source pure-vector JSON catalog (`design-system/chalk-icons-catalog.json`) with a deterministic Node generator script (`scripts/generate_chalk_icons.mjs`) that emits both Android Compose `ChalkIcons.kt` (`ImageVector` built from pure vector path data with `StrokeCap.Round`, `StrokeJoin.Round`, `strokeLineWidth = 1.85f`) and Web `docs/js/icons.js` (zero `<filter>`/`feTurbulence`). Layer Chalk-on-Blackboard tokens, dashed borders, `<= 4%` cached chalk-dust speckle, railway sliders, and 4-Station dock directly onto the existing v5.2.0 `TactileSurfaceTokens` / `TactileBentoSurface` / `OverlayComponents` architecture so all existing state engines, tests, and 6 Color Packs remain intact.

**Tech Stack:** Kotlin 2.x, Jetpack Compose (Material 3, `ImageVector`, `PathParser`, `Canvas`), Android Resources (`res/font/patrick_hand_regular.ttf`), Gradle JVM JUnit tests, Vanilla JS/CSS offline Web Preview (`docs/`), Node.js v24 (build-time icon generator & validator).

**Spec:** [DESIGN.md](../../../DESIGN.md) (approved with `Patrick Hand` display font and verified Vertical Slice at [docs/chalk-preview.html](../../chalk-preview.html)).

## Global Constraints

- **Worktree root:** `D:\4_Projects\DynamicIsland\.worktrees\tactile-bento-matte-oled` (preserve `docs/DESIGN.md` and `docs/chalk-preview.html`).
- **Zero-Filter Vector Contract:** 100% pure vector `<path>` commands (`M, L, H, V, Q, C, A, Z` — prefer `M, L, Q, Z`) on a `24×24` viewport. ZERO `<filter>`, `feTurbulence`, `feGaussianBlur`, CSS `backdrop-filter`, or emojis as UI icons.
- **Chalk Stroke Grammar:** Primary stroke `1.85px` (allowed `1.35–2.2px` for secondary/accent strokes), `round` cap & join, subtle organic `Q` curves, `1–2` intentional open-path chalk gaps (`1.8–2.6px`).
- **80/20 Motif Rule:** ~20% front-facing icons (4 Station tabs, Media transport controls, Idle/Empty train states, Quick Actions headers) carry ToQGer Railway motifs; ~80% system/utility icons retain instant-recognition standard silhouettes redrawn solely in chalk strokes.
- **Matte Blackboard OLED & Chalk Dust `<= 5%`:** 100% opaque surfaces (`alpha == 1f`), dashed chalk borders (`1.5dp`/`1.5px`) + optional subtle double seam only on Bento cards, dialogs, and expanded Island shell; chalk dust speckle strictly `opacity <= 0.045` and NEVER placed behind small text (`<= 14sp`).
- **Typography:** Bundled offline `Patrick Hand` (`patrick_hand_regular.ttf`) for display headers, station titles, clocks, and song/sender titles (`>= 15sp`); `Be Vietnam Pro` (`tabular-nums` on counters) for body, settings descriptions, and captions.
- **WCAG AA & Touch Targets:** Primary/secondary text contrast `>= 4.5:1`; meaningful icons/borders `>= 3:1`; Android hit areas `>= 48dp` (`>= 44px` on Web); press feedback must not shift layout bounds; honor `prefers-reduced-motion`.

## Review Focus

1. **Android `PathParser` compatibility:** Any invalid SVG arc/shorthand path syntax (`s`, `t`, implicit repeated coords, or scientific notation) in the 140-icon catalog will crash `PathParser.parsePathString()` at runtime — pinned by JVM unit test parsing every single icon in `ChalkIcons.allIcons` on JVM.
2. **Vietnamese stacked diacritics in `Patrick Hand`:** Tight `lineHeight` or `maxLines = 1` without adequate vertical padding clips stacked marks (`ệ`, `ử`, `ẫ`, `ờ`) — pinned by explicit `lineHeight >= 1.25x` token assertions in `ChalkDesignSystemTest.kt` and visual browser inspection on Vietnamese strings.
3. **Zero leftover Material Rounded icons:** Missing even 1 file out of 30 UI `.kt` files causes jarring flat-filled Material icons next to stroke-based Chalk icons — pinned by automated grep/test verifying `0` `Icons.Rounded.*` / `Icons.AutoMirrored.Rounded.*` usages in `app/src/main/java/com/oppo/dynamicisland/ui/`.
4. **Light mode & all 6 Color Packs contrast parity:** Chalk dashed borders and switches must remain clearly visible (`>= 3:1` control contrast, `>= 4.5:1` text contrast) not only on the new Rainbow Line Chalk dark palette but across all existing Dark & Light Color Packs — pinned by `ChalkDesignSystemTest.kt` contrast matrix.
5. **120Hz OLED battery & recomposition budget:** Chalk-dust texture and dashed borders must never allocate `Bitmap`/`PathEffect` inside per-frame `drawBehind` lambdas — pinned by `remember`-cached `ImageBitmap`/`PathEffect` primitives and zero infinite decorative animations.

---

### Task 1: Offline `Patrick Hand` Font Bundling, Chalk Typography & Rainbow Chalk Surface Tokens

**Files:**
- Create: `app/src/main/res/font/patrick_hand_regular.ttf`
- Create: `docs/assets/fonts/patrick_hand_regular.ttf`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/theme/Typography.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/theme/ColorPacks.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileSurfaceTokens.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/ChalkDesignSystemTest.kt`

**Interfaces:**
- Produces in `Typography.kt`:
  - `val PatrickHandFontFamily: FontFamily`
  - `val LocalIslandDisplayFontFamily: ProvidableCompositionLocal<FontFamily>` (defaults to `PatrickHandFontFamily`)
  - `fun chalkDisplayTextStyle(fontSize: TextUnit, color: Color, lineHeightMultiplier: Float = 1.28f): TextStyle`
- Produces in `ColorPacks.kt`:
  - `val RainbowChalkDarkPalette: IslandZonePalette` (Blackboard `#0D0F12`, Card `#15181E`, Tile `#1F242E`, Warm Chalk `#F2EFE9`, Dust `#B8B4AC`, ToQGer Z1–Z9 pastel chalk hexes from `DESIGN.md`)
  - `val RainbowChalkLightPalette: IslandZonePalette` (Warm Paper/Slate Light counterpart with `>= 4.5:1` AA contrast)
- Produces in `TactileSurfaceTokens.kt`:
  - Chalk token fields on `TactileSurfaceSet`: `chalkBorder: Color`, `chalkBorderActive: Color`, `chalkInnerSeam: Color`, `chalkDivider: Color`, `chalkDustAlpha: Float` (strictly `<= 0.045f`)
  - `const val CHALK_STROKE_DP = 1.5f`, `const val CHALK_DASH_ON_DP = 6f`, `const val CHALK_DASH_OFF_DP = 4f`, `const val MAX_CHALK_DUST_ALPHA = 0.045f`

- [ ] **Step 1: Bundle `patrick_hand_regular.ttf` offline**
  Download official OFL `PatrickHand-Regular.ttf` from Google Fonts repository into both `app/src/main/res/font/patrick_hand_regular.ttf` and `docs/assets/fonts/patrick_hand_regular.ttf`. Verify both files are valid TrueType fonts (`> 30 KB`, starts with `\x00\x01\x00\x00`).

- [ ] **Step 2: Write failing JVM unit tests in `ChalkDesignSystemTest.kt`**
  Assert:
  - `RainbowChalkDarkPalette` surfaces match `DESIGN.md` hexes (`#0D0F12`, `#15181E`, `#1F242E`, `#000000` overlay base) and `alpha == 1f`.
  - Primary text (`#F2EFE9`) & secondary text (`#B8B4AC`) achieve `>= 4.5:1` WCAG AA contrast on `cardSurface`, `tileSurface`, and `oledBlack` across `RainbowChalkDarkPalette`, `RainbowChalkLightPalette`, and all 6 existing Color Packs.
  - All 9 ToQGer pastel chalk accents (`z1System..z9Danger`) achieve `>= 8.0:1` on `#15181E` and `>= 8.0:1` against `onPrimary` (`#111318`).
  - `tokens.chalkDustAlpha in 0f..TactileSurfaceTokens.MAX_CHALK_DUST_ALPHA` (`<= 0.045f`).

- [ ] **Step 3: Run `./gradlew :app:testDebugUnitTest --tests "com.oppo.dynamicisland.ChalkDesignSystemTest"`**
  Expected: FAIL (missing symbols `RainbowChalkDarkPalette`, `chalkDustAlpha`, etc.).

- [ ] **Step 4: Implement `PatrickHandFontFamily` in `Typography.kt`, ToQGer palettes in `ColorPacks.kt`, and Chalk surface tokens in `TactileSurfaceTokens.kt`**
  Ensure `Theme.kt` provides `LocalIslandDisplayFontFamily provides PatrickHandFontFamily` and defaults dark Blackboard tokens cleanly without breaking existing `TactileBentoTokensTest` or `ColorPacksAndOemTest`.

- [ ] **Step 5: Run unit tests to verify PASS**
  Run: `./gradlew :app:testDebugUnitTest --tests "com.oppo.dynamicisland.ChalkDesignSystemTest" --tests "com.oppo.dynamicisland.TactileBentoTokensTest" --tests "com.oppo.dynamicisland.ColorPacksAndOemTest"`
  Expected: All PASS.

- [ ] **Step 6: Commit**
  `git add` font files, theme files, and `ChalkDesignSystemTest.kt` → commit `"feat(theme): bundle Patrick Hand font and add Rainbow Line Chalk surface tokens"`.

---

### Task 2: Single-Source 140-Icon Pure-Vector Chalk Catalog & Dual Generator (Android `ChalkIcons.kt` + Web `docs/js/icons.js`)

**Files:**
- Create: `design-system/chalk-icons-catalog.json`
- Create: `scripts/generate_chalk_icons.mjs`
- Create: `scripts/validate_chalk_icons.mjs`
- Create: `app/src/main/java/com/oppo/dynamicisland/ui/icons/ChalkIcons.kt` (generated)
- Modify: `docs/js/icons.js` (generated from single source while keeping `shuffleSvg`, `repeatSvg`, `appBadgeHtml`, demo artwork helpers)
- Test: `app/src/test/java/com/oppo/dynamicisland/ChalkIconsRegistryTest.kt`

**Interfaces:**
- Produces in `ChalkIcons.kt`:
  - `object ChalkIcons` containing lazily cached `val <IconName>: ImageVector` properties for all 134 Android icon names (matching Material names 1-to-1, e.g., `ChalkIcons.Home`, `ChalkIcons.Widgets`, `ChalkIcons.Tune`, `ChalkIcons.PhoneAndroid`, `ChalkIcons.PlayArrow`, `ChalkIcons.Pause`, `ChalkIcons.Notifications`, `ChalkIcons.Bolt`, etc., plus ToQGer hero aliases `ChalkIcons.TrainBadge`).
  - `internal val allIconSpecs: Map<String, List<ChalkStrokePath>>` (pure JVM testable path list for `ChalkIconsRegistryTest`).
- Produces in `docs/js/icons.js`:
  - `DI.icons.icon(name, size, color, cls)` rendering pure multi-path `<svg viewBox="0 0 24 24">` with `stroke-linecap="round"`, `stroke-linejoin="round"`, `fill="none"`, `stroke-width` scaled from `1.85` (0 `<filter>` elements), supporting all 126 existing Web icon keys cleanly.

- [ ] **Step 1: Author `design-system/chalk-icons-catalog.json` covering 100% of all 134 Android icons + 126 Web keys**
  Organize cleanly into:
  - **20% Hero / Front-Facing Tier (~28 icons):** 4 Station navigation icons (`Home`, `Widgets`, `Tune`, `PhoneAndroid`), Media transport (`PlayArrow`, `Pause`, `SkipPrevious`, `SkipNext`, `PlayCircleOutline`, `PauseCircleOutline`, `MusicNote`, `QueueMusic`, `GraphicEq`, `Lyrics`, `Repeat`, `TrainBadge`), Hero badges (`AutoAwesome`, `Palette`, `DashboardCustomize`, `Animation`, `BlurOn`, `OpenInFull`, `Swipe`, `TouchApp`, `Timer`, `HourglassTop`, `SelfImprovement`, `Alarm`).
  - **80% System / Utility Tier (~112 icons):** Every remaining icon from the 134 Android + 126 Web inventory, maintaining exact recognizable silhouettes redrawn strictly with organic `Q` curves, round terminals, `1.85` primary stroke (`1.4–1.6` secondary detail), and 1–2 subtle open-path chalk gaps.

- [ ] **Step 2: Create `scripts/validate_chalk_icons.mjs` and `scripts/generate_chalk_icons.mjs`**
  - Validator enforces:
    1. Every single one of the 134 Android names & 126 Web keys is present.
    2. Zero forbidden constructs (`<filter`, `feTurbulence`, `blur`, unsupported SVG commands).
    3. All coordinates stay inside `0..24`, stroke weights in `1.2..2.4`, non-empty `d` starting with `M`.
    4. Exact 80/20 tier tag (`"hero20"` vs `"sys80"`) recorded on every icon with hero ratio `<= 25%`.
  - Generator writes `app/src/main/java/com/oppo/dynamicisland/ui/icons/ChalkIcons.kt` and updates the pure-vector icon table inside `docs/js/icons.js`.

- [ ] **Step 3: Write failing JVM test `ChalkIconsRegistryTest.kt`**
  Assert:
  - `ChalkIcons.allIconSpecs.size >= 134`.
  - Every `ChalkStrokePath.d` parses cleanly with `androidx.compose.ui.graphics.vector.PathParser().parsePathString(d)` (catches any malformed path syntax before runtime!).
  - Every stroke width is in `1.2f..2.4f` and zero paths contain unsupported filter metadata.

- [ ] **Step 4: Run `node scripts/validate_chalk_icons.mjs` and `node scripts/generate_chalk_icons.mjs`, then run `ChalkIconsRegistryTest`**
  Expected: Validator reports `PASS (140+ icons, 0 violations)`, Gradle `ChalkIconsRegistryTest` PASS.

- [ ] **Step 5: Commit**
  Commit catalog, generator/validator scripts, `ChalkIcons.kt`, `docs/js/icons.js`, and `ChalkIconsRegistryTest.kt`.

---

### Task 3: Chalk Surfaces, Dashed Borders, `<= 4%` Chalk Dust, Chalk Switches, Railway Sliders & 4-Station Floating Dock (Android)

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/theme/TactileBentoSurface.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/screens/UiComponents.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/ChalkDesignSystemTest.kt` (extend with Railway slider progress & station tab metadata tests)

**Interfaces:**
- Produces in `TactileBentoSurface.kt`:
  - `fun Modifier.chalkDashedBorder(color: Color, cornerRadius: Dp, strokeWidth: Dp = 1.5.dp, dashOn: Dp = 6.dp, dashOff: Dp = 4.dp, innerSeamColor: Color? = null): Modifier` (caches `PathEffect` via `remember`)
  - `fun Modifier.chalkDustOverlay(alpha: Float = 0.04f): Modifier` (draws cached `64×64` deterministic `ImageBitmap` tile via `ImageShader`, strictly clamped `<= 0.045f`, applied ONLY on Bento cards, dialogs & expanded pill shell)
  - Updated `TactileBentoCard`, `TactileBentoDialogSurface`, `TactileActionButton` (chalk dashed border + `>= 48dp` hit target + mochi press squish without layout shift), `TactileSearchField` (using `ChalkIcons.Search` & `ChalkIcons.Close`)
- Produces in `UiComponents.kt`:
  - `SectionLabel` using `PatrickHandFontFamily` (`17.sp`, `lineHeight = 22.sp`) + ToQGer chalk station dot
  - `ChalkSwitch(checked: Boolean, enabled: Boolean, accent: Color, onCheckedChange: (Boolean) -> Unit)` (dashed track when OFF, solid pastel rail + dark-rimmed chalk thumb when ON, `>= 48dp` touch area)
  - `ChalkRailwaySlider(value: Float, valueRange: ClosedFloatingPointRange<Float>, accent: Color, rainbowTrack: Boolean = true, onValueChange: (Float) -> Unit)` (Canvas twin parallel chalk rails + chalk sleepers + rainbow pastel fill + headlamp thumb, `>= 48dp` height, accessible drag + tap + semantics)
- Produces in `MainScreen.kt`:
  - `TactileTopHeader`: `PatrickHandFontFamily` (`22.sp`) station title + matte chalk header chips
  - `TactileBottomDock` -> **4-Station Floating Dock**: dashed chalk border, subtle connecting railway line across the 4 stations (`Ga 1` Blue, `Ga 2` Green, `Ga 3` Pink, `Ga 4` Orange), `ChalkIcons.Home`/`Widgets`/`Tune`/`PhoneAndroid`, active pastel underline with zero width shift, `>= 52dp` touch height.

- [ ] **Step 1: Add Chalk surface modifiers (`chalkDashedBorder`, `chalkDustOverlay`) and update Bento containers & buttons in `TactileBentoSurface.kt`**
- [ ] **Step 2: Upgrade `UiComponents.kt` (`SectionLabel`, `SettingSwitchRow` with `ChalkSwitch`, `CompactSliderRow` with `ChalkRailwaySlider`, `GroupDivider` dashed chalk seam)**
- [ ] **Step 3: Upgrade `MainScreen.kt` top header & 4-Station Floating Bottom Dock**
- [ ] **Step 4: Run `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin`**
  Expected: Compiles cleanly and all unit tests PASS.
- [ ] **Step 5: Commit**
  Commit `TactileBentoSurface.kt`, `UiComponents.kt`, `MainScreen.kt`.

---

### Task 4: Migrate All 30 Android UI Files to `ChalkIcons` & Upgrade Dynamic Island Overlays (Media Railway Seekbar + Station Notification Board)

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/MediaOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/LiveActivityOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SplitBubbleOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/screens/HomeTab.kt`, `ModulesTab.kt`, `AppearanceTab.kt`, `SystemTab.kt`
- Modify: All 10 dialogs/pickers (`AlarmManagerDialog.kt`, `AllowedNotifAppsPickerDialog.kt`, `AppBlacklistSheet.kt`, `FloatingAppsPickerDialog.kt`, `OnboardingDialog.kt`, `QuickAppsPickerDialog.kt`, `QuickCalendarEventDialog.kt`, `QuickControlsPickerDialog.kt`, `WeatherCityPickerDialog.kt`, `MainScreen.kt`)

**Interfaces:**
- Consumes: `ChalkIcons.*` (Task 2), `chalkDashedBorder` / `chalkDustOverlay` / `ChalkRailwaySlider` / `PatrickHandFontFamily` (Tasks 1 & 3).
- Produces:
  - Zero remaining `androidx.compose.material.icons.Icons` usages anywhere under `com.oppo.dynamicisland.ui`.
  - Expanded Dynamic Island pill shell uses pure `#000000` matte OLED + `chalkDashedBorder` + subtle `<= 4%` `chalkDustOverlay` (never over notification body text box).
  - `MediaOverlay.kt`: `PatrickHandFontFamily` (`18.sp`) track title, `ChalkRailwaySlider` interactive rainbow-rail media seekbar, `ChalkIcons` transport controls (`SkipPrevious`, `PlayArrow`/`Pause`, `SkipNext`, `Favorite`/`FavoriteBorder`, `Lyrics`, `QueueMusic`).
  - `CallAndNotifOverlay.kt`: Station-dispatch header (`PatrickHandFontFamily` sender name), clean matte `#12151B` message container (`Be Vietnam Pro`), dashed chalk quick-reply & mark-read pills.

- [ ] **Step 1: Upgrade Dynamic Island shell (`DynamicIslandOverlay.kt`, `OverlayComponents.kt`) with chalk dashed border, `<= 4%` chalk dust, and Chalk icons**
- [ ] **Step 2: Upgrade `MediaOverlay.kt` (Railway Seekbar + Patrick Hand title + Chalk transport controls) and `CallAndNotifOverlay.kt` (Station Dispatch card + clean matte message container)**
- [ ] **Step 3: Migrate remaining Overlay files (`ExpandedQuickPanel`, `LiveActivityOverlay`, `SystemAlertsOverlay`, `VnAndOtpOverlay`, `SplitBubbleOverlay`), 4 Tab screens (`HomeTab`, `ModulesTab`, `AppearanceTab`, `SystemTab`), and all 9 dialogs to `ChalkIcons.*` + `Patrick Hand` display titles**
- [ ] **Step 4: Automated audit + compile & test**
  Verify `Select-String -Path "app/src/main/java/com/oppo/dynamicisland/ui/**/*.kt" -Pattern "Icons\.(Rounded|AutoMirrored|Default|Outlined|Filled)"` returns `0` matches, and `./gradlew :app:testDebugUnitTest :app:assembleDebug` succeeds cleanly!
- [ ] **Step 5: Commit**
  Commit overlay upgrades & full `ChalkIcons` migration.

---

### Task 5: Sync Full Offline Web Preview (`docs/`) to Rainbow Line Chalk

**Files:**
- Modify: `docs/css/styles.css`
- Modify: `docs/js/themes.js`
- Modify: `docs/js/overlay.js`
- Modify: `docs/js/companion.js`
- Modify: `docs/js/studio.js`
- Modify: `docs/index.html`

**Interfaces:**
- Consumes: `docs/assets/fonts/patrick_hand_regular.ttf` (Task 1) and regenerated `docs/js/icons.js` (Task 2).
- Produces: Full interactive offline simulator (`docs/index.html`) matching the Android Rainbow Line Chalk v5.3.0 look: `Patrick Hand` display titles + `Be Vietnam Pro` body, Blackboard OLED Matte surfaces, dashed chalk Bento cards (`<= 4%` pure-CSS chalk dust), Chalk switches, Railway Track Media seekbar & sliders, and 4-Station Floating Bottom Dock, with `0` `<filter>` / `backdrop-filter` / `blur()`.

- [ ] **Step 1: Update `docs/css/styles.css` & `docs/index.html`**
  Add `@font-face` for local `patrick_hand_regular.ttf`, Blackboard OLED + ToQGer Rainbow Chalk CSS variables, `.chalk-surface` (`opacity: 0.04`, zero filters), dashed Bento borders, Chalk switches, Railway Track slider styles, and 4-Station dock styles.
- [ ] **Step 2: Update `docs/js/themes.js`**
  Add `RAINBOW_CHALK` theme pack (matching `RainbowChalkDarkPalette` / `RainbowChalkLightPalette`) and set as flagship default while keeping all existing 6 packs selectable.
- [ ] **Step 3: Update `docs/js/overlay.js`, `docs/js/companion.js`, and `docs/js/studio.js`**
  Wire the pure-vector Railway Track SVG into the Media seekbar & calibration sliders, update the 4-Station Bottom Dock rail & underlines, and sync `Patrick Hand` display headings across Media, Notification, Quick Panel, and Companion tabs.
- [ ] **Step 4: Run automated check (`0` `<filter>`, `0` `feTurbulence`, `0` `backdrop-filter` in `docs/`) and commit**

---

### Task 6: Final Cross-Platform Verification (Gradle Tests + Debug APK + Live Browser Inspection)

**Files:**
- Verify: entire worktree `D:\4_Projects\DynamicIsland\.worktrees\tactile-bento-matte-oled`

- [ ] **Step 1: Run full Android test suite & build**
  Run: `./gradlew testDebugUnitTest assembleDebug`
  Expected: `BUILD SUCCESSFUL`, all unit tests pass (including `ChalkDesignSystemTest`, `ChalkIconsRegistryTest`, `TactileBentoTokensTest`, `ColorPacksAndOemTest`, and all Gate 1–5 tests).
- [ ] **Step 2: Run icon validator & anti-pattern audit**
  Run: `node scripts/validate_chalk_icons.mjs` + check `0` Material `Icons.Rounded.*` remaining in `ui/` + `0` `<filter>`/`feTurbulence` in `docs/`.
- [ ] **Step 3: Live browser verification of `docs/index.html`**
  Serve `docs/` locally and inspect via browser subagent across Home/Modules/Appearance/System tabs + Media & Notification Dynamic Island overlays + Dark/Light toggle; confirm `0` console errors, crisp Vietnamese `Patrick Hand` diacritics, and zero punch-hole clipping.
- [ ] **Step 4: Present summary & branch readiness to user.**
