# Dynamic Island v5.1.0 (Stage 1 — Android Stabilization & Pastel Island Redesign) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix all 5 real-world bugs (Compact Call/Timer width lock, Mic privacy dot & false Mic button on Meet, Permissions numbering, 360 dp Companion App truncation, and Messenger E2EE auto-sensitive false positive), redesign all non-Media Dynamic Island panels in a streamlined minimal-rounded pastel style, and verify live on the connected OPPO CPH2781.

**Architecture:** Extract pure JVM-testable policies for compact pill layout width, mic privacy/hardware filtering, notification sensitivity masking, relative time formatting, and charging telemetry (`V / °C / A / W`). Add 5 lightweight zero-dependency Compose primitives in `OverlayComponents.kt` and apply them uniformly across non-Media overlay panels while leaving `MediaOverlay.kt` and the Banking-Safe Dual-Mode engine completely untouched.

**Tech Stack:** Kotlin 2.0.21, Jetpack Compose BOM `2024.10.01`, Material 3, Android SDK 31–35, JUnit 4 + `kotlinx-coroutines-test`, ADB on OPPO `CPH2781` (`360×791 dp`, `480 dpi`).

**Spec:** `docs/superpowers/specs/2026-12-22-island-v51-stabilization-design.md`

## Global Constraints

- Zero new third-party dependencies (`app/build.gradle.kts` remains zero-bloat).
- Do NOT modify `MediaOverlay.kt` (phone battery, earbuds battery, lyrics, queue, and vinyl remain untouched).
- Overlay base remains AMOLED pure black (`#000000`) around the cutout; all accents derive from `LocalIslandZoneColors`.
- Download progress bar MUST be smooth and flat/rounded (`trơn ngang`), never wavy.
- Icons remain minimal and rounded pastel — no cartoon smiley faces.
- All copy changes stay 100% synchronized across `EnStrings.kt`, `ViStrings.kt`, and `DeStrings.kt`.
- Zero background polling loops; all charging telemetry reads from existing `BatteryManager` broadcasts.
- Every bug fix is backed by a failing-first JVM unit test verified green in `./gradlew testDebugUnitTest`.

## Review Focus

- **Google Meet ongoing call with `hasMuteAction = false` and active VoIP recording stream:** Compact width honors user's slider (`e.g. 140dp`), Expanded Call hides Mic button, orange Mic privacy dot is suppressed while Call is active.
- **Messenger E2EE notification on UNLOCKED screen (`is_encrypted = true`, `VISIBILITY_PRIVATE`/`VISIBILITY_SECRET`, or standard lockscreen `publicVersion = "Sensitive notification"`):** `forceMaskAlways` MUST be `false` so content displays normally when unlocked, while `isSensitive` still masks it on the lockscreen when `maskSensitiveOnLockscreen = true`.
- **Charging telemetry on devices missing current or temperature (`0` or negative values):** `voltageVolts`, `temperatureC`, and `currentAmps` gracefully normalize to `null` (never display `0.0 V`, `0.0°C`, or `-0.0 A`) and Expanded Charging stays cleanly aligned.
- **Long Vietnamese/German tab titles (`"Hình dáng & Lò xo"`, `"Hệ thống ColorOS"`) on `360 dp` width at `font_scale = 1.0`:** 2-row Top Header (`[Mini-Island + Title | v5.1.0 · 120Hz]` + `[OPPO CPH2781 | Theme + EN/VI/DE]`) and 2-line Font cards display 100% of text with zero ellipsis.
- **Split Dual Island with active Call or Timer:** `resolveCompactPillWidthDp` caps primary width at `248f` in Split Dual and switches Call/Timer to narrow icon+time mode without clipping.

---

### Task 1: Pure Policies & Root-Cause Fixes (Compact Width, Mic Privacy, Messenger Sensitivity, Charging Telemetry)

**Files:**
- Create: `app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandOverlayLayoutPolicy.kt`
- Create: `app/src/main/java/com/oppo/dynamicisland/providers/notification/NotificationSensitivityPolicy.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/core/model/IslandModels.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt`

