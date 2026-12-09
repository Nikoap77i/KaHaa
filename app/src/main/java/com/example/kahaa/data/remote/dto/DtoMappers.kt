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

fun AdminLoginResponseDto.toDomain(): AdminSession = AdminSession(
    token = token,
    admin = AdminUser(
        id = admin.id,
        email = admin.email,
        name = admin.name
    )
)

fun QuestionBankDto.toDomain(): QuestionBank = QuestionBank(
    id = id,
    bankName = bankName,
    description = description,
    questionCount = questionCount,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    bankId = bankId,
    category = category,
    question = question,
    optionA = optionA,
    optionB = optionB,
    optionC = optionC,
    optionD = optionD,
    correctAnswer = AnswerKey.fromString(correctAnswer) ?: AnswerKey.A,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun EventDto.toDomain(): QuizEvent {
    val parsedStatus = when (status.trim().uppercase()) {
        "ACTIVE" -> EventStatus.ACTIVE
        "UPCOMING" -> EventStatus.UPCOMING
        "FINISHED" -> EventStatus.FINISHED
        else -> DateTimeHelper.computeEventStatus(startDate, endDate)
    }
    return QuizEvent(
        id = id,
        eventName = eventName,
        description = description,
        bankId = bankId,
        bankName = bankName,
        startDate = startDate,
        endDate = endDate,
        status = parsedStatus,
        questionCount = questionCount,
        participantCount = participantCount,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun LeaderboardEntryDto.toDomain(fallbackRank: Int = 0): LeaderboardEntry = LeaderboardEntry(
    id = id,
    eventId = eventId,
    playerName = playerName,
    normalizedPlayerName = normalizedPlayerName ?: playerName.trim().lowercase(),
    score = score,
    correctAnswers = correctAnswers,
    totalQuestions = totalQuestions,
    completionTimeSeconds = completionTimeSeconds,
    completedAt = completedAt,
    rank = if (rank > 0) rank else fallbackRank
)

fun EventDetailResponseDto.toDomain(): EventDetailInfo = EventDetailInfo(
    event = event.toDomain(),
    hasPlayerParticipated = hasParticipated,
    playerEntry = playerEntry?.toDomain()
)

fun EventSubmitResponseDto.toDomain(): EventSubmissionResult = EventSubmissionResult(
    event = event.toDomain(),
    playerEntry = playerEntry.toDomain(),
    leaderboard = leaderboard.mapIndexed { idx, dto -> dto.toDomain(fallbackRank = idx + 1) }
)

fun NormalQuizAttemptDto.toDomain(): NormalQuizAttempt = NormalQuizAttempt(
    id = id,
    playerName = playerName,
    normalizedPlayerName = normalizedPlayerName ?: playerName.trim().lowercase(),
    category = category,
    score = score,
    totalQuestions = totalQuestions,
    correctAnswers = correctAnswers,
    playedAt = playedAt
)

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

fun HomeSummaryDto.toDomain(): HomeSummary = HomeSummary(
    playerName = playerName,
    totalQuizzesPlayed = totalQuizzesPlayed,
    activeEvents = activeEvents.map { it.toDomain() }
)

fun CategoryMasteryStatDto.toDomain(): CategoryMasteryStat = CategoryMasteryStat(
    category = category,
    totalQuestionsAnswered = totalQuestionsAnswered,
    totalCorrect = totalCorrect,
    totalQuizAppearances = totalQuizAppearances,
    perfectQuizCount = perfectQuizCount,
    masteryPercent = masteryPercent
)

fun ProfileStatsDto.toDomain(): ProfileStats = ProfileStats(
    playerName = playerName,
    totalAttempts = totalAttempts,
    averageAccuracyPercent = averageAccuracyPercent,
    highestScore = highestScore,
    highestCorrectCount = highestCorrectCount,
    averageCorrectCount = averageCorrectCount,
    recentAttempts = recentAttempts.map { it.toDomain() },
    categoryMasteries = categoryMasteries.map { it.toDomain() }
)

fun BlueprintQuestionInput.toDto(): ImportJsonQuestionDto = ImportJsonQuestionDto(
    category = category,
    question = question,
    optionA = optionA,
    optionB = optionB,
    optionC = optionC,
    optionD = optionD,
    correctAnswer = correctAnswer.name
)
