package com.example.myquizapp.presenter.screens

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.myquizapp.presenter.QuizViewModel
import com.example.myquizapp.presenter.screens.state.QuizUiState
import com.example.myquizapp.presenter.screens.state.QuizAction

@Composable
fun QuestionScreen(
    uiState: QuizUiState,
    viewModel: QuizViewModel
) {
    var dragOffset by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffset > 100) { // Swipe right threshold
                            viewModel.handleAction(QuizAction.SkipQuestion)
                        }
                        dragOffset = 0f
                    }
                ) { _, dragAmount ->
                    dragOffset += dragAmount
                }
            }
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        QuizHeader(uiState = uiState, viewModel = viewModel)

        Spacer(modifier = Modifier.height(20.dp))


        QuestionCard(
            uiState = uiState,
            viewModel = viewModel,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.height(20.dp))


        BottomActions(
            onSkip = { viewModel.handleAction(QuizAction.SkipQuestion) },
            isAnswerRevealed = uiState.isAnswerRevealed
        )
    }
}