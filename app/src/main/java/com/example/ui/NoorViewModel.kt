package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.PrayerCitiesData
import com.example.data.content.QuranSurahsList
import com.example.data.content.QuranVersesData
import com.example.data.local.AppDatabase
import com.example.data.local.FavoriteItemEntity
import com.example.data.local.NoorRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.QuizScoreEntity
import com.example.data.local.ReadingLogEntity
import com.example.data.local.TasbihLogEntity
import com.example.data.model.CityLocation
import com.example.data.model.DailyAyah
import com.example.data.model.DhikrCategory
import com.example.data.model.FavoriteTypes
import com.example.data.model.PrayerTimesResult
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object Favorites : AppScreen
    data object History : AppScreen
    data object About : AppScreen
    data object QuranList : AppScreen
    data class QuranReader(val surahNumber: Int) : AppScreen
    data object AudioQuran : AppScreen
    data class Adhkar(val initialCategory: DhikrCategory) : AppScreen
    data object Tasbih : AppScreen
    data object PrayerTimes : AppScreen
    data object Duas : AppScreen
    data object Quiz : AppScreen
    data object Stories : AppScreen
    data object CardStudio : AppScreen
    data object Settings : AppScreen
}

data class SettingsState(
    val isDarkTheme: Boolean = true,
    val quranFontSizeSp: Float = 24f,
    val tajweedEnabled: Boolean = true
)

