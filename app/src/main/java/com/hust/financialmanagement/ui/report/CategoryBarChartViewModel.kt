package com.hust.financialmanagement.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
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
import java.time.LocalDate

data class PeriodBarItem(
    val periodLabel: String,
    val amount: Double
)

data class CategoryBarChartUiState(
    val categoryName: String = "",
    val iconKey: String = "category",
    val colorArgb: Long = 0xFF0F513E,
    val isExpense: Boolean = true,
    val isMonthlyMode: Boolean = true,
    val activeYear: Int = LocalDate.now().year,
    val displayCurrency: Currency = Currency.USD,
    val bars: List<PeriodBarItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val averageAmount: Double = 0.0,
    val peakAmount: Double = 0.0
)

object CategoryChartCalculator {
    fun compute(
        transactions: List<TransactionEntity>,
        allCategories: List<CategoryItem>,
        categoryName: String,
        isExpense: Boolean,
        isMonthlyMode: Boolean,
        activeYear: Int,
        displayCurrency: Currency,
        ratesFromUsd: Map<String, Double>
    ): CategoryBarChartUiState {
        val matching = transactions.filter { tx ->
            tx.isExpense == isExpense && tx.categoryName.equals(categoryName, ignoreCase = true)
        }

        val bars: List<PeriodBarItem> = if (isMonthlyMode) {
            val byMonth = DoubleArray(12)
            matching.forEach { tx ->
                val date = CalendarHelper.toLocalDate(tx.dateEpochMillis)
                if (date.year == activeYear) {
                    val converted = CurrencyConverter.convert(
                        tx.amount,
                        tx.currencyCode,
                        displayCurrency.code,
                        ratesFromUsd
                    )
                    byMonth[date.monthValue - 1] += converted
                }
            }
            (1..12).map { month ->
                PeriodBarItem(
                    periodLabel = CalendarHelper.formatShortMonth(month),
                    amount = byMonth[month - 1]
                )
            }
        } else {
            val byYear = mutableMapOf<Int, Double>()
            matching.forEach { tx ->
                val date = CalendarHelper.toLocalDate(tx.dateEpochMillis)
                val converted = CurrencyConverter.convert(
                    tx.amount,
                    tx.currencyCode,
                    displayCurrency.code,
                    ratesFromUsd
                )
                byYear[date.year] = (byYear[date.year] ?: 0.0) + converted
            }
            if (byYear.isEmpty()) {
                ((activeYear - 4)..activeYear).map { y ->
                    PeriodBarItem(periodLabel = y.toString(), amount = 0.0)
                }
            } else {
                byYear.entries.sortedBy { it.key }.map { (y, sum) ->
                    PeriodBarItem(periodLabel = y.toString(), amount = sum)
                }
            }
        }

        val total = bars.sumOf { it.amount }
        val nonZero = bars.filter { it.amount > 0.0 }
        val average = if (nonZero.isNotEmpty()) total / nonZero.size else 0.0
        val peak = bars.maxOfOrNull { it.amount } ?: 0.0

        val isIncome = !isExpense
        val matchedCategory = allCategories.firstOrNull {
            it.isIncome == isIncome && it.name.equals(categoryName, ignoreCase = true)
        } ?: DefaultCategories.findDefault(categoryName, isIncome)

        return CategoryBarChartUiState(
            categoryName = categoryName,
            iconKey = matchedCategory?.iconKey ?: "category",
            colorArgb = matchedCategory?.colorArgb ?: if (isExpense) 0xFFD63848 else 0xFF0D9668,
            isExpense = isExpense,
            isMonthlyMode = isMonthlyMode,
            activeYear = activeYear,
            displayCurrency = displayCurrency,
            bars = bars,
            totalAmount = total,
            averageAmount = average,
            peakAmount = peak
        )
    }
}

private data class ChartParams(
    val categoryName: String = "",
    val isExpense: Boolean = true,
    val isMonthlyMode: Boolean = true,
    val activeYear: Int = LocalDate.now().year
)

class CategoryBarChartViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val _params = MutableStateFlow(ChartParams())

    val uiState: StateFlow<CategoryBarChartUiState> = combine(
        _params,
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategoriesCombined(),
        userPreferencesRepository.selectedCurrency,
        exchangeRateRepository.ratesFromUsd
    ) { params, transactions, categories, currency, rates ->
        CategoryChartCalculator.compute(
            transactions = transactions,
            allCategories = categories,
            categoryName = params.categoryName,
            isExpense = params.isExpense,
            isMonthlyMode = params.isMonthlyMode,
            activeYear = params.activeYear,
            displayCurrency = currency,
            ratesFromUsd = rates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryBarChartUiState()
    )

    fun configure(
        categoryName: String,
        isExpense: Boolean,
        isMonthlyMode: Boolean,
        activeYear: Int
    ) {
        _params.value = ChartParams(
            categoryName = categoryName,
            isExpense = isExpense,
            isMonthlyMode = isMonthlyMode,
            activeYear = activeYear
        )
    }
}
