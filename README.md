# Privacy Shield — HONOR 400 Lite

Kotlin + Jetpack Compose Android application source, prepared for Android 15/API 35 and intended for compatibility testing on HONOR 400 Lite / MagicOS 10. The actual Android version and MagicOS build on the phone must be checked in Settings > About phone; this source does not claim device validation.

## Implemented in source
- One-tap start/stop of a black, non-touchable application overlay.
- Dimming intensity slider (5–65%) and four presets.
- DataStore persistence for intensity, preset, and selected app package names.
- Foreground notification with a STOP action.
- Quick Settings Tile declaration and toggle.
- Optional foreground-app polling via Usage Access, only when access is granted.
- Overlay permission and battery settings shortcuts.

## Limitations
- Software dimming only; cannot narrow physical viewing angles like Samsung's hardware Privacy Display.
- No supported general-purpose blur of other apps' live content.
- Floating activation bubble is not implemented.
- Automatic app detection is best-effort and can be delayed or stopped by MagicOS background management.
- Package names for Gallery and regional apps can vary.
- Some protected/banking/DRM screens may suppress overlays.
- No real HONOR device test has been performed.

## Build APK in GitHub Actions (cloud build)
This project includes `.github/workflows/android-apk.yml`. To build without installing Android Studio locally:
1. Create a GitHub repository and upload the contents of this folder to its `main` branch.
2. Open the repository's **Actions** tab and run **Build Privacy Shield APK** (or let the workflow run on push).
3. Open the completed workflow run, download the `PrivacyShield-debug-apk` artifact, and extract `app-debug.apk`.

The build workflow installs JDK 17, Gradle 8.11.1, Android SDK Platform 35 and Build Tools 35.0.0 in GitHub's hosted runner. This is a build path, not proof of runtime compatibility.

## Install and HONOR setup
1. Install the APK and allow installation from the browser/file manager when Android asks.
2. Open Privacy Shield and grant **Display over other apps**.
3. Tap **TURN PRIVACY ON**. The persistent notification's **STOP** action is the emergency off switch.
4. Add the Privacy Shield tile from Quick Settings edit mode if it appears.
5. For automatic app activation, grant **Usage access** to Privacy Shield, select apps, then enable protection.
6. If MagicOS stops it, open Settings > Battery > App launch / App battery management (labels vary), allow manual management, and enable background activity/auto-launch if offered.

## Safety
The overlay is non-focusable and non-touchable, and intensity is capped at 65%. If permission is revoked, overlay creation fails and the service stops. Do not rely on this app to protect highly sensitive information from a determined observer; it is only a visual dimming aid.
