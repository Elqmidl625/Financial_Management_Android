package com.hust.financialmanagement

import com.hust.financialmanagement.data.local.SampleDataSeeder
import com.hust.financialmanagement.util.CalendarHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SampleDataSeederTest {

    @Test
    fun generate_producesDenseDailyMultiMonthMultiYearAndMultiCurrencyData() {
        val today = LocalDate.of(2026, 12, 18)
        val dataset = SampleDataSeeder.generate(today)

        assertTrue(dataset.customCategories.size >= 3)
        assertTrue("Expected dense dataset (>400 transactions)", dataset.transactions.size >= 400)
        assertTrue(dataset.transactions.all { it.amount > 0.0 })

        // Every single day of the current month up to today should have at least 1 transaction
        val currentMonthDays = dataset.transactions
            .map { CalendarHelper.toLocalDate(it.dateEpochMillis) }
            .filter { YearMonth.from(it) == YearMonth.of(2026, 12) }
            .map { it.dayOfMonth }
            .toSet()
        assertEquals((1..18).toSet(), currentMonthDays)

        val distinctMonths = dataset.transactions
            .map { YearMonth.from(CalendarHelper.toLocalDate(it.dateEpochMillis)) }
            .toSet()
        assertTrue("Should span at least 6 distinct months", distinctMonths.size >= 6)

        val distinctYears = dataset.transactions
            .map { CalendarHelper.toLocalDate(it.dateEpochMillis).year }
            .toSet()
        assertTrue("Should span 3 years for Yearly charts", distinctYears.size >= 3)

        val distinctCurrencies = dataset.transactions.map { it.currencyCode }.toSet()
        assertTrue("Should contain both USD and VND for multi-currency testing", distinctCurrencies.size >= 2)
    }
}
