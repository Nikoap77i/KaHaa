package com.example.kahaa.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import com.example.kahaa.ui.components.BackChevronIcon
import com.example.kahaa.ui.components.ChevronDownIcon
import com.example.kahaa.ui.components.NeoButton
import com.example.kahaa.ui.components.NeoCard
import com.example.kahaa.ui.components.NeoEmptyCard
import com.example.kahaa.ui.components.NeoErrorBanner
import com.example.kahaa.ui.components.NeoIconBox
import com.example.kahaa.ui.components.NeoLoadingCard
import com.example.kahaa.ui.components.NeoSquareIconButton
import com.example.kahaa.ui.components.NeoTextField
import com.example.kahaa.ui.components.StatusPill
import com.example.kahaa.ui.components.UploadArrowIcon
import com.example.kahaa.ui.theme.QuizCoral
import com.example.kahaa.ui.theme.QuizCreamBg
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizDivider
import com.example.kahaa.ui.theme.QuizMint
import com.example.kahaa.ui.theme.QuizMintSoftBg
import com.example.kahaa.ui.theme.QuizMutedText
import com.example.kahaa.ui.theme.QuizPurple
import com.example.kahaa.ui.theme.QuizPurpleSoftBg
import com.example.kahaa.ui.theme.QuizWhite
import com.example.kahaa.ui.theme.QuizYellow
import com.example.kahaa.ui.viewmodel.admin.AdminBankUiState
import com.example.kahaa.ui.viewmodel.admin.AdminBankViewModel
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminQuestionBanksContent(
    uiState: AdminBankUiState,
    viewModel: AdminBankViewModel,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var showBankDialog by remember { mutableStateOf(false) }
    var editingBank by remember { mutableStateOf<QuestionBank?>(null) }
    var deleteCandidate by remember { mutableStateOf<QuestionBank?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var selectedImportBankId by remember(uiState.banks) {
        mutableStateOf(uiState.banks.firstOrNull()?.id ?: "")
    }

    val templateSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.getJsonTemplateContent().toByteArray(StandardCharsets.UTF_8))
                }
                onNotify("Template JSON berhasil disimpan.")
            } catch (e: Exception) {
                onNotify("Gagal menyimpan template JSON: ${e.message ?: "error"}")
            }
        }
    }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader(StandardCharsets.UTF_8)?.use {
                    it.readText()
                } ?: ""
                viewModel.importQuestionsFromJson(selectedImportBankId, content) {
                    showImportDialog = false
                }
            } catch (e: Exception) {
                onNotify("Gagal membaca file JSON: ${e.message ?: "error"}")
            }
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
                text = "Bank Soal",
                color = QuizDarkInk,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.width(156.dp)) {
                    NeoButton(
                        text = "Template JSON",
                        onClick = { templateSaverLauncher.launch("template_bank_soal_kahaa.json") },
                        containerColor = QuizWhite,
                        contentColor = QuizDarkInk,
                        cornerRadius = 14.dp,
                        height = 42.dp,
                        shadowOffsetY = 3.dp
                    )
                }
                Box(modifier = Modifier.width(140.dp)) {
                    NeoButton(
                        text = "Import JSON",
                        onClick = {
                            viewModel.clearImportError()
                            if (selectedImportBankId.isBlank()) {
                                selectedImportBankId = uiState.banks.firstOrNull()?.id ?: ""
                            }
                            showImportDialog = true
                        },
                        containerColor = QuizMintSoftBg,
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
                        onClick = {
                            editingBank = null
                            showBankDialog = true
                        },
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

        if (uiState.banksError != null) {
            NeoErrorBanner(
                message = uiState.banksError,
                onRetry = { viewModel.loadBanks() }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Dashed JSON Upload Dropzone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(QuizPurpleSoftBg)
                .clickable {
                    viewModel.clearImportError()
                    if (selectedImportBankId.isBlank()) {
                        selectedImportBankId = uiState.banks.firstOrNull()?.id ?: ""
                    }
                    showImportDialog = true
                }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Upload blueprint JSON ke Bank Soal",
                        color = QuizDarkInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Format JSON (category, question, options A-D, correctAnswer). Impor bersifat transaksional.",
                        color = QuizMutedText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        NeoTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = "Cari nama atau deskripsi bank soal...",
            cornerRadius = 14.dp,
            shadowOffsetY = 0.dp,
            minHeight = 44.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoadingBanks -> NeoLoadingCard("Memuat daftar bank soal...")
            uiState.filteredBanks.isEmpty() -> NeoEmptyCard(
                title = "Belum ada bank soal",
                subtitle = if (uiState.searchQuery.isBlank()) {
                    "Buat bank soal pertama Anda atau impor soal melalui file JSON."
                } else {
                    "Tidak ada bank soal yang cocok dengan pencarian \"${uiState.searchQuery}\"."
                },
                actionLabel = "+ Tambah Bank Soal",
                onAction = {
                    editingBank = null
                    showBankDialog = true
                }
            )
            else -> {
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
                                .width(700.dp)
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Text("Nama Bank", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                            Text("Deskripsi", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.6f))
                            Text("Soal", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                            Spacer(modifier = Modifier.weight(1.4f))
                        }
                        HorizontalDivider(color = QuizDarkInk, thickness = 2.dp, modifier = Modifier.width(700.dp))

                        uiState.filteredBanks.forEachIndexed { idx, bank ->
                            Row(
                                modifier = Modifier
                                    .width(700.dp)
                                    .clickable { viewModel.openBankQuestions(bank) }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bank.bankName,
                                    color = QuizDarkInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1.3f)
                                )
                                Text(
                                    text = bank.description.ifBlank { "-" },
                                    color = QuizMutedText,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1.6f)
                                        .padding(end = 10.dp)
                                )
                                Box(modifier = Modifier.weight(0.6f)) {
                                    StatusPill(
                                        text = "${bank.questionCount}",
                                        backgroundColor = if (bank.questionCount > 0) QuizMintSoftBg else QuizYellow
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(1.4f),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Pertanyaan",
                                        color = QuizPurple,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.openBankQuestions(bank) }
                                    )
                                    Text(
                                        text = "Edit",
                                        color = QuizPurple,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            editingBank = bank
                                            showBankDialog = true
                                        }
                                    )
                                    Text(
                                        text = "Hapus",
                                        color = QuizCoral,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { deleteCandidate = bank }
                                    )
                                }
                            }
                            if (idx < uiState.filteredBanks.lastIndex) {
                                HorizontalDivider(color = QuizDivider, thickness = 1.dp, modifier = Modifier.width(700.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Create / Edit Bank Soal Dialog
    if (showBankDialog) {
        val target = editingBank
        var nameInput by remember(target) { mutableStateOf(target?.bankName ?: "") }
        var descInput by remember(target) { mutableStateOf(target?.description ?: "") }
        var localError by remember(target) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showBankDialog = false },
            title = {
                Text(
                    text = if (target == null) "Tambah Bank Soal" else "Edit Bank Soal",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (localError != null) {
                        NeoErrorBanner(message = localError!!)
                    }
                    Text("Nama Bank Soal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuizDarkInk)
                    NeoTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            localError = null
                        },
                        placeholder = "Contoh: Bank Soal Sains",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )
                    Text("Deskripsi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuizDarkInk)
                    NeoTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        placeholder = "Deskripsi bank soal...",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        singleLine = false,
                        minHeight = 74.dp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (nameInput.trim().isEmpty()) {
                        localError = "Nama bank soal wajib diisi."
                        return@TextButton
                    }
                    if (target == null) {
                        viewModel.createBank(nameInput, descInput) { success ->
                            if (success) showBankDialog = false
                        }
                    } else {
                        viewModel.updateBank(target.id, nameInput, descInput) { success ->
                            if (success) showBankDialog = false
                        }
                    }
                }) {
                    Text("Simpan", fontWeight = FontWeight.ExtraBold, color = QuizPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBankDialog = false }) {
                    Text("Batal", color = QuizMutedText)
                }
            }
        )
    }

    // Delete Bank Confirmation
    deleteCandidate?.let { bank ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Hapus Bank Soal?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("Bank soal \"${bank.bankName}\" beserta ${bank.questionCount} pertanyaannya akan dihapus permanen.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBank(bank.id)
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

    // Import JSON Dialog
    if (showImportDialog) {
        var bankDropdownOpen by remember { mutableStateOf(false) }
        val selectedBankObj = uiState.banks.firstOrNull { it.id == selectedImportBankId }

        AlertDialog(
            onDismissRequest = { if (!uiState.isImportingJson) showImportDialog = false },
            title = { Text("Import Soal dari JSON", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Pilih bank soal tujuan lalu pilih file .json sesuai blueprint.",
                        fontSize = 13.sp,
                        color = QuizMutedText
                    )
                    Text("Bank Soal Tujuan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuizDarkInk)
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
                                    text = selectedBankObj?.bankName ?: "Pilih bank soal",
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
                                    text = { Text("${bank.bankName} (${bank.questionCount} soal)") },
                                    onClick = {
                                        selectedImportBankId = bank.id
                                        bankDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    if (uiState.importError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            NeoErrorBanner(message = uiState.importError)
                        }
                    }

                    NeoButton(
                        text = if (uiState.isImportingJson) "Mengimpor..." else "Pilih File JSON",
                        onClick = {
                            if (selectedImportBankId.isBlank()) {
                                onNotify("Buat atau pilih bank soal terlebih dahulu.")
                            } else {
                                jsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                        },
                        enabled = !uiState.isImportingJson && uiState.banks.isNotEmpty(),
                        containerColor = QuizPurple,
                        contentColor = QuizWhite,
                        cornerRadius = 14.dp,
                        height = 46.dp,
                        shadowOffsetY = 3.dp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { templateSaverLauncher.launch("template_bank_soal_kahaa.json") },
                    enabled = !uiState.isImportingJson
                ) {
                    Text("Download Template", color = QuizPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    enabled = !uiState.isImportingJson
                ) {
                    Text("Tutup", color = QuizMutedText)
                }
            }
        )
    }
}

@Composable
fun AdminQuestionsContent(
    isWide: Boolean,
    bank: QuestionBank,
    uiState: AdminBankUiState,
    viewModel: AdminBankViewModel
) {
    val keyColors = listOf(QuizCoral, QuizMint, QuizYellow, QuizPurpleSoftBg)
    var deleteCandidate by remember { mutableStateOf<Question?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoSquareIconButton(onClick = { viewModel.closeBankQuestions() }) {
                    BackChevronIcon()
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = bank.bankName,
                        color = QuizDarkInk,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${uiState.questions.size} pertanyaan tersimpan",
                        color = QuizMutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.width(178.dp)) {
                NeoButton(
                    text = "+ Pertanyaan Baru",
                    onClick = { viewModel.startNewQuestionForm() },
                    containerColor = QuizYellow,
                    contentColor = QuizDarkInk,
                    cornerRadius = 14.dp,
                    height = 42.dp,
                    shadowOffsetY = 3.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.questionsError != null) {
            NeoErrorBanner(
                message = uiState.questionsError,
                onRetry = { viewModel.loadQuestionsForBank(bank.id) }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        val listCard: @Composable (Modifier) -> Unit = { mod ->
            when {
                uiState.isLoadingQuestions -> NeoLoadingCard("Memuat pertanyaan...", modifier = mod)
                uiState.questions.isEmpty() -> NeoEmptyCard(
                    title = "Bank soal masih kosong",
                    subtitle = "Tambahkan pertanyaan melalui form di samping/bawah atau impor melalui file JSON.",
                    modifier = mod
                )
                else -> NeoCard(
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
                            Text("Pertanyaan", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f))
                            Text("Kunci", color = QuizMutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                            Spacer(modifier = Modifier.weight(0.85f))
                        }
                        HorizontalDivider(color = QuizDarkInk, thickness = 2.dp)

                        uiState.questions.forEachIndexed { idx, q ->
                            val isSelected = q.id == uiState.editingQuestionId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) QuizCreamBg.copy(alpha = 0.65f) else Color.Transparent)
                                    .clickable { viewModel.selectQuestionForEdit(q) }
                                    .padding(horizontal = 18.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1.8f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = q.category,
                                        color = QuizPurple,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = q.question,
                                        color = QuizDarkInk,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(modifier = Modifier.weight(0.5f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(keyColors.getOrElse(q.correctIndex) { QuizMint })
                                            .border(2.dp, QuizDarkInk, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = q.correctAnswer.name,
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
                                        text = "Edit",
                                        color = QuizPurple,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.selectQuestionForEdit(q) }
                                    )
                                    Text(
                                        text = "Hapus",
                                        color = QuizCoral,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { deleteCandidate = q }
                                    )
                                }
                            }
                            if (idx < uiState.questions.lastIndex) {
                                HorizontalDivider(color = QuizDivider, thickness = 1.dp)
                            }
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
                    Text(
                        text = if (uiState.editingQuestionId == null) "Tambah Pertanyaan" else "Edit Pertanyaan",
                        color = QuizDarkInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (uiState.questionFormError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        NeoErrorBanner(message = uiState.questionFormError)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Kategori", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.categoryDraft,
                        onValueChange = { viewModel.updateQuestionDraft(category = it) },
                        placeholder = "Contoh: Sejarah / Budaya / Sains",
                        cornerRadius = 12.dp,
                        shadowOffsetY = 0.dp,
                        minHeight = 44.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Pertanyaan", color = QuizDarkInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    NeoTextField(
                        value = uiState.questionDraft,
                        onValueChange = { viewModel.updateQuestionDraft(question = it) },
                        placeholder = "Tulis pertanyaan lengkap...",
                        cornerRadius = 14.dp,
                        shadowOffsetY = 0.dp,
                        singleLine = false,
                        minHeight = 82.dp
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Pilihan Jawaban (klik lingkaran untuk tandai jawaban benar)",
                        color = QuizDarkInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val optionDrafts = listOf(
                        AnswerKey.A to uiState.optionADraft,
                        AnswerKey.B to uiState.optionBDraft,
                        AnswerKey.C to uiState.optionCDraft,
                        AnswerKey.D to uiState.optionDDraft
                    )

                    optionDrafts.forEach { (key, value) ->
                        val isCorrect = uiState.correctAnswerDraft == key
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (isCorrect) QuizMint else QuizWhite)
                                    .border(2.dp, QuizDarkInk, CircleShape)
                                    .clickable { viewModel.updateQuestionDraft(correctAnswer = key) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key.name,
                                    color = QuizDarkInk,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            NeoTextField(
                                value = value,
                                onValueChange = { newText ->
                                    when (key) {
                                        AnswerKey.A -> viewModel.updateQuestionDraft(optionA = newText)
                                        AnswerKey.B -> viewModel.updateQuestionDraft(optionB = newText)
                                        AnswerKey.C -> viewModel.updateQuestionDraft(optionC = newText)
                                        AnswerKey.D -> viewModel.updateQuestionDraft(optionD = newText)
                                    }
                                },
                                placeholder = "Opsi ${key.name}",
                                cornerRadius = 12.dp,
                                shadowOffsetY = 0.dp,
                                minHeight = 44.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.width(126.dp)) {
                            NeoButton(
                                text = if (uiState.isSavingQuestion) "Menyimpan..." else "Simpan",
                                onClick = { viewModel.saveQuestion() },
                                enabled = !uiState.isSavingQuestion,
                                containerColor = QuizPurple,
                                contentColor = QuizWhite,
                                cornerRadius = 14.dp,
                                height = 44.dp,
                                shadowOffsetY = 3.dp
                            )
                        }
                        Box(modifier = Modifier.width(104.dp)) {
                            NeoButton(
                                text = "Reset",
                                onClick = { viewModel.startNewQuestionForm() },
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
                formCard(Modifier.weight(1f))
            }
        } else {
            listCard(Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            formCard(Modifier.fillMaxWidth())
        }
    }

    deleteCandidate?.let { q ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Hapus Pertanyaan?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Pertanyaan \"${q.question.take(80)}\" akan dihapus dari bank soal ini.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteQuestion(q.id)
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