**Interfaces:**
- Produces:
  - `IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(profileCompactWidthDp: Float, isSplitDual: Boolean): Float`
  - `IslandOverlayLayoutPolicy.isCompactCallNarrow(pillWidthDp: Float, isSplitDual: Boolean): Boolean`
  - `IslandOverlayLayoutPolicy.isCompactTimerNarrow(pillWidthDp: Float, isSplitDual: Boolean): Boolean`
  - `IslandOverlayLayoutPolicy.isCompactNotificationMinimal(pillWidthDp: Float): Boolean`
  - `IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute: Boolean, clientSilencedFlags: List<Boolean>): Boolean`
  - `IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(isMicInUse: Boolean, primaryItem: IslandItem?): Boolean`
  - `NotificationSensitivityPolicy.shouldForceMaskAlways(pkg: String, sensitivePackages: Set<String>, extraFlags: Map<String, Boolean>, publicVersionText: String): Boolean`
  - `ChargingIslandItem(..., voltageVolts: Float? = null, temperatureC: Float? = null, currentAmps: Float? = null)`
  - `SystemEventReceiver.Companion.ChargingMetrics(..., voltageVolts: Float? = null, temperatureC: Float? = null, currentAmps: Float? = null)`

- [ ] **Step 1: Write failing unit tests in `V51StabilizationTest.kt`**

```kotlin
package com.oppo.dynamicisland

import android.os.BatteryManager
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.providers.notification.NotificationSensitivityPolicy
import com.oppo.dynamicisland.providers.system.SystemEventReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V51StabilizationTest {

    @Test
    fun compactWidth_honorsUserSliderForCallAndTimerWithout218Floor() {
        assertEquals(142f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(142f, isSplitDual = false), 0.01f)
        assertEquals(84f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(60f, isSplitDual = false), 0.01f)
        assertEquals(248f, IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(300f, isSplitDual = true), 0.01f)
        assertTrue(IslandOverlayLayoutPolicy.isCompactCallNarrow(160f, isSplitDual = false))
        assertFalse(IslandOverlayLayoutPolicy.isCompactCallNarrow(210f, isSplitDual = false))
        assertTrue(IslandOverlayLayoutPolicy.isCompactCallNarrow(220f, isSplitDual = true))
        assertTrue(IslandOverlayLayoutPolicy.isCompactTimerNarrow(170f, isSplitDual = false))
        assertTrue(IslandOverlayLayoutPolicy.isCompactNotificationMinimal(175f))
        assertFalse(IslandOverlayLayoutPolicy.isCompactNotificationMinimal(220f))
    }

    @Test
    fun micPrivacyFilter_ignoresSilencedMutedAndSuppressesDuringCall() {
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = true, clientSilencedFlags = listOf(false)))
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = listOf(true, true)))
        assertFalse(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = emptyList()))
        assertTrue(IslandOverlayLayoutPolicy.isMicHardwareActive(isMicrophoneMute = false, clientSilencedFlags = listOf(true, false)))

        val meetCall = CallIslandItem(
            id = "call_meet",
            sourcePackage = "com.google.android.apps.meetings",
            notificationKey = "k1",
            appName = "Meet",
            callerName = "Your video call",
            statusText = "Tap to return",
            isOngoing = true,
            hasMuteAction = false
        )
        assertFalse(IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(isMicInUse = true, primaryItem = meetCall))
        assertTrue(IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(isMicInUse = true, primaryItem = null))
        assertTrue(
            IslandOverlayLayoutPolicy.resolveEffectiveMicIndicator(
                isMicInUse = true,
                primaryItem = MediaIslandItem(id = "m", sourcePackage = "p", appName = "A", title = "T", artist = "R")
            )
        )
    }

    @Test
    fun sensitivityPolicy_doesNotFalseMaskMessengerE2eeOrLockscreenPlaceholders() {
        // Messenger E2EE extra key & Android lockscreen publicVersion must NOT force-mask when unlocked
        assertFalse(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.facebook.orca",
                sensitivePackages = emptySet(),
                extraFlags = mapOf("is_encrypted" to true, "e2ee_encrypted" to true, "sensitive_content" to true),
                publicVersionText = "Sensitive notification content hidden"
            )
        )
        // Explicit user-configured sensitive package MUST force-mask
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.facebook.orca",
                sensitivePackages = setOf("com.facebook.orca"),
                extraFlags = emptyMap(),
                publicVersionText = ""
            )
        )
        // Genuine ColorOS App Lock extra or publicVersion marker MUST force-mask
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.zing.zalo",
                sensitivePackages = emptySet(),
                extraFlags = mapOf("oplus_applock_hide" to true),
                publicVersionText = ""
            )
        )
        assertTrue(
            NotificationSensitivityPolicy.shouldForceMaskAlways(
                pkg = "com.zing.zalo",
                sensitivePackages = emptySet(),
                extraFlags = emptyMap(),
                publicVersionText = "Ứng dụng bị khóa"
            )
        )
    }

    @Test
    fun chargingMetrics_extractsVoltageTemperatureAndCurrentSafely() {
        val m = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 64,
            pluggedType = BatteryManager.BATTERY_PLUGGED_AC,
            voltageMv = 3920,
            rawCurrentNow = 4_200_000,
            temperatureTenthsC = 365,
            vendorVoocHint = true
        )
        assertEquals(3.92f, m.voltageVolts!!, 0.01f)
        assertEquals(36.5f, m.temperatureC!!, 0.05f)
        assertEquals(4.2f, m.currentAmps!!, 0.05f)

        val missing = SystemEventReceiver.classifyChargingMetrics(
            batteryPct = 50,
            pluggedType = BatteryManager.BATTERY_PLUGGED_USB,
            voltageMv = 0,
            rawCurrentNow = 0,
            temperatureTenthsC = 0
        )
        assertNull(missing.voltageVolts)
        assertNull(missing.temperatureC)
        assertNull(missing.currentAmps)
    }
}
```

