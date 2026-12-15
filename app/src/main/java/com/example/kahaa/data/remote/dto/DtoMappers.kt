package com.example.kahaa.data.remote.dto

import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.domain.model.AdminSession
import com.example.kahaa.domain.model.AdminUser
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.BlueprintQuestionInput
import com.example.kahaa.domain.model.CategoryMasteryStat
import com.example.kahaa.domain.model.EventDetailInfo
import com.example.kahaa.domain.model.EventStatus
import com.example.kahaa.domain.model.EventSubmissionResult
import com.example.kahaa.domain.model.HomeSummary
import com.example.kahaa.domain.model.LeaderboardEntry
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.NormalQuizSubmission
import com.example.kahaa.domain.model.ProfileStats
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.domain.model.QuizEvent
import kotlin.math.roundToInt

fun AdminLoginResponseDto.toDomain(): AdminSession = AdminSession(
    token = token,
    admin = AdminUser(
        id = admin.id,
        email = admin.email,
        name = admin.name
    )
)

fun QuestionBankDto.toDomain(): QuestionBank = QuestionBank(
    id = id.orEmpty(),
    bankName = bankName.orEmpty(),
    description = description.orEmpty(),
    questionCount = questionCount ?: 0,
    createdAt = createdAt.orEmpty(),
    updatedAt = updatedAt.orEmpty()
)

fun QuestionDto.toDomain(): Question = Question(
    id = id.orEmpty(),
    bankId = bankId.orEmpty(),
    category = category.orEmpty(),
    question = question.orEmpty(),
    optionA = optionA.orEmpty(),
    optionB = optionB.orEmpty(),
    optionC = optionC.orEmpty(),
    optionD = optionD.orEmpty(),
    correctAnswer = AnswerKey.fromString(correctAnswer.orEmpty()) ?: AnswerKey.A,
    createdAt = createdAt.orEmpty(),
    updatedAt = updatedAt.orEmpty()
)

fun EventDto.toDomain(): QuizEvent {
    val safeStart = startDate.orEmpty()
    val safeEnd = endDate.orEmpty()
    val parsedStatus = when (status.orEmpty().trim().uppercase()) {
        "ACTIVE" -> EventStatus.ACTIVE
        "UPCOMING" -> EventStatus.UPCOMING
        "FINISHED" -> EventStatus.FINISHED
        else -> DateTimeHelper.computeEventStatus(safeStart, safeEnd)
    }
    return QuizEvent(
        id = id.orEmpty(),
        eventName = eventName.orEmpty(),
        description = description.orEmpty(),
        bankId = bankId.orEmpty(),
        bankName = bankName.orEmpty(),
        startDate = safeStart,
        endDate = safeEnd,
        status = parsedStatus,
        questionCount = questionCount ?: 0,
        participantCount = participantCount ?: 0,
        createdAt = createdAt.orEmpty(),
        updatedAt = updatedAt.orEmpty()
    )
}

fun LeaderboardEntryDto.toDomain(
    fallbackRank: Int = 0,
    fallbackEventId: String = ""
): LeaderboardEntry {
    val safeName = playerName.orEmpty()
    val safeRank = rank ?: 0
    return LeaderboardEntry(
        id = id.orEmpty(),
        eventId = eventId.orEmpty().ifBlank { fallbackEventId },
        playerName = safeName,
        normalizedPlayerName = normalizedPlayerName ?: safeName.trim().lowercase(),
        score = score ?: 0,
        correctAnswers = correctAnswers ?: 0,
        totalQuestions = totalQuestions ?: 0,
        completionTimeSeconds = completionTimeSeconds ?: 0,
        completedAt = completedAt.orEmpty(),
        rank = if (safeRank > 0) safeRank else fallbackRank
    )
}

fun EventDetailResponseDto.toDomain(): EventDetailInfo {
    val resolvedEvent = event?.toDomain() ?: EventDto(
        id = id,
        eventName = eventName,
        description = description,
        bankId = bankId,
        bankName = bankName,
        startDate = startDate,
        endDate = endDate,
        status = status,
        questionCount = questionCount,
        participantCount = participantCount,
        createdAt = createdAt,
        updatedAt = updatedAt
    ).toDomain()

    return EventDetailInfo(
        event = resolvedEvent,
        hasPlayerParticipated = hasParticipated == true,
        playerEntry = playerEntry?.toDomain(fallbackEventId = resolvedEvent.id)
    )
}

