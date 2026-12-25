package com.neonglass.player

import android.content.Context
import android.content.SharedPreferences

const val PRESET_BALANCED_4K = "Balanced 4K All-Bit"
const val PRESET_ULTRA_QUALITY = "Ultra Quality Enhancer"
const val PRESET_ULTRA_CACHE = "Ultra Cache 4K"
const val PRESET_CPU_FALLBACK = "CPU 12-Bit / Legacy ARM"

const val SDH_SHOW_FULL = "Show Full SDH"
const val SDH_FILTER_CUES = "Filter Cues"
const val SDH_FILTER_HARDER = "Filter Harder"

val AUDIO_EQ_PRESETS = listOf("Flat", "Bass Boost", "Vocal Clarity", "Cinema", "Treble Boost", "Night Mode")
val COLOR_PRESETS = listOf("Standard", "Cinema Warm", "Vivid", "Night Dim", "Noir B&W")
val SLEEP_TIMER_OPTIONS = listOf(0, 15, 30, 45, 60)

val DEFAULT_MPV_CONF = """# --- UniPlayer Universal 4K HEVC (8-bit / 10-bit / 12-bit) All-ARM Config ---
vo=gpu
gpu-context=android
gpu-api=opengl
opengl-es=yes
opengl-pbo=yes
profile=fast

# Hardware decode chain: zero-copy MediaCodec -> copy -> safe software (for 12-bit HEVC / legacy ARM)
hwdec=mediacodec,mediacodec-copy,auto-safe
hwdec-codecs=all
vd-lavc-fast=yes
vd-lavc-dr=yes
vd-lavc-threads=0
vd-lavc-framedrop=nonref

# Smooth 4K frame pacing & threaded decoder queues
video-sync=audio
autosync=30
framedrop=decoder+vo
hr-seek-framedrop=yes
vd-queue-enable=yes
vd-queue-max-bytes=128MiB
ad-queue-enable=yes
ad-queue-max-bytes=24MiB

# 4K HDR 10-bit / 12-bit Tone Mapping
tone-mapping=bt.2446a
hdr-compute-peak=no
target-trc=auto
target-prim=auto
dither-depth=auto
scale=bilinear
dscale=bilinear
cscale=bilinear
linear-downscaling=no
sigmoid-upscaling=no
correct-downscaling=no
deband=no
sharpen=0.0

# --- Audio ---
ao=audiotrack
audio-channels=stereo
volume-max=200

# --- Demuxer Cache ---
cache=yes
demuxer-max-bytes=150MiB
demuxer-max-back-bytes=50MiB

# --- Subtitles: Bold, Spaced, Crisp + Full SDH Support ---
embeddedfonts=no
sub-ass-override=strip
sub-ass-vsfilter-blur-compat=no
blend-subtitles=no
sub-bold=yes
sub-font="Noto Sans"
sub-font-size=56
sub-scale=1.0
sub-scale-by-window=yes
sub-use-margins=yes
sub-ass-force-margins=yes
sub-fix-timing=yes
sub-spacing=1.8
sub-border-size=3.0
sub-shadow-offset=1.8
sub-margin-y=36
sub-color="#FFFFFFFF"
sub-border-color="#FF000000"
sub-back-color="#00000000"

# --- Full SDH, Forced & Multi-Language Track Selection ---
sid=auto
sub-auto=fuzzy
alang=ta,en
slang=en,ta
subs-with-matching-audio=yes
sub-forced-events-only=no
sub-filter-sdh=no
sub-filter-sdh-harder=no
""".trimIndent()

