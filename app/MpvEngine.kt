package com.neonglass.player

import android.content.Context
import android.os.Environment
import android.view.Surface
import dev.jdtech.mpv.MPVLib
import java.io.File
import java.util.Locale

data class MpvTrack(
    val id: Int,
    val type: String,
    val title: String,
    val lang: String,
    val codec: String,
    val channels: Int,
    val selected: Boolean
)

data class MpvChapter(
    val index: Int,
    val title: String,
    val timeSec: Double
)

data class PlaybackStats(
    val videoCodec: String = "-",
    val resolution: String = "-",
    val fps: String = "-",
    val hwdecActive: String = "-",
    val droppedFrames: Int = 0,
    val audioCodec: String = "-",
    val audioChannels: String = "-",
    val cacheSeconds: String = "-",
    val colorInfo: String = "-",
    val bitrateMbps: String = "-"
)

class MpvEngine(private val context: Context) {
    private var mpv: MPVLib? = null
    @Volatile private var destroyed = false

    // Diff guards: prevents tearing down hwdec / OpenGL shaders / AudioTrack mid-playback!
    private var lastAppliedHwdec: String? = null
    private var lastAppliedEnhancerKey: String? = null
    private var lastAppliedAudioKey: String? = null
    private var lastAppliedLoop: Boolean? = null

    private val isAlive: () -> Boolean = { !destroyed && mpv != null }

    fun init(settings: AppSettings) {
        val instance = MPVLib.create(context) ?: return
        mpv = instance
        destroyed = false
        lastAppliedHwdec = null
        lastAppliedEnhancerKey = null
        lastAppliedAudioKey = null
        lastAppliedLoop = null

        // 1. Copy bundled fonts, shaders, lua scripts & clean v6 mpv.conf BEFORE init()
        MpvSubtitleManager.configurePathsBeforeInit(context, instance)
        prepareShadersAndScripts()

        val effectiveCache = if (settings.autoOptimizeDevice) {
            UniversalDeviceOptimizer.recommendedCacheSize(context)
        } else {
            settings.cacheSize
        }
        val effectiveBackCache = if (settings.autoOptimizeDevice) {
            UniversalDeviceOptimizer.recommendedBackCacheSize(context)
        } else {
            settings.backCacheSize
        }

        val hasShaders = settings.casSharpen || settings.clarityBoost || settings.denoiseClean
        val startupHwdec = if (hasShaders && settings.hwDecMode == "mediacodec") "mediacodec-copy" else settings.hwDecMode

        // 2. Proven lag-free zero-copy Android rendering + static-free 250ms AudioTrack buffer
        instance.setOptionString("vo", settings.voMode)
        instance.setOptionString("gpu-context", "android")
        instance.setOptionString("opengl-es", "yes")
        instance.setOptionString("hwdec", startupHwdec)
        instance.setOptionString("hwdec-codecs", "h264,hevc,vp8,vp9,av1")
        instance.setOptionString("ao", "audiotrack")
        instance.setOptionString("audio-buffer", "0.25")
        instance.setOptionString("audio-pitch-correction", "yes")
        instance.setOptionString("audio-channels", if (settings.stereoDownmix) "stereo" else "auto-safe")
        instance.setOptionString("volume-max", settings.maxVolumeBoost.coerceIn(100, 200).toString())
        instance.setOptionString("video-sync", "audio")
        instance.setOptionString("framedrop", settings.frameDrop)
        instance.setOptionString("hr-seek-framedrop", "yes")
        instance.setOptionString("keepaspect", "yes")
        instance.setOptionString("keep-open", "yes")
        instance.setOptionString("tone-mapping", settings.toneMapping)
        instance.setOptionString("hdr-compute-peak", "no")
        instance.setOptionString("target-trc", "auto")
        instance.setOptionString("scale", settings.videoScaler)
        instance.setOptionString("dscale", if (settings.videoScaler == "bilinear") "bilinear" else "mitchell")
        instance.setOptionString("cscale", "bilinear")
        instance.setOptionString("cache", "yes")
        instance.setOptionString("demuxer-max-bytes", effectiveCache)
        instance.setOptionString("demuxer-max-back-bytes", effectiveBackCache)

        // 3. Apply custom mpv.conf lines cleanly
        applyConfLines(settings.customMpvConf, startup = true)

        // 4. Enforce saved UI subtitle & SDH settings before init()
        MpvSubtitleManager.applySubtitleOptionsBeforeInit(instance, settings)

        instance.init()

        // Record initial state so startup doesn't trigger redundant hwdec/AudioTrack resets!
        lastAppliedHwdec = startupHwdec
        lastAppliedEnhancerKey = buildEnhancerKey(settings)
        lastAppliedAudioKey = buildAudioKey(settings)
        lastAppliedLoop = settings.loopSingleVideo

        // Only apply shaders / audio filters at startup if the user actually turned any ON
        if (hasShaders || settings.debandEnabled || settings.motionInterpolation || settings.sharpnessLevel > 0.01f) {
            applyQualityEnhancer(settings, force = true)
        }
        if (settings.audioEqPreset != "Flat" || settings.nightModeAudio) {
            applyAudioEqPreset(settings.audioEqPreset, settings.nightModeAudio, force = true)
        }
        if (settings.loopSingleVideo) {
            setLoopFile(true)
        }
    }

