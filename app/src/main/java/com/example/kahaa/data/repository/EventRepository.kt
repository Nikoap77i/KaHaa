package com.example.kahaa.data.repository

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.EventDetailInfo
import com.example.kahaa.domain.model.EventSubmissionResult
import com.example.kahaa.domain.model.LeaderboardEntry
import com.example.kahaa.domain.model.PlayableOption
import com.example.kahaa.domain.model.PlayableQuestion
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuizEvent

/**
 * Kontrak & implementasi milik Person 1 (Event list, detail, gameplay & leaderboard).
 */
interface EventRepository {
    suspend fun getEvents(): AppResult<List<QuizEvent>>
    suspend fun getEventDetail(eventId: String, playerName: String): AppResult<EventDetailInfo>
    suspend fun startEventQuiz(eventId: String, playerName: String): AppResult<List<PlayableQuestion>>
    suspend fun submitEventQuiz(
        eventId: String,
        playerName: String,
        answers: Map<String, AnswerKey>,
        completionTimeSeconds: Int
    ): AppResult<EventSubmissionResult>
    suspend fun getEventLeaderboard(eventId: String): AppResult<List<LeaderboardEntry>>
}

class EventRepositoryImpl(
    private val dataSource: KaHaaDataSource
) : EventRepository {

    override suspend fun getEvents(): AppResult<List<QuizEvent>> {
        return dataSource.getEvents()
    }

    override suspend fun getEventDetail(eventId: String, playerName: String): AppResult<EventDetailInfo> {
        if (eventId.isBlank()) {
            return AppResult.Error("ID event tidak valid.")
        }
        return dataSource.getEventDetail(eventId, playerName)
    }

    override suspend fun startEventQuiz(eventId: String, playerName: String): AppResult<List<PlayableQuestion>> {
        if (playerName.isBlank()) {
            return AppResult.Error("Nama pemain wajib diisi sebelum mengikuti event.")
        }
        return when (val result = dataSource.startEventQuiz(eventId, playerName)) {
            is AppResult.Success -> {
                if (result.data.isEmpty()) {
                    AppResult.Error("Event ini belum memiliki pertanyaan.")
                } else {
                    // Soal event tidak diacak opsi per pemain agar konsisten antar peserta
                    AppResult.Success(result.data.map { it.toConsistentPlayableQuestion() })
                }
            }
            is AppResult.Error -> result
            AppResult.Loading -> AppResult.Loading
        }
    }

    override suspend fun submitEventQuiz(
        eventId: String,
        playerName: String,
        answers: Map<String, AnswerKey>,
        completionTimeSeconds: Int
    ): AppResult<EventSubmissionResult> {
        if (playerName.isBlank()) {
            return AppResult.Error("Nama pemain wajib diisi.")
        }
        return dataSource.submitEventQuiz(eventId, playerName, answers, completionTimeSeconds)
    }

    override suspend fun getEventLeaderboard(eventId: String): AppResult<List<LeaderboardEntry>> {
        if (eventId.isBlank()) {
            return AppResult.Error("ID event tidak valid.")
        }
        return dataSource.getEventLeaderboard(eventId)
    }

    private fun Question.toConsistentPlayableQuestion(): PlayableQuestion {
        return PlayableQuestion(
            id = id,
            category = category,
            question = question,
            options = listOf(
                PlayableOption(AnswerKey.A, optionA),
                PlayableOption(AnswerKey.B, optionB),
                PlayableOption(AnswerKey.C, optionC),
                PlayableOption(AnswerKey.D, optionD)
            ),
            correctOriginalKey = correctAnswer
        )
    }
}