data class AppSettings(
    // Media Library & Intro
    val markLastPlayed: Boolean = true,
    val showFloatingPlayButton: Boolean = true,
    val resumePlayback: Boolean = true,
    val excludedFolders: Set<String> = emptySet(),
    val defaultSortMode: String = "Date",
    val gridLayout: Boolean = false,
    val introMotionEnabled: Boolean = true,
    val introSoundEnabled: Boolean = true,
    val autoOptimizeDevice: Boolean = true,
    val loopSingleVideo: Boolean = false,
    val autoPlayNext: Boolean = true,
    val backgroundAudioPlay: Boolean = false,
    // Video & Universal 4K All-Bit Engine
    val activePreset: String = PRESET_BALANCED_4K,
    val hwDecMode: String = "mediacodec,mediacodec-copy,auto-safe",
    val voMode: String = "gpu",
    val toneMapping: String = "bt.2446a",
    val frameDrop: String = "decoder+vo",
    val cacheSize: String = "150MiB",
    val backCacheSize: String = "50MiB",
    val defaultSpeed: Float = 1.0f,
    val autoLandscape: Boolean = true,
    val keepScreenOn: Boolean = true,
    val autoPip: Boolean = true,
    // Quality Enhancer (GLSL Shaders + Scaler + Deband + Motion + Color Preset)
    val casSharpen: Boolean = false,
    val clarityBoost: Boolean = false,
    val denoiseClean: Boolean = false,
    val debandEnabled: Boolean = false,
    val videoScaler: String = "bilinear",
    val motionInterpolation: Boolean = false,
    val sharpnessLevel: Float = 0.0f,
    val colorPreset: String = "Standard",
    // Audio & EQ
    val stereoDownmix: Boolean = true,
    val maxVolumeBoost: Int = 200,
    val nightModeAudio: Boolean = false,
    val audioEqPreset: String = "Flat",
    // Subtitles & Full SDH Support
    val subFontFamily: String = "Noto Sans",
    val subFontSize: Int = 56,
    val subBold: Boolean = true,
    val subSpacing: Float = 1.8f,
    val subBorderSize: Float = 3.0f,
    val subShadowOffset: Float = 1.8f,
    val subMarginY: Int = 36,
    val subColorHex: String = "#FFFFFFFF",
    val subBorderColorHex: String = "#FF000000",
    val subBgMode: String = "None",
    val subAssOverride: String = "strip",
    val embeddedFonts: Boolean = false,
    val subCodepage: String = "auto",
    val sdhMode: String = SDH_SHOW_FULL,
    val autoSelectSdh: Boolean = true,
    // Forced subtitles & language preference
    val forcedOnlyMode: Boolean = false,
    val preferredAudioLangs: String = "ta,en",
    val preferredSubLangs: String = "en,ta",
    // Gestures
    val swipeGesturesEnabled: Boolean = true,
    val doubleTapSeekSec: Int = 10,
    val longPress2xSpeed: Boolean = true,
    // Developer
    val customMpvConf: String = DEFAULT_MPV_CONF
)

val SUB_COLOR_OPTIONS = listOf(
    "White" to "#FFFFFFFF",
    "Silver" to "#FFD4D4D8",
    "Yellow" to "#FFFFEB3B",
    "Cyan" to "#FF00F5FF",
    "Green" to "#FF00E676",
    "Orange" to "#FFFF9800"
)

val SUB_FONT_OPTIONS = listOf(
    "Noto Sans",
    "Noto Sans Tamil",
    "Roboto",
    "DejaVu Sans",
    "Liberation Serif",
    "Liberation Mono"
)

val ASS_OVERRIDE_OPTIONS = listOf("strip", "force", "yes", "no")
val PRESET_OPTIONS = listOf(PRESET_BALANCED_4K, PRESET_ULTRA_QUALITY, PRESET_ULTRA_CACHE, PRESET_CPU_FALLBACK)
val SCALER_OPTIONS = listOf("bilinear", "spline36", "ewa_lanczos")
val HWDEC_OPTIONS = listOf("mediacodec,mediacodec-copy,auto-safe", "mediacodec", "mediacodec-copy", "auto-safe", "no")
val SDH_MODE_OPTIONS = listOf(SDH_SHOW_FULL, SDH_FILTER_CUES, SDH_FILTER_HARDER)

fun subBgHexForMode(mode: String): String = when (mode) {
    "Black" -> "#E6000000"
    "Translucent" -> "#80000000"
    else -> "#00000000"
}

class PlayerPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("uniplayer_universal_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val rawFont = prefs.getString("sub_font_family", "Noto Sans") ?: "Noto Sans"
        val normalizedFont = when (rawFont) {
            "Auto", "sans-serif", "" -> "Noto Sans"
            else -> if (rawFont in SUB_FONT_OPTIONS) rawFont else "Noto Sans"
        }
        val rawOverride = prefs.getString("sub_ass_override", "strip") ?: "strip"
        val normalizedOverride = if (rawOverride in ASS_OVERRIDE_OPTIONS) rawOverride else "strip"
        val rawScaler = prefs.getString("video_scaler", "bilinear") ?: "bilinear"
        val normalizedScaler = if (rawScaler in SCALER_OPTIONS) rawScaler else "bilinear"
        val rawHwdec = prefs.getString("hwdec", "mediacodec,mediacodec-copy,auto-safe") ?: "mediacodec,mediacodec-copy,auto-safe"
        val normalizedHwdec = if (rawHwdec in HWDEC_OPTIONS) rawHwdec else "mediacodec,mediacodec-copy,auto-safe"
        val rawSdh = prefs.getString("sdh_mode", SDH_SHOW_FULL) ?: SDH_SHOW_FULL
        val normalizedSdh = if (rawSdh in SDH_MODE_OPTIONS) rawSdh else SDH_SHOW_FULL
        val rawEq = prefs.getString("audio_eq_preset", "Flat") ?: "Flat"
        val normalizedEq = if (rawEq in AUDIO_EQ_PRESETS) rawEq else "Flat"
        val rawColor = prefs.getString("color_preset", "Standard") ?: "Standard"
        val normalizedColor = if (rawColor in COLOR_PRESETS) rawColor else "Standard"

        return AppSettings(
            markLastPlayed = prefs.getBoolean("mark_last_played", true),
            showFloatingPlayButton = prefs.getBoolean("show_fab", true),
            resumePlayback = prefs.getBoolean("resume_playback", true),
            excludedFolders = prefs.getStringSet("excluded_folders", emptySet())?.toSet() ?: emptySet(),
            defaultSortMode = prefs.getString("sort_mode", "Date") ?: "Date",
            gridLayout = prefs.getBoolean("grid_layout", false),
            introMotionEnabled = prefs.getBoolean("intro_motion", true),
            introSoundEnabled = prefs.getBoolean("intro_sound", true),
            autoOptimizeDevice = prefs.getBoolean("auto_optimize_device", true),
            loopSingleVideo = prefs.getBoolean("loop_single_video", false),
            autoPlayNext = prefs.getBoolean("auto_play_next", true),
            backgroundAudioPlay = prefs.getBoolean("background_audio_play", false),
            activePreset = prefs.getString("active_preset", PRESET_BALANCED_4K) ?: PRESET_BALANCED_4K,
            hwDecMode = normalizedHwdec,
            voMode = prefs.getString("vo", "gpu") ?: "gpu",
            toneMapping = prefs.getString("tone_map", "bt.2446a") ?: "bt.2446a",
            frameDrop = prefs.getString("framedrop", "decoder+vo") ?: "decoder+vo",
            cacheSize = prefs.getString("cache_size", "150MiB") ?: "150MiB",
            backCacheSize = prefs.getString("back_cache_size", "50MiB") ?: "50MiB",
            defaultSpeed = prefs.getFloat("default_speed", 1.0f),
            autoLandscape = prefs.getBoolean("auto_landscape", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            autoPip = prefs.getBoolean("auto_pip", true),
            casSharpen = prefs.getBoolean("cas_sharpen", false),
            clarityBoost = prefs.getBoolean("clarity_boost", false),
            denoiseClean = prefs.getBoolean("denoise_clean", false),
            debandEnabled = prefs.getBoolean("deband_enabled", false),
            videoScaler = normalizedScaler,
            motionInterpolation = prefs.getBoolean("motion_interpolation", false),
            sharpnessLevel = prefs.getFloat("sharpness_level", 0.0f),
            colorPreset = normalizedColor,
            stereoDownmix = prefs.getBoolean("stereo_downmix", true),
            maxVolumeBoost = prefs.getInt("max_vol_boost", 200),
            nightModeAudio = prefs.getBoolean("night_mode_audio", false),
            audioEqPreset = normalizedEq,
            subFontFamily = normalizedFont,
            subFontSize = prefs.getInt("sub_font_size", 56),
            subBold = prefs.getBoolean("sub_bold", true),
            subSpacing = prefs.getFloat("sub_spacing", 1.8f),
            subBorderSize = prefs.getFloat("sub_border_size", 3.0f),
            subShadowOffset = prefs.getFloat("sub_shadow_offset", 1.8f),
            subMarginY = prefs.getInt("sub_margin_y", 36),
            subColorHex = prefs.getString("sub_color", "#FFFFFFFF") ?: "#FFFFFFFF",
            subBorderColorHex = prefs.getString("sub_border_color", "#FF000000") ?: "#FF000000",
            subBgMode = prefs.getString("sub_bg", "None") ?: "None",
            subAssOverride = normalizedOverride,
            embeddedFonts = prefs.getBoolean("embedded_fonts", false),
            subCodepage = prefs.getString("sub_codepage", "auto") ?: "auto",
            sdhMode = normalizedSdh,
            autoSelectSdh = prefs.getBoolean("auto_select_sdh", true),
            forcedOnlyMode = prefs.getBoolean("forced_only_mode", false),
            preferredAudioLangs = prefs.getString("preferred_audio_langs", "ta,en") ?: "ta,en",
            preferredSubLangs = prefs.getString("preferred_sub_langs", "en,ta") ?: "en,ta",
            swipeGesturesEnabled = prefs.getBoolean("swipe_gestures", true),
            doubleTapSeekSec = prefs.getInt("double_tap_seek", 10),
            longPress2xSpeed = prefs.getBoolean("long_press_2x_speed", true),
            customMpvConf = prefs.getString("mpv_conf", DEFAULT_MPV_CONF) ?: DEFAULT_MPV_CONF
        )
    }

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putBoolean("mark_last_played", s.markLastPlayed)
            .putBoolean("show_fab", s.showFloatingPlayButton)
            .putBoolean("resume_playback", s.resumePlayback)
            .putStringSet("excluded_folders", s.excludedFolders)
            .putString("sort_mode", s.defaultSortMode)
            .putBoolean("grid_layout", s.gridLayout)
            .putBoolean("intro_motion", s.introMotionEnabled)
            .putBoolean("intro_sound", s.introSoundEnabled)
            .putBoolean("auto_optimize_device", s.autoOptimizeDevice)
            .putBoolean("loop_single_video", s.loopSingleVideo)
            .putBoolean("auto_play_next", s.autoPlayNext)
            .putBoolean("background_audio_play", s.backgroundAudioPlay)
            .putString("active_preset", s.activePreset)
            .putString("hwdec", s.hwDecMode)
            .putString("vo", s.voMode)
            .putString("tone_map", s.toneMapping)
            .putString("framedrop", s.frameDrop)
            .putString("cache_size", s.cacheSize)
            .putString("back_cache_size", s.backCacheSize)
            .putFloat("default_speed", s.defaultSpeed)
            .putBoolean("auto_landscape", s.autoLandscape)
            .putBoolean("keep_screen_on", s.keepScreenOn)
            .putBoolean("auto_pip", s.autoPip)
            .putBoolean("cas_sharpen", s.casSharpen)
            .putBoolean("clarity_boost", s.clarityBoost)
            .putBoolean("denoise_clean", s.denoiseClean)
            .putBoolean("deband_enabled", s.debandEnabled)
            .putString("video_scaler", s.videoScaler)
            .putBoolean("motion_interpolation", s.motionInterpolation)
            .putFloat("sharpness_level", s.sharpnessLevel)
            .putString("color_preset", s.colorPreset)
            .putBoolean("stereo_downmix", s.stereoDownmix)
            .putInt("max_vol_boost", s.maxVolumeBoost)
            .putBoolean("night_mode_audio", s.nightModeAudio)
            .putString("audio_eq_preset", s.audioEqPreset)
            .putString("sub_font_family", s.subFontFamily)
            .putInt("sub_font_size", s.subFontSize)
            .putBoolean("sub_bold", s.subBold)
            .putFloat("sub_spacing", s.subSpacing)
            .putFloat("sub_border_size", s.subBorderSize)
            .putFloat("sub_shadow_offset", s.subShadowOffset)
            .putInt("sub_margin_y", s.subMarginY)
            .putString("sub_color", s.subColorHex)
            .putString("sub_border_color", s.subBorderColorHex)
            .putString("sub_bg", s.subBgMode)
            .putString("sub_ass_override", s.subAssOverride)
            .putBoolean("embedded_fonts", s.embeddedFonts)
            .putString("sub_codepage", s.subCodepage)
            .putString("sdh_mode", s.sdhMode)
            .putBoolean("auto_select_sdh", s.autoSelectSdh)
            .putBoolean("forced_only_mode", s.forcedOnlyMode)
            .putString("preferred_audio_langs", s.preferredAudioLangs)
            .putString("preferred_sub_langs", s.preferredSubLangs)
            .putBoolean("swipe_gestures", s.swipeGesturesEnabled)
            .putInt("double_tap_seek", s.doubleTapSeekSec)
            .putBoolean("long_press_2x_speed", s.longPress2xSpeed)
            .putString("mpv_conf", s.customMpvConf)
            .apply()
    }

    fun saveLastPlayed(uri: String, title: String, folder: String) {
        prefs.edit()
            .putString("last_uri", uri)
            .putString("last_title", title)
            .putString("last_folder", folder)
            .apply()
    }

    fun getLastPlayedUri(): String? = prefs.getString("last_uri", null)
    fun getLastPlayedTitle(): String? = prefs.getString("last_title", null)
    fun getLastPlayedFolder(): String? = prefs.getString("last_folder", null)

    fun saveRecentStream(url: String) {
        val clean = url.trim()
        if (clean.isEmpty()) return
        val existing = getRecentStreams().filterNot { it == clean }.take(7)
        val updated = listOf(clean) + existing
        prefs.edit().putString("recent_streams_v5", updated.joinToString("\n")).apply()
    }

    fun getRecentStreams(): List<String> {
        val raw = prefs.getString("recent_streams_v5", "") ?: ""
        return raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun savePosition(uri: String, positionSec: Double, durationSec: Double) {
        val key = "pos_${uri.hashCode()}"
        val durKey = "dur_${uri.hashCode()}"
        val saved = if (durationSec > 10.0 && positionSec / durationSec > 0.96) 0.0 else positionSec
        prefs.edit()
            .putFloat(key, saved.toFloat())
            .putFloat(durKey, durationSec.toFloat())
            .apply()
    }

    fun getPosition(uri: String): Double =
        prefs.getFloat("pos_${uri.hashCode()}", 0f).toDouble()

    fun getSavedDuration(uri: String): Double =
        prefs.getFloat("dur_${uri.hashCode()}", 0f).toDouble()
}
