package com.example.data.model

data class SurahMeta(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val ayahCount: Int,
    val revelationType: String, // "مكية" or "مدنية"
    val startJuz: Int,
    val themeNote: String = ""
)

data class Ayah(
    val surahNumber: Int,
    val numberInSurah: Int,
    val text: String,
    val tafsir: String,
    val tajweedTip: String = "",
    val hasFullSet: Boolean = true
)

data class DailyAyah(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val text: String,
    val tafsir: String
)

enum class DhikrCategory(val titleArabic: String, val subtitle: String) {
    MORNING("أذكار الصباح", "للبداية المباركة"),
    EVENING("أذكار المساء", "لراحة القلب"),
    SLEEP("أذكار النوم", "لسكينة الليل"),
    WAKEUP("أذكار الاستيقاظ", "لحمد الله والشكر"),
    AFTER_PRAYER("أذكار بعد الصلاة", "ختام الصلاة بالذكر")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val text: String,
    val targetCount: Int,
    val virtue: String,
    val reference: String
)

enum class DuaCategory(val titleArabic: String) {
    QURAN("أدعية من القرآن"),
    SUNNAH("أدعية من السنة"),
    PROPHETS("أدعية الأنبياء"),
    RELIEF("أدعية الكرب والفرج")
}

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val title: String,
    val text: String,
    val source: String
)

enum class HadithCategory(val titleArabic: String) {
    FAITH("الإيمان والنية"),
    PRAYER("الصلاة والذكر"),
    MANNERS("الأخلاق والآداب"),
    FAMILY("البر والصلة"),
    KNOWLEDGE("العلم والقرآن"),
    FASTING_CHARITY("الصيام والصدقة"),
    REPENTANCE("التوبة والرقائق"),
    TRUST("الأمانة والمعاملات")
}

data class HadithItem(
    val id: String,
    val category: HadithCategory,
    val text: String,
    val narrator: String,
    val source: String,
    val benefit: String
)

data class QuizDefinition(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val questions: List<QuizQuestion>
)

data class QuizQuestion(
    val id: String,
    val quizId: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class StoryCategory(val titleArabic: String) {
    PROPHETS("قصص الأنبياء"),
    SEERAH("السيرة النبوية"),
    SAHABA("مواقف الصحابة")
}

data class StoryItem(
    val id: String,
    val category: StoryCategory,
    val title: String,
    val summary: String,
    val body: String,
    val lessons: List<String>,
    val readTimeMinutes: Int
)

data class CityLocation(
    val id: String,
    val nameArabic: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

data class PrayerTimesResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val qiblaDegrees: Double
)

object FavoriteTypes {
    const val AYAH = "AYAH"
    const val QURAN_PAGE = "QURAN_PAGE"
    const val DUA = "DUA"
    const val DHIKR = "DHIKR"
    const val STORY = "STORY"
    const val HADITH = "HADITH"
}