- [ ] **Step 2: Run test to verify RED**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.oppo.dynamicisland.V51StabilizationTest"`
Expected: FAIL (unresolved `IslandOverlayLayoutPolicy`, `NotificationSensitivityPolicy`, missing `temperatureTenthsC` / `voltageVolts`).

- [ ] **Step 3: Implement `IslandOverlayLayoutPolicy`, `NotificationSensitivityPolicy`, and extend `ChargingIslandItem` / `SystemEventReceiver`**

- Create `IslandOverlayLayoutPolicy.kt` with the exact methods in `Interfaces` (`resolveCompactPillWidthDp` clamps to `84f..(if (isSplitDual) 248f else 356f)`; `isCompactCallNarrow` returns `isSplitDual || pillWidthDp < 180f`; `isCompactTimerNarrow` returns `isSplitDual || pillWidthDp < 185f`; `isCompactNotificationMinimal` returns `pillWidthDp < 190f`; `isMicHardwareActive` returns `!isMicrophoneMute && clientSilencedFlags.any { !it }`; `resolveEffectiveMicIndicator` returns `isMicInUse && primaryItem !is CallIslandItem`).
- Create `NotificationSensitivityPolicy.kt` matching ONLY:
  1. `pkg in sensitivePackages`
  2. `extraFlags` entries where value is `true` AND lowercased key contains `"applock"`, `"app_lock"`, `"oplus_hide_content"`, or `"coloros_hide_content"`
  3. `publicVersionText` (lowercased) containing `"app lock"` or `"ứng dụng bị khóa"`
- Extend `ChargingIslandItem` in `IslandModels.kt` with optional `val voltageVolts: Float? = null`, `val temperatureC: Float? = null`, `val currentAmps: Float? = null`.
- Extend `SystemEventReceiver.Companion.ChargingMetrics` and `classifyChargingMetrics(..., temperatureTenthsC: Int = 0)` to populate normalized `voltageVolts` (when `voltageMv in 1000..15000`), `temperatureC` (when `temperatureTenthsC in 1..1200`), and `currentAmps` (when `absCurrentA > 0.05f`), and wire `BatteryManager.EXTRA_TEMPERATURE` in `readChargingItemSnapshot`.
- Wire `IslandOverlayLayoutPolicy.isMicHardwareActive(...)` in `OverlayWindowHost.kt` (`audioRecordingCallback` & `registerPrivacyIndicatorCallbacks`, using `AudioRecordingConfiguration.isClientSilenced` + `audioManager?.isMicrophoneMute == true`).
- Wire `NotificationSensitivityPolicy.shouldForceMaskAlways(...)` in `IslandNotificationService.kt` (`shouldForceMaskSensitive`).
- Wire `IslandOverlayLayoutPolicy.resolveCompactPillWidthDp(...)` and `resolveEffectiveMicIndicator(...)` in `DynamicIslandOverlay.kt` (removing the hardcoded `218f`/`232f` floor and passing `targetWidth` to Call, Timer, and Notification compact composables).

