package com.example.kahaa.domain.model

/**
 * Data statistik Profile pemain yang dihitung dari `normal_quiz_attempts`
 * dan `normal_quiz_category_stats`.
 */
data class ProfileStats(
    val playerName: String,
    val totalAttempts: Int,
    val averageAccuracyPercent: Int,
    val highestScore: Int,
    val highestCorrectCount: Int,
    val averageCorrectCount: Double,
    val recentAttempts: List<NormalQuizAttempt>,
    val categoryMasteries: List<CategoryMasteryStat>
) {
    val isEmpty: Boolean
        get() = totalAttempts == 0
}

data class CategoryMasteryStat(
    val category: String,
    val totalQuestionsAnswered: Int,
    val totalCorrect: Int,
    val totalQuizAppearances: Int,
    val perfectQuizCount: Int,
    val masteryPercent: Int
)
