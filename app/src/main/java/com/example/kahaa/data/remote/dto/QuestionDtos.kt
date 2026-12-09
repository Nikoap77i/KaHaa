package com.example.kahaa.data.remote.dto

import com.google.gson.annotations.SerializedName

data class QuestionBankDto(
    @SerializedName("id") val id: String,
    @SerializedName("bank_name") val bankName: String,
    @SerializedName("description") val description: String = "",
    @SerializedName("question_count") val questionCount: Int = 0,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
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
    @SerializedName("id") val id: String,
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("category") val category: String,
    @SerializedName("question") val question: String,
    @SerializedName("option_a") val optionA: String,
    @SerializedName("option_b") val optionB: String,
    @SerializedName("option_c") val optionC: String,
    @SerializedName("option_d") val optionD: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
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
    @SerializedName("bank_id") val bankId: String,
    @SerializedName("imported_count") val importedCount: Int
)
