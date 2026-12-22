package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TasbihState
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.SuccessGreen

@Composable
fun TasbihScreen(
    state: TasbihState,
    phrases: List<String>,
    onIncrement: () -> Unit,
    onSelectPhrase: (String) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onResetAndSave: () -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val noor = LocalNoorColors.current
    val targets = listOf(33, 99, 100, 1000)
    val rawProgress = if (state.target > 0) (state.count.toFloat() / state.target).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 260f),
        label = "tasbih_progress"
    )
    val isComplete = state.target > 0 && state.count >= state.target
    val pulseScale = remember { Animatable(1f) }
    val ringPulseScale = remember { Animatable(1f) }
    LaunchedEffect(state.count) {
        if (state.count > 0) {
            pulseScale.snapTo(1.16f)
            pulseScale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 440f))
        }
    }
    LaunchedEffect(state.count) {
        if (state.count > 0) {
            ringPulseScale.snapTo(0.955f)
            ringPulseScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 360f))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "المسبحة الإلكترونية",
            subtitle = "إجمالي التسبيحات المحفوظة: ${state.totalLifetime}",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dhikr selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                phrases.forEach { phrase ->
                    FilterChip(
                        selected = state.phrase == phrase,
                        onClick = { onSelectPhrase(phrase) },
                        label = { Text(phrase, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldDeep
                        ),
                        modifier = Modifier.testTag("tasbih_phrase_chip")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target Selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الهدف:", style = MaterialTheme.typography.labelLarge, color = noor.goldBorder)
                targets.forEach { target ->
                    FilterChip(
                        selected = state.target == target,
                        onClick = { onSelectTarget(target) },
                        label = { Text("$target") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldMid,
                            selectedLabelColor = GoldBright
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Active Dhikr Banner
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, noor.goldBorder.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.phrase,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (noor.isDark) GoldBright else MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Interactive Circular Tasbih Counter
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onIncrement
                    )
                    .testTag("tasbih_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    drawCircle(
                        color = GoldPrimary.copy(alpha = 0.16f),
                        style = Stroke(width = strokeWidth)
                    )
                    drawArc(
                        color = if (isComplete) SuccessGreen else GoldBright,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .scale(ringPulseScale.value)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(EmeraldMid, EmeraldDeep))
                        )
                        .border(2.2.dp, GoldPrimary, CircleShape)
                        .clickable(onClick = onIncrement),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.count.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 58.sp,
                                color = if (isComplete) SuccessGreen else GoldBright,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.scale(pulseScale.value)
                        )
                        Text(
                            text = if (isComplete) "أحسنت • اكتمل الهدف" else "اضغط للتسبيح",
                            style = MaterialTheme.typography.labelMedium,
                            color = CreamSoft
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${state.count} / ${state.target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onResetAndSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = EmeraldDeep
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbih_save_reset_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Text("  حفظ وإعادة", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenHistory,
                    border = BorderStroke(1.2.dp, noor.goldBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbih_history_button")
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = noor.goldBorder)
                    Text("  سجل التسبيحات", color = noor.goldBorder, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
