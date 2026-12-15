package com.example.kahaa.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kahaa.core.result.AppResult
import com.example.kahaa.data.repository.AdminRepository
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.Question
import com.example.kahaa.domain.model.QuestionBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminBankUiState(
    val banks: List<QuestionBank> = emptyList(),
    val searchQuery: String = "",
    val isLoadingBanks: Boolean = false,
    val banksError: String? = null,
    val selectedBank: QuestionBank? = null,
    val questions: List<Question> = emptyList(),
    val isLoadingQuestions: Boolean = false,
    val questionsError: String? = null,
    val editingQuestionId: String? = null,
    val categoryDraft: String = "",
    val questionDraft: String = "",
    val optionADraft: String = "",
    val optionBDraft: String = "",
    val optionCDraft: String = "",
    val optionDDraft: String = "",
    val correctAnswerDraft: AnswerKey = AnswerKey.A,
    val questionFormError: String? = null,
    val isSavingQuestion: Boolean = false,
    val isImportingJson: Boolean = false,
    val importError: String? = null,
    val statusMessage: String? = null
) {
    val filteredBanks: List<QuestionBank>
        get() = if (searchQuery.isBlank()) {
            banks
        } else {
            banks.filter {
                it.bankName.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
            }
        }
}

/**
 * ViewModel milik Person 3 (Admin Panel) untuk Bank Soal, Import & Template JSON,
 * serta CRUD Pertanyaan di dalam Bank Soal.
 */
