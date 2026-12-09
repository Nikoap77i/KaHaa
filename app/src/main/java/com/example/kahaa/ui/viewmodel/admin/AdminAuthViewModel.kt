package com.example.kahaa.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminLoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false
)

/**
 * ViewModel milik Person 3 (Admin Panel) untuk autentikasi Admin.
 */
class AdminAuthViewModel(
    private val authRepository: AuthRepository,
    private val onTokenUpdated: (String?) -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminLoginUiState(isAuthenticated = authRepository.currentAdminSession.value != null)
    )
    val uiState: StateFlow<AdminLoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.loginAdmin(current.email, current.password)) {
                is AppResult.Success -> {
                    onTokenUpdated(result.data.token)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            isAuthenticated = true,
                            password = ""
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isAuthenticated = false
                        )
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun logout() {
        authRepository.logoutAdmin()
        onTokenUpdated(null)
        _uiState.update { AdminLoginUiState(isAuthenticated = false) }
    }
}
