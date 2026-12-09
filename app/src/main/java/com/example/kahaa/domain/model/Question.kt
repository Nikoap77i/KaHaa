package com.example.kahaa.domain.model

/**
 * Representasi kunci jawaban standar (A, B, C, atau D) sesuai skema tabel questions.
 */
enum class AnswerKey(val index: Int) {
    A(0),
    B(1),
    C(2),
    D(3);

    companion object {
        fun fromString(raw: String): AnswerKey? {
            return entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
        }

        fun fromIndex(index: Int): AnswerKey? {
            return entries.firstOrNull { it.index == index }
        }
    }
}

/**
 * Domain model untuk tabel `questions`.
 */
data class Question(
    val id: String,
    val bankId: String,
    val category: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: AnswerKey,
    val createdAt: String,
    val updatedAt: String
) {
    val options: List<String>
        get() = listOf(optionA, optionB, optionC, optionD)

    val correctIndex: Int
        get() = correctAnswer.index

    fun optionTextFor(key: AnswerKey): String = when (key) {
        AnswerKey.A -> optionA
        AnswerKey.B -> optionB
        AnswerKey.C -> optionC
        AnswerKey.D -> optionD
    }
}

/**
 * Satu opsi jawaban yang siap ditampilkan saat quiz (mendukung pengacakan opsi di Normal Quiz
 * sambil tetap melacak kunci asli A/B/C/D).
 */
data class PlayableOption(
    val originalKey: AnswerKey,
    val text: String
)

/**
 * Soal siap main di Normal Quiz / Event Quiz.
 */
data class PlayableQuestion(
    val id: String,
    val category: String,
    val question: String,
    val options: List<PlayableOption>,
    val correctOriginalKey: AnswerKey
) {
    val correctDisplayIndex: Int
        get() = options.indexOfFirst { it.originalKey == correctOriginalKey }.coerceAtLeast(0)
}

/**
 * Tinjauan jawaban lengkap hanya di memori sesi Normal Quiz (tidak disimpan ke database).
 */
data class NormalQuizAnswerReview(
    val questionNumber: Int,
    val category: String,
    val questionText: String,
    val options: List<String>,
    val selectedOptionIndex: Int,
    val correctOptionIndex: Int
) {
    val isCorrect: Boolean
        get() = selectedOptionIndex == correctOptionIndex
}
