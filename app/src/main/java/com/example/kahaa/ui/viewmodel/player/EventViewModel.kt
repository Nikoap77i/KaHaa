package com.example.kahaa.ui.viewmodel.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.EventRepository
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.EventDetailInfo
import com.example.kahaa.domain.model.LeaderboardEntry
import com.example.kahaa.domain.model.PlayableQuestion
import com.example.kahaa.domain.model.QuizEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventListUiState(
    val events: List<QuizEvent> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class EventFlowUiState(
    val detailInfo: EventDetailInfo? = null,
    val isLoadingDetail: Boolean = false,
    val detailError: String? = null,
    val startError: String? = null,
    val isStartingQuiz: Boolean = false,
    val quizQuestions: List<PlayableQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val answersByQuestionId: Map<String, AnswerKey> = emptyMap(),
    val selectionWarning: String? = null,
    val quizStartedAtMs: Long = 0L,
    val isSubmittingQuiz: Boolean = false,
    val submitError: String? = null,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val currentPlayerEntry: LeaderboardEntry? = null,
    val isLoadingLeaderboard: Boolean = false,
    val leaderboardError: String? = null
) {
    val currentQuestion: PlayableQuestion?
        get() = quizQuestions.getOrNull(currentQuestionIndex)
}

/**
 * ViewModel milik Person 1 untuk Event List, Event Detail, Event Quiz Gameplay, dan Leaderboard.
 */
class EventViewModel(
    private val eventRepository: EventRepository,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _listState = MutableStateFlow(EventListUiState())
    val listState: StateFlow<EventListUiState> = _listState.asStateFlow()

    private val _flowState = MutableStateFlow(EventFlowUiState())
    val flowState: StateFlow<EventFlowUiState> = _flowState.asStateFlow()

    fun loadEvents() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = eventRepository.getEvents()) {
                is AppResult.Success -> {
                    _listState.update {
                        it.copy(events = result.data, isLoading = false, errorMessage = null)
                    }
                }
                is AppResult.Error -> {
                    _listState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun openEventDetail(event: QuizEvent, playerName: String) {
        _flowState.value = EventFlowUiState(
            detailInfo = EventDetailInfo(event = event, hasPlayerParticipated = false, playerEntry = null),
            isLoadingDetail = true
        )
        refreshEventDetail(event.id, playerName)
    }

    fun refreshEventDetail(eventId: String, playerName: String) {
        viewModelScope.launch {
            _flowState.update { it.copy(isLoadingDetail = true, detailError = null, startError = null) }
            when (val result = eventRepository.getEventDetail(eventId, playerName)) {
                is AppResult.Success -> {
                    _flowState.update {
                        it.copy(
                            detailInfo = result.data,
                            currentPlayerEntry = result.data.playerEntry,
                            isLoadingDetail = false,
                            detailError = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _flowState.update {
                        it.copy(isLoadingDetail = false, detailError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun startEventQuiz(eventId: String, playerName: String, onReady: () -> Unit) {
        if (_flowState.value.isStartingQuiz) return
        viewModelScope.launch {
            _flowState.update { it.copy(isStartingQuiz = true, startError = null) }
            when (val result = eventRepository.startEventQuiz(eventId, playerName)) {
                is AppResult.Success -> {
                    _flowState.update {
                        it.copy(
                            isStartingQuiz = false,
                            startError = null,
                            quizQuestions = result.data,
                            currentQuestionIndex = 0,
                            selectedOptionIndex = null,
                            answersByQuestionId = emptyMap(),
                            selectionWarning = null,
                            quizStartedAtMs = clockMillis(),
                            submitError = null
                        )
                    }
                    onReady()
                }
                is AppResult.Error -> {
                    _flowState.update {
                        it.copy(isStartingQuiz = false, startError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        _flowState.update {
            it.copy(selectedOptionIndex = optionIndex, selectionWarning = null)
        }
    }

    fun submitAnswerOrFinish(playerName: String, onFinished: () -> Unit) {
        val state = _flowState.value
        val currentQ = state.currentQuestion ?: return
        val chosenIdx = state.selectedOptionIndex
        if (chosenIdx == null) {
            _flowState.update {
                it.copy(selectionWarning = "Pilih jawaban terlebih dahulu sebelum melanjutkan.")
            }
            return
        }

        val chosenKey = currentQ.options.getOrNull(chosenIdx)?.originalKey ?: return
        val updatedAnswers = state.answersByQuestionId + (currentQ.id to chosenKey)

        if (state.currentQuestionIndex < state.quizQuestions.lastIndex) {
            _flowState.update {
                it.copy(
                    currentQuestionIndex = state.currentQuestionIndex + 1,
                    selectedOptionIndex = null,
                    answersByQuestionId = updatedAnswers,
                    selectionWarning = null
                )
            }
        } else {
            _flowState.update {
                it.copy(answersByQuestionId = updatedAnswers, selectionWarning = null)
            }
            submitCompletedEvent(playerName, onFinished)
        }
    }

    fun retrySubmitEvent(playerName: String, onFinished: () -> Unit) {
        submitCompletedEvent(playerName, onFinished)
    }

    private fun submitCompletedEvent(playerName: String, onFinished: () -> Unit) {
        val state = _flowState.value
        val eventId = state.detailInfo?.event?.id ?: return
        if (state.isSubmittingQuiz) return

        val elapsedSeconds = ((clockMillis() - state.quizStartedAtMs) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        viewModelScope.launch {
            _flowState.update { it.copy(isSubmittingQuiz = true, submitError = null) }
            when (
                val result = eventRepository.submitEventQuiz(
                    eventId = eventId,
                    playerName = playerName,
                    answers = state.answersByQuestionId,
                    completionTimeSeconds = elapsedSeconds
                )
            ) {
                is AppResult.Success -> {
                    val existingEvent = _flowState.value.detailInfo?.event
                    val resolvedEvent = if (result.data.event.eventName.isNotBlank()) {
                        result.data.event
                    } else {
                        existingEvent ?: result.data.event
                    }
                    _flowState.update {
                        it.copy(
                            isSubmittingQuiz = false,
                            submitError = null,
                            detailInfo = EventDetailInfo(
                                event = resolvedEvent,
                                hasPlayerParticipated = true,
                                playerEntry = result.data.playerEntry
                            ),
                            currentPlayerEntry = result.data.playerEntry,
                            leaderboard = result.data.leaderboard
                        )
                    }
                    if (result.data.leaderboard.isEmpty()) {
                        loadLeaderboard(eventId, playerName)
                    }
                    loadEvents()
                    onFinished()
                }
                is AppResult.Error -> {
                    _flowState.update {
                        it.copy(isSubmittingQuiz = false, submitError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loadLeaderboard(eventId: String, playerName: String) {
        viewModelScope.launch {
            _flowState.update { it.copy(isLoadingLeaderboard = true, leaderboardError = null) }
            when (val result = eventRepository.getEventLeaderboard(eventId)) {
                is AppResult.Success -> {
                    val normalized = playerName.trim().lowercase()
                    val matchedEntry = result.data.firstOrNull { it.normalizedPlayerName == normalized }
                    _flowState.update {
                        it.copy(
                            leaderboard = result.data,
                            currentPlayerEntry = matchedEntry ?: it.currentPlayerEntry,
                            isLoadingLeaderboard = false,
                            leaderboardError = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _flowState.update {
                        it.copy(isLoadingLeaderboard = false, leaderboardError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }
}
