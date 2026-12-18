package com.hust.financialmanagement

import com.hust.financialmanagement.data.local.BudgetEntity
import com.hust.financialmanagement.data.local.RecurringTransactionEntity
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.data.repository.RecurringProcessor
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.model.DefaultCategories
import com.hust.financialmanagement.ui.budget.BudgetCalculator
import com.hust.financialmanagement.ui.budget.BudgetStatus
import com.hust.financialmanagement.ui.report.ReportCalculator
import com.hust.financialmanagement.util.CalendarHelper
import com.hust.financialmanagement.util.ReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class NewFeaturesUnitTest {

    private val rates = mapOf("USD" to 1.0, "VND" to 25_000.0)

    @Test
    fun budgetCalculator_computesStatusOverAmountAndSafeToSpendPerDay() {
        val budgets = listOf(
            BudgetEntity("Food", 500.0, "USD"),
            BudgetEntity("Shopping", 200.0, "USD"),
            BudgetEntity("Travel", 100.0, "USD")
        )
        val txs = listOf(
            // Food: 200 USD (40% -> ON_TRACK)
            TransactionEntity(1, "Food", 200.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 5)), true),
            // Shopping: 160 USD (80% -> NEAR_LIMIT)
            TransactionEntity(2, "Shopping", 160.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 6)), true),
            // Travel: 140 USD (140% -> OVER_BUDGET by 40)
            TransactionEntity(3, "Travel", 140.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 7)), true)
        )

        val state = BudgetCalculator.compute(
            budgets = budgets,
            transactions = txs,
            expenseCategories = DefaultCategories.expenseCategories,
            yearMonth = YearMonth.of(2026, 12),
            today = LocalDate.of(2026, 12, 22), // 10 days left (22..31 inclusive)
            displayCurrency = Currency.USD,
            ratesFromUsd = rates
        )

        assertEquals(800.0, state.totalBudgeted, 0.01)
        assertEquals(500.0, state.totalSpent, 0.01)
        assertEquals(30.0, state.safeToSpendPerDay, 0.01) // 300 / 10 days = 30/day

        val byName = state.items.associateBy { it.entity.categoryName }
        assertEquals(BudgetStatus.ON_TRACK, byName["Food"]?.status)
        assertEquals(BudgetStatus.NEAR_LIMIT, byName["Shopping"]?.status)
        assertEquals(BudgetStatus.OVER_BUDGET, byName["Travel"]?.status)
        assertEquals(40.0, byName["Travel"]?.overAmount ?: 0.0, 0.01)
    }

    @Test
    fun reportCalculator_computes6MonthCashflowSavingsRateAndMoMDelta() {
        val txs = listOf(
            // Nov 2026: Expense 500
            TransactionEntity(1, "Food", 500.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 11, 10)), true),
            // Dec 2026: Income 1000, Expense 400 (down 20% vs Nov, savings rate 60%)
            TransactionEntity(2, "Salary", 1000.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 1)), false),
            TransactionEntity(3, "Food", 300.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 5)), true),
            TransactionEntity(4, "Coffee", 100.0, "USD", "", CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 8)), true)
        )

        val state = ReportCalculator.compute(
            transactions = txs,
            allCategories = DefaultCategories.allDefaults,
            yearMonth = YearMonth.of(2026, 12),
            isMonthlyMode = true,
            isExpenseSelected = true,
            displayCurrency = Currency.USD,
            ratesFromUsd = rates
        )

        assertEquals(6, state.cashflowSeries.size)
        assertEquals(500.0, state.cashflowSeries[4].expense, 0.01) // Nov
        assertEquals(1000.0, state.cashflowSeries[5].income, 0.01) // Dec
        assertEquals(400.0, state.cashflowSeries[5].expense, 0.01) // Dec
        assertEquals(60, state.insights.savingsRatePercent)
        assertEquals(-20, state.insights.expenseChangePercent)
        assertEquals("Food", state.insights.topExpenseCategory)
        assertEquals(75, state.insights.topExpensePercent)
    }

    @Test
    fun recurringProcessor_filtersDueRulesIdempotently() {
        val today = LocalDate.of(2026, 12, 10)
        val rules = listOf(
            // Due (day 5 <= 10, not yet applied this month)
            RecurringTransactionEntity(1, "House", 950.0, "USD", "Rent", true, dayOfMonth = 5, isActive = true, lastAppliedYearMonth = "2026-11"),
            // Already applied this month -> skip
            RecurringTransactionEntity(2, "Salary", 3000.0, "USD", "Pay", false, dayOfMonth = 1, isActive = true, lastAppliedYearMonth = "2026-12"),
            // Future day in month (day 15 > 10) -> skip
            RecurringTransactionEntity(3, "Subscriptions", 35.0, "USD", "Sub", true, dayOfMonth = 15, isActive = true, lastAppliedYearMonth = null),
            // Inactive -> skip
            RecurringTransactionEntity(4, "Sport", 50.0, "USD", "Gym", true, dayOfMonth = 2, isActive = false, lastAppliedYearMonth = null)
        )

        val due = RecurringProcessor.findDueRules(rules, today)
        assertEquals(1, due.size)
        assertEquals("House", due.first().categoryName)
    }

    @Test
    fun reportExporter_escapesCsvSpecialCharactersAndIncludesBom() {
        val txs = listOf(
            TransactionEntity(
                id = 1,
                categoryName = "Food",
                amount = 250_000.0,
                currencyCode = "VND",
                note = "Pho, \"Special\" lunch",
                dateEpochMillis = CalendarHelper.toEpochMillis(LocalDate.of(2026, 12, 18)),
                isExpense = true
            )
        )

        val csv = ReportExporter.buildCsvContent(txs, Currency.USD, rates)
        assertTrue(csv.startsWith("\uFEFFDate,Type,Category"))
        assertTrue(csv.contains("\"Pho, \"\"Special\"\" lunch\""))
        assertTrue(csv.contains("10.00,USD"))

        val summary = ReportExporter.buildSummaryText(
            periodLabel = "December 2026",
            totalIncome = 1000.0,
            totalExpense = 400.0,
            savingsRatePercent = 60,
            topCategories = emptyList(),
            currency = Currency.USD
        )
        assertTrue(summary.contains("December 2026"))
        assertTrue(summary.contains("Savings Rate: 60%"))
    }
}
