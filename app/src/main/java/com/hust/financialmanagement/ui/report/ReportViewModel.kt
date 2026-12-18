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
import kotlinx.coroutines.flow.update
import java.time.YearMonth
import kotlin.math.roundToInt

data class CategoryBreakdown(
    val name: String,
    val iconKey: String,
    val colorArgb: Long,
    val amount: Double,
    val percentage: Double,
    val isExpense: Boolean
)

data class MonthlyCashflowPoint(
    val yearMonth: YearMonth,
    val monthLabel: String,
    val income: Double,
    val expense: Double
)

data class ReportInsights(
    val savingsRatePercent: Int? = null,
    val previousPeriodExpense: Double = 0.0,
    val expenseChangePercent: Int? = null,
    val previousPeriodLabel: String = "",
    val topExpenseCategory: String? = null,
    val topExpensePercent: Int = 0
)

data class ReportUiState(
    val isMonthlyMode: Boolean = true,
    val isExpenseSelected: Boolean = true,
    val yearMonth: YearMonth = YearMonth.now(),
    val displayCurrency: Currency = Currency.USD,
    val ratesFromUsd: Map<String, Double> = Currency.fallbackRatesMap(),
    val totalExpense: Double = 0.0,
    val totalIncome: Double = 0.0,
    val breakdowns: List<CategoryBreakdown> = emptyList(),
    val cashflowSeries: List<MonthlyCashflowPoint> = emptyList(),
    val insights: ReportInsights = ReportInsights(),
    val periodTransactions: List<TransactionEntity> = emptyList()
) {
    val netTotal: Double get() = totalIncome - totalExpense
    val activeTypeTotal: Double get() = if (isExpenseSelected) totalExpense else totalIncome
}

