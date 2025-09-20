package com.example.myquizapp.presenter.screens.state

import com.example.myquizapp.domain.model.QuestionUIModel

data class QuizUiState(
    val questions: List<QuestionUIModel> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val correctAnswers: Int = 0,
    val skippedQuestions: List<Int> = emptyList(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val isStreakBadgeActive: Boolean = false,
    val isQuizCompleted: Boolean = false,
    val showStreakAnimation: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)


sealed class QuizAction {
    data class SelectOption(val optionIndex: Int) : QuizAction()
    object SkipQuestion : QuizAction()
    object NextQuestion : QuizAction()
    object RestartQuiz : QuizAction()
}