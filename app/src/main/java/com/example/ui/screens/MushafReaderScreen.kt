package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.MushafPagesData
import com.example.data.content.QuranSurahsList
import com.example.data.model.Ayah
import com.example.data.model.FavoriteTypes
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.components.goldGlowBorder
import com.example.ui.components.goldShimmer
import com.example.ui.components.softContentFadeIn
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.TajweedGhunnah
import com.example.ui.theme.TajweedIdgham
import com.example.ui.theme.TajweedMadd
import com.example.ui.theme.TajweedQalqalah
import com.example.util.TajweedHighlighter
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MushafReaderScreen(
    initialPage: Int,
    fontSizeSp: Float,
    tajweedEnabled: Boolean,
    favoriteIds: Set<String>,
    onFontSizeChange: (Float) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onPageSettled: (Int) -> Unit,
    onBookmarkAyah: (Int, Int) -> Unit,
    onToggleFavorite: (String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val noor = LocalNoorColors.current
    val scope = rememberCoroutineScope()
    val safeStart = initialPage.coerceIn(1, MushafPagesData.TOTAL_PAGES)
    val pagerState = rememberPagerState(
        initialPage = safeStart - 1,
        pageCount = { MushafPagesData.TOTAL_PAGES }
    )

    var isMushafReady by remember { mutableStateOf(MushafPagesData.isLoaded()) }
    LaunchedEffect(Unit) {
        if (!isMushafReady) {
            isMushafReady = MushafPagesData.ensureLoaded(context)
        }
    }

    var showToolsPanel by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var selectedAyahForTafsir by remember { mutableStateOf<Ayah?>(null) }

    val currentPage = pagerState.currentPage + 1
    val primarySurah = remember(currentPage) { MushafPagesData.getPrimarySurahForPage(currentPage) }
    val currentJuz = remember(currentPage) { MushafPagesData.getJuzForPage(currentPage) }
    val pageFavId = "page_$currentPage"
    val isPageBookmarked = favoriteIds.contains(pageFavId)

    LaunchedEffect(pagerState.settledPage) {
        onPageSettled(pagerState.settledPage + 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NoorSubScreenTopBar(
            title = "سورة ${primarySurah.nameArabic}",
            subtitle = "الجزء ${MushafPagesData.toArabicDigits(currentJuz)} • صفحة ${MushafPagesData.toArabicDigits(currentPage)} من ${MushafPagesData.toArabicDigits(MushafPagesData.TOTAL_PAGES)}",
            onBack = onBack,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showJumpDialog = true },
                        modifier = Modifier.testTag("mushaf_jump_button")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "الانتقال إلى صفحة أو سورة", tint = GoldBright)
                    }
                    IconButton(
                        onClick = {
                            onToggleFavorite(
                                pageFavId,
                                FavoriteTypes.QURAN_PAGE,
                                "صفحة $currentPage — سورة ${primarySurah.nameArabic}",
                                "الجزء ${MushafPagesData.toArabicDigits(currentJuz)} • ${primarySurah.revelationType}",
                                "علامة مرجعية لصفحة المصحف"
                            )
                        },
                        modifier = Modifier.testTag("mushaf_page_bookmark")
                    ) {
                        Icon(
                            imageVector = if (isPageBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isPageBookmarked) "إزالة العلامة المرجعية" else "إضافة علامة مرجعية للصفحة",
                            tint = if (isPageBookmarked) GoldBright else CreamSoft
                        )
                    }
                    IconButton(
                        onClick = { showToolsPanel = !showToolsPanel },
                        modifier = Modifier.testTag("reader_tools_button")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "إعدادات الخط والتجويد", tint = GoldBright)
                    }
                }
            }
        )

        AnimatedVisibility(visible = showToolsPanel) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, noor.goldBorder.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.ColorLens, contentDescription = null, tint = noor.goldBorder)
                            Text("تلوين أحكام التجويد وعلامات الوقف", style = MaterialTheme.typography.titleSmall)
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
                        Text("الخط: ${fontSizeSp.toInt()}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = fontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 20f..38f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = GoldPrimary)
                        )
                    }
                    if (tajweedEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TajweedDot("غنة", TajweedGhunnah)
                            TajweedDot("قلقلة", TajweedQalqalah)
                            TajweedDot("مد", TajweedMadd)
                            TajweedDot("إدغام", TajweedIdgham)
                            TajweedDot("وقف", GoldBright)
                        }
                    }
                }
            }
        }

        // Swipeable 604-page Mushaf (Compose HorizontalPager follows RTL naturally!)
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("mushaf_pager")
        ) { pageIndex ->
            val pageNumber = pageIndex + 1
            val pageAyahs = remember(pageNumber, isMushafReady) {
                if (isMushafReady) MushafPagesData.getAyahsForPage(context, pageNumber) else emptyList()
            }
            val startingSurahs = remember(pageNumber) { MushafPagesData.getSurahsStartingOnPage(pageNumber) }
            val pageSurah = remember(pageNumber) { MushafPagesData.getPrimarySurahForPage(pageNumber) }
            val pageJuz = remember(pageNumber) { MushafPagesData.getJuzForPage(pageNumber) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val frameShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .goldGlowBorder(cornerRadius = 18.dp, glowAlpha = if (noor.isDark) 0.22f else 0.14f, glowStroke = 5.dp)
                        .clip(frameShape)
                        .background(
                            if (noor.isDark) {
                                Brush.verticalGradient(listOf(EmeraldDeep, Color(0xFF042615), EmeraldDeep))
                            } else {
                                Brush.verticalGradient(listOf(noor.parchmentStart, Color(0xFFFFFCF3), noor.parchmentEnd))
                            }
                        )
                        .border(2.dp, GoldPrimary, frameShape)
                        .padding(4.dp)
                        .border(0.9.dp, GoldRich.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Inner Mushaf Page Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${pageSurah.nameArabic}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (noor.isDark) GoldBright else ParchmentInk
                            )
                            Text(
                                text = "الجزء ${MushafPagesData.toArabicDigits(pageJuz)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 14.sp
                                ),
                                color = if (noor.isDark) GoldLight else ParchmentInk.copy(alpha = 0.8f)
                            )
                        }
                        GoldOrnamentalDivider(
                            color = GoldPrimary.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Scrollable Mushaf content inside fixed page frame
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .softContentFadeIn(220),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Surah Opening Ornamental Banners if starting on this page
                            startingSurahs.forEach { sMeta ->
                                val ayahsForThisSurah = pageAyahs.filter { it.surahNumber == sMeta.number }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                                        .border(1.2.dp, GoldLight, RoundedCornerShape(12.dp))
                                        .goldShimmer(durationMs = 4200)
                                        .padding(vertical = 8.dp, horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "سورة ${sMeta.nameArabic} • ${sMeta.revelationType} • ${sMeta.ayahCount} آية",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 17.sp,
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (sMeta.number != 1 && sMeta.number != 9) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = (fontSizeSp * 0.92f).sp,
                                            color = if (noor.isDark) GoldBright else ParchmentInk
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                ayahsForThisSurah.forEach { ayah ->
                                    MushafAyahBlock(
                                        ayah = ayah,
                                        fontSizeSp = fontSizeSp,
                                        tajweedEnabled = tajweedEnabled,
                                        isDark = noor.isDark,
                                        isFavorite = favoriteIds.contains("ayah_${ayah.surahNumber}_${ayah.numberInSurah}"),
                                        onLongPress = { selectedAyahForTafsir = ayah }
                                    )
                                }
                            }

                            // Verses continuing from a Surah started on an earlier page
                            val continuingAyahs = pageAyahs.filter { a -> startingSurahs.none { it.number == a.surahNumber } }
                            continuingAyahs.forEach { ayah ->
                                MushafAyahBlock(
                                    ayah = ayah,
                                    fontSizeSp = fontSizeSp,
                                    tajweedEnabled = tajweedEnabled,
                                    isDark = noor.isDark,
                                    isFavorite = favoriteIds.contains("ayah_${ayah.surahNumber}_${ayah.numberInSurah}"),
                                    onLongPress = { selectedAyahForTafsir = ayah }
                                )
                            }

                            if (!isMushafReady) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 72.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = GoldBright)
                                        Text(
                                            text = "جارٍ فتح المصحف الشريف...",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily),
                                            color = if (noor.isDark) GoldBright else ParchmentInk
                                        )
                                    }
                                }
                            } else if (pageAyahs.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "اضغط على أي آية أو اضغط مطولاً لعرض التفسير الميسر وحفظها",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (noor.isDark) CreamSoft.copy(alpha = 0.65f) else ParchmentInk.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Inner Mushaf bottom page number emblem
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = if (noor.isDark) GoldPrimary.copy(alpha = 0.16f) else GoldPrimary.copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                                modifier = Modifier.clickable { showJumpDialog = true }
                            ) {
                                Text(
                                    text = MushafPagesData.toArabicDigits(pageNumber),
                                    color = if (noor.isDark) GoldBright else ParchmentInk,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation Bar: Previous / Page X of 604 / Next
        Surface(
            color = noor.bottomBarBg,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier.testTag("mushaf_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "الصفحة السابقة", tint = GoldBright)
                    Text("السابق", color = GoldBright, fontWeight = FontWeight.Bold)
                }

                Surface(
                    color = GoldPrimary.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldPrimary),
                    modifier = Modifier
                        .clickable { showJumpDialog = true }
                        .testTag("mushaf_page_indicator")
                ) {
                    Text(
                        text = "صفحة $currentPage / ${MushafPagesData.TOTAL_PAGES}",
                        color = GoldBright,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }

                TextButton(
                    onClick = {
                        if (pagerState.currentPage < MushafPagesData.TOTAL_PAGES - 1) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    enabled = pagerState.currentPage < MushafPagesData.TOTAL_PAGES - 1,
                    modifier = Modifier.testTag("mushaf_next_button")
                ) {
                    Text("التالي", color = GoldBright, fontWeight = FontWeight.Bold)
                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "الصفحة التالية", tint = GoldBright)
                }
            }
        }
    }

    if (showJumpDialog) {
        MushafJumpDialog(
            currentPage = currentPage,
            onJumpToPage = { pg ->
                scope.launch { pagerState.animateScrollToPage((pg - 1).coerceIn(0, MushafPagesData.TOTAL_PAGES - 1)) }
            },
            onDismiss = { showJumpDialog = false }
        )
    }

    selectedAyahForTafsir?.let { ayah ->
        val sMeta = remember(ayah.surahNumber) { QuranSurahsList.findByNumber(ayah.surahNumber) }
        val favId = "ayah_${ayah.surahNumber}_${ayah.numberInSurah}"
        val isFav = favoriteIds.contains(favId)
        val styled = remember(ayah.text, tajweedEnabled, noor.isDark) {
            TajweedHighlighter.highlight(
                text = ayah.text,
                enabled = tajweedEnabled,
                baseColor = if (noor.isDark) CreamWhite else Color(0xFF152919),
                waqfColor = if (noor.isDark) GoldBright else Color(0xFFB37A08)
            )
        }

        AlertDialog(
            onDismissRequest = { selectedAyahForTafsir = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "سورة ${sMeta.nameArabic} • آية ${ayah.numberInSurah}",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold),
                    color = noor.goldBorder
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = styled,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily, fontSize = 22.sp, lineHeight = 36.sp),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldOrnamentalDivider(modifier = Modifier.fillMaxWidth())
                    Text("التفسير المبسط:", style = MaterialTheme.typography.labelLarge, color = noor.goldBorder)
                    Text(
                        text = ayah.tafsir.ifBlank { "اضغط على المفضلة لحفظ هذه الآية." },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (ayah.tajweedTip.isNotBlank()) {
                        Surface(
                            color = TajweedGhunnah.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "مؤشر تجويد: ${ayah.tajweedTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TajweedGhunnah,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(onClick = {
                            onBookmarkAyah(ayah.surahNumber, ayah.numberInSurah)
                            Toast.makeText(context, "تم حفظ العلامة المرجعية للآية", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Filled.Bookmark, contentDescription = "علامة مرجعية للآية", tint = noor.goldBorder)
                        }
                        IconButton(onClick = {
                            onToggleFavorite(favId, FavoriteTypes.AYAH, "سورة ${sMeta.nameArabic} - الآية ${ayah.numberInSurah}", ayah.text, ayah.tafsir)
                        }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "حفظ الآية في المفضلة",
                                tint = if (isFav) RoseFavorite else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("آية قرآنية", "${ayah.text} [${sMeta.nameArabic}: ${ayah.numberInSurah}]"))
                            Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ الآية")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAyahForTafsir = null }) { Text("إغلاق") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MushafAyahBlock(
    ayah: Ayah,
    fontSizeSp: Float,
    tajweedEnabled: Boolean,
    isDark: Boolean,
    isFavorite: Boolean,
    onLongPress: () -> Unit
) {
    val styled = remember(ayah.text, tajweedEnabled, isDark) {
        TajweedHighlighter.highlight(
            text = ayah.text,
            enabled = tajweedEnabled,
            baseColor = if (isDark) CreamWhite else Color(0xFF152919),
            waqfColor = if (isDark) GoldBright else Color(0xFFB37A08)
        )
    }
    val ayahMarker = remember(ayah.numberInSurah) {
        " ﴿${MushafPagesData.toArabicDigits(ayah.numberInSurah)}﴾"
    }

    Surface(
        color = if (isFavorite) GoldPrimary.copy(alpha = 0.11f) else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                onClick = onLongPress,
                onLongClick = onLongPress
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("mushaf_ayah_${ayah.surahNumber}_${ayah.numberInSurah}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = styled,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.95f).sp
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = ayahMarker,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = (fontSizeSp * 0.72f).sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isDark) GoldBright else GoldRich,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun TajweedDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
