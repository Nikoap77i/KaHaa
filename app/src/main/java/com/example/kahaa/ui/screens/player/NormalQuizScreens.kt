package com.example.kahaa.ui.screens.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.domain.model.NormalQuizAnswerReview
import com.example.kahaa.ui.components.BackChevronIcon
import com.example.kahaa.ui.components.CheckIcon
import com.example.kahaa.ui.components.CloseXIcon
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.components.NeoSquareIconButton
import com.example.kahaa.ui.components.NeoSuccessBanner
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMintSoftBg
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleLight
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.player.NormalQuizUiState

@Composable
fun NormalQuizSetupScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeoSquareIconButton(onClick = onBack) {
                    BackChevronIcon()
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Normal Quiz",
                    color = QuizDarkInk,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Mode campuran otomatis dari seluruh kategori pengetahuan Indonesia.",
                color = QuizMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(22.dp))

            NeoCard(
                backgroundColor = QuizPurple,
                cornerRadius = 22.dp,
                shadowOffsetY = 5.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StatusPill(text = "Mode Campuran (Semua)", backgroundColor = QuizYellow)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "10 Pertanyaan Acak",
                        color = QuizWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Setiap kuis otomatis mengambil 2 soal dari masing-masing 5 kategori: Pengetahuan Umum, Budaya, Makanan, Sejarah, dan Geografi & Pariwisata.",
                        color = QuizWhite.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            NeoCard(
                backgroundColor = QuizSkyBlue,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Aturan Pengerjaan",
                        color = QuizDarkInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Tidak ada batas waktu pengerjaan.\n• Jawaban wajib dipilih sebelum lanjut.\n• Tidak dapat kembali ke soal sebelumnya.",
                        color = QuizDarkInk,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                NeoErrorBanner(message = errorMessage, onRetry = onStartQuiz)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        NeoButton(
            text = if (isLoading) "Menyiapkan Soal..." else "Mulai Quiz",
            onClick = onStartQuiz,
            enabled = !isLoading,
            containerColor = QuizPurple,
            contentColor = QuizWhite,
            cornerRadius = 24.dp,
            height = 56.dp
        )
    }
}

