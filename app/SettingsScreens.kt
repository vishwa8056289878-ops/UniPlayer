package com.neonglass.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SettingsTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

private val SETTINGS_TABS = listOf(
    SettingsTabItem("library", "Library", Icons.Default.VideoLibrary),
    SettingsTabItem("video", "4K Decoder", Icons.Default.PlayArrow),
    SettingsTabItem("enhancer", "Enhancer", Icons.Default.AutoAwesome),
    SettingsTabItem("audio", "Audio & EQ", Icons.Default.GraphicEq),
    SettingsTabItem("subtitles", "Subtitles & SDH", Icons.Default.Subtitles),
    SettingsTabItem("gestures", "Gestures", Icons.Default.Gesture),
    SettingsTabItem("universal", "Universal", Icons.Default.Memory),
    SettingsTabItem("developer", "mpv.conf", Icons.Default.Code),
    SettingsTabItem("about", "About", Icons.Default.Info)
)

@Composable
fun SettingsRootScreen(
    settings: AppSettings,
    allFolderNames: List<String>,
    initialTab: String = "library",
    isOverlayWindow: Boolean = false,
    onUpdateSettings: (AppSettings) -> Unit,
    onForceRescan: () -> Unit,
    onApplyMpvConf: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isOverlayWindow) Color(0xCC000000) else Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(if (isOverlayWindow) 12.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Floating Monochrome Glass Window Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .neonGlassCard(24)
                .clickable(enabled = false) {}
                .padding(14.dp)
        ) {
            // Window Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlassPill(PureWhite)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Tune, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "UNIPLAYER SETTINGS",
                            color = PureWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isOverlayWindow) "Live Player Window • Changes apply immediately" else "Tabbed Control Center",
                            color = SlateMuted,
                            fontSize = 10.5.sp
                        )
                    }
                }
                IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Close, "Close Window", tint = PureWhite)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Scrollable Glass Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SETTINGS_TABS.forEach { tab ->
                    val selected = activeTab == tab.id
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) PureWhite else Color(0xB8141414))
                            .border(
                                width = 1.dp,
                                color = if (selected) PureWhite else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { activeTab = tab.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = null,
                            tint = if (selected) ObsidianBlack else SilverMist,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            color = if (selected) ObsidianBlack else PureWhite,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            Spacer(modifier = Modifier.height(10.dp))

            // Active Tab Content Pane
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    "library" -> {
                        SectionLabel("Playback & Library Behavior")
                        SettingsSwitchRow(Icons.Default.Check, "Mark last played media", "Highlight last played video & folder", settings.markLastPlayed) {
                            onUpdateSettings(settings.copy(markLastPlayed = it))
                        }
                        SettingsSwitchRow(Icons.Default.PlayCircleOutline, "Floating play button", "Show quick resume FAB on home screen", settings.showFloatingPlayButton) {
                            onUpdateSettings(settings.copy(showFloatingPlayButton = it))
                        }
                        SettingsSwitchRow(Icons.Default.RestartAlt, "Resume playback", "Continue videos from last watched time", settings.resumePlayback) {
                            onUpdateSettings(settings.copy(resumePlayback = it))
                        }
                        SettingsSwitchRow(Icons.Default.SkipNext, "Auto-play next video", "Automatically play the next video in the folder", settings.autoPlayNext) {
                            onUpdateSettings(settings.copy(autoPlayNext = it))
                        }
                        SettingsSwitchRow(Icons.Default.RepeatOne, "Loop single video", "Repeat the current video continuously", settings.loopSingleVideo) {
                            onUpdateSettings(settings.copy(loopSingleVideo = it))
                        }
                        SettingsSwitchRow(Icons.Default.Headphones, "Background audio playback", "Keep audio playing when minimizing without PiP", settings.backgroundAudioPlay) {
                            onUpdateSettings(settings.copy(backgroundAudioPlay = it))
                        }
                        SettingsSwitchRow(Icons.Default.Layers, "Grid view", "Show 2-column thumbnail grid", settings.gridLayout) {
                            onUpdateSettings(settings.copy(gridLayout = it))
                        }

                        SectionLabel("Scan & Folders")
                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp)) {
                            Text("Manage folders", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Tap a folder to hide or show it in the library", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (allFolderNames.isEmpty()) {
                                Text("No folders scanned yet.", color = Color.Gray, fontSize = 12.sp)
                            } else {
                                allFolderNames.forEach { folder ->
                                    val hidden = folder in settings.excludedFolders
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            val updated = if (hidden) settings.excludedFolders - folder else settings.excludedFolders + folder
                                            onUpdateSettings(settings.copy(excludedFolders = updated))
                                        }.padding(vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(folder, color = if (hidden) Color.Gray else Color.White, fontSize = 14.sp)
                                        Text(if (hidden) "Hidden" else "Visible", color = if (hidden) SlateMuted else PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().neonGlassCard(14).clickable { onForceRescan() }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, null, tint = PureWhite)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Force rescan storage", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Re-index all video folders on device", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                            }
                        }
                    }

                    "video" -> {
                        SectionLabel("4K Performance Presets (Redmi Note 13 5G & Universal)")
                        PRESET_OPTIONS.forEach { preset ->
                            val active = settings.activePreset == preset
                            Row(
                                modifier = Modifier.fillMaxWidth().neonGlassCard(14).clickable {
                                    val updated = when (preset) {
                                        PRESET_ULTRA_QUALITY -> settings.copy(activePreset = preset, hwDecMode = "mediacodec-copy", casSharpen = true, clarityBoost = true, debandEnabled = true, videoScaler = "spline36", cacheSize = "220MiB")
                                        PRESET_ULTRA_CACHE -> settings.copy(activePreset = preset, hwDecMode = "mediacodec-copy", toneMapping = "hable", cacheSize = "512MiB", backCacheSize = "120MiB")
                                        PRESET_CPU_FALLBACK -> settings.copy(activePreset = preset, hwDecMode = "no", frameDrop = "decoder+vo", cacheSize = "150MiB", backCacheSize = "50MiB")
                                        else -> settings.copy(activePreset = preset, hwDecMode = "mediacodec", toneMapping = "bt.2446a", videoScaler = "bilinear", casSharpen = false, clarityBoost = false, denoiseClean = false, debandEnabled = false, motionInterpolation = false, cacheSize = "150MiB", backCacheSize = "55MiB")
                                    }
                                    onUpdateSettings(updated)
                                }.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(preset, color = if (active) PureWhite else SilverMist, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (active) Icon(Icons.Default.Check, null, tint = PureWhite)
                            }
                        }

                        SectionLabel("Manual Decoder Options")
                        CycleSettingCard("Hardware Decode (hwdec)", settings.hwDecMode, HWDEC_OPTIONS) {
                            onUpdateSettings(settings.copy(hwDecMode = it))
                        }
                        CycleSettingCard("Video Output (vo, on next launch)", settings.voMode, listOf("gpu", "gpu-next")) {
                            onUpdateSettings(settings.copy(voMode = it))
                        }
                        CycleSettingCard("HDR Tone Mapping", settings.toneMapping, listOf("bt.2446a", "hable", "reinhard", "mobius", "clip")) {
                            onUpdateSettings(settings.copy(toneMapping = it))
                        }
                        CycleSettingCard("Frame Drop", settings.frameDrop, listOf("decoder+vo", "vo", "decoder", "no")) {
                            onUpdateSettings(settings.copy(frameDrop = it))
                        }
                        CycleSettingCard("Forward Cache", settings.cacheSize, listOf("96MiB", "150MiB", "220MiB", "320MiB", "512MiB")) {
                            onUpdateSettings(settings.copy(cacheSize = it))
                        }
                        SettingsSwitchRow(Icons.Default.ScreenRotation, "Auto-landscape on play", "Rotate player into landscape automatically", settings.autoLandscape) {
                            onUpdateSettings(settings.copy(autoLandscape = it))
                        }
                        SettingsSwitchRow(Icons.Default.PictureInPictureAlt, "Auto Picture-in-Picture", "Enter mini player when pressing Home", settings.autoPip) {
                            onUpdateSettings(settings.copy(autoPip = it))
                        }
                        SettingsSwitchRow(Icons.Default.BrightnessHigh, "Keep screen on", "Prevent sleep during video playback", settings.keepScreenOn) {
                            onUpdateSettings(settings.copy(keepScreenOn = it))
                        }
                    }

                    "enhancer" -> {
                        SectionLabel("Color & Picture Profile")
                        CycleSettingCard("Video Color Preset", settings.colorPreset, COLOR_PRESETS) {
                            onUpdateSettings(settings.copy(colorPreset = it))
                        }

                        SectionLabel("GPU GLSL Video Quality Enhancers")
                        SettingsSwitchRow(Icons.Default.AutoFixHigh, "CAS Detail Sharpen", "Contrast Adaptive Sharpening without halos", settings.casSharpen) {
                            onUpdateSettings(settings.copy(casSharpen = it))
                        }
                        SettingsSwitchRow(Icons.Default.AutoAwesome, "Local Clarity Boost", "Enhances micro-contrast and crispness", settings.clarityBoost) {
                            onUpdateSettings(settings.copy(clarityBoost = it))
                        }
                        SettingsSwitchRow(Icons.Default.BlurOff, "Fast Bilateral Denoise", "Reduces compression noise while preserving edges", settings.denoiseClean) {
                            onUpdateSettings(settings.copy(denoiseClean = it))
                        }
                        SettingsSwitchRow(Icons.Default.Gradient, "Debanding Filter", "Removes color banding in dark scenes & anime", settings.debandEnabled) {
                            onUpdateSettings(settings.copy(debandEnabled = it))
                        }
                        SettingsSwitchRow(Icons.Default.SlowMotionVideo, "Smooth Motion Interpolation", "Temporal frame interpolation (tscale=oversample)", settings.motionInterpolation) {
                            onUpdateSettings(settings.copy(motionInterpolation = it))
                        }
                        CycleSettingCard("GPU Upscaler", settings.videoScaler, SCALER_OPTIONS) {
                            onUpdateSettings(settings.copy(videoScaler = it))
                        }
                        SliderSettingCard("MPV Sharpness Boost", "${"%.2f".format(settings.sharpnessLevel)}", settings.sharpnessLevel, 0.0f..1.5f) {
                            onUpdateSettings(settings.copy(sharpnessLevel = it))
                        }
                    }

                    "audio" -> {
                        SectionLabel("Audio Equalizer & Clarity")
                        CycleSettingCard("Audio EQ Preset", settings.audioEqPreset, AUDIO_EQ_PRESETS) {
                            onUpdateSettings(settings.copy(audioEqPreset = it))
                        }
                        SettingsSwitchRow(Icons.Default.GraphicEq, "Night Mode Dynamic Audio", "Normalizes loud explosions & quiet dialogue", settings.nightModeAudio) {
                            onUpdateSettings(settings.copy(nightModeAudio = it))
                        }
                        SettingsSwitchRow(Icons.Default.VolumeUp, "Stereo Downmix (5.1 → 2.0)", "Boosts dialogue clarity on phone speakers", settings.stereoDownmix) {
                            onUpdateSettings(settings.copy(stereoDownmix = it))
                        }
                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp)) {
                            Text("Max Volume Boost: ${settings.maxVolumeBoost}%", color = Color.White, fontWeight = FontWeight.Bold)
                            Slider(
                                value = settings.maxVolumeBoost.toFloat(),
                                onValueChange = { onUpdateSettings(settings.copy(maxVolumeBoost = it.toInt())) },
                                valueRange = 100f..200f
                            )
                        }
                    }

                    "subtitles" -> {
                        SectionLabel("Live Subtitle Preview")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neonGlassCard(14)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val bgColor = when (settings.subBgMode) {
                                "Black" -> Color(0xE6000000)
                                "Translucent" -> Color(0x80000000)
                                else -> Color.Transparent
                            }
                            Box(
                                modifier = Modifier
                                    .background(bgColor, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "தமிழ் துணைத்தலைப்பு மாதிரி\n[SDH] Crisp bold readable subtitle",
                                    color = parseHexColor(settings.subColorHex),
                                    fontSize = (settings.subFontSize / 2.6f).coerceIn(13f, 28f).sp,
                                    lineHeight = (settings.subFontSize / 2.0f).coerceIn(18f, 38f).sp,
                                    letterSpacing = (settings.subSpacing * 0.55f).sp,
                                    fontWeight = if (settings.subBold) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = Color.Black,
                                            offset = Offset(2f, 2f),
                                            blurRadius = (settings.subBorderSize * 1.8f).coerceAtLeast(2f)
                                        )
                                    )
                                )
                            }
                        }

                        CycleSettingCard("SDH Subtitle Mode", settings.sdhMode, SDH_MODE_OPTIONS) {
                            onUpdateSettings(settings.copy(sdhMode = it))
                        }
                        SettingsSwitchRow(Icons.Default.Hearing, "Auto-select SDH Subtitles", "Automatically enable SDH tracks instead of skipping them", settings.autoSelectSdh) {
                            onUpdateSettings(settings.copy(autoSelectSdh = it))
                        }
                        SettingsSwitchRow(Icons.Default.FormatBold, "Bold text (fixes thin letters)", "Forces heavier stroke for Tamil & English", settings.subBold) {
                            onUpdateSettings(settings.copy(subBold = it))
                        }
                        SliderSettingCard("Font Size (mpv)", "${settings.subFontSize}", settings.subFontSize.toFloat(), 24f..86f) {
                            onUpdateSettings(settings.copy(subFontSize = it.toInt()))
                        }
                        SliderSettingCard("Letter Spacing (0.0 for Tamil)", "${"%.1f".format(settings.subSpacing)}", settings.subSpacing, 0f..6f) {
                            onUpdateSettings(settings.copy(subSpacing = it))
                        }
                        SliderSettingCard("Outline / Border Thickness", "${"%.1f".format(settings.subBorderSize)}", settings.subBorderSize, 0f..6f) {
                            onUpdateSettings(settings.copy(subBorderSize = it))
                        }
                        SliderSettingCard("Shadow Depth", "${"%.1f".format(settings.subShadowOffset)}", settings.subShadowOffset, 0f..4f) {
                            onUpdateSettings(settings.copy(subShadowOffset = it))
                        }
                        SliderSettingCard("Vertical Margin", "${settings.subMarginY}", settings.subMarginY.toFloat(), 12f..110f) {
                            onUpdateSettings(settings.copy(subMarginY = it.toInt()))
                        }

                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp)) {
                            Text("Subtitle Colour", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                SUB_COLOR_OPTIONS.forEach { (_, hex) ->
                                    val selected = settings.subColorHex == hex
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(hex))
                                            .border(if (selected) 3.dp else 1.dp, if (selected) PureWhite else Color.Gray, CircleShape)
                                            .clickable { onUpdateSettings(settings.copy(subColorHex = hex)) }
                                    )
                                }
                            }
                        }

                        CycleSettingCard("Font Family", settings.subFontFamily, SUB_FONT_OPTIONS) {
                            onUpdateSettings(settings.copy(subFontFamily = it))
                        }
                        CycleSettingCard("Background Box", settings.subBgMode, listOf("None", "Translucent", "Black")) {
                            onUpdateSettings(settings.copy(subBgMode = it))
                        }
                        CycleSettingCard("ASS Style Override", settings.subAssOverride, ASS_OVERRIDE_OPTIONS) {
                            onUpdateSettings(settings.copy(subAssOverride = it))
                        }
                        SettingsSwitchRow(Icons.Default.Subtitles, "Use MKV embedded fonts", "Disable to keep crisp bold styling", settings.embeddedFonts) {
                            onUpdateSettings(settings.copy(embeddedFonts = it))
                        }
                        CycleSettingCard("Subtitle Encoding", settings.subCodepage, listOf("auto", "utf-8", "cp1252")) {
                            onUpdateSettings(settings.copy(subCodepage = it))
                        }
                        OutlinedButton(
                            onClick = {
                                onUpdateSettings(
                                    settings.copy(
                                        subFontFamily = "Noto Sans",
                                        subFontSize = 56,
                                        subBold = true,
                                        subSpacing = 1.8f,
                                        subBorderSize = 3.0f,
                                        subShadowOffset = 1.8f,
                                        subMarginY = 36,
                                        subColorHex = "#FFFFFFFF",
                                        subBgMode = "None",
                                        subAssOverride = "strip",
                                        embeddedFonts = false,
                                        sdhMode = SDH_SHOW_FULL,
                                        autoSelectSdh = true
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset Subtitle & SDH Defaults", color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }

                    "gestures" -> {
                        SectionLabel("Player Touch Controls")
                        SettingsSwitchRow(Icons.Default.Gesture, "Enable Swipe Gestures", "Left = Brightness, Right = Volume, Horizontal = Seek", settings.swipeGesturesEnabled) {
                            onUpdateSettings(settings.copy(swipeGesturesEnabled = it))
                        }
                        SettingsSwitchRow(Icons.Default.FastForward, "Long-Press 2x Speed Boost", "Hold anywhere on screen to temporarily play at 2.0x", settings.longPress2xSpeed) {
                            onUpdateSettings(settings.copy(longPress2xSpeed = it))
                        }
                        CycleSettingCard("Double-Tap Seek Seconds", "${settings.doubleTapSeekSec}s", listOf("5", "10", "15", "30")) {
                            onUpdateSettings(settings.copy(doubleTapSeekSec = it.toInt()))
                        }
                    }

                    "universal" -> {
                        val primaryAbi = remember { UniversalDeviceOptimizer.getPrimaryAbi() }
                        val allAbis = remember { UniversalDeviceOptimizer.getSupportedAbisSummary() }
                        val ramMb = remember { UniversalDeviceOptimizer.getTotalRamMb(context) }
                        val score = remember { UniversalDeviceOptimizer.getDeviceScore(context) }
                        val recCache = remember { UniversalDeviceOptimizer.recommendedCacheSize(context) }
                        val recQueue = remember { UniversalDeviceOptimizer.recommendedVdQueueSize(context) }
                        val recThreads = remember { UniversalDeviceOptimizer.recommendedLavcThreads() }

                        SectionLabel("Universal Device Telemetry (C/C++ Native Core)")
                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Primary Architecture: $primaryAbi", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text("Supported ABIs: $allAbis", color = SilverMist, fontSize = 12.sp)
                            Text("Device RAM: ${ramMb} MB • Cache: $recCache • VD Queue: $recQueue", color = SilverMist, fontSize = 12.sp)
                            Text("4K HEVC All-Bit Decoder Threads: $recThreads • 64-bit: ${UniversalDeviceOptimizer.is64BitDevice()}", color = SilverMist, fontSize = 12.sp)
                            Text("Native C/C++ Performance Score: ${"%.1f".format(score)} / 100", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        }

                        SettingsSwitchRow(Icons.Default.Memory, "Auto-Optimize for Device", "Auto-scales demuxer cache & decoder to phone RAM/ABI", settings.autoOptimizeDevice) {
                            onUpdateSettings(settings.copy(autoOptimizeDevice = it))
                        }
                        SectionLabel("Intro Motion & Sound")
                        SettingsSwitchRow(Icons.Default.Animation, "Show Intro Motion on Launch", "Displays animated UniPlayer logo splash", settings.introMotionEnabled) {
                            onUpdateSettings(settings.copy(introMotionEnabled = it))
                        }
                        SettingsSwitchRow(Icons.Default.VolumeUp, "Play Intro Sound", "Plays astral sweep audio during intro motion", settings.introSoundEnabled) {
                            onUpdateSettings(settings.copy(introSoundEnabled = it))
                        }
                    }

                    "developer" -> {
                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Global mpv.conf", color = PureWhite, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = settings.customMpvConf,
                                onValueChange = { onUpdateSettings(settings.copy(customMpvConf = it)) },
                                modifier = Modifier.fillMaxWidth().height(220.dp),
                                textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 12.sp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        onUpdateSettings(settings.copy(customMpvConf = DEFAULT_MPV_CONF))
                                        onApplyMpvConf(DEFAULT_MPV_CONF)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Reset", color = PureWhite) }
                                Button(
                                    onClick = { onApplyMpvConf(settings.customMpvConf) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Apply & Save", color = Color.Black, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }

                    "about" -> {
                        Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("UniPlayer Universal v6.0 (Lag-Free 4K + SDH)", color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("All-Phone Universal Architecture: arm64-v8a, armeabi-v7a, x86, x86_64", color = SilverMist, fontSize = 12.5.sp)
                            Text("Polyglot Engine: Kotlin + Java + C/C++ (JNI) + GLSL Shaders + Lua + libmpv + FFmpeg + libass", color = Color.White.copy(alpha = 0.85f), fontSize = 12.5.sp)
                            Text("Features: Tabbed Settings Window, 4K HEVC All-Bit, Full SDH Support, GPU Quality Enhancers, Audio EQ, Sleep Timer, Frame Step, Screenshots, 2x Hold Boost & Stream History.", color = SilverMist, fontSize = 12.sp)
                            Text("Created by Vishwa J", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp, top = 4.dp))
}

@Composable
private fun SettingsSwitchRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.85f))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CycleSettingCard(label: String, currentValue: String, options: List<String>, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().neonGlassCard(14).clickable {
            val next = options[(options.indexOf(currentValue).coerceAtLeast(0) + 1) % options.size]
            onSelect(next)
        }.padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(currentValue, color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SliderSettingCard(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().neonGlassCard(14).padding(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(valueText, color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