- [ ] **Step 4: Run tests to verify GREEN**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS (all existing 42+ tests + new `V51StabilizationTest` pass, 0 failures).

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandOverlayLayoutPolicy.kt app/src/main/java/com/oppo/dynamicisland/providers/notification/NotificationSensitivityPolicy.kt app/src/main/java/com/oppo/dynamicisland/core/model/IslandModels.kt app/src/main/java/com/oppo/dynamicisland/providers/system/SystemEventReceiver.kt app/src/main/java/com/oppo/dynamicisland/service/OverlayWindowHost.kt app/src/main/java/com/oppo/dynamicisland/service/IslandNotificationService.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt
git commit -m "fix(core): honor compact call/timer width, harden mic privacy & fix Messenger auto-sensitive"
```

---

### Task 2: Shared Pastel Expressive Overlay Primitives & Relative Timestamp Formatter

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt`
- Test: `app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt`

**Interfaces:**
- Produces (in `com.oppo.dynamicisland.ui.overlay`):
  - `formatRelativeNotificationTime(timestampMs: Long, nowMs: Long, language: AppLanguage): String`
  - `@Composable internal fun PastelIconBadge(icon: ImageVector, accent: Color, size: Dp = 40.dp, iconSize: Dp = 20.dp, cornerRadius: Dp = 20.dp)`
  - `@Composable internal fun ToneMatchedControlsButton(accent: Color, contentDescription: String, size: Dp = 28.dp, onClick: () -> Unit)`
  - `@Composable internal fun ScallopedChargingRing(progress: Float, accent: Color, size: Dp = 48.dp)`
  - `@Composable internal fun SmoothCapsuleProgressBar(progress: Float, accent: Color, modifier: Modifier = Modifier, indeterminate: Boolean = false)`
  - `@Composable internal fun ExpressivePillButton(label: String, accent: Color, modifier: Modifier = Modifier, icon: ImageVector? = null, filled: Boolean = false, onClick: () -> Unit)`

- [ ] **Step 1: Add failing relative timestamp unit test to `V51StabilizationTest.kt`**

Assert `formatRelativeNotificationTime`:
- `< 60s` → `"Now"` (`EN`), `"Vừa xong"` (`VI`), `"Jetzt"` (`DE`)
- `5 min` → `"5m"` (`EN`), `"5p"` (`VI`), `"5 Min."` (`DE`)
- `2 hours` → `"2h"` (`EN`), `"2g"` (`VI`), `"2 Std."` (`DE`)

- [ ] **Step 2: Run test to verify RED**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.oppo.dynamicisland.V51StabilizationTest"`
Expected: FAIL (`Unresolved reference: formatRelativeNotificationTime`).

- [ ] **Step 3: Implement `formatRelativeNotificationTime` and the 5 Compose primitives in `OverlayComponents.kt`**

- `ScallopedChargingRing`: 10-lobe subtle scalloped circle drawn on `Canvas` with sinusoidal radius modulation `r(θ) = R * (1 + 0.065 * sin(10 * θ))`, dimmed full track + active progress arc (`-90°` start) with rounded stroke caps and a centered `Icons.Rounded.Bolt` icon tinted `accent`. Zero animation loops.
- `SmoothCapsuleProgressBar`: flat horizontal `6.dp` height pill (`RoundedCornerShape(99.dp)`), subtle `Color.White.copy(alpha = 0.14f)` track, smooth `accent` fill (with clean static `0.35f` fallback when `indeterminate`). Explicitly NOT wavy.
- `ToneMatchedControlsButton`: `FrostedCircleIconButton` styled strictly with the host panel's `accent` (`tint = accent`, `highlighted = true`, `accent = accent`) so Quick Controls blends seamlessly into Call/Charging/Bluetooth/Download cards.
- `PastelIconBadge`: soft tinted circular/squircle badge (`accent.copy(alpha = 0.18f)` fill, `0.75.dp` border `accent.copy(alpha = 0.36f)`, crisp rounded icon).
- `ExpressivePillButton`: soft rounded pill (`height = 38.dp`, `RoundedCornerShape(19.dp)`), `filled = true` uses `accent` solid pastel with `OverlayOnAccent` text/icon; `filled = false` uses `accent.copy(alpha = 0.18f)` with `accent.copy(alpha = 0.35f)` hairline border and crisp white/accent ink.

