package com.example.kahaa.core.config

import com.example.kahaa.BuildConfig

/**
 * Konfigurasi terpusat untuk koneksi backend API.
 * Base URL dan toggle mode remote dapat diubah melalui `local.properties` atau runtime
 * tanpa mengubah logic Repository maupun ViewModel.
 */
object ApiConfig {
    val baseUrl: String = normalizeBaseUrl(BuildConfig.KAHAA_API_BASE_URL)
    val useRemoteApi: Boolean = BuildConfig.KAHAA_USE_REMOTE_API

    private fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifEmpty { "https://api.kahaa.example.com/" }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }
}
