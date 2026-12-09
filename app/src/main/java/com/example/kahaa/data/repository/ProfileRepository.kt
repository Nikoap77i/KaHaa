package com.example.kahaa.data.repository

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.domain.model.ProfileStats

/**
 * Kontrak & implementasi milik Person 2 (Profile & Statistik Normal Quiz).
 */
interface ProfileRepository {
    suspend fun getProfileStats(playerName: String): AppResult<ProfileStats>
}

class ProfileRepositoryImpl(
    private val dataSource: KaHaaDataSource
) : ProfileRepository {

    override suspend fun getProfileStats(playerName: String): AppResult<ProfileStats> {
        val cleanName = playerName.trim()
        if (cleanName.isEmpty()) {
            return AppResult.Error("Username pemain tidak ditemukan untuk memuat statistik.")
        }
        return dataSource.getProfileStats(cleanName)
    }
}
