package com.example.kahaa

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.data.remote.KaHaaApiService
import com.example.kahaa.data.remote.dto.AdminLoginRequestDto
import com.example.kahaa.data.remote.dto.AdminLoginResponseDto
import com.example.kahaa.data.remote.dto.CreateEventRequestDto
import com.example.kahaa.data.remote.dto.CreateQuestionBankRequestDto
import com.example.kahaa.data.remote.dto.CreateQuestionRequestDto
import com.example.kahaa.data.remote.dto.EventDetailResponseDto
import com.example.kahaa.data.remote.dto.EventDto
import com.example.kahaa.data.remote.dto.EventStartDataDto
import com.example.kahaa.data.remote.dto.EventSubmitResponseDto
import com.example.kahaa.data.remote.dto.HomeSummaryDto
import com.example.kahaa.data.remote.dto.ImportJsonRequestDto
import com.example.kahaa.data.remote.dto.ImportJsonResponseDto
import com.example.kahaa.data.remote.dto.LeaderboardEntryDto
import com.example.kahaa.data.remote.dto.NormalQuizAttemptDto
import com.example.kahaa.data.remote.dto.ProfileStatsDto
import com.example.kahaa.data.remote.dto.QuestionBankDto
import com.example.kahaa.data.remote.dto.QuestionDto
import com.example.kahaa.data.remote.dto.SubmitEventRequestDto
import com.example.kahaa.data.remote.dto.SubmitNormalQuizAttemptRequestDto
import com.example.kahaa.data.remote.dto.UpdateEventRequestDto
import com.example.kahaa.data.remote.dto.UpdateQuestionBankRequestDto
import com.example.kahaa.data.remote.dto.UpdateQuestionRequestDto
import com.example.kahaa.data.repository.AdminRepositoryImpl
import com.example.kahaa.data.repository.AuthRepositoryImpl
import com.example.kahaa.data.repository.EventRepositoryImpl
import com.example.kahaa.data.repository.ProfileRepositoryImpl
import com.example.kahaa.data.repository.QuizRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import com.example.kahaa.data.source.RemoteKaHaaDataSource
import com.example.kahaa.ui.viewmodel.admin.AdminAuthViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminBankViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminEventViewModel
import com.example.kahaa.ui.viewmodel.player.EventViewModel
import com.example.kahaa.ui.viewmodel.player.HomeViewModel
import com.example.kahaa.ui.viewmodel.player.NormalQuizViewModel
import com.example.kahaa.ui.viewmodel.player.PlayerAuthViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

@OptIn(ExperimentalCoroutinesApi::class)
class EndToEndIntegrationTest {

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
    fun fullCrossTeamFlow_adminCreatesBankAndEvent_playerPlaysNormalQuizEventAndChecksProfile() = runTest {
        var fakeTime = System.currentTimeMillis()
        val dataSource = FakeRemoteDataSource(
            devAdminEmail = "admin@kahaa.local",
            devAdminPassword = "pass",
            clockMillis = { fakeTime }
        )
        val authRepo = AuthRepositoryImpl(dataSource)
        val adminRepo = AdminRepositoryImpl(dataSource)
        val quizRepo = QuizRepositoryImpl(dataSource)
        val eventRepo = EventRepositoryImpl(dataSource)
        val profileRepo = ProfileRepositoryImpl(dataSource)

        // 1. Person 3 (Admin): login, buat bank soal, import template JSON, buat event aktif
        val adminAuthVm = AdminAuthViewModel(authRepo) {}
        adminAuthVm.onEmailChange("admin@kahaa.local")
        adminAuthVm.onPasswordChange("pass")
        adminAuthVm.login()
        advanceUntilIdle()
        assertTrue(adminAuthVm.uiState.value.isAuthenticated)

        val adminBankVm = AdminBankViewModel(adminRepo)
        advanceUntilIdle()
        adminBankVm.createBank("Bank Nusantara Test", "Untuk event integrasi")
        advanceUntilIdle()
        val targetBank = adminBankVm.uiState.value.banks.first { it.bankName == "Bank Nusantara Test" }

        adminBankVm.importQuestionsFromJson(targetBank.id, adminBankVm.getJsonTemplateContent())
        advanceUntilIdle()
        assertEquals(2, adminBankVm.uiState.value.banks.first { it.id == targetBank.id }.questionCount)

        val adminEventVm = AdminEventViewModel(adminRepo)
        advanceUntilIdle()
        val startStr = DateTimeHelper.formatInputDateTime(DateTimeHelper.fromEpochMillisIso(fakeTime - 600_000L))
        val endStr = DateTimeHelper.formatInputDateTime(DateTimeHelper.fromEpochMillisIso(fakeTime + 3_600_000L))
        adminEventVm.startCreateEventForm()
        adminEventVm.updateDraft(
            eventName = "Event Integrasi Live",
            description = "Event yang dibuat admin",
            bankId = targetBank.id,
            startDate = startStr,
            endDate = endStr
        )
        adminEventVm.saveEvent()
        advanceUntilIdle()
        assertTrue(adminEventVm.uiState.value.events.any { it.eventName == "Event Integrasi Live" })

        // 2. Person 1 (Player): login, cek Home, main Normal Quiz 1x
        val playerAuthVm = PlayerAuthViewModel(authRepo)
        playerAuthVm.onUsernameChange("Ayu")
        assertTrue(playerAuthVm.submitLogin())

        val homeVm = HomeViewModel(quizRepo)
        homeVm.loadHome("Ayu")
        advanceUntilIdle()
        assertEquals(0, homeVm.uiState.value.totalQuizzesPlayed)
        assertTrue(homeVm.uiState.value.activeEvents.any { it.eventName == "Event Integrasi Live" })

        val normalVm = NormalQuizViewModel(quizRepo)
        normalVm.startQuiz {}
        advanceUntilIdle()
        repeat(10) {
            val q = normalVm.uiState.value.currentQuestion!!
            normalVm.selectOption(q.correctDisplayIndex)
            normalVm.nextOrFinish("Ayu") {}
        }
        advanceUntilIdle()
        assertTrue(normalVm.uiState.value.isSavedConfirmed)

        // Home counter naik menjadi 1 kuis
        homeVm.loadHome("Ayu")
        advanceUntilIdle()
        assertEquals(1, homeVm.uiState.value.totalQuizzesPlayed)

        // 3. Person 2 (Profile): statistik & grafik terupdate dari Normal Quiz
        val profileVm = ProfileViewModel(profileRepo)
        profileVm.loadProfile("Ayu")
        advanceUntilIdle()
        val stats = profileVm.uiState.value.stats!!
        assertFalse(stats.isEmpty)
        assertEquals(1, stats.totalAttempts)
        assertEquals(100, stats.highestScore)
        assertEquals(5, stats.categoryMasteries.size)

        // 4. Person 1 (Event): main event yang dibuat Admin -> masuk leaderboard -> tolak ikut 2x
        val eventVm = EventViewModel(eventRepo, clockMillis = { fakeTime })
        eventVm.loadEvents()
        advanceUntilIdle()
        val createdEvent = eventVm.listState.value.events.first { it.eventName == "Event Integrasi Live" }
        eventVm.openEventDetail(createdEvent, "Ayu")
        advanceUntilIdle()
        eventVm.startEventQuiz(createdEvent.id, "Ayu") {}
        advanceUntilIdle()
        assertEquals(2, eventVm.flowState.value.quizQuestions.size)

        fakeTime += 12_000L
        repeat(2) {
            val q = eventVm.flowState.value.currentQuestion!!
            eventVm.selectOption(q.correctDisplayIndex)
            eventVm.submitAnswerOrFinish("Ayu") {}
        }
        advanceUntilIdle()
        assertEquals(1, eventVm.flowState.value.currentPlayerEntry?.rank)
        assertEquals(100, eventVm.flowState.value.currentPlayerEntry?.score)

        // Percobaan kedua oleh Ayu pada event yang sama harus ditolak
        var secondStarted = false
        eventVm.startEventQuiz(createdEvent.id, "ayu") { secondStarted = true }
        advanceUntilIdle()
        assertFalse(secondStarted)
        assertNotNull(eventVm.flowState.value.startError)
    }

