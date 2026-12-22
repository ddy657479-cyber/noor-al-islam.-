package com.example.data.content

import android.content.Context
import com.example.data.model.Ayah
import com.example.data.model.SurahMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Standard 604-page Madinah Mushaf backed 100% locally by `app/src/main/assets/quran_pages.json`
 * containing all 114 Surahs, 6,236 authentic Uthmani ayahs, exact Mushaf page numbers,
 * Juz numbers, and Al-Tafsir Al-Muyassar simplified Arabic tafsir.
 */
object MushafPagesData {
    const val TOTAL_PAGES = 604

    val surahStartPages: IntArray = intArrayOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208,
        221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404,
        411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518,
        520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568,
        570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594,
        595, 595, 596, 596, 597, 597, 598, 598, 599, 599,
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603,
        603, 604, 604, 604
    )

    val juzStartPages: IntArray = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    @Volatile
    private var pagesCache: Map<Int, List<Ayah>>? = null

    @Volatile
    private var ayahPageIndexCache: Map<Int, Int>? = null

    private fun ayahKey(surah: Int, ayah: Int): Int = surah * 1000 + ayah

    fun isLoaded(): Boolean = pagesCache != null

    /**
     * Parses `assets/quran_pages.json` once on an IO thread and caches all 604 pages in memory.
     */
    suspend fun ensureLoaded(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (pagesCache != null) return@withContext true
        loadInternal(context)
        pagesCache?.isNotEmpty() == true
    }

    fun getAyahsForPage(context: Context, page: Int): List<Ayah> {
        val p = page.coerceIn(1, TOTAL_PAGES)
        val cached = pagesCache ?: loadInternal(context)
        return cached[p] ?: emptyList()
    }

    fun getExactPageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        val index = ayahPageIndexCache
        if (index != null) {
            index[ayahKey(surahNumber, ayahNumber)]?.let { return it }
        }
        return estimatePageForAyah(surahNumber, ayahNumber)
    }

    fun getStartPageForSurah(surahNumber: Int): Int {
        val idx = (surahNumber - 1).coerceIn(0, surahStartPages.lastIndex)
        return surahStartPages[idx]
    }

    fun getEndPageForSurah(surahNumber: Int): Int {
        if (surahNumber >= 114) return TOTAL_PAGES
        val nextStart = getStartPageForSurah(surahNumber + 1)
        val currStart = getStartPageForSurah(surahNumber)
        return if (nextStart > currStart) nextStart - 1 else currStart
    }

    fun getStartPageForJuz(juz: Int): Int {
        val idx = (juz - 1).coerceIn(0, juzStartPages.lastIndex)
        return juzStartPages[idx]
    }

    fun getJuzForPage(page: Int): Int {
        val p = page.coerceIn(1, TOTAL_PAGES)
        var juz = 1
        for (i in juzStartPages.indices) {
            if (p >= juzStartPages[i]) juz = i + 1 else break
        }
        return juz
    }

    fun getSurahsStartingOnPage(page: Int): List<SurahMeta> {
        val p = page.coerceIn(1, TOTAL_PAGES)
        return QuranSurahsList.surahs.filter { getStartPageForSurah(it.number) == p }
    }

    fun getPrimarySurahForPage(page: Int): SurahMeta {
        val p = page.coerceIn(1, TOTAL_PAGES)
        var match = 1
        for (i in surahStartPages.indices) {
            if (p >= surahStartPages[i]) match = i + 1 else break
        }
        return QuranSurahsList.findByNumber(match)
    }

    fun estimatePageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        ayahPageIndexCache?.get(ayahKey(surahNumber, ayahNumber))?.let { return it }
        val meta = QuranSurahsList.findByNumber(surahNumber)
        val start = getStartPageForSurah(surahNumber)
        val end = getEndPageForSurah(surahNumber)
        if (end <= start || meta.ayahCount <= 1) return start
        val ratio = ((ayahNumber - 1).coerceIn(0, meta.ayahCount - 1)).toDouble() / (meta.ayahCount - 1).toDouble()
        return (start + (ratio * (end - start))).toInt().coerceIn(start, end)
    }

    private fun loadInternal(context: Context): Map<Int, List<Ayah>> {
        pagesCache?.let { return it }
        return synchronized(this) {
            pagesCache?.let { return it }
            val result = HashMap<Int, List<Ayah>>(TOTAL_PAGES)
            val ayahIdx = HashMap<Int, Int>(6250)
            try {
                val jsonText = context.assets.open("quran_pages.json").bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val root = JSONObject(jsonText)
                for (pg in 1..TOTAL_PAGES) {
                    val arr = root.optJSONArray(pg.toString()) ?: continue
                    val list = ArrayList<Ayah>(arr.length())
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val s = obj.getInt("s")
                        val a = obj.getInt("a")
                        val t = obj.getString("t")
                        val tf = obj.optString("tf", "")
                        list.add(
                            Ayah(
                                surahNumber = s,
                                numberInSurah = a,
                                text = t,
                                tafsir = tf,
                                tajweedTip = "",
                                hasFullSet = true
                            )
                        )
                        ayahIdx[ayahKey(s, a)] = pg
                    }
                    result[pg] = list
                }
            } catch (_: Exception) {
                // Keep empty map on unexpected asset read failure
            }
            ayahPageIndexCache = ayahIdx
            pagesCache = result
            result
        }
    }

    /** Formats ASCII digits into Eastern Arabic-Indic digits (١٢٣). */
    fun toArabicDigits(value: Int): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return value.toString().map { ch ->
            if (ch in '0'..'9') map[ch - '0'] else ch
        }.joinToString("")
    }
}
