package com.example.kahaa.domain.model

data class AdminUser(
    val id: String,
    val email: String,
    val name: String
)

data class AdminSession(
    val token: String,
    val admin: AdminUser
)

data class BlueprintQuestionInput(
    val category: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: AnswerKey
)

data class ParsedQuestionBlueprint(
    val bankName: String?,
    val description: String?,
    val questions: List<BlueprintQuestionInput>
)

data class JsonImportResult(
    val bankId: String,
    val importedCount: Int
)
