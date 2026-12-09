package com.example.kahaa.data.repository

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.domain.model.AdminSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Kontrak autentikasi bersama:
 * - Login pemain dikelola oleh Person 1.
 * - Login admin dikelola oleh Person 3.
 */
interface AuthRepository {
    val currentPlayerName: StateFlow<String?>
    val currentAdminSession: StateFlow<AdminSession?>

    fun loginPlayer(rawUsername: String): AppResult<String>
    fun logoutPlayer()

    suspend fun loginAdmin(email: String, password: String): AppResult<AdminSession>
    fun logoutAdmin()
}

class AuthRepositoryImpl(
    private val dataSource: KaHaaDataSource
) : AuthRepository {

    private val _currentPlayerName = MutableStateFlow<String?>(null)
    override val currentPlayerName: StateFlow<String?> = _currentPlayerName.asStateFlow()

    private val _currentAdminSession = MutableStateFlow<AdminSession?>(null)
    override val currentAdminSession: StateFlow<AdminSession?> = _currentAdminSession.asStateFlow()

    override fun loginPlayer(rawUsername: String): AppResult<String> {
        val clean = rawUsername.trim()
        if (clean.isEmpty()) {
            return AppResult.Error("Username tidak boleh kosong.")
        }
        if (clean.length < 2) {
            return AppResult.Error("Username minimal terdiri dari 2 karakter.")
        }
        if (clean.length > 30) {
            return AppResult.Error("Username maksimal 30 karakter.")
        }
        val validPattern = Regex("^[a-zA-Z0-9_ .-]+$")
        if (!validPattern.matches(clean)) {
            return AppResult.Error("Username hanya boleh berisi huruf, angka, spasi, titik, strip, atau garis bawah.")
        }
        _currentPlayerName.value = clean
        return AppResult.Success(clean)
    }

    override fun logoutPlayer() {
        _currentPlayerName.value = null
    }

    override suspend fun loginAdmin(email: String, password: String): AppResult<AdminSession> {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            return AppResult.Error("Email admin wajib diisi.")
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AppResult.Error("Format email admin tidak valid.")
        }
        if (password.isBlank()) {
            return AppResult.Error("Password admin wajib diisi.")
        }
        return when (val result = dataSource.loginAdmin(cleanEmail, password)) {
            is AppResult.Success -> {
                _currentAdminSession.value = result.data
                result
            }
            is AppResult.Error -> result
            AppResult.Loading -> result
        }
    }

    override fun logoutAdmin() {
        _currentAdminSession.value = null
    }
}
