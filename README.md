# PUBG GFX + iPad View Tool

Android companion utility built with Kotlin and Jetpack Compose.

## Features
- FPS preference selector: 40 / 60 / 90 / 120 (does not unlock unsupported rates)
- Shizuku-backed Android display size and density inspection
- Saves the original display size/density before applying a preset
- Experimental 4:3 logical display preset and restore controls
- No root requirement; Shizuku service and user-granted permission are required
- GitHub Actions builds a debug APK

## iPad-view limitations
The experimental preset changes Android's logical display configuration system-wide. It does not change PUBG's camera FOV or modify PUBG files. Android, device firmware, or PUBG may letterbox, crop, rearrange UI, or reject the requested aspect ratio. Full-screen output with no black bars is not guaranteed. Use Restore to return to the previously saved display configuration.

The app does not access game memory, inject code, bypass anti-cheat, patch game files, or request PUBG credentials. No ban-safety guarantee is made.

## Shizuku setup
1. Install and start the Shizuku app/service using its official setup instructions.
2. Open this app and tap **Connect Shizuku**.
3. Grant the requested permission in Shizuku.
4. Tap **Read & Back Up Original Settings** before applying any preset.
5. If the layout is unsuitable, tap **Restore Original Display**.

If the app cannot be opened or the display is unusable, connect through ADB and run:
`adb shell wm size reset`
and
`adb shell wm density reset`

## Device note
A 60Hz physical display cannot show 90Hz or 120Hz output. Actual PUBG frame rate depends on hardware, firmware, and game-supported options.

Unofficial companion utility; not affiliated with PUBG MOBILE.