@Composable
fun NormalQuizPlayScreen(
    uiState: NormalQuizUiState,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onRetrySubmit: () -> Unit,
    onClose: () -> Unit
) {
    val questions = uiState.questions
    val question = uiState.currentQuestion ?: return
    val optionLetters = listOf("A", "B", "C", "D")
    val optionDefaultColors = listOf(QuizCoral, QuizWhite, QuizYellow, QuizPurpleLight)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizSkyBlue)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top bar (tanpa countdown timer)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NeoSquareIconButton(onClick = onClose, size = 40.dp) {
                CloseXIcon()
            }
            Text(
                text = "Soal ${uiState.currentIndex + 1} dari ${questions.size}",
                color = QuizDarkInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            StatusPill(
                text = "Campuran",
                backgroundColor = QuizYellow
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Progress indicator pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(questions.size) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(if (idx <= uiState.currentIndex) QuizDarkInk else QuizWhite)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            NeoCard(
                backgroundColor = QuizWhite,
                cornerRadius = 22.dp,
                shadowOffsetY = 5.dp,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(QuizYellow)
                            .border(1.5.dp, QuizDarkInk, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = question.category,
                            color = QuizDarkInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = question.question,
                        color = QuizDarkInk,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            question.options.forEachIndexed { idx, option ->
                val isSelected = uiState.selectedOptionIndex == idx
                val cardColor = if (isSelected) QuizMint else QuizWhite
                val badgeColor = if (isSelected) QuizWhite else optionDefaultColors.getOrElse(idx) { QuizWhite }

                NeoCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    backgroundColor = cardColor,
                    cornerRadius = 18.dp,
                    shadowOffsetY = 4.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { if (!uiState.isSubmitting) onSelectOption(idx) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(badgeColor)
                                .border(2.dp, QuizDarkInk, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLetters.getOrElse(idx) { "?" },
                                color = QuizDarkInk,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = option.text,
                            color = QuizDarkInk,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (uiState.selectionWarning != null) {
                Spacer(modifier = Modifier.height(6.dp))
                NeoErrorBanner(message = uiState.selectionWarning)
            }

            if (uiState.submitError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                NeoErrorBanner(message = uiState.submitError, onRetry = onRetrySubmit)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val isLast = uiState.currentIndex == questions.lastIndex
        NeoButton(
            text = when {
                uiState.isSubmitting -> "Menyimpan Hasil..."
                isLast -> "Selesai"
                else -> "Lanjut"
            },
            onClick = onNext,
            enabled = !uiState.isSubmitting,
            containerColor = QuizDarkInk,
            contentColor = QuizWhite,
            borderColor = QuizDarkInk,
            shadowOffsetY = 0.dp,
            cornerRadius = 22.dp,
            height = 56.dp
        )
    }
}

@Composable
fun NormalQuizResultScreen(
    username: String,
    uiState: NormalQuizUiState,
    onRetrySubmit: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val totalCount = uiState.questions.size
    val correctCount = uiState.correctCount
    val ratio = if (totalCount > 0) correctCount.toFloat() / totalCount.toFloat() else 0f
    val score = uiState.savedAttempt?.score ?: if (totalCount > 0) (correctCount * 100) / totalCount else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizPurple)
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-30).dp)
                .clip(CircleShape)
                .background(QuizYellow)
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.TopStart)
                .offset(x = 28.dp, y = 100.dp)
                .clip(CircleShape)
                .background(QuizSkyBlue)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                // Circular Ring Score
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .clip(CircleShape)
                        .background(QuizWhite)
                        .border(3.dp, QuizDarkInk, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(126.dp)) {
                        drawArc(
                            color = QuizPurpleSoftBg,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = QuizMint,
                            startAngle = -90f,
                            sweepAngle = 360f * ratio,
                            useCenter = false,
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$correctCount/$totalCount",
                            color = QuizDarkInk,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Skor $score",
                            color = QuizMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (correctCount >= 7) "Bagus sekali, $username!" else "Terus berlatih, $username!",
                    color = QuizWhite,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Kamu menjawab $correctCount dari $totalCount soal dengan benar.",
                    color = QuizWhite.copy(alpha = 0.92f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                when {
                    uiState.submitError != null -> NeoErrorBanner(
                        message = uiState.submitError,
                        onRetry = onRetrySubmit
                    )
                    uiState.isSavedConfirmed -> NeoSuccessBanner(
                        message = "Hasil percobaan berhasil disimpan ke riwayat statistikmu."
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Tinjau jawaban",
                    color = QuizWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                uiState.reviews.forEach { item ->
                    DetailedAnswerReviewCard(review = item)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NeoButton(
                text = "Main lagi",
                onClick = onPlayAgain,
                containerColor = QuizYellow,
                contentColor = QuizDarkInk,
                cornerRadius = 22.dp,
                height = 54.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            NeoButton(
                text = "Ke Beranda",
                onClick = onBackHome,
                containerColor = QuizWhite,
                contentColor = QuizDarkInk,
                cornerRadius = 22.dp,
                height = 54.dp
            )
        }
    }
}

@Composable
private fun DetailedAnswerReviewCard(review: NormalQuizAnswerReview) {
    val letters = listOf("A", "B", "C", "D")
    NeoCard(
        backgroundColor = QuizWhite,
        cornerRadius = 20.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeoIconBox(
                        backgroundColor = if (review.isCorrect) QuizMint else QuizCoral,
                        size = 32.dp,
                        cornerRadius = 9.dp
                    ) {
                        if (review.isCorrect) {
                            CheckIcon(color = QuizDarkInk, modifier = Modifier.size(15.dp))
                        } else {
                            CloseXIcon(color = QuizDarkInk, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Soal #${review.questionNumber} • ${review.category}",
                        color = QuizPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                StatusPill(
                    text = if (review.isCorrect) "Benar" else "Salah",
                    backgroundColor = if (review.isCorrect) QuizMintSoftBg else QuizCoral.copy(alpha = 0.25f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = review.questionText,
                color = QuizDarkInk,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            review.options.forEachIndexed { idx, optText ->
                val isSelected = idx == review.selectedOptionIndex
                val isCorrectOption = idx == review.correctOptionIndex
                val bgColor = when {
                    isCorrectOption -> QuizMintSoftBg
                    isSelected && !review.isCorrect -> QuizCoral.copy(alpha = 0.22f)
                    else -> QuizCreamBg.copy(alpha = 0.45f)
                }
                val badgeBg = when {
                    isCorrectOption -> QuizMint
                    isSelected && !review.isCorrect -> QuizCoral
                    else -> QuizWhite
                }
                val tag = when {
                    isSelected && isCorrectOption -> "Pilihanmu (Benar)"
                    isSelected && !isCorrectOption -> "Pilihanmu"
                    !review.isCorrect && isCorrectOption -> "Jawaban Benar"
                    else -> null
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(
                            width = if (isSelected || isCorrectOption) 2.dp else 1.dp,
                            color = QuizDarkInk,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(badgeBg)
                            .border(1.5.dp, QuizDarkInk, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letters.getOrElse(idx) { "?" },
                            color = QuizDarkInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = optText,
                        color = QuizDarkInk,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected || isCorrectOption) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (tag != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tag,
                            color = QuizDarkInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
