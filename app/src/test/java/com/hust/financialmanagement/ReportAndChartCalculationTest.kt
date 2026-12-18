package com.hust.financialmanagement

import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.model.DefaultCategories
import com.hust.financialmanagement.ui.report.CategoryChartCalculator
import com.hust.financialmanagement.ui.report.ReportCalculator
import com.hust.financialmanagement.util.CalendarHelper
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ReportAndChartCalculationTest {

    private val rates = mapOf("USD" to 1.0, "VND" to 25_000.0)

    private fun tx(
        category: String,
        amount: Double,
        currency: String,
        date: LocalDate,
        isExpense: Boolean
    ) = TransactionEntity(
        id = 1L,
        categoryName = category,
        amount = amount,
        currencyCode = currency,
        note = "",
        dateEpochMillis = CalendarHelper.toEpochMillis(date),
        isExpense = isExpense
    )

    @Test
    fun reportCalculator_monthlyTotalsAndMultiCurrencyPercentages() {
        val transactions = listOf(
            tx("Food", 250_000.0, "VND", LocalDate.of(2026, 6, 5), isExpense = true), // 10 USD
            tx("Shopping", 30.0, "USD", LocalDate.of(2026, 6, 12), isExpense = true), // 30 USD
            tx("Salary", 100.0, "USD", LocalDate.of(2026, 6, 1), isExpense = false),  // 100 USD
            // Previous month should be excluded in monthly mode
            tx("Food", 50.0, "USD", LocalDate.of(2026, 5, 20), isExpense = true)
        )

        val state = ReportCalculator.compute(
            transactions = transactions,
            allCategories = DefaultCategories.allDefaults,
            yearMonth = YearMonth.of(2026, 6),
            isMonthlyMode = true,
            isExpenseSelected = true,
            displayCurrency = Currency.USD,
            ratesFromUsd = rates
        )

        assertEquals(40.0, state.totalExpense, 0.001)
        assertEquals(100.0, state.totalIncome, 0.001)
        assertEquals(60.0, state.netTotal, 0.001)
        assertEquals(2, state.breakdowns.size)
        assertEquals("Shopping", state.breakdowns[0].name)
        assertEquals(75.0, state.breakdowns[0].percentage, 0.01)
        assertEquals("Food", state.breakdowns[1].name)
        assertEquals(25.0, state.breakdowns[1].percentage, 0.01)
    }

    @Test
    fun categoryChartCalculator_monthlyTrendCalculatesTotalNonZeroAverageAndPeak() {
        val transactions = listOf(
            tx("Food", 20.0, "USD", LocalDate.of(2026, 1, 10), isExpense = true),
            tx("Food", 40.0, "USD", LocalDate.of(2026, 3, 15), isExpense = true),
            tx("Food", 60.0, "USD", LocalDate.of(2026, 3, 20), isExpense = true) // March total = 100
        )

        val state = CategoryChartCalculator.compute(
            transactions = transactions,
            allCategories = DefaultCategories.allDefaults,
            categoryName = "Food",
            isExpense = true,
            isMonthlyMode = true,
            activeYear = 2026,
            displayCurrency = Currency.USD,
            ratesFromUsd = rates
        )

        assertEquals(12, state.bars.size)
        assertEquals(120.0, state.totalAmount, 0.001)
        // Average across the 2 non-zero months (Jan=20, Mar=100) = 60
        assertEquals(60.0, state.averageAmount, 0.001)
        assertEquals(100.0, state.peakAmount, 0.001)
    }
}
