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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.QuranSurahsList
import com.example.data.content.QuranVersesData
import com.example.data.model.Ayah
import com.example.data.model.FavoriteTypes
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.TajweedGhunnah
import com.example.ui.theme.TajweedIdgham
import com.example.ui.theme.TajweedMadd
import com.example.ui.theme.TajweedQalqalah
import com.example.util.TajweedHighlighter

@Composable
fun QuranListScreen(
    lastReadSurah: Int,
    lastReadAyah: Int,
    onOpenSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("الكل") }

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
                meta.number.toString() == q
            matchesFilter && matchesSearch
        }
    }

    val lastSurahMeta = remember(lastReadSurah) { QuranSurahsList.findByNumber(lastReadSurah) }
    val noor = LocalNoorColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "القرآن الكريم",
            subtitle = "114 سورة • قراءة وتفسير وتجويد",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Continue Reading Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep))
                        )
                        .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                        .clickable { onOpenSurah(lastReadSurah) }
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
                                text = "متابعة القراءة من آخر موضع",
                                color = GoldBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "سورة ${lastSurahMeta.nameArabic} • الآية $lastReadAyah",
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

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input"),
                    placeholder = { Text("ابحث باسم السورة أو رقمها (1-114)...") },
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

            // Filter Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("الكل", "مكية", "مدنية").forEach { type ->
                        val selected = filterType == type
                        FilterChip(
                            selected = selected,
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
                val hasFull = QuranVersesData.isFullSurahBundled(surah.number)
                LuxurySectionCard(
                    modifier = Modifier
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
                                if (hasFull) {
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
                            }
                            Text(
                                text = "${surah.revelationType} • ${surah.ayahCount} آية • جزء ${surah.startJuz}",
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
}

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    fontSizeSp: Float,
    tajweedEnabled: Boolean,
    lastReadSurah: Int,
    lastReadAyah: Int,
    favoriteIds: Set<String>,
    onFontSizeChange: (Float) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onBookmarkAyah: (Int, Int) -> Unit,
    onToggleFavoriteAyah: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val surahMeta = remember(surahNumber) { QuranSurahsList.findByNumber(surahNumber) }
    val verses = remember(surahNumber) { QuranVersesData.getVersesForSurah(surahNumber) }
    val expandedTafsir = remember { mutableStateMapOf<Int, Boolean>() }
    var showToolsPanel by remember { mutableStateOf(false) }
    val noor = LocalNoorColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "سورة ${surahMeta.nameArabic}",
            subtitle = "${surahMeta.revelationType} • ${surahMeta.ayahCount} آية • جزء ${surahMeta.startJuz}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { showToolsPanel = !showToolsPanel },
                    modifier = Modifier.testTag("reader_tools_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FormatSize,
                        contentDescription = "إعدادات القراءة والتجويد",
                        tint = GoldBright
                    )
                }
            }
        )

        AnimatedVisibility(visible = showToolsPanel) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, noor.goldBorder.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.ColorLens, contentDescription = null, tint = noor.goldBorder)
                            Text("تلوين أحكام التجويد", style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(
                            checked = tajweedEnabled,
                            onCheckedChange = onToggleTajweed,
                            colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary),
                            modifier = Modifier.testTag("tajweed_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("حجم الخط: ${fontSizeSp.toInt()}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = fontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 18f..36f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = GoldBright,
                                activeTrackColor = GoldPrimary
                            )
                        )
                    }
                    if (tajweedEnabled) {
                        TajweedLegendRow()
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Surah Ornamental Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                        .border(1.5.dp, GoldLight, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (surahNumber != 1 && surahNumber != 9) {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = GoldBright,
                                    fontSize = 24.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Text(
                            text = surahMeta.themeNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamSoft,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (tajweedEnabled && !showToolsPanel) {
                item {
                    TajweedLegendRow()
                }
            }

            items(verses, key = { "${it.surahNumber}_${it.numberInSurah}" }) { ayah ->
                AyahReaderCard(
                    ayah = ayah,
                    surahName = surahMeta.nameArabic,
                    fontSizeSp = fontSizeSp,
                    tajweedEnabled = tajweedEnabled,
                    isBookmarked = lastReadSurah == ayah.surahNumber && lastReadAyah == ayah.numberInSurah,
                    isFavorite = favoriteIds.contains("ayah_${ayah.surahNumber}_${ayah.numberInSurah}"),
                    tafsirExpanded = expandedTafsir[ayah.numberInSurah] == true,
                    onToggleTafsir = {
                        expandedTafsir[ayah.numberInSurah] = !(expandedTafsir[ayah.numberInSurah] ?: false)
                    },
                    onBookmark = { onBookmarkAyah(ayah.surahNumber, ayah.numberInSurah) },
                    onToggleFavorite = {
                        onToggleFavoriteAyah(
                            "ayah_${ayah.surahNumber}_${ayah.numberInSurah}",
                            "سورة ${surahMeta.nameArabic} - الآية ${ayah.numberInSurah}",
                            ayah.text,
                            ayah.tafsir
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun TajweedLegendRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendDot("غنة", TajweedGhunnah)
        LegendDot("قلقلة", TajweedQalqalah)
        LegendDot("مد", TajweedMadd)
        LegendDot("إدغام", TajweedIdgham)
        LegendDot("وقف", GoldBright)
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AyahReaderCard(
    ayah: Ayah,
    surahName: String,
    fontSizeSp: Float,
    tajweedEnabled: Boolean,
    isBookmarked: Boolean,
    isFavorite: Boolean,
    tafsirExpanded: Boolean,
    onToggleTafsir: () -> Unit,
    onBookmark: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val noor = LocalNoorColors.current
    val styledText = remember(ayah.text, tajweedEnabled, MaterialTheme.colorScheme.onSurface) {
        TajweedHighlighter.highlight(
            text = ayah.text,
            enabled = tajweedEnabled,
            baseColor = if (noor.isDark) CreamWhite else Color(0xFF152919),
            waqfColor = if (noor.isDark) GoldBright else Color(0xFFB37A08)
        )
    }

    LuxurySectionCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GoldPrimary.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, noor.goldBorder.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (ayah.numberInSurah == 0) "بسملة" else "آية ${ayah.numberInSurah}",
                        color = noor.goldBorder,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "حفظ موضع القراءة",
                            tint = if (isBookmarked) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (isFavorite) RoseFavorite else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = styledText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.85f).sp
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(noor.ayahHighlightBg.copy(alpha = 0.45f))
                    .clickable(onClick = onToggleTafsir)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = noor.goldBorder,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "التفسير الميسر ومؤشر التجويد",
                        style = MaterialTheme.typography.labelLarge,
                        color = noor.goldBorder
                    )
                }
                Icon(
                    imageVector = if (tafsirExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = noor.goldBorder
                )
            }

            AnimatedVisibility(visible = tafsirExpanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ayah.tafsir,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (ayah.tajweedTip.isNotBlank()) {
                        Text(
                            text = "حكم تجويدي: ${ayah.tajweedTip}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TajweedGhunnah
                        )
                    }
                }
            }
        }
    }
}
