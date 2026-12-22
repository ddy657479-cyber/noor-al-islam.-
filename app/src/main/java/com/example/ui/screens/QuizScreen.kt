package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.quiz.QuizCatalog
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.components.bounceClickScale
import com.example.ui.components.goldShimmer
import com.example.ui.components.rememberGentlePulse
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.SuccessGreen

@Composable
fun QuizHubScreen(
    totalXp: Int,
    levelPair: Pair<Int, String>,
    bestScores: Map<String, Int>,
    onStartQuiz: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val noor = LocalNoorColors.current
    val completedCount = bestScores.values.count { it >= 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "اختبر معلوماتك",
            subtitle = "20 اختباراً • 200 سؤال إسلامي موثق",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Level & XP Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                        .border(1.6.dp, GoldPrimary, RoundedCornerShape(20.dp))
                        .goldShimmer()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المستوى ${levelPair.first} — ${levelPair.second}",
                                color = GoldBright,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "مجموع النقاط: $totalXp نقطة • مكتمل: $completedCount / ${QuizCatalog.allQuizzes.size}",
                                color = CreamSoft,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (completedCount.toFloat() / QuizCatalog.allQuizzes.size).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = GoldBright,
                                trackColor = EmeraldDeep.copy(alpha = 0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(44.dp))
                    }
                }
            }

            // 20 named quizzes in pairs (2 columns)
            val rows = QuizCatalog.allQuizzes.chunked(2)
            items(rows) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { quiz ->
                        val best = bestScores[quiz.id] ?: -1
                        LuxurySectionCard(
                            modifier = Modifier
                                .weight(1f)
                                .bounceClickScale()
                                .clickable { onStartQuiz(quiz.id) }
                                .testTag("quiz_card_${quiz.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(GoldPrimary.copy(alpha = 0.2f))
                                            .border(1.dp, noor.goldBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = quiz.number.toString(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = noor.goldBorder
                                        )
                                    }
                                    if (best >= 0) {
                                        Surface(
                                            color = if (best >= 7) SuccessGreen.copy(alpha = 0.2f) else GoldPrimary.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "$best/10",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (best >= 7) SuccessGreen else noor.goldBorder,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = noor.goldBorder.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                    }
                                }

                                Text(
                                    text = quiz.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    minLines = 2
                                )
                                Text(
                                    text = "${quiz.questions.size} أسئلة • ${quiz.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun QuizPlayScreen(
    quizId: String,
    onQuizFinished: (String, String, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val noor = LocalNoorColors.current
    val quiz = remember(quizId) { QuizCatalog.findQuiz(quizId) }
    val questions = quiz.questions
    var currentIndex by remember(quizId) { mutableIntStateOf(0) }
    var selectedOption by remember(quizId, currentIndex) { mutableStateOf<Int?>(null) }
    var score by remember(quizId) { mutableIntStateOf(0) }
    var finished by remember(quizId) { mutableStateOf(false) }

    val progress by animateFloatAsState(
        targetValue = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1),
        animationSpec = spring(),
        label = "quiz_progress"
    )
    val trophyPulse = rememberGentlePulse(0.95f, 1.07f, 1400)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = quiz.title,
            subtitle = "السؤال ${currentIndex + 1} من ${questions.size} • النتيجة: $score",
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
            if (finished) {
                AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                    LuxurySectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier
                                    .size(72.dp)
                                    .graphicsLayer {
                                        scaleX = trophyPulse
                                        scaleY = trophyPulse
                                    }
                            )
                            Text(
                                text = when {
                                    score >= 9 -> "ممتاز جداً! ما شاء الله"
                                    score >= 7 -> "أحسنت! نتيجة رائعة"
                                    score >= 5 -> "جيد! استمر بالتعلّم"
                                    else -> "بداية طيبة! حاول مرة أخرى"
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmiriFontFamily),
                                color = noor.goldBorder,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$score / ${questions.size}",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "حصلت على +${score * 15} نقطة خبرة",
                                style = MaterialTheme.typography.titleMedium,
                                color = SuccessGreen
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        currentIndex = 0
                                        selectedOption = null
                                        score = 0
                                        finished = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = EmeraldDeep),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Text("  إعادة", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMid, contentColor = GoldBright),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("كل الاختبارات", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = GoldPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                val q = questions[currentIndex]
                LuxurySectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 36.sp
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
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClickScale(0.98f)
                                    .clickable(enabled = !answered) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) score++
                                    }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(option, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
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
                                            onQuizFinished(quiz.id, quiz.title, score, questions.size)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = EmeraldDeep),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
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
