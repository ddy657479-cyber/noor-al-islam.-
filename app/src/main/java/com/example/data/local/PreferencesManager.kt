package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var quranFontSizeSp: Float
        get() = prefs.getFloat(KEY_QURAN_FONT_SIZE, 24f)
        set(value) = prefs.edit().putFloat(KEY_QURAN_FONT_SIZE, value.coerceIn(18f, 36f)).apply()

    var tajweedEnabled: Boolean
        get() = prefs.getBoolean(KEY_TAJWEED_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_TAJWEED_ENABLED, value).apply()

    var lastReadSurah: Int
        get() = prefs.getInt(KEY_LAST_SURAH, 1)
        set(value) = prefs.edit().putInt(KEY_LAST_SURAH, value).apply()

    var lastReadAyah: Int
        get() = prefs.getInt(KEY_LAST_AYAH, 1)
        set(value) = prefs.edit().putInt(KEY_LAST_AYAH, value).apply()

    var tasbihPhrase: String
        get() = prefs.getString(KEY_TASBIH_PHRASE, "سبحان الله") ?: "سبحان الله"
        set(value) = prefs.edit().putString(KEY_TASBIH_PHRASE, value).apply()

    var tasbihCount: Int
        get() = prefs.getInt(KEY_TASBIH_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_TASBIH_COUNT, value).apply()

    var tasbihTarget: Int
        get() = prefs.getInt(KEY_TASBIH_TARGET, 33)
        set(value) = prefs.edit().putInt(KEY_TASBIH_TARGET, value).apply()

    var tasbihTotalLifetime: Int
        get() = prefs.getInt(KEY_TASBIH_LIFETIME, 0)
        set(value) = prefs.edit().putInt(KEY_TASBIH_LIFETIME, value).apply()

    var totalQuizXp: Int
        get() = prefs.getInt(KEY_QUIZ_XP, 0)
        set(value) = prefs.edit().putInt(KEY_QUIZ_XP, value).apply()

    var selectedCityId: String
        get() = prefs.getString(KEY_CITY_ID, "makkah") ?: "makkah"
        set(value) = prefs.edit().putString(KEY_CITY_ID, value).apply()

    var calculationMethodIndex: Int
        get() = prefs.getInt(KEY_CALC_METHOD, 0)
        set(value) = prefs.edit().putInt(KEY_CALC_METHOD, value).apply()

    var dailyAyahOffset: Int
        get() = prefs.getInt(KEY_DAILY_AYAH_OFFSET, 0)
        set(value) = prefs.edit().putInt(KEY_DAILY_AYAH_OFFSET, value).apply()

    companion object {
        private const val PREFS_NAME = "noor_al_islam_prefs"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_QURAN_FONT_SIZE = "quran_font_size"
        private const val KEY_TAJWEED_ENABLED = "tajweed_enabled"
        private const val KEY_LAST_SURAH = "last_read_surah"
        private const val KEY_LAST_AYAH = "last_read_ayah"
        private const val KEY_TASBIH_PHRASE = "tasbih_phrase"
        private const val KEY_TASBIH_COUNT = "tasbih_count"
        private const val KEY_TASBIH_TARGET = "tasbih_target"
        private const val KEY_TASBIH_LIFETIME = "tasbih_lifetime"
        private const val KEY_QUIZ_XP = "total_quiz_xp"
        private const val KEY_CITY_ID = "selected_city_id"
        private const val KEY_CALC_METHOD = "calc_method_index"
        private const val KEY_DAILY_AYAH_OFFSET = "daily_ayah_offset"
    }
}
