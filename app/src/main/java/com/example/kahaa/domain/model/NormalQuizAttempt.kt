package com.example.kahaa.domain.model

/**
 * Domain model untuk tabel `normal_quiz_attempts`.
 * Setiap percobaan disimpan sebagai record baru.
 */
data class NormalQuizAttempt(
    val id: String,
    val playerName: String,
    val normalizedPlayerName: String,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val playedAt: String
)

/**
 * Domain model untuk tabel `normal_quiz_category_stats`.
 * Menyimpan ringkasan benar/total per kategori dalam satu percobaan Normal Quiz.
 */
data class NormalQuizCategoryStat(
    val id: String,
    val attemptId: String,
    val normalizedPlayerName: String,
    val category: String,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val createdAt: String
)

data class CategoryBreakdownInput(
    val category: String,
    val totalQuestions: Int,
    val correctAnswers: Int
)

data class NormalQuizSubmission(
    val playerName: String,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val categoryBreakdowns: List<CategoryBreakdownInput>
)

data class HomeSummary(
    val playerName: String,
    val totalQuizzesPlayed: Int,
    val activeEvents: List<QuizEvent>
)