- [ ] **Step 4: Run tests to verify GREEN**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/java/com/oppo/dynamicisland/ui/overlay/OverlayComponents.kt app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt
git commit -m "feat(overlay): add reusable pastel badge, scalloped charging ring & smooth progress bar primitives"
```

---

### Task 3: Redesign Call & Notification Panels (`CallAndNotifOverlay.kt`)

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt`

**Interfaces:**
- Consumes: `IslandOverlayLayoutPolicy`, `PastelIconBadge`, `ToneMatchedControlsButton`, `ExpressivePillButton`, `formatRelativeNotificationTime` from Tasks 1–2.
- Updates call-sites in `DynamicIslandOverlay.kt` to pass `pillWidthDp = targetWidth` (and `isSplitDual`) to `CompactCallContent`, and `pillWidthDp = targetWidth` + `appLanguage = prefs.appLanguage` to `TransientNotificationContent` / `ExpandedNotificationContent`.

- [ ] **Step 1: Update `CompactCallContent` in `CallAndNotifOverlay.kt`**

- Accept `pillWidthDp: Dp = 180.dp` and `isSplitDual: Boolean = false`.
- Use `val narrow = IslandOverlayLayoutPolicy.isCompactCallNarrow(pillWidthDp.value, isSplitDual)`.
- When `narrow`: Left renders only the `22.dp` pastel circular Call/MicOff badge; Right renders only tabular `formatTime(elapsedMs)`.
- When wide: Left adds compact caller name (`maxLines = 1, Ellipsis`); Right adds `BatteryFriendlyVisualizerBars` (if `!item.isMuted`) + `formatTime(elapsedMs)`.

- [ ] **Step 2: Redesign `ExpandedCallContent` in `CallAndNotifOverlay.kt`**

- Remove the duplicate `"Tap to return..."` text line: for ongoing calls show clean `"${item.appName} · $durationLabel"` (or `"${item.appName} · ${s.incomingCall}"` for incoming) above bold `item.callerName`.
- Remove the Settings gear button (`Icons.Rounded.Settings`) completely.
- Replace the hardcoded blue `PastelBlueAccent` Widgets button with `ToneMatchedControlsButton(accent = callAccent, contentDescription = s.openQuickPanelCd) { coordinator.openQuickActions(0) }`.
- Soften avatar container (`44.dp` clean circle, subtle pastel border `callAccent.copy(alpha = 0.38f)` instead of bright double halo; for app-icon fallback when `item.avatarIcon` is a bright app icon or null, apply clean circular clip with subtle dark scrim `Color.Black.copy(alpha = 0.10f)` so it sits comfortably on AMOLED black).
- Bottom Action Row:
  - Ongoing call: `ExpressivePillButton` (`Return to Call`, `accent = SuperVoocGreen`, `filled = false`, `weight(1.3f)`), optional Mic circle button **ONLY if `item.hasMuteAction || item.isDemo`**, and `ExpressivePillButton` (`End`, `accent = CallRed`, `filled = true`) when `item.hasDeclineAction`.
  - Incoming call: clean pastel `[Decline]` (`CallRed`) and `[Answer]` (`SuperVoocGreen`) `ExpressivePillButton`s.

- [ ] **Step 3: Redesign `TransientNotificationContent` & `ExpandedNotificationContent` (`feedback/8.jpg` style)**

- `TransientNotificationContent`: accept `pillWidthDp: Dp = 200.dp`.
  - When `IslandOverlayLayoutPolicy.isCompactNotificationMinimal(pillWidthDp.value)`: Left renders clean `24.dp` circular/squircle app icon badge; Right renders `24.dp` circular sender avatar (or `Lock` icon if hidden, or soft pastel accent dot if no avatar) — matching `8.jpg` compact capsule cleanly around punch-hole.
  - When wider: cleanly adds sender title (left) and 1-line message snippet (right).
