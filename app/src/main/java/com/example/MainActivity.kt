package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.content.MushafPagesData
import com.example.data.model.FavoriteTypes
import com.example.notifications.NoorNotificationScheduler
import com.example.ui.AppScreen
import com.example.ui.NoorViewModel
import com.example.ui.components.NoorBottomBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.CardStudioScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MushafReaderScreen
import com.example.ui.screens.NoorSplashScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuizHubScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.NoorAlIslamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NoorNotificationScheduler.ensureChannels(this)

        setContent {
            val viewModel: NoorViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            NoorAlIslamTheme(darkTheme = settings.isDarkTheme) {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        (fadeIn(tween(420)) + scaleIn(tween(420), initialScale = 0.96f)) togetherWith
                            (fadeOut(tween(360)) + scaleOut(tween(360), targetScale = 1.05f))
                    },
                    label = "splash_to_home"
                ) { isSplash ->
                    if (isSplash) {
                        NoorSplashScreen(onFinish = { showSplash = false })
                    } else {
                        NoorAppRoot(viewModel = viewModel)
                    }
                }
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
    val quizBestScores by viewModel.quizBestScores.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lastReadPage by viewModel.lastReadPage.collectAsStateWithLifecycle()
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
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val isTopTab = (targetState is AppScreen.Home || targetState is AppScreen.Favorites ||
                        targetState is AppScreen.History || targetState is AppScreen.About) &&
                        (initialState is AppScreen.Home || initialState is AppScreen.Favorites ||
                            initialState is AppScreen.History || initialState is AppScreen.About)
                    val isZoomDetail = targetState is AppScreen.QuranReader ||
                        targetState is AppScreen.QuizPlay ||
                        targetState is AppScreen.Stories ||
                        initialState is AppScreen.QuranReader ||
                        initialState is AppScreen.QuizPlay ||
                        initialState is AppScreen.Stories
                    when {
                        isTopTab -> fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        isZoomDetail -> (fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.94f)) togetherWith
                            (fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 1.03f))
                        else -> (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 10 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 14 })
                    }
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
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
                        lastReadPage = lastReadPage,
                        onOpenPage = { pg ->
                            val s = MushafPagesData.getPrimarySurahForPage(pg).number
                            viewModel.navigateTo(AppScreen.QuranReader(surahNumber = s, initialPage = pg))
                        },
                        onOpenSurah = { surahNo ->
                            val pg = MushafPagesData.getStartPageForSurah(surahNo)
                            viewModel.navigateTo(AppScreen.QuranReader(surahNumber = surahNo, initialPage = pg))
                        },
                        onBack = { viewModel.navigateBack() }
                    )

                    is AppScreen.QuranReader -> {
                        val startPg = if (screen.initialPage in 1..MushafPagesData.TOTAL_PAGES) {
                            screen.initialPage
                        } else {
                            MushafPagesData.getStartPageForSurah(screen.surahNumber)
                        }
                        MushafReaderScreen(
                            initialPage = startPg,
                            fontSizeSp = settings.quranFontSizeSp,
                            tajweedEnabled = settings.tajweedEnabled,
                            favoriteIds = favoriteIds,
                            onFontSizeChange = { viewModel.setQuranFontSize(it) },
                            onToggleTajweed = { viewModel.toggleTajweed(it) },
                            onPageSettled = { pg -> viewModel.recordReadingPage(pg) },
                            onBookmarkAyah = { s, a -> viewModel.recordReadingPosition(s, a) },
                            onToggleFavorite = { id, type, title, content, sub ->
                                viewModel.toggleFavorite(id, type, title, content, sub)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AppScreen.Hadiths -> HadithScreen(
                        favoriteIds = favoriteIds,
                        onToggleFavorite = { id, type, title, content, sub ->
                            viewModel.toggleFavorite(id, type, title, content, sub)
                        },
                        onBack = { viewModel.navigateBack() }
                    )

                    AppScreen.GlobalSearch -> GlobalSearchScreen(
                        onNavigate = { viewModel.navigateTo(it) },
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

                    AppScreen.QuizHub -> QuizHubScreen(
                        totalXp = totalXp,
                        levelPair = viewModel.getQuizLevel(totalXp),
                        bestScores = quizBestScores,
                        onStartQuiz = { quizId -> viewModel.navigateTo(AppScreen.QuizPlay(quizId)) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is AppScreen.QuizPlay -> QuizPlayScreen(
                        quizId = screen.quizId,
                        onQuizFinished = { quizId, title, score, total ->
                            viewModel.recordQuizResult(quizId, title, score, total)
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
                        onTogglePrayerNotifications = { viewModel.setPrayerNotifications(it) },
                        onToggleMorningNotif = { viewModel.setMorningAdhkarNotification(it) },
                        onToggleEveningNotif = { viewModel.setEveningAdhkarNotification(it) },
                        onMorningTimeChange = { h, m -> viewModel.setMorningNotificationTime(h, m) },
                        onEveningTimeChange = { h, m -> viewModel.setEveningNotificationTime(h, m) },
                        onTestNotification = { viewModel.sendTestNotification() },
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }
        }
    }
}
