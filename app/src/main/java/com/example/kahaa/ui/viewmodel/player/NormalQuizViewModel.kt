package com.example.kahaa.ui.viewmodel.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.QuizRepository
import com.example.kahaa.domain.model.NormalQuizAnswerReview
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.PlayableQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NormalQuizUiState(
    val questions: List<PlayableQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val selectedAnswersByIndex: Map<Int, Int> = emptyMap(),
    val reviews: List<NormalQuizAnswerReview> = emptyList(),
    val correctCount: Int = 0,
    val savedAttempt: NormalQuizAttempt? = null,
    val isLoadingQuestions: Boolean = false,
    val loadError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val isSavedConfirmed: Boolean = false,
    val selectionWarning: String? = null
) {
    val currentQuestion: PlayableQuestion?
        get() = questions.getOrNull(currentIndex)
}

/**
 * ViewModel milik Person 1 untuk alur Normal Quiz (otomatis Campuran 10 soal,
 * tanpa countdown, simpan record baru setiap percobaan, dan tinjau jawaban lengkap).
 */
class NormalQuizViewModel(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NormalQuizUiState())
    val uiState: StateFlow<NormalQuizUiState> = _uiState.asStateFlow()

    fun startQuiz(onReady: () -> Unit) {
        if (_uiState.value.isLoadingQuestions) return
        viewModelScope.launch {
            _uiState.value = NormalQuizUiState(isLoadingQuestions = true)
            when (val result = quizRepository.loadMixedNormalQuizQuestions(limit = 10)) {
                is AppResult.Success -> {
                    _uiState.value = NormalQuizUiState(
                        questions = result.data,
                        isLoadingQuestions = false
                    )
                    onReady()
                }
                is AppResult.Error -> {
                    _uiState.value = NormalQuizUiState(
                        isLoadingQuestions = false,
                        loadError = result.message
                    )
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        _uiState.update {
            it.copy(selectedOptionIndex = optionIndex, selectionWarning = null)
        }
    }

    fun nextOrFinish(playerName: String, onFinished: () -> Unit) {
        val state = _uiState.value
        val currentQ = state.currentQuestion ?: return
        val chosen = state.selectedOptionIndex
        if (chosen == null) {
            _uiState.update {
                it.copy(selectionWarning = "Pilih salah satu jawaban terlebih dahulu sebelum melanjutkan.")
            }
            return
        }

        val updatedAnswers = state.selectedAnswersByIndex + (state.currentIndex to chosen)
        val reviewItem = NormalQuizAnswerReview(
            questionNumber = state.currentIndex + 1,
            category = currentQ.category,
            questionText = currentQ.question,
            options = currentQ.options.map { it.text },
            selectedOptionIndex = chosen,
            correctOptionIndex = currentQ.correctDisplayIndex
        )
        val updatedReviews = state.reviews + reviewItem
        val updatedCorrect = state.correctCount + if (reviewItem.isCorrect) 1 else 0

        if (state.currentIndex < state.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    currentIndex = state.currentIndex + 1,
                    selectedOptionIndex = null,
                    selectedAnswersByIndex = updatedAnswers,
                    reviews = updatedReviews,
                    correctCount = updatedCorrect,
                    selectionWarning = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedAnswersByIndex = updatedAnswers,
                    reviews = updatedReviews,
                    correctCount = updatedCorrect,
                    selectionWarning = null
                )
            }
            submitAttempt(playerName, onFinished)
        }
    }

    fun retrySubmit(playerName: String) {
        submitAttempt(playerName) {}
    }

    private fun submitAttempt(playerName: String, onFinished: () -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            when (
                val result = quizRepository.submitNormalQuizResult(
                    playerName = playerName,
                    questions = state.questions,
                    selectedOptionIndices = state.selectedAnswersByIndex
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            savedAttempt = result.data,
                            submitError = null,
                            isSavedConfirmed = true
                        )
                    }
                    onFinished()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = result.message,
                            isSavedConfirmed = false
                        )
                    }
                    onFinished()
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun resetSetupError() {
        _uiState.update { it.copy(loadError = null) }
    }
}
