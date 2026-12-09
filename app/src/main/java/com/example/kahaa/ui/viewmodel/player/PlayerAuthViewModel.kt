package com.example.kahaa.ui.viewmodel.player

import androidx.lifecycle.ViewModel
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayerLoginUiState(
    val usernameInput: String = "",
    val errorMessage: String? = null,
    val loggedInUsername: String? = null
)

/**
 * ViewModel milik Person 1 untuk Login Pemain menggunakan username.
 */
class PlayerAuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PlayerLoginUiState(
            usernameInput = authRepository.currentPlayerName.value.orEmpty(),
            loggedInUsername = authRepository.currentPlayerName.value
        )
    )
    val uiState: StateFlow<PlayerLoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(usernameInput = value, errorMessage = null) }
    }

    fun submitLogin(): Boolean {
        return when (val result = authRepository.loginPlayer(_uiState.value.usernameInput)) {
            is AppResult.Success -> {
                _uiState.update {
                    it.copy(
                        usernameInput = result.data,
                        loggedInUsername = result.data,
                        errorMessage = null
                    )
                }
                true
            }
            is AppResult.Error -> {
                _uiState.update { it.copy(errorMessage = result.message) }
                false
            }
            AppResult.Loading -> false
        }
    }

    fun logout() {
        authRepository.logoutPlayer()
        _uiState.update { PlayerLoginUiState() }
    }
}
