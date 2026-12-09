package com.example.kahaa.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoTextField
import com.example.kahaa.ui.components.QuestionMarkLogoTile
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.player.PlayerLoginUiState

@Composable
fun LoginScreen(
    uiState: PlayerLoginUiState,
    onUsernameChange: (String) -> Unit,
    onStartPlaying: () -> Unit,
    onOpenAdminLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizPurple)
    ) {
        // Decorative shapes
        Box(
            modifier = Modifier
                .size(230.dp)
                .align(Alignment.TopEnd)
                .offset(x = 55.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(QuizCoral)
        )
        Box(
            modifier = Modifier
                .size(110.dp)
                .align(Alignment.TopStart)
                .offset(x = (-32).dp, y = 130.dp)
                .rotate(18f)
                .clip(RoundedCornerShape(28.dp))
                .background(QuizMint)
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .align(Alignment.TopEnd)
                .offset(x = (-38).dp, y = 270.dp)
                .clip(CircleShape)
                .background(QuizSkyBlue)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(120.dp))

                QuestionMarkLogoTile(
                    size = 66.dp,
                    fontSize = 34.sp,
                    tiltDegrees = -10f,
                    cornerRadius = 18.dp
                )

                Spacer(modifier = Modifier.height(34.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = QuizWhite)) { append("Ka") }
                        withStyle(SpanStyle(color = QuizYellow)) { append("Ha") }
                    },
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Uji pengetahuanmu, ikuti event, dan\nnaik peringkat.",
                    color = QuizWhite.copy(alpha = 0.94f),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Username",
                    color = QuizWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                NeoTextField(
                    value = uiState.usernameInput,
                    onValueChange = onUsernameChange,
                    placeholder = "Masukkan username",
                    cornerRadius = 26.dp,
                    minHeight = 56.dp
                )

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    NeoErrorBanner(message = uiState.errorMessage)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NeoButton(
                    text = "Mulai Main",
                    onClick = onStartPlaying,
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 28.dp,
                    height = 56.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAdminLogin)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Masuk ke Admin Panel",
                        color = QuizWhite.copy(alpha = 0.86f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
