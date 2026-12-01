package com.example.kahaa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.kahaa.model.AnswerReviewItem
import com.example.kahaa.model.AppScreen
import com.example.kahaa.model.EventStatus
import com.example.kahaa.model.IndonesianQuizBank
import com.example.kahaa.model.PlaceholderData
import com.example.kahaa.ui.components.PlayerBottomNavBar
import com.example.kahaa.ui.screens.admin.AdminLoginScreen
import com.example.kahaa.ui.screens.admin.AdminShellScreen
import com.example.kahaa.ui.screens.player.EventDetailScreen
import com.example.kahaa.ui.screens.player.EventQuizPlayScreen
import com.example.kahaa.ui.screens.player.EventResultScreen
import com.example.kahaa.ui.screens.player.EventsScreen
import com.example.kahaa.ui.screens.player.HomeScreen
import com.example.kahaa.ui.screens.player.LoginScreen
import com.example.kahaa.ui.screens.player.NormalQuizPlayScreen
import com.example.kahaa.ui.screens.player.NormalQuizResultScreen
import com.example.kahaa.ui.screens.player.NormalQuizSetupScreen
import com.example.kahaa.ui.screens.player.ProfileScreen
import com.example.kahaa.ui.theme.KaHaaTheme
import com.example.kahaa.ui.theme.QuizCreamBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaHaaTheme {
                QuizKuApp()
            }
        }
    }
}

