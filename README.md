<div align="center">

<img src="docs/Code_Generated_Image.png" width="100%" alt="UniPlayer Universal Banner" />

<br /><br />

<img src="app/uniplayer_logo.png" width="132" alt="UniPlayer App Icon" />

# UniPlayer v6.0 Pro

### Lag-Free 4K HEVC Monochrome Glass MPV Player — All-Phone Universal

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--37)-000000?style=for-the-badge&logo=android&logoColor=FFFFFF)](https://developer.android.com/)
[![ABIs](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86%20%7C%20x86__64-171717?style=for-the-badge)](https://github.com/vishwa8056289878-ops/UniPlayer/actions)
[![Core](https://img.shields.io/badge/Engine-libmpv%20%2B%20FFmpeg%20%2B%20libass%20%2B%20GLSL-0A0A0A?style=for-the-badge)](https://mpv.io/)
[![Theme](https://img.shields.io/badge/Theme-Monochrome%20Glass-FFFFFF?style=for-the-badge)](https://github.com/vishwa8056289878-ops/UniPlayer)
[![License](https://img.shields.io/badge/License-GPL--3.0--or--later-262626?style=for-the-badge)](LICENSE)

</div>

---

## Table of Contents

1. [Overview](#overview)
2. [Visual Showcase](#visual-showcase)
3. [Monochrome Glass Design System & Colour Palette](#monochrome-glass-design-system--colour-palette)
4. [4K HEVC Engine, Audio & Quality Enhancers](#4k-hevc-engine-audio--quality-enhancers)
5. [Full SDH & Forced Subtitle System](#full-sdh--forced-subtitle-system)
6. [Floating 9-Tab Settings Window & Pro Features](#floating-9-tab-settings-window--pro-features)
7. [Touch Gestures & Player Controls](#touch-gestures--player-controls)
8. [Polyglot Architecture & Flat `app/` Layout](#polyglot-architecture--flat-app-layout)
9. [Provider Libraries, Engines & Dependencies](#provider-libraries-engines--dependencies)
10. [Build & Installation via GitHub Actions](#build--installation-via-github-actions)
11. [Credits & Licensing](#credits--licensing)

---

## Overview

**UniPlayer v6.0 Pro** is a universal, zero-lag Android video player powered by **libmpv**, **FFmpeg**, **libass**, **libplacebo**, **GLSL Shaders**, and a **C/C++ JNI Native Core**. Specifically tuned for smooth **4K 10-bit HEVC HDR** playback on **Redmi Note 13 5G (Dimensity 6080 / Mali-G57)** while maintaining full universal compatibility across all Android CPU architectures (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), it pairs a distraction-free **Obsidian Black & Frosted White Glass** interface with a floating **9-Tab Settings Window**, complete **SDH subtitle support**, clipping-safe Audio EQ, on-demand GPU quality enhancers, and two-way external app integration.

> **Flat Single-Folder `app/` Layout:** All Kotlin, Java, C/C++, GLSL, Lua, Python, XML, adaptive icons, and `intro_sound.wav` live directly inside `app/` with zero nested subfolders. GitHub Actions automatically stages them into `app/src/main/...` and validates every asset before compiling Universal and per-ABI APKs.

---

## Visual Showcase

### 1. 4K Monochrome Glass Player & On-Demand GPU Quality Enhancer
<p align="center">
  <img src="docs/Code_Generated_Image%20(1).png" width="100%" alt="UniPlayer 4K Player and GPU Quality Enhancer" />
</p>

### 2. Floating 9-Tab Settings Window (Live Over Playback)
<p align="center">
  <img src="docs/Code_Generated_Image%20(2).png" width="100%" alt="UniPlayer Floating 9-Tab Settings Window" />
</p>

### 3. Polyglot Architecture & Universal 4-ABI Build Pipeline
<p align="center">
  <img src="docs/Code_Generated_Image%20(3).png" width="100%" alt="UniPlayer Architecture and Build Pipeline" />
</p>

---

## Monochrome Glass Design System & Colour Palette

UniPlayer replaces bright neon accents with a pure **AMOLED-first monochrome frosted-glass system** (`GlassNeonTheme.kt`), eliminating colour bleed over HDR cinema frames while maintaining crisp contrast in dark viewing environments.

### UI Surface & Accent Tokens

| Colour Box | Token Name | Hex Code | Compose ARGB | Role & Surface Usage |
| :--- | :--- | :--- | :--- | :--- |
| ![Obsidian Black](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-000000?style=for-the-badge) | **Obsidian Black** | `#000000` | `0xFF000000` | Fullscreen AMOLED video canvas & adaptive icon background |
| ![Glass Dark](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-0A0A0A?style=for-the-badge) | **Glass Dark** | `#0A0A0A` | `0xCC0A0A0A` | Translucent frosted player HUD bars & modal scrims (80% alpha) |
| ![Deep Pill](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-141414?style=for-the-badge) | **Deep Pill** | `#141414` | `0xB8141414` | Inactive tab chips, preset pills & metadata badges (72% alpha) |
| ![Frosted Card](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-171717?style=for-the-badge) | **Frosted Card** | `#171717` | `0xD9171717` | Floating settings window, dialogs, library cards & engine drawer |
| ![Slate Muted](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-9E9EA8?style=for-the-badge) | **Slate Muted** | `#9E9EA8` | `0xFF9E9EA8` | File sizes, durations, helper hints & secondary telemetry |
| ![Silver Mist](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-D4D4D8?style=for-the-badge) | **Silver Mist** | `#D4D4D8` | `0xFFD4D4D8` | Secondary icons, frosted 1dp glass borders & inactive highlights |
| ![Pure White](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-FFFFFF?style=for-the-badge) | **Pure White** | `#FFFFFF` | `0xFFFFFFFF` | Primary playback icons, active tabs, seekbar & high-contrast CTAs |

> **Glass Border Specification:** `1.0 dp` linear gradient stroke (`White 42% → 12% → 28%` alpha) on `20 dp` / `24 dp` rounded glass containers (`Modifier.neonGlassCard`).

### Built-In Subtitle & SDH Colour Swatches

| Swatch | Name | Hex Code | Swatch | Name | Hex Code |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ![White](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-FFFFFF?style=for-the-badge) | **White** *(Default)* | `#FFFFFFFF` | ![Cyan](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-00F5FF?style=for-the-badge) | **Cyan** *(High Contrast)* | `#FF00F5FF` |
| ![Silver](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-D4D4D8?style=for-the-badge) | **Silver** *(Low-Glare HDR)* | `#FFD4D4D8` | ![Green](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-00E676?style=for-the-badge) | **Green** *(SDH Sign Cue)* | `#FF00E676` |
| ![Yellow](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-FFEB3B?style=for-the-badge) | **Yellow** *(Classic Cinema)* | `#FFFFEB3B` | ![Orange](https://img.shields.io/badge/%20%20%20%20%20%20%20%20%20%20-FF9800?style=for-the-badge) | **Orange** *(Warm Night)* | `#FFFF9800` |

---

## 4K HEVC Engine, Audio & Quality Enhancers

### Zero-Lag 4K HEVC 10-Bit HDR Pipeline (`mpv.conf` & `MpvEngine.kt`)
- **Zero-Copy Hardware Decode:** Uses `vo=gpu` + `gpu-context=android` + `opengl-es=yes` + `hwdec=mediacodec` (`h264,hevc,vp8,vp9,av1`) with `bt.2446a` HDR tone-mapping and `hdr-compute-peak=no` for stutter-free 4K playback on Mali-G57, Adreno, and PowerVR GPUs.
- **Diff-Guarded Runtime Updates:** Tracks `lastAppliedHwdec`, `lastAppliedEnhancerKey`, and `lastAppliedAudioKey` so changing subtitles or UI preferences never resets `MediaCodec` or `AudioTrack` mid-stream.
- **Auto Config Migration (`v6`):** Automatically upgrades older cached configs in `SharedPreferences` and `filesDir/mpv.conf` on install so lag-causing flags never persist.

### Static-Free Audio & Clipping-Safe EQ
- **250ms AudioTrack Buffer:** `ao=audiotrack` with `audio-buffer=0.25` and `audio-pitch-correction=yes` prevents crackling and audio static during 4K seeks or speed changes.
- **Audio EQ Presets:** `Flat`, `Bass Boost`, `Vocal Clarity`, `Cinema`, `Treble Boost`, and `Night Mode` — every boosted filter includes `-2dB`/`-3dB` headroom plus `alimiter=limit=0.95` to eliminate distortion on phone speakers.
- **Volume & Channels:** Stereo downmix (`5.1 → 2.0`), independent audio delay (`±0.1s`), and software amplification up to **200%**.

### On-Demand GPU Quality Enhancers (GLSL Shaders)
Shaders stay off by default for zero-lag 4K speed and automatically switch `mediacodec → mediacodec-copy` only when enabled:

| Enhancer / Filter | Implementation | Effect |
| :--- | :--- | :--- |
| **CAS Detail Sharpen** | `app/uni_cas_sharpen.glsl` | Contrast Adaptive Sharpening that boosts fine texture without halos |
| **Local Clarity Boost** | `app/uni_clarity_boost.glsl` | Enhances micro-contrast and edge definition on soft 720p/1080p streams |
| **Fast Bilateral Denoise** | `app/uni_denoise_clean.glsl` | Edge-preserving compression noise reduction |
| **Debanding Filter** | `deband=yes` (`iterations=2`) | Smooths colour banding in dark scenes and anime gradients |
| **GPU Upscalers** | `bilinear`, `spline36`, `ewa_lanczos` | Selectable scaling kernel for speed vs. maximum sharpness |
| **Smooth Motion Interpolation** | `interpolation=yes`, `tscale=oversample` | Temporal frame pacing for smoother camera pans |
| **Colour Picture Presets** | `Standard`, `Cinema Warm`, `Vivid`, `Night Dim`, `Noir B&W` | One-tap picture profiles synchronised with the video equaliser |

---

## Full SDH & Forced Subtitle System

Powered by **libass** and `MpvSubtitleManager.kt`, UniPlayer resolves thin/cramped fonts and missing SDH tracks out of the box:

- **Automatic SDH Detection:** Reads libmpv's `hearing-impaired` track flag and matches `SDH`, `CC`, `HI`, `Deaf`, and `Hard of Hearing` embedded tracks alongside `.sdh.`, `.hi.`, `.cc.`, and `.hoh.` sidecars.
- **No Matching-Audio Suppression:** Uses `subs-with-matching-audio=yes` by default so English/Tamil SDH tracks are never hidden when audio matches.
- **Live SDH Filter Modes:** Switch live between **`Show Full SDH`**, **`Filter Cues`** (`sub-filter-sdh=yes`), and **`Filter Harder`** (`sub-filter-sdh-harder=yes`) inside both the Subtitle Dialog and Settings Window.
- **Text & Bitmap Safety:** Full crisp styling (`sub-bold=yes`, `sub-spacing=1.8`, `sub-border-size=3.0`, `sub-ass-override=strip`) for `SRT/ASS/VTT` with dedicated **English Crisp** and **Tamil Crisp (`0.0` spacing)** presets, while keeping bitmap `PGS/DVD/DVB` SDH tracks intact.

---

## Floating 9-Tab Settings Window & Pro Features

- **Floating Tabbed Settings Window (`SettingsScreens.kt`):** Opens as a dedicated monochrome frosted-glass window with **9 scrollable tabs** (`Library`, `4K Decoder`, `Enhancer`, `Audio & EQ`, `Subtitles & SDH`, `Gestures`, `Universal`, `mpv.conf`, `About`) accessible from both the Home Library and directly over live video playback.
- **Dynamic Intro Motion & Sound (`IntroMotionScreen.kt` + `IntroAudioController.java`):** Spring-animated frosted-glass logo reveal paired with bundled `app/intro_sound.wav` (tap anywhere to skip; toggleable in Settings).
- **Pro Playback Toolkit:**
  - **Long-Press 2.0x Speed Boost** with floating `>> 2.0x SPEED BOOST` badge
  - **Sleep Timer** (`15 / 30 / 45 / 60 min`) with live `MM:SS` countdown badge and auto-pause
  - **Precision Frame Stepping** (`-1f` / `+1f`) and **One-Tap PNG Screenshots** (saved with subtitles to `Pictures/UniPlayer`)
  - **A-B Loop**, **Loop Single Video**, **Auto-Play Next**, **Chapter Navigation**, **Auto-PiP**, and **Background Audio Play**
  - **Recent Network Stream History** (HTTP / HTTPS / HLS `.m3u8` / RTSP / TorrServer)
  - **Use Other Apps (`ExternalAppBridge.java`):** Open any video in VLC, MX Player, Next Player, or Kodi, share directly, or launch UniPlayer via `ACTION_VIEW` and `ACTION_SEND` intents.

---

## Touch Gestures & Player Controls

| Gesture / Control | Zone | Action |
| :--- | :--- | :--- |
| **Vertical Swipe (Up / Down)** | Left Half (35%) | Adjust screen brightness (`2% – 100%`) |
| **Vertical Swipe (Up / Down)** | Right Half (35%) | Adjust system media volume (`0% – 100%`) |
| **Horizontal Swipe (Left / Right)** | Anywhere | Precision timeline seek (`±120s` span) |
| **Long-Press & Hold** | Anywhere | Instant **2.0x Speed Boost** (releases back to normal speed) |
| **Double-Tap** | Left / Right (35%) | Rewind / Forward `10s` *(configurable: `5 / 10 / 15 / 30s`)* |
| **Double-Tap** | Centre (30%) | Toggle Play / Pause |
| **Single Tap** | Anywhere | Show / Hide monochrome glass controls |
| **Screen Lock Button** | Top Control Bar | Locks all touch gestures until explicitly unlocked |

---

## Polyglot Architecture & Flat `app/` Layout

| Language | Role in UniPlayer | Key Files inside `app/` |
| :--- | :--- | :--- |
| **Kotlin** | Jetpack Compose Monochrome Glass UI, 9-Tab Settings Window, MPV & SDH Engines | `MainActivity.kt`, `SettingsScreens.kt`, `MediaBrowser.kt`, `MpvEngine.kt`, `MpvSubtitleManager.kt`, `PlayerOverlayDialogs.kt`, `PlayerPreferences.kt`, `IntroMotionScreen.kt`, `GlassNeonTheme.kt` |
| **Java** | Universal ABI/RAM Optimizer, External App Intent Bridge, Intro WAV Controller | `UniversalDeviceOptimizer.java`, `ExternalAppBridge.java`, `IntroAudioController.java` |
| **C & C++17 (JNI)** | `-O3 -ffast-math` native hardware profiler (`libuniplayer_native.so`) for all 4 ABIs | `uni_color_math.c`, `uni_native_core.cpp`, `CMakeLists.txt` |
| **GLSL** | Real-time mobile-safe GPU quality enhancer post-processing shaders | `uni_cas_sharpen.glsl`, `uni_clarity_boost.glsl`, `uni_denoise_clean.glsl` |
| **Lua** | Lightweight MPV runtime 4K safety hook | `uni_auto_enhance.lua` |
| **Python** | Automated CI build-time staging verifier | `uni_config_validator.py` |
| **XML / YAML / Bash** | Adaptive icons, external app intent filters & GitHub Actions multi-ABI workflow | `AndroidManifest.xml`, `colors.xml`, `ic_launcher*.xml`, `.github/workflows/build-apk.yml` |

---

## Provider Libraries, Engines & Dependencies

### 1. Core Media, Video & Subtitle Engines

| Library / Provider | Coordinate / Version | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **libmpv-android (midasvo)** | `io.github.midasvo:libmpv:1.5.1` | GPL-3.0-or-later *(wrapper MIT)* | Prebuilt universal AAR bundling `libmpv.so`, FFmpeg, libass, libplacebo & `MPVLib` wrapper for `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | [Docs](https://midasvo.nl/libmpv-android/) · [Maven Central](https://mvnrepository.com/artifact/io.github.midasvo/libmpv) |
| **mpv** | Upstream inside `libmpv` AAR | GPL-2.0+ / LGPL-2.1+ | Core playback engine powering MediaCodec zero-copy decode, OpenGL ES GPU output, GLSL hooks, Lua scripts, chapters & SDH filtering | [Website](https://mpv.io/) · [GitHub](https://github.com/mpv-player/mpv) · [Manual](https://mpv.io/manual/stable/) |
| **FFmpeg** | Upstream inside `libmpv` AAR | LGPL-2.1+ / GPL-2.0+ | Container demuxing (MKV, MP4, HLS, RTSP), 8/10/12-bit HEVC/H.264/VP9/AV1 decoding, and `lavfi` audio EQ / `alimiter` / `dynaudnorm` filters | [Website](https://ffmpeg.org/) · [GitHub](https://github.com/FFmpeg/FFmpeg) |
| **libass** | Upstream inside `libmpv` AAR | ISC | High-precision ASS/SSA/SRT/VTT text subtitle renderer with bundled Bold/Regular Tamil & Latin TTF fonts and live style overrides | [GitHub](https://github.com/libass/libass) |
| **libplacebo** | Upstream inside `libmpv` AAR | LGPL-2.1-or-later | GPU HDR tone-mapping (`bt.2446a`, `hable`, `mobius`), dithering, debanding, and GLSL shader pipeline | [VideoLAN GitLab](https://code.videolan.org/videolan/libplacebo) · [GitHub Mirror](https://github.com/haasn/libplacebo) |
| **Lua** | Embedded in `libmpv` | MIT | Executes `uni_auto_enhance.lua` on `file-loaded` events for lightweight 4K playback protection | [Website](https://www.lua.org/) |

### 2. Android UI, Jetpack & Concurrency Libraries

| Library / Provider | Coordinate / Version | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Jetpack Compose BOM** | `androidx.compose:compose-bom:2024.10.01` | Apache-2.0 | Aligns Compose UI, Animation, and Material 3 artifact versions | [Android Docs](https://developer.android.com/compose) · [BOM Mapping](https://developer.android.com/develop/ui/compose/bom) |
| **Compose UI & Animation** | `androidx.compose.ui:ui`, `androidx.compose.animation:animation` | Apache-2.0 | Declarative monochrome glass layout, touch gesture detectors & spring/tween intro animations | [Android Docs](https://developer.android.com/jetpack/androidx/releases/compose-ui) |
| **Material 3 & Extended Icons** | `androidx.compose.material3:material3`, `material-icons-extended` | Apache-2.0 | Switches, sliders, dialogs, floating action button & vector icons across all 9 settings tabs | [Material 3 Docs](https://developer.android.com/jetpack/androidx/releases/compose-material3) |
| **AndroidX Activity Compose** | `androidx.activity:activity-compose:1.9.3` | Apache-2.0 | `setContent`, `BackHandler`, Picture-in-Picture & `OpenDocument` / permission launchers | [Android Docs](https://developer.android.com/jetpack/androidx/releases/activity) |
| **Kotlinx Coroutines Android** | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` | Apache-2.0 | Asynchronous `Dispatchers.IO` MediaStore scanning, thumbnails, sidecar subtitles, sleep timer & 2x hold boost | [GitHub](https://github.com/Kotlin/kotlinx.coroutines) |

### 3. Native C/C++ Toolchain, Build System & CI/CD

| Tool / Provider | Version Used | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Android NDK** | `27.2.12479018` | Apache-2.0 | Compiles `uni_color_math.c` & `uni_native_core.cpp` into `libuniplayer_native.so` across all 4 ABIs | [Android NDK Docs](https://developer.android.com/ndk) |
| **CMake** | `3.22.1` | BSD-3-Clause | Native build script (`CMakeLists.txt`) linking C/C++17 sources and Android `log` library | [Website](https://cmake.org/) |
| **Kotlin & Compose Compiler** | `2.2.10` | Apache-2.0 | Compiles Kotlin sources and Jetpack Compose `@Composable` UI tree | [KotlinLang](https://kotlinlang.org/) · [GitHub](https://github.com/JetBrains/kotlin) |
| **Android Gradle Plugin & Gradle** | AGP `9.1.1` / Gradle `9.3.1` | Apache-2.0 | Multi-ABI APK splits (`isUniversalApk = true`), resource packaging & cloud builds | [Gradle](https://gradle.org/) · [AGP Release Notes](https://developer.android.com/build/releases/gradle-plugin) |
| **Eclipse Temurin JDK** | `JDK 21` | GPL-2.0 + Classpath Exception | Java 21 runtime inside GitHub Actions | [Adoptium](https://adoptium.net/) |
| **GitHub Actions** | `ubuntu-latest` (`checkout@v4`, `setup-java@v4`, `setup-gradle@v4`, `upload-artifact@v4`) | MIT | Stages flat `app/` layout, runs Python validator, bundles fonts & publishes 5 ready-to-install APKs | [GitHub Actions Docs](https://docs.github.com/en/actions) |

### 4. Bundled Subtitle Fonts & Media Assets

| Asset Provider | Bundled Files | License | Role in UniPlayer | Official Links |
| :--- | :--- | :--- | :--- | :--- |
| **Google Noto Fonts** | `NotoSans-Regular/Bold.ttf`, `NotoSansTamil-Regular/Bold.ttf`, `subfont.ttf` | SIL OFL 1.1 | Crisp bold English & Tamil subtitle rendering with proper vowel joins | [Noto Project](https://fonts.google.com/noto) · [GitHub](https://github.com/notofonts) |
| **Google Roboto** | `Roboto-Regular.ttf`, `Roboto-Bold.ttf` | Apache-2.0 | Clean modern Android sans-serif subtitle option | [Google Fonts](https://fonts.google.com/specimen/Roboto) |
| **DejaVu Fonts** | `DejaVuSans.ttf`, `DejaVuSans-Bold.ttf` | Bitstream Vera / Public Domain | Wide Unicode symbol & SDH musical-note (`♪`) glyph coverage | [GitHub](https://github.com/dejavu-fonts/dejavu-fonts) |
| **Liberation Fonts** | `LiberationSerif-Regular/Bold.ttf`, `LiberationMono-Regular/Bold.ttf` | SIL OFL 1.1 | Serif & monospace subtitle options for cinema & technical captions | [GitHub](https://github.com/liberationfonts/liberation-fonts) |
| **Mixkit** | `intro_sound.wav` *(Magic Astral Sweep Effect)* | Mixkit Sound Effects Free License | Launch intro motion audio played via `IntroAudioController.java` | [Mixkit](https://mixkit.co/free-sound-effects/) |

---

## Build & Installation via GitHub Actions

1. Push the repository (including `.github/workflows/build-apk.yml`, `docs/`, and the flat `app/` directory) to the `main` branch.
2. Open the [**Actions**](https://github.com/vishwa8056289878-ops/UniPlayer/actions) tab and run **Build UniPlayer Universal APK** (or let it run automatically on push).
3. Download the **`UniPlayer-Universal-APKs`** artifact when the build finishes:
   - **`app-arm64-v8a-debug.apk`** — Recommended for **Redmi Note 13 5G** and modern 64-bit Android phones (smallest footprint).
   - **`app-universal-debug.apk`** — Single universal installer compatible with all Android 8.0+ devices (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).

---

## Credits & Licensing

- **Creator & Developer:** **Vishwa J** ([@vishwa8056289878-ops](https://github.com/vishwa8056289878-ops))
- **Upstream Open-Source Projects:** [midasvo/libmpv-android](https://midasvo.nl/libmpv-android/), [mpv](https://mpv.io/), [FFmpeg](https://ffmpeg.org/), [libass](https://github.com/libass/libass), [libplacebo](https://code.videolan.org/videolan/libplacebo), [Android Jetpack Compose](https://developer.android.com/compose), and [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines).
- **License Notice:** Because `io.github.midasvo:libmpv` links GPL components from `mpv` and `FFmpeg`, distributed UniPlayer APK binaries are licensed under **GPL-3.0-or-later** with complete source code available in this repository.
