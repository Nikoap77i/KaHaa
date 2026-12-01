package com.example.kahaa.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.model.AdminSection
import com.example.kahaa.model.CategoryItem
import com.example.kahaa.model.EventStatus
import com.example.kahaa.model.PlaceholderData
import com.example.kahaa.model.QuestionBankItem
import com.example.kahaa.model.QuizEvent
import com.example.kahaa.model.QuizQuestion
import com.example.kahaa.ui.components.CalendarNavIcon
import com.example.kahaa.ui.components.ChevronDownIcon
import com.example.kahaa.ui.components.DashboardGridIcon
import com.example.kahaa.ui.components.EventStatusPill
import com.example.kahaa.ui.components.ListBulletsIcon
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.components.NeoTextField
import com.example.kahaa.ui.components.QuestionMarkLogoTile
import com.example.kahaa.ui.components.SquareOutlineIcon
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.components.TagIcon
import com.example.kahaa.ui.components.TrophyIcon
import com.example.kahaa.ui.components.UploadArrowIcon
import com.example.kahaa.ui.theme.QuizAdminSidebarBg
import com.example.kahaa.ui.theme.QuizBronze
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizDivider
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMintSoftBg
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizSilver
import com.example.kahaa.ui.theme.QuizSkyBlue
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import kotlinx.coroutines.launch

