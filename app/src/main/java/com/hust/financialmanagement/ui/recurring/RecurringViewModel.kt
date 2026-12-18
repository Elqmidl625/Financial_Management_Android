package com.hust.financialmanagement.ui.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.RecurringTransactionEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.RecurringRepository
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecurringUiState(
    val rules: List<RecurringTransactionEntity> = emptyList(),
    val allCategories: List<CategoryItem> = emptyList(),
    val displayCurrency: Currency = Currency.USD,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val editingRule: RecurringTransactionEntity? = null,
    val showEditorDialog: Boolean = false
)

private data class RecurringDialogState(
    val editingRule: RecurringTransactionEntity? = null,
    val showEditorDialog: Boolean = false
)

class RecurringViewModel(
    private val recurringRepository: RecurringRepository,
    categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _dialog = MutableStateFlow(RecurringDialogState())

    val uiState: StateFlow<RecurringUiState> = combine(
        _dialog,
        recurringRepository.getAllRecurring(),
        categoryRepository.getAllCategoriesCombined(),
        combine(
            userPreferencesRepository.selectedCurrency,
            userPreferencesRepository.dailyReminderEnabled,
            userPreferencesRepository.dailyReminderHour
        ) { c, enabled, hour -> Triple(c, enabled, hour) }
    ) { dialog, rules, categories, (currency, enabled, hour) ->
        RecurringUiState(
            rules = rules,
            allCategories = categories,
            displayCurrency = currency,
            reminderEnabled = enabled,
            reminderHour = hour,
            editingRule = dialog.editingRule,
            showEditorDialog = dialog.showEditorDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecurringUiState()
    )

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDailyReminderEnabled(enabled)
        }
    }

    fun setReminderHour(hour: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setDailyReminderHour(hour)
        }
    }

    fun openAddDialog() {
        _dialog.update { it.copy(editingRule = null, showEditorDialog = true) }
    }

    fun openEditDialog(rule: RecurringTransactionEntity) {
        _dialog.update { it.copy(editingRule = rule, showEditorDialog = true) }
    }

    fun dismissDialog() {
        _dialog.update { it.copy(editingRule = null, showEditorDialog = false) }
    }

    fun toggleRuleActive(rule: RecurringTransactionEntity, active: Boolean) {
        viewModelScope.launch {
            recurringRepository.updateRecurring(rule.copy(isActive = active))
        }
    }

    fun saveRule(
        categoryName: String,
        amount: Double,
        note: String,
        isExpense: Boolean,
        dayOfMonth: Int
    ) {
        if (categoryName.isBlank() || amount <= 0.0) return
        val editing = _dialog.value.editingRule
        val currencyCode = editing?.currencyCode ?: uiState.value.displayCurrency.code
        val safeDay = dayOfMonth.coerceIn(1, 28)

        viewModelScope.launch {
            if (editing == null) {
                recurringRepository.addRecurring(
                    RecurringTransactionEntity(
                        categoryName = categoryName,
                        amount = amount,
                        currencyCode = currencyCode,
                        note = note.trim(),
                        isExpense = isExpense,
                        dayOfMonth = safeDay,
                        isActive = true
                    )
                )
            } else {
                recurringRepository.updateRecurring(
                    editing.copy(
                        categoryName = categoryName,
                        amount = amount,
                        note = note.trim(),
                        isExpense = isExpense,
                        dayOfMonth = safeDay
                    )
                )
            }
            dismissDialog()
        }
    }

    fun deleteRule(rule: RecurringTransactionEntity) {
        viewModelScope.launch {
            recurringRepository.deleteRecurring(rule)
        }
    }

    fun processDueNow(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val count = recurringRepository.processDueRecurringTransactions()
            onDone(count)
        }
    }
}
