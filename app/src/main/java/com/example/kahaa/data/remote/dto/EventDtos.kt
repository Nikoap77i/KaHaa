package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EventDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName(value = "event_name", alternate = ["eventName"]) val eventName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName(value = "bank_id", alternate = ["bankId"]) val bankId: String? = null,
    @SerializedName(value = "bank_name", alternate = ["bankName"]) val bankName: String? = null,
    @SerializedName(value = "start_date", alternate = ["startDate"]) val startDate: String? = null,
    @SerializedName(value = "end_date", alternate = ["endDate"]) val endDate: String? = null,
    @SerializedName(value = "event_status", alternate = ["status"]) val status: String? = null,
    @SerializedName(value = "question_count", alternate = ["questionCount"]) val questionCount: Int? = null,
    @SerializedName(value = "participant_count", alternate = ["participantCount"]) val participantCount: Int? = null,
    @SerializedName(value = "created_at", alternate = ["createdAt"]) val createdAt: String? = null,
    @SerializedName(value = "updated_at", alternate = ["updatedAt"]) val updatedAt: String? = null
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
    @SerializedName("id") val id: String? = null,
    @SerializedName(value = "event_id", alternate = ["eventId"]) val eventId: String? = null,
    @SerializedName(value = "playerName", alternate = ["player_name"]) val playerName: String? = null,
    @SerializedName(value = "normalized_player_name", alternate = ["normalizedPlayerName"]) val normalizedPlayerName: String? = null,
    @SerializedName("score") val score: Int? = null,
    @SerializedName(value = "correctAnswers", alternate = ["correct_answers"]) val correctAnswers: Int? = null,
    @SerializedName(value = "totalQuestions", alternate = ["total_questions"]) val totalQuestions: Int? = null,
    @SerializedName(value = "completionTime", alternate = ["completion_time"]) val completionTimeSeconds: Int? = null,
    @SerializedName(value = "completedAt", alternate = ["completed_at"]) val completedAt: String? = null,
    @SerializedName("rank") val rank: Int? = null
)

data class EventDetailResponseDto(
    @SerializedName("event") val event: EventDto? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName(value = "event_name", alternate = ["eventName"]) val eventName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName(value = "bank_id", alternate = ["bankId"]) val bankId: String? = null,
    @SerializedName(value = "bank_name", alternate = ["bankName"]) val bankName: String? = null,
    @SerializedName(value = "start_date", alternate = ["startDate"]) val startDate: String? = null,
    @SerializedName(value = "end_date", alternate = ["endDate"]) val endDate: String? = null,
    @SerializedName(value = "event_status", alternate = ["status"]) val status: String? = null,
    @SerializedName(value = "question_count", alternate = ["questionCount"]) val questionCount: Int? = null,
    @SerializedName(value = "participant_count", alternate = ["participantCount"]) val participantCount: Int? = null,
    @SerializedName(value = "created_at", alternate = ["createdAt"]) val createdAt: String? = null,
    @SerializedName(value = "updated_at", alternate = ["updatedAt"]) val updatedAt: String? = null,
    @SerializedName(value = "hasParticipated", alternate = ["has_participated"]) val hasParticipated: Boolean? = null,
    @SerializedName(value = "playerEntry", alternate = ["player_entry"]) val playerEntry: LeaderboardEntryDto? = null
)

data class EventStartDataDto(
    @SerializedName("eventId") val eventId: String? = null,
    @SerializedName("eventName") val eventName: String? = null,
    @SerializedName("playerName") val playerName: String? = null,
    @SerializedName("totalQuestions") val totalQuestions: Int? = null,
    @SerializedName("questions") val questions: List<QuestionDto>? = null
)

data class EventAnswerItemDto(
    @SerializedName("questionId") val questionId: String,
    @SerializedName("answer") val answer: String
)

data class SubmitEventRequestDto(
    @SerializedName("playerName") val playerName: String,
    @SerializedName("answers") val answers: List<EventAnswerItemDto>,
    @SerializedName("completionTime") val completionTimeSeconds: Int
)

data class EventSubmitResponseDto(
    @SerializedName("event") val event: EventDto? = null,
    @SerializedName(value = "playerEntry", alternate = ["player_entry"]) val playerEntry: LeaderboardEntryDto? = null,
    @SerializedName("leaderboard") val leaderboard: List<LeaderboardEntryDto>? = null,
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName(value = "playerName", alternate = ["player_name"]) val playerName: String? = null,
    @SerializedName("score") val score: Int? = null,
    @SerializedName(value = "correctAnswers", alternate = ["correct_answers"]) val correctAnswers: Int? = null,
    @SerializedName(value = "totalQuestions", alternate = ["total_questions"]) val totalQuestions: Int? = null,
    @SerializedName(value = "completionTime", alternate = ["completion_time"]) val completionTimeSeconds: Int? = null,
    @SerializedName(value = "completedAt", alternate = ["completed_at"]) val completedAt: String? = null
)
