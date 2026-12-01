package com.example.kahaa.ui.screens.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.model.AnswerReviewItem
import com.example.kahaa.model.PlaceholderData
import com.example.kahaa.model.QuizQuestion
import com.example.kahaa.ui.components.BackChevronIcon
import com.example.kahaa.ui.components.CheckIcon
import com.example.kahaa.ui.components.ClockIcon
import com.example.kahaa.ui.components.CloseXIcon
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.components.NeoSquareIconButton
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleLight
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NormalQuizSetupScreen(
    selectedCategory: String,
    selectedDifficulty: String,
    onSelectCategory: (String) -> Unit,
    onSelectDifficulty: (String) -> Unit,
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
                text = "Pilih kategori dan tingkat kesulitan.",
                color = QuizMutedText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Kategori",
                color = QuizDarkInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlaceholderData.setupCategories.forEach { category ->
                    val isSelected = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) QuizPurple else QuizWhite)
                            .border(2.dp, QuizDarkInk, CircleShape)
                            .clickable { onSelectCategory(category) }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) QuizWhite else QuizDarkInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Kesulitan",
                color = QuizDarkInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            NeoCard(
                backgroundColor = QuizWhite,
                cornerRadius = 18.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlaceholderData.setupDifficulties.forEach { diff ->
                        val isSelected = diff == selectedDifficulty
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(QuizYellow)
                                            .border(2.dp, QuizDarkInk, RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier.clip(RoundedCornerShape(12.dp))
                                    }
                                )
                                .clickable { onSelectDifficulty(diff) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = diff,
                                color = QuizDarkInk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            NeoCard(
                backgroundColor = QuizSkyBlue,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoIconBox(
                        backgroundColor = QuizWhite,
                        size = 42.dp,
                        cornerRadius = 12.dp
                    ) {
                        ClockIcon()
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (selectedCategory == "Campuran (Semua)") {
                            "10 pertanyaan acak (2 soal per kategori), 15 detik/soal"
                        } else {
                            "10 pertanyaan acak ($selectedCategory), 15 detik/soal"
                        },
                        color = QuizDarkInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        NeoButton(
            text = "Mulai Quiz",
            onClick = onStartQuiz,
            containerColor = QuizPurple,
            contentColor = QuizWhite,
            cornerRadius = 24.dp,
            height = 56.dp
        )
    }
}

@Composable
fun NormalQuizPlayScreen(
    questions: List<QuizQuestion>,
    currentIndex: Int,
    selectedOptionIndex: Int?,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    val question = questions[currentIndex]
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
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NeoSquareIconButton(onClick = onClose, size = 40.dp) {
                CloseXIcon()
            }
            Text(
                text = "Soal ${currentIndex + 1} dari ${questions.size}",
                color = QuizDarkInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            // Placeholder countdown badge matching Page 4
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(QuizCoral)
                    .border(2.dp, QuizDarkInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "12",
                    color = QuizDarkInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 10-pill progress indicator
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
                        .background(if (idx <= currentIndex) QuizDarkInk else QuizWhite)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Question card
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

            // Options A-D
            question.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedOptionIndex == idx
                val cardColor = if (isSelected) QuizMint else QuizWhite
                val badgeColor = if (isSelected) QuizWhite else optionDefaultColors.getOrElse(idx) { QuizWhite }

                NeoCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    backgroundColor = cardColor,
                    cornerRadius = 18.dp,
                    shadowOffsetY = 4.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { onSelectOption(idx) }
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
                            text = optionText,
                            color = QuizDarkInk,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        NeoButton(
            text = if (currentIndex == questions.lastIndex) "Selesai" else "Lanjut",
            onClick = onNext,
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
    correctCount: Int,
    totalCount: Int,
    reviews: List<AnswerReviewItem>,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val ratio = if (totalCount > 0) correctCount.toFloat() / totalCount.toFloat() else 0.8f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizPurple)
    ) {
        // Decorative shapes matching Page 5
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
                Spacer(modifier = Modifier.height(18.dp))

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
                    Text(
                        text = "$correctCount/$totalCount",
                        color = QuizDarkInk,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Bagus sekali, $username!",
                    color = QuizWhite,
                    fontSize = 26.sp,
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

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "Tinjau jawaban",
                    color = QuizWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                reviews.forEach { item ->
                    NeoCard(
                        modifier = Modifier.padding(bottom = 10.dp),
                        backgroundColor = QuizWhite,
                        cornerRadius = 18.dp,
                        shadowOffsetY = 4.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeoIconBox(
                                backgroundColor = if (item.isCorrect) QuizMint else QuizCoral,
                                size = 36.dp,
                                cornerRadius = 10.dp
                            ) {
                                if (item.isCorrect) {
                                    CheckIcon(color = QuizDarkInk, modifier = Modifier.size(16.dp))
                                } else {
                                    CloseXIcon(color = QuizDarkInk, modifier = Modifier.size(15.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = item.title,
                                color = QuizDarkInk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (item.isCorrect) "Benar" else "Salah",
                                color = QuizDarkInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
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
