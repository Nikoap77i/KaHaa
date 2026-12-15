package com.example.kahaa.ui.viewmodel.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.ProfileRepository
import com.example.kahaa.domain.model.ProfileStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val playerName: String = "",
    val stats: ProfileStats? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel milik Person 2 untuk Profile, Statistik Quiz, Grafik Perkembangan Skor,
 * dan Statistik Penguasaan Kategori.
 */
class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile(playerName: String) {
        if (playerName.isBlank()) {
            _uiState.value = ProfileUiState(
                playerName = "",
                stats = null,
                isLoading = false,
                errorMessage = "Username pemain belum tersedia."
            )
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    playerName = playerName,
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = profileRepository.getProfileStats(playerName)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            playerName = result.data.playerName,
                            stats = result.data,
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

    fun clear() {
        _uiState.value = ProfileUiState()
    }
}
