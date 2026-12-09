package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CategoryBreakdownDto(
    @SerializedName("category") val category: String,
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("correct_answers") val correctAnswers: Int
)

data class SubmitNormalQuizAttemptRequestDto(
    @SerializedName("player_name") val playerName: String,
    @SerializedName("category") val category: String,
    @SerializedName("score") val score: Int,
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("correct_answers") val correctAnswers: Int,
    @SerializedName("category_stats") val categoryStats: List<CategoryBreakdownDto>
)

data class NormalQuizAttemptDto(
    @SerializedName("id") val id: String,
    @SerializedName("player_name") val playerName: String,
    @SerializedName("normalized_player_name") val normalizedPlayerName: String? = null,
    @SerializedName("category") val category: String,
    @SerializedName("score") val score: Int,
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("correct_answers") val correctAnswers: Int,
    @SerializedName("played_at") val playedAt: String
)

data class HomeSummaryDto(
    @SerializedName("player_name") val playerName: String,
    @SerializedName("total_quizzes_played") val totalQuizzesPlayed: Int,
    @SerializedName("active_events") val activeEvents: List<EventDto>
)

data class CategoryMasteryStatDto(
    @SerializedName("category") val category: String,
    @SerializedName("total_questions_answered") val totalQuestionsAnswered: Int,
    @SerializedName("total_correct") val totalCorrect: Int,
    @SerializedName("total_quiz_appearances") val totalQuizAppearances: Int,
    @SerializedName("perfect_quiz_count") val perfectQuizCount: Int,
    @SerializedName("mastery_percent") val masteryPercent: Int
)

data class ProfileStatsDto(
    @SerializedName("player_name") val playerName: String,
    @SerializedName("total_attempts") val totalAttempts: Int,
    @SerializedName("average_accuracy_percent") val averageAccuracyPercent: Int,
    @SerializedName("highest_score") val highestScore: Int,
    @SerializedName("highest_correct_count") val highestCorrectCount: Int,
    @SerializedName("average_correct_count") val averageCorrectCount: Double,
    @SerializedName("recent_attempts") val recentAttempts: List<NormalQuizAttemptDto>,
    @SerializedName("category_masteries") val categoryMasteries: List<CategoryMasteryStatDto>
)
