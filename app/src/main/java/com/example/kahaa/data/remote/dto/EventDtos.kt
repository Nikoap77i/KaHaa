package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EventDto(
    @SerializedName("id") val id: String,
    @SerializedName("event_name") val eventName: String,
    @SerializedName("description") val description: String = "",
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("bank_name") val bankName: String = "",
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("question_count") val questionCount: Int = 0,
    @SerializedName("participant_count") val participantCount: Int = 0,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class CreateEventRequestDto(
    @SerializedName("event_name") val eventName: String,
    @SerializedName("description") val description: String,
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String
)

data class UpdateEventRequestDto(
    @SerializedName("event_name") val eventName: String,
    @SerializedName("description") val description: String,
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String
)

data class LeaderboardEntryDto(
    @SerializedName("id") val id: String,
    @SerializedName("event_id") val eventId: String,
    @SerializedName("player_name") val playerName: String,
    @SerializedName("normalized_player_name") val normalizedPlayerName: String? = null,
    @SerializedName("score") val score: Int,
    @SerializedName("correct_answers") val correctAnswers: Int,
    @SerializedName("total_questions") val totalQuestions: Int = 0,
    @SerializedName("completion_time") val completionTimeSeconds: Int,
    @SerializedName("completed_at") val completedAt: String,
    @SerializedName("rank") val rank: Int = 0
)

data class EventDetailResponseDto(
    @SerializedName("event") val event: EventDto,
    @SerializedName("has_participated") val hasParticipated: Boolean,
    @SerializedName("player_entry") val playerEntry: LeaderboardEntryDto? = null
)

data class SubmitEventRequestDto(
    @SerializedName("player_name") val playerName: String,
    @SerializedName("answers") val answers: Map<String, String>,
    @SerializedName("completion_time") val completionTimeSeconds: Int
)

data class EventSubmitResponseDto(
    @SerializedName("event") val event: EventDto,
    @SerializedName("player_entry") val playerEntry: LeaderboardEntryDto,
    @SerializedName("leaderboard") val leaderboard: List<LeaderboardEntryDto>
)
