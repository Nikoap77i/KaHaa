package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CategoryBreakdownDto(
    @SerializedName("category") val category: String,
    @SerializedName("totalQuestions") val totalQuestions: Int,
    @SerializedName("correctAnswers") val correctAnswers: Int
)

data class SubmitNormalQuizAttemptRequestDto(
    @SerializedName("playerName") val playerName: String,
    @SerializedName("category") val category: String,
    @SerializedName("score") val score: Int,
    @SerializedName("totalQuestions") val totalQuestions: Int,
    @SerializedName("correctAnswers") val correctAnswers: Int,
    @SerializedName("categoryStats") val categoryStats: List<CategoryBreakdownDto>
)

data class NormalQuizAttemptDto(
    @SerializedName(value = "id", alternate = ["attemptId"]) val id: String? = null,
    @SerializedName(value = "playerName", alternate = ["player_name"]) val playerName: String? = null,
    @SerializedName(value = "normalized_player_name", alternate = ["normalizedPlayerName"]) val normalizedPlayerName: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("score") val score: Int? = null,
    @SerializedName(value = "totalQuestions", alternate = ["total_questions"]) val totalQuestions: Int? = null,
    @SerializedName(value = "correctAnswers", alternate = ["correct_answers"]) val correctAnswers: Int? = null,
    @SerializedName(value = "playedAt", alternate = ["played_at"]) val playedAt: String? = null
)

data class HomeSummaryDto(
    @SerializedName(value = "player_name", alternate = ["playerName"]) val playerName: String? = null,
    @SerializedName(value = "normalQuizCount", alternate = ["total_quizzes_played"]) val totalQuizzesPlayed: Int? = null,
    @SerializedName(value = "activeEvents", alternate = ["active_events"]) val activeEvents: List<EventDto>? = null
)

data class CategoryMasteryStatDto(
    @SerializedName("category") val category: String? = null,
    @SerializedName(value = "totalQuestions", alternate = ["total_questions_answered"]) val totalQuestionsAnswered: Int? = null,
    @SerializedName(value = "correctAnswers", alternate = ["total_correct"]) val totalCorrect: Int? = null,
    @SerializedName(value = "totalQuizAppearances", alternate = ["total_quiz_appearances"]) val totalQuizAppearances: Int? = null,
    @SerializedName(value = "perfectQuizCount", alternate = ["perfect_quiz_count"]) val perfectQuizCount: Int? = null,
    @SerializedName(value = "masteryPercentage", alternate = ["mastery_percent", "masteryPercent"]) val masteryPercent: Int? = null
)

data class ProfileStatsDto(
    @SerializedName(value = "player_name", alternate = ["playerName"]) val playerName: String? = null,
    @SerializedName(value = "totalAttempts", alternate = ["total_attempts"]) val totalAttempts: Int? = null,
    @SerializedName(value = "average_accuracy_percent", alternate = ["averageAccuracyPercent"]) val averageAccuracyPercent: Int? = null,
    @SerializedName(value = "highest_score", alternate = ["highestScore"]) val highestScore: Int? = null,
    @SerializedName(value = "highest_correct_count", alternate = ["highestCorrectCount"]) val highestCorrectCount: Int? = null,
    @SerializedName(value = "average_correct_count", alternate = ["averageCorrectCount"]) val averageCorrectCount: Double? = null,
    @SerializedName(value = "scoreProgression", alternate = ["recent_attempts"]) val recentAttempts: List<NormalQuizAttemptDto>? = null,
    @SerializedName(value = "categoryMastery", alternate = ["category_masteries"]) val categoryMasteries: List<CategoryMasteryStatDto>? = null
)
