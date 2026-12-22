package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.MushafPagesData
import com.example.data.content.QuranSurahsList
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors

@Composable
fun MushafJumpDialog(
    currentPage: Int,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val noor = LocalNoorColors.current
    var mode by remember { mutableIntStateOf(0) } // 0 = Page, 1 = Surah/Ayah, 2 = Juz
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    var surahQuery by remember { mutableStateOf("") }
    var ayahInput by remember { mutableStateOf("") }

    val filteredSurahs = remember(surahQuery) {
        val q = surahQuery.trim()
        if (q.isEmpty()) QuranSurahsList.surahs
        else QuranSurahsList.surahs.filter {
            it.nameArabic.contains(q, ignoreCase = true) ||
                it.nameLatin.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "الانتقال السريع في المصحف",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = noor.goldBorder
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("صفحة", "سورة / آية", "الجزء").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = mode == idx,
                            onClick = { mode = idx },
                            label = { Text(label, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = EmeraldDeep
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("jump_tab_$idx")
                        )
                    }
                }

                when (mode) {
                    0 -> {
                        val parsed = pageInput.toIntOrNull()
                        val valid = parsed != null && parsed in 1..MushafPagesData.TOTAL_PAGES
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { input ->
                                pageInput = input.filter { it.isDigit() }.take(3)
                            },
                            label = { Text("رقم الصفحة (1 - 604)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = noor.goldBorder,
                                unfocusedBorderColor = noor.goldBorder.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("jump_page_input")
                        )
                        if (valid && parsed != null) {
                            val surah = MushafPagesData.getPrimarySurahForPage(parsed)
                            val juz = MushafPagesData.getJuzForPage(parsed)
                            Text(
                                text = "سورة ${surah.nameArabic} • الجزء ${MushafPagesData.toArabicDigits(juz)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = noor.goldBorder
                            )
                        }
                        Button(
                            onClick = {
                                if (parsed != null && valid) {
                                    onJumpToPage(parsed)
                                    onDismiss()
                                }
                            },
                            enabled = valid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = EmeraldDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("jump_page_confirm")
                        ) {
                            Text("انتقل إلى الصفحة", fontWeight = FontWeight.Bold)
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = surahQuery,
                            onValueChange = { surahQuery = it },
                            label = { Text("اسم السورة أو رقمها (1-114)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = noor.goldBorder,
                                unfocusedBorderColor = noor.goldBorder.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ayahInput,
                            onValueChange = { input -> ayahInput = input.filter { it.isDigit() }.take(3) },
                            label = { Text("رقم الآية (اختياري)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = noor.goldBorder,
                                unfocusedBorderColor = noor.goldBorder.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                val startPage = MushafPagesData.getStartPageForSurah(surah.number)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val targetAyah = ayahInput.toIntOrNull()
                                            val targetPage = if (targetAyah != null && targetAyah > 0) {
                                                MushafPagesData.getExactPageForAyah(surah.number, targetAyah)
                                            } else startPage
                                            onJumpToPage(targetPage)
                                            onDismiss()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${surah.number}. سورة ${surah.nameArabic}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "ص $startPage",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = noor.goldBorder
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items((1..30).toList(), key = { it }) { juz ->
                                val startPg = MushafPagesData.getStartPageForJuz(juz)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, noor.goldBorder.copy(alpha = 0.5f)),
                                    modifier = Modifier.clickable {
                                        onJumpToPage(startPg)
                                        onDismiss()
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "جزء ${MushafPagesData.toArabicDigits(juz)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "ص $startPg",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = noor.goldBorder
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
