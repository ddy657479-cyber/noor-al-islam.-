package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luxury metallic gold gradient brush for primary headings and titles.
 */
fun goldTitleBrush(isDark: Boolean = true): Brush = if (isDark) {
    Brush.linearGradient(
        colors = listOf(GoldBright, GoldLight, GoldPrimary, GoldBright)
    )
} else {
    Brush.linearGradient(
        colors = listOf(GoldRich, GoldPrimary, GoldRich)
    )
}

/**
 * Adds a subtle luxury gold shimmer sweep across headers, icons, or featured cards.
 */
fun Modifier.goldShimmer(enabled: Boolean = true, durationMs: Int = 3800): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "gold_shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            val x = size.width * progress
            val brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    GoldBright.copy(alpha = 0.24f),
                    Color.Transparent
                ),
                start = Offset(x - size.width * 0.25f, 0f),
                end = Offset(x + size.width * 0.25f, size.height)
            )
            drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
        }
}

/**
 * Subtle breathing glow scale animation for celebratory icons and emblems.
 */
@Composable
fun rememberGentlePulse(
    minScale: Float = 0.96f,
    maxScale: Float = 1.04f,
    durationMs: Int = 1800
): Float {
    val transition = rememberInfiniteTransition(label = "gentle_pulse")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    return scale
}

/**
 * Soft glowing golden halo border drawn behind cards with minimal GPU overhead.
 */
fun Modifier.goldGlowBorder(
    cornerRadius: Dp = 18.dp,
    glowAlpha: Float = 0.26f,
    glowStroke: Dp = 6.dp
): Modifier = this.drawBehind {
    val radius = cornerRadius.toPx()
    drawRoundRect(
        color = GoldBright.copy(alpha = glowAlpha),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = glowStroke.toPx())
    )
    drawRoundRect(
        color = GoldPrimary.copy(alpha = glowAlpha * 0.55f),
        cornerRadius = CornerRadius(radius + 2.dp.toPx(), radius + 2.dp.toPx()),
        style = Stroke(width = (glowStroke * 1.45f).toPx())
    )
}

/**
 * Spring bounce + golden glow press feedback without consuming click events.
 */
fun Modifier.bounceClickScale(
    pressedScale: Float = 0.965f,
    glowCornerRadius: Dp = 18.dp
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "bounce_scale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.42f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 90 else 220),
        label = "press_glow"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawBehind {
            if (glowAlpha > 0.01f) {
                val r = glowCornerRadius.toPx()
                drawRoundRect(
                    color = GoldBright.copy(alpha = glowAlpha),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 7.dp.toPx())
                )
            }
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                isPressed = true
                waitForUpOrCancellation(pass = PointerEventPass.Initial)
                isPressed = false
            }
        }
}

/**
 * One-shot smooth fade + subtle slide-up reveal for staggered Home cards and list items.
 */
fun Modifier.staggeredFadeSlideIn(
    index: Int,
    stepDelayMs: Long = 45L,
    maxDelayMs: Long = 320L,
    offsetYPx: Float = 28f
): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val translation = remember { Animatable(offsetYPx) }
    LaunchedEffect(Unit) {
        val wait = (index * stepDelayMs).coerceAtMost(maxDelayMs)
        if (wait > 0L) delay(wait)
        alpha.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        val wait = (index * stepDelayMs).coerceAtMost(maxDelayMs)
        if (wait > 0L) delay(wait)
        translation.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 300f))
    }
    this.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = translation.value
    }
}

/**
 * Ultra-lightweight soft fade-in for Ayahs & Hadiths on first appearance (60fps friendly).
 */
fun Modifier.softContentFadeIn(durationMs: Int = 260): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(12f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        offsetY.animateTo(0f, tween(durationMs, easing = FastOutSlowInEasing))
    }
    this.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = offsetY.value
    }
}

private data class StarParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float,
    val drift: Float
)

/**
 * Ultra-low-power ambient twinkling golden stars & subtle drifting dust particles.
 * Uses a single Canvas and a single slow infinite animation for smooth 60fps performance.
 */
@Composable
fun GoldAmbientParticles(
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    particleCount: Int = 22
) {
    val particles = remember(particleCount) {
        List(particleCount) { idx ->
            val seed = (idx + 1) * 37
            StarParticle(
                xFrac = ((seed * 73) % 97) / 97f + 0.015f,
                yFrac = ((seed * 41) % 95) / 95f + 0.025f,
                radiusDp = 1.2f + (idx % 3) * 0.75f,
                phase = (idx * 0.9f) % (2f * PI.toFloat()),
                speed = 0.7f + (idx % 4) * 0.25f,
                drift = 4f + (idx % 3) * 3f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "ambient_gold_particles")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_clock"
    )

    val baseAlpha = if (isDark) 0.42f else 0.22f
    val starColor = if (isDark) GoldBright else GoldPrimary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val wave = sin(clock * p.speed + p.phase)
            val twinkle = 0.25f + 0.75f * ((wave + 1f) * 0.5f)
            val cx = w * p.xFrac + cos(clock + p.phase) * p.drift
            val cy = h * p.yFrac + wave * p.drift * 0.7f
            val r = p.radiusDp.dp.toPx()

            drawCircle(
                color = starColor.copy(alpha = baseAlpha * twinkle * 0.45f),
                radius = r * 2.4f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = starColor.copy(alpha = baseAlpha * twinkle),
                radius = r,
                center = Offset(cx, cy)
            )
        }
    }
}
