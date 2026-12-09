package com.example.kahaa

import com.example.kahaa.data.repository.AdminRepositoryImpl
import com.example.kahaa.data.repository.AuthRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.ui.viewmodel.admin.AdminAuthViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminBankViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminEventViewModel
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
class AdminViewModelsTest {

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
    fun adminAuthViewModel_validatesAndSetsTokenOnLogin() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "admin@kahaa.test", devAdminPassword = "pass")
        val authRepo = AuthRepositoryImpl(ds)
        var capturedToken: String? = null
        val vm = AdminAuthViewModel(authRepo) { capturedToken = it }

        vm.onEmailChange("admin@kahaa.test")
        vm.onPasswordChange("wrong")
        vm.login()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.isAuthenticated)
        assertNotNull(vm.uiState.value.errorMessage)
        assertNull(capturedToken)

        vm.onPasswordChange("pass")
        vm.login()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isAuthenticated)
        assertNull(vm.uiState.value.errorMessage)
        assertNotNull(capturedToken)
    }

    @Test
    fun adminBankViewModel_managesBanksQuestionsAndJsonImport() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val repo = AdminRepositoryImpl(ds)
        val vm = AdminBankViewModel(repo)
        advanceUntilIdle()

        assertEquals(3, vm.uiState.value.banks.size)

        var created = false
        vm.createBank("Bank Sains", "Fisika dan Kimia") { created = it }
        advanceUntilIdle()
        assertTrue(created)
        assertEquals(4, vm.uiState.value.banks.size)

        val sainsBank = vm.uiState.value.banks.first { it.bankName == "Bank Sains" }
        vm.openBankQuestions(sainsBank)
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.questions.size)

        // Simpan pertanyaan valid
        vm.updateQuestionDraft(
            category = "Sains",
            question = "Simbol kimia air adalah?",
            optionA = "H2O",
            optionB = "CO2",
            optionC = "NaCl",
            optionD = "O2",
            correctAnswer = AnswerKey.A
        )
        vm.saveQuestion()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.questions.size)
        assertNull(vm.uiState.value.questionFormError)

        // Import JSON template ke bank sains
        var importSuccess = false
        vm.importQuestionsFromJson(sainsBank.id, vm.getJsonTemplateContent()) { importSuccess = true }
        advanceUntilIdle()
        assertTrue(importSuccess)
        assertEquals(3, vm.uiState.value.questions.size)
    }

    @Test
    fun adminEventViewModel_validatesEventAndEditsInPlace() = runTest {
        val ds = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val repo = AdminRepositoryImpl(ds)
        val vm = AdminEventViewModel(repo)
        advanceUntilIdle()

        val initialCount = vm.uiState.value.events.size

        // Validasi gagal jika nama kosong
        vm.startCreateEventForm()
        vm.updateDraft(eventName = "", startDate = "2026-12-20 10:00", endDate = "2026-12-20 12:00")
        vm.saveEvent()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.formError)
        assertEquals(initialCount, vm.uiState.value.events.size)

        // Buat event valid
        val firstBank = vm.uiState.value.banks.first { it.questionCount > 0 }
        vm.updateDraft(
            eventName = "Lomba Cerdas Cermat",
            description = "Deskripsi event",
            bankId = firstBank.id,
            startDate = "2026-12-20 10:00",
            endDate = "2026-12-20 12:00"
        )
        vm.saveEvent()
        advanceUntilIdle()
        assertNull(vm.uiState.value.formError)
        assertEquals(initialCount + 1, vm.uiState.value.events.size)

        // Edit event yang sama (tidak boleh menduplikasi baris baru)
        val createdEvent = vm.uiState.value.events.first { it.eventName == "Lomba Cerdas Cermat" }
        vm.selectEventForEdit(createdEvent)
        vm.updateDraft(eventName = "Lomba Cerdas Cermat Final")
        vm.saveEvent()
        advanceUntilIdle()
        assertEquals(initialCount + 1, vm.uiState.value.events.size)
        assertTrue(vm.uiState.value.events.any { it.eventName == "Lomba Cerdas Cermat Final" })
    }
}
