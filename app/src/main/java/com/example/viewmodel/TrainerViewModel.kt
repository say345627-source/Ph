package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.CasesData
import com.example.model.ClinicalCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppScreen {
    WELCOME,
    HOME,
    QUIZ,
    RESULT
}

enum class QuizMode {
    CATEGORY,
    RANDOM_5,
    ALL
}

class TrainerViewModel : ViewModel() {

    private val _currentScreen = MutableStateFlow(AppScreen.WELCOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _quizCases = MutableStateFlow<List<ClinicalCase>>(emptyList())
    val quizCases: StateFlow<List<ClinicalCase>> = _quizCases.asStateFlow()

    private val _currentCaseIndex = MutableStateFlow(0)
    val currentCaseIndex: StateFlow<Int> = _currentCaseIndex.asStateFlow()

    private val _selectedOptionId = MutableStateFlow<Int?>(null)
    val selectedOptionId: StateFlow<Int?> = _selectedOptionId.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _completedCasesCount = MutableStateFlow(0)
    val completedCasesCount: StateFlow<Int> = _completedCasesCount.asStateFlow()

    private val _sessionCorrectCount = MutableStateFlow(0)
    val sessionCorrectCount: StateFlow<Int> = _sessionCorrectCount.asStateFlow()

    private val _selectedCategoryTitle = MutableStateFlow("")
    val selectedCategoryTitle: StateFlow<String> = _selectedCategoryTitle.asStateFlow()

    fun startRandomQuiz() {
        val shuffled = CasesData.allCases.shuffled().take(5)
        _quizCases.value = shuffled
        _currentCaseIndex.value = 0
        _selectedOptionId.value = null
        _isAnswerSubmitted.value = false
        _sessionCorrectCount.value = 0
        _selectedCategoryTitle.value = "تدريب عشوائي سريع (5 حالات)"
        _currentScreen.value = AppScreen.QUIZ
    }

    fun startCategoryQuiz(categoryKey: String, categoryTitle: String) {
        val filtered = CasesData.allCases.filter { it.categoryKey == categoryKey }
        _quizCases.value = filtered
        _currentCaseIndex.value = 0
        _selectedOptionId.value = null
        _isAnswerSubmitted.value = false
        _sessionCorrectCount.value = 0
        _selectedCategoryTitle.value = categoryTitle
        _currentScreen.value = AppScreen.QUIZ
    }

    fun selectOption(optionId: Int) {
        if (_isAnswerSubmitted.value) return
        _selectedOptionId.value = optionId
        _isAnswerSubmitted.value = true

        val currentCase = _quizCases.value.getOrNull(_currentCaseIndex.value)
        val selectedOption = currentCase?.options?.find { it.id == optionId }
        if (selectedOption?.isCorrect == true) {
            _sessionCorrectCount.update { it + 1 }
            _score.update { it + 1 }
            _completedCasesCount.update { it + 1 }
        }
    }

    fun nextCase() {
        val nextIndex = _currentCaseIndex.value + 1
        if (nextIndex < _quizCases.value.size) {
            _currentCaseIndex.value = nextIndex
            _selectedOptionId.value = null
            _isAnswerSubmitted.value = false
        } else {
            // End of quiz session -> Result screen
            _currentScreen.value = AppScreen.RESULT
        }
    }

    fun goToHome() {
        _currentScreen.value = AppScreen.HOME
    }

    fun enterApp() {
        _currentScreen.value = AppScreen.HOME
    }
}
