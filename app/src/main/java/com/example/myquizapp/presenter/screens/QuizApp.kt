package com.example.myquizapp.presenter.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myquizapp.presenter.QuizViewModel
import com.example.myquizapp.presenter.screens.state.QuizAction

@Composable
fun QuizApp(viewModel: QuizViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF6366F1),
            secondary = Color(0xFF8B5CF6),
            tertiary = Color(0xFFEC4899),
            background = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            onSurface = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E293B)
                        )
                    )
                )
        ) {
            when {
                uiState.isLoading ->{
                    LoadingIndicator()
                }
                !uiState.error.isNullOrEmpty() -> {
                    ErrorScreen(message = uiState.error?:"Unknown Error"){
                        viewModel.loadQuestions()
                    }
                }
                uiState.isQuizCompleted -> {
                    ResultsScreen(
                        uiState = uiState,
                        onRestart = { viewModel.handleAction(QuizAction.RestartQuiz) }
                    )
                }
                else -> {
                    QuestionScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }

            if (uiState.showStreakAnimation) {
                StreakAnimationOverlay()
            }
        }
    }
}

@Composable
fun BottomActions(
    onSkip: () -> Unit,
    isAnswerRevealed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onSkip,
            enabled = !isAnswerRevealed,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White.copy(alpha = 0.8f)
            ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Skip",
                    modifier = Modifier.size(18.dp)
                )
                Text("Skip")
            }
        }

        if (!isAnswerRevealed) {
            Text(
                text = "← Swipe right to skip",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}




@Composable
fun LoadingIndicator(){
    Box (modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("❌ $message", color = Color.Red)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
