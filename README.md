# PUBG GFX + iPad View Tool

Android companion utility built with Kotlin and Jetpack Compose.

## Features
- FPS target profile selector: 40 / 60 / 90 / 120 (preference only)
- Basic Android device information
- iPad-view / wide-display capability explainer
- No root, no special permissions, and no PUBG account credentials
- GitHub Actions workflow builds a debug APK on push to main or manual dispatch

## Safety and limitations
Selecting 120 FPS does not unlock or force 120 FPS in PUBG MOBILE. Actual frame rate depends on device hardware, firmware, and PUBG's supported settings. This app does not modify PUBG files, access game memory, inject code, bypass anti-cheat, or change Android display settings.

Unofficial companion utility; not affiliated with PUBG MOBILE.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK configured, or use the **Android APK** GitHub Actions workflow. The APK is uploaded as a workflow artifact.
