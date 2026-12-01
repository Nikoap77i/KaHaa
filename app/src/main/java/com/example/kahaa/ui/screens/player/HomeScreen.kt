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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.model.QuizEvent
import com.example.kahaa.ui.components.AvatarCircle
import com.example.kahaa.ui.components.EventStatusPill
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow

@Composable
fun HomeScreen(
    username: String,
    activeEvent: QuizEvent,
    onPlayNormalQuiz: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenEventDetail: (QuizEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarLetter = username.trim().firstOrNull()?.uppercase() ?: "R"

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
            AvatarCircle(letter = avatarLetter, backgroundColor = QuizCoral, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Halo, $username",
                    color = QuizDarkInk,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Siap main kuis hari ini?",
                    color = QuizMutedText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            // 42 kuis badge
            Box(modifier = Modifier.padding(bottom = 3.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(QuizDarkInk)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(QuizYellow)
                        .border(2.dp, QuizDarkInk, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "42 kuis",
                        color = QuizDarkInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Normal Quiz Hero Card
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
                // Top-right decorative yellow circle
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 24.dp, y = (-26).dp)
                        .clip(CircleShape)
                        .background(QuizYellow)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Normal Quiz",
                        color = QuizWhite,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "10 pertanyaan acak dari\nkategori pilihanmu.",
                        color = QuizWhite.copy(alpha = 0.94f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    NeoButton(
                        text = "Main sekarang",
                        onClick = onPlayNormalQuiz,
                        containerColor = QuizWhite,
                        contentColor = QuizDarkInk,
                        cornerRadius = 16.dp,
                        height = 48.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Two square-ish action cards: Events & Profil
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeoCard(
                modifier = Modifier.weight(1f),
                backgroundColor = QuizCoral,
                cornerRadius = 22.dp,
                shadowOffsetY = 5.dp,
                contentPadding = PaddingValues(18.dp),
                onClick = onOpenEvents
            ) {
                Column(modifier = Modifier.height(92.dp), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = "Events",
                        color = QuizDarkInk,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ikuti event\nterjadwal",
                        color = QuizDarkInk.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            NeoCard(
                modifier = Modifier.weight(1f),
                backgroundColor = QuizMint,
                cornerRadius = 22.dp,
                shadowOffsetY = 5.dp,
                contentPadding = PaddingValues(18.dp),
                onClick = onOpenProfile
            ) {
                Column(modifier = Modifier.height(92.dp), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = "Profil",
                        color = QuizDarkInk,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Statistik dan\nriwayat",
                        color = QuizDarkInk.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Event aktif",
            color = QuizDarkInk,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        NeoCard(
            backgroundColor = QuizWhite,
            cornerRadius = 22.dp,
            shadowOffsetY = 5.dp,
            contentPadding = PaddingValues(16.dp),
            onClick = { onOpenEventDetail(activeEvent) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoIconBox(
                    backgroundColor = QuizSkyBlue,
                    size = 50.dp,
                    cornerRadius = 14.dp
                ) {
                    Text(
                        text = "#1",
                        color = QuizDarkInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeEvent.title,
                        color = QuizDarkInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Berakhir pukul 20.00",
                        color = QuizMutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                EventStatusPill(status = activeEvent.status)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