object ReportCalculator {
    fun compute(
        transactions: List<TransactionEntity>,
        allCategories: List<CategoryItem>,
        yearMonth: YearMonth,
        isMonthlyMode: Boolean,
        isExpenseSelected: Boolean,
        displayCurrency: Currency,
        ratesFromUsd: Map<String, Double>
    ): ReportUiState {
        val periodTransactions = mutableListOf<TransactionEntity>()
        val prevYm = yearMonth.minusMonths(1)
        val prevYear = yearMonth.year - 1

        var totalExpense = 0.0
        var totalIncome = 0.0
        var prevPeriodExpense = 0.0
        val amountByCategory = mutableMapOf<String, Double>()
        val expenseByCategory = mutableMapOf<String, Double>()

        // 6-month cashflow window ending at active yearMonth
        val sixMonths = (5 downTo 0).map { offset -> yearMonth.minusMonths(offset.toLong()) }
        val sixMonthSet = sixMonths.toSet()
        val cashflowIncome = mutableMapOf<YearMonth, Double>()
        val cashflowExpense = mutableMapOf<YearMonth, Double>()

        transactions.forEach { tx ->
            val date = CalendarHelper.toLocalDate(tx.dateEpochMillis)
            val txYm = YearMonth.from(date)
            val converted = CurrencyConverter.convert(
                amount = tx.amount,
                fromCode = tx.currencyCode,
                toCode = displayCurrency.code,
                ratesFromUsd = ratesFromUsd
            )

            // Populate 6-month trend buckets
            if (txYm in sixMonthSet) {
                if (tx.isExpense) {
                    cashflowExpense[txYm] = (cashflowExpense[txYm] ?: 0.0) + converted
                } else {
                    cashflowIncome[txYm] = (cashflowIncome[txYm] ?: 0.0) + converted
                }
            }

            // Previous period expense for MoM / YoY comparison
            val isPrevPeriod = if (isMonthlyMode) txYm == prevYm else date.year == prevYear
            if (isPrevPeriod && tx.isExpense) {
                prevPeriodExpense += converted
            }

            // Current selected period
            val inCurrentPeriod = if (isMonthlyMode) {
                txYm == yearMonth
            } else {
                date.year == yearMonth.year
            }
            if (inCurrentPeriod) {
                periodTransactions.add(tx)
                if (tx.isExpense) {
                    totalExpense += converted
                    if (converted > 0.0) {
                        expenseByCategory[tx.categoryName] =
                            (expenseByCategory[tx.categoryName] ?: 0.0) + converted
                    }
                } else {
                    totalIncome += converted
                }
                if (tx.isExpense == isExpenseSelected && converted > 0.0) {
                    amountByCategory[tx.categoryName] =
                        (amountByCategory[tx.categoryName] ?: 0.0) + converted
                }
            }
        }

        val activeTotal = if (isExpenseSelected) totalExpense else totalIncome
        val categoryLookup = allCategories.associateBy { "${it.isIncome}_${it.name.lowercase()}" }

        val breakdowns = amountByCategory.entries
            .sortedByDescending { it.value }
            .map { (name, amount) ->
                val isIncome = !isExpenseSelected
                val matched = categoryLookup["${isIncome}_${name.lowercase()}"]
                    ?: DefaultCategories.findDefault(name, isIncome)
                val pct = if (activeTotal > 0.0) (amount / activeTotal) * 100.0 else 0.0
                CategoryBreakdown(
                    name = name,
                    iconKey = matched?.iconKey ?: "category",
                    colorArgb = matched?.colorArgb ?: if (isExpenseSelected) 0xFFD44350 else 0xFF0D9468,
                    amount = amount,
                    percentage = pct,
                    isExpense = isExpenseSelected
                )
            }

        val cashflowSeries = sixMonths.map { ym ->
            MonthlyCashflowPoint(
                yearMonth = ym,
                monthLabel = CalendarHelper.formatShortMonth(ym.monthValue),
                income = cashflowIncome[ym] ?: 0.0,
                expense = cashflowExpense[ym] ?: 0.0
            )
        }

        val savingsRate = if (totalIncome > 0.0) {
            (((totalIncome - totalExpense) / totalIncome) * 100.0).roundToInt()
        } else null

        val expenseChangePercent = if (prevPeriodExpense > 0.0 && totalExpense > 0.0) {
            (((totalExpense - prevPeriodExpense) / prevPeriodExpense) * 100.0).roundToInt()
        } else null

        val topExpenseEntry = expenseByCategory.maxByOrNull { it.value }
        val topExpensePct = if (topExpenseEntry != null && totalExpense > 0.0) {
            ((topExpenseEntry.value / totalExpense) * 100.0).roundToInt()
        } else 0

        val prevLabel = if (isMonthlyMode) {
            CalendarHelper.formatShortMonth(prevYm.monthValue)
        } else {
            prevYear.toString()
        }

        val insights = ReportInsights(
            savingsRatePercent = savingsRate,
            previousPeriodExpense = prevPeriodExpense,
            expenseChangePercent = expenseChangePercent,
            previousPeriodLabel = prevLabel,
            topExpenseCategory = topExpenseEntry?.key,
            topExpensePercent = topExpensePct
        )

        return ReportUiState(
            isMonthlyMode = isMonthlyMode,
            isExpenseSelected = isExpenseSelected,
            yearMonth = yearMonth,
            displayCurrency = displayCurrency,
            ratesFromUsd = ratesFromUsd,
            totalExpense = totalExpense,
            totalIncome = totalIncome,
            breakdowns = breakdowns,
            cashflowSeries = cashflowSeries,
            insights = insights,
            periodTransactions = periodTransactions
        )
    }
}

private data class ReportFilterState(
    val yearMonth: YearMonth = YearMonth.now(),
    val isMonthlyMode: Boolean = true,
    val isExpenseSelected: Boolean = true
)

class ReportViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(ReportFilterState())

    val uiState: StateFlow<ReportUiState> = combine(
        _filter,
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategoriesCombined(),
        userPreferencesRepository.selectedCurrency,
        exchangeRateRepository.ratesFromUsd
    ) { filter, transactions, categories, currency, rates ->
        ReportCalculator.compute(
            transactions = transactions,
            allCategories = categories,
            yearMonth = filter.yearMonth,
            isMonthlyMode = filter.isMonthlyMode,
            isExpenseSelected = filter.isExpenseSelected,
            displayCurrency = currency,
            ratesFromUsd = rates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportUiState()
    )

    fun syncYearMonth(yearMonth: YearMonth) {
        _filter.update { if (it.yearMonth == yearMonth) it else it.copy(yearMonth = yearMonth) }
    }

    fun setMonthlyMode(isMonthly: Boolean) {
        _filter.update { it.copy(isMonthlyMode = isMonthly) }
    }

    fun setExpenseSelected(isExpense: Boolean) {
        _filter.update { it.copy(isExpenseSelected = isExpense) }
    }
}
