package com.example.kahaa.data.source

import com.example.kahaa.BuildConfig
import com.example.kahaa.core.result.AppResult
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
import com.example.kahaa.domain.model.JsonImportResult
import com.example.kahaa.domain.model.LeaderboardEntry
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.NormalQuizCategoryStat
import com.example.kahaa.domain.model.NormalQuizSubmission
import com.example.kahaa.domain.model.ProfileStats
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.domain.model.QuizEvent
import com.example.kahaa.model.IndonesianQuizBank
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Implementasi DataSource sementara di memori yang mensimulasikan 7 tabel database relasional,
 * constraint unik, transaksi import JSON, validasi waktu event, dan penyimpanan percobaan terpisah.
 * Digunakan selama backend API belum di-hosting.
 */
class FakeRemoteDataSource(
    private val devAdminEmail: String = BuildConfig.KAHAA_DEV_ADMIN_EMAIL,
    private val devAdminPassword: String = BuildConfig.KAHAA_DEV_ADMIN_PASSWORD,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) : KaHaaDataSource {

    private data class BankRow(
        val id: String,
        val bankName: String,
        val description: String,
        val createdAt: String,
        val updatedAt: String
    )

    private data class EventRow(
        val id: String,
        val eventName: String,
        val description: String,
        val bankId: String,
        val startDate: String,
        val endDate: String,
        val createdAt: String,
        val updatedAt: String
    )

    private val mutex = Mutex()

    private val questionBanks = mutableListOf<BankRow>()
    private val questions = mutableListOf<Question>()
    private val events = mutableListOf<EventRow>()
    private val leaderboard = mutableListOf<LeaderboardEntry>()
    private val normalQuizAttempts = mutableListOf<NormalQuizAttempt>()
    private val normalQuizCategoryStats = mutableListOf<NormalQuizCategoryStat>()

    init {
        seedInitialData()
    }

    private fun seedInitialData() {
        val now = clockMillis()
        val nowIso = DateTimeHelper.fromEpochMillisIso(now)

        // 1. Seed Question Banks
        val bankIndoId = "bank-indonesia-01"
        val bankKemerdekaanId = "bank-kemerdekaan-01"
        val bankTechId = "bank-tech-01"

        questionBanks.addAll(
            listOf(
                BankRow(
                    id = bankIndoId,
                    bankName = "Bank Soal Indonesia",
                    description = "Bank soal utama Normal Quiz berisi 5 kategori (100 soal).",
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                BankRow(
                    id = bankKemerdekaanId,
                    bankName = "Soal Kemerdekaan",
                    description = "Kumpulan soal khusus event bertema sejarah kemerdekaan RI.",
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                BankRow(
                    id = bankTechId,
                    bankName = "Tech Trivia",
                    description = "Soal seputar teknologi, pemrograman, dan sains digital.",
                    createdAt = nowIso,
                    updatedAt = nowIso
                )
            )
        )

        // 2. Seed 100 Questions into Bank Soal Indonesia
        IndonesianQuizBank.allQuestions.forEach { q ->
            questions.add(
                Question(
                    id = q.id,
                    bankId = bankIndoId,
                    category = q.category,
                    question = q.question,
                    optionA = q.options.getOrElse(0) { "" },
                    optionB = q.options.getOrElse(1) { "" },
                    optionC = q.options.getOrElse(2) { "" },
                    optionD = q.options.getOrElse(3) { "" },
                    correctAnswer = AnswerKey.fromIndex(q.correctIndex) ?: AnswerKey.A,
                    createdAt = nowIso,
                    updatedAt = nowIso
                )
            )
        }

        // Seed Event Questions for Kemerdekaan & Tech Trivia
        questions.addAll(
            listOf(
                Question(
                    id = "eq-km-01",
                    bankId = bankKemerdekaanId,
                    category = "Sejarah",
                    question = "Siapa yang membacakan teks Proklamasi Kemerdekaan Indonesia?",
                    optionA = "Ir. Soekarno",
                    optionB = "Mohammad Hatta",
                    optionC = "Sutan Sjahrir",
                    optionD = "Ki Hajar Dewantara",
                    correctAnswer = AnswerKey.A,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-km-02",
                    bankId = bankKemerdekaanId,
                    category = "Sejarah",
                    question = "Kapan Proklamasi Kemerdekaan Indonesia dibacakan?",
                    optionA = "17 Agustus 1945",
                    optionB = "18 Agustus 1945",
                    optionC = "10 November 1945",
                    optionD = "1 Juni 1945",
                    correctAnswer = AnswerKey.A,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-km-03",
                    bankId = bankKemerdekaanId,
                    category = "Sejarah",
                    question = "Siapa tokoh yang mengetik naskah Proklamasi Kemerdekaan?",
                    optionA = "Ahmad Soebardjo",
                    optionB = "Sayuti Melik",
                    optionC = "Latief Hendraningrat",
                    optionD = "Sukarni",
                    correctAnswer = AnswerKey.B,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-km-04",
                    bankId = bankKemerdekaanId,
                    category = "Sejarah",
                    question = "Siapa pencipta lagu kebangsaan Indonesia Raya?",
                    optionA = "Ismail Marzuki",
                    optionB = "C. Simanjuntak",
                    optionC = "W.R. Supratman",
                    optionD = "Kusbini",
                    correctAnswer = AnswerKey.C,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-km-05",
                    bankId = bankKemerdekaanId,
                    category = "Sejarah",
                    question = "Di jalan mana teks Proklamasi Kemerdekaan dibacakan?",
                    optionA = "Jl. Pegangsaan Timur No. 56",
                    optionB = "Jl. Imam Bonjol No. 1",
                    optionC = "Jl. Merdeka Utara",
                    optionD = "Jl. Diponegoro No. 10",
                    correctAnswer = AnswerKey.A,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-tc-01",
                    bankId = bankTechId,
                    category = "Teknologi",
                    question = "Bahasa pemrograman resmi yang direkomendasikan Google untuk pengembangan Android modern adalah?",
                    optionA = "Ruby",
                    optionB = "Kotlin",
                    optionC = "PHP",
                    optionD = "Perl",
                    correctAnswer = AnswerKey.B,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-tc-02",
                    bankId = bankTechId,
                    category = "Teknologi",
                    question = "Toolkit UI deklaratif modern untuk membangun antarmuka Android adalah?",
                    optionA = "Jetpack Compose",
                    optionB = "Swing",
                    optionC = "JavaFX",
                    optionD = "WinForms",
                    correctAnswer = AnswerKey.A,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-tc-03",
                    bankId = bankTechId,
                    category = "Teknologi",
                    question = "Protokol standar komunikasi REST API berbasis web umumnya berjalan di atas?",
                    optionA = "FTP",
                    optionB = "SMTP",
                    optionC = "HTTP/HTTPS",
                    optionD = "SSH",
                    correctAnswer = AnswerKey.C,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-tc-04",
                    bankId = bankTechId,
                    category = "Teknologi",
                    question = "Dalam arsitektur MVVM, komponen yang menyimpan dan mengelola UI state agar tahan perubahan konfigurasi adalah?",
                    optionA = "Activity",
                    optionB = "ViewModel",
                    optionC = "Adapter",
                    optionD = "BroadcastReceiver",
                    correctAnswer = AnswerKey.B,
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                Question(
                    id = "eq-tc-05",
                    bankId = bankTechId,
                    category = "Teknologi",
                    question = "Struktur data JSON menggunakan format pasangan apa untuk objeknya?",
                    optionA = "Tag dan Atribut",
                    optionB = "Key dan Value",
                    optionC = "Baris dan Kolom",
                    optionD = "Node dan Edge",
                    correctAnswer = AnswerKey.B,
                    createdAt = nowIso,
                    updatedAt = nowIso
                )
            )
        )

        // 3. Seed Events relative to current time (1 Active, 1 Upcoming, 1 Finished)
        val hourMs = 3_600_000L
        val dayMs = 24 * hourMs

        events.addAll(
            listOf(
                EventRow(
                    id = "ev-active-01",
                    eventName = "Kuis Kemerdekaan RI",
                    description = "Uji wawasan sejarah kemerdekaan Indonesia dan raih peringkat teratas.",
                    bankId = bankKemerdekaanId,
                    startDate = DateTimeHelper.fromEpochMillisIso(now - 2 * hourMs),
                    endDate = DateTimeHelper.fromEpochMillisIso(now + 6 * hourMs),
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                EventRow(
                    id = "ev-upcoming-01",
                    eventName = "Tech Trivia Cup",
                    description = "Tantangan seputar teknologi, pemrograman Kotlin, dan arsitektur aplikasi.",
                    bankId = bankTechId,
                    startDate = DateTimeHelper.fromEpochMillisIso(now + 2 * dayMs),
                    endDate = DateTimeHelper.fromEpochMillisIso(now + 3 * dayMs),
                    createdAt = nowIso,
                    updatedAt = nowIso
                ),
                EventRow(
                    id = "ev-finished-01",
                    eventName = "Jelajah Nusantara",
                    description = "Event spesial wawasan budaya, kuliner, dan geografi Indonesia.",
                    bankId = bankIndoId,
                    startDate = DateTimeHelper.fromEpochMillisIso(now - 4 * dayMs),
                    endDate = DateTimeHelper.fromEpochMillisIso(now - 2 * dayMs),
                    createdAt = nowIso,
                    updatedAt = nowIso
                )
            )
        )

        // 4. Seed Initial Leaderboard entries (demonstrating tie-breaker on completionTimeSeconds)
        leaderboard.addAll(
            listOf(
                LeaderboardEntry(
                    id = "lb-1",
                    eventId = "ev-active-01",
                    playerName = "Dimas",
                    normalizedPlayerName = "dimas",
                    score = 100,
                    correctAnswers = 5,
                    totalQuestions = 5,
                    completionTimeSeconds = 42,
                    completedAt = nowIso
                ),
                LeaderboardEntry(
                    id = "lb-2",
                    eventId = "ev-active-01",
                    playerName = "Sari",
                    normalizedPlayerName = "sari",
                    score = 80,
                    correctAnswers = 4,
                    totalQuestions = 5,
                    completionTimeSeconds = 38,
                    completedAt = nowIso
                ),
                LeaderboardEntry(
                    id = "lb-3",
                    eventId = "ev-active-01",
                    playerName = "Budi",
                    normalizedPlayerName = "budi",
                    score = 80,
                    correctAnswers = 4,
                    totalQuestions = 5,
                    completionTimeSeconds = 51,
                    completedAt = nowIso
                ),
                LeaderboardEntry(
                    id = "lb-4",
                    eventId = "ev-finished-01",
                    playerName = "Nadia",
                    normalizedPlayerName = "nadia",
                    score = 95,
                    correctAnswers = 19,
                    totalQuestions = 20,
                    completionTimeSeconds = 115,
                    completedAt = DateTimeHelper.fromEpochMillisIso(now - 3 * dayMs)
                ),
                LeaderboardEntry(
                    id = "lb-5",
                    eventId = "ev-finished-01",
                    playerName = "Bagus",
                    normalizedPlayerName = "bagus",
                    score = 90,
                    correctAnswers = 18,
                    totalQuestions = 20,
                    completionTimeSeconds = 108,
                    completedAt = DateTimeHelper.fromEpochMillisIso(now - 3 * dayMs)
                )
            )
        )
    }

    override suspend fun loginAdmin(email: String, password: String): AppResult<AdminSession> = mutex.withLock {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isBlank()) {
            return@withLock AppResult.Error("Email dan password wajib diisi.")
        }
        if (devAdminEmail.isBlank() || devAdminPassword.isBlank()) {
            return@withLock AppResult.Error(
                "Akun admin lokal belum dikonfigurasi di local.properties atau sambungkan ke backend API."
            )
        }
        if (!cleanEmail.equals(devAdminEmail.trim(), ignoreCase = true) || password != devAdminPassword) {
            return@withLock AppResult.Error("Email atau password admin tidak sesuai.")
        }
        AppResult.Success(
            AdminSession(
                token = "dev-session-${UUID.randomUUID()}",
                admin = AdminUser(
                    id = "admin-dev-1",
                    email = devAdminEmail.trim(),
                    name = "Administrator"
                )
            )
        )
    }

    override suspend fun getHomeSummary(playerName: String): AppResult<HomeSummary> = mutex.withLock {
        val normalized = normalizeName(playerName)
        val totalPlayed = normalQuizAttempts.count { it.normalizedPlayerName == normalized }
        val activeEvents = events
            .map { it.toDomainLocked() }
            .filter { it.status == EventStatus.ACTIVE }
            .sortedBy { it.endDate }

        AppResult.Success(
            HomeSummary(
                playerName = playerName.trim(),
                totalQuizzesPlayed = totalPlayed,
                activeEvents = activeEvents
            )
        )
    }

    override suspend fun getNormalQuizQuestions(limit: Int): AppResult<List<Question>> = mutex.withLock {
        val mainBankQuestions = questions.filter { it.bankId == "bank-indonesia-01" }
            .ifEmpty { questions.toList() }

        if (mainBankQuestions.isEmpty()) {
            return@withLock AppResult.Error("Belum ada soal tersedia untuk Normal Quiz.")
        }

        val grouped = mainBankQuestions.groupBy { it.category }
        val picked = mutableListOf<Question>()

        // Ambil 2 soal acak per kategori agar seimbang (5 kategori × 2 = 10 soal)
        if (grouped.size >= 5) {
            val perCategory = maxOf(1, limit / grouped.size)
            grouped.values.forEach { catQuestions ->
                picked.addAll(catQuestions.shuffled().take(perCategory))
            }
        }

        if (picked.size < limit) {
            val remainingPool = mainBankQuestions.filterNot { existing -> picked.any { it.id == existing.id } }
            picked.addAll(remainingPool.shuffled().take(limit - picked.size))
        }

        val finalQuestions = picked.shuffled().take(limit)
        AppResult.Success(finalQuestions)
    }

    override suspend fun submitNormalQuizAttempt(submission: NormalQuizSubmission): AppResult<NormalQuizAttempt> =
        mutex.withLock {
            val cleanName = submission.playerName.trim()
            if (cleanName.isEmpty()) {
                return@withLock AppResult.Error("Username pemain tidak valid.")
            }
            if (submission.totalQuestions <= 0) {
                return@withLock AppResult.Error("Jumlah soal percobaan tidak valid.")
            }
            val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
            val attemptId = "nqa-${UUID.randomUUID()}"
            val normalized = normalizeName(cleanName)

            val attempt = NormalQuizAttempt(
                id = attemptId,
                playerName = cleanName,
                normalizedPlayerName = normalized,
                category = submission.category,
                score = submission.score,
                totalQuestions = submission.totalQuestions,
                correctAnswers = submission.correctAnswers,
                playedAt = nowIso
            )
            // Selalu simpan sebagai record baru (tidak pernah menimpa attempt lama)
            normalQuizAttempts.add(attempt)

            submission.categoryBreakdowns.forEach { breakdown ->
                if (breakdown.totalQuestions > 0) {
                    normalQuizCategoryStats.add(
                        NormalQuizCategoryStat(
                            id = "nqcs-${UUID.randomUUID()}",
                            attemptId = attemptId,
                            normalizedPlayerName = normalized,
                            category = breakdown.category,
                            totalQuestions = breakdown.totalQuestions,
                            correctAnswers = breakdown.correctAnswers,
                            createdAt = nowIso
                        )
                    )
                }
            }

            AppResult.Success(attempt)
        }

    override suspend fun getEvents(): AppResult<List<QuizEvent>> = mutex.withLock {
        val list = events.map { it.toDomainLocked() }
            .sortedWith(compareBy<QuizEvent> { statusOrder(it.status) }.thenBy { it.startDate })
        AppResult.Success(list)
    }

    override suspend fun getEventDetail(eventId: String, playerName: String): AppResult<EventDetailInfo> =
        mutex.withLock {
            val row = events.firstOrNull { it.id == eventId }
                ?: return@withLock AppResult.Error("Event tidak ditemukan.")
            val normalized = normalizeName(playerName)
            val rankedBoard = getRankedLeaderboardLocked(eventId)
            val entry = rankedBoard.firstOrNull { it.normalizedPlayerName == normalized }
            AppResult.Success(
                EventDetailInfo(
                    event = row.toDomainLocked(),
                    hasPlayerParticipated = entry != null,
                    playerEntry = entry
                )
            )
        }

    override suspend fun startEventQuiz(eventId: String, playerName: String): AppResult<List<Question>> =
        mutex.withLock {
            val cleanName = playerName.trim()
            if (cleanName.isEmpty()) {
                return@withLock AppResult.Error("Nama pemain wajib diisi sebelum mengikuti event.")
            }
            val row = events.firstOrNull { it.id == eventId }
                ?: return@withLock AppResult.Error("Event tidak ditemukan.")
            val domainEvent = row.toDomainLocked()

            when (domainEvent.status) {
                EventStatus.UPCOMING -> {
                    return@withLock AppResult.Error(
                        "Event belum dimulai. Dimulai pada ${DateTimeHelper.formatReadableDateTime(row.startDate)}."
                    )
                }
                EventStatus.FINISHED -> {
                    return@withLock AppResult.Error("Event sudah berakhir dan tidak dapat dikerjakan lagi.")
                }
                EventStatus.ACTIVE -> Unit
            }

            val normalized = normalizeName(cleanName)
            val alreadyJoined = leaderboard.any {
                it.eventId == eventId && it.normalizedPlayerName == normalized
            }
            if (alreadyJoined) {
                return@withLock AppResult.Error("Nama peserta \"$cleanName\" sudah mengikuti event ini.")
            }

            val bankQuestions = questions.filter { it.bankId == row.bankId }
            if (bankQuestions.isEmpty()) {
                return@withLock AppResult.Error("Bank soal pada event ini belum memiliki pertanyaan.")
            }

            // Semua peserta dalam satu event menerima kumpulan dan urutan soal yang konsisten
            val deterministicQuestions = bankQuestions
                .sortedBy { it.id }
                .shuffled(Random(eventId.hashCode().toLong()))

            AppResult.Success(deterministicQuestions)
        }

    override suspend fun submitEventQuiz(
        eventId: String,
        playerName: String,
        answers: Map<String, AnswerKey>,
        completionTimeSeconds: Int
    ): AppResult<EventSubmissionResult> = mutex.withLock {
        val cleanName = playerName.trim()
        if (cleanName.isEmpty()) {
            return@withLock AppResult.Error("Nama pemain wajib diisi.")
        }
        val row = events.firstOrNull { it.id == eventId }
            ?: return@withLock AppResult.Error("Event tidak ditemukan.")
        val domainEvent = row.toDomainLocked()

        when (domainEvent.status) {
            EventStatus.UPCOMING -> return@withLock AppResult.Error("Event belum dimulai.")
            EventStatus.FINISHED -> return@withLock AppResult.Error("Event sudah berakhir. Jawaban tidak dapat dikirim.")
            EventStatus.ACTIVE -> Unit
        }

        val normalized = normalizeName(cleanName)
        if (leaderboard.any { it.eventId == eventId && it.normalizedPlayerName == normalized }) {
            return@withLock AppResult.Error("Peserta \"$cleanName\" sudah terdaftar pada leaderboard event ini.")
        }

        val eventQuestions = questions.filter { it.bankId == row.bankId }
        if (eventQuestions.isEmpty()) {
            return@withLock AppResult.Error("Soal event tidak ditemukan.")
        }

        val correctCount = eventQuestions.count { q -> answers[q.id] == q.correctAnswer }
        val total = eventQuestions.size
        val score = ((correctCount.toDouble() / total.toDouble()) * 100.0).roundToInt()
        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())

        val newEntry = LeaderboardEntry(
            id = "lb-${UUID.randomUUID()}",
            eventId = eventId,
            playerName = cleanName,
            normalizedPlayerName = normalized,
            score = score,
            correctAnswers = correctCount,
            totalQuestions = total,
            completionTimeSeconds = completionTimeSeconds.coerceAtLeast(1),
            completedAt = nowIso
        )
        leaderboard.add(newEntry)

        val rankedBoard = getRankedLeaderboardLocked(eventId)
        val savedWithRank = rankedBoard.first { it.id == newEntry.id }

        AppResult.Success(
            EventSubmissionResult(
                event = row.toDomainLocked(),
                playerEntry = savedWithRank,
                leaderboard = rankedBoard
            )
        )
    }

    override suspend fun getEventLeaderboard(eventId: String): AppResult<List<LeaderboardEntry>> =
        mutex.withLock {
            if (events.none { it.id == eventId }) {
                return@withLock AppResult.Error("Event tidak ditemukan.")
            }
            AppResult.Success(getRankedLeaderboardLocked(eventId))
        }

    override suspend fun getProfileStats(playerName: String): AppResult<ProfileStats> = mutex.withLock {
        val cleanName = playerName.trim()
        val normalized = normalizeName(cleanName)
        val playerAttempts = normalQuizAttempts
            .filter { it.normalizedPlayerName == normalized }
            .sortedBy { it.playedAt }

        if (playerAttempts.isEmpty()) {
            return@withLock AppResult.Success(
                ProfileStats(
                    playerName = cleanName,
                    totalAttempts = 0,
                    averageAccuracyPercent = 0,
                    highestScore = 0,
                    highestCorrectCount = 0,
                    averageCorrectCount = 0.0,
                    recentAttempts = emptyList(),
                    categoryMasteries = emptyList()
                )
            )
        }

        val totalQuestionsAll = playerAttempts.sumOf { it.totalQuestions }
        val totalCorrectAll = playerAttempts.sumOf { it.correctAnswers }
        val avgAccuracy = if (totalQuestionsAll > 0) {
            ((totalCorrectAll.toDouble() / totalQuestionsAll.toDouble()) * 100.0).roundToInt()
        } else 0

        val highestScore = playerAttempts.maxOf { it.score }
        val highestCorrect = playerAttempts.maxOf { it.correctAnswers }
        val avgCorrect = totalCorrectAll.toDouble() / playerAttempts.size.toDouble()

        val playerCatStats = normalQuizCategoryStats.filter { it.normalizedPlayerName == normalized }
        val categoryMasteries = playerCatStats
            .groupBy { it.category }
            .map { (category, rows) ->
                val sumQuestions = rows.sumOf { it.totalQuestions }
                val sumCorrect = rows.sumOf { it.correctAnswers }
                val perfectCount = rows.count { it.totalQuestions > 0 && it.correctAnswers == it.totalQuestions }
                val percent = if (sumQuestions > 0) {
                    ((sumCorrect.toDouble() / sumQuestions.toDouble()) * 100.0).roundToInt()
                } else 0
                CategoryMasteryStat(
                    category = category,
                    totalQuestionsAnswered = sumQuestions,
                    totalCorrect = sumCorrect,
                    totalQuizAppearances = rows.size,
                    perfectQuizCount = perfectCount,
                    masteryPercent = percent
                )
            }
            .sortedByDescending { it.masteryPercent }

        AppResult.Success(
            ProfileStats(
                playerName = cleanName,
                totalAttempts = playerAttempts.size,
                averageAccuracyPercent = avgAccuracy,
                highestScore = highestScore,
                highestCorrectCount = highestCorrect,
                averageCorrectCount = avgCorrect,
                recentAttempts = playerAttempts,
                categoryMasteries = categoryMasteries
            )
        )
    }

    override suspend fun getQuestionBanks(): AppResult<List<QuestionBank>> = mutex.withLock {
        AppResult.Success(questionBanks.map { it.toDomainLocked() })
    }

    override suspend fun createQuestionBank(bankName: String, description: String): AppResult<QuestionBank> =
        mutex.withLock {
            val cleanName = bankName.trim()
            if (cleanName.isEmpty()) {
                return@withLock AppResult.Error("Nama bank soal wajib diisi.")
            }
            if (questionBanks.any { it.bankName.equals(cleanName, ignoreCase = true) }) {
                return@withLock AppResult.Error("Bank soal dengan nama \"$cleanName\" sudah ada.")
            }
            val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
            val row = BankRow(
                id = "bank-${UUID.randomUUID()}",
                bankName = cleanName,
                description = description.trim(),
                createdAt = nowIso,
                updatedAt = nowIso
            )
            questionBanks.add(row)
            AppResult.Success(row.toDomainLocked())
        }

    override suspend fun updateQuestionBank(
        bankId: String,
        bankName: String,
        description: String
    ): AppResult<QuestionBank> = mutex.withLock {
        val cleanName = bankName.trim()
        if (cleanName.isEmpty()) {
            return@withLock AppResult.Error("Nama bank soal wajib diisi.")
        }
        val idx = questionBanks.indexOfFirst { it.id == bankId }
        if (idx < 0) return@withLock AppResult.Error("Bank soal tidak ditemukan.")
        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val updated = questionBanks[idx].copy(
            bankName = cleanName,
            description = description.trim(),
            updatedAt = nowIso
        )
        questionBanks[idx] = updated
        AppResult.Success(updated.toDomainLocked())
    }

    override suspend fun deleteQuestionBank(bankId: String): AppResult<Unit> = mutex.withLock {
        if (questionBanks.none { it.id == bankId }) {
            return@withLock AppResult.Error("Bank soal tidak ditemukan.")
        }
        if (events.any { it.bankId == bankId }) {
            return@withLock AppResult.Error(
                "Bank soal sedang digunakan oleh event. Hapus atau ganti bank soal pada event terkait terlebih dahulu."
            )
        }
        questionBanks.removeAll { it.id == bankId }
        questions.removeAll { it.bankId == bankId }
        AppResult.Success(Unit)
    }

    override suspend fun getQuestionsByBank(bankId: String): AppResult<List<Question>> = mutex.withLock {
        if (questionBanks.none { it.id == bankId }) {
            return@withLock AppResult.Error("Bank soal tidak ditemukan.")
        }
        AppResult.Success(questions.filter { it.bankId == bankId })
    }

    override suspend fun createQuestion(
        bankId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question> = mutex.withLock {
        if (questionBanks.none { it.id == bankId }) {
            return@withLock AppResult.Error("Bank soal tidak ditemukan.")
        }
        val error = validateQuestionFields(category, question, optionA, optionB, optionC, optionD)
        if (error != null) return@withLock AppResult.Error(error)

        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val created = Question(
            id = "q-${UUID.randomUUID()}",
            bankId = bankId,
            category = category.trim(),
            question = question.trim(),
            optionA = optionA.trim(),
            optionB = optionB.trim(),
            optionC = optionC.trim(),
            optionD = optionD.trim(),
            correctAnswer = correctAnswer,
            createdAt = nowIso,
            updatedAt = nowIso
        )
        questions.add(created)
        AppResult.Success(created)
    }

    override suspend fun updateQuestion(
        questionId: String,
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: AnswerKey
    ): AppResult<Question> = mutex.withLock {
        val idx = questions.indexOfFirst { it.id == questionId }
        if (idx < 0) return@withLock AppResult.Error("Pertanyaan tidak ditemukan.")
        val error = validateQuestionFields(category, question, optionA, optionB, optionC, optionD)
        if (error != null) return@withLock AppResult.Error(error)

        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val updated = questions[idx].copy(
            category = category.trim(),
            question = question.trim(),
            optionA = optionA.trim(),
            optionB = optionB.trim(),
            optionC = optionC.trim(),
            optionD = optionD.trim(),
            correctAnswer = correctAnswer,
            updatedAt = nowIso
        )
        questions[idx] = updated
        AppResult.Success(updated)
    }

    override suspend fun deleteQuestion(questionId: String): AppResult<Unit> = mutex.withLock {
        val target = questions.firstOrNull { it.id == questionId }
            ?: return@withLock AppResult.Error("Pertanyaan tidak ditemukan.")
        val countInBank = questions.count { it.bankId == target.bankId }
        val usedByActiveOrUpcoming = events.any {
            it.bankId == target.bankId && it.toDomainLocked().status != EventStatus.FINISHED
        }
        if (usedByActiveOrUpcoming && countInBank <= 1) {
            return@withLock AppResult.Error("Tidak dapat menghapus pertanyaan terakhir pada bank soal yang dipakai event.")
        }
        questions.removeAll { it.id == questionId }
        AppResult.Success(Unit)
    }

    override suspend fun importQuestionsTransactional(
        bankId: String,
        questions: List<BlueprintQuestionInput>
    ): AppResult<JsonImportResult> = mutex.withLock {
        if (questionBanks.none { it.id == bankId }) {
            return@withLock AppResult.Error("Bank soal tujuan tidak valid.")
        }
        if (questions.isEmpty()) {
            return@withLock AppResult.Error("Tidak ada pertanyaan untuk diimpor.")
        }

        // Validasi seluruh batch terlebih dahulu sebelum menyisipkan satu pun (simulasi transaksi)
        questions.forEachIndexed { idx, item ->
            val err = validateQuestionFields(
                item.category,
                item.question,
                item.optionA,
                item.optionB,
                item.optionC,
                item.optionD
            )
            if (err != null) {
                return@withLock AppResult.Error("Import dibatalkan pada soal #${idx + 1}: $err")
            }
        }

        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val toInsert = questions.map { item ->
            Question(
                id = "q-${UUID.randomUUID()}",
                bankId = bankId,
                category = item.category.trim(),
                question = item.question.trim(),
                optionA = item.optionA.trim(),
                optionB = item.optionB.trim(),
                optionC = item.optionC.trim(),
                optionD = item.optionD.trim(),
                correctAnswer = item.correctAnswer,
                createdAt = nowIso,
                updatedAt = nowIso
            )
        }
        this.questions.addAll(toInsert)
        AppResult.Success(JsonImportResult(bankId = bankId, importedCount = toInsert.size))
    }

    override suspend fun createEvent(
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> = mutex.withLock {
        val error = validateEventFieldsLocked(eventName, bankId, startDate, endDate)
        if (error != null) return@withLock AppResult.Error(error)

        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val row = EventRow(
            id = "ev-${UUID.randomUUID()}",
            eventName = eventName.trim(),
            description = description.trim(),
            bankId = bankId,
            startDate = startDate,
            endDate = endDate,
            createdAt = nowIso,
            updatedAt = nowIso
        )
        events.add(row)
        AppResult.Success(row.toDomainLocked())
    }

    override suspend fun updateEvent(
        eventId: String,
        eventName: String,
        description: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): AppResult<QuizEvent> = mutex.withLock {
        val idx = events.indexOfFirst { it.id == eventId }
        if (idx < 0) return@withLock AppResult.Error("Event tidak ditemukan.")
        val error = validateEventFieldsLocked(eventName, bankId, startDate, endDate)
        if (error != null) return@withLock AppResult.Error(error)

        val nowIso = DateTimeHelper.fromEpochMillisIso(clockMillis())
        val updated = events[idx].copy(
            eventName = eventName.trim(),
            description = description.trim(),
            bankId = bankId,
            startDate = startDate,
            endDate = endDate,
            updatedAt = nowIso
        )
        events[idx] = updated
        AppResult.Success(updated.toDomainLocked())
    }

    override suspend fun deleteEvent(eventId: String): AppResult<Unit> = mutex.withLock {
        if (events.none { it.id == eventId }) {
            return@withLock AppResult.Error("Event tidak ditemukan.")
        }
        events.removeAll { it.id == eventId }
        leaderboard.removeAll { it.eventId == eventId }
        AppResult.Success(Unit)
    }

    private fun validateQuestionFields(
        category: String,
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String
    ): String? {
        if (category.trim().isEmpty()) return "Kategori wajib diisi."
        if (question.trim().isEmpty()) return "Pertanyaan tidak boleh kosong."
        if (listOf(optionA, optionB, optionC, optionD).any { it.trim().isEmpty() }) {
            return "Keempat pilihan jawaban (A, B, C, D) wajib diisi."
        }
        return null
    }

    private fun validateEventFieldsLocked(
        eventName: String,
        bankId: String,
        startDate: String,
        endDate: String
    ): String? {
        if (eventName.trim().isEmpty()) return "Nama event wajib diisi."
        if (bankId.isBlank()) return "Bank soal wajib dipilih."
        if (questionBanks.none { it.id == bankId }) return "Bank soal yang dipilih tidak valid."
        if (questions.none { it.bankId == bankId }) {
            return "Bank soal yang dipilih belum memiliki pertanyaan."
        }
        val startMillis = DateTimeHelper.parseToMillis(startDate)
            ?: return "Format tanggal mulai tidak valid."
        val endMillis = DateTimeHelper.parseToMillis(endDate)
            ?: return "Format tanggal berakhir tidak valid."
        if (endMillis < startMillis) {
            return "Tanggal berakhir tidak boleh lebih awal dari tanggal mulai."
        }
        return null
    }

    private fun getRankedLeaderboardLocked(eventId: String): List<LeaderboardEntry> {
        return leaderboard
            .filter { it.eventId == eventId }
            .sortedWith(
                compareByDescending<LeaderboardEntry> { it.score }
                    .thenBy { it.completionTimeSeconds }
                    .thenBy { it.completedAt }
            )
            .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }

    private fun BankRow.toDomainLocked(): QuestionBank = QuestionBank(
        id = id,
        bankName = bankName,
        description = description,
        questionCount = questions.count { it.bankId == id },
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun EventRow.toDomainLocked(): QuizEvent {
        val bank = questionBanks.firstOrNull { it.id == bankId }
        val status = DateTimeHelper.computeEventStatus(startDate, endDate, clockMillis())
        return QuizEvent(
            id = id,
            eventName = eventName,
            description = description,
            bankId = bankId,
            bankName = bank?.bankName ?: "-",
            startDate = startDate,
            endDate = endDate,
            status = status,
            questionCount = questions.count { it.bankId == bankId },
            participantCount = leaderboard.count { it.eventId == id },
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun statusOrder(status: EventStatus): Int = when (status) {
        EventStatus.ACTIVE -> 0
        EventStatus.UPCOMING -> 1
        EventStatus.FINISHED -> 2
    }

    private fun normalizeName(raw: String): String = raw.trim().lowercase()
}
