package com.example.kahaa

import com.example.kahaa.data.repository.AuthRepositoryImpl
import com.example.kahaa.data.repository.EventRepositoryImpl
import com.example.kahaa.data.repository.QuizRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import com.example.kahaa.ui.viewmodel.player.EventViewModel
import com.example.kahaa.ui.viewmodel.player.HomeViewModel
import com.example.kahaa.ui.viewmodel.player.NormalQuizViewModel
import com.example.kahaa.ui.viewmodel.player.PlayerAuthViewModel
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
class PlayerViewModelsTest {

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
    fun playerAuthAndHomeViewModel_validatesUsernameAndUpdatesQuizCount() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val authRepo = AuthRepositoryImpl(ds)
        val quizRepo = QuizRepositoryImpl(ds)

        val authVm = PlayerAuthViewModel(authRepo)
        authVm.onUsernameChange("  ")
        assertFalse(authVm.submitLogin())
        assertNotNull(authVm.uiState.value.errorMessage)

        authVm.onUsernameChange("Sinta")
        assertTrue(authVm.submitLogin())
        assertEquals("Sinta", authVm.uiState.value.loggedInUsername)

        val homeVm = HomeViewModel(quizRepo)
        homeVm.loadHome("Sinta")
        advanceUntilIdle()
        assertEquals(0, homeVm.uiState.value.totalQuizzesPlayed)
        assertTrue(homeVm.uiState.value.activeEvents.isNotEmpty())
    }

    @Test
    fun normalQuizViewModel_requiresSelectionBuildsFullReviewAndSavesAttempt() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val quizRepo = QuizRepositoryImpl(ds)
        val vm = NormalQuizViewModel(quizRepo)

        var ready = false
        vm.startQuiz { ready = true }
        advanceUntilIdle()
        assertTrue(ready)
        assertEquals(10, vm.uiState.value.questions.size)

        // Tidak boleh lanjut tanpa memilih jawaban
        var finished = false
        vm.nextOrFinish("Sinta") { finished = true }
        assertNotNull(vm.uiState.value.selectionWarning)
        assertEquals(0, vm.uiState.value.currentIndex)

        // Jawab seluruh 10 soal (9 benar, 1 salah)
        for (i in 0 until 10) {
            val q = vm.uiState.value.currentQuestion!!
            val chosen = if (i == 0) (q.correctDisplayIndex + 1) % 4 else q.correctDisplayIndex
            vm.selectOption(chosen)
            vm.nextOrFinish("Sinta") { finished = true }
        }
        advanceUntilIdle()

        assertTrue(finished)
        assertTrue(vm.uiState.value.isSavedConfirmed)
        assertEquals(9, vm.uiState.value.correctCount)
        assertEquals(10, vm.uiState.value.reviews.size)

        // Tinjauan jawaban soal #1 menyimpan soal penuh, 4 opsi, pilihan user, & jawaban benar
        val firstReview = vm.uiState.value.reviews.first()
        assertFalse(firstReview.isCorrect)
        assertEquals(4, firstReview.options.size)
        assertTrue(firstReview.questionText.isNotBlank())
        assertEquals(vm.uiState.value.questions.first().correctDisplayIndex, firstReview.correctOptionIndex)
    }

    @Test
    fun eventViewModel_enforcesEventScheduleAndDuplicateParticipation() = runTest {
        var fakeTime = System.currentTimeMillis()
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "", clockMillis = { fakeTime })
        val eventRepo = EventRepositoryImpl(ds)
        val vm = EventViewModel(eventRepo, clockMillis = { fakeTime })

        vm.loadEvents()
        advanceUntilIdle()
        assertEquals(3, vm.listState.value.events.size)

        val upcoming = vm.listState.value.events.first { it.id == "ev-upcoming-01" }
        vm.openEventDetail(upcoming, "Sinta")
        advanceUntilIdle()
        var startedUpcoming = false
        vm.startEventQuiz(upcoming.id, "Sinta") { startedUpcoming = true }
        advanceUntilIdle()
        assertFalse(startedUpcoming)
        assertNotNull(vm.flowState.value.startError)

        val active = vm.listState.value.events.first { it.id == "ev-active-01" }
        vm.openEventDetail(active, "Sinta")
        advanceUntilIdle()
        var startedActive = false
        vm.startEventQuiz(active.id, "Sinta") { startedActive = true }
        advanceUntilIdle()
        assertTrue(startedActive)

        val qCount = vm.flowState.value.quizQuestions.size
        fakeTime += 25_000L // 25 detik
        var submitted = false
        for (i in 0 until qCount) {
            val q = vm.flowState.value.currentQuestion!!
            vm.selectOption(q.correctDisplayIndex)
            vm.submitAnswerOrFinish("Sinta") { submitted = true }
        }
        advanceUntilIdle()
        assertTrue(submitted)
        assertNull(vm.flowState.value.submitError)
        assertEquals(100, vm.flowState.value.currentPlayerEntry?.score)
        assertEquals(1, vm.flowState.value.currentPlayerEntry?.rank)
    }
}
