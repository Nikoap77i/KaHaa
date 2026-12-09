package com.example.kahaa.core.result

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Representasi seragam untuk hasil operasi asynchronous di seluruh Repository dan ViewModel.
 */
sealed interface AppResult<out T> {
    data object Loading : AppResult<Nothing>
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val cause: Throwable? = null
    ) : AppResult<Nothing>
}

/**
 * Mengubah exception jaringan/API/domain menjadi pesan ramah pengguna dalam Bahasa Indonesia.
 */
object ErrorMapper {
    fun toUserMessage(throwable: Throwable, fallback: String = "Terjadi kesalahan. Silakan coba lagi."): String {
        return when (throwable) {
            is UnknownHostException -> "Koneksi internet terputus atau server tidak ditemukan."
            is SocketTimeoutException -> "Koneksi ke server habis waktu. Periksa internet Anda dan coba lagi."
            is IOException -> "Gagal terhubung ke server. Periksa koneksi internet Anda."
            is HttpException -> when (throwable.code()) {
                400 -> "Data yang dikirim tidak valid."
                401 -> "Sesi atau kredensial tidak valid."
                403 -> "Anda tidak memiliki izin untuk aksi ini."
                404 -> "Data tidak ditemukan di server."
                409 -> "Data sudah terdaftar atau terjadi konflik."
                in 500..599 -> "Server sedang bermasalah (${throwable.code()}). Coba lagi nanti."
                else -> "Terjadi kesalahan server (${throwable.code()})."
            }
            is IllegalArgumentException,
            is IllegalStateException -> throwable.message?.takeIf { it.isNotBlank() } ?: fallback
            else -> throwable.message?.takeIf { it.isNotBlank() } ?: fallback
        }
    }
}
