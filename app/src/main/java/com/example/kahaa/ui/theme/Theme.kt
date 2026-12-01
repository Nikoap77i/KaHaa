package com.example.kahaa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val QuizKuColorScheme = lightColorScheme(
    primary = QuizPurple,
    onPrimary = QuizWhite,
    secondary = QuizYellow,
    onSecondary = QuizDarkInk,
    tertiary = QuizMint,
    onTertiary = QuizDarkInk,
    background = QuizCreamBg,
    onBackground = QuizDarkInk,
    surface = QuizWhite,
    onSurface = QuizDarkInk,
    error = QuizCoral,
    onError = QuizWhite
)

@Composable
fun KaHaaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = QuizKuColorScheme,
        typography = Typography,
        content = content
    )
}
