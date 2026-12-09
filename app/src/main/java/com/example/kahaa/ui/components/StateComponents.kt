package com.example.kahaa.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizMintSoftBg
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow

@Composable
fun NeoLoadingCard(
    message: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    NeoCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = QuizWhite,
        cornerRadius = 20.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = QuizPurple,
                strokeWidth = 3.5.dp,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = QuizDarkInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NeoErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    NeoCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = QuizCoral.copy(alpha = 0.22f),
        cornerRadius = 16.dp,
        shadowOffsetY = 3.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = message,
                color = QuizDarkInk,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    NeoButton(
                        text = "Coba Lagi",
                        onClick = onRetry,
                        containerColor = QuizYellow,
                        contentColor = QuizDarkInk,
                        cornerRadius = 12.dp,
                        height = 38.dp,
                        shadowOffsetY = 2.dp,
                        modifier = Modifier.width(130.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NeoSuccessBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    NeoCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = QuizMintSoftBg,
        cornerRadius = 16.dp,
        shadowOffsetY = 3.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = message,
            color = QuizDarkInk,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun NeoEmptyCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    NeoCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = QuizWhite,
        cornerRadius = 22.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = QuizDarkInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = QuizMutedText,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                NeoButton(
                    text = actionLabel,
                    onClick = onAction,
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 44.dp,
                    shadowOffsetY = 3.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