fun EventSubmitResponseDto.toDomain(
    fallbackEventId: String,
    fallbackPlayerName: String
): EventSubmissionResult {
    val safeBoard = leaderboard.orEmpty()
    val resolvedEvent = event?.toDomain() ?: QuizEvent(
        id = fallbackEventId,
        eventName = "",
        description = "",
        bankId = "",
        bankName = "",
        startDate = "",
        endDate = "",
        status = EventStatus.ACTIVE,
        questionCount = totalQuestions ?: 0,
        participantCount = safeBoard.size,
        createdAt = "",
        updatedAt = ""
    )

    val safeName = playerName.orEmpty().ifBlank { fallbackPlayerName }
    val resolvedPlayerEntry = playerEntry?.toDomain(fallbackEventId = fallbackEventId) ?: LeaderboardEntry(
        id = "",
        eventId = fallbackEventId,
        playerName = safeName,
        normalizedPlayerName = safeName.trim().lowercase(),
        score = score ?: 0,
        correctAnswers = correctAnswers ?: 0,
        totalQuestions = totalQuestions ?: 0,
        completionTimeSeconds = completionTimeSeconds ?: 0,
        completedAt = completedAt.orEmpty(),
        rank = rank ?: 0
    )

    return EventSubmissionResult(
        event = resolvedEvent,
        playerEntry = resolvedPlayerEntry,
        leaderboard = safeBoard.mapIndexed { idx, dto ->
            dto.toDomain(fallbackRank = idx + 1, fallbackEventId = fallbackEventId)
        }
    )
}

fun NormalQuizAttemptDto.toDomain(fallbackPlayerName: String = ""): NormalQuizAttempt {
    val resolvedName = playerName.orEmpty().ifBlank { fallbackPlayerName }
    return NormalQuizAttempt(
        id = id.orEmpty(),
        playerName = resolvedName,
        normalizedPlayerName = normalizedPlayerName ?: resolvedName.trim().lowercase(),
        category = category.orEmpty().ifBlank { "Campuran (Semua)" },
        score = score ?: 0,
        totalQuestions = totalQuestions ?: 0,
        correctAnswers = correctAnswers ?: 0,
        playedAt = playedAt.orEmpty()
    )
}

fun NormalQuizSubmission.toDto(): SubmitNormalQuizAttemptRequestDto = SubmitNormalQuizAttemptRequestDto(
    playerName = playerName,
    category = category,
    score = score,
    totalQuestions = totalQuestions,
    correctAnswers = correctAnswers,
    categoryStats = categoryBreakdowns.map {
        CategoryBreakdownDto(
            category = it.category,
            totalQuestions = it.totalQuestions,
            correctAnswers = it.correctAnswers
        )
    }
)

fun HomeSummaryDto.toDomain(fallbackPlayerName: String = ""): HomeSummary = HomeSummary(
    playerName = playerName.orEmpty().ifBlank { fallbackPlayerName },
    totalQuizzesPlayed = totalQuizzesPlayed ?: 0,
    activeEvents = activeEvents.orEmpty().map { it.toDomain() }
)

fun CategoryMasteryStatDto.toDomain(): CategoryMasteryStat = CategoryMasteryStat(
    category = category.orEmpty(),
    totalQuestionsAnswered = totalQuestionsAnswered ?: 0,
    totalCorrect = totalCorrect ?: 0,
    totalQuizAppearances = totalQuizAppearances ?: 0,
    perfectQuizCount = perfectQuizCount ?: 0,
    masteryPercent = masteryPercent ?: 0
)

fun ProfileStatsDto.toDomain(fallbackPlayerName: String = ""): ProfileStats {
    val attempts = recentAttempts.orEmpty().map { it.toDomain(fallbackPlayerName) }
    val resolvedTotalAttempts = maxOf(totalAttempts ?: 0, attempts.size)
    val sumQuestions = attempts.sumOf { it.totalQuestions }
    val sumCorrect = attempts.sumOf { it.correctAnswers }

    val computedAccuracy = averageAccuracyPercent ?: if (sumQuestions > 0) {
        ((sumCorrect.toDouble() / sumQuestions.toDouble()) * 100.0).roundToInt()
    } else 0

    val computedHighestScore = highestScore ?: (attempts.maxOfOrNull { it.score } ?: 0)
    val computedHighestCorrect = highestCorrectCount ?: (attempts.maxOfOrNull { it.correctAnswers } ?: 0)
    val computedAvgCorrect = averageCorrectCount ?: if (attempts.isNotEmpty()) {
        sumCorrect.toDouble() / attempts.size.toDouble()
    } else 0.0

    return ProfileStats(
        playerName = playerName.orEmpty().ifBlank { fallbackPlayerName },
        totalAttempts = resolvedTotalAttempts,
        averageAccuracyPercent = computedAccuracy,
        highestScore = computedHighestScore,
        highestCorrectCount = computedHighestCorrect,
        averageCorrectCount = computedAvgCorrect,
        recentAttempts = attempts,
        categoryMasteries = categoryMasteries.orEmpty().map { it.toDomain() }
    )
}

fun BlueprintQuestionInput.toDto(): ImportJsonQuestionDto = ImportJsonQuestionDto(
    category = category,
    question = question,
    optionA = optionA,
    optionB = optionB,
    optionC = optionC,
    optionD = optionD,
    correctAnswer = correctAnswer.name
)