@Composable
fun AdminShellScreen(
    onExitToPlayer: () -> Unit
) {
    var activeSection by remember { mutableStateOf(AdminSection.DASHBOARD) }
    var activeBankTitle by remember { mutableStateOf("Sains Dasar") }

    // Local placeholder state (no DB / API yet)
    val categories = remember { mutableStateListOf(*PlaceholderData.initialAdminCategories.toTypedArray()) }
    val questionBanks = remember { mutableStateListOf(*PlaceholderData.initialQuestionBanks.toTypedArray()) }
    val questions = remember { mutableStateListOf(*PlaceholderData.initialAdminQuestions.toTypedArray()) }
    val events = remember { mutableStateListOf(*PlaceholderData.events.toTypedArray()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun showPlaceholderMsg(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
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
                        activeSection = activeSection,
                        onSelectSection = { activeSection = it },
                        onExitToPlayer = onExitToPlayer
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(QuizCreamBg)
                    ) {
                        AdminSectionContent(
                            activeSection = activeSection,
                            isWide = true,
                            activeBankTitle = activeBankTitle,
                            categories = categories,
                            questionBanks = questionBanks,
                            questions = questions,
                            events = events,
                            onNavigateSection = { activeSection = it },
                            onOpenBankQuestions = { bank ->
                                activeBankTitle = bank.name
                                activeSection = AdminSection.QUESTIONS
                            },
                            onNotify = ::showPlaceholderMsg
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
                        activeSection = activeSection,
                        onSelectSection = { activeSection = it },
                        onExitToPlayer = onExitToPlayer
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AdminSectionContent(
                            activeSection = activeSection,
                            isWide = false,
                            activeBankTitle = activeBankTitle,
                            categories = categories,
                            questionBanks = questionBanks,
                            questions = questions,
                            events = events,
                            onNavigateSection = { activeSection = it },
                            onOpenBankQuestions = { bank ->
                                activeBankTitle = bank.name
                                activeSection = AdminSection.QUESTIONS
                            },
                            onNotify = ::showPlaceholderMsg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSidebar(
    activeSection: AdminSection,
    onSelectSection: (AdminSection) -> Unit,
    onExitToPlayer: () -> Unit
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

            AdminSection.entries.forEach { section ->
                val selected = section == activeSection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) QuizYellow else Color.Transparent)
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val contentColor = if (selected) QuizDarkInk else QuizWhite.copy(alpha = 0.86f)
                    AdminNavIcon(section = section, color = contentColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = section.label,
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }

        Text(
            text = "← Mode Pemain",
            color = QuizWhite.copy(alpha = 0.78f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onExitToPlayer)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun AdminCompactHeader(
    activeSection: AdminSection,
    onSelectSection: (AdminSection) -> Unit,
    onExitToPlayer: () -> Unit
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
            StatusPill(
                text = "Mode Pemain",
                backgroundColor = QuizWhite,
                modifier = Modifier.clickable(onClick = onExitToPlayer)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminSection.entries.forEach { section ->
                val selected = section == activeSection
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) QuizYellow else QuizWhite.copy(alpha = 0.12f))
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val color = if (selected) QuizDarkInk else QuizWhite
                    AdminNavIcon(section = section, color = color)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = section.label,
                        color = color,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminNavIcon(section: AdminSection, color: Color) {
    when (section) {
        AdminSection.DASHBOARD -> DashboardGridIcon(color, Modifier.size(17.dp))
        AdminSection.CATEGORIES -> TagIcon(color, Modifier.size(17.dp))
        AdminSection.QUESTION_BANKS -> SquareOutlineIcon(color, Modifier.size(17.dp))
        AdminSection.QUESTIONS -> ListBulletsIcon(color, Modifier.size(17.dp))
        AdminSection.EVENTS -> CalendarNavIcon(color, Modifier.size(17.dp))
        AdminSection.EVENT_RESULTS -> TrophyIcon(color, Modifier.size(17.dp))
    }
}

@Composable
private fun AdminSectionContent(
    activeSection: AdminSection,
    isWide: Boolean,
    activeBankTitle: String,
    categories: MutableList<CategoryItem>,
    questionBanks: MutableList<QuestionBankItem>,
    questions: MutableList<QuizQuestion>,
    events: MutableList<QuizEvent>,
    onNavigateSection: (AdminSection) -> Unit,
    onOpenBankQuestions: (QuestionBankItem) -> Unit,
    onNotify: (String) -> Unit
) {
    when (activeSection) {
        AdminSection.DASHBOARD -> AdminDashboardPage(
            isWide = isWide,
            categoryCount = categories.size,
            eventList = events,
            onEventClick = { onNavigateSection(AdminSection.EVENTS) }
        )
        AdminSection.CATEGORIES -> AdminCategoriesPage(
            categories = categories,
            onNotify = onNotify
        )
        AdminSection.QUESTION_BANKS -> AdminQuestionBanksPage(
            banks = questionBanks,
            onOpenQuestions = onOpenBankQuestions,
            onNotify = onNotify
        )
        AdminSection.QUESTIONS -> AdminQuestionsPage(
            isWide = isWide,
            bankTitle = activeBankTitle,
            questions = questions,
            onNotify = onNotify
        )
        AdminSection.EVENTS -> AdminEventsPage(
            isWide = isWide,
            events = events,
            banks = questionBanks,
            onNotify = onNotify
        )
        AdminSection.EVENT_RESULTS -> AdminEventResultsPage(
            isWide = isWide,
            events = events,
            onNotify = onNotify
        )
    }
}

// ---------- Page 12: Dashboard ----------
@Composable
private fun AdminDashboardPage(
    isWide: Boolean,
    categoryCount: Int,
    eventList: List<QuizEvent>,
    onEventClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dashboard",
                color = QuizDarkInk,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            StatusPill(text = "Selasa, 1 Desember 2026", backgroundColor = QuizPurpleSoftBg)
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AdminStatCard("Pemain", "1.240", QuizYellow, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Kategori", "$categoryCount", QuizMint, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Total soal", "860", QuizCoral, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Event aktif", "${eventList.count { it.status == EventStatus.ACTIVE }}", QuizPurple, QuizWhite, Modifier.weight(1f))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminStatCard("Pemain", "1.240", QuizYellow, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Kategori", "$categoryCount", QuizMint, QuizDarkInk, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminStatCard("Total soal", "860", QuizCoral, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Event aktif", "${eventList.count { it.status == EventStatus.ACTIVE }}", QuizPurple, QuizWhite, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AdminBarChartCard(modifier = Modifier.weight(1.45f))
                AdminRecentEventsCard(
                    events = eventList,
                    onEventClick = onEventClick,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            AdminBarChartCard(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            AdminRecentEventsCard(
                events = eventList,
                onEventClick = onEventClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    NeoCard(
        modifier = modifier,
        backgroundColor = bgColor,
        cornerRadius = 18.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column {
            Text(label, color = textColor.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = textColor, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AdminBarChartCard(modifier: Modifier = Modifier) {
    val barColors = listOf(QuizPurple, QuizCoral, QuizMint, QuizSkyBlue, QuizYellow, QuizPurple, QuizCoral)
    val maxVal = 300f

    NeoCard(
        modifier = modifier,
        backgroundColor = QuizWhite,
        cornerRadius = 20.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Kuis dimainkan, 7 hari terakhir",
                color = QuizDarkInk,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                PlaceholderData.adminWeeklyPlays.forEachIndexed { idx, (day, count) ->
                    val fraction = (count / maxVal).coerceIn(0.15f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = count.toString(),
                            color = QuizDarkInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height((135 * fraction).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(barColors[idx % barColors.size])
                                .border(
                                    2.dp,
                                    QuizDarkInk,
                                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = day,
                            color = QuizMutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRecentEventsCard(
    events: List<QuizEvent>,
    onEventClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeoCard(
        modifier = modifier,
        backgroundColor = QuizWhite,
        cornerRadius = 20.dp,
        shadowOffsetY = 4.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Event terbaru",
                color = QuizDarkInk,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            events.take(3).forEachIndexed { idx, event ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEventClick)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoIconBox(backgroundColor = QuizPurpleSoftBg, size = 36.dp, cornerRadius = 10.dp) {
                        TrophyIcon(color = QuizDarkInk, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.title, color = QuizDarkInk, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        Text(event.scheduleText, color = QuizMutedText, fontSize = 11.sp)
                    }
                    EventStatusPill(status = event.status)
                }
                if (idx < 2) {
                    HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                }
            }
        }
    }
}

// ---------- Page 13: Kategori ----------
@Composable
private fun AdminCategoriesPage(
    categories: MutableList<CategoryItem>,
    onNotify: (String) -> Unit
) {
    var editingItem by remember { mutableStateOf<CategoryItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kategori", color = QuizDarkInk, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Box(modifier = Modifier.width(176.dp)) {
                NeoButton(
                    text = "+ Tambah Kategori",
                    onClick = { showAddDialog = true },
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        NeoCard(
            backgroundColor = QuizWhite,
            cornerRadius = 20.dp,
            shadowOffsetY = 4.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .width(640.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nama", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                    Text("Jumlah soal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Status", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.weight(0.9f))
                }
                HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(640.dp))

                categories.forEachIndexed { idx, cat ->
                    Row(
                        modifier = Modifier
                            .width(640.dp)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1.4f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(cat.dotColor)
                                    .border(1.5.dp, QuizDarkInk, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(cat.name, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(cat.questionCount.toString(), color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Box(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = if (cat.active) "Aktif" else "Nonaktif",
                                backgroundColor = if (cat.active) QuizMint else QuizWhite
                            )
                        }
                        Row(
                            modifier = Modifier.weight(0.9f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Edit",
                                color = QuizPurple,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { editingItem = cat }
                            )
                            Text(
                                text = "Hapus",
                                color = QuizCoral,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    categories.remove(cat)
                                    onNotify("Kategori \"${cat.name}\" dihapus (placeholder)")
                                }
                            )
                        }
                    }
                    if (idx < categories.lastIndex) {
                        HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(640.dp))
                    }
                }
            }
        }
    }

    if (showAddDialog || editingItem != null) {
        val target = editingItem
        var nameInput by remember(target) { mutableStateOf(target?.name ?: "") }
        var isActive by remember(target) { mutableStateOf(target?.active ?: true) }
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingItem = null
            },
            title = {
                Text(
                    if (target == null) "Tambah Kategori" else "Edit Kategori",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column {
                    NeoTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama kategori",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 46.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Status: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            text = if (isActive) "Aktif" else "Nonaktif",
                            backgroundColor = if (isActive) QuizMint else QuizWhite,
                            modifier = Modifier.clickable { isActive = !isActive }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = nameInput.trim()
                    if (clean.isNotEmpty()) {
                        if (target == null) {
                            categories.add(
                                CategoryItem(
                                    id = "c${categories.size + 1}",
                                    name = clean,
                                    questionCount = 0,
                                    active = isActive,
                                    dotColor = QuizSkyBlue
                                )
                            )
                            onNotify("Kategori \"$clean\" ditambahkan (placeholder)")
                        } else {
                            val idx = categories.indexOf(target)
                            if (idx >= 0) {
                                categories[idx] = target.copy(name = clean, active = isActive)
                            }
                            onNotify("Kategori \"$clean\" diperbarui (placeholder)")
                        }
                    }
                    showAddDialog = false
                    editingItem = null
                }) {
                    Text("Simpan", fontWeight = FontWeight.ExtraBold, color = QuizPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    editingItem = null
                }) {
                    Text("Batal", color = QuizMutedText)
                }
            }
        )
    }
}

// ---------- Page 14: Bank Soal ----------
@Composable
private fun AdminQuestionBanksPage(
    banks: MutableList<QuestionBankItem>,
    onOpenQuestions: (QuestionBankItem) -> Unit,
    onNotify: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("Semua tipe") }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showAddBankDialog by remember { mutableStateOf(false) }

    val filteredBanks = banks.filter { bank ->
        val matchesSearch = searchQuery.isBlank() || bank.name.contains(searchQuery, ignoreCase = true)
        val matchesType = filterType == "Semua tipe" || bank.type == filterType
        matchesSearch && matchesType
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bank Soal", color = QuizDarkInk, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.width(128.dp)) {
                    NeoButton(
                        text = "Import CSV",
                        onClick = { onNotify("Fitur Import CSV masih placeholder") },
                        containerColor = QuizWhite,
                        contentColor = QuizDarkInk,
                        cornerRadius = 14.dp,
                        height = 42.dp,
                        shadowOffsetY = 3.dp,
                        leadingIcon = { UploadArrowIcon(QuizDarkInk, Modifier.size(15.dp)) }
                    )
                }
                Box(modifier = Modifier.width(172.dp)) {
                    NeoButton(
                        text = "+ Tambah Bank Soal",
                        onClick = { showAddBankDialog = true },
                        containerColor = QuizYellow,
                        contentColor = QuizDarkInk,
                        cornerRadius = 14.dp,
                        height = 42.dp,
                        shadowOffsetY = 3.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dashed CSV Upload Dropzone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(QuizPurpleSoftBg)
                .clickable { onNotify("Pilih file CSV (placeholder)") }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = QuizPurple,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    ),
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                NeoIconBox(backgroundColor = QuizPurple, size = 40.dp, cornerRadius = 10.dp) {
                    UploadArrowIcon(QuizWhite, Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Seret file CSV ke sini atau pilih file",
                        color = QuizDarkInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Kolom: pertanyaan, opsi A-D, jawaban. Cocok untuk memasukkan 100 soal sekaligus.",
                        color = QuizMutedText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search & Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeoTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Cari bank soal",
                cornerRadius = 14.dp,
                shadowOffsetY = 0.dp,
                minHeight = 44.dp,
                modifier = Modifier.weight(1f)
            )
            Box {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = QuizWhite,
                    border = BorderStroke(2.dp, QuizDarkInk),
                    modifier = Modifier
                        .height(44.dp)
                        .clickable { showFilterMenu = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(filterType, color = QuizDarkInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(10.dp))
                        ChevronDownIcon()
                    }
                }
                DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                    listOf("Semua tipe", "Normal", "Event").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                filterType = option
                                showFilterMenu = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Table
        NeoCard(
            backgroundColor = QuizWhite,
            cornerRadius = 20.dp,
            shadowOffsetY = 4.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .width(680.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text("Nama bank", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                    Text("Tipe", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                    Text("Kategori", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Soal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                    Spacer(modifier = Modifier.weight(1.3f))
                }
                HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(680.dp))

                filteredBanks.forEachIndexed { idx, bank ->
                    Row(
                        modifier = Modifier
                            .width(680.dp)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(bank.name, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1.4f))
                        Box(modifier = Modifier.weight(0.9f)) {
                            StatusPill(
                                text = bank.type,
                                backgroundColor = if (bank.type == "Event") QuizMint else QuizPurpleSoftBg
                            )
                        }
                        Text(bank.category, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(bank.questionCount.toString(), color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(0.7f))
                        Row(
                            modifier = Modifier.weight(1.3f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Pertanyaan",
                                color = QuizPurple,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onOpenQuestions(bank) }
                            )
                            Text(
                                "Edit",
                                color = QuizPurple,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNotify("Edit \"${bank.name}\" (placeholder)") }
                            )
                            Text(
                                "Hapus",
                                color = QuizCoral,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    banks.remove(bank)
                                    onNotify("Bank soal \"${bank.name}\" dihapus (placeholder)")
                                }
                            )
                        }
                    }
                    if (idx < filteredBanks.lastIndex) {
                        HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(680.dp))
                    }
                }
            }
        }
    }

    if (showAddBankDialog) {
        var newName by remember { mutableStateOf("") }
        var newCategory by remember { mutableStateOf("Sains") }
        var newType by remember { mutableStateOf("Normal") }
        AlertDialog(
            onDismissRequest = { showAddBankDialog = false },
            title = { Text("Tambah Bank Soal", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeoTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = "Nama bank soal",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )
                    NeoTextField(
                        value = newCategory,
                        onValueChange = { newCategory = it },
                        placeholder = "Kategori",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Normal", "Event").forEach { t ->
                            StatusPill(
                                text = t,
                                backgroundColor = if (newType == t) QuizYellow else QuizWhite,
                                modifier = Modifier.clickable { newType = t }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = newName.trim()
                    if (clean.isNotEmpty()) {
                        banks.add(QuestionBankItem("b${banks.size + 1}", clean, newType, newCategory.ifBlank { "Umum" }, 0))
                        onNotify("Bank soal \"$clean\" ditambahkan (placeholder)")
                    }
                    showAddBankDialog = false
                }) {
                    Text("Simpan", fontWeight = FontWeight.ExtraBold, color = QuizPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBankDialog = false }) { Text("Batal") }
            }
        )
    }
}

// ---------- Page 15: Pertanyaan ----------
@Composable
private fun AdminQuestionsPage(
    isWide: Boolean,
    bankTitle: String,
    questions: MutableList<QuizQuestion>,
    onNotify: (String) -> Unit
) {
    var editingIndex by remember { mutableIntStateOf(0) }
    val currentTarget = questions.getOrNull(editingIndex)

    var questionDraft by remember(editingIndex, questions.size) {
        mutableStateOf(currentTarget?.question ?: "")
    }
    var optionDrafts by remember(editingIndex, questions.size) {
        mutableStateOf(currentTarget?.options ?: listOf("", "", "", ""))
    }
    var correctIdxDraft by remember(editingIndex, questions.size) {
        mutableIntStateOf(currentTarget?.correctIndex ?: 0)
    }

    val keyColors = listOf(QuizCoral, QuizMint, QuizYellow, QuizPurpleSoftBg)
    val letters = listOf("A", "B", "C", "D")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pertanyaan: $bankTitle",
                color = QuizDarkInk,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(184.dp)) {
                NeoButton(
                    text = "+ Tambah Pertanyaan",
                    onClick = {
                        val added = QuizQuestion(
                            id = "aq${questions.size + 1}",
                            shortTitle = "Pertanyaan baru #${questions.size + 1}",
                            question = "Tulis pertanyaan baru di sini...",
                            options = listOf("Opsi A", "Opsi B", "Opsi C", "Opsi D"),
                            correctIndex = 0
                        )
                        questions.add(added)
                        editingIndex = questions.lastIndex
                        onNotify("Pertanyaan baru ditambahkan ke form edit")
                    },
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val listCard: @Composable (Modifier) -> Unit = { mod ->
            NeoCard(
                modifier = mod,
                backgroundColor = QuizWhite,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Text("Pertanyaan", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.7f))
                        Text("Kunci", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.55f))
                        Spacer(modifier = Modifier.weight(0.85f))
                    }
                    HorizontalDivider(color = QuizDarkInk, thickness = 2.dp)

                    questions.forEachIndexed { idx, q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (idx == editingIndex) QuizCreamBg.copy(alpha = 0.55f) else Color.Transparent)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = q.shortTitle,
                                color = QuizDarkInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1.7f)
                            )
                            Box(modifier = Modifier.weight(0.55f)) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(keyColors.getOrElse(q.correctIndex) { QuizMint })
                                        .border(2.dp, QuizDarkInk, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letters.getOrElse(q.correctIndex) { "A" },
                                        color = QuizDarkInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.weight(0.85f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Edit",
                                    color = QuizPurple,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { editingIndex = idx }
                                )
                                Text(
                                    "Hapus",
                                    color = QuizCoral,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        if (questions.size > 1) {
                                            questions.removeAt(idx)
                                            editingIndex = editingIndex.coerceAtMost(questions.lastIndex)
                                            onNotify("Pertanyaan dihapus (placeholder)")
                                        }
                                    }
                                )
                            }
                        }
                        if (idx < questions.lastIndex) {
                            HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        val editCard: @Composable (Modifier) -> Unit = { mod ->
            NeoCard(
                modifier = mod,
                backgroundColor = QuizWhite,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Edit pertanyaan", color = QuizDarkInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Pertanyaan", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = questionDraft,
                        onValueChange = { questionDraft = it },
                        placeholder = "Tulis pertanyaan...",
                        cornerRadius = 14.dp,
                        shadowOffsetY = 0.dp,
                        singleLine = false,
                        minHeight = 76.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Pilihan jawaban (tandai yang benar)",
                        color = QuizDarkInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    letters.forEachIndexed { optIdx, letter ->
                        val isCorrect = optIdx == correctIdxDraft
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Radio indicator
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, QuizDarkInk, CircleShape)
                                    .clickable { correctIdxDraft = optIdx },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCorrect) {
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .clip(CircleShape)
                                            .background(QuizPurple)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCorrect) QuizMintSoftBg else QuizWhite)
                                    .border(2.dp, QuizDarkInk, RoundedCornerShape(12.dp))
                                    .clickable { correctIdxDraft = optIdx }
                                    .padding(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    text = "$letter  ${optionDrafts.getOrElse(optIdx) { "" }}",
                                    color = QuizDarkInk,
                                    fontSize = 14.sp,
                                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.width(116.dp)) {
                            NeoButton(
                                text = "Simpan",
                                onClick = {
                                    if (editingIndex in questions.indices && questionDraft.isNotBlank()) {
                                        val existing = questions[editingIndex]
                                        questions[editingIndex] = existing.copy(
                                            shortTitle = questionDraft.take(32),
                                            question = questionDraft,
                                            options = optionDrafts,
                                            correctIndex = correctIdxDraft
                                        )
                                        onNotify("Pertanyaan disimpan (placeholder)")
                                    }
                                },
                                containerColor = QuizPurple,
                                contentColor = QuizWhite,
                                cornerRadius = 14.dp,
                                height = 44.dp,
                                shadowOffsetY = 3.dp
                            )
                        }
                        Box(modifier = Modifier.width(96.dp)) {
                            NeoButton(
                                text = "Batal",
                                onClick = {
                                    currentTarget?.let {
                                        questionDraft = it.question
                                        optionDrafts = it.options
                                        correctIdxDraft = it.correctIndex
                                    }
                                },
                                containerColor = QuizWhite,
                                contentColor = QuizDarkInk,
                                cornerRadius = 14.dp,
                                height = 44.dp,
                                shadowOffsetY = 3.dp
                            )
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                listCard(Modifier.weight(1.1f))
                editCard(Modifier.weight(1f))
            }
        } else {
            listCard(Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            editCard(Modifier.fillMaxWidth())
        }
    }
}

// ---------- Page 16: Event ----------
@Composable
private fun AdminEventsPage(
    isWide: Boolean,
    events: MutableList<QuizEvent>,
    banks: List<QuestionBankItem>,
    onNotify: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf("Tech Trivia Cup") }
    var startInput by remember { mutableStateOf("14 Des 2026, 19.00") }
    var durationInput by remember { mutableStateOf("45") }
    var selectedBank by remember { mutableStateOf(banks.lastOrNull()?.name ?: "Tech Trivia") }
    var countInput by remember { mutableStateOf("30") }
    var bankDropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Event", color = QuizDarkInk, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Box(modifier = Modifier.width(148.dp)) {
                NeoButton(
                    text = "+ Buat Event",
                    onClick = {
                        nameInput = ""
                        startInput = "20 Des 2026, 19.00"
                        durationInput = "30"
                        countInput = "20"
                    },
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val tableCard: @Composable (Modifier) -> Unit = { mod ->
            NeoCard(
                modifier = mod,
                backgroundColor = QuizWhite,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier
                            .width(520.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text("Event", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                        Text("Jadwal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("Durasi", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f))
                        Text("Status", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                        Spacer(modifier = Modifier.weight(0.95f))
                    }
                    HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(520.dp))

                    events.forEachIndexed { idx, ev ->
                        Row(
                            modifier = Modifier
                                .width(520.dp)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ev.title, color = QuizDarkInk, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1.3f))
                            Text(ev.scheduleText, color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${ev.durationMinutes} mnt", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f))
                            Box(modifier = Modifier.weight(0.9f)) { EventStatusPill(ev.status) }
                            Row(
                                modifier = Modifier.weight(0.95f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Edit",
                                    color = QuizPurple,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        nameInput = ev.title
                                        startInput = ev.scheduleText
                                        durationInput = ev.durationMinutes.toString()
                                        selectedBank = ev.bankName
                                        countInput = ev.questionCount.toString()
                                    }
                                )
                                Text(
                                    "Hapus",
                                    color = QuizCoral,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        events.remove(ev)
                                        onNotify("Event \"${ev.title}\" dihapus (placeholder)")
                                    }
                                )
                            }
                        }
                        if (idx < events.lastIndex) {
                            HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(520.dp))
                        }
                    }
                }
            }
        }

        val formCard: @Composable (Modifier) -> Unit = { mod ->
            NeoCard(
                modifier = mod,
                backgroundColor = QuizWhite,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Buat event baru", color = QuizDarkInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Nama event", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama event",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text("Mulai", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            NeoTextField(
                                value = startInput,
                                onValueChange = { startInput = it },
                                placeholder = "14 Des 2026, 19.00",
                                cornerRadius = 12.dp,
                                shadowOffsetY = 0.dp,
                                minHeight = 44.dp
                            )
                        }
                        Column(modifier = Modifier.weight(0.8f)) {
                            Text("Durasi (menit)", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            NeoTextField(
                                value = durationInput,
                                onValueChange = { durationInput = it },
                                placeholder = "45",
                                cornerRadius = 12.dp,
                                shadowOffsetY = 0.dp,
                                minHeight = 44.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Bank soal", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = QuizWhite,
                            border = BorderStroke(2.dp, QuizDarkInk),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clickable { bankDropdownOpen = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(selectedBank, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                ChevronDownIcon()
                            }
                        }
                        DropdownMenu(expanded = bankDropdownOpen, onDismissRequest = { bankDropdownOpen = false }) {
                            banks.forEach { bank ->
                                DropdownMenuItem(
                                    text = { Text(bank.name, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        selectedBank = bank.name
                                        bankDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Jumlah soal", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = countInput,
                        onValueChange = { countInput = it },
                        placeholder = "30",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.width(148.dp)) {
                            NeoButton(
                                text = "Simpan Event",
                                onClick = {
                                    val cleanName = nameInput.trim()
                                    if (cleanName.isNotEmpty()) {
                                        val mins = durationInput.toIntOrNull() ?: 30
                                        val qCount = countInput.toIntOrNull() ?: 20
                                        events.add(
                                            QuizEvent(
                                                id = "ev${events.size + 1}",
                                                title = cleanName,
                                                shortTime = startInput,
                                                scheduleText = startInput,
                                                durationText = "$mins menit",
                                                durationMinutes = mins,
                                                questionCount = qCount,
                                                participantCount = 0,
                                                description = "Event kuis dengan bank soal $selectedBank.",
                                                status = EventStatus.UPCOMING,
                                                iconBgColor = QuizSkyBlue,
                                                bankName = selectedBank
                                            )
                                        )
                                        onNotify("Event \"$cleanName\" disimpan (placeholder)")
                                    }
                                },
                                containerColor = QuizPurple,
                                contentColor = QuizWhite,
                                cornerRadius = 14.dp,
                                height = 46.dp,
                                shadowOffsetY = 3.dp
                            )
                        }
                        Box(modifier = Modifier.width(96.dp)) {
                            NeoButton(
                                text = "Batal",
                                onClick = {
                                    nameInput = ""
                                    onNotify("Form dibersihkan")
                                },
                                containerColor = QuizWhite,
                                contentColor = QuizDarkInk,
                                cornerRadius = 14.dp,
                                height = 46.dp,
                                shadowOffsetY = 3.dp
                            )
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                tableCard(Modifier.weight(1.15f))
                formCard(Modifier.weight(1f))
            }
        } else {
            tableCard(Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            formCard(Modifier.fillMaxWidth())
        }
    }
}

// ---------- Page 17: Hasil Event ----------
@Composable
private fun AdminEventResultsPage(
    isWide: Boolean,
    events: List<QuizEvent>,
    onNotify: (String) -> Unit
) {
    var selectedEventTitle by remember { mutableStateOf(events.firstOrNull()?.title ?: "Kuis Kemerdekaan RI") }
    var dropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hasil Event", color = QuizDarkInk, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Box(modifier = Modifier.width(136.dp)) {
                NeoButton(
                    text = "Ekspor CSV",
                    onClick = { onNotify("Ekspor hasil \"$selectedEventTitle\" ke CSV (placeholder)") },
                    containerColor = QuizWhite,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp,
                    leadingIcon = { UploadArrowIcon(QuizDarkInk, Modifier.size(15.dp)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Event", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = QuizWhite,
                border = BorderStroke(2.dp, QuizDarkInk),
                modifier = Modifier
                    .width(260.dp)
                    .height(44.dp)
                    .clickable { dropdownOpen = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(selectedEventTitle, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    ChevronDownIcon()
                }
            }
            DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }) {
                events.forEach { ev ->
                    DropdownMenuItem(
                        text = { Text(ev.title, fontWeight = FontWeight.SemiBold) },
                        onClick = {
                            selectedEventTitle = ev.title
                            dropdownOpen = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AdminStatCard("Peserta", "128", QuizSkyBlue, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Rata-rata skor", "812", QuizMint, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Skor tertinggi", "980", QuizYellow, QuizDarkInk, Modifier.weight(1f))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AdminStatCard("Peserta", "128", QuizSkyBlue, QuizDarkInk, Modifier.weight(1f))
                AdminStatCard("Rata-rata skor", "812", QuizMint, QuizDarkInk, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            AdminStatCard("Skor tertinggi", "980", QuizYellow, QuizDarkInk, Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(18.dp))

        NeoCard(
            backgroundColor = QuizWhite,
            cornerRadius = 20.dp,
            shadowOffsetY = 4.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .width(640.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text("Peringkat", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                    Text("Pemain", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                    Text("Skor", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                    Text("Benar", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                    Text("Waktu", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                }
                HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(640.dp))

                PlaceholderData.leaderboard.forEachIndexed { idx, row ->
                    val rankBg = when (row.rank) {
                        1 -> QuizYellow
                        2 -> QuizSilver
                        3 -> QuizBronze
                        else -> QuizWhite
                    }
                    Row(
                        modifier = Modifier
                            .width(640.dp)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(0.9f)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(rankBg)
                                    .border(2.dp, QuizDarkInk, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(row.rank.toString(), color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Text(row.name, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1.3f))
                        Text(row.score.toString(), color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(0.9f))
                        Text(row.correctSummary, color = QuizDarkInk, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                        Text(row.timeText, color = QuizMutedText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.8f))
                    }
                    if (idx < PlaceholderData.leaderboard.lastIndex) {
                        HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(640.dp))
                    }
                }
            }
        }
    }
}
