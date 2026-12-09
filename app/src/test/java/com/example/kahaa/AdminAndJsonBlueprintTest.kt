package com.example.kahaa

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.AdminRepositoryImpl
import com.example.kahaa.data.repository.AuthRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminAndJsonBlueprintTest {

    @Test
    fun jsonTemplateAndImport_validatesAtomically_andEventCreationValidatesInput() = runTest {
        val dataSource = FakeRemoteDataSource(
            devAdminEmail = "admin@test.local",
            devAdminPassword = "secret"
        )
        val authRepo = AuthRepositoryImpl(dataSource)
        val adminRepo = AdminRepositoryImpl(dataSource)

        // Admin auth
        assertTrue(authRepo.loginAdmin("admin@test.local", "wrong") is AppResult.Error)
        assertTrue(authRepo.loginAdmin("admin@test.local", "secret") is AppResult.Success)

        // Buat bank kosong
        val emptyBank = (adminRepo.createQuestionBank("Bank Baru", "Deskripsi") as AppResult.Success).data
        assertEquals(0, emptyBank.questionCount)

        // Buat event dengan bank kosong -> harus ditolak
        val emptyBankEvent = adminRepo.createEvent(
            eventName = "Event Test",
            description = "Desc",
            bankId = emptyBank.id,
            startDate = "2026-12-10 10:00",
            endDate = "2026-12-10 12:00"
        )
        assertTrue(emptyBankEvent is AppResult.Error)

        // Import JSON dengan 1 item rusak -> rollback seluruh batch (0 soal masuk)
        val brokenJson = """
            {
              "questions": [
                {
                  "category": "Umum",
                  "question": "Soal valid?",
                  "options": ["A", "B", "C", "D"],
                  "correctAnswer": "A"
                },
                {
                  "category": "Umum",
                  "question": "",
                  "options": ["A", "B", "C", "D"],
                  "correctAnswer": "Z"
                }
              ]
            }
        """.trimIndent()
        val failedImport = adminRepo.importQuestionsFromJson(emptyBank.id, brokenJson)
        assertTrue(failedImport is AppResult.Error)
        assertEquals(0, (adminRepo.getQuestionsByBank(emptyBank.id) as AppResult.Success).data.size)

        // Import template JSON resmi -> berhasil (2 soal masuk)
        val templateJson = adminRepo.buildJsonTemplate()
        val successImport = adminRepo.importQuestionsFromJson(emptyBank.id, templateJson)
        assertTrue(successImport is AppResult.Success)
        assertEquals(2, (successImport as AppResult.Success).data.importedCount)
        assertEquals(2, (adminRepo.getQuestionsByBank(emptyBank.id) as AppResult.Success).data.size)

        // Event tanggal berakhir < mulai -> ditolak
        val invalidDateEvent = adminRepo.createEvent(
            eventName = "Event Salah Tanggal",
            description = "Desc",
            bankId = emptyBank.id,
            startDate = "2026-12-10 14:00",
            endDate = "2026-12-10 12:00"
        )
        assertTrue(invalidDateEvent is AppResult.Error)

        // Event valid -> berhasil
        val validEvent = adminRepo.createEvent(
            eventName = "Event Valid",
            description = "Desc",
            bankId = emptyBank.id,
            startDate = "2026-12-10 10:00",
            endDate = "2026-12-10 14:00"
        )
        assertTrue(validEvent is AppResult.Success)
    }
}
