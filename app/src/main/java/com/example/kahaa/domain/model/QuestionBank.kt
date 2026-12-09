package com.example.kahaa.domain.model

data class QuestionBank(
    val id: String,
    val bankName: String,
    val description: String,
    val questionCount: Int,
    val createdAt: String,
    val updatedAt: String
)
