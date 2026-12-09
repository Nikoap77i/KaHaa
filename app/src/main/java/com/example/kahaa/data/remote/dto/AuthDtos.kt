package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiErrorDto(
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null
)

data class AdminLoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class AdminUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String
)

data class AdminLoginResponseDto(
    @SerializedName("token") val token: String,
    @SerializedName("admin") val admin: AdminUserDto
)
