package com.hust.financialmanagement.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.BudgetRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.RecurringRepository
import com.hust.financialmanagement.data.repository.TransactionRepository
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MoreUiState(
    val transactionCount: Int = 0,
    val customCategoryCount: Int = 0,
    val budgetCount: Int = 0,
    val activeRecurringCount: Int = 0,
    val selectedCurrency: Currency = Currency.USD,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)

class MoreViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    budgetRepository: BudgetRepository,
    recurringRepository: RecurringRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<MoreUiState> = combine(
        transactionRepository.getTransactionCount(),
        categoryRepository.getAllCustomCategories(),
        budgetRepository.getAllBudgets(),
        recurringRepository.getAllRecurring(),
        combine(
            userPreferencesRepository.selectedCurrency,
            userPreferencesRepository.themeMode
        ) { c, t -> c to t }
    ) { txCount, customCats, budgets, recurring, (currency, themeMode) ->
        MoreUiState(
            transactionCount = txCount,
            customCategoryCount = customCats.size,
            budgetCount = budgets.size,
            activeRecurringCount = recurring.count { it.isActive },
            selectedCurrency = currency,
            themeMode = themeMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MoreUiState()
    )

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }
}
