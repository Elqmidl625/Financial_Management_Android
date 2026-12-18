package com.hust.financialmanagement.model

import java.time.LocalDate

data class CalendarDayCell(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0
)
