package com.hust.financialmanagement.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hust.financialmanagement.R
import com.hust.financialmanagement.model.CalendarDayCell
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CalendarHelper
import java.time.LocalDate

@Composable
fun CalendarMonthCard(
    selectedDate: LocalDate,
    days: List<CalendarDayCell>,
    displayCurrency: Currency,
    onDayClick: (LocalDate) -> Unit,
    onDayDoubleClick: (LocalDate) -> Unit,
    onAddForSelectedDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = FinancialTheme.financeColors
    val weekdayLabels = listOf(
        stringResource(R.string.weekday_mon),
        stringResource(R.string.weekday_tue),
        stringResource(R.string.weekday_wed),
        stringResource(R.string.weekday_thu),
        stringResource(R.string.weekday_fri),
        stringResource(R.string.weekday_sat),
        stringResource(R.string.weekday_sun)
    )
    val rows = days.chunked(7)
    val selectedCell = days.firstOrNull { it.isCurrentMonth && it.date == selectedDate }

    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            // Crisp weekday row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { dayName ->
                    Text(
                        text = dayName.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic 5 or 6 week rows with ultra-clean Income/Expense indicator dots
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                rows.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { cell ->
                            CalendarDayItem(
                                cell = cell,
                                isSelected = cell.isCurrentMonth && cell.date == selectedDate,
                                onClick = {
                                    if (cell.isCurrentMonth) onDayClick(cell.date)
                                },
                                onDoubleClick = {
                                    if (cell.isCurrentMonth) onDayDoubleClick(cell.date)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.75.dp, color = financeColors.divider)
            Spacer(modifier = Modifier.height(10.dp))

            // Selected Day instant summary bar + Add shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CalendarHelper.formatMediumDate(selectedDate),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val dayIncome = selectedCell?.totalIncome ?: 0.0
                    val dayExpense = selectedCell?.totalExpense ?: 0.0
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "+${AmountFormatter.formatCurrency(dayIncome, displayCurrency)}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = financeColors.income
                        )
                        Text(
                            text = "-${AmountFormatter.formatCurrency(dayExpense, displayCurrency)}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = financeColors.expense
                        )
                    }
                }

                Surface(
                    onClick = onAddForSelectedDate,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarDayItem(
    cell: CalendarDayCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = FinancialTheme.financeColors

    val circleBg = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val dayTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
    }

    Column(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                enabled = cell.isCurrentMonth,
                onClick = onClick,
                onDoubleClick = onDoubleClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(circleBg)
                .then(
                    if (cell.isToday && cell.isCurrentMonth && !isSelected) {
                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                color = dayTextColor
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Clean dual indicator dots (zero chaotic 8sp micro-text clutter)
        Row(
            modifier = Modifier.height(5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (cell.isCurrentMonth && cell.totalIncome > 0.004) {
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(financeColors.income)
                )
            }
            if (cell.isCurrentMonth && cell.totalExpense > 0.004) {
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(financeColors.expense)
                )
            }
        }
    }
}
