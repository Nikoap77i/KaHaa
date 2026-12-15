package com.example.kahaa

import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.data.remote.RetrofitClient
import com.example.kahaa.data.remote.dto.CategoryBreakdownDto
import com.example.kahaa.data.remote.dto.EventAnswerItemDto
import com.example.kahaa.data.remote.dto.EventDetailResponseDto
import com.example.kahaa.data.remote.dto.EventDto
import com.example.kahaa.data.remote.dto.EventStartDataDto
import com.example.kahaa.data.remote.dto.HomeSummaryDto
import com.example.kahaa.data.remote.dto.LeaderboardEntryDto
import com.example.kahaa.data.remote.dto.ProfileStatsDto
import com.example.kahaa.data.remote.dto.QuestionDto
import com.example.kahaa.data.remote.dto.SubmitEventRequestDto
import com.example.kahaa.data.remote.dto.SubmitNormalQuizAttemptRequestDto
import com.example.kahaa.data.remote.dto.toDomain
import com.example.kahaa.domain.model.EventStatus
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Menguji kesesuaian parsing DTO & mapper terhadap struktur JSON aktual dari production API
 * (https://api.2derajat.com).
 */
class ProductionApiParsingTest {

    private val gson = Gson()

    @Test
    fun parsesHomeSummaryAndActiveEventsEnvelope() {
        val raw = """
            {"success":true,"data":{"normalQuizCount":2,"activeEvents":[{"id":"event-test-001","event_name":"KaHaa Testing Event","description":"Event uji","start_date":"2026-12-14T18:40:15.362525","end_date":"2099-12-21T19:40:15.362525"}]}}
        """.trimIndent()
        val unwrapped = RetrofitClient.unwrapSuccessDataIfPresent(raw)
        val dto = gson.fromJson(unwrapped, HomeSummaryDto::class.java)
        val domain = dto.toDomain(fallbackPlayerName = "Matthew")

        assertEquals("Matthew", domain.playerName)
        assertEquals(2, domain.totalQuizzesPlayed)
        assertEquals(1, domain.activeEvents.size)
        assertEquals("KaHaa Testing Event", domain.activeEvents.first().eventName)
        assertEquals(EventStatus.ACTIVE, domain.activeEvents.first().status)
    }

    @Test
    fun parsesEventsListAndFlatEventDetail() {
        val listRaw = """
            {"success":true,"totalEvents":1,"data":[{"id":"ev-1","event_name":"KaHaa Submit Testing","description":"Desc","bank_id":"bank-indonesia-01","start_date":"2026-12-15T00:00:00","end_date":"2099-12-22T23:59:00","event_status":"active"}]}
        """.trimIndent()
        val unwrappedList = RetrofitClient.unwrapSuccessDataIfPresent(listRaw)
        val listType = object : TypeToken<List<EventDto>>() {}.type
        val events: List<EventDto> = gson.fromJson(unwrappedList, listType)
        assertEquals(1, events.size)
        assertEquals(EventStatus.ACTIVE, events[0].toDomain().status)

        val detailRaw = """
            {"success":true,"data":{"id":"ev-1","event_name":"KaHaa Submit Testing","description":"Desc","bank_id":"bank-indonesia-01","start_date":"2026-12-15T00:00:00","end_date":"2099-12-22T23:59:00","event_status":"active","hasParticipated":true}}
        """.trimIndent()
        val unwrappedDetail = RetrofitClient.unwrapSuccessDataIfPresent(detailRaw)
        val detail = gson.fromJson(unwrappedDetail, EventDetailResponseDto::class.java).toDomain()
        assertEquals("ev-1", detail.event.id)
        assertTrue(detail.hasPlayerParticipated)
    }

    @Test
    fun parsesEventStartQuestionsWithoutCorrectAnswer() {
        val raw = """
            {"success":true,"message":"Event started successfully!","data":{"eventId":"event-test-001","eventName":"KaHaa Testing Event","playerName":"test","totalQuestions":1,"questions":[{"id":"pu-19","category":"Pengetahuan Umum","question":"Apa kepanjangan NKRI?","option_a":"A","option_b":"B","option_c":"C","option_d":"D"}]}}
        """.trimIndent()
        val unwrapped = RetrofitClient.unwrapSuccessDataIfPresent(raw)
        val data = gson.fromJson(unwrapped, EventStartDataDto::class.java)
        val questions = data.questions.orEmpty()
        assertEquals(1, questions.size)
        val q = questions[0].toDomain()
        assertEquals("pu-19", q.id)
        assertEquals("Apa kepanjangan NKRI?", q.question)
    }

    @Test
    fun parsesLeaderboardAndProfileStatsCamelCase() {
        val lbRaw = """
            {"success":true,"eventId":"ev-1","eventName":"KaHaa","totalParticipants":1,"data":[{"rank":1,"playerName":"TesterBaru","score":100,"correctAnswers":20,"totalQuestions":20,"completionTime":120,"completedAt":"2026-12-15T06:19:24.419313"}]}
        """.trimIndent()
        val unwrappedLb = RetrofitClient.unwrapSuccessDataIfPresent(lbRaw)
        val lbType = object : TypeToken<List<LeaderboardEntryDto>>() {}.type
        val board: List<LeaderboardEntryDto> = gson.fromJson(unwrappedLb, lbType)
        assertEquals(1, board.size)
        assertEquals(120, board[0].toDomain(fallbackEventId = "ev-1").completionTimeSeconds)

        val profileRaw = """
            {"success":true,"data":{"totalAttempts":2,"scoreProgression":[{"attemptId":"a1","score":80,"totalQuestions":10,"correctAnswers":8,"playedAt":"2026-12-14T19:28:38.149495"},{"attemptId":"a2","score":90,"totalQuestions":10,"correctAnswers":9,"playedAt":"2026-12-15T08:27:46.215049"}],"categoryMastery":[{"category":"Pengetahuan Umum","totalQuestions":4,"correctAnswers":4,"masteryPercentage":100}]}}
        """.trimIndent()
        val unwrappedProfile = RetrofitClient.unwrapSuccessDataIfPresent(profileRaw)
        val stats = gson.fromJson(unwrappedProfile, ProfileStatsDto::class.java).toDomain("Matthew")
        assertFalse(stats.isEmpty)
        assertEquals(2, stats.totalAttempts)
        assertEquals(90, stats.highestScore)
        assertEquals(85, stats.averageAccuracyPercent)
        assertEquals(100, stats.categoryMasteries[0].masteryPercent)
    }

    @Test
    fun parsesMicrosecondTimestampsAndSerializesCamelCaseRequests() {
        assertNotNull(DateTimeHelper.parseToMillis("2026-12-14T18:40:15.362525"))
        assertNotNull(DateTimeHelper.parseToMillis("2026-12-15T00:00:00"))

        val normalReq = gson.toJson(
            SubmitNormalQuizAttemptRequestDto(
                playerName = "Matthew",
                category = "Campuran (Semua)",
                score = 80,
                totalQuestions = 10,
                correctAnswers = 8,
                categoryStats = listOf(CategoryBreakdownDto("Sejarah", 2, 2))
            )
        )
        assertTrue(normalReq.contains("\"playerName\":\"Matthew\""))
        assertTrue(normalReq.contains("\"categoryStats\""))

        val eventReq = gson.toJson(
            SubmitEventRequestDto(
                playerName = "Matthew",
                answers = listOf(EventAnswerItemDto("pu-01", "A")),
                completionTimeSeconds = 45
            )
        )
        assertTrue(eventReq.contains("\"playerName\":\"Matthew\""))
        assertTrue(eventReq.contains("\"answer\":\"A\""))
        assertTrue(eventReq.contains("\"completionTime\":45"))

        val directArray = """[{"id":"pu-01","bank_id":"bank-indonesia-01","category":"Umum","question":"Q?","option_a":"A","option_b":"B","option_c":"C","option_d":"D","correct_answer":"A"}]"""
        val qType = object : TypeToken<List<QuestionDto>>() {}.type
        val parsedDirect: List<QuestionDto> = gson.fromJson(RetrofitClient.unwrapSuccessDataIfPresent(directArray), qType)
        assertEquals(1, parsedDirect.size)
    }
}
