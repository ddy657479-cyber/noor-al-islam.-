package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.QuranSurahsList
import com.example.data.content.QuranVersesData
import com.example.data.model.ReciterProfile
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
import java.util.Locale

@Composable
fun AudioQuranScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val noor = LocalNoorColors.current

    val reciters = remember {
        listOf(
            ReciterProfile("calm", "صوت هادئ متأنٍ", "ترتيل بطيء للتدبر", 0.72f, 0.92f),
            ReciterProfile("balanced", "صوت معتدل متوازن", "سرعة قراءة متوسطة", 0.88f, 1.0f),
            ReciterProfile("clear", "صوت تعليمي واضح", "مناسب للحفظ والمراجعة", 0.80f, 1.05f)
        )
    }

    val playableSurahs = remember {
        listOf(1, 2, 18, 36, 55, 67, 93, 94, 97, 103, 105, 108, 109, 110, 112, 113, 114)
            .map { QuranSurahsList.findByNumber(it) }
    }

    var selectedSurahNumber by remember { mutableIntStateOf(1) }
    var selectedReciter by remember { mutableStateOf(reciters.first()) }
    var currentAyahIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("جاهز للاستماع أوفلاين عبر محرك الصوت المحلي") }

    val verses = remember(selectedSurahNumber) { QuranVersesData.getVersesForSurah(selectedSurahNumber) }
    val currentSurah = remember(selectedSurahNumber) { QuranSurahsList.findByNumber(selectedSurahNumber) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        engine.language = Locale("ar")
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (isPlaying) {
                    val nextIdx = currentAyahIndex + 1
                    if (nextIdx < verses.size) {
                        currentAyahIndex = nextIdx
                    } else {
                        isPlaying = false
                        statusText = "اكتملت قراءة المقطع المختار"
                    }
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isPlaying = false
            }
        })
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun speakCurrentAyah(index: Int) {
        val engine = tts ?: return
        val ayah = verses.getOrNull(index) ?: return
        engine.setSpeechRate(selectedReciter.speechRate)
        engine.setPitch(selectedReciter.pitch)
        val result = engine.speak(ayah.text, TextToSpeech.QUEUE_FLUSH, null, "ayah_$index")
        if (result == TextToSpeech.SUCCESS) {
            isPlaying = true
            statusText = "يتلى الآن: ${currentSurah.nameArabic} - الآية ${ayah.numberInSurah}"
        } else {
            isPlaying = false
            statusText = "يرجى تفعيل الصوت العربي في إعدادات الجهاز (TTS)"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "استماع القرآن",
            subtitle = "تشغيل صوتي محلي بدون إنترنت",
            onBack = {
                tts?.stop()
                onBack()
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Player Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(EmeraldMid, EmeraldDeep)))
                        .border(1.8.dp, GoldPrimary, RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.22f))
                                .border(1.5.dp, GoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Headphones,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "سورة ${currentSurah.nameArabic}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                color = GoldBright,
                                fontSize = 26.sp
                            )
                        )
                        Text(
                            text = selectedReciter.nameArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamSoft
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val currentAyah = verses.getOrNull(currentAyahIndex)
                        Surface(
                            color = EmeraldDeep.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentAyah?.text ?: "",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = CreamWhite,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val prev = (currentAyahIndex - 1).coerceAtLeast(0)
                                    currentAyahIndex = prev
                                    if (isPlaying) speakCurrentAyah(prev)
                                }
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "الآية السابقة", tint = GoldBright, modifier = Modifier.size(30.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                                    .clickable {
                                        if (isPlaying) {
                                            tts?.stop()
                                            isPlaying = false
                                            statusText = "تم الإيقاف المؤقت"
                                        } else {
                                            speakCurrentAyah(currentAyahIndex)
                                        }
                                    }
                                    .testTag("audio_play_pause_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    val next = (currentAyahIndex + 1).coerceAtMost(verses.lastIndex)
                                    currentAyahIndex = next
                                    if (isPlaying) speakCurrentAyah(next)
                                }
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "الآية التالية", tint = GoldBright, modifier = Modifier.size(30.dp))
                            }

                            IconButton(
                                onClick = {
                                    tts?.stop()
                                    isPlaying = false
                                    currentAyahIndex = 0
                                    statusText = "تم إيقاف التشغيل"
                                }
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "إيقاف", tint = CreamSoft, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }

            // Reciter Voice Profiles
            item {
                Text(
                    text = "اختر نمط الصوت المحلي",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reciters.forEach { reciter ->
                        FilterChip(
                            selected = selectedReciter.id == reciter.id,
                            onClick = {
                                selectedReciter = reciter
                                if (isPlaying) speakCurrentAyah(currentAyahIndex)
                            },
                            label = { Text(reciter.nameArabic.removePrefix("صوت "), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = EmeraldDeep
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "السور المتاحة للاستماع الفوري أوفلاين",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(playableSurahs, key = { it.number }) { surah ->
                val selected = surah.number == selectedSurahNumber
                LuxurySectionCard(
                    modifier = Modifier
                        .clickable {
                            tts?.stop()
                            isPlaying = false
                            selectedSurahNumber = surah.number
                            currentAyahIndex = 0
                            statusText = "تم اختيار سورة ${surah.nameArabic}"
                        }
                        .testTag("audio_surah_${surah.number}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (selected) GoldPrimary else GoldPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = surah.number.toString(),
                                color = if (selected) EmeraldDeep else noor.goldBorder,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سورة ${surah.nameArabic}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 18.sp),
                                color = if (selected) noor.goldBorder else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${surah.revelationType} • ${surah.ayahCount} آية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "تشغيل السورة",
                            tint = noor.goldBorder
                        )
                    }
                }
            }
        }
    }
}
