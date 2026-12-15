package com.example.kahaa.data.remote

import com.example.kahaa.BuildConfig
import com.example.kahaa.core.config.ApiConfig
import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Factory Retrofit yang mudah dikonfigurasi. Base URL diambil dari ApiConfig
 * sehingga penggantian URL backend tidak memengaruhi logika fitur lain.
 */
object RetrofitClient {

    fun createApiService(
        baseUrl: String = ApiConfig.baseUrl,
        tokenProvider: () -> String? = { null }
    ): KaHaaApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = tokenProvider()
            val request = if (!token.isNullOrBlank()) {
                original.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                original
            }
            chain.proceed(request)
        }

        // Express.js membungkus sebagian besar respons sukses dalam { "success": true, "data": ... }.
        // Interceptor ini membuka wrapper "data" secara transparan bila ada.
        val envelopeUnwrapInterceptor = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            val body = response.body
            if (!response.isSuccessful || body == null) {
                return@Interceptor response
            }
            val raw = body.string()
            val unwrapped = unwrapSuccessDataIfPresent(raw)
            response.newBuilder()
                .body(unwrapped.toResponseBody(body.contentType()))
                .build()
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(envelopeUnwrapInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KaHaaApiService::class.java)
    }

    internal fun unwrapSuccessDataIfPresent(rawJson: String): String {
        if (rawJson.isBlank()) return rawJson
        return try {
            val element = JsonParser.parseString(rawJson)
            if (!element.isJsonObject) return rawJson
            val obj = element.asJsonObject
            val hasSuccessTrue = obj.get("success")?.let {
                it.isJsonPrimitive && it.asJsonPrimitive.isBoolean && it.asBoolean
            } == true
            val dataElem = obj.get("data")
            if (hasSuccessTrue && dataElem != null && !dataElem.isJsonNull) {
                dataElem.toString()
            } else {
                rawJson
            }
        } catch (_: Exception) {
            rawJson
        }
    }
}
