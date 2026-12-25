#!/usr/bin/env python3
"""UniPlayer Universal Build-Time Validator (Python)."""
import os
import sys

REQUIRED_STAGED = [
    "app/src/main/AndroidManifest.xml",
    "app/src/main/assets/mpv.conf",
    "app/src/main/assets/shaders/uni_cas_sharpen.glsl",
    "app/src/main/assets/shaders/uni_clarity_boost.glsl",
    "app/src/main/assets/shaders/uni_denoise_clean.glsl",
    "app/src/main/assets/scripts/uni_auto_enhance.lua",
    "app/src/main/cpp/CMakeLists.txt",
    "app/src/main/cpp/uni_color_math.c",
    "app/src/main/cpp/uni_native_core.cpp",
    "app/src/main/res/raw/intro_sound.wav",
    "app/src/main/res/drawable/uniplayer_logo.png",
    "app/src/main/java/com/neonglass/player/MainActivity.kt",
    "app/src/main/java/com/neonglass/player/IntroMotionScreen.kt",
    "app/src/main/java/com/neonglass/player/UniversalDeviceOptimizer.java",
    "app/src/main/java/com/neonglass/player/ExternalAppBridge.java",
    "app/src/main/java/com/neonglass/player/IntroAudioController.java",
]

missing = [p for p in REQUIRED_STAGED if not os.path.isfile(p)]
if missing:
    print("ERROR: Missing staged files:")
    for m in missing:
        print("  -", m)
    sys.exit(1)

print(f"OK: Verified all {len(REQUIRED_STAGED)} staged UniPlayer polyglot assets and sources.")
