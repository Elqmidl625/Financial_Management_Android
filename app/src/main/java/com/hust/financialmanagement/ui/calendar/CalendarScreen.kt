package com.hust.financialmanagement.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.EmptyStateCard
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.shared.PeriodNavigatorBar
import com.hust.financialmanagement.ui.shared.SharedAppViewModel
import com.hust.financialmanagement.ui.shared.SignatureHeroSurface
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CalendarHelper
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    sharedAppViewModel: SharedAppViewModel,
    isWideScreen: Boolean,
    onAddTransactionForDate: (LocalDate) -> Unit,
    onEditTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeYearMonth by sharedAppViewModel.activeYearMonth.collectAsStateWithLifecycle()
    val selectedDate by sharedAppViewModel.selectedDate.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(activeYearMonth, selectedDate) {
        viewModel.syncDateSelection(activeYearMonth, selectedDate)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val deletedLabelTemplate = stringResource(R.string.calendar_deleted_snackbar)
    val undoLabel = stringResource(R.string.undo)

    val handleDelete: (TransactionEntity) -> Unit = { entity ->
        viewModel.deleteTransaction(entity)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = String.format(deletedLabelTemplate, entity.categoryName),
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreTransaction(entity)
            }
        }
    }

    val scrollToDate: (LocalDate) -> Unit = { date ->
        sharedAppViewModel.selectDate(date)
        val groupIdx = uiState.groups.indexOfFirst { it.date == date }
        if (groupIdx >= 0) {
            coroutineScope.launch {
                val baseOffset = if (isWideScreen) 0 else 1
                listState.animateScrollToItem(baseOffset + groupIdx)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MonthlyWealthCard(
                        yearMonth = uiState.yearMonth,
                        income = uiState.monthIncome,
                        expense = uiState.monthExpense,
                        net = uiState.monthNet,
                        currency = uiState.displayCurrency,
                        onPreviousMonth = sharedAppViewModel::previousMonth,
                        onNextMonth = sharedAppViewModel::nextMonth,
                        onGoToToday = sharedAppViewModel::goToToday
                    )
                    CalendarMonthCard(
                        selectedDate = uiState.selectedDate,
                        days = uiState.days,
                        displayCurrency = uiState.displayCurrency,
                        onDayClick = scrollToDate,
                        onDayDoubleClick = { date ->
                            sharedAppViewModel.selectDate(date)
                            onAddTransactionForDate(date)
                        },
                        onAddForSelectedDate = { onAddTransactionForDate(uiState.selectedDate) }
                    )
                }

                TransactionFeedColumn(
                    groups = uiState.groups,
                    currency = uiState.displayCurrency,
                    listState = listState,
                    onEditTransaction = onEditTransaction,
                    onDeleteTransaction = handleDelete,
                    headerContent = null,
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight()
                )
            }
        } else {
            TransactionFeedColumn(
                groups = uiState.groups,
                currency = uiState.displayCurrency,
                listState = listState,
                onEditTransaction = onEditTransaction,
                onDeleteTransaction = handleDelete,
                headerContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MonthlyWealthCard(
                            yearMonth = uiState.yearMonth,
                            income = uiState.monthIncome,
                            expense = uiState.monthExpense,
                            net = uiState.monthNet,
                            currency = uiState.displayCurrency,
                            onPreviousMonth = sharedAppViewModel::previousMonth,
                            onNextMonth = sharedAppViewModel::nextMonth,
                            onGoToToday = sharedAppViewModel::goToToday
                        )
                        CalendarMonthCard(
                            selectedDate = uiState.selectedDate,
                            days = uiState.days,
                            displayCurrency = uiState.displayCurrency,
                            onDayClick = scrollToDate,
                            onDayDoubleClick = { date ->
                                sharedAppViewModel.selectDate(date)
                                onAddTransactionForDate(date)
                            },
                            onAddForSelectedDate = { onAddTransactionForDate(uiState.selectedDate) }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun MonthlyWealthCard(
    yearMonth: YearMonth,
    income: Double,
    expense: Double,
    net: Double,
    currency: Currency,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val isCurrentMonth = yearMonth == YearMonth.now()

    SignatureHeroSurface(
        startColor = financeColors.emeraldStart,
        endColor = financeColors.emeraldEnd,
        accentGlow = financeColors.goldAccent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            PeriodNavigatorBar(
                label = CalendarHelper.formatMonthYear(yearMonth),
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                previousContentDescription = stringResource(R.string.calendar_prev_month),
                nextContentDescription = stringResource(R.string.calendar_next_month),
                contentColor = Color.White,
                trailingAction = if (!isCurrentMonth) {
                    {
                        Surface(
                            onClick = onGoToToday,
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = stringResource(R.string.today),
                                style = MaterialTheme.typography.labelSmall,
                                color = financeColors.goldAccent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                } else null
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.net_balance),
                style = MaterialTheme.typography.labelMedium,
                color = financeColors.goldAccent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = AmountFormatter.formatCurrency(net, currency, showSign = true),
                style = MaterialTheme.typography.displaySmall.tabular(),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroFlowGlassPill(
                    label = stringResource(R.string.income),
                    amount = AmountFormatter.formatCurrency(income, currency),
                    isIncome = true,
                    modifier = Modifier.weight(1f)
                )
                HeroFlowGlassPill(
                    label = stringResource(R.string.expense),
                    amount = AmountFormatter.formatCurrency(expense, currency),
                    isIncome = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroFlowGlassPill(
    label: String,
    amount: String,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = if (isIncome) Color(0xFF52D1A6) else Color(0xFFFF8A94)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Text(
                    text = amount,
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TransactionFeedColumn(
    groups: List<DailyTransactionGroup>,
    currency: Currency,
    listState: LazyListState,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    headerContent: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = if (headerContent != null) 18.dp else 0.dp,
            end = if (headerContent != null) 18.dp else 0.dp,
            top = 12.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (headerContent != null) {
            item(key = "calendar_header_section") {
                headerContent()
            }
        }

        if (groups.isEmpty()) {
            item(key = "calendar_empty_state") {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = stringResource(R.string.calendar_empty_title),
                    subtitle = stringResource(R.string.calendar_empty_subtitle),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            items(
                items = groups,
                key = { "date_group_${it.date}" }
            ) { group ->
                DailyTransactionGroupCard(
                    group = group,
                    currency = currency,
                    onEditTransaction = onEditTransaction,
                    onDeleteTransaction = onDeleteTransaction
                )
            }
        }
    }
}

@Composable
private fun DailyTransactionGroupCard(
    group: DailyTransactionGroup,
    currency: Currency,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = CalendarHelper.formatMediumDate(group.date),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = AmountFormatter.formatCurrency(group.dailyNet, currency, showSign = true),
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.SemiBold,
                color = if (group.dailyNet >= 0) {
                    FinancialTheme.financeColors.income
                } else {
                    FinancialTheme.financeColors.expense
                }
            )
        }

        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp)
        ) {
            group.items.forEachIndexed { index, item ->
                key(item.entity.id) {
                    SwipeableTransactionRow(
                        item = item,
                        onClick = { onEditTransaction(item.entity.id) },
                        onDelete = { onDeleteTransaction(item.entity) }
                    )
                }
                if (index < group.items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 64.dp, end = 14.dp),
                        thickness = 0.75.dp,
                        color = FinancialTheme.financeColors.divider
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTransactionRow(
    item: DisplayTransaction,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(financeColors.expense)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = Color.White
                )
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryMedallion(
                iconKey = item.iconKey,
                colorArgb = item.colorArgb,
                containerSize = 40.dp,
                iconSize = 20.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.entity.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.entity.note.isNotBlank()) {
                    Text(
                        text = item.entity.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.isConverted) {
                    val origFormatted = AmountFormatter.formatCurrency(
                        item.entity.amount,
                        item.originalCurrency
                    )
                    Text(
                        text = stringResource(R.string.calendar_converted_from, origFormatted),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            val amountColor = if (item.entity.isExpense) financeColors.expense else financeColors.income
            val signedAmount = if (item.entity.isExpense) -item.convertedAmount else item.convertedAmount
            Text(
                text = AmountFormatter.formatCurrency(
                    amount = signedAmount,
                    currency = item.displayCurrency,
                    showSign = true
                ),
                style = MaterialTheme.typography.titleMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
    }
}
