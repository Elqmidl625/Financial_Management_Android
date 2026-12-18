package com.hust.financialmanagement.ui.budget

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
import com.hust.financialmanagement.model.DefaultCategories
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

enum class BudgetStatus {
    ON_TRACK,
    NEAR_LIMIT,
    OVER_BUDGET
}

data class BudgetItemUi(
    val entity: BudgetEntity,
    val iconKey: String,
    val colorArgb: Long,
    val limitAmount: Double,
    val spentAmount: Double
) {
    val ratio: Double get() = if (limitAmount > 0.0) spentAmount / limitAmount else 0.0
    val remaining: Double get() = limitAmount - spentAmount
    val overAmount: Double get() = (spentAmount - limitAmount).coerceAtLeast(0.0)
    val status: BudgetStatus
        get() = when {
            ratio >= 1.0 -> BudgetStatus.OVER_BUDGET
            ratio >= 0.75 -> BudgetStatus.NEAR_LIMIT
            else -> BudgetStatus.ON_TRACK
        }
}

data class BudgetUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val displayCurrency: Currency = Currency.USD,
    val items: List<BudgetItemUi> = emptyList(),
    val availableExpenseCategories: List<CategoryItem> = emptyList(),
    val totalBudgeted: Double = 0.0,
    val totalSpent: Double = 0.0,
    val safeToSpendPerDay: Double = 0.0,
    val editingBudget: BudgetEntity? = null,
    val showEditorDialog: Boolean = false
) {
    val totalRemaining: Double get() = totalBudgeted - totalSpent
    val overallRatio: Float
        get() = if (totalBudgeted > 0.0) (totalSpent / totalBudgeted).toFloat().coerceIn(0f, 1f) else 0f
}

object BudgetCalculator {
    fun compute(
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        expenseCategories: List<CategoryItem>,
        yearMonth: YearMonth,
        today: LocalDate,
        displayCurrency: Currency,
        ratesFromUsd: Map<String, Double>
    ): BudgetUiState {
        val spentByCategory = mutableMapOf<String, Double>()
        transactions.forEach { tx ->
            if (!tx.isExpense) return@forEach
            val date = CalendarHelper.toLocalDate(tx.dateEpochMillis)
            if (YearMonth.from(date) == yearMonth) {
                val converted = CurrencyConverter.convert(
                    amount = tx.amount,
                    fromCode = tx.currencyCode,
                    toCode = displayCurrency.code,
                    ratesFromUsd = ratesFromUsd
                )
                val key = tx.categoryName.lowercase()
                spentByCategory[key] = (spentByCategory[key] ?: 0.0) + converted
            }
        }

        val catLookup = expenseCategories.associateBy { it.name.lowercase() }
        val items = budgets.map { entity ->
            val convertedLimit = CurrencyConverter.convert(
                amount = entity.monthlyLimit,
                fromCode = entity.currencyCode,
                toCode = displayCurrency.code,
                ratesFromUsd = ratesFromUsd
            )
            val key = entity.categoryName.lowercase()
            val spent = spentByCategory[key] ?: 0.0
            val matched = catLookup[key] ?: DefaultCategories.findDefault(entity.categoryName, isIncome = false)
            BudgetItemUi(
                entity = entity,
                iconKey = matched?.iconKey ?: "category",
                colorArgb = matched?.colorArgb ?: 0xFF0F6B5B,
                limitAmount = convertedLimit,
                spentAmount = spent
            )
        }.sortedByDescending { it.ratio }

        val totalBudgeted = items.sumOf { it.limitAmount }
        val totalSpent = items.sumOf { it.spentAmount }
        val remaining = (totalBudgeted - totalSpent).coerceAtLeast(0.0)
        val daysLeft = if (YearMonth.from(today) == yearMonth) {
            (yearMonth.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(1)
        } else {
            yearMonth.lengthOfMonth()
        }

        return BudgetUiState(
            yearMonth = yearMonth,
            displayCurrency = displayCurrency,
            items = items,
            availableExpenseCategories = expenseCategories,
            totalBudgeted = totalBudgeted,
            totalSpent = totalSpent,
            safeToSpendPerDay = remaining / daysLeft.toDouble()
        )
    }
}

private data class BudgetDialogState(
    val yearMonth: YearMonth = YearMonth.now(),
    val editingBudget: BudgetEntity? = null,
    val showEditorDialog: Boolean = false
)

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val _dialog = MutableStateFlow(BudgetDialogState())

    val uiState: StateFlow<BudgetUiState> = combine(
        _dialog,
        budgetRepository.getAllBudgets(),
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategories(isIncome = false),
        combine(
            userPreferencesRepository.selectedCurrency,
            exchangeRateRepository.ratesFromUsd
        ) { c, r -> c to r }
    ) { dialog, budgets, transactions, expenseCats, (currency, rates) ->
        BudgetCalculator.compute(
            budgets = budgets,
            transactions = transactions,
            expenseCategories = expenseCats,
            yearMonth = dialog.yearMonth,
            today = LocalDate.now(),
            displayCurrency = currency,
            ratesFromUsd = rates
        ).copy(
            editingBudget = dialog.editingBudget,
            showEditorDialog = dialog.showEditorDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState()
    )

    fun syncYearMonth(yearMonth: YearMonth) {
        _dialog.update { if (it.yearMonth == yearMonth) it else it.copy(yearMonth = yearMonth) }
    }

    fun openAddDialog() {
        _dialog.update { it.copy(editingBudget = null, showEditorDialog = true) }
    }

    fun openEditDialog(budget: BudgetEntity) {
        _dialog.update { it.copy(editingBudget = budget, showEditorDialog = true) }
    }

    fun dismissDialog() {
        _dialog.update { it.copy(editingBudget = null, showEditorDialog = false) }
    }

    fun saveBudget(categoryName: String, limitAmount: Double) {
        if (categoryName.isBlank() || limitAmount <= 0.0) return
        val currencyCode = uiState.value.displayCurrency.code
        viewModelScope.launch {
            budgetRepository.upsertBudget(
                BudgetEntity(
                    categoryName = categoryName,
                    monthlyLimit = limitAmount,
                    currencyCode = currencyCode
                )
            )
            dismissDialog()
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budget)
        }
    }
}
