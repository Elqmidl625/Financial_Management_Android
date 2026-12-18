package com.hust.financialmanagement.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.ExchangeRateRepository
import com.hust.financialmanagement.data.repository.TransactionRepository
import com.hust.financialmanagement.model.CalendarDayCell
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.model.DefaultCategories
import com.hust.financialmanagement.util.CalendarHelper
import com.hust.financialmanagement.util.CurrencyConverter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class DisplayTransaction(
    val entity: TransactionEntity,
    val date: LocalDate,
    val convertedAmount: Double,
    val displayCurrency: Currency,
    val originalCurrency: Currency,
    val iconKey: String,
    val colorArgb: Long
) {
    val isConverted: Boolean
        get() = !entity.currencyCode.equals(displayCurrency.code, ignoreCase = true)
}

data class DailyTransactionGroup(
    val date: LocalDate,
    val dailyNet: Double,
    val items: List<DisplayTransaction>
)

data class CalendarUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val displayCurrency: Currency = Currency.USD,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val days: List<CalendarDayCell> = CalendarHelper.buildMonthGrid(YearMonth.now()),
    val groups: List<DailyTransactionGroup> = emptyList(),
    val totalTransactionCount: Int = 0
) {
    val monthNet: Double get() = monthIncome - monthExpense
}

class CalendarViewModel(
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    userPreferencesRepository: UserPreferencesRepository,
    exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val _yearMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val monthTransactionsFlow = _yearMonth.flatMapLatest { ym ->
        val (startMillis, endMillis) = CalendarHelper.monthBoundsMillis(ym)
        transactionRepository.getTransactionsBetween(startMillis, endMillis)
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        _yearMonth,
        _selectedDate,
        monthTransactionsFlow,
        categoryRepository.getAllCategoriesCombined(),
        combine(
            userPreferencesRepository.selectedCurrency,
            exchangeRateRepository.ratesFromUsd
        ) { currency, rates -> currency to rates }
    ) { yearMonth, selectedDate, transactions, allCategories, (currency, rates) ->
        buildCalendarState(
            yearMonth = yearMonth,
            selectedDate = selectedDate,
            transactions = transactions,
            allCategories = allCategories,
            displayCurrency = currency,
            ratesFromUsd = rates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun syncDateSelection(yearMonth: YearMonth, selectedDate: LocalDate) {
        if (_yearMonth.value != yearMonth) {
            _yearMonth.value = yearMonth
        }
        if (_selectedDate.value != selectedDate) {
            _selectedDate.value = selectedDate
        }
    }

    fun deleteTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(entity)
        }
    }

    fun restoreTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.insertTransaction(entity)
        }
    }

    private fun buildCalendarState(
        yearMonth: YearMonth,
        selectedDate: LocalDate,
        transactions: List<TransactionEntity>,
        allCategories: List<CategoryItem>,
        displayCurrency: Currency,
        ratesFromUsd: Map<String, Double>
    ): CalendarUiState {
        val categoryLookup = allCategories.associateBy { "${it.isIncome}_${it.name.lowercase()}" }

        var totalIncome = 0.0
        var totalExpense = 0.0
        val incomeByDay = mutableMapOf<LocalDate, Double>()
        val expenseByDay = mutableMapOf<LocalDate, Double>()

        val displayItems = transactions.map { tx ->
            val date = CalendarHelper.toLocalDate(tx.dateEpochMillis)
            val converted = CurrencyConverter.convert(
                amount = tx.amount,
                fromCode = tx.currencyCode,
                toCode = displayCurrency.code,
                ratesFromUsd = ratesFromUsd
            )
            if (tx.isExpense) {
                totalExpense += converted
                expenseByDay[date] = (expenseByDay[date] ?: 0.0) + converted
            } else {
                totalIncome += converted
                incomeByDay[date] = (incomeByDay[date] ?: 0.0) + converted
            }

            val isIncome = !tx.isExpense
            val matchedCategory = categoryLookup["${isIncome}_${tx.categoryName.lowercase()}"]
                ?: DefaultCategories.findDefault(tx.categoryName, isIncome)
            DisplayTransaction(
                entity = tx,
                date = date,
                convertedAmount = converted,
                displayCurrency = displayCurrency,
                originalCurrency = Currency.fromCode(tx.currencyCode),
                iconKey = matchedCategory?.iconKey ?: "category",
                colorArgb = matchedCategory?.colorArgb ?: if (tx.isExpense) 0xFFD63848 else 0xFF0D9668
            )
        }

        val grid = CalendarHelper.buildMonthGrid(yearMonth).map { cell ->
            if (cell.isCurrentMonth) {
                cell.copy(
                    totalIncome = incomeByDay[cell.date] ?: 0.0,
                    totalExpense = expenseByDay[cell.date] ?: 0.0
                )
            } else {
                cell
            }
        }

        val groups = displayItems
            .groupBy { it.date }
            .entries
            .sortedByDescending { it.key }
            .map { (date, items) ->
                val dayNet = items.sumOf { if (it.entity.isExpense) -it.convertedAmount else it.convertedAmount }
                DailyTransactionGroup(
                    date = date,
                    dailyNet = dayNet,
                    items = items
                )
            }

        return CalendarUiState(
            yearMonth = yearMonth,
            selectedDate = selectedDate,
            displayCurrency = displayCurrency,
            monthIncome = totalIncome,
            monthExpense = totalExpense,
            days = grid,
            groups = groups,
            totalTransactionCount = displayItems.size
        )
    }
}
