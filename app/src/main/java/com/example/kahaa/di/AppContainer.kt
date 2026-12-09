package com.example.kahaa.di

import com.example.kahaa.core.config.ApiConfig
import com.example.kahaa.data.remote.KaHaaApiService
import com.example.kahaa.data.remote.RetrofitClient
import com.example.kahaa.data.repository.AdminRepository
import com.example.kahaa.data.repository.AdminRepositoryImpl
import com.example.kahaa.data.repository.AuthRepository
import com.example.kahaa.data.repository.AuthRepositoryImpl
import com.example.kahaa.data.repository.EventRepository
import com.example.kahaa.data.repository.EventRepositoryImpl
import com.example.kahaa.data.repository.ProfileRepository
import com.example.kahaa.data.repository.ProfileRepositoryImpl
import com.example.kahaa.data.repository.QuizRepository
import com.example.kahaa.data.repository.QuizRepositoryImpl
import com.example.kahaa.data.source.FakeRemoteDataSource
import com.example.kahaa.data.source.KaHaaDataSource
import com.example.kahaa.data.source.RemoteKaHaaDataSource

/**
 * Manual dependency injection sederhana dan konsisten untuk seluruh fitur aplikasi.
 * Mengganti `useRemoteApi = true` di `local.properties` / `ApiConfig` akan langsung
 * mengarahkan seluruh repository ke Retrofit `RemoteKaHaaDataSource`.
 */
class AppContainer(
    useRemoteApi: Boolean = ApiConfig.useRemoteApi,
    baseUrl: String = ApiConfig.baseUrl
) {
    private var tokenHolder: String? = null

    val apiService: KaHaaApiService by lazy {
        RetrofitClient.createApiService(
            baseUrl = baseUrl,
            tokenProvider = { tokenHolder }
        )
    }

    val dataSource: KaHaaDataSource by lazy {
        if (useRemoteApi) {
            RemoteKaHaaDataSource(apiService = apiService)
        } else {
            FakeRemoteDataSource()
        }
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(dataSource = dataSource)
    }

    val quizRepository: QuizRepository by lazy {
        QuizRepositoryImpl(dataSource = dataSource)
    }

    val eventRepository: EventRepository by lazy {
        EventRepositoryImpl(dataSource = dataSource)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(dataSource = dataSource)
    }

    val adminRepository: AdminRepository by lazy {
        AdminRepositoryImpl(dataSource = dataSource)
    }

    fun updateAdminToken(token: String?) {
        tokenHolder = token
    }
}