data class TasbihState(
    val phrase: String = "سبحان الله",
    val count: Int = 0,
    val target: Int = 33,
    val totalLifetime: Int = 0
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefs = PreferencesManager(application)
    private val repository = NoorRepository(db, prefs)

    val availableTasbihPhrases = listOf(
        "سبحان الله",
        "الحمد لله",
        "الله أكبر",
        "لا إله إلا الله",
        "أستغفر الله",
        "سبحان الله وبحمده",
        "لا حول ولا قوة إلا بالله",
        "اللهم صل وسلم على نبينا محمد"
    )

    // Backstack navigation state (simple, clean, 100% type-safe with BackHandler support)
    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Home))
    val screenStack: StateFlow<List<AppScreen>> = _screenStack.asStateFlow()

    val currentScreen: AppScreen get() = _screenStack.value.last()

    fun navigateTo(screen: AppScreen) {
        val current = _screenStack.value
        if (screen is AppScreen.Home || screen is AppScreen.Favorites ||
            screen is AppScreen.History || screen is AppScreen.About
        ) {
            _screenStack.value = listOf(screen)
        } else if (current.lastOrNull() != screen) {
            _screenStack.value = current + screen
        }
    }

    fun navigateBack(): Boolean {
        val current = _screenStack.value
        return if (current.size > 1) {
            _screenStack.value = current.dropLast(1)
            true
        } else if (current.lastOrNull() != AppScreen.Home) {
            _screenStack.value = listOf(AppScreen.Home)
            true
        } else {
            false
        }
    }

    // Reactive Room flows
    val favorites: StateFlow<List<FavoriteItemEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihLogs: StateFlow<List<TasbihLogEntity>> = repository.tasbihLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizScores: StateFlow<List<QuizScoreEntity>> = repository.quizScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingLogs: StateFlow<List<ReadingLogEntity>> = repository.readingLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings
    private val _settings = MutableStateFlow(
        SettingsState(
            isDarkTheme = prefs.isDarkTheme,
            quranFontSizeSp = prefs.quranFontSizeSp,
            tajweedEnabled = prefs.tajweedEnabled
        )
    )
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    fun toggleTheme(isDark: Boolean) {
        prefs.isDarkTheme = isDark
        _settings.value = _settings.value.copy(isDarkTheme = isDark)
    }

    fun setQuranFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(18f, 36f)
        prefs.quranFontSizeSp = clamped
        _settings.value = _settings.value.copy(quranFontSizeSp = clamped)
    }

    fun toggleTajweed(enabled: Boolean) {
        prefs.tajweedEnabled = enabled
        _settings.value = _settings.value.copy(tajweedEnabled = enabled)
    }

    // Last read Quran position
    private val _lastReadPosition = MutableStateFlow(prefs.lastReadSurah to prefs.lastReadAyah)
    val lastReadPosition: StateFlow<Pair<Int, Int>> = _lastReadPosition.asStateFlow()

    fun recordReadingPosition(surahNumber: Int, ayahNumber: Int) {
        val surahName = QuranSurahsList.findByNumber(surahNumber).nameArabic
        _lastReadPosition.value = surahNumber to ayahNumber
        viewModelScope.launch {
            repository.saveReadingPosition(surahNumber, surahName, ayahNumber)
        }
    }

    // Daily Ayah
    private val _dailyAyahOffset = MutableStateFlow(prefs.dailyAyahOffset)
    private val _dailyAyah = MutableStateFlow(QuranVersesData.getDailyAyah(prefs.dailyAyahOffset))
    val dailyAyah: StateFlow<DailyAyah> = _dailyAyah.asStateFlow()

    fun nextDailyAyah() {
        val next = (_dailyAyahOffset.value + 1) % QuranVersesData.dailyAyahs.size
        _dailyAyahOffset.value = next
        prefs.dailyAyahOffset = next
        _dailyAyah.value = QuranVersesData.getDailyAyah(next)
    }

    // Favorites actions
    fun toggleFavorite(
        id: String,
        type: String,
        title: String,
        content: String,
        subtitle: String
    ) {
        val isFav = favorites.value.any { it.id == id }
        viewModelScope.launch {
            repository.toggleFavorite(id, type, title, content, subtitle, isFav)
        }
    }

    fun toggleDailyAyahFavorite(ayah: DailyAyah) {
        val id = "ayah_${ayah.surahNumber}_${ayah.ayahNumber}"
        toggleFavorite(
            id = id,
            type = FavoriteTypes.AYAH,
            title = "${ayah.surahName} - الآية ${ayah.ayahNumber}",
            content = ayah.text,
            subtitle = ayah.tafsir
        )
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repository.removeFavorite(id)
        }
    }

    // Tasbih
    private val _tasbihState = MutableStateFlow(
        TasbihState(
            phrase = prefs.tasbihPhrase,
            count = prefs.tasbihCount,
            target = prefs.tasbihTarget,
            totalLifetime = prefs.tasbihTotalLifetime
        )
    )
    val tasbihState: StateFlow<TasbihState> = _tasbihState.asStateFlow()

    fun incrementTasbih() {
        val current = _tasbihState.value
        val newCount = current.count + 1
        val newLifetime = current.totalLifetime + 1
        prefs.tasbihCount = newCount
        prefs.tasbihTotalLifetime = newLifetime
        _tasbihState.value = current.copy(count = newCount, totalLifetime = newLifetime)
        vibrateLight(completedTarget = newCount == current.target)
    }

    fun selectTasbihPhrase(phrase: String) {
        val current = _tasbihState.value
        if (current.count > 0 && current.phrase != phrase) {
            saveCurrentTasbihToHistory()
        }
        prefs.tasbihPhrase = phrase
        prefs.tasbihCount = 0
        _tasbihState.value = current.copy(phrase = phrase, count = 0)
    }

    fun setTasbihTarget(target: Int) {
        prefs.tasbihTarget = target
        _tasbihState.value = _tasbihState.value.copy(target = target)
    }

    fun resetTasbih(saveToLog: Boolean = true) {
        val current = _tasbihState.value
        if (saveToLog && current.count > 0) {
            viewModelScope.launch {
                repository.saveTasbihSession(current.phrase, current.count, current.target)
            }
        }
        prefs.tasbihCount = 0
        _tasbihState.value = current.copy(count = 0)
    }

    private fun saveCurrentTasbihToHistory() {
        val current = _tasbihState.value
        if (current.count > 0) {
            viewModelScope.launch {
                repository.saveTasbihSession(current.phrase, current.count, current.target)
            }
        }
    }

    fun clearTasbihLogs() {
        viewModelScope.launch { repository.clearTasbihLogs() }
    }

    fun clearReadingLogs() {
        viewModelScope.launch { repository.clearReadingLogs() }
    }

    // Quiz XP & Levels
    private val _totalXp = MutableStateFlow(prefs.totalQuizXp)
    val totalXp: StateFlow<Int> = _totalXp.asStateFlow()

    fun getQuizLevel(xp: Int): Pair<Int, String> = when {
        xp < 50 -> 1 to "طالب علم مبتدئ"
        xp < 150 -> 2 to "قارئ مجتهد"
        xp < 300 -> 3 to "حافظ متميز"
        xp < 500 -> 4 to "باحث في السيرة"
        else -> 5 to "عالم متألق"
    }

    fun recordQuizResult(categoryTitle: String, score: Int, total: Int) {
        val xpEarned = score * 15
        viewModelScope.launch {
            repository.saveQuizScore(categoryTitle, score, total, xpEarned)
            _totalXp.value = prefs.totalQuizXp
        }
    }

    // Prayer Times & Qibla (100% offline astronomical calculation)
    private val _selectedCity = MutableStateFlow(PrayerCitiesData.findById(prefs.selectedCityId))
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _calcMethodIndex = MutableStateFlow(prefs.calculationMethodIndex)
    val calcMethodIndex: StateFlow<Int> = _calcMethodIndex.asStateFlow()

    private val _prayerTimes = MutableStateFlow(
        PrayerTimeCalculator.calculate(_selectedCity.value, _calcMethodIndex.value)
    )
    val prayerTimes: StateFlow<PrayerTimesResult> = _prayerTimes.asStateFlow()

    fun selectCity(city: CityLocation) {
        prefs.selectedCityId = city.id
        _selectedCity.value = city
        _prayerTimes.value = PrayerTimeCalculator.calculate(city, _calcMethodIndex.value)
    }

    fun selectCalcMethod(index: Int) {
        prefs.calculationMethodIndex = index
        _calcMethodIndex.value = index
        _prayerTimes.value = PrayerTimeCalculator.calculate(_selectedCity.value, index)
    }

    private fun vibrateLight(completedTarget: Boolean) {
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val duration = if (completedTarget) 140L else 28L
                val amplitude = if (completedTarget) 220 else 90
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (completedTarget) 140L else 28L)
            }
        } catch (_: Exception) {
            // Device may lack vibrator hardware
        }
    }
}
