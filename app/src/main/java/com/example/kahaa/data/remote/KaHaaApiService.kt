package com.example.kahaa.data.remote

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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Kontrak REST API bersama (dikelola oleh Person 1 untuk integrasi API).
 */
interface KaHaaApiService {

    // --- Admin Auth ---
    @POST("api/auth/admin/login")
    suspend fun loginAdmin(@Body request: AdminLoginRequestDto): AdminLoginResponseDto

    // --- Home & Normal Quiz ---
    @GET("api/home/summary")
    suspend fun getHomeSummary(@Query("player_name") playerName: String): HomeSummaryDto

    @GET("api/normal-quiz/questions")
    suspend fun getNormalQuizQuestions(@Query("limit") limit: Int = 10): List<QuestionDto>

    @POST("api/normal-quiz/attempts")
    suspend fun submitNormalQuizAttempt(@Body request: SubmitNormalQuizAttemptRequestDto): NormalQuizAttemptDto

    // --- Events & Leaderboard ---
    @GET("api/events")
    suspend fun getEvents(): List<EventDto>

    @GET("api/events/{eventId}")
    suspend fun getEventDetail(
        @Path("eventId") eventId: String,
        @Query("player_name") playerName: String
    ): EventDetailResponseDto

    @GET("api/events/{eventId}/start")
    suspend fun startEventQuiz(
        @Path("eventId") eventId: String,
        @Query("player_name") playerName: String
    ): EventStartDataDto

    @POST("api/events/{eventId}/submit")
    suspend fun submitEventQuiz(
        @Path("eventId") eventId: String,
        @Body request: SubmitEventRequestDto
    ): EventSubmitResponseDto

    @GET("api/events/{eventId}/leaderboard")
    suspend fun getEventLeaderboard(@Path("eventId") eventId: String): List<LeaderboardEntryDto>

    // --- Profile ---
    @GET("api/profile/stats")
    suspend fun getProfileStats(@Query("player_name") playerName: String): ProfileStatsDto

    // --- Admin: Bank Soal & Questions ---
    @GET("api/admin/question-banks")
    suspend fun getQuestionBanks(): List<QuestionBankDto>

    @POST("api/admin/question-banks")
    suspend fun createQuestionBank(@Body request: CreateQuestionBankRequestDto): QuestionBankDto

    @PUT("api/admin/question-banks/{bankId}")
    suspend fun updateQuestionBank(
        @Path("bankId") bankId: String,
        @Body request: UpdateQuestionBankRequestDto
    ): QuestionBankDto

    @DELETE("api/admin/question-banks/{bankId}")
    suspend fun deleteQuestionBank(@Path("bankId") bankId: String)

    @GET("api/admin/question-banks/{bankId}/questions")
    suspend fun getQuestionsByBank(@Path("bankId") bankId: String): List<QuestionDto>

    @POST("api/admin/questions")
    suspend fun createQuestion(@Body request: CreateQuestionRequestDto): QuestionDto

    @PUT("api/admin/questions/{questionId}")
    suspend fun updateQuestion(
        @Path("questionId") questionId: String,
        @Body request: UpdateQuestionRequestDto
    ): QuestionDto

    @DELETE("api/admin/questions/{questionId}")
    suspend fun deleteQuestion(@Path("questionId") questionId: String)

    @POST("api/admin/question-banks/{bankId}/import-json")
    suspend fun importQuestionsJson(
        @Path("bankId") bankId: String,
        @Body request: ImportJsonRequestDto
    ): ImportJsonResponseDto

    // --- Admin: Events ---
    @GET("api/admin/events")
    suspend fun getAdminEvents(): List<EventDto>

    @POST("api/admin/events")
    suspend fun createEvent(@Body request: CreateEventRequestDto): EventDto

    @PUT("api/admin/events/{eventId}")
    suspend fun updateEvent(
        @Path("eventId") eventId: String,
        @Body request: UpdateEventRequestDto
    ): EventDto

    @DELETE("api/admin/events/{eventId}")
    suspend fun deleteEvent(@Path("eventId") eventId: String)
}
