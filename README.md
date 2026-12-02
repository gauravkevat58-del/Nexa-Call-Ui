# NEXA Call UI

A native Android Default Dialer (`RoleManager.ROLE_DIALER`) with a lightweight **Liquid Glass** interface and non-intrusive **Gaming Mode** call handling, engineered specifically for **Xiaomi Redmi 12C** running **Android 14 / Xiaomi HyperOS 1 (`1.0.13.0.UCVINXM`)** on 4 GB RAM (ARM64).

## Key Features

- **Real Android Telecom Dialer**
  - Requests the official `RoleManager.ROLE_DIALER` role (with `ACTION_CHANGE_DEFAULT_DIALER` fallback for Android 8–9).
  - Implements `NexaInCallService` (`android.telecom.InCallService`) with `IN_CALL_SERVICE_UI` and `IN_CALL_SERVICE_RINGING`.
  - Places real calls via `TelecomManager.placeCall`, queries real device `ContactsContract` and `CallLog.Calls`, and supports DTMF tones, Mute, Speakerphone, Bluetooth/Wired audio routing, and Hold/Resume.
- **Uninterrupted Gaming Mode (BGMI, Free Fire, & Full-Screen Apps)**
  - When an incoming call arrives while the phone is unlocked:
    1. Displays a compact Liquid Glass floating incoming card (if `Display over other apps` is granted) and/or an Android `CallStyle` heads-up notification.
    2. **Never auto-launches** a full-screen `Activity` over the active game.
    3. Tapping **Accept** answers the call directly via `Call.answer(...)` in the background while keeping BGMI / Free Fire in the foreground.
    4. Transitions to a compact silent Ongoing `CallStyle` notification (`Return to Call`, `Mute`, `End Call`) plus an optional draggable **Floating Return-to-Call Glass Pill**.
    5. Tapping **Return to Call** opens `InCallActivity` on demand, with a **Minimize** button to drop right back to your game.
- **Lightweight Liquid Glass UI**
  - Uses layered translucent vertical gradients, crisp specular rim borders, and hardware-friendly canvas glows instead of heavy real-time GPU blurs, keeping frame times smooth on 4 GB RAM devices.
- **Zero Root / Zero Accessibility Dependency**
  - Does not use `AccessibilityService`, root, or bootloader unlocking. Core calling works natively through Android Telecom APIs.

## HyperOS 1 & Redmi 12C Behavior & Known Limitations

Xiaomi HyperOS 1 (`1.0.13.0.UCVINXM`) enforces strict background and floating-window rules:
1. **Floating Overlays over Games:** HyperOS Game Turbo or Android 14 may restrict `TYPE_APPLICATION_OVERLAY` windows over protected full-screen games unless the user enables **Display over other apps**, **Display pop-up windows while running in the background**, and allows floating notifications in **Game Turbo**.
2. **Reliable Fallback:** NEXA Call UI never attempts to silently bypass HyperOS restrictions. If the floating overlay is blocked or not granted, NEXA automatically falls back to high-priority `NotificationCompat.CallStyle` heads-up and ongoing notifications, where **Answer**, **Decline**, **Mute**, and **End Call** execute via `BroadcastReceiver` without pulling you out of the game.
3. **Recommended One-Time Setup (in-app guide included):**
   - Set NEXA Call UI as the **Default Phone app**.
   - Set **Battery saver → No restrictions** in App Info.
   - Enable **Autostart** and **Display pop-up windows while running in the background** in App Info → Other permissions.
   - Allow **Notifications** (`POST_NOTIFICATIONS`).

## Project Structure

- `app/src/main/java/com/nexa/callui/telecom/` — `NexaInCallService`, `CallController`, `CallCoordinator`, `CallForegroundService`, `CallNotificationHelper`, `CallOverlayManager`, `CallActionReceiver`.
- `app/src/main/java/com/nexa/callui/data/` — `SettingsRepository` (DataStore), `ContactsAndCallLogRepository` (real `ContactsContract` & `CallLog`).
- `app/src/main/java/com/nexa/callui/ui/theme/` & `ui/components/` — Liquid Glass color tokens, typography (`Plus Jakarta Sans` & `JetBrains Mono`), and glass primitives.
- `app/src/main/java/com/nexa/callui/ui/call/` — `CompactIncomingGlassOverlay`, `FloatingReturnToCallPill`, and `InCallActivity`.
- `app/src/main/java/com/nexa/callui/ui/dialer/` — `DialPadScreen`, `RecentsScreen`, `ContactsScreen`, `GamingSetupScreen`, and `DialerViewModel`.
- `.github/workflows/android-release.yml` — Automated unit/Robolectric testing and signed release APK builds.

## Building a Signed Release APK with GitHub Actions

Add these repository secrets in **GitHub → Settings → Secrets and variables → Actions** (using key alias `upload` to match `app/build.gradle.kts`):

- `KEYSTORE_BASE64`: Base64-encoded `.jks` keystore (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password for alias `upload`

Push to `main` or trigger **Actions → Android Release APK Build** to download both the debug APK and signed release APK artifacts.
