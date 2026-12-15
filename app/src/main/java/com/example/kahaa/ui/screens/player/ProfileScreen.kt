package com.example.kahaa.ui.screens.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.domain.model.CategoryMasteryStat
import com.example.kahaa.domain.model.NormalQuizAttempt
import com.example.kahaa.domain.model.ProfileStats
import com.example.kahaa.ui.components.AvatarCircle
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoEmptyCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoLoadingCard
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizDivider
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.player.ProfileUiState
import java.util.Locale

@Composable
fun ProfileScreen(
    username: String,
    uiState: ProfileUiState,
    onRetry: () -> Unit,
    onPlayNormalQuiz: () -> Unit,
    onOpenAdminLogin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Statistik", "Kategori")
    var selectedTab by remember { mutableStateOf("Statistik") }
    val displayName = username.ifBlank { uiState.playerName.ifBlank { "Pemain" } }
    val avatarLetter = displayName.trim().firstOrNull()?.uppercase() ?: "P"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(QuizCreamBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarCircle(letter = avatarLetter, backgroundColor = QuizCoral, size = 50.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    color = QuizDarkInk,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Pemain",
                    color = QuizMutedText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = "Admin",
                    backgroundColor = QuizPurpleSoftBg,
                    modifier = Modifier.clickable(onClick = onOpenAdminLogin)
                )
                StatusPill(
                    text = "Keluar",
                    backgroundColor = QuizWhite,
                    modifier = Modifier.clickable(onClick = onLogout)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Segmented Tabs (Statistik & Kategori — tanpa tab Riwayat)
        NeoCard(
            backgroundColor = QuizWhite,
            cornerRadius = 18.dp,
            shadowOffsetY = 4.dp,
            contentPadding = PaddingValues(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(QuizPurple)
                                        .border(2.dp, QuizDarkInk, RoundedCornerShape(12.dp))
                                } else {
                                    Modifier.clip(RoundedCornerShape(12.dp))
                                }
                            )
                            .clickable { selectedTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) QuizWhite else QuizDarkInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val stats = uiState.stats
        when {
            uiState.isLoading -> NeoLoadingCard("Memuat statistik profil...")
            uiState.errorMessage != null -> NeoErrorBanner(
                message = uiState.errorMessage,
                onRetry = onRetry
            )
            stats == null || stats.isEmpty -> NeoEmptyCard(
                title = "Belum ada data percobaan",
                subtitle = "Selesaikan Normal Quiz pertamamu untuk melihat statistik skor, grafik perkembangan, dan penguasaan kategori.",
                actionLabel = "Main Normal Quiz",
                onAction = onPlayNormalQuiz
            )
            else -> {
                when (selectedTab) {
                    "Statistik" -> ProfileStatsSection(stats = stats)
                    "Kategori" -> ProfileCategoriesSection(masteries = stats.categoryMasteries)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProfileStatsSection(stats: ProfileStats) {
    val avgCorrectLabel = String.format(Locale.forLanguageTag("id-ID"), "%.1f/10", stats.averageCorrectCount)

    // 2x2 Stat Grid (100% data nyata dari normal_quiz_attempts)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatMetricCard(
            label = "Kuis dimainkan",
            value = "${stats.totalAttempts}",
            bgColor = QuizYellow,
            textColor = QuizDarkInk,
            modifier = Modifier.weight(1f)
        )
        StatMetricCard(
            label = "Akurasi",
            value = "${stats.averageAccuracyPercent}%",
            bgColor = QuizMint,
            textColor = QuizDarkInk,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatMetricCard(
            label = "Skor tertinggi",
            value = "${stats.highestScore}",
            bgColor = QuizCoral,
            textColor = QuizDarkInk,
            modifier = Modifier.weight(1f)
        )
        StatMetricCard(
            label = "Rata-rata benar",
            value = avgCorrectLabel,
            bgColor = QuizPurple,
            textColor = QuizWhite,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    val chartAttempts = stats.recentAttempts.takeLast(10)
    val startAttemptNumber = (stats.recentAttempts.size - chartAttempts.size) + 1
    val latest = chartAttempts.last()

    // Score Journey Chart Card
    NeoCard(
        backgroundColor = QuizWhite,
        cornerRadius = 22.dp,
        shadowOffsetY = 5.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Perjalanan skor",
                    color = QuizDarkInk,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                StatusPill(
                    text = if (stats.totalAttempts <= 10) {
                        "${stats.totalAttempts} percobaan"
                    } else {
                        "10 game terakhir"
                    },
                    backgroundColor = QuizSkyBlue
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            ScoreJourneyChart(
                attempts = chartAttempts,
                startIndexNumber = startAttemptNumber
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Terakhir: ${latest.correctAnswers}/${latest.totalQuestions} benar (Skor ${latest.score}). Rata-rata ${String.format(Locale.forLanguageTag("id-ID"), "%.1f", stats.averageCorrectCount)} benar per kuis.",
                color = QuizDarkInk,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (stats.categoryMasteries.isNotEmpty()) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Ringkasan Penguasaan Kategori",
            color = QuizDarkInk,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        val barColors = listOf(QuizPurple, QuizMint, QuizCoral, QuizSkyBlue, QuizYellow)
        stats.categoryMasteries.forEachIndexed { idx, item ->
            CategoryProgressRow(
                item = item,
                barColor = barColors[idx % barColors.size],
                showSubLabel = false
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    NeoCard(
        modifier = modifier,
        backgroundColor = bgColor,
        cornerRadius = 20.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column {
            Text(
                text = label,
                color = textColor.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = textColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun ScoreJourneyChart(
    attempts: List<NormalQuizAttempt>,
    startIndexNumber: Int
) {
    val scores = attempts.map { it.score }
    val maxScore = scores.maxOrNull() ?: 0
    val peakIdx = scores.lastIndexOf(maxScore)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Y-Axis labels: 100, 50, 0
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("100", color = QuizMutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("50", color = QuizMutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("0", color = QuizMutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 10.dp.toPx()
                    val rightPad = 10.dp.toPx()
                    val topPad = 16.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val chartW = size.width - leftPad - rightPad
                    val chartH = size.height - topPad - bottomPad

                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = topPad + chartH * frac
                        drawLine(
                            color = QuizDivider,
                            start = Offset(leftPad, y),
                            end = Offset(size.width - rightPad, y),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = if (frac < 1f) dashEffect else null
                        )
                    }

                    if (scores.size == 1) {
                        val pt = Offset(
                            x = leftPad + chartW / 2f,
                            y = topPad + chartH * (1f - (scores[0] / 100f).coerceIn(0f, 1f))
                        )
                        drawCircle(color = QuizYellow, radius = 6.dp.toPx(), center = pt)
                        drawCircle(
                            color = QuizDarkInk,
                            radius = 6.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    } else if (scores.size >= 2) {
                        val stepX = chartW / (scores.size - 1)
                        val points = scores.mapIndexed { idx, value ->
                            val x = leftPad + stepX * idx
                            val y = topPad + chartH * (1f - (value / 100f).coerceIn(0f, 1f))
                            Offset(x, y)
                        }

                        val areaPath = Path().apply {
                            moveTo(points.first().x, topPad + chartH)
                            points.forEach { lineTo(it.x, it.y) }
                            lineTo(points.last().x, topPad + chartH)
                            close()
                        }
                        drawPath(areaPath, color = QuizPurpleSoftBg.copy(alpha = 0.75f))

                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePath,
                            color = QuizPurple,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        points.forEachIndexed { idx, pt ->
                            val isPeak = idx == peakIdx
                            drawCircle(
                                color = if (isPeak) QuizYellow else QuizWhite,
                                radius = if (isPeak) 6.dp.toPx() else 4.5.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = QuizDarkInk,
                                radius = if (isPeak) 6.dp.toPx() else 4.5.dp.toPx(),
                                center = pt,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 26.dp),
            horizontalArrangement = if (scores.size == 1) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            scores.forEachIndexed { idx, score ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        color = QuizDarkInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "P${startIndexNumber + idx}",
                        color = QuizMutedText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryProgressRow(
    item: CategoryMasteryStat,
    barColor: Color,
    showSubLabel: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.category,
                color = QuizDarkInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.width(104.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(QuizWhite)
                    .border(2.dp, QuizDarkInk, CircleShape)
            ) {
                if (item.masteryPercent > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((item.masteryPercent / 100f).coerceIn(0.04f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "${item.masteryPercent}%",
                color = QuizDarkInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.width(42.dp),
                textAlign = TextAlign.End
            )
        }
        if (showSubLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            val subText = if (item.totalQuizAppearances > 0) {
                "${item.totalCorrect}/${item.totalQuestionsAnswered} soal benar • ${item.perfectQuizCount}/${item.totalQuizAppearances} kuis sempurna"
            } else {
                "${item.totalCorrect}/${item.totalQuestionsAnswered} soal benar"
            }
            Text(
                text = subText,
                color = QuizMutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileCategoriesSection(masteries: List<CategoryMasteryStat>) {
    val barColors = listOf(QuizPurple, QuizMint, QuizCoral, QuizSkyBlue, QuizYellow)

    if (masteries.isEmpty()) {
        NeoEmptyCard(
            title = "Belum ada statistik kategori",
            subtitle = "Penguasaan kategori akan dihitung otomatis setelah kamu menyelesaikan Normal Quiz."
        )
        return
    }

    NeoCard(
        backgroundColor = QuizWhite,
        cornerRadius = 22.dp,
        shadowOffsetY = 5.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Penguasaan per Kategori",
                color = QuizDarkInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rata-rata skor dari 2 soal per kategori di setiap percobaan Normal Quiz.",
                color = QuizMutedText,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            masteries.forEachIndexed { idx, item ->
                CategoryProgressRow(
                    item = item,
                    barColor = barColors[idx % barColors.size],
                    showSubLabel = true
                )
                if (idx < masteries.lastIndex) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}
