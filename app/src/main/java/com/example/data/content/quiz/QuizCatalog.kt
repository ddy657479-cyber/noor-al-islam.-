package com.example.data.content.quiz

import com.example.data.model.QuizDefinition
import com.example.data.model.QuizQuestion

object QuizCatalog {
    val allQuizzes: List<QuizDefinition> =
        QuizBankPart1.quizzes +
            QuizBankPart2.quizzes +
            QuizBankPart3.quizzes +
            QuizBankPart4.quizzes

    val allQuestions: List<QuizQuestion> = allQuizzes.flatMap { it.questions }

    fun findQuiz(id: String): QuizDefinition =
        allQuizzes.find { it.id == id } ?: allQuizzes.first()
}
