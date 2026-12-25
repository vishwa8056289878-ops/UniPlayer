package com.neonglass.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

// Pure Monochrome Glass Palette (Black / White / Silver Glass Only - Zero Neon Colors)
val ObsidianBlack = Color(0xFF000000)
val GlassSurfaceDark = Color(0xCC0A0A0A)
val GlassSurfaceLight = Color(0x22FFFFFF)
val PureWhite = Color(0xFFFFFFFF)
val SilverMist = Color(0xFFD4D4D8)
val SlateMuted = Color(0xFF9E9EA8)

// Remapped aliases so all existing components render in pure monochrome glass
val NeonCyan = PureWhite
val NeonMagenta = SilverMist
val NeonGreen = PureWhite
val GlassDark = GlassSurfaceDark

val GlassBorderBrush = Brush.linearGradient(
    listOf(
        Color.White.copy(alpha = 0.42f),
        Color.White.copy(alpha = 0.12f),
        Color.White.copy(alpha = 0.28f)
    )
)

fun Modifier.neonGlassCard(cornerRadius: Int = 20): Modifier = this
    .clip(RoundedCornerShape(cornerRadius.dp))
    .background(
        Brush.verticalGradient(
            listOf(
                Color(0xD9171717),
                Color(0xE8080808)
            )
        )
    )
    .border(
        width = 1.dp,
        brush = GlassBorderBrush,
        shape = RoundedCornerShape(cornerRadius.dp)
    )

fun Modifier.neonGlassPill(borderColor: Color = PureWhite): Modifier = this
    .clip(RoundedCornerShape(14.dp))
    .background(Color(0xB8141414))
    .border(1.dp, borderColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))

@Composable
fun Modifier.dynamicGlassScale(active: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.03f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "glassScale"
    )
    return this.graphicsLayer(scaleX = scale, scaleY = scale)
}

fun parseHexColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(PureWhite)
