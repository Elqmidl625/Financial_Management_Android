package com.hust.financialmanagement

import com.hust.financialmanagement.util.CalendarHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarHelperTest {

    @Test
    fun buildMonthGrid_fiveRowMonth_returns35CellsMondayFirst() {
        // September 2025 starts on Monday and has 30 days -> fits in 5 rows (35 cells)
        val ym = YearMonth.of(2025, 9)
        val grid = CalendarHelper.buildMonthGrid(ym, today = LocalDate.of(2025, 9, 15))

        assertEquals(35, grid.size)
        assertEquals(DayOfWeek.MONDAY, grid.first().date.dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, grid.last().date.dayOfWeek)
        assertEquals(30, grid.count { it.isCurrentMonth })
        assertTrue(grid.first { it.date == LocalDate.of(2025, 9, 15) }.isToday)
    }

    @Test
    fun buildMonthGrid_sixRowMonth_returns42CellsWithoutCuttingOffLastDays() {
        // March 2026 starts on Sunday (offset 6) and has 31 days -> needs 6 rows (42 cells)
        val ym = YearMonth.of(2026, 3)
        val grid = CalendarHelper.buildMonthGrid(ym, today = LocalDate.of(2026, 3, 1))

        assertEquals(42, grid.size)
        assertEquals(31, grid.count { it.isCurrentMonth })
        assertTrue(grid.any { it.isCurrentMonth && it.date == LocalDate.of(2026, 3, 30) })
        assertTrue(grid.any { it.isCurrentMonth && it.date == LocalDate.of(2026, 3, 31) })
    }

    @Test
    fun buildMonthGrid_leapYearFebruary_includesFeb29() {
        val ym = YearMonth.of(2024, 2)
        val grid = CalendarHelper.buildMonthGrid(ym, today = LocalDate.of(2024, 2, 29))

        assertEquals(29, grid.count { it.isCurrentMonth })
        assertTrue(grid.any { it.date == LocalDate.of(2024, 2, 29) && it.isToday })
    }
}
