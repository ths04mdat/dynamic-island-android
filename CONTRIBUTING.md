# Contributing to Dynamic Island for Android

Thank you for your interest in contributing to **Dynamic Island for Android**!

## Engineering Principles
1. **Zero-Bloat Discipline**: Avoid adding heavy third-party networking, image-loading, JSON, or DI libraries when native Android SDK APIs (`HttpURLConnection`, `org.json`, Jetpack Compose, Coroutines) solve the problem cleanly.
2. **0% Background Battery Drain**: Never run continuous polling loops when the screen is off or when an Expanded Panel is collapsed. Pause Compose recomposition when the display sleeps.
3. **Banking-Safe First**: All core features should work cleanly in **Banking-Safe Mode** (`TYPE_APPLICATION_OVERLAY`, zero `AccessibilityService`), with optional graceful enhancement when Accessibility is enabled.
4. **9-Zone Semantic Color Compliance**: Route all non-Media UI colors through `LocalIslandZoneColors` (`Z1..Z9`) so all 6 Color Packs (Dark & Light) remain WCAG AA accessible. Keep Media Panel dynamically colored from album artwork.
5. **Trilingual Parity (`EN | VI | DE`)**: Any user-facing string added to `IslandStrings` must be implemented in `EnUsStrings`, `ViStrings`, and `DeStrings`.

## Local Development Workflow
```bash
# 1. Run JVM unit tests
./gradlew testDebugUnitTest

# 2. Check Android Lint
./gradlew lintDebug

# 3. Build Release APK (falls back to debug signing when signing.properties is absent)
./gradlew assembleRelease
```

## Pull Request Checklist
- [ ] `./gradlew testDebugUnitTest` passes with 0 failures.
- [ ] `./gradlew assembleRelease` builds with 0 Kotlin warnings and 0 `lintVitalRelease` errors.
- [ ] No secrets, keystores, personal device serials, or hardcoded local paths are included.
- [ ] New pure logic includes corresponding JUnit tests under `app/src/test/`.
