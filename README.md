<div align="center">

<img src="docs/uniplayer_hero_banner.png" width="100%" alt="UniPlayer Universal Banner" />

<br /><br />

<img src="app/uniplayer_logo.png" width="128" alt="UniPlayer App Icon" />

# UniPlayer v6.0 Pro

### Lag-Free 4K HEVC Monochrome Glass MPV Player — All-Phone Universal

![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--37)-000000?style=for-the-badge&logo=android&logoColor=FFFFFF)
![ABIs](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86%20%7C%20x86__64-171717?style=for-the-badge)
![Core](https://img.shields.io/badge/Core-libmpv%20%2B%20FFmpeg%20%2B%20libass%20%2B%20GLSL-0A0A0A?style=for-the-badge)
![UI](https://img.shields.io/badge/Theme-Monochrome%20Glass-FFFFFF?style=for-the-badge)
![License](https://img.shields.io/badge/License-GPL--3.0--or--later-262626?style=for-the-badge)

</div>

---

## Overview

**UniPlayer v6.0 Pro** is a universal Android media player built on **libmpv**, **FFmpeg**, **libass**, **libplacebo**, **GLSL Shaders**, and a **C/C++ JNI Native Core**. Tuned for zero-lag **4K 10-bit HEVC HDR** playback on **Redmi Note 13 5G (Dimensity 6080 / Mali-G57)** and compatible with every Android CPU architecture (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), it combines a pure black-and-white frosted glass UI with a floating **9-tab Settings Window**, complete **SDH subtitle support**, GPU quality enhancers, clipping-safe Audio EQ, and external app integration.

> **Flat Single-Folder `app/` Layout:** All Kotlin, Java, C/C++, GLSL, Lua, Python, XML, icon, and WAV audio files live directly inside `app/` with zero nested subfolders and are staged automatically by GitHub Actions during build.

---

## Visual Showcase

### 1. 4K Player, Live Telemetry, Crisp SDH Subtitles & GPU Quality Enhancer
<p align="center">
  <img src="docs/uniplayer_player_enhancer_preview.png" width="100%" alt="UniPlayer 4K Player and GPU Quality Enhancer Preview" />
</p>

### 2. Floating 9-Tab Settings Window (Accessible Live Over Video)
<p align="center">
  <img src="docs/uniplayer_settings_window_preview.png" width="100%" alt="UniPlayer Floating Tabbed Settings Window Preview" />
</p>

### 3. Polyglot Architecture & Universal 4-ABI Build Pipeline
<p align="center">
  <img src="docs/uniplayer_architecture_pipeline.png" width="100%" alt="UniPlayer Polyglot Architecture and CI Pipeline" />
</p>

---

## Monochrome Glass Color Palette

### UI Theme Tokens (`GlassNeonTheme.kt`)

| Color Box | Token Name | Hex Code | Compose ARGB | Interface Usage |
| :--- | :--- | :--- | :--- | :--- |
| ![Obsidian Black](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-000000?style=for-the-badge) | **Obsidian Black** | `#000000` | `0xFF000000` | Fullscreen AMOLED video canvas & adaptive icon backdrop |
| ![Glass Dark](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-0A0A0A?style=for-the-badge) | **Glass Dark** | `#0A0A0A` | `0xCC0A0A0A` | Translucent frosted player HUDs & scrim overlays |
| ![Deep Glass](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-141414?style=for-the-badge) | **Deep Pill** | `#141414` | `0xB8141414` | Inactive tab pills, chip containers & badges |
| ![Frosted Card](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-171717?style=for-the-badge) | **Frosted Card** | `#171717` | `0xD9171717` | Settings window, dialogs, library cards & engine drawer |
| ![Slate Muted](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-9E9EA8?style=for-the-badge) | **Slate Muted** | `#9E9EA8` | `0xFF9E9EA8` | Subtitles metadata, timestamps & helper descriptions |
| ![Silver Mist](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-D4D4D8?style=for-the-badge) | **Silver Mist** | `#D4D4D8` | `0xFFD4D4D8` | Secondary icons, frosted borders & inactive highlights |
| ![Pure White](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-FFFFFF?style=for-the-badge) | **Pure White** | `#FFFFFF` | `0xFFFFFFFF` | Primary icons, active tabs, seekbar & high-contrast buttons |

### Built-In Subtitle Color Swatches (`PlayerPreferences.kt`)

| Swatch | Name | Hex | Swatch | Name | Hex |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ![White](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-FFFFFF?style=for-the-badge) | **White** | `#FFFFFFFF` | ![Cyan](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-00F5FF?style=for-the-badge) | **Cyan** | `#FF00F5FF` |
| ![Silver](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-D4D4D8?style=for-the-badge) | **Silver** | `#FFD4D4D8` | ![Green](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-00E676?style=for-the-badge) | **Green** | `#FF00E676` |
| ![Yellow](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-FFEB3B?style=for-the-badge) | **Yellow** | `#FFFFEB3B` | ![Orange](https://img.shields.io/badge/%20%20%20%20%20%20%20%20-FF9800?style=for-the-badge) | **Orange** | `#FFFF9800` |

---

## Core Features

- **Lag-Free 4K HEVC Engine:** Zero-copy `vo=gpu` + `hwdec=mediacodec` (`h264,hevc,vp8,vp9,av1`), `bt.2446a` HDR tone-mapping, `hdr-compute-peak=no`, and diff-guarded engine updates that never reset `MediaCodec` or `AudioTrack` mid-playback.
- **Static-Free Audio & EQ:** Smooth `250ms` `AudioTrack` buffer (`audio-buffer=0.25`), stereo downmix (`5.1 → 2.0`), up to `200%` volume boost, and clipping-safe Audio EQ presets (`Flat`, `Bass Boost`, `Vocal Clarity`, `Cinema`, `Treble Boost`, `Night Mode`) protected with `-3dB` headroom and `alimiter`.
- **Full SDH Subtitle Engine:** Automatically detects `hearing-impaired`, `SDH`, `CC`, `HI`, `Deaf`, and `.sdh.`/`.hi.`/`.cc.` sidecars, supports both text (`SRT/ASS/VTT`) and bitmap (`PGS/DVD`) SDH tracks, includes one-tap **Pick SDH**, and offers live **Show Full SDH / Filter Cues / Filter Harder** (`sub-filter-sdh`).
- **On-Demand GPU Quality Enhancers:** Custom GLSL shaders (`CAS Detail Sharpen`, `Local Clarity Boost`, `Fast Bilateral Denoise`), `Deband`, GPU upscalers (`bilinear`, `spline36`, `ewa_lanczos`), `Smooth Motion Interpolation`, and `Color Presets` (`Cinema Warm`, `Vivid`, `Night Dim`, `Noir B&W`).
- **Floating Tabbed Settings Window:** 9 scrollable tabs (`Library`, `4K Decoder`, `Enhancer`, `Audio & EQ`, `Subtitles & SDH`, `Gestures`, `Universal`, `mpv.conf`, `About`) usable live over video playback.
- **Pro Playback Utilities:** Animated frosted-glass logo intro with `intro_sound.wav`, Long-Press **2.0x Speed Boost**, Sleep Timer countdown, Frame-by-Frame stepping (`-1f` / `+1f`), PNG Screenshot capture, A-B Loop, Loop Single Video, Auto-Play Next, Background Audio Play, Recent Network Stream History, and **Open in Other App / Share** integration.

---

## Provider Libraries, Engines & Dependencies (In Detail)

### 1. Core Media, Video & Subtitle Engines

| Library / Provider | Coordinate / Version | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **libmpv-android (midasvo)** | `io.github.midasvo:libmpv:1.5.1` | GPL-3.0-or-later *(wrapper MIT)* | Prebuilt universal AAR bundling `libmpv.so`, FFmpeg, libass, libplacebo & `MPVLib` Kotlin wrapper for all 4 Android ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) | [Docs](https://midasvo.nl/libmpv-android/) · [Maven Central](https://mvnrepository.com/artifact/io.github.midasvo/libmpv) |
| **mpv** | Upstream inside `libmpv` AAR | GPL-2.0+ / LGPL-2.1+ | Core media player engine powering hardware decoding, OpenGL ES GPU output, custom GLSL hooks, Lua scripting, A-B looping, chapters, and SDH filtering | [Website](https://mpv.io/) · [GitHub](https://github.com/mpv-player/mpv) · [Manual](https://mpv.io/manual/stable/) |
| **FFmpeg** | Upstream inside `libmpv` AAR | LGPL-2.1+ / GPL-2.0+ | Container demuxing (MKV, MP4, HLS, RTSP), video/audio codec decoding (HEVC 8/10/12-bit, H.264, VP9, AV1, E-AC-3, DTS), and `lavfi` audio EQ / dynamic normalizer filters | [Website](https://ffmpeg.org/) · [GitHub](https://github.com/FFmpeg/FFmpeg) |
| **libass** | Upstream inside `libmpv` AAR | ISC | High-precision ASS/SSA/SRT/VTT text subtitle renderer supporting bundled Bold/Regular Tamil & Latin TTF fonts, letter spacing, crisp borders, and style overrides | [GitHub](https://github.com/libass/libass) |
| **libplacebo** | Upstream inside `libmpv` AAR | LGPL-2.1-or-later | GPU shader pipeline for HDR tone-mapping (`bt.2446a`, `hable`, `mobius`), dithering, debanding, and custom GLSL post-processing hooks | [VideoLAN GitLab](https://code.videolan.org/videolan/libplacebo) · [GitHub Mirror](https://github.com/haasn/libplacebo) |
| **Lua** | Embedded in `libmpv` | MIT | Executes `uni_auto_enhance.lua` on `file-loaded` events for lightweight 4K playback protection | [Website](https://www.lua.org/) |

### 2. Android UI, Jetpack & Concurrency Libraries

| Library / Provider | Coordinate / Version | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Jetpack Compose BOM** | `androidx.compose:compose-bom:2024.10.01` | Apache-2.0 | Synchronises compatible Compose UI, Animation, and Material 3 artifact versions | [Android Docs](https://developer.android.com/compose) · [BOM Mapping](https://developer.android.com/develop/ui/compose/bom) |
| **Compose UI & Animation** | `androidx.compose.ui:ui`, `androidx.compose.animation:animation` | Apache-2.0 | Declarative monochrome glass layout, touch gesture detectors, spring/tween animations for `IntroMotionScreen` | [Android Docs](https://developer.android.com/jetpack/androidx/releases/compose-ui) |
| **Material 3 & Extended Icons** | `androidx.compose.material3:material3`, `material-icons-extended` | Apache-2.0 | Switches, sliders, dialogs, floating action button, and monochrome vector icons across all 9 settings tabs | [Material 3 Docs](https://developer.android.com/jetpack/androidx/releases/compose-material3) |
| **AndroidX Activity Compose** | `androidx.activity:activity-compose:1.9.3` | Apache-2.0 | `setContent`, `BackHandler`, Picture-in-Picture integration, and `OpenDocument` / permission launchers | [Android Docs](https://developer.android.com/jetpack/androidx/releases/activity) |
| **Kotlinx Coroutines Android** | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` | Apache-2.0 | Background `Dispatchers.IO` MediaStore scanning, thumbnail decoding, sidecar subtitle lookup, sleep countdown, and 2x hold timer | [GitHub](https://github.com/Kotlin/kotlinx.coroutines) |

### 3. Native C/C++ Toolchain, Build System & CI/CD

| Tool / Provider | Version Used | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Android NDK** | `27.2.12479018` | Apache-2.0 | Compiles `uni_color_math.c` & `uni_native_core.cpp` into `libuniplayer_native.so` for all 4 ABIs with `-O3 -ffast-math` | [Android NDK Docs](https://developer.android.com/ndk) |
| **CMake** | `3.22.1` | BSD-3-Clause | Native build script (`CMakeLists.txt`) linking JNI C/C++17 sources and Android `log` library | [Website](https://cmake.org/) |
| **Kotlin & Compose Compiler Plugin** | `2.2.10` | Apache-2.0 | Compiles Kotlin sources and Jetpack Compose `@Composable` UI tree | [KotlinLang](https://kotlinlang.org/) · [GitHub](https://github.com/JetBrains/kotlin) |
| **Android Gradle Plugin & Gradle** | AGP `9.1.1` / Gradle `9.3.1` | Apache-2.0 | Multi-ABI APK splitting (`isUniversalApk = true`), resource packaging, and automated cloud builds | [Gradle](https://gradle.org/) · [AGP Release Notes](https://developer.android.com/build/releases/gradle-plugin) |
| **Eclipse Temurin JDK** | `JDK 21` | GPL-2.0 + Classpath Exception | Java 21 runtime in GitHub Actions CI | [Adoptium](https://adoptium.net/) |
| **GitHub Actions** | `ubuntu-latest` (`actions/checkout@v4`, `setup-java@v4`, `setup-gradle@v4`, `upload-artifact@v4`) | MIT | Stages flat `app/` layout, runs `uni_config_validator.py`, bundles fonts, and uploads all 5 APKs | [GitHub Actions Docs](https://docs.github.com/en/actions) |

### 4. Bundled Subtitle Fonts & Media Assets

| Asset Provider | Bundled Files | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Google Noto Fonts** | `NotoSans-Regular/Bold.ttf`, `NotoSansTamil-Regular/Bold.ttf`, `subfont.ttf` | SIL OFL 1.1 | Crisp bold English & Tamil subtitle rendering without tofu/missing vowel marks | [Noto Project](https://fonts.google.com/noto) · [GitHub](https://github.com/notofonts) |
| **Google Roboto** | `Roboto-Regular.ttf`, `Roboto-Bold.ttf` | Apache-2.0 | Clean modern Android sans-serif subtitle option | [Google Fonts](https://fonts.google.com/specimen/Roboto) |
| **DejaVu Fonts** | `DejaVuSans.ttf`, `DejaVuSans-Bold.ttf` | Bitstream Vera / Public Domain | Wide Unicode symbol & SDH musical-note (`♪`) glyph coverage | [GitHub](https://github.com/dejavu-fonts/dejavu-fonts) |
| **Liberation Fonts** | `LiberationSerif-Regular/Bold.ttf`, `LiberationMono-Regular/Bold.ttf` | SIL OFL 1.1 | Serif & monospace subtitle options for cinema & technical captions | [GitHub](https://github.com/liberationfonts/liberation-fonts) |
| **Mixkit** | `intro_sound.wav` *(Magic Astral Sweep Effect)* | Mixkit Sound Effects Free License | Launch splash audio played via `IntroAudioController.java` | [Mixkit](https://mixkit.co/free-sound-effects/) |

---

## Build via GitHub Actions

1. Push the repository (including `.github/workflows/build-apk.yml` and the flat `app/` folder) to `main`.
2. Open the **Actions** tab and run **Build UniPlayer Universal APK**.
3. Download **`UniPlayer-Universal-APKs`** from the workflow **Artifacts**:
   - **`app-arm64-v8a-debug.apk`** — Recommended for Redmi Note 13 5G and modern 64-bit phones (smallest size).
   - **`app-universal-debug.apk`** — Single universal APK compatible with all Android 8.0+ phones (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).

---

## Credits & Licensing

- **Creator & Developer:** **Vishwa J**
- **Upstream Open-Source Projects:** [midasvo/libmpv-android](https://midasvo.nl/libmpv-android/), [mpv](https://mpv.io/), [FFmpeg](https://ffmpeg.org/), [libass](https://github.com/libass/libass), [libplacebo](https://code.videolan.org/videolan/libplacebo), [Android Jetpack Compose](https://developer.android.com/compose), and [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines).
- **License Notice:** Because the bundled `io.github.midasvo:libmpv` AAR statically/dynamically links GPL components from `mpv` and `FFmpeg`, distributed UniPlayer APK binaries are subject to **GPL-3.0-or-later**, and full source code is provided in this repository.
