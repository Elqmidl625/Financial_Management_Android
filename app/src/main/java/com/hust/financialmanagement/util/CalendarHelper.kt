package com.hust.financialmanagement.util

import com.hust.financialmanagement.model.CalendarDayCell
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object CalendarHelper {
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
    private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
    private val mediumDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)

    fun toEpochMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    fun toLocalDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

    fun monthBoundsMillis(
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start = yearMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
    }

    /**
     * Builds a Monday-first calendar grid with 35 cells (5 rows) or 42 cells (6 rows)
     * so months with 30/31 days starting late in the week are never truncated.
     */
    fun buildMonthGrid(
        yearMonth: YearMonth,
        today: LocalDate = LocalDate.now()
    ): List<CalendarDayCell> {
        val firstOfMonth = yearMonth.atDay(1)
        val leadingDays = firstOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value // 0..6
        val daysInMonth = yearMonth.lengthOfMonth()
        val totalCells = if (leadingDays + daysInMonth > 35) 42 else 35

        val startDate = firstOfMonth.minusDays(leadingDays.toLong())
        return (0 until totalCells).map { offset ->
            val date = startDate.plusDays(offset.toLong())
            CalendarDayCell(
                date = date,
                isCurrentMonth = YearMonth.from(date) == yearMonth,
                isToday = date == today
            )
        }
    }

    fun formatMonthYear(yearMonth: YearMonth): String = yearMonth.format(monthYearFormatter)

    fun formatShortMonth(monthNumber: Int): String =
        LocalDate.of(2025, monthNumber.coerceIn(1, 12), 1).format(shortMonthFormatter)

    fun formatMediumDate(date: LocalDate): String = date.format(mediumDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)
}
