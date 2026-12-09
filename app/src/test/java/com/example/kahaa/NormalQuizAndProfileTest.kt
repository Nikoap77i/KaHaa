package com.example.kahaa

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.ProfileRepositoryImpl
import com.example.kahaa.data.repository.QuizRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NormalQuizAndProfileTest {

    @Test
    fun mixedNormalQuiz_picksTenQuestionsAcrossFiveCategories_andSavesSeparateAttempts() = runTest {
        val dataSource = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val quizRepo = QuizRepositoryImpl(dataSource)
        val profileRepo = ProfileRepositoryImpl(dataSource)

        val initialStats = profileRepo.getProfileStats("Rina") as AppResult.Success
        assertTrue(initialStats.data.isEmpty)

        val questionsResult = quizRepo.loadMixedNormalQuizQuestions(10)
        assertTrue(questionsResult is AppResult.Success)
        val questions = (questionsResult as AppResult.Success).data
        assertEquals(10, questions.size)
        assertEquals(5, questions.map { it.category }.distinct().size)

        // Percobaan 1: semua benar (10/10)
        val allCorrectAnswers = questions.indices.associateWith { idx -> questions[idx].correctDisplayIndex }
        val attempt1 = quizRepo.submitNormalQuizResult("Rina", questions, allCorrectAnswers)
        assertTrue(attempt1 is AppResult.Success)
        assertEquals(100, (attempt1 as AppResult.Success).data.score)

        // Percobaan 2: 5 benar (5/10) -> harus tersimpan sebagai record baru, bukan menimpa
        val halfCorrectAnswers = questions.indices.associateWith { idx ->
            if (idx < 5) questions[idx].correctDisplayIndex
            else (questions[idx].correctDisplayIndex + 1) % 4
        }
        val attempt2 = quizRepo.submitNormalQuizResult("Rina", questions, halfCorrectAnswers)
        assertTrue(attempt2 is AppResult.Success)
        assertEquals(50, (attempt2 as AppResult.Success).data.score)

        // Statistik Rina harus mencatat 2 percobaan terpisah
        val statsResult = profileRepo.getProfileStats("rina") as AppResult.Success
        val stats = statsResult.data
        assertFalse(stats.isEmpty)
        assertEquals(2, stats.totalAttempts)
        assertEquals(100, stats.highestScore)
        assertEquals(75, stats.averageAccuracyPercent)
        assertEquals(5, stats.categoryMasteries.size)

        // Pemain lain tetap empty state (tidak tercampur)
        val otherStats = profileRepo.getProfileStats("Budi") as AppResult.Success
        assertTrue(otherStats.data.isEmpty)
    }
}
