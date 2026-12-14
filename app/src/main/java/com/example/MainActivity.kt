package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.ClinicalTrainerTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.TrainerViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TrainerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClinicalTrainerTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val quizCases by viewModel.quizCases.collectAsState()
                val currentCaseIndex by viewModel.currentCaseIndex.collectAsState()
                val selectedOptionId by viewModel.selectedOptionId.collectAsState()
                val isAnswerSubmitted by viewModel.isAnswerSubmitted.collectAsState()
                val completedCasesCount by viewModel.completedCasesCount.collectAsState()
                val sessionCorrectCount by viewModel.sessionCorrectCount.collectAsState()
                val selectedCategoryTitle by viewModel.selectedCategoryTitle.collectAsState()

                when (currentScreen) {
                    AppScreen.WELCOME -> {
                        WelcomeScreen(
                            onEnterApp = { viewModel.enterApp() }
                        )
                    }
                    AppScreen.HOME -> {
                        HomeScreen(
                            completedCount = completedCasesCount,
                            onStartRandom = { viewModel.startRandomQuiz() },
                            onSelectCategory = { key, title ->
                                viewModel.startCategoryQuiz(key, title)
                            }
                        )
                    }
                    AppScreen.QUIZ -> {
                        QuizScreen(
                            categoryTitle = selectedCategoryTitle,
                            cases = quizCases,
                            currentIndex = currentCaseIndex,
                            selectedOptionId = selectedOptionId,
                            isAnswerSubmitted = isAnswerSubmitted,
                            onSelectOption = { optionId -> viewModel.selectOption(optionId) },
                            onNextCase = { viewModel.nextCase() },
                            onBack = { viewModel.goToHome() }
                        )
                    }
                    AppScreen.RESULT -> {
                        ResultScreen(
                            correctCount = sessionCorrectCount,
                            totalCases = quizCases.size,
                            onHome = { viewModel.goToHome() },
                            onRetry = { viewModel.startRandomQuiz() }
                        )
                    }
                }
            }
        }
    }
}
