package com.example.kahaa.data.source

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.core.result.ErrorMapper
import com.example.kahaa.data.remote.KaHaaApiService
import com.example.kahaa.data.remote.dto.AdminLoginRequestDto
import com.example.kahaa.data.remote.dto.ApiErrorDto
import com.example.kahaa.data.remote.dto.CreateEventRequestDto
import com.example.kahaa.data.remote.dto.CreateQuestionBankRequestDto
import com.example.kahaa.data.remote.dto.CreateQuestionRequestDto
import com.example.kahaa.data.remote.dto.EventAnswerItemDto
import com.example.kahaa.data.remote.dto.ImportJsonRequestDto
import com.example.kahaa.data.remote.dto.SubmitEventRequestDto
import com.example.kahaa.data.remote.dto.UpdateEventRequestDto
import com.example.kahaa.data.remote.dto.UpdateQuestionBankRequestDto
import com.example.kahaa.data.remote.dto.UpdateQuestionRequestDto
import com.example.kahaa.data.remote.dto.toDomain
import com.example.kahaa.data.remote.dto.toDto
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
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * Implementasi DataSource terhubung ke Backend REST API melalui Retrofit.
 */
class RemoteKaHaaDataSource(
    private val apiService: KaHaaApiService,
    private val gson: Gson = Gson()
) : KaHaaDataSource {

    override suspend fun loginAdmin(email: String, password: String): AppResult<AdminSession> =
        safeCall { apiService.loginAdmin(AdminLoginRequestDto(email.trim(), password)).toDomain() }

    override suspend fun getHomeSummary(playerName: String): AppResult<HomeSummary> =
        safeCall { apiService.getHomeSummary(playerName.trim()).toDomain(fallbackPlayerName = playerName.trim()) }

    override suspend fun getNormalQuizQuestions(limit: Int): AppResult<List<Question>> =
        safeCall { apiService.getNormalQuizQuestions(limit).map { it.toDomain() } }

    override suspend fun submitNormalQuizAttempt(submission: NormalQuizSubmission): AppResult<NormalQuizAttempt> =
        safeCall { apiService.submitNormalQuizAttempt(submission.toDto()).toDomain(fallbackPlayerName = submission.playerName) }

    override suspend fun getEvents(): AppResult<List<QuizEvent>> =
        safeCall { apiService.getEvents().map { it.toDomain() } }

    override suspend fun getEventDetail(eventId: String, playerName: String): AppResult<EventDetailInfo> =
        safeCall { apiService.getEventDetail(eventId, playerName.trim()).toDomain() }

    override suspend fun startEventQuiz(eventId: String, playerName: String): AppResult<List<Question>> =
        safeCall { apiService.startEventQuiz(eventId, playerName.trim()).questions.orEmpty().map { it.toDomain() } }

    override suspend fun submitEventQuiz(
        eventId: String,
        playerName: String,
        answers: Map<String, AnswerKey>,
        completionTimeSeconds: Int
    ): AppResult<EventSubmissionResult> = safeCall {
        val answerItems = answers.map { (questionId, key) ->
            EventAnswerItemDto(questionId = questionId, answer = key.name)
        }
        apiService.submitEventQuiz(
            eventId = eventId,
            request = SubmitEventRequestDto(
                playerName = playerName.trim(),
                answers = answerItems,
                completionTimeSeconds = completionTimeSeconds
            )
        ).toDomain(fallbackEventId = eventId, fallbackPlayerName = playerName.trim())
    }

    override suspend fun getEventLeaderboard(eventId: String): AppResult<List<LeaderboardEntry>> =
        safeCall {
            apiService.getEventLeaderboard(eventId)
                .mapIndexed { index, dto -> dto.toDomain(fallbackRank = index + 1, fallbackEventId = eventId) }
        }

    override suspend fun getProfileStats(playerName: String): AppResult<ProfileStats> =
        safeCall { apiService.getProfileStats(playerName.trim()).toDomain(fallbackPlayerName = playerName.trim()) }

    override suspend fun getQuestionBanks(): AppResult<List<QuestionBank>> =
        safeCall { apiService.getQuestionBanks().map { it.toDomain() } }

    override suspend fun createQuestionBank(bankName: String, description: String): AppResult<QuestionBank> =
        safeCall {
            apiService.createQuestionBank(CreateQuestionBankRequestDto(bankName.trim(), description.trim()))
                .toDomain()
        }

    override suspend fun updateQuestionBank(
        bankId: String,
        bankName: String,
        description: String
    ): AppResult<QuestionBank> = safeCall {
        apiService.updateQuestionBank(bankId, UpdateQuestionBankRequestDto(bankName.trim(), description.trim()))
            .toDomain()
    }

    override suspend fun deleteQuestionBank(bankId: String): AppResult<Unit> =
        safeCall { apiService.deleteQuestionBank(bankId) }

    override suspend fun getQuestionsByBank(bankId: String): AppResult<List<Question>> =
        safeCall { apiService.getQuestionsByBank(bankId).map { it.toDomain() } }

    override suspend fun createQuestion(
        bankId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question> = safeCall {
        apiService.createQuestion(
            CreateQuestionRequestDto(
                bankId = bankId,
                category = category.trim(),
                question = question.trim(),
                optionA = optionA.trim(),
                optionB = optionB.trim(),
                optionC = optionC.trim(),
                optionD = optionD.trim(),
                correctAnswer = correctAnswer.name
            )
        ).toDomain()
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
    ): AppResult<Question> = safeCall {
        apiService.updateQuestion(
            questionId = questionId,
            request = UpdateQuestionRequestDto(
                category = category.trim(),
                question = question.trim(),
                optionA = optionA.trim(),
                optionB = optionB.trim(),
                optionC = optionC.trim(),
                optionD = optionD.trim(),
                correctAnswer = correctAnswer.name
            )
        ).toDomain()
    }

    override suspend fun deleteQuestion(questionId: String): AppResult<Unit> =
        safeCall { apiService.deleteQuestion(questionId) }

    override suspend fun importQuestionsTransactional(
        bankId: String,
        questions: List<BlueprintQuestionInput>
    ): AppResult<JsonImportResult> = safeCall {
        val response = apiService.importQuestionsJson(
            bankId = bankId,
            request = ImportJsonRequestDto(questions = questions.map { it.toDto() })
        )
        JsonImportResult(
            bankId = response.bankId.orEmpty().ifBlank { bankId },
            importedCount = response.importedCount ?: questions.size
        )
    }

    override suspend fun createEvent(
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> = safeCall {
        apiService.createEvent(
            CreateEventRequestDto(
                eventName = eventName.trim(),
                description = description.trim(),
                bankId = bankId,
                startDate = startDate,
                endDate = endDate
            )
        ).toDomain()
    }

    override suspend fun updateEvent(
        eventId: String,
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> = safeCall {
        apiService.updateEvent(
            eventId = eventId,
            request = UpdateEventRequestDto(
                eventName = eventName.trim(),
                description = description.trim(),
                bankId = bankId,
                startDate = startDate,
                endDate = endDate
            )
        ).toDomain()
    }

    override suspend fun deleteEvent(eventId: String): AppResult<Unit> =
        safeCall { apiService.deleteEvent(eventId) }

    private suspend inline fun <T> safeCall(crossinline block: suspend () -> T): AppResult<T> {
        return try {
            AppResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val serverMessage = extractServerMessage(e)
            AppResult.Error(
                message = serverMessage ?: ErrorMapper.toUserMessage(e),
                code = e.code(),
                cause = e
            )
        } catch (e: Exception) {
            AppResult.Error(
                message = ErrorMapper.toUserMessage(e),
                cause = e
            )
        }
    }

    private fun extractServerMessage(exception: HttpException): String? {
        return try {
            val raw = exception.response()?.errorBody()?.string() ?: return null
            val dto = gson.fromJson(raw, ApiErrorDto::class.java)
            dto?.message?.takeIf { it.isNotBlank() } ?: dto?.error?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
