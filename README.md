<div align="center">

<img src="app/uniplayer_logo.png" width="140" alt="UniPlayer Logo" />

# UniPlayer

### All-Phone Universal Monochrome Glass MPV Player

![ABIs](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86%20%7C%20x86__64-000000?style=for-the-badge)
![Engine](https://img.shields.io/badge/Engine-libmpv%20%2B%20FFmpeg%20%2B%20GLSL-171717?style=for-the-badge)
![Theme](https://img.shields.io/badge/Theme-Monochrome%20Glass-FFFFFF?style=for-the-badge&logoColor=000000)

</div>

---

## Overview

**UniPlayer** is a universal Android video player built on **libmpv**, **FFmpeg**, **libass**, **GLSL Shaders**, and a **C/C++ JNI Native Core**. Designed for every Android phone architecture (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), it pairs real-time video quality enhancers and external app integration with a pure black-and-white frosted glass UI.

> **Flat `app/` Layout:** All Kotlin, Java, C/C++, GLSL, Lua, Python, XML, icon, and audio files live inside a single `app/` directory and are automatically staged by GitHub Actions during build.

## Monochrome Glass Color Palette

| Swatch | Name | Hex Code | Usage |
| :--- | :--- | :--- | :--- |
| ![Obsidian Black](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-000000?style=for-the-badge) | **Obsidian Black** | `#000000` | Fullscreen AMOLED playback canvas |
| ![Glass Dark](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-0A0A0A?style=for-the-badge) | **Glass Dark** | `#0A0A0A` | Translucent frosted overlay panels |
| ![Frosted Card](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-171717?style=for-the-badge) | **Frosted Card** | `#171717` | Settings cards, drawers & dialogs |
| ![Slate Muted](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-9E9EA8?style=for-the-badge) | **Slate Muted** | `#9E9EA8` | Metadata, durations & secondary labels |
| ![Silver Mist](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-D4D4D8?style=for-the-badge) | **Silver Mist** | `#D4D4D8` | Secondary icons & frosted borders |
| ![Pure White](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-FFFFFF?style=for-the-badge) | **Pure White** | `#FFFFFF` | Primary controls, seekbar & active focus |

## Key Features

- **Universal Compatibility:** Generates a Universal APK plus split APKs for all 4 Android ABIs with C/C++ native RAM/ABI auto-tuning.
- **Intro Motion & Sound:** Animated frosted-glass logo splash with bundled `intro_sound.wav` on launch.
- **GPU Quality Enhancer:** Real-time GLSL shaders (`CAS Detail Sharpen`, `Local Clarity Boost`, `Fast Bilateral Denoise`), `Deband`, GPU upscalers (`bilinear`, `spline36`, `ewa_lanczos`), `Smooth Motion Interpolation`, and `Night Mode Audio`.
- **Use Other Apps:** Send any local video or stream to VLC, MX Player, or Next Player, share directly, or open videos sent from other apps.
- **Polyglot Stack:** Kotlin, Java, C, C++ (JNI), GLSL, Lua, Python, XML, YAML, and Bash.

## Build via GitHub Actions

1. Push the repository to `main` (or trigger **Build UniPlayer Universal APK** from the **Actions** tab).
2. Download the **`UniPlayer-Universal-APKs`** artifact and install the Universal or architecture-specific APK on Android 8.0+.

## Credits

- **Creator & Developer:** Vishwa J
- **Media & Rendering Core:** [mpv](https://mpv.io/) / `libmpv` (`io.github.midasvo:libmpv`), [FFmpeg](https://ffmpeg.org/), and [libass](https://github.com/libass/libass)
- **UI & Platform:** Android Jetpack Compose & Material 3
- **Intro Audio:** Astral Sweep SFX via [Mixkit](https://mixkit.co/)
