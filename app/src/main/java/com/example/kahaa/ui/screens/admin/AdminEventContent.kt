package com.example.kahaa.ui.screens.admin

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.core.util.DateTimeHelper
import com.example.kahaa.domain.model.QuizEvent
import com.example.kahaa.ui.components.ChevronDownIcon
import com.example.kahaa.ui.components.DomainEventStatusPill
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoEmptyCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoLoadingCard
import com.example.kahaa.ui.components.NeoTextField
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizDivider
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.admin.AdminEventUiState
import com.example.kahaa.ui.viewmodel.admin.AdminEventViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun AdminEventsContent(
    isWide: Boolean,
    uiState: AdminEventUiState,
    viewModel: AdminEventViewModel
) {
    val context = LocalContext.current
    var bankDropdownOpen by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<QuizEvent?>(null) }

    LaunchedEffect(Unit) {
        if (uiState.startDateDraft.isBlank() && uiState.endDateDraft.isBlank()) {
            viewModel.startCreateEventForm()
        }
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
            Text(
                text = "Event",
                color = QuizDarkInk,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Box(modifier = Modifier.width(148.dp)) {
                NeoButton(
                    text = "+ Buat Event",
                    onClick = { viewModel.startCreateEventForm() },
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.errorMessage != null) {
            NeoErrorBanner(
                message = uiState.errorMessage,
                onRetry = { viewModel.refreshAll() }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        val tableCard: @Composable (Modifier) -> Unit = { mod ->
            when {
                uiState.isLoading -> NeoLoadingCard("Memuat daftar event...", modifier = mod)
                uiState.events.isEmpty() -> NeoEmptyCard(
                    title = "Belum ada event",
                    subtitle = "Gunakan formulir di samping/bawah untuk membuat event baru.",
                    modifier = mod
                )
                else -> NeoCard(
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
                                .width(660.dp)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("Event", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                            Text("Bank Soal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                            Text("Jadwal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                            Text("Status", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                            Spacer(modifier = Modifier.weight(0.9f))
                        }
                        HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(660.dp))

                        uiState.events.forEachIndexed { idx, ev ->
                            Row(
                                modifier = Modifier
                                    .width(660.dp)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = ev.eventName,
                                        color = QuizDarkInk,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${ev.questionCount} soal",
                                        color = QuizMutedText,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = ev.bankName,
                                    color = QuizDarkInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .padding(end = 8.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = "Mulai: ${DateTimeHelper.formatReadableDateTime(ev.startDate)}",
                                        color = QuizDarkInk,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Selesai: ${DateTimeHelper.formatReadableDateTime(ev.endDate)}",
                                        color = QuizMutedText,
                                        fontSize = 11.sp
                                    )
                                }
                                Box(modifier = Modifier.weight(0.8f)) {
                                    DomainEventStatusPill(ev.status)
                                }
                                Row(
                                    modifier = Modifier.weight(0.9f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Edit",
                                        color = QuizPurple,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.selectEventForEdit(ev) }
                                    )
                                    Text(
                                        text = "Hapus",
                                        color = QuizCoral,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { deleteCandidate = ev }
                                    )
                                }
                            }
                            if (idx < uiState.events.lastIndex) {
                                HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(660.dp))
                            }
                        }
                    }
                }
            }
        }

        val formCard: @Composable (Modifier) -> Unit = { mod ->
            val selectedBank = uiState.banks.firstOrNull { it.id == uiState.selectedBankIdDraft }
            NeoCard(
                modifier = mod,
                backgroundColor = QuizWhite,
                cornerRadius = 20.dp,
                shadowOffsetY = 4.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (uiState.editingEventId == null) "Buat Event Baru" else "Edit Event",
                        color = QuizDarkInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (uiState.formError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        NeoErrorBanner(message = uiState.formError)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Nama Event *", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.eventNameDraft,
                        onValueChange = { viewModel.updateDraft(eventName = it) },
                        placeholder = "Contoh: Kuis Kemerdekaan",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Deskripsi Event", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.descriptionDraft,
                        onValueChange = { viewModel.updateDraft(description = it) },
                        placeholder = "Deskripsi singkat event...",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        singleLine = false,
                        minHeight = 72.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DateTimeInputField(
                        label = "Tanggal & Waktu Mulai * (YYYY-MM-DD HH:mm)",
                        value = uiState.startDateDraft,
                        onValueChange = { viewModel.updateDraft(startDate = it) },
                        onPickClick = {
                            pickDateTime(context, uiState.startDateDraft) { picked ->
                                viewModel.updateDraft(startDate = picked)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DateTimeInputField(
                        label = "Tanggal & Waktu Berakhir * (YYYY-MM-DD HH:mm)",
                        value = uiState.endDateDraft,
                        onValueChange = { viewModel.updateDraft(endDate = it) },
                        onPickClick = {
                            pickDateTime(context, uiState.endDateDraft) { picked ->
                                viewModel.updateDraft(endDate = picked)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Bank Soal *", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                Text(
                                    text = selectedBank?.let { "${it.bankName} (${it.questionCount} soal)" }
                                        ?: "Pilih bank soal...",
                                    color = QuizDarkInk,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                ChevronDownIcon()
                            }
                        }
                        DropdownMenu(expanded = bankDropdownOpen, onDismissRequest = { bankDropdownOpen = false }) {
                            uiState.banks.forEach { bank ->
                                DropdownMenuItem(
                                    text = { Text("${bank.bankName} (${bank.questionCount} soal)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        viewModel.updateDraft(bankId = bank.id)
                                        bankDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.width(152.dp)) {
                            NeoButton(
                                text = if (uiState.isSaving) "Menyimpan..." else if (uiState.editingEventId == null) "Simpan Event" else "Perbarui Event",
                                onClick = { viewModel.saveEvent() },
                                enabled = !uiState.isSaving,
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
                                onClick = { viewModel.startCreateEventForm() },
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

    deleteCandidate?.let { ev ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Hapus Event?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Event \"${ev.eventName}\" beserta seluruh data leaderboard-nya akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteEvent(ev.id)
                    deleteCandidate = null
                }) {
                    Text("Hapus", fontWeight = FontWeight.ExtraBold, color = QuizCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Batal", color = QuizMutedText)
                }
            }
        )
    }
}

@Composable
private fun DateTimeInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onPickClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = QuizDarkInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(
            text = "Pilih Tgl/Jam",
            backgroundColor = QuizPurpleSoftBg,
            modifier = Modifier.clickable(onClick = onPickClick)
        )
    }
    Spacer(modifier = Modifier.height(6.dp))
    NeoTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = "2026-12-20 19:00",
        cornerRadius = 12.dp,
        shadowOffsetY = 0.dp,
        minHeight = 44.dp
    )
}

private fun pickDateTime(
    context: Context,
    initialRaw: String,
    onPicked: (String) -> Unit
) {
    val calendar = Calendar.getInstance()
    DateTimeHelper.parseToMillis(initialRaw)?.let { calendar.timeInMillis = it }

    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    val formatted = String.format(
                        Locale.US,
                        "%04d-%02d-%02d %02d:%02d",
                        year,
                        month + 1,
                        dayOfMonth,
                        hourOfDay,
                        minute
                    )
                    onPicked(formatted)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