- `ExpandedNotificationContent`: accept `appLanguage: AppLanguage = AppLanguage.EN`.
  - Top row (entire row clickable → `coordinator.openNotification(item)` which preserves ColorOS Floating Window / app open):
    - `42.dp` circular avatar (`item.avatarIcon ?: item.appIcon`) with a `16.dp` bottom-end circular `appIcon` badge ringed by `1.5.dp` `#000000` (when `avatarIcon != null && appIcon != null && !hidden`), matching `8.jpg`.
    - Middle column: Header row with `senderTitle` (`14.sp` bold) on left + relative timestamp `formatRelativeNotificationTime(item.timestampMs, System.currentTimeMillis(), appLanguage)` (`11.sp`, `Color.White.copy(alpha = 0.56f)`) on right (removing the extra top-right button chrome!); message text below (`12.5.sp`, `maxLines = if (showReplyInput) 2 else 3`).
  - Bottom action row: 2 clean soft pastel `ExpressivePillButton`s (`[Quick Reply]` with `filled = true, accent = ZoneCommsAccent` when `item.canDirectReply && !hidden`; `[Mark Read]` with `filled = false, accent = ZoneCommsAccent`). Inline reply input stays functional when `showReplyInput` is toggled.

- [ ] **Step 4: Compile & run unit tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS (0 compile errors, all tests green).

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/java/com/oppo/dynamicisland/ui/overlay/CallAndNotifOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt
git commit -m "feat(overlay): streamline Call and Notification panels in pastel minimal style"
```

---

### Task 4: Redesign Charging, Download & Unify Remaining Non-Media Panels

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/LiveActivityOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt` (demo charging sample telemetry only)
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt` (pass `pillWidthDp` to `CompactTimerContent`)

**Interfaces:**
- Consumes: `PastelIconBadge`, `ToneMatchedControlsButton`, `ScallopedChargingRing`, `SmoothCapsuleProgressBar`, `ExpressivePillButton`, `IslandOverlayLayoutPolicy.isCompactTimerNarrow` from Tasks 1–2.

- [ ] **Step 1: Upgrade `TransientChargingContent` & `ExpandedChargingContent` (`SystemAlertsOverlay.kt`) + demo telemetry (`IslandStateCoordinator.kt`)**

- `TransientChargingContent`: soft `22.dp` circular pastel bolt/plug badge on left (with compact watt tag if wide) + crisp `%` ring/label on right.
- `ExpandedChargingContent`:
  - Left: `ScallopedChargingRing(progress = item.batteryPct / 100f, accent = accent, size = 48.dp)`.
  - Middle: Clean 2-row tabular telemetry layout matching `feedback/9.jpg`:
    - Col 1: status (`SuperVOOC` / `Fast Charge` / `Charging`, `11.sp` dimmed) over **`${item.batteryPct}%`** (`15.sp` bold pastel `accent`, `TABULAR_NUMS`).
    - Col 2 (only shown if `voltageVolts != null || temperatureC != null`): `voltageVolts?.let { "%.1f V".format(it) }` over `temperatureC?.let { "%.1f°C".format(it) }`.
    - Col 3 (only shown if `currentAmps != null || estimatedWatts != null`): `currentAmps?.let { "≈ %.2f A".format(it) }` over `estimatedWatts?.let { "${it.roundToInt()} W" }`.
  - Right: `ToneMatchedControlsButton(accent = accent, contentDescription = s.openQuickPanelCd) { coordinator.openQuickActions(0) }`.
- In `IslandStateCoordinator.kt` demo charging trigger, supply realistic sample telemetry (`voltageVolts = 4.32f`, `temperatureC = 34.8f`, `currentAmps = 7.4f`, `estimatedWatts = 80f`) so testing Charging in the Test Studio displays the full telemetry card.

- [ ] **Step 2: Upgrade `CompactDownloadContent` & `ExpandedDownloadContent` (`LiveActivityOverlay.kt`)**

- `CompactDownloadContent`: soft `22.dp` pastel squircle badge (`PastelIconBadge(..., cornerRadius = 8.dp)`) + clean circular progress ring & `%`.
- `ExpandedDownloadContent`:
  - Single-line header: `PastelIconBadge(icon = ..., accent = accent, size = 38.dp, iconSize = 19.dp, cornerRadius = 12.dp)` + single clean line `"${item.appName} · $pct%"` (with subtle subtitle `item.title` only if distinct and space permits) + `ToneMatchedControlsButton(accent = accent, contentDescription = s.openQuickPanelCd) { coordinator.openQuickActions(0) }`.
  - Directly beneath: `SmoothCapsuleProgressBar(progress = item.progressFraction, accent = accent, indeterminate = item.indeterminate, modifier = Modifier.fillMaxWidth())` — **smooth horizontal bar, zero wave**.

- [ ] **Step 3: Unify remaining non-Media panels (`Bluetooth`, `Ringer`, `Unlock`, `Timer/Pomodoro`, `Navigation`, `Wallet`, `AlarmRinging`, `VnLiveActivity`, `Otp`, light polish on `ExpandedQuickPanel`)**

- `ExpandedBluetoothContent`: `PastelIconBadge` + `ToneMatchedControlsButton(accent = tint, ...)` (eliminates hardcoded blue Widgets button).
- `TransientBluetoothContent`, `TransientRingerContent`, `TransientUnlockContent`: soft pastel circular icon badges (`22.dp`) for clean visual harmony around the punch-hole.
- `CompactTimerContent`: accept `pillWidthDp: Dp = 190.dp`, hide text label when `IslandOverlayLayoutPolicy.isCompactTimerNarrow(pillWidthDp.value, isSplitDual)` so Timer respects user Compact Width cleanly.
- `ExpandedTimerContent`, `ExpandedNavigationContent`, `ExpandedWalletContent`, `ExpandedVnLiveActivityContent`, `ExpandedOtpContent`: use `PastelIconBadge` and `ExpressivePillButton` so all expanded panels share identical rounded pastel geometry.
- `ExpandedQuickPanel.kt`: keep the 3-tab structure (`Controls / Apps / Calendar`) unchanged; check for any hardcoded clashing colors or text clipping and polish alignment cleanly.
- Verify `MediaOverlay.kt` has **0 lines modified**.

- [ ] **Step 4: Compile & run unit tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS.

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/java/com/oppo/dynamicisland/ui/overlay/SystemAlertsOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/LiveActivityOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/VnAndOtpOverlay.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/ExpandedQuickPanel.kt app/src/main/java/com/oppo/dynamicisland/ui/overlay/DynamicIslandOverlay.kt app/src/main/java/com/oppo/dynamicisland/core/coordinator/IslandStateCoordinator.kt
git commit -m "feat(overlay): upgrade Charging telemetry, smooth Download bar & unify non-Media pastel panels"
```

