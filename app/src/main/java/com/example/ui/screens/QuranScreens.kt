package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.MushafPagesData
import com.example.data.content.QuranSurahsList
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.components.bounceClickScale
import com.example.ui.components.goldGlowBorder
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors

@Composable
fun QuranListScreen(
    lastReadPage: Int,
    onOpenPage: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("الكل") }
    var showJumpDialog by remember { mutableStateOf(false) }

    val filteredSurahs = remember(searchQuery, filterType) {
        val q = searchQuery.trim()
        QuranSurahsList.surahs.filter { meta ->
            val matchesFilter = when (filterType) {
                "مكية" -> meta.revelationType == "مكية"
                "مدنية" -> meta.revelationType == "مدنية"
                else -> true
            }
            val matchesSearch = q.isEmpty() ||
                meta.nameArabic.contains(q, ignoreCase = true) ||
                meta.nameLatin.contains(q, ignoreCase = true) ||
                meta.number.toString() == q ||
                MushafPagesData.getStartPageForSurah(meta.number).toString() == q
            matchesFilter && matchesSearch
        }
    }

    val safePage = lastReadPage.coerceIn(1, MushafPagesData.TOTAL_PAGES)
    val lastSurahMeta = remember(safePage) { MushafPagesData.getPrimarySurahForPage(safePage) }
    val lastJuz = remember(safePage) { MushafPagesData.getJuzForPage(safePage) }
    val noor = LocalNoorColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "القرآن الكريم",
            subtitle = "المصحف الشريف • 604 صفحات • 114 سورة",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier.testTag("quran_list_jump_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "انتقال مباشر لصفحة",
                        tint = GoldBright
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Continue Reading Mushaf Page Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .goldGlowBorder(cornerRadius = 18.dp, glowAlpha = if (noor.isDark) 0.25f else 0.14f, glowStroke = 5.dp)
                        .bounceClickScale(0.975f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                        .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                        .clickable { onOpenPage(safePage) }
                        .testTag("continue_reading_card")
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "متابعة القراءة من آخر صفحة",
                                color = GoldBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "صفحة $safePage • سورة ${lastSurahMeta.nameArabic} • جزء $lastJuz",
                                color = CreamWhite,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = GoldBright
                        )
                    }
                }
            }

            // Search Field (Surah name, number, or page number)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input"),
                    placeholder = { Text("ابحث باسم السورة أو رقمها أو رقم الصفحة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = noor.goldBorder) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = noor.goldBorder,
                        unfocusedBorderColor = noor.goldBorder.copy(alpha = 0.45f)
                    )
                )
            }

            // Filter Chips + Direct page jump hint
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("الكل", "مكية", "مدنية").forEach { type ->
                        FilterChip(
                            selected = filterType == type,
                            onClick = { filterType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = noor.goldBorder,
                                selectedLabelColor = EmeraldDeep
                            ),
                            modifier = Modifier.testTag("filter_$type")
                        )
                    }
                }
            }

            items(filteredSurahs, key = { it.number }) { surah ->
                val startPage = MushafPagesData.getStartPageForSurah(surah.number)
                LuxurySectionCard(
                    modifier = Modifier
                        .bounceClickScale(0.975f)
                        .clickable { onOpenSurah(surah.number) }
                        .testTag("surah_item_${surah.number}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Surah Number Medallion
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(GoldPrimary.copy(alpha = 0.25f), Color.Transparent))
                                )
                                .border(1.4.dp, noor.goldBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = surah.number.toString(),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "سورة ${surah.nameArabic}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = GoldPrimary.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "نص وتفسير",
                                        color = noor.goldBorder,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${surah.revelationType} • ${surah.ayahCount} آية • جزء ${surah.startJuz} • صفحة $startPage",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = noor.goldBorder
                        )
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        MushafJumpDialog(
            currentPage = safePage,
            onJumpToPage = { pg -> onOpenPage(pg) },
            onDismiss = { showJumpDialog = false }
        )
    }
}
