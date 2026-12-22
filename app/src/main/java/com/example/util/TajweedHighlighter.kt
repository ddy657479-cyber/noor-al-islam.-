package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.GoldBright
import com.example.ui.theme.TajweedGhunnah
import com.example.ui.theme.TajweedIdgham
import com.example.ui.theme.TajweedMadd
import com.example.ui.theme.TajweedQalqalah

object TajweedHighlighter {
    private const val SHADDA = '\u0651'
    private const val SUKUN = '\u0652'
    private const val QURAN_SUKUN = '\u06E1'
    private const val MADDA_ABOVE = '\u0653'
    private const val SUPERSCRIPT_ALIF = '\u0670'
    private val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val waqfMarks = setOf('ۖ', 'ۗ', 'ۚ', 'ۛ', 'ۜ', 'ۙ', 'ۘ', '۩')

    fun highlight(
        text: String,
        enabled: Boolean,
        baseColor: Color,
        waqfColor: Color = GoldBright
    ): AnnotatedString {
        if (!enabled) {
            return AnnotatedString(text, spanStyle = SpanStyle(color = baseColor))
        }

        return buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = baseColor), 0, text.length)

            var i = 0
            while (i < text.length) {
                val c = text[i]
                val next = text.getOrNull(i + 1)
                val next2 = text.getOrNull(i + 2)

                when {
                    c in waqfMarks -> {
                        addStyle(
                            SpanStyle(color = waqfColor, fontWeight = FontWeight.Bold),
                            i, i + 1
                        )
                    }
                    (c == 'ن' || c == 'م') && next == SHADDA -> {
                        val end = (i + 3).coerceAtMost(text.length)
                        addStyle(SpanStyle(color = TajweedGhunnah), i, end)
                        i = end - 1
                    }
                    c in qalqalahLetters && (next == SUKUN || next == QURAN_SUKUN) -> {
                        val end = (i + 2).coerceAtMost(text.length)
                        addStyle(SpanStyle(color = TajweedQalqalah), i, end)
                        i = end - 1
                    }
                    next == MADDA_ABOVE || next == SUPERSCRIPT_ALIF -> {
                        val end = (i + 2).coerceAtMost(text.length)
                        addStyle(SpanStyle(color = TajweedMadd), i, end)
                        i = end - 1
                    }
                    c == 'ن' && (next == SUKUN || next == QURAN_SUKUN) && next2 != null &&
                        (next2 == ' ' || next2 in listOf('ي', 'ر', 'م', 'ل', 'و', 'ن')) -> {
                        val end = (i + 2).coerceAtMost(text.length)
                        addStyle(SpanStyle(color = TajweedIdgham), i, end)
                    }
                }
                i++
            }
        }
    }
}
