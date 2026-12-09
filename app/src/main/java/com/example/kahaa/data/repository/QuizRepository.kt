package com.example.kahaa.data.repository

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.CategoryBreakdownInput
import com.example.kahaa.domain.model.HomeSummary
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.NormalQuizSubmission
import com.example.kahaa.domain.model.PlayableOption
import com.example.kahaa.domain.model.PlayableQuestion
import com.example.kahaa.domain.model.Question
import kotlin.math.roundToInt

/**
 * Kontrak & implementasi milik Person 1 (Home, Normal Quiz & API integration).
 */
interface QuizRepository {
    suspend fun getHomeSummary(playerName: String): AppResult<HomeSummary>
    suspend fun loadMixedNormalQuizQuestions(limit: Int = 10): AppResult<List<PlayableQuestion>>
    suspend fun submitNormalQuizResult(
        playerName: String,
        questions: List<PlayableQuestion>,
        selectedOptionIndices: Map<Int, Int>
    ): AppResult<NormalQuizAttempt>
}

class QuizRepositoryImpl(
    private val dataSource: KaHaaDataSource
) : QuizRepository {

    companion object {
        const val MIXED_CATEGORY_LABEL = "Campuran (Semua)"
    }

    override suspend fun getHomeSummary(playerName: String): AppResult<HomeSummary> {
        if (playerName.isBlank()) {
            return AppResult.Error("Username pemain tidak ditemukan.")
        }
        return dataSource.getHomeSummary(playerName)
    }

    override suspend fun loadMixedNormalQuizQuestions(limit: Int): AppResult<List<PlayableQuestion>> {
        return when (val result = dataSource.getNormalQuizQuestions(limit)) {
            is AppResult.Success -> {
                if (result.data.isEmpty()) {
                    AppResult.Error("Belum ada soal yang tersedia untuk Normal Quiz.")
                } else {
                    AppResult.Success(result.data.map { it.toPlayableQuestion(shuffleOptions = true) })
                }
            }
            is AppResult.Error -> result
            AppResult.Loading -> AppResult.Loading
        }
    }

    override suspend fun submitNormalQuizResult(
        playerName: String,
        questions: List<PlayableQuestion>,
        selectedOptionIndices: Map<Int, Int>
    ): AppResult<NormalQuizAttempt> {
        if (playerName.isBlank()) {
            return AppResult.Error("Username pemain tidak valid.")
        }
        if (questions.isEmpty()) {
            return AppResult.Error("Tidak ada soal untuk dinilai.")
        }

        val totalQuestions = questions.size
        var correctCount = 0
        val categoryTotals = linkedMapOf<String, Int>()
        val categoryCorrects = linkedMapOf<String, Int>()

        questions.forEachIndexed { idx, q ->
            val chosenIndex = selectedOptionIndices[idx]
            val isCorrect = chosenIndex != null && chosenIndex == q.correctDisplayIndex
            if (isCorrect) correctCount++

            categoryTotals[q.category] = (categoryTotals[q.category] ?: 0) + 1
            if (isCorrect) {
                categoryCorrects[q.category] = (categoryCorrects[q.category] ?: 0) + 1
            } else if (!categoryCorrects.containsKey(q.category)) {
                categoryCorrects[q.category] = 0
            }
        }

        val score = ((correctCount.toDouble() / totalQuestions.toDouble()) * 100.0).roundToInt()
        val breakdowns = categoryTotals.map { (category, total) ->
            CategoryBreakdownInput(
                category = category,
                totalQuestions = total,
                correctAnswers = categoryCorrects[category] ?: 0
            )
        }

        return dataSource.submitNormalQuizAttempt(
            NormalQuizSubmission(
                playerName = playerName.trim(),
                category = MIXED_CATEGORY_LABEL,
                score = score,
                totalQuestions = totalQuestions,
                correctAnswers = correctCount,
                categoryBreakdowns = breakdowns
            )
        )
    }

    private fun Question.toPlayableQuestion(shuffleOptions: Boolean): PlayableQuestion {
        val baseOptions = listOf(
            PlayableOption(AnswerKey.A, optionA),
            PlayableOption(AnswerKey.B, optionB),
            PlayableOption(AnswerKey.C, optionC),
            PlayableOption(AnswerKey.D, optionD)
        )
        return PlayableQuestion(
            id = id,
            category = category,
            question = question,
            options = if (shuffleOptions) baseOptions.shuffled() else baseOptions,
            correctOriginalKey = correctAnswer
        )
    }
}
