package com.hust.financialmanagement.ui.input

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.BudgetEntity
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.BudgetRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.ExchangeRateRepository
import com.hust.financialmanagement.data.repository.TransactionRepository
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.util.CalendarHelper
import com.hust.financialmanagement.util.CurrencyConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class InputBudgetAlert(
    val categoryName: String,
    val projectedPercent: Int,
    val limitAmount: Double,
    val overByAmount: Double,
    val isOverBudget: Boolean
)

data class InputUiState(
    val editingTransactionId: Long? = null,
    val isExpense: Boolean = true,
    val date: LocalDate = LocalDate.now(),
    val rawAmountDigits: String = "",
    val note: String = "",
    val selectedCategoryName: String? = null,
    val activeCurrency: Currency = Currency.USD,
    val categories: List<CategoryItem> = emptyList(),
    val budgetAlert: InputBudgetAlert? = null,
    val showValidationDialog: Boolean = false,
    val saveSuccessCount: Int = 0
) {
    val isEditMode: Boolean get() = editingTransactionId != null
}

private data class InputDraft(
    val editingTransactionId: Long? = null,
    val isExpense: Boolean = true,
    val date: LocalDate = LocalDate.now(),
    val rawAmountDigits: String = "",
    val note: String = "",
    val selectedCategoryName: String? = null,
    val editingCurrencyCode: String? = null,
    val showValidationDialog: Boolean = false,
    val saveSuccessCount: Int = 0
)

