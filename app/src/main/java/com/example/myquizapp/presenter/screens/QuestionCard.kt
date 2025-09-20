package com.example.myquizapp.presenter.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myquizapp.presenter.QuizViewModel
import com.example.myquizapp.presenter.screens.state.QuizUiState
import com.example.myquizapp.presenter.screens.state.QuizAction

@Composable
fun QuestionCard(
    uiState: QuizUiState,
    viewModel: QuizViewModel,
    modifier: Modifier = Modifier
) {
    val currentQuestion = uiState.questions.getOrNull(uiState.currentQuestionIndex)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            currentQuestion?.let { question ->
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))


                question.options.forEachIndexed { index, option ->
                    OptionCard(
                        text = option,
                        index = index,
                        isSelected = uiState.selectedOptionIndex == index,
                        isCorrect = question.correctOptionIndex == index,
                        isAnswerRevealed = uiState.isAnswerRevealed,
                        onClick = {
                            if (!uiState.isAnswerRevealed) {
                                viewModel.handleAction(QuizAction.SelectOption(index))
                            }
                        }
                    )
                }


                AnimatedVisibility(
                    visible = uiState.isAnswerRevealed,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    AnswerFeedback(
                        isCorrect = viewModel.isCurrentAnswerCorrect(),
                        correctOption = question.options[question.correctOptionIndex]
                    )
                }
            }
        }
    }
}