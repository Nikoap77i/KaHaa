package com.example.kahaa.data.source

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.domain.model.AdminSession
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.BlueprintQuestionInput
import com.example.kahaa.domain.model.EventDetailInfo
import com.example.kahaa.domain.model.EventSubmissionResult
import com.example.kahaa.domain.model.HomeSummary
import com.example.kahaa.domain.model.JsonImportResult
import com.example.kahaa.domain.model.LeaderboardEntry
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.NormalQuizSubmission
import com.example.kahaa.domain.model.ProfileStats
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.domain.model.QuizEvent

/**
 * Kontrak DataSource bersama yang mengabstraksikan backend REST API (`RemoteKaHaaDataSource`)
 * dan implementasi sementara lokal (`FakeRemoteDataSource`) saat backend belum di-hosting.
 */
interface KaHaaDataSource {

    // Admin Auth
    suspend fun loginAdmin(email: String, password: String): AppResult<AdminSession>

    // Home & Normal Quiz
    suspend fun getHomeSummary(playerName: String): AppResult<HomeSummary>
    suspend fun getNormalQuizQuestions(limit: Int = 10): AppResult<List<Question>>
    suspend fun submitNormalQuizAttempt(submission: NormalQuizSubmission): AppResult<NormalQuizAttempt>

    // Events & Leaderboard
    suspend fun getEvents(): AppResult<List<QuizEvent>>
    suspend fun getEventDetail(eventId: String, playerName: String): AppResult<EventDetailInfo>
    suspend fun startEventQuiz(eventId: String, playerName: String): AppResult<List<Question>>
    suspend fun submitEventQuiz(
        eventId: String,
        playerName: String,
        answers: Map<String, AnswerKey>,
        completionTimeSeconds: Int
    ): AppResult<EventSubmissionResult>
    suspend fun getEventLeaderboard(eventId: String): AppResult<List<LeaderboardEntry>>

    // Profile
    suspend fun getProfileStats(playerName: String): AppResult<ProfileStats>

    // Admin: Bank Soal & Questions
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
    suspend fun importQuestionsTransactional(
        bankId: String,
        questions: List<BlueprintQuestionInput>
    ): AppResult<JsonImportResult>

    // Admin: Events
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
