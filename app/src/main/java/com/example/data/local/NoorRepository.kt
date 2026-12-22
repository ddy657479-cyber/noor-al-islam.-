package com.example.data.local

import kotlinx.coroutines.flow.Flow

class NoorRepository(
    private val database: AppDatabase,
    val prefs: PreferencesManager
) {
    private val favoriteDao = database.favoriteDao()
    private val tasbihLogDao = database.tasbihLogDao()
    private val quizScoreDao = database.quizScoreDao()
    private val readingLogDao = database.readingLogDao()

    val allFavorites: Flow<List<FavoriteItemEntity>> = favoriteDao.getAllFavorites()
    val tasbihLogs: Flow<List<TasbihLogEntity>> = tasbihLogDao.getAllLogs()
    val quizScores: Flow<List<QuizScoreEntity>> = quizScoreDao.getAllScores()
    val readingLogs: Flow<List<ReadingLogEntity>> = readingLogDao.getAllLogs()

    suspend fun toggleFavorite(
        id: String,
        type: String,
        title: String,
        content: String,
        subtitle: String,
        currentlyFavorite: Boolean
    ) {
        if (currentlyFavorite) {
            favoriteDao.deleteFavoriteById(id)
        } else {
            favoriteDao.insertFavorite(
                FavoriteItemEntity(
                    id = id,
                    itemType = type,
                    title = title,
                    content = content,
                    subtitle = subtitle
                )
            )
        }
    }

    suspend fun removeFavorite(id: String) = favoriteDao.deleteFavoriteById(id)

    suspend fun saveTasbihSession(phrase: String, count: Int, target: Int) {
        if (count > 0) {
            tasbihLogDao.insertLog(
                TasbihLogEntity(
                    dhikrText = phrase,
                    count = count,
                    target = target
                )
            )
        }
    }

    suspend fun clearTasbihLogs() = tasbihLogDao.clearLogs()

    suspend fun saveQuizScore(categoryTitle: String, score: Int, total: Int, xpEarned: Int) {
        quizScoreDao.insertScore(
            QuizScoreEntity(
                categoryTitle = categoryTitle,
                score = score,
                totalQuestions = total,
                xpEarned = xpEarned
            )
        )
        prefs.totalQuizXp += xpEarned
    }

    suspend fun saveReadingPosition(surahNumber: Int, surahName: String, ayahNumber: Int) {
        prefs.lastReadSurah = surahNumber
        prefs.lastReadAyah = ayahNumber
        readingLogDao.insertLog(
            ReadingLogEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber
            )
        )
    }

    suspend fun clearReadingLogs() = readingLogDao.clearLogs()
}