class InputViewModel(
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    budgetRepository: BudgetRepository? = null,
    exchangeRateRepository: ExchangeRateRepository? = null
) : ViewModel() {

    private val _draft = MutableStateFlow(InputDraft())
    private var loadedTransactionId: Long? = null
    private var appliedInitialDateMillis: Long? = null

    private val budgetsFlow = budgetRepository?.getAllBudgets()
        ?: MutableStateFlow<List<BudgetEntity>>(emptyList())
    private val ratesFlow = exchangeRateRepository?.ratesFromUsd
        ?: MutableStateFlow(Currency.fallbackRatesMap())

    val uiState: StateFlow<InputUiState> = combine(
        _draft,
        categoryRepository.getAllCategories(isIncome = false),
        categoryRepository.getAllCategories(isIncome = true),
        userPreferencesRepository.selectedCurrency,
        combine(
            budgetsFlow,
            transactionRepository.getAllTransactions(),
            ratesFlow
        ) { budgets, txs, rates -> Triple(budgets, txs, rates) }
    ) { draft, expenseCategories, incomeCategories, prefCurrency, (budgets, allTxs, rates) ->
        val categories = if (draft.isExpense) expenseCategories else incomeCategories
        val currency = draft.editingCurrencyCode?.let { Currency.fromCode(it) } ?: prefCurrency
        val budgetAlert = computeBudgetAlert(draft, currency, budgets, allTxs, rates)
        InputUiState(
            editingTransactionId = draft.editingTransactionId,
            isExpense = draft.isExpense,
            date = draft.date,
            rawAmountDigits = draft.rawAmountDigits,
            note = draft.note,
            selectedCategoryName = draft.selectedCategoryName,
            activeCurrency = currency,
            categories = categories,
            budgetAlert = budgetAlert,
            showValidationDialog = draft.showValidationDialog,
            saveSuccessCount = draft.saveSuccessCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InputUiState()
    )

    private fun computeBudgetAlert(
        draft: InputDraft,
        currency: Currency,
        budgets: List<BudgetEntity>,
        allTxs: List<TransactionEntity>,
        rates: Map<String, Double>
    ): InputBudgetAlert? {
        if (!draft.isExpense) return null
        val catName = draft.selectedCategoryName ?: return null
        val entered = draft.rawAmountDigits.toDoubleOrNull() ?: return null
        if (entered <= 0.0) return null

        val budget = budgets.firstOrNull { it.categoryName.equals(catName, ignoreCase = true) }
            ?: return null
        val limitInActive = CurrencyConverter.convert(
            amount = budget.monthlyLimit,
            fromCode = budget.currencyCode,
            toCode = currency.code,
            ratesFromUsd = rates
        )
        if (limitInActive <= 0.0) return null

        val targetYm = YearMonth.from(draft.date)
        val alreadySpent = allTxs
            .filter { tx ->
                tx.isExpense &&
                    tx.id != draft.editingTransactionId &&
                    tx.categoryName.equals(catName, ignoreCase = true) &&
                    YearMonth.from(CalendarHelper.toLocalDate(tx.dateEpochMillis)) == targetYm
            }
            .sumOf { tx ->
                CurrencyConverter.convert(tx.amount, tx.currencyCode, currency.code, rates)
            }

        val projected = alreadySpent + entered
        val ratio = projected / limitInActive
        if (ratio < 0.80) return null

        return InputBudgetAlert(
            categoryName = catName,
            projectedPercent = (ratio * 100.0).roundToInt(),
            limitAmount = limitInActive,
            overByAmount = (projected - limitInActive).coerceAtLeast(0.0),
            isOverBudget = projected > limitInActive
        )
    }

    fun initializeForDate(dateMillis: Long?) {
        if (dateMillis == null || dateMillis == appliedInitialDateMillis) return
        appliedInitialDateMillis = dateMillis
        _draft.update { it.copy(date = CalendarHelper.toLocalDate(dateMillis)) }
    }

    fun loadTransactionForEdit(transactionId: Long) {
        if (transactionId <= 0L || loadedTransactionId == transactionId) return
        loadedTransactionId = transactionId
        viewModelScope.launch {
            val existing = transactionRepository.getTransactionById(transactionId) ?: return@launch
            _draft.update {
                InputDraft(
                    editingTransactionId = existing.id,
                    isExpense = existing.isExpense,
                    date = CalendarHelper.toLocalDate(existing.dateEpochMillis),
                    rawAmountDigits = existing.amount.roundToLong().coerceAtLeast(0L).toString()
                        .let { digits -> if (digits == "0") "" else digits },
                    note = existing.note,
                    selectedCategoryName = existing.categoryName,
                    editingCurrencyCode = existing.currencyCode
                )
            }
        }
    }

    fun setExpenseMode(isExpense: Boolean) {
        _draft.update { current ->
            if (current.isExpense == isExpense) current
            else current.copy(isExpense = isExpense, selectedCategoryName = null)
        }
    }

    fun updateDate(newDate: LocalDate) {
        _draft.update { it.copy(date = newDate) }
    }

    fun updateNote(newNote: String) {
        _draft.update { it.copy(note = newNote) }
    }

    fun updateAmountInput(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(12).trimStart('0')
        _draft.update { it.copy(rawAmountDigits = digitsOnly) }
    }

    fun addQuickAmount(delta: Long) {
        _draft.update { current ->
            val currentVal = current.rawAmountDigits.toLongOrNull() ?: 0L
            val next = (currentVal + delta).coerceAtMost(999_999_999_999L)
            current.copy(rawAmountDigits = if (next > 0L) next.toString() else "")
        }
    }

    fun clearAmount() {
        _draft.update { it.copy(rawAmountDigits = "") }
    }

    fun selectCategory(categoryName: String) {
        _draft.update { it.copy(selectedCategoryName = categoryName) }
    }

    fun dismissValidationDialog() {
        _draft.update { it.copy(showValidationDialog = false) }
    }

    fun saveTransaction(onCompleted: () -> Unit = {}) {
        val state = uiState.value
        val amount = state.rawAmountDigits.toDoubleOrNull() ?: 0.0
        val categoryName = state.selectedCategoryName

        if (categoryName.isNullOrBlank() || amount <= 0.0) {
            _draft.update { it.copy(showValidationDialog = true) }
            return
        }

        viewModelScope.launch {
            val entity = TransactionEntity(
                id = state.editingTransactionId ?: 0L,
                categoryName = categoryName,
                amount = amount,
                currencyCode = state.activeCurrency.code,
                note = state.note.trim(),
                dateEpochMillis = CalendarHelper.toEpochMillis(state.date),
                isExpense = state.isExpense
            )

            if (state.isEditMode) {
                transactionRepository.updateTransaction(entity)
            } else {
                transactionRepository.insertTransaction(entity)
            }

            _draft.update { current ->
                if (current.editingTransactionId != null) {
                    current.copy(saveSuccessCount = current.saveSuccessCount + 1)
                } else {
                    // Preserve selected date & expense/income tab for rapid entry, clear fields
                    InputDraft(
                        isExpense = current.isExpense,
                        date = current.date,
                        saveSuccessCount = current.saveSuccessCount + 1
                    )
                }
            }
            onCompleted()
        }
    }
}
