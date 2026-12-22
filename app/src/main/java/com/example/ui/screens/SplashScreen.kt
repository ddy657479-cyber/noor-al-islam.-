package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GoldAmbientParticles
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.goldShimmer
import com.example.ui.components.goldTitleBrush
import com.example.ui.components.rememberGentlePulse
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.EmeraldAbyss
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay

@Composable
fun NoorSplashScreen(
    onFinish: () -> Unit
) {
    val emblemAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.84f) }
    val textAlpha = remember { Animatable(0f) }
    val crescentPulse = rememberGentlePulse(minScale = 0.96f, maxScale = 1.05f, durationMs = 2000)

    LaunchedEffect(Unit) {
        emblemAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        emblemScale.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(220)
        textAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        delay(1200)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(EmeraldMid, EmeraldDeep, EmeraldVoid, EmeraldAbyss),
                    radius = 1200f
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinish
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Decorative Islamic geometric 8-point rosette watermark
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.11f)
        ) {
            val c = center
            val outer = size.minDimension * 0.44f
            for (angle in listOf(0f, 45f)) {
                rotate(degrees = angle, pivot = c) {
                    val side = outer * 1.15f
                    drawRect(
                        color = GoldLight,
                        topLeft = Offset(c.x - side / 2f, c.y - side / 2f),
                        size = androidx.compose.ui.geometry.Size(side, side),
                        style = Stroke(width = 2.2f)
                    )
                }
            }
            drawCircle(color = GoldPrimary, radius = outer * 0.72f, center = c, style = Stroke(width = 1.6f))
            drawCircle(color = GoldBright, radius = outer * 0.92f, center = c, style = Stroke(width = 1.2f))
        }

        // Twinkling ambient golden stars & particles
        GoldAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            isDark = true,
            particleCount = 26
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .scale(emblemScale.value)
                .alpha(emblemAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Crescent Emblem
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .scale(crescentPulse),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    // Soft radiant golden halo behind crescent
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                GoldBright.copy(alpha = 0.40f),
                                GoldPrimary.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = r * 1.15f
                        ),
                        radius = r * 1.15f,
                        center = center
                    )

                    // Outer crescent arc circle
                    drawCircle(
                        brush = Brush.linearGradient(listOf(GoldBright, GoldLight, GoldPrimary)),
                        radius = r * 0.56f,
                        center = Offset(center.x - r * 0.04f, center.y)
                    )
                    // Inner cutout matching emerald backdrop
                    drawCircle(
                        color = EmeraldMid,
                        radius = r * 0.45f,
                        center = Offset(center.x + r * 0.14f, center.y - r * 0.08f)
                    )

                    // Small twinkling 4-point star next to crescent
                    val sx = center.x + r * 0.30f
                    val sy = center.y - r * 0.16f
                    val sr = r * 0.15f
                    val star = Path().apply {
                        moveTo(sx, sy - sr)
                        lineTo(sx + sr * 0.28f, sy - sr * 0.28f)
                        lineTo(sx + sr, sy)
                        lineTo(sx + sr * 0.28f, sy + sr * 0.28f)
                        lineTo(sx, sy + sr)
                        lineTo(sx - sr * 0.28f, sy + sr * 0.28f)
                        lineTo(sx - sr, sy)
                        lineTo(sx - sr * 0.28f, sy - sr * 0.28f)
                        close()
                    }
                    drawPath(star, color = GoldBright)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Luxury shimmering gold title
            Text(
                text = "نور الإسلام",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    brush = goldTitleBrush(isDark = true),
                    shadow = Shadow(
                        color = Color(0x99000000),
                        offset = Offset(0f, 4f),
                        blurRadius = 16f
                    )
                ),
                maxLines = 1,
                modifier = Modifier.goldShimmer(durationMs = 2200)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.alpha(textAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "رحلتك اليومية إلى الطمأنينة",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CreamSoft,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldOrnamentalDivider(color = GoldBright)
            }
        }
    }
}