    private fun prepareShadersAndScripts() {
        val shaderDir = File(context.filesDir, "shaders").apply { mkdirs() }
        listOf("uni_cas_sharpen.glsl", "uni_clarity_boost.glsl", "uni_denoise_clean.glsl").forEach { name ->
            runCatching {
                val out = File(shaderDir, name)
                context.assets.open("shaders/$name").use { input ->
                    out.outputStream().use { input.copyTo(it) }
                }
            }
        }
        val scriptDir = File(context.filesDir, "scripts").apply { mkdirs() }
        runCatching {
            val out = File(scriptDir, "uni_auto_enhance.lua")
            context.assets.open("scripts/uni_auto_enhance.lua").use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
        }
    }

    private fun buildEnhancerKey(s: AppSettings): String =
        "${s.casSharpen}|${s.clarityBoost}|${s.denoiseClean}|${s.debandEnabled}|${s.videoScaler}|${s.motionInterpolation}|${String.format(Locale.US, "%.2f", s.sharpnessLevel)}|${s.hwDecMode}"

    private fun buildAudioKey(s: AppSettings): String =
        "${s.audioEqPreset}|${s.nightModeAudio}"

    /**
     * Diff-guarded Quality Enhancer update:
     * Only touches libmpv GPU shader / hwdec / AudioTrack properties when those specific
     * settings actually changed — eliminating mid-playback stutter and audio static pops.
     */
    fun applyQualityEnhancer(s: AppSettings, force: Boolean = false) {
        val instance = mpv ?: return
        if (destroyed) return

        val enhancerKey = buildEnhancerKey(s)
        if (force || enhancerKey != lastAppliedEnhancerKey) {
            lastAppliedEnhancerKey = enhancerKey
            val dir = File(context.filesDir, "shaders")
            val activeShaders = mutableListOf<String>()
            if (s.denoiseClean) {
                val f = File(dir, "uni_denoise_clean.glsl")
                if (f.exists()) activeShaders += f.absolutePath
            }
            if (s.casSharpen) {
                val f = File(dir, "uni_cas_sharpen.glsl")
                if (f.exists()) activeShaders += f.absolutePath
            }
            if (s.clarityBoost) {
                val f = File(dir, "uni_clarity_boost.glsl")
                if (f.exists()) activeShaders += f.absolutePath
            }

            // Switch hwdec ONLY when needed (GLSL shaders require mediacodec-copy; off returns to zero-copy mediacodec)
            val targetHwdec = if (activeShaders.isNotEmpty() && s.hwDecMode == "mediacodec") {
                "mediacodec-copy"
            } else {
                s.hwDecMode
            }
            if (targetHwdec != lastAppliedHwdec) {
                lastAppliedHwdec = targetHwdec
                runCatching { instance.setPropertyString("hwdec", targetHwdec) }
            }

            runCatching {
                instance.setPropertyString("glsl-shaders", activeShaders.joinToString(":"))
                instance.setPropertyString("deband", if (s.debandEnabled) "yes" else "no")
                if (s.debandEnabled) {
                    instance.setPropertyInt("deband-iterations", 2)
                    instance.setPropertyInt("deband-threshold", 48)
                }
                instance.setPropertyString("scale", s.videoScaler)
                instance.setPropertyString("dscale", if (s.videoScaler == "bilinear") "bilinear" else "mitchell")
                instance.setPropertyString("cscale", "bilinear")
                instance.setPropertyString("interpolation", if (s.motionInterpolation) "yes" else "no")
                if (s.motionInterpolation) {
                    instance.setPropertyString("tscale", "oversample")
                }
                instance.setPropertyDouble("sharpen", s.sharpnessLevel.toDouble().coerceIn(0.0, 2.0))
            }
        }

        val audioKey = buildAudioKey(s)
        if (force || audioKey != lastAppliedAudioKey) {
            applyAudioEqPreset(s.audioEqPreset, s.nightModeAudio, force = true)
        }

        if (force || lastAppliedLoop != s.loopSingleVideo) {
            setLoopFile(s.loopSingleVideo)
        }
    }

