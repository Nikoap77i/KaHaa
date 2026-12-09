package com.example.kahaa.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoTextField
import com.example.kahaa.ui.components.QuestionMarkLogoTile
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.viewmodel.admin.AdminLoginUiState

@Composable
fun AdminLoginScreen(
    uiState: AdminLoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onLoginSuccess: () -> Unit,
    onBackToPlayer: () -> Unit
) {
    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizPurple)
    ) {
        // Decorative shapes matching Neo-Brutalist design
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.TopEnd)
                .offset(x = 55.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(QuizCoral)
        )
        Box(
            modifier = Modifier
                .size(110.dp)
                .align(Alignment.TopStart)
                .offset(x = (-30).dp, y = 90.dp)
                .rotate(14f)
                .clip(RoundedCornerShape(24.dp))
                .background(QuizMint)
        )
        Box(
            modifier = Modifier
                .size(56.dp)
                .align(Alignment.BottomStart)
                .offset(x = 40.dp, y = (-70).dp)
                .clip(CircleShape)
                .background(QuizSkyBlue)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NeoCard(
                modifier = Modifier.widthIn(max = 420.dp),
                backgroundColor = QuizWhite,
                cornerRadius = 26.dp,
                shadowOffsetY = 6.dp,
                contentPadding = PaddingValues(26.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    QuestionMarkLogoTile(
                        size = 52.dp,
                        fontSize = 26.sp,
                        tiltDegrees = -8f,
                        cornerRadius = 14.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Admin Panel",
                        color = QuizDarkInk,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Masuk untuk mengelola bank soal dan event kuis.",
                        color = QuizMutedText,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        NeoErrorBanner(message = uiState.errorMessage)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Email",
                        color = QuizDarkInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        placeholder = "admin@email.com",
                        cornerRadius = 14.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 46.dp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Password",
                        color = QuizDarkInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        placeholder = "Password",
                        cornerRadius = 14.dp,
                        shadowOffsetY = 0.dp,
                        isPassword = true,
                        minHeight = 46.dp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    NeoButton(
                        text = if (uiState.isLoading) "Memverifikasi..." else "Masuk",
                        onClick = onLoginClick,
                        enabled = !uiState.isLoading,
                        containerColor = QuizPurple,
                        contentColor = QuizWhite,
                        cornerRadius = 16.dp,
                        height = 50.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Kembali ke Login Pemain",
                color = QuizWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBackToPlayer)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
