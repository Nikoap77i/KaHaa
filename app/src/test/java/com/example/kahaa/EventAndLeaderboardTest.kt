package com.example.kahaa

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.EventRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventAndLeaderboardTest {

    @Test
    fun activeEvent_givesSameQuestions_preventsDuplicatePlayer_andSortsLeaderboardWithTieBreaker() = runTest {
        val dataSource = FakeRemoteDataSource(devAdminEmail = "", devAdminPassword = "")
        val eventRepo = EventRepositoryImpl(dataSource)

        // UPCOMING event harus ditolak
        val upcomingStart = eventRepo.startEventQuiz("ev-upcoming-01", "Rina")
        assertTrue(upcomingStart is AppResult.Error)

        // FINISHED event harus ditolak
        val finishedStart = eventRepo.startEventQuiz("ev-finished-01", "Rina")
        assertTrue(finishedStart is AppResult.Error)

        // ACTIVE event mengembalikan soal identik untuk semua peserta
        val qRina = (eventRepo.startEventQuiz("ev-active-01", "Rina") as AppResult.Success).data
        val qAndi = (eventRepo.startEventQuiz("ev-active-01", "Andi") as AppResult.Success).data
        assertEquals(qRina.map { it.id }, qAndi.map { it.id })

        // Rina & Andi sama-sama benar semua (skor 100), Andi lebih cepat (25s vs 40s)
        val correctMap = qRina.associate { it.id to it.correctOriginalKey }
        val rinaSubmit = eventRepo.submitEventQuiz("ev-active-01", "Rina", correctMap, 40)
        assertTrue(rinaSubmit is AppResult.Success)
        val andiSubmit = eventRepo.submitEventQuiz("ev-active-01", "Andi", correctMap, 25)
        assertTrue(andiSubmit is AppResult.Success)

        // Rina mencoba ikut lagi dengan spasi & huruf besar berbeda -> ditolak!
        val duplicateStart = eventRepo.startEventQuiz("ev-active-01", " rina ")
        assertTrue(duplicateStart is AppResult.Error)

        // Leaderboard: Andi (#1, 100 pts, 25s) > Rina (#2, 100 pts, 40s) > Dimas (#3, 100 pts, 42s)
        val board = (eventRepo.getEventLeaderboard("ev-active-01") as AppResult.Success).data
        assertEquals("Andi", board[0].playerName)
        assertEquals(1, board[0].rank)
        assertEquals("Rina", board[1].playerName)
        assertEquals(2, board[1].rank)
        assertEquals("Dimas", board[2].playerName)
        assertEquals(3, board[2].rank)
    }
}
