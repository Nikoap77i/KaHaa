package com.example.kahaa.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.data.repository.AdminRepository
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.domain.model.QuizEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminEventUiState(
    val events: List<QuizEvent> = emptyList(),
    val banks: List<QuestionBank> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val editingEventId: String? = null,
    val eventNameDraft: String = "",
    val descriptionDraft: String = "",
    val startDateDraft: String = "",
    val endDateDraft: String = "",
    val selectedBankIdDraft: String = "",
    val formError: String? = null,
    val isSaving: Boolean = false,
    val statusMessage: String? = null
)

/**
 * ViewModel milik Person 3 (Admin Panel) untuk CRUD & validasi Event.
 */
class AdminEventViewModel(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminEventUiState())
    val uiState: StateFlow<AdminEventUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val banksRes = adminRepository.getQuestionBanks()
            val eventsRes = adminRepository.getEvents()

            val banks = (banksRes as? AppResult.Success)?.data ?: _uiState.value.banks
            when (eventsRes) {
                is AppResult.Success -> {
                    val currentBankId = _uiState.value.selectedBankIdDraft
                        .takeIf { id -> banks.any { it.id == id } }
                        ?: banks.firstOrNull { it.questionCount > 0 }?.id
                        ?: banks.firstOrNull()?.id
                        ?: ""
                    _uiState.update {
                        it.copy(
                            events = eventsRes.data,
                            banks = banks,
                            selectedBankIdDraft = currentBankId,
                            isLoading = false,
                            errorMessage = (banksRes as? AppResult.Error)?.message
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            banks = banks,
                            isLoading = false,
                            errorMessage = eventsRes.message
                        )
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun startCreateEventForm() {
        val now = System.currentTimeMillis()
        val defaultStart = DateTimeHelper.formatInputDateTime(DateTimeHelper.fromEpochMillisIso(now + 3_600_000L))
        val defaultEnd = DateTimeHelper.formatInputDateTime(DateTimeHelper.fromEpochMillisIso(now + 7_200_000L))
        val defaultBankId = _uiState.value.banks.firstOrNull { it.questionCount > 0 }?.id
            ?: _uiState.value.banks.firstOrNull()?.id
            ?: ""

        _uiState.update {
            it.copy(
                editingEventId = null,
                eventNameDraft = "",
                descriptionDraft = "",
                startDateDraft = defaultStart,
                endDateDraft = defaultEnd,
                selectedBankIdDraft = defaultBankId,
                formError = null
            )
        }
    }

    fun selectEventForEdit(event: QuizEvent) {
        _uiState.update {
            it.copy(
                editingEventId = event.id,
                eventNameDraft = event.eventName,
                descriptionDraft = event.description,
                startDateDraft = DateTimeHelper.formatInputDateTime(event.startDate),
                endDateDraft = DateTimeHelper.formatInputDateTime(event.endDate),
                selectedBankIdDraft = event.bankId,
                formError = null
            )
        }
    }

    fun updateDraft(
        eventName: String = _uiState.value.eventNameDraft,
        description: String = _uiState.value.descriptionDraft,
        startDate: String = _uiState.value.startDateDraft,
        endDate: String = _uiState.value.endDateDraft,
        bankId: String = _uiState.value.selectedBankIdDraft
    ) {
        _uiState.update {
            it.copy(
                eventNameDraft = eventName,
                descriptionDraft = description,
                startDateDraft = startDate,
                endDateDraft = endDate,
                selectedBankIdDraft = bankId,
                formError = null
            )
        }
    }

    fun saveEvent() {
        val state = _uiState.value
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null) }
            val result = if (state.editingEventId == null) {
                adminRepository.createEvent(
                    eventName = state.eventNameDraft,
                    description = state.descriptionDraft,
                    bankId = state.selectedBankIdDraft,
                    startDate = state.startDateDraft,
                    endDate = state.endDateDraft
                )
            } else {
                adminRepository.updateEvent(
                    eventId = state.editingEventId,
                    eventName = state.eventNameDraft,
                    description = state.descriptionDraft,
                    bankId = state.selectedBankIdDraft,
                    startDate = state.startDateDraft,
                    endDate = state.endDateDraft
                )
            }

            when (result) {
                is AppResult.Success -> {
                    val action = if (state.editingEventId == null) "dibuat" else "diperbarui"
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            formError = null,
                            statusMessage = "Event \"${result.data.eventName}\" berhasil $action."
                        )
                    }
                    startCreateEventForm()
                    refreshAll()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, formError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            when (val result = adminRepository.deleteEvent(eventId)) {
                is AppResult.Success -> {
                    if (_uiState.value.editingEventId == eventId) {
                        startCreateEventForm()
                    }
                    _uiState.update {
                        it.copy(statusMessage = "Event berhasil dihapus.", errorMessage = null)
                    }
                    refreshAll()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }
}
