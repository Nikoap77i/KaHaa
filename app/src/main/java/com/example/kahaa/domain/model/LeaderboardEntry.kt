package com.example.kahaa.domain.model

/**
 * Domain model untuk tabel `leaderboard`.
 * Diurutkan berdasarkan: 1) score tertinggi, 2) completionTimeSeconds tercepat.
 */
data class LeaderboardEntry(
    val id: String,
    val eventId: String,
    val playerName: String,
    val normalizedPlayerName: String,
    val score: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val completionTimeSeconds: Int,
    val completedAt: String,
    val rank: Int = 0
)
