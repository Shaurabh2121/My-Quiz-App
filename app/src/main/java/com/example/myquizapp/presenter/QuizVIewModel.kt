package com.example.myquizapp.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myquizapp.domain.model.QuestionUIModel
import com.example.myquizapp.domain.usecases.GetQuestionsUseCase
import com.example.myquizapp.presenter.screens.state.QuizUiState
import com.example.myquizapp.presenter.screens.state.QuizAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var autoAdvanceJob: Job? = null

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = getQuestionsUseCase()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(questions = result.data, isLoading = false, error = null)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun handleAction(action: QuizAction) {
        when (action) {
            is QuizAction.SelectOption -> selectOption(action.optionIndex)
            is QuizAction.SkipQuestion -> skipQuestion()
            is QuizAction.NextQuestion -> nextQuestion()
            is QuizAction.RestartQuiz -> restartQuiz()
        }
    }

    private fun selectOption(optionIndex: Int) {
        val currentState = _uiState.value

        if (currentState.isAnswerRevealed) return

        val currentQuestion = getCurrentQuestion() ?: return
        val isCorrect = optionIndex == currentQuestion.correctOptionIndex

        val newStreak = if (isCorrect) currentState.currentStreak + 1 else 0
        val newLongestStreak = maxOf(currentState.longestStreak, newStreak)
        val isStreakBadgeActive = newStreak >= 3

        val showStreakAnimation = newStreak == 3 && currentState.currentStreak == 2

        _uiState.value = currentState.copy(
            selectedOptionIndex = optionIndex,
            isAnswerRevealed = true,
            correctAnswers = if (isCorrect) currentState.correctAnswers + 1 else currentState.correctAnswers,
            currentStreak = newStreak,
            longestStreak = newLongestStreak,
            isStreakBadgeActive = isStreakBadgeActive,
            showStreakAnimation = showStreakAnimation
        )

        autoAdvanceJob?.cancel()
        autoAdvanceJob = viewModelScope.launch {
            delay(2000)
            nextQuestion()
        }

        if (showStreakAnimation) {
            viewModelScope.launch {
                delay(1500)
                _uiState.value = _uiState.value.copy(showStreakAnimation = false)
            }
        }
    }

    private fun skipQuestion() {
        val currentState = _uiState.value
        val newSkippedQuestions = currentState.skippedQuestions + currentState.currentQuestionIndex

        _uiState.value = currentState.copy(
            skippedQuestions = newSkippedQuestions,
            currentStreak = 0,
            isStreakBadgeActive = false
        )

        autoAdvanceJob?.cancel()
        nextQuestion()
    }

    private fun nextQuestion() {
        val currentState = _uiState.value
        val nextIndex = currentState.currentQuestionIndex + 1

        if (nextIndex >= currentState.questions.size) {
            _uiState.value = currentState.copy(
                isQuizCompleted = true
            )
        } else {
            _uiState.value = currentState.copy(
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null,
                isAnswerRevealed = false
            )
        }
    }

    private fun restartQuiz() {
        autoAdvanceJob?.cancel()
        _uiState.value = QuizUiState(questions = _uiState.value.questions, error = null, isLoading = false)
    }

    private fun getCurrentQuestion(): QuestionUIModel? {
        val currentState = _uiState.value
        return if (currentState.currentQuestionIndex < currentState.questions.size) {
            currentState.questions[currentState.currentQuestionIndex]
        } else null
    }

    fun getCurrentQuestionNumber(): Int = _uiState.value.currentQuestionIndex + 1

    fun getTotalQuestions(): Int = _uiState.value.questions.size

    fun getProgressPercentage(): Float {
        val total = getTotalQuestions()
        return if (total > 0) {
            (getCurrentQuestionNumber().toFloat() / total) * 100f
        } else 0f
    }

    fun isCurrentAnswerCorrect(): Boolean {
        val currentState = _uiState.value
        val currentQuestion = getCurrentQuestion()
        return currentQuestion?.correctOptionIndex == currentState.selectedOptionIndex
    }

    fun getStreakMessage(): String {
        return when (_uiState.value.currentStreak) {
            0 -> ""
            1 -> "Good start! 🎯"
            2 -> "You're on fire! 🔥"
            3 -> "STREAK MASTER! ⚡️"
            4 -> "UNSTOPPABLE! 🚀"
            5 -> "LEGENDARY! 👑"
            else -> "GODLIKE! ✨"
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoAdvanceJob?.cancel()
    }
}

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : Result<Nothing>()
}