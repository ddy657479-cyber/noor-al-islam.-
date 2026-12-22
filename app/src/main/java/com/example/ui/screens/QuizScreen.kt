package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.QuizData
import com.example.data.model.QuizCategory
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.SuccessGreen

@Composable
fun QuizScreen(
    totalXp: Int,
    levelPair: Pair<Int, String>,
    onQuizFinished: (String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val noor = LocalNoorColors.current
    var category by remember { mutableStateOf(QuizCategory.ALL) }
    var questions by remember(category) { mutableStateOf(QuizData.byCategory(category).take(6)) }
    var currentIndex by remember(category) { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember(category) { mutableIntStateOf(0) }
    var finished by remember(category) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "اختبر معلوماتك",
            subtitle = "المستوى ${levelPair.first}: ${levelPair.second} • $totalXp نقطة",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // XP & Level Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                    .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("المستوى ${levelPair.first} — ${levelPair.second}", color = GoldBright, style = MaterialTheme.typography.titleMedium)
                        Text("مجموع النقاط: $totalXp نقطة", color = CreamSoft, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(38.dp))
                }
            }

            // Category chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuizCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            category = cat
                            selectedOption = null
                        },
                        label = { Text(cat.titleArabic, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldDeep
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (finished) {
                LuxurySectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "ما شاء الله! أنهيت المسابقة",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmiriFontFamily),
                            color = noor.goldBorder
                        )
                        Text(
                            text = "نتيجتك: $score من ${questions.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "حصلت على +${score * 15} نقطة خبرة",
                            style = MaterialTheme.typography.titleSmall,
                            color = SuccessGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                questions = QuizData.byCategory(category).take(6)
                                currentIndex = 0
                                selectedOption = null
                                score = 0
                                finished = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = EmeraldDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("quiz_restart_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Text("  مسابقة جديدة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val q = questions[currentIndex]
                val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = GoldPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Text(
                    text = "السؤال ${currentIndex + 1} من ${questions.size} • النتيجة: $score",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LuxurySectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        q.options.forEachIndexed { idx, option ->
                            val answered = selectedOption != null
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == q.correctIndex

                            val borderColor = when {
                                answered && isCorrect -> SuccessGreen
                                answered && isSelected && !isCorrect -> RoseFavorite
                                else -> noor.goldBorder.copy(alpha = 0.5f)
                            }
                            val bgColor = when {
                                answered && isCorrect -> SuccessGreen.copy(alpha = 0.16f)
                                answered && isSelected && !isCorrect -> RoseFavorite.copy(alpha = 0.16f)
                                else -> Color.Transparent
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(1.4.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !answered) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) score++
                                    }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (answered && isCorrect) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = selectedOption != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    color = GoldPrimary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (currentIndex < questions.lastIndex) {
                                            currentIndex++
                                            selectedOption = null
                                        } else {
                                            finished = true
                                            onQuizFinished(category.titleArabic, score, questions.size)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldPrimary,
                                        contentColor = EmeraldDeep
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("quiz_next_button")
                                ) {
                                    Text(
                                        text = if (currentIndex < questions.lastIndex) "السؤال التالي" else "عرض النتيجة النهائية",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
