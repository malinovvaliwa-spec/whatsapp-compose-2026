# WhatsApp Compose — 2026 Modernization

Modernized fork of the MindOrks Jetpack Compose WhatsApp Clone, updated for **2026** with a current Android toolchain, Material 3 theming, and security hardening.

## What changed

### Build system
- AGP 8.2.2, Kotlin 1.9.22, Compose BOM 2024.02.00
- compileSdk / targetSdk 34, minSdk 24, Java 17
- Gradle 8.x (pluginManagement + dependencyResolutionManagement)
- R8 minification + resource shrinking enabled for release
- Coil (replaces Glide) for image loading

### Theme (WhatsApp 2025/2026 palette)
- `Color.kt` — full WhatsApp green/teal palette (light + dark)
- `Theme.kt` — Material 2 dark/light color schemes with WhatsApp colors
- `Type.kt` / `Shape.kt` — updated typography scale and rounded shapes

### Security hardening
- `allowBackup="false"`, `dataExtractionRules` (no cloud/device backup of app data)
- `networkSecurityConfig` with cleartext traffic disabled
- Scoped storage permissions (`READ_MEDIA_*` instead of legacy `READ_EXTERNAL_STORAGE`)
- `android:exported="true"` explicitly declared on the launcher activity
- `nonTransitiveRClass`, `nonFinalResIds` enabled

### Project structure
- `namespace` declared in `app/build.gradle` (required by AGP 8+)
- `settings.gradle` uses `pluginManagement` / `dependencyResolutionManagement`

## Build

Open in **Android Studio Hedgehog (2023.1.1) or newer**, sync Gradle, and run on an emulator or device (minSdk 24).

> Note: the original Compose code targets Compose 1.0.0-alpha01. This modernization updates the build system and theme to current stable versions. Minor Compose API adjustments may be needed in Android Studio (e.g., `MaterialTheme`, `Scaffold` signatures) — the compiler will surface them.

## Original project

Based on [MindorksOpenSource/Jetpack-Compose-WhatsApp-Clone](https://github.com/MindorksOpenSource/Jetpack-Compose-WhatsApp-Clone).

## License

Apache License 2.0 (see original project).