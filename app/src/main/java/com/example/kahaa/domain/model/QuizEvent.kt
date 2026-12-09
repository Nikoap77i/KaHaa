package com.example.kahaa.domain.model

enum class EventStatus(val label: String) {
    ACTIVE("Aktif"),
    UPCOMING("Segera"),
    FINISHED("Selesai")
}

/**
 * Domain model untuk tabel `events`.
 */
data class QuizEvent(
    val id: String,
    val eventName: String,
    val description: String,
    val bankId: String,
    val bankName: String,
    val startDate: String,
    val endDate: String,
    val status: EventStatus,
    val questionCount: Int,
    val participantCount: Int,
    val createdAt: String,
    val updatedAt: String
)

data class EventDetailInfo(
    val event: QuizEvent,
    val hasPlayerParticipated: Boolean,
    val playerEntry: LeaderboardEntry?
)

data class EventSubmissionResult(
    val event: QuizEvent,
    val playerEntry: LeaderboardEntry,
    val leaderboard: List<LeaderboardEntry>
)
