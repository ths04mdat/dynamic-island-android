# Security & Privacy Policy

## Privacy Guarantees
- **100% On-Device Processing**: Notifications, media metadata, calendar events, study pins, and usage events stay strictly on your device. There is **no telemetry, no analytics SDK, no advertising SDK, and no backend server**.
- **Minimal Optional Network Calls**:
  - `lrclib.net`: Queried **only** on demand while Live Lyrics is actively open in the Expanded Media Panel (cached locally on disk).
  - `api.open-meteo.com` / `geocoding-api.open-meteo.com`: Queried **only** on demand when Weather is enabled and passive Weather notification data is unavailable (45-minute cache).
- **Accessibility Privacy (`canRetrieveWindowContent="false"`)**: Even in optional Full Lockscreen Mode, the Accessibility Service declares `canRetrieveWindowContent="false"` and never reads text fields, passwords, or window hierarchies.

## 3-Layer Safe Restore (Optional ADB Tweaks)
If you optionally grant `WRITE_SECURE_SETTINGS` via ADB to suppress native heads-up banners:
1. **Automatic Restore**: Disabling the master switch or uninstalling via Safe Uninstall restores the snapshotted original `heads_up_notifications_enabled` value automatically.
2. **In-App Restore Button**: *System → Restore Original Settings* / *Safe Uninstall*.
3. **Emergency ADB Script**: Run `./scripts/restore_oppo_defaults.ps1` or `adb shell settings put global heads_up_notifications_enabled 1`.

## Reporting a Security Issue
If you discover a security or privacy vulnerability, please open a private security advisory on GitHub or contact the maintainer (`ths04mdat`) directly before disclosing publicly.
