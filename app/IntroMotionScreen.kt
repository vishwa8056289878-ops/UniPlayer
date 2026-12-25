package com.neonglass.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun IntroMotionScreen(
    soundEnabled: Boolean = true,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val audio = remember { IntroAudioController() }

    val logoScale = remember { Animatable(0.62f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.55f) }
    val ringAlpha = remember { Animatable(0.75f) }
    val textAlpha = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        onDispose { audio.release() }
    }

    LaunchedEffect(Unit) {
        audio.playIntro(context, soundEnabled)
        logoAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        logoScale.animateTo(1.05f, spring(dampingRatio = 0.55f, stiffness = 260f))
        logoScale.animateTo(1.0f, tween(220))
    }

    LaunchedEffect(Unit) {
        ringScale.animateTo(2.45f, tween(1350, easing = FastOutSlowInEasing))
        ringAlpha.animateTo(0f, tween(600))
    }

    LaunchedEffect(Unit) {
        delay(320)
        textAlpha.animateTo(1f, tween(520))
        delay(1450)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1C1C1C), Color(0xFF000000))
                )
            )
            .clickable { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(164.dp)
                .scale(ringScale.value)
                .alpha(ringAlpha.value)
                .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .neonGlassCard(34)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.uniplayer_logo),
                    contentDescription = "UniPlayer Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(textAlpha.value)
            ) {
                Text(
                    text = "UNIPLAYER",
                    color = PureWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ALL PHONE UNIVERSAL • GLASS MPV ENGINE",
                    color = SlateMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