    fun applySubtitleStyle(settings: AppSettings, forceReload: Boolean = false) {
        val instance = mpv ?: return
        if (destroyed) return
        MpvSubtitleManager.applySubtitleStyle(instance, settings, forceReload, isAlive)
    }

    fun refreshActiveSubtitleTrack() {
        val instance = mpv ?: return
        if (destroyed) return
        MpvSubtitleManager.refreshActiveSubtitleTrack(instance, isAlive)
    }

    fun collectSidecarSubtitles(videoUriOrPath: String): List<Pair<File, String>> =
        MpvSubtitleManager.collectSidecarSubtitles(context, videoUriOrPath)

    fun finishFileLoaded(
        sidecars: List<Pair<File, String>>,
        settings: AppSettings
    ): SubtitleTrackInfo? {
        val instance = mpv ?: return null
        if (destroyed) return null
        // Never reset hwdec/AudioTrack here — only attach sidecars and ensure SDH/Forced subtitle track!
        if (sidecars.isNotEmpty()) {
            MpvSubtitleManager.attachSidecars(instance, sidecars, autoSelectForced = settings.forcedOnlyMode)
        }
        return if (settings.forcedOnlyMode) {
            MpvSubtitleManager.selectBestForcedTrack(instance, isAlive)
        } else {
            MpvSubtitleManager.ensureValidTrackSelected(instance, settings, isAlive)
        }
    }

    fun getSubtitleTracks(): List<SubtitleTrackInfo> {
        val instance = mpv ?: return emptyList()
        if (destroyed) return emptyList()
        return MpvSubtitleManager.loadSubtitleTracks(instance)
    }

    fun selectSubtitleTrack(track: SubtitleTrackInfo?, forcedOnly: Boolean) {
        val instance = mpv ?: return
        if (destroyed) return
        MpvSubtitleManager.selectTrack(instance, track, forcedOnly, isAlive)
    }

    fun selectBestForcedTrack(): SubtitleTrackInfo? {
        val instance = mpv ?: return null
        if (destroyed) return null
        return MpvSubtitleManager.selectBestForcedTrack(instance, isAlive)
    }

    fun selectBestSdhTrack(preferredSubLangs: String = "en,ta"): SubtitleTrackInfo? {
        val instance = mpv ?: return null
        if (destroyed) return null
        return MpvSubtitleManager.selectBestSdhTrack(instance, preferredSubLangs, isAlive)
    }

    fun attachExternalSubtitleFile(file: File, displayName: String, settings: AppSettings) {
        val instance = mpv ?: return
        if (destroyed) return
        MpvSubtitleManager.attachExternalSubtitleFile(instance, file, displayName)
        MpvSubtitleManager.applySubtitleStyle(instance, settings, forceReload = true, isAlive = isAlive)
    }

