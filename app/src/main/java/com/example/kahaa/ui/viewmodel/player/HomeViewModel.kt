package com.example.kahaa.ui.viewmodel.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.QuizRepository
import com.example.kahaa.domain.model.QuizEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val username: String = "",
    val totalQuizzesPlayed: Int = 0,
    val activeEvents: List<QuizEvent> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel milik Person 1 untuk Home Screen.
 */
class HomeViewModel(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadHome(playerName: String) {
        if (playerName.isBlank()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    username = playerName,
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = quizRepository.getHomeSummary(playerName)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            username = result.data.playerName,
                            totalQuizzesPlayed = result.data.totalQuizzesPlayed,
                            activeEvents = result.data.activeEvents,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }
}
