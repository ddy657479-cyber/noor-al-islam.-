package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Clear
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AdhkarData
import com.example.data.content.DuasData
import com.example.data.content.HadithData
import com.example.data.content.MushafPagesData
import com.example.data.content.QuranSurahsList
import com.example.data.content.QuranVersesData
import com.example.data.content.StoriesData
import com.example.data.content.quiz.QuizCatalog
import com.example.ui.AppScreen
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors

private enum class SearchScope(val label: String) {
    ALL("الكل"),
    SURAHS("السور"),
    AYAHS("الآيات"),
    HADITHS("الأحاديث"),
    ADHKAR("الأذكار"),
    DUAS("الأدعية"),
    STORIES("القصص"),
    QUIZZES("الأسئلة")
}

private data class GlobalSearchResult(
    val id: String,
    val scope: SearchScope,
    val badge: String,
    val title: String,
    val snippet: String,
    val targetScreen: AppScreen
)

@Composable
fun GlobalSearchScreen(
    onNavigate: (AppScreen) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val noor = LocalNoorColors.current
    var query by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf(SearchScope.ALL) }

    val allIndexed = remember(context) {
        val list = mutableListOf<GlobalSearchResult>()
        // Surahs
        QuranSurahsList.surahs.forEach { s ->
            list.add(
                GlobalSearchResult(
                    id = "s_${s.number}", scope = SearchScope.SURAHS, badge = "سورة ${s.number}",
                    title = "سورة ${s.nameArabic}",
                    snippet = "${s.revelationType} • ${s.ayahCount} آية — ${s.themeNote}",
                    targetScreen = AppScreen.QuranReader(s.number)
                )
            )
        }
        // Bundled Ayahs (daily + detailed)
        QuranSurahsList.surahs.forEach { s ->
            if (QuranVersesData.isFullSurahBundled(s.number)) {
                QuranVersesData.getVersesForSurah(s.number).forEach { a ->
                    list.add(
                        GlobalSearchResult(
                            id = "a_${a.surahNumber}_${a.numberInSurah}", scope = SearchScope.AYAHS,
                            badge = "آية ${a.numberInSurah}",
                            title = "سورة ${s.nameArabic} - الآية ${a.numberInSurah}",
                            snippet = "${a.text} — ${a.tafsir}",
                            targetScreen = AppScreen.QuranReader(
                                surahNumber = a.surahNumber,
                                initialPage = MushafPagesData.estimatePageForAyah(a.surahNumber, a.numberInSurah)
                            )
                        )
                    )
                }
            }
        }
        // Hadiths
        HadithData.getAll(context).forEach { h ->
            list.add(
                GlobalSearchResult(
                    id = "h_${h.id}", scope = SearchScope.HADITHS, badge = "حديث شريف",
                    title = "${h.category.titleArabic} — ${h.source}",
                    snippet = h.text,
                    targetScreen = AppScreen.Hadiths
                )
            )
        }
        // Adhkar
        AdhkarData.items.forEach { d ->
            list.add(
                GlobalSearchResult(
                    id = "dh_${d.id}", scope = SearchScope.ADHKAR, badge = d.category.titleArabic,
                    title = d.category.titleArabic,
                    snippet = d.text,
                    targetScreen = AppScreen.Adhkar(d.category)
                )
            )
        }
        // Duas
        DuasData.items.forEach { d ->
            list.add(
                GlobalSearchResult(
                    id = "du_${d.id}", scope = SearchScope.DUAS, badge = d.category.titleArabic,
                    title = d.title,
                    snippet = d.text,
                    targetScreen = AppScreen.Duas
                )
            )
        }
        // Stories
        StoriesData.items.forEach { st ->
            list.add(
                GlobalSearchResult(
                    id = "st_${st.id}", scope = SearchScope.STORIES, badge = st.category.titleArabic,
                    title = st.title,
                    snippet = st.summary,
                    targetScreen = AppScreen.Stories
                )
            )
        }
        // Quiz questions
        QuizCatalog.allQuizzes.forEach { qz ->
            qz.questions.forEach { q ->
                list.add(
                    GlobalSearchResult(
                        id = "q_${q.id}", scope = SearchScope.QUIZZES, badge = qz.title,
                        title = q.question,
                        snippet = q.explanation,
                        targetScreen = AppScreen.QuizPlay(qz.id)
                    )
                )
            }
        }
        list
    }

    val results = remember(query, scope, allIndexed) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else allIndexed.filter { item ->
            (scope == SearchScope.ALL || item.scope == scope) &&
                (item.title.contains(q, ignoreCase = true) ||
                    item.snippet.contains(q, ignoreCase = true) ||
                    item.badge.contains(q, ignoreCase = true))
        }.take(80)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "البحث الشامل",
            subtitle = "السور • الآيات • الأحاديث • الأذكار • الأدعية • القصص • الأسئلة",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                placeholder = { Text("ابحث عن كلمة أو سورة أو نبي أو حديث...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = noor.goldBorder) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = noor.goldBorder,
                    unfocusedBorderColor = noor.goldBorder.copy(alpha = 0.5f)
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SearchScope.entries.forEach { s ->
                    FilterChip(
                        selected = scope == s,
                        onClick = { scope = s },
                        label = { Text(s.label, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldDeep
                        ),
                        modifier = Modifier.testTag("search_scope_${s.name}")
                    )
                }
            }
        }

        if (query.trim().isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = noor.goldBorder.copy(alpha = 0.65f), modifier = Modifier.size(62.dp))
                    Text("ابحث في كامل محتوى نور الإسلام أوفلاين", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text(
                        text = "أمثلة: الكرسي، إبراهيم، الصبر، الاستغفار، الصدقة، بدر",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("الكرسي", "إبراهيم", "الصدق", "الصباح").forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldPrimary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, noor.goldBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.clickable { query = suggestion }
                            ) {
                                Text(suggestion, style = MaterialTheme.typography.labelMedium, color = noor.goldBorder, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }
        } else if (results.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("لم يتم العثور على نتائج مطابقة لـ «$query»", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "النتائج (${results.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = noor.goldBorder
                    )
                }
                items(results, key = { it.id }) { res ->
                    AnimatedVisibility(visible = true, enter = fadeIn()) {
                        LuxurySectionCard(
                            modifier = Modifier
                                .clickable { onNavigate(res.targetScreen) }
                                .testTag("search_res_${res.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = GoldPrimary.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(res.badge, style = MaterialTheme.typography.labelSmall, color = noor.goldBorder, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = res.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 18.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = res.snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = noor.goldBorder)
                            }
                        }
                    }
                }
            }
        }
    }
}
