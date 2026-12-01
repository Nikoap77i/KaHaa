package com.example.kahaa.model

import androidx.compose.ui.graphics.Color
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleLight
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizYellow

enum class AppScreen {
    LOGIN,
    HOME,
    NORMAL_QUIZ_SETUP,
    NORMAL_QUIZ_PLAY,
    NORMAL_QUIZ_RESULT,
    EVENTS,
    EVENT_DETAIL,
    EVENT_QUIZ_PLAY,
    EVENT_RESULT,
    PROFILE,
    ADMIN_LOGIN,
    ADMIN_PANEL
}

enum class AdminSection(val label: String) {
    DASHBOARD("Dashboard"),
    CATEGORIES("Kategori"),
    QUESTION_BANKS("Bank Soal"),
    QUESTIONS("Pertanyaan"),
    EVENTS("Event"),
    EVENT_RESULTS("Hasil Event")
}

enum class EventStatus(val label: String) {
    ACTIVE("Aktif"),
    UPCOMING("Segera"),
    FINISHED("Selesai")
}

data class QuizQuestion(
    val id: String,
    val category: String = "Pengetahuan Umum",
    val shortTitle: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class QuizEvent(
    val id: String,
    val title: String,
    val shortTime: String,
    val scheduleText: String,
    val durationText: String,
    val durationMinutes: Int,
    val questionCount: Int,
    val participantCount: Int,
    val description: String,
    val status: EventStatus,
    val iconBgColor: Color,
    val bankName: String
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val score: Int,
    val correctSummary: String,
    val timeText: String,
    val avatarColor: Color
)

data class CategoryItem(
    val id: String,
    val name: String,
    val questionCount: Int,
    val active: Boolean,
    val dotColor: Color
)

data class QuestionBankItem(
    val id: String,
    val name: String,
    val type: String, // "Normal" or "Event"
    val category: String,
    val questionCount: Int
)

data class AnswerReviewItem(
    val title: String,
    val isCorrect: Boolean
)

data class ProfileHistoryItem(
    val title: String,
    val categoryOrType: String,
    val scoreLabel: String,
    val dateLabel: String
)

data class CategoryAccuracyItem(
    val name: String,
    val percent: Int,
    val barColor: Color
)

object PlaceholderData {

    val setupCategories = listOf("Campuran (Semua)") + IndonesianQuizBank.categories

    val normalQuizQuestions: List<QuizQuestion>
        get() = IndonesianQuizBank.pickRandomTenMixed()

    val normalResultSampleReviews = listOf(
        AnswerReviewItem("Semboyan negara Indonesia", true),
        AnswerReviewItem("Asal Tari Saman", false),
        AnswerReviewItem("Rendang Minangkabau", true)
    )

    val events = listOf(
        QuizEvent(
            id = "ev1",
            title = "Kuis Kemerdekaan RI",
            shortTime = "Hari ini, berakhir 20.00",
            scheduleText = "Hari ini, 19.00",
            durationText = "30 menit",
            durationMinutes = 30,
            questionCount = 20,
            participantCount = 128,
            description = "Jawab 20 soal seputar sejarah kemerdekaan dan bersaing di papan peringkat.",
            status = EventStatus.ACTIVE,
            iconBgColor = QuizSkyBlue,
            bankName = "Soal Kemerdekaan"
        ),
        QuizEvent(
            id = "ev2",
            title = "Tech Trivia Cup",
            shortTime = "Sab, 14 Des, 19.00",
            scheduleText = "14 Des, 19.00",
            durationText = "45 menit",
            durationMinutes = 45,
            questionCount = 30,
            participantCount = 86,
            description = "Uji wawasan seputar teknologi, pemrograman, dan inovasi digital terbaru.",
            status = EventStatus.UPCOMING,
            iconBgColor = QuizCoral,
            bankName = "Tech Trivia"
        ),
        QuizEvent(
            id = "ev3",
            title = "Sains Weekend",
            shortTime = "Selesai 30 Nov",
            scheduleText = "30 Nov, 10.00",
            durationText = "30 menit",
            durationMinutes = 30,
            questionCount = 20,
            participantCount = 154,
            description = "Kuis akhir pekan membahas fisika, kimia, biologi, dan astronomi dasar.",
            status = EventStatus.FINISHED,
            iconBgColor = QuizPurpleLight,
            bankName = "Sains Dasar"
        )
    )

    val eventQuizQuestions = listOf(
        QuizQuestion(
            id = "eq1",
            shortTitle = "Pembaca teks Proklamasi",
            question = "Siapa yang membacakan teks Proklamasi Kemerdekaan?",
            options = listOf("Soekarno", "Mohammad Hatta", "Sutan Sjahrir", "Ki Hajar Dewantara"),
            correctIndex = 0
        ),
        QuizQuestion(
            id = "eq2",
            shortTitle = "Tanggal Proklamasi",
            question = "Kapan Proklamasi Kemerdekaan Indonesia dibacakan?",
            options = listOf("17 Agustus 1945", "18 Agustus 1945", "10 November 1945", "1 Juni 1945"),
            correctIndex = 0
        ),
        QuizQuestion(
            id = "eq3",
            shortTitle = "Pengetik naskah Proklamasi",
            question = "Siapa tokoh yang mengetik naskah Proklamasi Kemerdekaan?",
            options = listOf("Ahmad Soebardjo", "Sayuti Melik", "Latief Hendraningrat", "Sukarni"),
            correctIndex = 1
        ),
        QuizQuestion(
            id = "eq4",
            shortTitle = "Lagu kebangsaan Indonesia",
            question = "Siapa pencipta lagu kebangsaan Indonesia Raya?",
            options = listOf("Ismail Marzuki", "C. Simanjuntak", "W.R. Supratman", "Kusbini"),
            correctIndex = 2
        ),
        QuizQuestion(
            id = "eq5",
            shortTitle = "Tempat pembacaan Proklamasi",
            question = "Di jalan mana teks Proklamasi Kemerdekaan dibacakan?",
            options = listOf("Jl. Pegangsaan Timur 56", "Jl. Imam Bonjol 1", "Jl. Merdeka Utara", "Jl. Diponegoro 10"),
            correctIndex = 0
        )
    )

    val leaderboard = listOf(
        LeaderboardEntry(1, "Dimas", 980, "20/20", "21:04", QuizSkyBlue),
        LeaderboardEntry(2, "Sari", 965, "19/20", "22:40", QuizMint),
        LeaderboardEntry(3, "Budi", 950, "19/20", "24:12", QuizPurpleLight),
        LeaderboardEntry(4, "Rina", 940, "17/20", "23:30", QuizCoral),
        LeaderboardEntry(5, "Agus", 905, "16/20", "25:40", QuizSkyBlue)
    )

    val recentScores = listOf(4, 6, 5, 7, 6, 7, 8, 7, 9, 8)

    val categoryAccuracy = listOf(
        CategoryAccuracyItem("Umum", 82, QuizPurple),
        CategoryAccuracyItem("Sains", 74, QuizMint),
        CategoryAccuracyItem("Sejarah", 65, QuizCoral)
    )

    val profileHistory = listOf(
        ProfileHistoryItem("Normal Quiz - Sains", "Sedang • 10 soal", "8/10 benar", "Hari ini"),
        ProfileHistoryItem("Kuis Kemerdekaan RI", "Event Aktif", "Skor 940 (#4)", "Kemarin"),
        ProfileHistoryItem("Normal Quiz - Umum", "Mudah • 10 soal", "9/10 benar", "2 hari lalu"),
        ProfileHistoryItem("Sains Weekend", "Event Selesai", "Skor 860 (#8)", "30 Nov")
    )

    val adminWeeklyPlays = listOf(
        "Sen" to 120,
        "Sel" to 186,
        "Rab" to 150,
        "Kam" to 245,
        "Jum" to 210,
        "Sab" to 290,
        "Min" to 175
    )

    val initialAdminCategories = listOf(
        CategoryItem("c1", "Pengetahuan Umum", 20, true, QuizPurple),
        CategoryItem("c2", "Budaya", 20, true, QuizMint),
        CategoryItem("c3", "Makanan", 20, true, QuizCoral),
        CategoryItem("c4", "Sejarah", 20, true, QuizSkyBlue),
        CategoryItem("c5", "Geografi & Pariwisata", 20, true, QuizYellow)
    )

    val initialQuestionBanks = listOf(
        QuestionBankItem("b1", "Bank Soal Indonesia", "Normal", "5 Kategori", 100),
        QuestionBankItem("b2", "Soal Kemerdekaan", "Event", "Sejarah", 50),
        QuestionBankItem("b3", "Tech Trivia", "Event", "Teknologi", 60)
    )

    val initialAdminQuestions = IndonesianQuizBank.allQuestions.take(8)
}