---

### Task 5: Companion App `360 dp` Zero-Truncation Layout, `1 → 8` Permissions & Version Bump (`v5.1.0`)

**Files:**
- Modify: `app/src/main/java/com/oppo/dynamicisland/core/i18n/EnStrings.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/core/i18n/ViStrings.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/core/i18n/DeStrings.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt`
- Modify: `app/src/main/java/com/oppo/dynamicisland/ui/screens/SystemTab.kt`
- Modify: `app/build.gradle.kts`
- Test: `app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt`

- [ ] **Step 1: Add failing unit test for sequential `1.`–`8.` permissions across `EN`, `VI`, `DE` in `V51StabilizationTest.kt`**

```kotlin
@Test
fun permissionsChecklist_numberedSequentiallyOneToEightAcrossAllLocales() {
    for (lang in AppLanguage.entries) {
        val s = stringsFor(lang)
        val ordered = listOf(
            s.permRestrictedTitle,
            s.permNotifTitle,
            s.permBatteryTitle,
            s.permBluetoothTitle,
            s.permBrightnessTitle,
            s.permCalendarTitle,
            s.permLocationTitle,
            s.permUsageNfcTitle
        )
        ordered.forEachIndexed { idx, title ->
            assertTrue("Expected '${idx + 1}. ' prefix for $lang: $title", title.startsWith("${idx + 1}. "))
        }
        assertFalse("permAccessibilityTitle should not carry stale '2. ' prefix", s.permAccessibilityTitle.startsWith("2. "))
    }
}
```

- [ ] **Step 2: Run test to verify RED**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.oppo.dynamicisland.V51StabilizationTest.permissionsChecklist_numberedSequentiallyOneToEightAcrossAllLocales"`
Expected: FAIL (row 2 starts with `"3. "`, row 7 `permLocationTitle` has no number, `permAccessibilityTitle` starts with `"2. "`).