    @Test
    fun remoteDataSource_handlesOfflineNetworkFailureGracefullyWithoutCrash() = runTest {
        val offlineApi = object : KaHaaApiService {
            private fun fail(): Nothing = throw UnknownHostException("api.kahaa.example.com")
            override suspend fun loginAdmin(request: AdminLoginRequestDto): AdminLoginResponseDto = fail()
            override suspend fun getHomeSummary(playerName: String): HomeSummaryDto = fail()
            override suspend fun getNormalQuizQuestions(limit: Int): List<QuestionDto> = fail()
            override suspend fun submitNormalQuizAttempt(request: SubmitNormalQuizAttemptRequestDto): NormalQuizAttemptDto = fail()
            override suspend fun getEvents(): List<EventDto> = fail()
            override suspend fun getEventDetail(eventId: String, playerName: String): EventDetailResponseDto = fail()
            override suspend fun startEventQuiz(eventId: String, playerName: String): EventStartDataDto = fail()
            override suspend fun submitEventQuiz(eventId: String, request: SubmitEventRequestDto): EventSubmitResponseDto = fail()
            override suspend fun getEventLeaderboard(eventId: String): List<LeaderboardEntryDto> = fail()
            override suspend fun getProfileStats(playerName: String): ProfileStatsDto = fail()
            override suspend fun getQuestionBanks(): List<QuestionBankDto> = fail()
            override suspend fun createQuestionBank(request: CreateQuestionBankRequestDto): QuestionBankDto = fail()
            override suspend fun updateQuestionBank(bankId: String, request: UpdateQuestionBankRequestDto): QuestionBankDto = fail()
            override suspend fun deleteQuestionBank(bankId: String) = fail()
            override suspend fun getQuestionsByBank(bankId: String): List<QuestionDto> = fail()
            override suspend fun createQuestion(request: CreateQuestionRequestDto): QuestionDto = fail()
            override suspend fun updateQuestion(questionId: String, request: UpdateQuestionRequestDto): QuestionDto = fail()
            override suspend fun deleteQuestion(questionId: String) = fail()
            override suspend fun importQuestionsJson(bankId: String, request: ImportJsonRequestDto): ImportJsonResponseDto = fail()
            override suspend fun getAdminEvents(): List<EventDto> = fail()
            override suspend fun createEvent(request: CreateEventRequestDto): EventDto = fail()
            override suspend fun updateEvent(eventId: String, request: UpdateEventRequestDto): EventDto = fail()
            override suspend fun deleteEvent(eventId: String) = fail()
        }

        val remoteDs = RemoteKaHaaDataSource(offlineApi)
        val eventsResult = EventRepositoryImpl(remoteDs).getEvents()
        assertTrue(eventsResult is AppResult.Error)
        assertTrue((eventsResult as AppResult.Error).message.contains("internet", ignoreCase = true))

        val profileResult = ProfileRepositoryImpl(remoteDs).getProfileStats("Ayu")
        assertTrue(profileResult is AppResult.Error)
    }
}