    fun applyPreset(preset: String) {
        val instance = mpv ?: return
        if (destroyed) return
        val threads = UniversalDeviceOptimizer.recommendedLavcThreads()
        when (preset) {
            PRESET_ULTRA_QUALITY -> {
                lastAppliedHwdec = "mediacodec-copy"
                instance.setPropertyString("hwdec", "mediacodec-copy")
                instance.setPropertyString("tone-mapping", "bt.2446a")
                instance.setPropertyString("framedrop", "decoder+vo")
                instance.setPropertyString("demuxer-max-bytes", "220MiB")
                instance.setPropertyString("demuxer-max-back-bytes", "75MiB")
                instance.setPropertyString("scale", "spline36")
                instance.setPropertyString("deband", "yes")
            }
            PRESET_BALANCED_4K -> {
                lastAppliedHwdec = "mediacodec"
                instance.setPropertyString("hwdec", "mediacodec")
                instance.setPropertyString("tone-mapping", "bt.2446a")
                instance.setPropertyString("framedrop", "decoder+vo")
                instance.setPropertyString("scale", "bilinear")
                instance.setPropertyString("dscale", "bilinear")
                instance.setPropertyString("deband", "no")
                instance.setPropertyString("demuxer-max-bytes", "150MiB")
                instance.setPropertyString("demuxer-max-back-bytes", "55MiB")
                instance.setPropertyInt("vd-lavc-threads", 0)
                instance.setPropertyString("vd-lavc-skiploopfilter", "default")
            }
            PRESET_ULTRA_CACHE -> {
                lastAppliedHwdec = "mediacodec-copy"
                instance.setPropertyString("hwdec", "mediacodec-copy")
                instance.setPropertyString("tone-mapping", "hable")
                instance.setPropertyString("framedrop", "decoder+vo")
                instance.setPropertyString("demuxer-max-bytes", if (UniversalDeviceOptimizer.is64BitDevice()) "512MiB" else "120MiB")
                instance.setPropertyString("demuxer-max-back-bytes", if (UniversalDeviceOptimizer.is64BitDevice()) "120MiB" else "32MiB")
                instance.setPropertyString("opengl-pbo", "yes")
            }
            PRESET_CPU_FALLBACK -> {
                lastAppliedHwdec = "no"
                instance.setPropertyString("hwdec", "no")
                instance.setPropertyInt("vd-lavc-threads", threads)
                instance.setPropertyString("vd-lavc-skiploopfilter", "all")
                instance.setPropertyString("framedrop", "decoder+vo")
                instance.setPropertyString("scale", "bilinear")
                instance.setPropertyString("demuxer-max-bytes", "150MiB")
                instance.setPropertyString("demuxer-max-back-bytes", "55MiB")
            }
        }
    }

    fun saveAndApplyConf(customConf: String) {
        MpvSubtitleManager.saveMpvConf(context, customConf)
        applyConfLines(customConf, startup = false)
        if (customConf.contains("sub-") || customConf.contains("embeddedfonts")) {
            refreshActiveSubtitleTrack()
        }
    }

    fun applyConfLines(customConf: String, startup: Boolean = false) {
        val instance = mpv ?: return
        if (destroyed) return
        customConf.lines().forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) return@forEach

            val (rawKey, rawVal) = trimmed.split("=", limit = 2)
            val key = rawKey.trim()
            if (key.isEmpty()) return@forEach

