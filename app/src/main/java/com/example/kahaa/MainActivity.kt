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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kahaa.di.AppContainer
import com.example.kahaa.ui.components.PlayerBottomNavBar
import com.example.kahaa.ui.navigation.AppScreen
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
import com.example.kahaa.ui.viewmodel.SimpleViewModelFactory
import com.example.kahaa.ui.viewmodel.admin.AdminAuthViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminBankViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminEventViewModel
import com.example.kahaa.ui.viewmodel.player.EventViewModel
import com.example.kahaa.ui.viewmodel.player.HomeViewModel
import com.example.kahaa.ui.viewmodel.player.NormalQuizViewModel
import com.example.kahaa.ui.viewmodel.player.PlayerAuthViewModel
import com.example.kahaa.ui.viewmodel.player.ProfileViewModel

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
fun QuizKuApp(
    appContainer: AppContainer = (LocalContext.current.applicationContext as? KaHaaApplication)?.appContainer
        ?: remember { AppContainer() }
) {
    var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }

    // Person 1 ViewModels
    val playerAuthViewModel: PlayerAuthViewModel = viewModel(
        factory = SimpleViewModelFactory { PlayerAuthViewModel(appContainer.authRepository) }
    )
    val homeViewModel: HomeViewModel = viewModel(
        factory = SimpleViewModelFactory { HomeViewModel(appContainer.quizRepository) }
    )
    val normalQuizViewModel: NormalQuizViewModel = viewModel(
        factory = SimpleViewModelFactory { NormalQuizViewModel(appContainer.quizRepository) }
    )
    val eventViewModel: EventViewModel = viewModel(
        factory = SimpleViewModelFactory { EventViewModel(appContainer.eventRepository) }
    )
    // Person 2 ViewModel
    val profileViewModel: ProfileViewModel = viewModel(
        factory = SimpleViewModelFactory { ProfileViewModel(appContainer.profileRepository) }
    )

    val playerAuthState by playerAuthViewModel.uiState.collectAsStateWithLifecycle()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val normalQuizState by normalQuizViewModel.uiState.collectAsStateWithLifecycle()
    val eventListState by eventViewModel.listState.collectAsStateWithLifecycle()
    val eventFlowState by eventViewModel.flowState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val activeUsername = playerAuthState.loggedInUsername.orEmpty()

    LaunchedEffect(currentScreen, activeUsername) {
        if (currentScreen == AppScreen.HOME && activeUsername.isNotBlank()) {
            homeViewModel.loadHome(activeUsername)
        } else if (currentScreen == AppScreen.EVENTS) {
            eventViewModel.loadEvents()
        } else if (currentScreen == AppScreen.PROFILE && activeUsername.isNotBlank()) {
            profileViewModel.loadProfile(activeUsername)
        }
    }

    val showBottomBar = currentScreen == AppScreen.HOME ||
        currentScreen == AppScreen.EVENTS ||
        currentScreen == AppScreen.PROFILE

    BackHandler(enabled = currentScreen != AppScreen.LOGIN && currentScreen != AppScreen.HOME) {
        currentScreen = when (currentScreen) {
            AppScreen.NORMAL_QUIZ_SETUP -> AppScreen.HOME
            AppScreen.NORMAL_QUIZ_PLAY -> AppScreen.HOME
            AppScreen.NORMAL_QUIZ_RESULT -> AppScreen.HOME
            AppScreen.EVENTS -> AppScreen.HOME
            AppScreen.EVENT_DETAIL -> AppScreen.EVENTS
            AppScreen.EVENT_QUIZ_PLAY -> AppScreen.EVENT_DETAIL
            AppScreen.EVENT_RESULT -> AppScreen.EVENTS
            AppScreen.PROFILE -> AppScreen.HOME
            AppScreen.ADMIN_LOGIN -> AppScreen.LOGIN
            AppScreen.ADMIN_PANEL -> if (activeUsername.isNotBlank()) AppScreen.HOME else AppScreen.LOGIN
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
                        uiState = homeState,
                        onRetry = { homeViewModel.loadHome(activeUsername) },
                        onPlayNormalQuiz = {
                            normalQuizViewModel.resetSetupError()
                            currentScreen = AppScreen.NORMAL_QUIZ_SETUP
                        },
                        onOpenEvents = { currentScreen = AppScreen.EVENTS },
                        onOpenProfile = { currentScreen = AppScreen.PROFILE },
                        onOpenEventDetail = { ev ->
                            eventViewModel.openEventDetail(ev, activeUsername)
                            currentScreen = AppScreen.EVENT_DETAIL
                        }
                    )

                    AppScreen.EVENTS -> EventsScreen(
                        uiState = eventListState,
                        onRetry = { eventViewModel.loadEvents() },
                        onEventClick = { ev ->
                            eventViewModel.openEventDetail(ev, activeUsername)
                            currentScreen = AppScreen.EVENT_DETAIL
                        }
                    )

                    AppScreen.PROFILE -> ProfileScreen(
                        username = activeUsername,
                        uiState = profileState,
                        onRetry = { profileViewModel.loadProfile(activeUsername) },
                        onPlayNormalQuiz = {
                            normalQuizViewModel.resetSetupError()
                            currentScreen = AppScreen.NORMAL_QUIZ_SETUP
                        },
                        onOpenAdminLogin = { currentScreen = AppScreen.ADMIN_LOGIN },
                        onLogout = {
                            profileViewModel.clear()
                            playerAuthViewModel.logout()
                            currentScreen = AppScreen.LOGIN
                        }
                    )

                    else -> Unit
                }
            }
        }
    } else {
        when (currentScreen) {
            AppScreen.LOGIN -> LoginScreen(
                uiState = playerAuthState,
                onUsernameChange = playerAuthViewModel::onUsernameChange,
                onStartPlaying = {
                    if (playerAuthViewModel.submitLogin()) {
                        currentScreen = AppScreen.HOME
                    }
                },
                onOpenAdminLogin = { currentScreen = AppScreen.ADMIN_LOGIN }
            )

            AppScreen.NORMAL_QUIZ_SETUP -> NormalQuizSetupScreen(
                isLoading = normalQuizState.isLoadingQuestions,
                errorMessage = normalQuizState.loadError,
                onBack = { currentScreen = AppScreen.HOME },
                onStartQuiz = {
                    normalQuizViewModel.startQuiz {
                        currentScreen = AppScreen.NORMAL_QUIZ_PLAY
                    }
                }
            )

            AppScreen.NORMAL_QUIZ_PLAY -> NormalQuizPlayScreen(
                uiState = normalQuizState,
                onSelectOption = normalQuizViewModel::selectOption,
                onNext = {
                    normalQuizViewModel.nextOrFinish(activeUsername) {
                        currentScreen = AppScreen.NORMAL_QUIZ_RESULT
                    }
                },
                onRetrySubmit = { normalQuizViewModel.retrySubmit(activeUsername) },
                onClose = { currentScreen = AppScreen.HOME }
            )

            AppScreen.NORMAL_QUIZ_RESULT -> NormalQuizResultScreen(
                username = activeUsername,
                uiState = normalQuizState,
                onRetrySubmit = { normalQuizViewModel.retrySubmit(activeUsername) },
                onPlayAgain = {
                    normalQuizViewModel.resetSetupError()
                    currentScreen = AppScreen.NORMAL_QUIZ_SETUP
                },
                onBackHome = { currentScreen = AppScreen.HOME }
            )

            AppScreen.EVENT_DETAIL -> EventDetailScreen(
                uiState = eventFlowState,
                onBack = { currentScreen = AppScreen.EVENTS },
                onStartEvent = {
                    val eventId = eventFlowState.detailInfo?.event?.id ?: return@EventDetailScreen
                    eventViewModel.startEventQuiz(eventId, activeUsername) {
                        currentScreen = AppScreen.EVENT_QUIZ_PLAY
                    }
                },
                onViewLeaderboard = {
                    val eventId = eventFlowState.detailInfo?.event?.id ?: return@EventDetailScreen
                    eventViewModel.loadLeaderboard(eventId, activeUsername)
                    currentScreen = AppScreen.EVENT_RESULT
                }
            )

            AppScreen.EVENT_QUIZ_PLAY -> EventQuizPlayScreen(
                uiState = eventFlowState,
                onSelectOption = eventViewModel::selectOption,
                onSubmitAnswer = {
                    eventViewModel.submitAnswerOrFinish(activeUsername) {
                        currentScreen = AppScreen.EVENT_RESULT
                    }
                },
                onRetrySubmit = {
                    eventViewModel.retrySubmitEvent(activeUsername) {
                        currentScreen = AppScreen.EVENT_RESULT
                    }
                }
            )

            AppScreen.EVENT_RESULT -> EventResultScreen(
                username = activeUsername,
                uiState = eventFlowState,
                onRetryLeaderboard = {
                    val eventId = eventFlowState.detailInfo?.event?.id ?: return@EventResultScreen
                    eventViewModel.loadLeaderboard(eventId, activeUsername)
                },
                onBackToEvents = { currentScreen = AppScreen.EVENTS }
            )

            AppScreen.ADMIN_LOGIN -> {
                val adminAuthViewModel: AdminAuthViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        AdminAuthViewModel(
                            authRepository = appContainer.authRepository,
                            onTokenUpdated = appContainer::updateAdminToken
                        )
                    }
                )
                val adminLoginState by adminAuthViewModel.uiState.collectAsStateWithLifecycle()
                AdminLoginScreen(
                    uiState = adminLoginState,
                    onEmailChange = adminAuthViewModel::onEmailChange,
                    onPasswordChange = adminAuthViewModel::onPasswordChange,
                    onLoginClick = adminAuthViewModel::login,
                    onLoginSuccess = { currentScreen = AppScreen.ADMIN_PANEL },
                    onBackToPlayer = { currentScreen = AppScreen.LOGIN }
                )
            }

            AppScreen.ADMIN_PANEL -> {
                val adminAuthViewModel: AdminAuthViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        AdminAuthViewModel(
                            authRepository = appContainer.authRepository,
                            onTokenUpdated = appContainer::updateAdminToken
                        )
                    }
                )
                val adminBankViewModel: AdminBankViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        AdminBankViewModel(adminRepository = appContainer.adminRepository)
                    }
                )
                val adminEventViewModel: AdminEventViewModel = viewModel(
                    factory = SimpleViewModelFactory {
                        AdminEventViewModel(adminRepository = appContainer.adminRepository)
                    }
                )
                AdminShellScreen(
                    bankViewModel = adminBankViewModel,
                    eventViewModel = adminEventViewModel,
                    onExitToPlayer = {
                        currentScreen = if (activeUsername.isNotBlank()) AppScreen.HOME else AppScreen.LOGIN
                    },
                    onLogoutAdmin = {
                        adminAuthViewModel.logout()
                        currentScreen = AppScreen.ADMIN_LOGIN
                    }
                )
            }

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
