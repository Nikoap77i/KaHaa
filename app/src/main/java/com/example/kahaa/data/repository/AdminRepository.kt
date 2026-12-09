package com.example.kahaa.data.repository

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.core.util.JsonBlueprintHelper
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.JsonImportResult
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.domain.model.QuizEvent

/**
 * Kontrak & implementasi milik Person 3 (Admin Panel: Bank Soal, JSON Import/Template, Event Management).
 */
interface AdminRepository {
    suspend fun getQuestionBanks(): AppResult<List<QuestionBank>>
    suspend fun createQuestionBank(bankName: String, description: String): AppResult<QuestionBank>
    suspend fun updateQuestionBank(bankId: String, bankName: String, description: String): AppResult<QuestionBank>
    suspend fun deleteQuestionBank(bankId: String): AppResult<Unit>

    suspend fun getQuestionsByBank(bankId: String): AppResult<List<Question>>
    suspend fun createQuestion(
        bankId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question>
    suspend fun updateQuestion(
        questionId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question>
    suspend fun deleteQuestion(questionId: String): AppResult<Unit>

    fun buildJsonTemplate(): String
    suspend fun importQuestionsFromJson(bankId: String, jsonContent: String): AppResult<JsonImportResult>

    suspend fun getEvents(): AppResult<List<QuizEvent>>
    suspend fun createEvent(
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent>
    suspend fun updateEvent(
        eventId: String,
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent>
    suspend fun deleteEvent(eventId: String): AppResult<Unit>
}

class AdminRepositoryImpl(
    private val dataSource: KaHaaDataSource
) : AdminRepository {

    override suspend fun getQuestionBanks(): AppResult<List<QuestionBank>> =
        dataSource.getQuestionBanks()

    override suspend fun createQuestionBank(bankName: String, description: String): AppResult<QuestionBank> {
        if (bankName.trim().isEmpty()) {
            return AppResult.Error("Nama bank soal wajib diisi.")
        }
        return dataSource.createQuestionBank(bankName, description)
    }

    override suspend fun updateQuestionBank(
        bankId: String,
        bankName: String,
        description: String
    ): AppResult<QuestionBank> {
        if (bankName.trim().isEmpty()) {
            return AppResult.Error("Nama bank soal wajib diisi.")
        }
        return dataSource.updateQuestionBank(bankId, bankName, description)
    }

    override suspend fun deleteQuestionBank(bankId: String): AppResult<Unit> =
        dataSource.deleteQuestionBank(bankId)

    override suspend fun getQuestionsByBank(bankId: String): AppResult<List<Question>> =
        dataSource.getQuestionsByBank(bankId)

    override suspend fun createQuestion(
        bankId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question> {
        val err = validateQuestionInput(category, question, optionA, optionB, optionC, optionD)
        if (err != null) return AppResult.Error(err)
        return dataSource.createQuestion(bankId, category, question, optionA, optionB, optionC, optionD, correctAnswer)
    }

    override suspend fun updateQuestion(
        questionId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question> {
        val err = validateQuestionInput(category, question, optionA, optionB, optionC, optionD)
        if (err != null) return AppResult.Error(err)
        return dataSource.updateQuestion(questionId, category, question, optionA, optionB, optionC, optionD, correctAnswer)
    }

    override suspend fun deleteQuestion(questionId: String): AppResult<Unit> =
        dataSource.deleteQuestion(questionId)

    override fun buildJsonTemplate(): String = JsonBlueprintHelper.generateTemplateJson()

    override suspend fun importQuestionsFromJson(
        bankId: String,
        jsonContent: String
    ): AppResult<JsonImportResult> {
        if (bankId.isBlank()) {
            return AppResult.Error("Pilih bank soal tujuan terlebih dahulu sebelum upload JSON.")
        }
        return when (val parsed = JsonBlueprintHelper.parseAndValidateBlueprint(jsonContent)) {
            is AppResult.Success -> dataSource.importQuestionsTransactional(bankId, parsed.data.questions)
            is AppResult.Error -> parsed
            AppResult.Loading -> AppResult.Error("Gagal membaca file JSON.")
        }
    }

    override suspend fun getEvents(): AppResult<List<QuizEvent>> =
        dataSource.getEvents()

    override suspend fun createEvent(
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> {
        val err = validateEventInput(eventName, bankId, startDate, endDate)
        if (err != null) return AppResult.Error(err)
        val normalizedStart = normalizeToIso(startDate) ?: return AppResult.Error("Format tanggal mulai tidak valid.")
        val normalizedEnd = normalizeToIso(endDate) ?: return AppResult.Error("Format tanggal berakhir tidak valid.")
        return dataSource.createEvent(eventName, description, bankId, normalizedStart, normalizedEnd)
    }

    override suspend fun updateEvent(
        eventId: String,
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> {
        val err = validateEventInput(eventName, bankId, startDate, endDate)
        if (err != null) return AppResult.Error(err)
        val normalizedStart = normalizeToIso(startDate) ?: return AppResult.Error("Format tanggal mulai tidak valid.")
        val normalizedEnd = normalizeToIso(endDate) ?: return AppResult.Error("Format tanggal berakhir tidak valid.")
        return dataSource.updateEvent(eventId, eventName, description, bankId, normalizedStart, normalizedEnd)
    }

    override suspend fun deleteEvent(eventId: String): AppResult<Unit> =
        dataSource.deleteEvent(eventId)

    private fun validateQuestionInput(
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String
    ): String? {
        if (category.trim().isEmpty()) return "Kategori pertanyaan wajib diisi."
        if (question.trim().isEmpty()) return "Teks pertanyaan tidak boleh kosong."
        if (listOf(optionA, optionB, optionC, optionD).any { it.trim().isEmpty() }) {
            return "Keempat pilihan jawaban (A, B, C, D) wajib diisi."
        }
        return null
    }

    private fun validateEventInput(
        eventName: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): String? {
        if (eventName.trim().isEmpty()) return "Nama event wajib diisi."
        if (bankId.isBlank()) return "Bank soal wajib dipilih."
        if (startDate.isBlank()) return "Tanggal dan waktu mulai wajib diisi."
        if (endDate.isBlank()) return "Tanggal dan waktu berakhir wajib diisi."
        val startMillis = DateTimeHelper.parseToMillis(startDate)
            ?: return "Format tanggal mulai tidak valid (gunakan YYYY-MM-DD HH:mm)."
        val endMillis = DateTimeHelper.parseToMillis(endDate)
            ?: return "Format tanggal berakhir tidak valid (gunakan YYYY-MM-DD HH:mm)."
        if (endMillis < startMillis) {
            return "Tanggal berakhir tidak boleh lebih awal dari tanggal mulai."
        }
        return null
    }

    private fun normalizeToIso(raw: String): String? {
        val millis = DateTimeHelper.parseToMillis(raw) ?: return null
        return DateTimeHelper.fromEpochMillisIso(millis)
    }
}
