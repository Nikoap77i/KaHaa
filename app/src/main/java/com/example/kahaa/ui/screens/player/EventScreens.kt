package com.example.kahaa.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.domain.model.EventStatus
import com.example.kahaa.domain.model.QuizEvent
import com.example.kahaa.ui.components.AvatarCircle
import com.example.kahaa.ui.components.BackChevronIcon
import com.example.kahaa.ui.components.CalendarNavIcon
import com.example.kahaa.ui.components.ClockIcon
import com.example.kahaa.ui.components.EventStatusPill
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoEmptyCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.components.NeoLoadingCard
import com.example.kahaa.ui.components.NeoSquareIconButton
import com.example.kahaa.ui.components.NeoSuccessBanner
import com.example.kahaa.ui.components.SquareOutlineIcon
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.components.TrophyIcon
import com.example.kahaa.ui.components.UserNavIcon
import com.example.kahaa.ui.theme.QuizBronze
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizDivider
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleLight
import com.example.kahaa.ui.theme.QuizSilver
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.player.EventFlowUiState
import com.example.kahaa.ui.viewmodel.player.EventListUiState

@Composable
fun EventsScreen(
    uiState: EventListUiState,
    onRetry: () -> Unit,
    onEventClick: (QuizEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Aktif", "Akan datang", "Selesai")
    var selectedTab by remember { mutableStateOf("Aktif") }
    val cardIconColors = listOf(QuizSkyBlue, QuizCoral, QuizPurpleLight, QuizMint)

    val filteredEvents = remember(uiState.events, selectedTab) {
        when (selectedTab) {
            "Aktif" -> uiState.events.filter { it.status == EventStatus.ACTIVE }
            "Akan datang" -> uiState.events.filter { it.status == EventStatus.UPCOMING }
            "Selesai" -> uiState.events.filter { it.status == EventStatus.FINISHED }
            else -> uiState.events
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(QuizCreamBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Events",
            color = QuizDarkInk,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Segmented Filter Bar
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
                            .padding(vertical = 11.dp),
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

        when {
            uiState.isLoading -> NeoLoadingCard("Memuat daftar event...")
            uiState.errorMessage != null -> NeoErrorBanner(
                message = uiState.errorMessage,
                onRetry = onRetry
            )
            filteredEvents.isEmpty() -> NeoEmptyCard(
                title = "Belum ada event \"$selectedTab\"",
                subtitle = "Event dengan status ini akan muncul di sini sesuai jadwal."
            )
            else -> {
                filteredEvents.forEachIndexed { idx, event ->
                    NeoCard(
                        modifier = Modifier.padding(bottom = 14.dp),
                        backgroundColor = QuizWhite,
                        cornerRadius = 22.dp,
                        shadowOffsetY = 5.dp,
                        contentPadding = PaddingValues(16.dp),
                        onClick = { onEventClick(event) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeoIconBox(
                                backgroundColor = cardIconColors[idx % cardIconColors.size],
                                size = 50.dp,
                                cornerRadius = 14.dp
                            ) {
                                TrophyIcon(color = QuizDarkInk, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.eventName,
                                    color = QuizDarkInk,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = DateTimeHelper.formatShortEventWindow(
                                        event.startDate,
                                        event.endDate,
                                        event.status
                                    ),
                                    color = QuizMutedText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            EventStatusPill(status = event.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventDetailScreen(
    uiState: EventFlowUiState,
    onBack: () -> Unit,
    onStartEvent: () -> Unit,
    onViewLeaderboard: () -> Unit
) {
    val detailInfo = uiState.detailInfo
    val event = detailInfo?.event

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
                    text = "Detail Event",
                    color = QuizDarkInk,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (event == null) {
                NeoLoadingCard("Memuat detail event...")
                return@Column
            }

            // Hero Purple Banner
            Box(modifier = Modifier.padding(bottom = 5.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 5.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(QuizDarkInk)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(QuizPurple)
                        .border(2.dp, QuizDarkInk, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-16).dp, y = 26.dp)
                            .clip(CircleShape)
                            .background(QuizCoral)
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 12.dp, y = (-14).dp)
                            .clip(CircleShape)
                            .background(QuizSkyBlue)
                    )
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .rotate(-8f)
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 3.dp, y = 4.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(QuizDarkInk)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(QuizYellow)
                                .border(2.5.dp, QuizDarkInk, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            TrophyIcon(color = QuizDarkInk, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = event.eventName,
                    color = QuizDarkInk,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                EventStatusPill(status = event.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = event.description.ifBlank { "Ikuti event kuis dan raih skor terbaik di papan peringkat." },
                color = QuizMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            NeoCard(
                backgroundColor = QuizWhite,
                cornerRadius = 22.dp,
                shadowOffsetY = 5.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EventDetailRow(
                        iconBg = QuizSkyBlue,
                        label = "Mulai",
                        value = DateTimeHelper.formatReadableDateTime(event.startDate),
                        icon = { CalendarNavIcon(QuizDarkInk, Modifier.size(18.dp)) }
                    )
                    HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                    EventDetailRow(
                        iconBg = QuizYellow,
                        label = "Berakhir",
                        value = DateTimeHelper.formatReadableDateTime(event.endDate),
                        icon = { ClockIcon(QuizDarkInk, Modifier.size(18.dp)) }
                    )
                    HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                    EventDetailRow(
                        iconBg = QuizCoral,
                        label = "Jumlah soal",
                        value = if (event.questionCount > 0) event.questionCount.toString() else "Sesuai bank soal",
                        icon = { SquareOutlineIcon(QuizDarkInk, Modifier.size(18.dp)) }
                    )
                    HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                    EventDetailRow(
                        iconBg = QuizMint,
                        label = "Peserta",
                        value = event.participantCount.toString(),
                        icon = { UserNavIcon(QuizDarkInk, Modifier.size(18.dp)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.detailError != null) {
                NeoErrorBanner(message = uiState.detailError)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (uiState.startError != null) {
                NeoErrorBanner(message = uiState.startError)
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                event.status == EventStatus.UPCOMING -> {
                    NeoErrorBanner(
                        message = "Event belum dimulai. Akan tersedia pada ${DateTimeHelper.formatReadableDateTime(event.startDate)}."
                    )
                }
                detailInfo.hasPlayerParticipated -> {
                    val entry = detailInfo.playerEntry
                    NeoSuccessBanner(
                        message = if (entry != null) {
                            "Kamu sudah mengikuti event ini (Peringkat #${entry.rank}, Skor ${entry.score})."
                        } else {
                            "Kamu sudah mengikuti event ini."
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (event != null) {
            when {
                event.status == EventStatus.FINISHED || detailInfo.hasPlayerParticipated -> {
                    NeoButton(
                        text = "Lihat Papan Peringkat",
                        onClick = onViewLeaderboard,
                        containerColor = QuizYellow,
                        contentColor = QuizDarkInk,
                        cornerRadius = 22.dp,
                        height = 56.dp
                    )
                }
                event.status == EventStatus.UPCOMING -> {
                    NeoButton(
                        text = "Event Belum Tersedia",
                        onClick = {},
                        enabled = false,
                        containerColor = QuizYellow,
                        contentColor = QuizDarkInk,
                        cornerRadius = 22.dp,
                        height = 56.dp
                    )
                }
                else -> {
                    NeoButton(
                        text = if (uiState.isStartingQuiz) "Menyiapkan Soal..." else "Mulai Event",
                        onClick = onStartEvent,
                        enabled = !uiState.isStartingQuiz && !uiState.isLoadingDetail,
                        containerColor = QuizYellow,
                        contentColor = QuizDarkInk,
                        cornerRadius = 22.dp,
                        height = 56.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun EventDetailRow(
    iconBg: Color,
    label: String,
    value: String,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeoIconBox(backgroundColor = iconBg, size = 38.dp, cornerRadius = 10.dp) {
            icon()
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = QuizMutedText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = QuizDarkInk,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun EventQuizPlayScreen(
    uiState: EventFlowUiState,
    onSelectOption: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onRetrySubmit: () -> Unit
) {
    val event = uiState.detailInfo?.event ?: return
    val questions = uiState.quizQuestions
    val question = uiState.currentQuestion ?: return
    val optionLetters = listOf("A", "B", "C", "D")
    val badgeColors = listOf(QuizCoral, QuizSkyBlue, QuizMint, QuizPurpleLight)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizPurple)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top pills (tanpa countdown timer)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(QuizYellow)
                    .border(2.dp, QuizDarkInk, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = event.eventName,
                    color = QuizDarkInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(QuizSkyBlue)
                    .border(2.dp, QuizDarkInk, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "${questions.size} Soal",
                    color = QuizDarkInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Soal ${uiState.currentQuestionIndex + 1} dari ${questions.size}",
            color = QuizWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(questions.size) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(
                            if (idx <= uiState.currentQuestionIndex) QuizYellow else QuizPurpleLight.copy(alpha = 0.65f)
                        )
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 26.dp)
            ) {
                Text(
                    text = question.question,
                    color = QuizDarkInk,
                    fontSize = 21.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            question.options.forEachIndexed { idx, option ->
                val isSelected = uiState.selectedOptionIndex == idx
                NeoCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    backgroundColor = if (isSelected) QuizYellow else QuizWhite,
                    cornerRadius = 18.dp,
                    shadowOffsetY = 4.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { if (!uiState.isSubmittingQuiz) onSelectOption(idx) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(badgeColors.getOrElse(idx) { QuizWhite })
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

        val isLast = uiState.currentQuestionIndex == questions.lastIndex
        NeoButton(
            text = when {
                uiState.isSubmittingQuiz -> "Mengirim Jawaban..."
                isLast -> "Selesaikan Event"
                else -> "Kirim jawaban"
            },
            onClick = onSubmitAnswer,
            enabled = !uiState.isSubmittingQuiz,
            containerColor = QuizYellow,
            contentColor = QuizDarkInk,
            cornerRadius = 22.dp,
            height = 56.dp
        )
    }
}

@Composable
fun EventResultScreen(
    username: String,
    uiState: EventFlowUiState,
    onRetryLeaderboard: () -> Unit,
    onBackToEvents: () -> Unit
) {
    val event = uiState.detailInfo?.event
    val playerEntry = uiState.currentPlayerEntry
    val normalizedCurrentUser = username.trim().lowercase()
    val avatarColors = listOf(QuizSkyBlue, QuizMint, QuizPurpleLight, QuizCoral)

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
                NeoSquareIconButton(onClick = onBackToEvents) {
                    BackChevronIcon()
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = event?.eventName ?: "Hasil Event",
                    color = QuizDarkInk,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Purple Rank Summary Card
            Box(modifier = Modifier.padding(bottom = 5.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 5.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(QuizDarkInk)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(QuizPurple)
                        .border(2.dp, QuizDarkInk, RoundedCornerShape(24.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 24.dp, y = (-20).dp)
                            .clip(CircleShape)
                            .background(QuizYellow)
                    )
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = 24.dp, y = 18.dp)
                            .clip(CircleShape)
                            .background(QuizCoral)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (playerEntry != null) {
                            Text(
                                text = "Peringkat kamu",
                                color = QuizWhite.copy(alpha = 0.92f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "#${playerEntry.rank}",
                                color = QuizWhite,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Skor ${playerEntry.score} • ${playerEntry.correctAnswers}/${playerEntry.totalQuestions} benar • ${DateTimeHelper.formatSecondsAsDuration(playerEntry.completionTimeSeconds)}",
                                color = QuizWhite.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Papan Peringkat Event",
                                color = QuizWhite.copy(alpha = 0.92f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.leaderboard.size} Peserta",
                                color = QuizWhite,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kamu belum mengikuti event ini.",
                                color = QuizWhite.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Papan peringkat",
                color = QuizDarkInk,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoadingLeaderboard -> NeoLoadingCard("Memuat papan peringkat...")
                uiState.leaderboardError != null -> NeoErrorBanner(
                    message = uiState.leaderboardError,
                    onRetry = onRetryLeaderboard
                )
                uiState.leaderboard.isEmpty() -> NeoEmptyCard(
                    title = "Belum ada peserta",
                    subtitle = "Jadilah yang pertama menyelesaikan event ini untuk memimpin papan peringkat."
                )
                else -> {
                    uiState.leaderboard.forEachIndexed { idx, entry ->
                        val isCurrentUser = entry.normalizedPlayerName == normalizedCurrentUser
                        val rankBg = when (entry.rank) {
                            1 -> QuizYellow
                            2 -> QuizSilver
                            3 -> QuizBronze
                            else -> QuizWhite
                        }
                        NeoCard(
                            modifier = Modifier.padding(bottom = 10.dp),
                            backgroundColor = if (isCurrentUser) QuizYellow else QuizWhite,
                            cornerRadius = 18.dp,
                            shadowOffsetY = 4.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(rankBg)
                                        .border(2.dp, QuizDarkInk, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = entry.rank.toString(),
                                        color = QuizDarkInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                AvatarCircle(
                                    letter = entry.playerName.firstOrNull()?.toString() ?: "P",
                                    backgroundColor = avatarColors[idx % avatarColors.size],
                                    size = 36.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isCurrentUser) "${entry.playerName} (Kamu)" else entry.playerName,
                                        color = QuizDarkInk,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${entry.correctAnswers}/${entry.totalQuestions} benar • ${DateTimeHelper.formatSecondsAsDuration(entry.completionTimeSeconds)}",
                                        color = QuizMutedText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                StatusPill(
                                    text = "${entry.score}",
                                    backgroundColor = if (isCurrentUser) QuizWhite else QuizCreamBg
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        NeoButton(
            text = "Kembali ke Event",
            onClick = onBackToEvents,
            containerColor = QuizDarkInk,
            contentColor = QuizWhite,
            borderColor = QuizDarkInk,
            shadowOffsetY = 0.dp,
            cornerRadius = 22.dp,
            height = 54.dp
        )
    }
}