class AdminBankViewModel(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminBankUiState())
    val uiState: StateFlow<AdminBankUiState> = _uiState.asStateFlow()

    init {
        loadBanks()
    }

    fun loadBanks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBanks = true, banksError = null) }
            when (val result = adminRepository.getQuestionBanks()) {
                is AppResult.Success -> {
                    val currentSelectedId = _uiState.value.selectedBank?.id
                    val updatedSelected = result.data.firstOrNull { it.id == currentSelectedId }
                    _uiState.update {
                        it.copy(
                            banks = result.data,
                            selectedBank = updatedSelected,
                            isLoadingBanks = false,
                            banksError = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoadingBanks = false, banksError = result.message) }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun createBank(bankName: String, description: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            when (val result = adminRepository.createQuestionBank(bankName, description)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            statusMessage = "Bank soal \"${result.data.bankName}\" berhasil dibuat.",
                            banksError = null
                        )
                    }
                    loadBanks()
                    onComplete(true)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(banksError = result.message) }
                    onComplete(false)
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun updateBank(bankId: String, bankName: String, description: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            when (val result = adminRepository.updateQuestionBank(bankId, bankName, description)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            statusMessage = "Bank soal \"${result.data.bankName}\" diperbarui.",
                            banksError = null
                        )
                    }
                    loadBanks()
                    onComplete(true)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(banksError = result.message) }
                    onComplete(false)
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteBank(bankId: String) {
        viewModelScope.launch {
            when (val result = adminRepository.deleteQuestionBank(bankId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            statusMessage = "Bank soal berhasil dihapus.",
                            banksError = null
                        )
                    }
                    loadBanks()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(banksError = result.message) }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun openBankQuestions(bank: QuestionBank) {
        _uiState.update {
            it.copy(
                selectedBank = bank,
                questions = emptyList(),
                questionsError = null,
                questionFormError = null
            )
        }
        startNewQuestionForm()
        loadQuestionsForBank(bank.id)
    }

    fun closeBankQuestions() {
        _uiState.update {
            it.copy(
                selectedBank = null,
                questions = emptyList(),
                questionsError = null,
                questionFormError = null
            )
        }
    }

    fun loadQuestionsForBank(bankId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingQuestions = true, questionsError = null) }
            when (val result = adminRepository.getQuestionsByBank(bankId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            questions = result.data,
                            isLoadingQuestions = false,
                            questionsError = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingQuestions = false, questionsError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun selectQuestionForEdit(question: Question) {
        _uiState.update {
            it.copy(
                editingQuestionId = question.id,
                categoryDraft = question.category,
                questionDraft = question.question,
                optionADraft = question.optionA,
                optionBDraft = question.optionB,
                optionCDraft = question.optionC,
                optionDDraft = question.optionD,
                correctAnswerDraft = question.correctAnswer,
                questionFormError = null
            )
        }
    }

    fun startNewQuestionForm() {
        _uiState.update {
            it.copy(
                editingQuestionId = null,
                categoryDraft = "",
                questionDraft = "",
                optionADraft = "",
                optionBDraft = "",
                optionCDraft = "",
                optionDDraft = "",
                correctAnswerDraft = AnswerKey.A,
                questionFormError = null
            )
        }
    }

    fun updateQuestionDraft(
        category: String = _uiState.value.categoryDraft,
        question: String = _uiState.value.questionDraft,
        optionA: String = _uiState.value.optionADraft,
        optionB: String = _uiState.value.optionBDraft,
        optionC: String = _uiState.value.optionCDraft,
        optionD: String = _uiState.value.optionDDraft,
        correctAnswer: AnswerKey = _uiState.value.correctAnswerDraft
    ) {
        _uiState.update {
            it.copy(
                categoryDraft = category,
                questionDraft = question,
                optionADraft = optionA,
                optionBDraft = optionB,
                optionCDraft = optionC,
                optionDDraft = optionD,
                correctAnswerDraft = correctAnswer,
                questionFormError = null
            )
        }
    }

    fun saveQuestion() {
        val state = _uiState.value
        val bank = state.selectedBank ?: return
        if (state.isSavingQuestion) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuestion = true, questionFormError = null) }
            val result = if (state.editingQuestionId == null) {
                adminRepository.createQuestion(
                    bankId = bank.id,
                    category = state.categoryDraft,
                    question = state.questionDraft,
                    optionA = state.optionADraft,
                    optionB = state.optionBDraft,
                    optionC = state.optionCDraft,
                    optionD = state.optionDDraft,
                    correctAnswer = state.correctAnswerDraft
                )
            } else {
                adminRepository.updateQuestion(
                    questionId = state.editingQuestionId,
                    category = state.categoryDraft,
                    question = state.questionDraft,
                    optionA = state.optionADraft,
                    optionB = state.optionBDraft,
                    optionC = state.optionCDraft,
                    optionD = state.optionDDraft,
                    correctAnswer = state.correctAnswerDraft
                )
            }

            when (result) {
                is AppResult.Success -> {
                    val actionLabel = if (state.editingQuestionId == null) "ditambahkan" else "diperbarui"
                    _uiState.update {
                        it.copy(
                            isSavingQuestion = false,
                            questionFormError = null,
                            statusMessage = "Pertanyaan berhasil $actionLabel."
                        )
                    }
                    startNewQuestionForm()
                    loadQuestionsForBank(bank.id)
                    loadBanks()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSavingQuestion = false, questionFormError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun deleteQuestion(questionId: String) {
        val bank = _uiState.value.selectedBank ?: return
        viewModelScope.launch {
            when (val result = adminRepository.deleteQuestion(questionId)) {
                is AppResult.Success -> {
                    if (_uiState.value.editingQuestionId == questionId) {
                        startNewQuestionForm()
                    }
                    _uiState.update {
                        it.copy(
                            statusMessage = "Pertanyaan berhasil dihapus.",
                            questionsError = null
                        )
                    }
                    loadQuestionsForBank(bank.id)
                    loadBanks()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(questionsError = result.message) }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun getJsonTemplateContent(): String = adminRepository.buildJsonTemplate()

    fun importQuestionsFromJson(bankId: String, jsonContent: String, onSuccess: () -> Unit = {}) {
        if (_uiState.value.isImportingJson) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingJson = true, importError = null) }
            when (val result = adminRepository.importQuestionsFromJson(bankId, jsonContent)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isImportingJson = false,
                            importError = null,
                            statusMessage = "Berhasil mengunggah ${result.data.importedCount} pertanyaan dari JSON."
                        )
                    }
                    loadBanks()
                    if (_uiState.value.selectedBank?.id == bankId) {
                        loadQuestionsForBank(bankId)
                    }
                    onSuccess()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isImportingJson = false, importError = result.message)
                    }
                }
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearImportError() {
        _uiState.update { it.copy(importError = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, banksError = null, questionsError = null) }
    }
}