- [ ] **Step 3: Fix `1 → 8` numbering across `EnStrings.kt`, `ViStrings.kt`, `DeStrings.kt`**

- Update `permRestrictedTitle` (`1.`), `permNotifTitle` (`2.`), `permBatteryTitle` (`3.`), `permBluetoothTitle` (`4.`), `permBrightnessTitle` (`5.`), `permCalendarTitle` (`6.`), `permLocationTitle` (`7.`), `permUsageNfcTitle` (`8.`), and strip `"2. "` from `permAccessibilityTitle` in all 3 locale files.

- [ ] **Step 4: Fix `360 dp` truncation in `MainScreen.kt` (2-Row Header) & `SystemTab.kt` (2-Line Font Cards) + bump `v5.1.0`**

- In `MainScreen.kt`:
  - Split `deviceSubtitle` into `deviceModelLabel = DeviceOemProfile.deviceDisplayName` and `versionHzBadge = "v${BuildConfig.VERSION_NAME} · ${DeviceOemProfile.getRefreshRateHz(context)}Hz"`.
  - Refactor `LiquidGlassTopHeader` into **2 clean rows**:
    - **Row 1:** `[Mini-Island AMOLED Emblem]` + `[Tab Title]` (`17.5.sp`, `weight(1f)`, `maxLines = 1`) + compact glass pill `[v5.1.0 · 120Hz]` (`9.5.sp` tabular, `accent` border tint).
    - **Row 2:** `[deviceModelLabel]` (`11.sp` medium, `weight(1f)`, full text visible) + full `[Dark | Light | Auto]` Theme capsule + full `[EN | VI | DE]` Language capsule.
- In `SystemTab.kt`:
  - Replace the single-line `SegmentedPillBar` for Typography with a 3-column selectable glass card `Row(horizontalArrangement = Arrangement.spacedBy(8.dp))` where each card displays 2 balanced centered lines (`"IBM Plex\nSans"`, `"Be Vietnam\nPro"`, `"System\nDefault"`) in its actual `FontFamily` (`resolveFontFamily(preset)`) with zero ellipsis on `360 dp`.
- In `app/build.gradle.kts`: bump `versionCode = 52`, `versionName = "5.1.0"`.

- [ ] **Step 5: Run full unit test suite to verify GREEN**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS (all tests across entire suite pass, 0 failures).

- [ ] **Step 6: Commit**

```powershell
git add app/src/main/java/com/oppo/dynamicisland/core/i18n/EnStrings.kt app/src/main/java/com/oppo/dynamicisland/core/i18n/ViStrings.kt app/src/main/java/com/oppo/dynamicisland/core/i18n/DeStrings.kt app/src/main/java/com/oppo/dynamicisland/ui/MainScreen.kt app/src/main/java/com/oppo/dynamicisland/ui/screens/SystemTab.kt app/build.gradle.kts app/src/test/java/com/oppo/dynamicisland/V51StabilizationTest.kt
git commit -m "fix(ui): 2-row 360dp header, 2-line font cards, 1-8 permission numbering & bump v5.1.0"
```

---

### Task 6: Release Build Verification & Live USB Install on OPPO `CPH2781`

**Files:**
- Build output: `app/build/outputs/apk/release/app-release.apk`
- Verify: `git diff` confirms `MediaOverlay.kt` untouched

- [ ] **Step 1: Run complete JVM unit test suite & Release APK build**

Run: `.\gradlew.bat testDebugUnitTest assembleRelease`
Expected: `BUILD SUCCESSFUL` with 0 test failures and signed `app-release.apk` generated.

- [ ] **Step 2: Verify `MediaOverlay.kt` untouched & install APK to OPPO `CPH2781` via ADB**

Run:
```powershell
git diff main~5 -- app/src/main/java/com/oppo/dynamicisland/ui/overlay/MediaOverlay.kt
& 'C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe' install -r app\build\outputs\apk\release\app-release.apk
& 'C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe' shell am start -n io.personal.dynamicisland/com.oppo.dynamicisland.ui.MainActivity
```
Expected: Empty diff for `MediaOverlay.kt`, `Success` on ADB install, `MainActivity` launches cleanly with `versionName=5.1.0` and zero crashes in `logcat`.

- [ ] **Step 3: Report live verification checklist to user and wait for on-device feedback before Stage 2 (`docs/index.html` + repo cleanup)**
