package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.FavoriteTypes
import com.example.ui.AppScreen
import com.example.ui.NoorViewModel
import com.example.ui.components.NoorBottomBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AudioQuranScreen
import com.example.ui.screens.CardStudioScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.NoorAlIslamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: NoorViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            NoorAlIslamTheme(darkTheme = settings.isDarkTheme) {
                NoorAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NoorAppRoot(viewModel: NoorViewModel) {
    val stack by viewModel.screenStack.collectAsStateWithLifecycle()
    val currentScreen = stack.lastOrNull() ?: AppScreen.Home

    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }
    val tasbihLogs by viewModel.tasbihLogs.collectAsStateWithLifecycle()
    val readingLogs by viewModel.readingLogs.collectAsStateWithLifecycle()
    val quizScores by viewModel.quizScores.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lastRead by viewModel.lastReadPosition.collectAsStateWithLifecycle()
    val dailyAyah by viewModel.dailyAyah.collectAsStateWithLifecycle()
    val tasbihState by viewModel.tasbihState.collectAsStateWithLifecycle()
    val totalXp by viewModel.totalXp.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val calcMethodIndex by viewModel.calcMethodIndex.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()

    val showBottomBar = currentScreen is AppScreen.Home ||
        currentScreen is AppScreen.Favorites ||
        currentScreen is AppScreen.History ||
        currentScreen is AppScreen.About

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NoorBottomBar(
                    currentScreen = currentScreen,
                    onSelect = { viewModel.navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (val screen = currentScreen) {
                AppScreen.Home -> HomeScreen(
                    dailyAyah = dailyAyah,
                    isDailyAyahFavorite = favoriteIds.contains("ayah_${dailyAyah.surahNumber}_${dailyAyah.ayahNumber}"),
                    onToggleDailyFavorite = { viewModel.toggleDailyAyahFavorite(dailyAyah) },
                    onNextDailyAyah = { viewModel.nextDailyAyah() },
                    onNavigate = { viewModel.navigateTo(it) }
                )

                AppScreen.Favorites -> FavoritesScreen(
                    favorites = favorites,
                    onRemove = { viewModel.removeFavorite(it) }
                )

                AppScreen.History -> HistoryScreen(
                    tasbihLogs = tasbihLogs,
                    readingLogs = readingLogs,
                    quizScores = quizScores,
                    totalXp = totalXp,
                    onClearTasbih = { viewModel.clearTasbihLogs() },
                    onClearReading = { viewModel.clearReadingLogs() }
                )

                AppScreen.About -> AboutScreen(
                    onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) }
                )

                AppScreen.QuranList -> QuranListScreen(
                    lastReadSurah = lastRead.first,
                    lastReadAyah = lastRead.second,
                    onOpenSurah = { surahNo -> viewModel.navigateTo(AppScreen.QuranReader(surahNo)) },
                    onBack = { viewModel.navigateBack() }
                )

                is AppScreen.QuranReader -> QuranReaderScreen(
                    surahNumber = screen.surahNumber,
                    fontSizeSp = settings.quranFontSizeSp,
                    tajweedEnabled = settings.tajweedEnabled,
                    lastReadSurah = lastRead.first,
                    lastReadAyah = lastRead.second,
                    favoriteIds = favoriteIds,
                    onFontSizeChange = { viewModel.setQuranFontSize(it) },
                    onToggleTajweed = { viewModel.toggleTajweed(it) },
                    onBookmarkAyah = { s, a -> viewModel.recordReadingPosition(s, a) },
                    onToggleFavoriteAyah = { id, title, text, tafsir ->
                        viewModel.toggleFavorite(id, FavoriteTypes.AYAH, title, text, tafsir)
                    },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.AudioQuran -> AudioQuranScreen(
                    onBack = { viewModel.navigateBack() }
                )

                is AppScreen.Adhkar -> AdhkarScreen(
                    initialCategory = screen.initialCategory,
                    favoriteIds = favoriteIds,
                    onToggleFavorite = { id, type, title, content, sub ->
                        viewModel.toggleFavorite(id, type, title, content, sub)
                    },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.Tasbih -> TasbihScreen(
                    state = tasbihState,
                    phrases = viewModel.availableTasbihPhrases,
                    onIncrement = { viewModel.incrementTasbih() },
                    onSelectPhrase = { viewModel.selectTasbihPhrase(it) },
                    onSelectTarget = { viewModel.setTasbihTarget(it) },
                    onResetAndSave = { viewModel.resetTasbih(saveToLog = true) },
                    onOpenHistory = { viewModel.navigateTo(AppScreen.History) },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.PrayerTimes -> PrayerTimesScreen(
                    selectedCity = selectedCity,
                    methodIndex = calcMethodIndex,
                    prayerTimes = prayerTimes,
                    onSelectCity = { viewModel.selectCity(it) },
                    onSelectMethod = { viewModel.selectCalcMethod(it) },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.Duas -> DuasScreen(
                    favoriteIds = favoriteIds,
                    onToggleFavorite = { id, type, title, content, sub ->
                        viewModel.toggleFavorite(id, type, title, content, sub)
                    },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.Quiz -> QuizScreen(
                    totalXp = totalXp,
                    levelPair = viewModel.getQuizLevel(totalXp),
                    onQuizFinished = { cat, score, total ->
                        viewModel.recordQuizResult(cat, score, total)
                    },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.Stories -> StoriesScreen(
                    favoriteIds = favoriteIds,
                    onToggleFavorite = { id, type, title, content, sub ->
                        viewModel.toggleFavorite(id, type, title, content, sub)
                    },
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.CardStudio -> CardStudioScreen(
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.Settings -> SettingsScreen(
                    settings = settings,
                    onToggleTheme = { viewModel.toggleTheme(it) },
                    onFontSizeChange = { viewModel.setQuranFontSize(it) },
                    onToggleTajweed = { viewModel.toggleTajweed(it) },
                    onBack = { viewModel.navigateBack() }
                )
            }
        }
    }
}
