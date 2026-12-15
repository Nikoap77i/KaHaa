package com.example.kahaa

import com.example.kahaa.data.repository.ProfileRepositoryImpl
import com.example.kahaa.data.repository.QuizRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import com.example.kahaa.ui.viewmodel.player.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun profileViewModel_showsEmptyStateThenReflectsNewAttemptsAndCategoryMastery() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val quizRepo = QuizRepositoryImpl(ds)
        val profileRepo = ProfileRepositoryImpl(ds)
        val vm = ProfileViewModel(profileRepo)

        // Sebelum ada percobaan -> empty state
        vm.loadProfile("Rina")
        advanceUntilIdle()
        assertNull(vm.uiState.value.errorMessage)
        assertNotNull(vm.uiState.value.stats)
        assertTrue(vm.uiState.value.stats!!.isEmpty)

        // Percobaan 1: semua benar (10/10 -> skor 100)
        val q1 = (quizRepo.loadMixedNormalQuizQuestions(10) as com.example.kahaa.core.result.AppResult.Success).data
        quizRepo.submitNormalQuizResult(
            playerName = "Rina",
            questions = q1,
            selectedOptionIndices = q1.indices.associateWith { q1[it].correctDisplayIndex }
        )

        // Percobaan 2: 6/10 benar -> skor 60
        val q2 = (quizRepo.loadMixedNormalQuizQuestions(10) as com.example.kahaa.core.result.AppResult.Success).data
        quizRepo.submitNormalQuizResult(
            playerName = "Rina",
            questions = q2,
            selectedOptionIndices = q2.indices.associateWith { idx ->
                if (idx < 6) q2[idx].correctDisplayIndex else (q2[idx].correctDisplayIndex + 1) % 4
            }
        )

        vm.loadProfile("Rina")
        advanceUntilIdle()

        val stats = vm.uiState.value.stats!!
        assertFalse(stats.isEmpty)
        assertEquals(2, stats.totalAttempts)
        assertEquals(100, stats.highestScore)
        assertEquals(80, stats.averageAccuracyPercent)
        assertEquals(2, stats.recentAttempts.size)
        assertEquals(5, stats.categoryMasteries.size)
        assertTrue(stats.categoryMasteries.all { it.totalQuizAppearances == 2 })

        // Pemain lain tetap tidak tercampur
        vm.loadProfile("Doni")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.stats!!.isEmpty)
    }
}