            val value = stripInlineCommentAndQuotes(rawVal)
            if (startup) {
                runCatching { instance.setOptionString(key, value) }
            } else {
                runCatching { instance.setPropertyString(key, value) }
            }
        }
    }

    private fun stripInlineCommentAndQuotes(raw: String): String {
        val s = raw.trim()
        if (s.startsWith('"')) {
            val endQuote = s.indexOf('"', 1)
            return if (endQuote > 1) s.substring(1, endQuote) else s.drop(1)
        }
        if (s.startsWith("'")) {
            val endQuote = s.indexOf("'", 1)
            return if (endQuote > 1) s.substring(1, endQuote) else s.drop(1)
        }
        val hashIdx = s.indexOf('#')
        return (if (hashIdx >= 0) s.substring(0, hashIdx) else s).trim()
    }

    fun attachSurface(surface: Surface) {
        val instance = mpv ?: return
        if (destroyed) return
        instance.attachSurface(surface)
        runCatching { instance.setPropertyString("force-window", "yes") }
    }

    fun setSurfaceSize(width: Int, height: Int) {
        if (!destroyed && width > 0 && height > 0) {
            mpv?.setPropertyString("android-surface-size", "${width}x${height}")
        }
    }

    fun detachSurface() {
        if (!destroyed) {
            mpv?.detachSurface()
        }
    }

    fun playUri(uri: String) {
        if (destroyed) return
        mpv?.command(arrayOf("loadfile", uri))
        mpv?.setPropertyBoolean("pause", false)
    }

    fun stop() {
        if (!destroyed) {
            MpvSubtitleManager.cancelPendingRefresh()
            mpv?.command(arrayOf("stop"))
        }
    }

    fun setPaused(paused: Boolean) { if (!destroyed) mpv?.setPropertyBoolean("pause", paused) }
    fun togglePause() { if (!destroyed) mpv?.command(arrayOf("cycle", "pause")) }
    fun isPaused(): Boolean = if (destroyed) false else (mpv?.getPropertyBoolean("pause") ?: false)
    fun seekRelative(seconds: Int) { if (!destroyed) mpv?.command(arrayOf("seek", seconds.toString(), "relative")) }
    fun seekAbsolute(seconds: Double) { if (!destroyed) mpv?.command(arrayOf("seek", seconds.toString(), "absolute")) }
    fun getTimePosSeconds(): Double = if (destroyed) 0.0 else (mpv?.getPropertyDouble("time-pos") ?: 0.0)
    fun getDurationSeconds(): Double = if (destroyed) 0.0 else (mpv?.getPropertyDouble("duration") ?: 0.0)
    fun getTrackCount(): Int = if (destroyed) 0 else (mpv?.getPropertyInt("track-list/count") ?: 0)
    fun getLoadedPath(): String = if (destroyed) "" else mpv?.getPropertyString("path").orEmpty()

    fun setVolume(vol: Double) { if (!destroyed) mpv?.setPropertyDouble("volume", vol.coerceIn(0.0, 200.0)) }
    fun setSpeed(speed: Double) { if (!destroyed) mpv?.setPropertyDouble("speed", speed.coerceIn(0.25, 4.0)) }
    fun setHwDec(mode: String) {
        if (!destroyed && mode != lastAppliedHwdec) {
            lastAppliedHwdec = mode
            mpv?.setPropertyString("hwdec", mode)
        }
    }
    fun setToneMapping(tm: String) { if (!destroyed) mpv?.setPropertyString("tone-mapping", tm) }
    fun setFrameDrop(mode: String) { if (!destroyed) mpv?.setPropertyString("framedrop", mode) }
    fun setStereoDownmix(enabled: Boolean) {
        if (!destroyed) mpv?.setPropertyString("audio-channels", if (enabled) "stereo" else "auto-safe")
    }
    fun setCacheSize(size: String) { if (!destroyed) mpv?.setPropertyString("demuxer-max-bytes", size) }
    fun setAudioDelay(sec: Double) { if (!destroyed) mpv?.setPropertyDouble("audio-delay", sec) }
    fun setSubDelay(sec: Double) { if (!destroyed) mpv?.setPropertyDouble("sub-delay", sec) }
    fun setVideoRotate(degrees: Int) { if (!destroyed) mpv?.setPropertyInt("video-rotate", degrees % 360) }

    fun setBrightness(v: Int) { if (!destroyed) mpv?.setPropertyInt("brightness", v.coerceIn(-100, 100)) }
    fun setContrast(v: Int) { if (!destroyed) mpv?.setPropertyInt("contrast", v.coerceIn(-100, 100)) }
    fun setSaturation(v: Int) { if (!destroyed) mpv?.setPropertyInt("saturation", v.coerceIn(-100, 100)) }
    fun setGamma(v: Int) { if (!destroyed) mpv?.setPropertyInt("gamma", v.coerceIn(-100, 100)) }
    fun setHue(v: Int) { if (!destroyed) mpv?.setPropertyInt("hue", v.coerceIn(-100, 100)) }
    fun resetEqualizer() {
        setBrightness(0); setContrast(0); setSaturation(0); setGamma(0); setHue(0)
    }

    fun setAbLoopA() {
        if (!destroyed) mpv?.setPropertyDouble("ab-loop-a", getTimePosSeconds())
    }
    fun setAbLoopB() {
        if (!destroyed) mpv?.setPropertyDouble("ab-loop-b", getTimePosSeconds())
    }
    fun clearAbLoop() {
        if (!destroyed) {
            mpv?.setPropertyString("ab-loop-a", "no")
            mpv?.setPropertyString("ab-loop-b", "no")
        }
    }

    fun setAspectMode(mode: String) {
        if (destroyed) return
        when (mode) {
            "Fit" -> {
                mpv?.setPropertyString("video-aspect-override", "-1")
                mpv?.setPropertyDouble("panscan", 0.0)
                mpv?.setPropertyString("keepaspect", "yes")
            }
            "Fill" -> {
                mpv?.setPropertyString("video-aspect-override", "-1")
                mpv?.setPropertyDouble("panscan", 1.0)
                mpv?.setPropertyString("keepaspect", "yes")
            }
            "Stretch" -> {
                mpv?.setPropertyDouble("panscan", 0.0)
                mpv?.setPropertyString("keepaspect", "no")
            }
            "16:9" -> {
                mpv?.setPropertyDouble("panscan", 0.0)
                mpv?.setPropertyString("keepaspect", "yes")
                mpv?.setPropertyString("video-aspect-override", "16:9")
            }
            "4:3" -> {
                mpv?.setPropertyDouble("panscan", 0.0)
                mpv?.setPropertyString("keepaspect", "yes")
                mpv?.setPropertyString("video-aspect-override", "4:3")
            }
            "21:9" -> {
                mpv?.setPropertyDouble("panscan", 0.0)
                mpv?.setPropertyString("keepaspect", "yes")
                mpv?.setPropertyString("video-aspect-override", "21:9")
            }
        }
    }

    fun getTracks(trackType: String): List<MpvTrack> {
        val instance = mpv ?: return emptyList()
        if (destroyed) return emptyList()
        val count = instance.getPropertyInt("track-list/count") ?: 0
        val result = mutableListOf<MpvTrack>()
        for (i in 0 until count) {
            val type = instance.getPropertyString("track-list/$i/type") ?: continue
            if (type == trackType) {
                result.add(
                    MpvTrack(
                        id = instance.getPropertyInt("track-list/$i/id") ?: continue,
                        type = type,
                        title = instance.getPropertyString("track-list/$i/title").orEmpty(),
                        lang = instance.getPropertyString("track-list/$i/lang").orEmpty(),
                        codec = instance.getPropertyString("track-list/$i/codec").orEmpty(),
                        channels = instance.getPropertyInt("track-list/$i/demux-channel-count") ?: 0,
                        selected = instance.getPropertyBoolean("track-list/$i/selected") ?: false
                    )
                )
            }
        }
        return result
    }

    fun selectAudioTrack(trackId: Int) {
        if (destroyed) return
        if (trackId <= 0) mpv?.setPropertyString("aid", "no")
        else mpv?.setPropertyInt("aid", trackId)
    }

    fun getChapters(): List<MpvChapter> {
        val instance = mpv ?: return emptyList()
        if (destroyed) return emptyList()
        val count = instance.getPropertyInt("chapter-list/count") ?: 0
        val out = mutableListOf<MpvChapter>()
        for (i in 0 until count) {
            out.add(
                MpvChapter(
                    index = i,
                    title = instance.getPropertyString("chapter-list/$i/title") ?: "Chapter ${i + 1}",
                    timeSec = instance.getPropertyDouble("chapter-list/$i/time") ?: 0.0
                )
            )
        }
        return out
    }

    fun jumpToChapter(index: Int) { if (!destroyed) mpv?.setPropertyInt("chapter", index) }

    fun getStats(): PlaybackStats {
        val instance = mpv ?: return PlaybackStats()
        if (destroyed) return PlaybackStats()
        val w = instance.getPropertyInt("width") ?: 0
        val h = instance.getPropertyInt("height") ?: 0
        val fpsRaw = instance.getPropertyDouble("estimated-vf-fps") ?: 0.0
        val brRaw = instance.getPropertyDouble("video-bitrate") ?: 0.0
        val cacheRaw = instance.getPropertyDouble("demuxer-cache-duration") ?: 0.0
        val primaries = instance.getPropertyString("video-params/primaries").orEmpty()
        val gamma = instance.getPropertyString("video-params/gamma").orEmpty()
        val chCount = instance.getPropertyInt("audio-params/channel-count") ?: 0
        return PlaybackStats(
            videoCodec = instance.getPropertyString("video-codec") ?: "-",
            resolution = if (w > 0 && h > 0) "${w}x${h}" else "-",
            fps = if (fpsRaw > 0.0) String.format(Locale.US, "%.2f fps", fpsRaw) else "-",
            hwdecActive = instance.getPropertyString("hwdec-current") ?: "software",
            droppedFrames = instance.getPropertyInt("frame-drop-count") ?: 0,
            audioCodec = instance.getPropertyString("audio-codec") ?: "-",
            audioChannels = if (chCount > 0) "${chCount} ch" else "-",
            cacheSeconds = String.format(Locale.US, "%.1f s", cacheRaw),
            colorInfo = listOf(primaries, gamma).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" },
            bitrateMbps = if (brRaw > 0.0) String.format(Locale.US, "%.2f Mbps", brRaw / 1_000_000.0) else "-"
        )
    }

    /**
     * Clipping-safe Audio EQ presets: includes -3dB headroom + soft alimiter so EQ boosts
     * never produce harsh static or crackling on mobile speakers.
     */
    fun applyAudioEqPreset(preset: String, nightMode: Boolean = false, force: Boolean = false) {
        val instance = mpv ?: return
        if (destroyed) return
        val key = "$preset|$nightMode"
        if (!force && key == lastAppliedAudioKey) return
        lastAppliedAudioKey = key

        val filters = mutableListOf<String>()
        when (preset) {
            "Bass Boost" -> filters += "lavfi=[volume=-3dB,equalizer=f=65:width_type=o:width=2:g=5,equalizer=f=140:width_type=o:width=2:g=2.5,alimiter=limit=0.95]"
            "Vocal Clarity" -> filters += "lavfi=[volume=-2dB,highpass=f=150,equalizer=f=2200:width_type=o:width=1.5:g=4,alimiter=limit=0.95]"
            "Cinema" -> filters += "lavfi=[volume=-3dB,equalizer=f=70:width_type=o:width=2:g=3.5,equalizer=f=3000:width_type=o:width=1.5:g=2.5,dynaudnorm=f=200:g=15,alimiter=limit=0.95]"
            "Treble Boost" -> filters += "lavfi=[volume=-2dB,equalizer=f=6000:width_type=o:width=2:g=4,equalizer=f=12000:width_type=o:width=2:g=3,alimiter=limit=0.95]"
            "Night Mode" -> filters += "lavfi=[dynaudnorm=f=150:g=15,alimiter=limit=0.92]"
        }
        if (nightMode && preset != "Night Mode" && preset != "Cinema") {
            filters += "lavfi=[dynaudnorm=f=150:g=15,alimiter=limit=0.92]"
        }
        runCatching { instance.setPropertyString("af", filters.joinToString(",")) }
    }

    fun applyColorPreset(preset: String): IntArray {
        val vals = when (preset) {
            "Cinema Warm" -> intArrayOf(2, 8, 12, -3)
            "Vivid" -> intArrayOf(4, 14, 24, 2)
            "Night Dim" -> intArrayOf(-12, 6, -5, -8)
            "Noir B&W" -> intArrayOf(0, 12, -100, 0)
            else -> intArrayOf(0, 0, 0, 0)
        }
        setBrightness(vals[0])
        setContrast(vals[1])
        setSaturation(vals[2])
        setGamma(vals[3])
        return vals
    }

    fun setLoopFile(enabled: Boolean) {
        if (!destroyed && lastAppliedLoop != enabled) {
            lastAppliedLoop = enabled
            runCatching { mpv?.setPropertyString("loop-file", if (enabled) "inf" else "no") }
        }
    }

    fun stepFrameForward() {
        if (!destroyed) runCatching { mpv?.command(arrayOf("frame-step")) }
    }

    fun stepFrameBackward() {
        if (!destroyed) runCatching { mpv?.command(arrayOf("frame-back-step")) }
    }

    fun captureScreenshot(): File? {
        val instance = mpv ?: return null
        if (destroyed) return null
        return runCatching {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.cacheDir
            val outDir = File(baseDir, "UniPlayer").apply { mkdirs() }
            val outFile = File(outDir, "UniPlayer_${System.currentTimeMillis()}.png")
            instance.command(arrayOf("screenshot-to-file", outFile.absolutePath, "subtitles"))
            outFile
        }.getOrNull()
    }

    fun destroy() {
        destroyed = true
        MpvSubtitleManager.cancelPendingRefresh()
        mpv?.destroy()
        mpv = null
    }
}
