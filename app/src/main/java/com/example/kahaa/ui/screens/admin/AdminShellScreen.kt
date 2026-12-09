package com.example.kahaa.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kahaa.ui.components.CalendarNavIcon
import com.example.kahaa.ui.components.QuestionMarkLogoTile
import com.example.kahaa.ui.components.SquareOutlineIcon
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.theme.QuizAdminSidebarBg
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.admin.AdminBankViewModel
import com.example.kahaa.ui.viewmodel.admin.AdminEventViewModel
import kotlinx.coroutines.launch

/**
 * Admin Panel hanya memiliki 2 menu utama: Event dan Bank Soal.
 * Daftar pertanyaan dibuka sebagai sub-halaman di dalam Bank Soal.
 */
enum class AdminMainMenu(val label: String) {
    EVENTS("Event"),
    QUESTION_BANKS("Bank Soal")
}

@Composable
fun AdminShellScreen(
    bankViewModel: AdminBankViewModel,
    eventViewModel: AdminEventViewModel,
    onExitToPlayer: () -> Unit,
    onLogoutAdmin: () -> Unit
) {
    var activeMenu by remember { mutableStateOf(AdminMainMenu.EVENTS) }
    val bankUiState by bankViewModel.uiState.collectAsStateWithLifecycle()
    val eventUiState by eventViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(bankUiState.statusMessage) {
        bankUiState.statusMessage?.let { msg ->
            showMessage(msg)
            bankViewModel.clearMessages()
            eventViewModel.refreshAll()
        }
    }

    LaunchedEffect(eventUiState.statusMessage) {
        eventUiState.statusMessage?.let { msg ->
            showMessage(msg)
            eventViewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = QuizCreamBg
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AdminSidebar(
                        activeMenu = activeMenu,
                        onSelectMenu = { menu ->
                            activeMenu = menu
                            if (menu == AdminMainMenu.QUESTION_BANKS) {
                                bankViewModel.closeBankQuestions()
                            } else {
                                eventViewModel.refreshAll()
                            }
                        },
                        onExitToPlayer = onExitToPlayer,
                        onLogoutAdmin = onLogoutAdmin
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(QuizCreamBg)
                    ) {
                        AdminMainContent(
                            activeMenu = activeMenu,
                            isWide = true,
                            bankUiState = bankUiState,
                            eventUiState = eventUiState,
                            bankViewModel = bankViewModel,
                            eventViewModel = eventViewModel,
                            onNotify = ::showMessage
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(QuizCreamBg)
                ) {
                    AdminCompactHeader(
                        activeMenu = activeMenu,
                        onSelectMenu = { menu ->
                            activeMenu = menu
                            if (menu == AdminMainMenu.QUESTION_BANKS) {
                                bankViewModel.closeBankQuestions()
                            } else {
                                eventViewModel.refreshAll()
                            }
                        },
                        onExitToPlayer = onExitToPlayer,
                        onLogoutAdmin = onLogoutAdmin
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AdminMainContent(
                            activeMenu = activeMenu,
                            isWide = false,
                            bankUiState = bankUiState,
                            eventUiState = eventUiState,
                            bankViewModel = bankViewModel,
                            eventViewModel = eventViewModel,
                            onNotify = ::showMessage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMainContent(
    activeMenu: AdminMainMenu,
    isWide: Boolean,
    bankUiState: com.example.kahaa.ui.viewmodel.admin.AdminBankUiState,
    eventUiState: com.example.kahaa.ui.viewmodel.admin.AdminEventUiState,
    bankViewModel: AdminBankViewModel,
    eventViewModel: AdminEventViewModel,
    onNotify: (String) -> Unit
) {
    when (activeMenu) {
        AdminMainMenu.EVENTS -> AdminEventsContent(
            isWide = isWide,
            uiState = eventUiState,
            viewModel = eventViewModel
        )
        AdminMainMenu.QUESTION_BANKS -> {
            val selectedBank = bankUiState.selectedBank
            if (selectedBank != null) {
                AdminQuestionsContent(
                    isWide = isWide,
                    bank = selectedBank,
                    uiState = bankUiState,
                    viewModel = bankViewModel
                )
            } else {
                AdminQuestionBanksContent(
                    uiState = bankUiState,
                    viewModel = bankViewModel,
                    onNotify = onNotify
                )
            }
        }
    }
}

@Composable
private fun AdminSidebar(
    activeMenu: AdminMainMenu,
    onSelectMenu: (AdminMainMenu) -> Unit,
    onExitToPlayer: () -> Unit,
    onLogoutAdmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .fillMaxHeight()
            .background(QuizAdminSidebarBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QuestionMarkLogoTile(
                    size = 38.dp,
                    fontSize = 20.sp,
                    tiltDegrees = 0f,
                    cornerRadius = 10.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "KaHa Admin",
                    color = QuizWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            AdminMainMenu.entries.forEach { menu ->
                val selected = menu == activeMenu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) QuizYellow else Color.Transparent)
                        .clickable { onSelectMenu(menu) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val contentColor = if (selected) QuizDarkInk else QuizWhite.copy(alpha = 0.86f)
                    AdminMenuIcon(menu = menu, color = contentColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = menu.label,
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "← Mode Pemain",
                color = QuizWhite.copy(alpha = 0.84f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onExitToPlayer)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Text(
                text = "Keluar Admin",
                color = QuizWhite.copy(alpha = 0.68f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoutAdmin)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun AdminCompactHeader(
    activeMenu: AdminMainMenu,
    onSelectMenu: (AdminMainMenu) -> Unit,
    onExitToPlayer: () -> Unit,
    onLogoutAdmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(QuizAdminSidebarBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QuestionMarkLogoTile(
                    size = 34.dp,
                    fontSize = 18.sp,
                    tiltDegrees = 0f,
                    cornerRadius = 9.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "KaHa Admin",
                    color = QuizWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = "Pemain",
                    backgroundColor = QuizWhite,
                    modifier = Modifier.clickable(onClick = onExitToPlayer)
                )
                StatusPill(
                    text = "Keluar",
                    backgroundColor = QuizYellow,
                    modifier = Modifier.clickable(onClick = onLogoutAdmin)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminMainMenu.entries.forEach { menu ->
                val selected = menu == activeMenu
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) QuizYellow else QuizWhite.copy(alpha = 0.12f))
                        .clickable { onSelectMenu(menu) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val color = if (selected) QuizDarkInk else QuizWhite
                    AdminMenuIcon(menu = menu, color = color)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = menu.label,
                        color = color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminMenuIcon(menu: AdminMainMenu, color: Color) {
    when (menu) {
        AdminMainMenu.EVENTS -> CalendarNavIcon(color, Modifier.size(17.dp))
        AdminMainMenu.QUESTION_BANKS -> SquareOutlineIcon(color, Modifier.size(17.dp))
    }
}
