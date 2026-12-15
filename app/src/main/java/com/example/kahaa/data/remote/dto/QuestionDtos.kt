package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class QuestionBankDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName(value = "bank_name", alternate = ["bankName"]) val bankName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName(value = "question_count", alternate = ["questionCount"]) val questionCount: Int? = null,
    @SerializedName(value = "created_at", alternate = ["createdAt"]) val createdAt: String? = null,
    @SerializedName(value = "updated_at", alternate = ["updatedAt"]) val updatedAt: String? = null
)

data class CreateQuestionBankRequestDto(
    @SerializedName("bank_name") val bankName: String,
    @SerializedName("description") val description: String
)

data class UpdateQuestionBankRequestDto(
    @SerializedName("bank_name") val bankName: String,
    @SerializedName("description") val description: String
)

data class QuestionDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName(value = "bank_id", alternate = ["bankId"]) val bankId: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("question") val question: String? = null,
    @SerializedName("option_a") val optionA: String? = null,
    @SerializedName("option_b") val optionB: String? = null,
    @SerializedName("option_c") val optionC: String? = null,
    @SerializedName("option_d") val optionD: String? = null,
    @SerializedName(value = "correct_answer", alternate = ["correctAnswer"]) val correctAnswer: String? = null,
    @SerializedName(value = "created_at", alternate = ["createdAt"]) val createdAt: String? = null,
    @SerializedName(value = "updated_at", alternate = ["updatedAt"]) val updatedAt: String? = null
)

data class CreateQuestionRequestDto(
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("category") val category: String,
    @SerializedName("question") val question: String,
    @SerializedName("option_a") val optionA: String,
    @SerializedName("option_b") val optionB: String,
    @SerializedName("option_c") val optionC: String,
    @SerializedName("option_d") val optionD: String,
    @SerializedName("correct_answer") val correctAnswer: String
)

data class UpdateQuestionRequestDto(
    @SerializedName("category") val category: String,
    @SerializedName("question") val question: String,
    @SerializedName("option_a") val optionA: String,
    @SerializedName("option_b") val optionB: String,
    @SerializedName("option_c") val optionC: String,
    @SerializedName("option_d") val optionD: String,
    @SerializedName("correct_answer") val correctAnswer: String
)

data class ImportJsonQuestionDto(
    @SerializedName("category") val category: String,
    @SerializedName("question") val question: String,
    @SerializedName("option_a") val optionA: String,
    @SerializedName("option_b") val optionB: String,
    @SerializedName("option_c") val optionC: String,
    @SerializedName("option_d") val optionD: String,
    @SerializedName("correct_answer") val correctAnswer: String
)

data class ImportJsonRequestDto(
    @SerializedName("questions") val questions: List<ImportJsonQuestionDto>
)

data class ImportJsonResponseDto(
    @SerializedName(value = "bank_id", alternate = ["bankId"]) val bankId: String? = null,
    @SerializedName(value = "imported_count", alternate = ["importedCount", "count"]) val importedCount: Int? = null
)