@Composable
fun QuizKuApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }

    // Player placeholder state
    var usernameInput by remember { mutableStateOf("") }
    var activeUsername by remember { mutableStateOf("Rina") }

    // Normal quiz placeholder state
    var selectedCategory by remember { mutableStateOf("Campuran (Semua)") }
    var selectedDifficulty by remember { mutableStateOf("Sedang") }
    var activeNormalQuestions by remember { mutableStateOf(IndonesianQuizBank.pickRandomTenMixed()) }
    var normalQuestionIdx by remember { mutableIntStateOf(0) }
    var normalSelectedOption by remember { mutableStateOf<Int?>(null) }
    var normalCorrectCount by remember { mutableIntStateOf(0) }
    val normalReviews = remember { mutableStateListOf<AnswerReviewItem>() }

    // Event placeholder state
    var selectedEvent by remember { mutableStateOf(PlaceholderData.events.first()) }
    var eventQuestionIdx by remember { mutableIntStateOf(0) }
    var eventSelectedOption by remember { mutableStateOf<Int?>(0) }

    val showBottomBar = currentScreen == AppScreen.HOME ||
        currentScreen == AppScreen.EVENTS ||
        currentScreen == AppScreen.PROFILE

    BackHandler(enabled = currentScreen != AppScreen.LOGIN && currentScreen != AppScreen.HOME) {
        currentScreen = when (currentScreen) {
            AppScreen.NORMAL_QUIZ_SETUP -> AppScreen.HOME
            AppScreen.NORMAL_QUIZ_PLAY -> AppScreen.NORMAL_QUIZ_SETUP
            AppScreen.NORMAL_QUIZ_RESULT -> AppScreen.HOME
            AppScreen.EVENTS -> AppScreen.HOME
            AppScreen.EVENT_DETAIL -> AppScreen.EVENTS
            AppScreen.EVENT_QUIZ_PLAY -> AppScreen.EVENT_DETAIL
            AppScreen.EVENT_RESULT -> AppScreen.EVENTS
            AppScreen.PROFILE -> AppScreen.HOME
            AppScreen.ADMIN_LOGIN -> AppScreen.LOGIN
            AppScreen.ADMIN_PANEL -> AppScreen.HOME
            else -> AppScreen.LOGIN
        }
    }

    if (showBottomBar) {
        Scaffold(
            containerColor = QuizCreamBg,
            bottomBar = {
                PlayerBottomNavBar(
                    currentScreen = currentScreen,
                    onSelectScreen = { currentScreen = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                when (currentScreen) {
                    AppScreen.HOME -> HomeScreen(
                        username = activeUsername,
                        activeEvent = PlaceholderData.events.first(),
                        onPlayNormalQuiz = { currentScreen = AppScreen.NORMAL_QUIZ_SETUP },
                        onOpenEvents = { currentScreen = AppScreen.EVENTS },
                        onOpenProfile = { currentScreen = AppScreen.PROFILE },
                        onOpenEventDetail = { ev ->
                            selectedEvent = ev
                            currentScreen = AppScreen.EVENT_DETAIL
                        }
                    )

                    AppScreen.EVENTS -> EventsScreen(
                        events = PlaceholderData.events,
                        onEventClick = { ev ->
                            selectedEvent = ev
                            currentScreen = AppScreen.EVENT_DETAIL
                        }
                    )

                    AppScreen.PROFILE -> ProfileScreen(
                        username = activeUsername,
                        onOpenAdminLogin = { currentScreen = AppScreen.ADMIN_LOGIN },
                        onLogout = { currentScreen = AppScreen.LOGIN }
                    )

                    else -> Unit
                }
            }
        }
    } else {
        when (currentScreen) {
            AppScreen.LOGIN -> LoginScreen(
                usernameInput = usernameInput,
                onUsernameChange = { usernameInput = it },
                onStartPlaying = {
                    activeUsername = usernameInput.trim().ifEmpty { "Rina" }
                    currentScreen = AppScreen.HOME
                },
                onOpenAdminLogin = { currentScreen = AppScreen.ADMIN_LOGIN }
            )

            AppScreen.NORMAL_QUIZ_SETUP -> NormalQuizSetupScreen(
                selectedCategory = selectedCategory,
                selectedDifficulty = selectedDifficulty,
                onSelectCategory = { selectedCategory = it },
                onSelectDifficulty = { selectedDifficulty = it },
                onBack = { currentScreen = AppScreen.HOME },
                onStartQuiz = {
                    activeNormalQuestions = IndonesianQuizBank.pickByCategoryOrMixed(selectedCategory)
                    normalQuestionIdx = 0
                    normalSelectedOption = null
                    normalCorrectCount = 0
                    normalReviews.clear()
                    currentScreen = AppScreen.NORMAL_QUIZ_PLAY
                }
            )

            AppScreen.NORMAL_QUIZ_PLAY -> {
                val questions = activeNormalQuestions
                NormalQuizPlayScreen(
                    questions = questions,
                    currentIndex = normalQuestionIdx,
                    selectedOptionIndex = normalSelectedOption,
                    onSelectOption = { normalSelectedOption = it },
                    onNext = {
                        val currentQ = questions[normalQuestionIdx]
                        val isCorrect = normalSelectedOption == currentQ.correctIndex
                        if (isCorrect) normalCorrectCount++
                        normalReviews.add(AnswerReviewItem(currentQ.shortTitle, isCorrect))

                        if (normalQuestionIdx < questions.lastIndex) {
                            normalQuestionIdx++
                            normalSelectedOption = null
                        } else {
                            currentScreen = AppScreen.NORMAL_QUIZ_RESULT
                        }
                    },
                    onClose = { currentScreen = AppScreen.HOME }
                )
            }

            AppScreen.NORMAL_QUIZ_RESULT -> {
                val reviewsToDisplay = if (normalReviews.isNotEmpty()) {
                    normalReviews.toList()
                } else {
                    PlaceholderData.normalResultSampleReviews
                }
                NormalQuizResultScreen(
                    username = activeUsername,
                    correctCount = normalCorrectCount,
                    totalCount = activeNormalQuestions.size,
                    reviews = reviewsToDisplay,
                    onPlayAgain = { currentScreen = AppScreen.NORMAL_QUIZ_SETUP },
                    onBackHome = { currentScreen = AppScreen.HOME }
                )
            }

            AppScreen.EVENT_DETAIL -> EventDetailScreen(
                event = selectedEvent,
                onBack = { currentScreen = AppScreen.EVENTS },
                onStartEvent = {
                    if (selectedEvent.status == EventStatus.FINISHED) {
                        currentScreen = AppScreen.EVENT_RESULT
                    } else {
                        eventQuestionIdx = 0
                        eventSelectedOption = null
                        currentScreen = AppScreen.EVENT_QUIZ_PLAY
                    }
                }
            )

            AppScreen.EVENT_QUIZ_PLAY -> {
                val questions = PlaceholderData.eventQuizQuestions
                EventQuizPlayScreen(
                    event = selectedEvent,
                    questions = questions,
                    currentIndex = eventQuestionIdx,
                    selectedOptionIndex = eventSelectedOption,
                    onSelectOption = { eventSelectedOption = it },
                    onSubmitAnswer = {
                        if (eventQuestionIdx < questions.lastIndex) {
                            eventQuestionIdx++
                            eventSelectedOption = null
                        } else {
                            currentScreen = AppScreen.EVENT_RESULT
                        }
                    }
                )
            }

            AppScreen.EVENT_RESULT -> EventResultScreen(
                username = activeUsername,
                leaderboard = PlaceholderData.leaderboard,
                onBackToEvents = { currentScreen = AppScreen.EVENTS }
            )

            AppScreen.ADMIN_LOGIN -> AdminLoginScreen(
                onLoginSuccess = { currentScreen = AppScreen.ADMIN_PANEL },
                onBackToPlayer = { currentScreen = AppScreen.LOGIN }
            )

            AppScreen.ADMIN_PANEL -> AdminShellScreen(
                onExitToPlayer = { currentScreen = AppScreen.HOME }
            )

            else -> Unit
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuizKuAppPreview() {
    KaHaaTheme {
        QuizKuApp()
    }
}
