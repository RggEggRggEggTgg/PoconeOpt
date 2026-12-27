# POCO Performance Engine

A no-root gaming companion designed for the POCO F1 and Android 8.1.

## Honest capability note

Stock Android 8.1 does not expose another app's real-time game FPS to an ordinary third-party app. The floating overlay therefore shows `FPS --` and the device display refresh rate; it does not invent a game-FPS number. Accurate cross-app FPS requires privileged access (such as root or suitable ADB-granted access), which this project does not require or attempt to bypass.

The app provides a futuristic gaming dashboard, installed-app launcher, a movable floating overlay, brightness controls (with the user's permission), and a gaming-session mode with optional Do Not Disturb access. It does not overclock the CPU/GPU, kill protected processes, or disable thermal protections.

## Build

Pushes to `main` trigger GitHub Actions. Download the `PoconeOpt-debug-apk` artifact from the workflow run.

Minimum Android version: 8.0 (API 26). Target SDK: 28 for legacy-device compatibility.
