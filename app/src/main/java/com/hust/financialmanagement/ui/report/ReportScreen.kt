package com.hust.financialmanagement.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.PieChartOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.EmptyStateCard
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.shared.PeriodNavigatorBar
import com.hust.financialmanagement.ui.shared.SegmentedPillControl
import com.hust.financialmanagement.ui.shared.SharedAppViewModel
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CalendarHelper
import com.hust.financialmanagement.util.ReportExporter
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    sharedAppViewModel: SharedAppViewModel,
    isWideScreen: Boolean,
    onCategoryClick: (categoryName: String, isExpense: Boolean, isMonthlyMode: Boolean) -> Unit,
    onOpenBudgets: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeYearMonth by sharedAppViewModel.activeYearMonth.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val noExportMsg = stringResource(R.string.report_no_export_data)

    var selectedSliceId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeYearMonth) {
        viewModel.syncYearMonth(activeYearMonth)
    }

    LaunchedEffect(uiState.yearMonth, uiState.isMonthlyMode, uiState.isExpenseSelected) {
        selectedSliceId = null
    }

    val periodLabel = if (uiState.isMonthlyMode) {
        CalendarHelper.formatMonthYear(uiState.yearMonth)
    } else {
        uiState.yearMonth.year.toString()
    }

    val onExportCsv: () -> Unit = {
        if (uiState.periodTransactions.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar(noExportMsg) }
        } else {
            val csv = ReportExporter.buildCsvContent(
                transactions = uiState.periodTransactions,
                displayCurrency = uiState.displayCurrency,
                ratesFromUsd = uiState.ratesFromUsd
            )
            ReportExporter.shareCsvFile(
                context = context,
                yearMonth = uiState.yearMonth,
                isMonthlyMode = uiState.isMonthlyMode,
                csvContent = csv
            )
        }
    }

    val onShareSummary: () -> Unit = {
        val text = ReportExporter.buildSummaryText(
            periodLabel = periodLabel,
            totalIncome = uiState.totalIncome,
            totalExpense = uiState.totalExpense,
            savingsRatePercent = uiState.insights.savingsRatePercent,
            topCategories = uiState.breakdowns,
            currency = uiState.displayCurrency
        )
        ReportExporter.shareTextSummary(
            context = context,
            periodLabel = periodLabel,
            summaryText = text
        )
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
                    ReportHeaderAndNavigator(
                        uiState = uiState,
                        onSelectMonthly = viewModel::setMonthlyMode,
                        onPreviousPeriod = {
                            if (uiState.isMonthlyMode) sharedAppViewModel.previousMonth()
                            else sharedAppViewModel.previousYear()
                        },
                        onNextPeriod = {
                            if (uiState.isMonthlyMode) sharedAppViewModel.nextMonth()
                            else sharedAppViewModel.nextYear()
                        },
                        onExportCsv = onExportCsv,
                        onShareSummary = onShareSummary
                    )
                    ReportAnalyticsCard(
                        uiState = uiState,
                        selectedSliceId = selectedSliceId,
                        onSelectSliceId = { selectedSliceId = it },
                        onSelectExpense = viewModel::setExpenseSelected
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SmartInsightsCard(
                            insights = uiState.insights,
                            onOpenBudgets = onOpenBudgets
                        )
                    }
                    item {
                        CashflowTrendCard(
                            points = uiState.cashflowSeries,
                            currency = uiState.displayCurrency
                        )
                    }
                    item {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    item {
                        CategoryBreakdownSection(
                            breakdowns = uiState.breakdowns,
                            currency = uiState.displayCurrency,
                            selectedSliceId = selectedSliceId,
                            onCategoryClick = { item ->
                                onCategoryClick(item.name, item.isExpense, uiState.isMonthlyMode)
                            }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "report_header") {
                    ReportHeaderAndNavigator(
                        uiState = uiState,
                        onSelectMonthly = viewModel::setMonthlyMode,
                        onPreviousPeriod = {
                            if (uiState.isMonthlyMode) sharedAppViewModel.previousMonth()
                            else sharedAppViewModel.previousYear()
                        },
                        onNextPeriod = {
                            if (uiState.isMonthlyMode) sharedAppViewModel.nextMonth()
                            else sharedAppViewModel.nextYear()
                        },
                        onExportCsv = onExportCsv,
                        onShareSummary = onShareSummary
                    )
                }

                item(key = "report_insights") {
                    SmartInsightsCard(
                        insights = uiState.insights,
                        onOpenBudgets = onOpenBudgets
                    )
                }

                item(key = "report_analytics_card") {
                    ReportAnalyticsCard(
                        uiState = uiState,
                        selectedSliceId = selectedSliceId,
                        onSelectSliceId = { selectedSliceId = it },
                        onSelectExpense = viewModel::setExpenseSelected
                    )
                }

                item(key = "report_cashflow_trend") {
                    CashflowTrendCard(
                        points = uiState.cashflowSeries,
                        currency = uiState.displayCurrency
                    )
                }

                item(key = "report_breakdown_label") {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }

                item(key = "report_breakdown_list") {
                    CategoryBreakdownSection(
                        breakdowns = uiState.breakdowns,
                        currency = uiState.displayCurrency,
                        selectedSliceId = selectedSliceId,
                        onCategoryClick = { item ->
                            onCategoryClick(item.name, item.isExpense, uiState.isMonthlyMode)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportHeaderAndNavigator(
    uiState: ReportUiState,
    onSelectMonthly: (Boolean) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onExportCsv: () -> Unit,
    onShareSummary: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.report_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.6.dp, financeColors.subtleBorder),
                    shadowElevation = 2.dp
                ) {
                    Row {
                        IconButton(
                            onClick = onShareSummary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.report_share_summary),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onExportCsv,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = stringResource(R.string.report_export_csv),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                SegmentedPillControl(
                    leftLabel = stringResource(R.string.report_each_month),
                    rightLabel = stringResource(R.string.report_each_year),
                    isLeftSelected = uiState.isMonthlyMode,
                    onSelectLeft = onSelectMonthly,
                    height = 36.dp,
                    modifier = Modifier.width(148.dp)
                )
            }
        }

        PeriodNavigatorBar(
            label = if (uiState.isMonthlyMode) {
                CalendarHelper.formatMonthYear(uiState.yearMonth)
            } else {
                uiState.yearMonth.year.toString()
            },
            onPrevious = onPreviousPeriod,
            onNext = onNextPeriod,
            previousContentDescription = stringResource(
                if (uiState.isMonthlyMode) R.string.calendar_prev_month else R.string.report_prev_year
            ),
            nextContentDescription = stringResource(
                if (uiState.isMonthlyMode) R.string.calendar_next_month else R.string.report_next_year
            )
        )
    }
}

@Composable
private fun SmartInsightsCard(
    insights: ReportInsights,
    onOpenBudgets: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val savingsRate = insights.savingsRatePercent
    val changePct = insights.expenseChangePercent

    LuxuryCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.report_insights_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Quick shortcut pill to Monthly Budgets
                Surface(
                    onClick = onOpenBudgets,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Budgets",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Savings Rate Highlight Pill
                val rateColor = when {
                    savingsRate == null -> MaterialTheme.colorScheme.onSurfaceVariant
                    savingsRate >= 20 -> financeColors.income
                    savingsRate >= 0 -> MaterialTheme.colorScheme.secondary
                    else -> financeColors.expense
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = rateColor.copy(alpha = 0.11f),
                    modifier = Modifier.width(104.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = savingsRate?.let { "$it%" } ?: "—",
                            style = MaterialTheme.typography.headlineSmall.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = rateColor
                        )
                        Text(
                            text = stringResource(R.string.report_savings_rate),
                            style = MaterialTheme.typography.labelSmall,
                            color = rateColor
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (changePct != null) {
                        val isDown = changePct < 0
                        val trendColor = if (isDown) financeColors.income else financeColors.expense
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDown) {
                                    Icons.AutoMirrored.Rounded.TrendingDown
                                } else {
                                    Icons.AutoMirrored.Rounded.TrendingUp
                                },
                                contentDescription = null,
                                tint = trendColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when {
                                    changePct < 0 -> stringResource(
                                        R.string.report_spending_down,
                                        abs(changePct),
                                        insights.previousPeriodLabel
                                    )
                                    changePct > 0 -> stringResource(
                                        R.string.report_spending_up,
                                        changePct,
                                        insights.previousPeriodLabel
                                    )
                                    else -> stringResource(
                                        R.string.report_spending_even,
                                        insights.previousPeriodLabel
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (insights.topExpenseCategory != null) {
                        Text(
                            text = stringResource(
                                R.string.report_top_category_insight,
                                insights.topExpenseCategory,
                                insights.topExpensePercent
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (changePct == null) {
                        Text(
                            text = stringResource(R.string.report_no_data_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportAnalyticsCard(
    uiState: ReportUiState,
    selectedSliceId: String?,
    onSelectSliceId: (String?) -> Unit,
    onSelectExpense: (Boolean) -> Unit
) {
    val financeColors = FinancialTheme.financeColors

    LuxuryCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            UnderlineTab(
                label = stringResource(R.string.expense),
                selected = uiState.isExpenseSelected,
                indicatorColor = financeColors.expense,
                onClick = { onSelectExpense(true) },
                modifier = Modifier.weight(1f)
            )
            UnderlineTab(
                label = stringResource(R.string.income),
                selected = !uiState.isExpenseSelected,
                indicatorColor = financeColors.income,
                onClick = { onSelectExpense(false) },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(thickness = 0.75.dp, color = financeColors.divider)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedDonutChart(
                breakdowns = uiState.breakdowns,
                totalAmount = uiState.activeTypeTotal,
                currency = uiState.displayCurrency,
                animationKey = "${uiState.yearMonth}_${uiState.isMonthlyMode}_${uiState.isExpenseSelected}",
                selectedSliceId = selectedSliceId,
                onSelectSliceId = onSelectSliceId
            )
        }

        HorizontalDivider(thickness = 0.75.dp, color = financeColors.divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReportSummaryCell(
                label = stringResource(R.string.income),
                value = AmountFormatter.formatCurrency(uiState.totalIncome, uiState.displayCurrency),
                valueColor = financeColors.income,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                thickness = 0.75.dp,
                color = financeColors.divider,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            ReportSummaryCell(
                label = stringResource(R.string.expense),
                value = AmountFormatter.formatCurrency(uiState.totalExpense, uiState.displayCurrency),
                valueColor = financeColors.expense,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                thickness = 0.75.dp,
                color = financeColors.divider,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            ReportSummaryCell(
                label = stringResource(R.string.net_balance),
                value = AmountFormatter.formatCurrency(
                    uiState.netTotal,
                    uiState.displayCurrency,
                    showSign = true
                ),
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun UnderlineTab(
    label: String,
    selected: Boolean,
    indicatorColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(top = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.5.dp)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                .background(if (selected) indicatorColor else Color.Transparent)
        )
    }
}

@Composable
private fun ReportSummaryCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.tabular(),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryBreakdownSection(
    breakdowns: List<CategoryBreakdown>,
    currency: Currency,
    selectedSliceId: String?,
    onCategoryClick: (CategoryBreakdown) -> Unit
) {
    if (breakdowns.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.PieChartOutline,
            title = stringResource(R.string.report_no_data_title),
            subtitle = stringResource(R.string.report_no_data_subtitle)
        )
        return
    }

    LuxuryCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp)
    ) {
        breakdowns.forEachIndexed { index, item ->
            val isHighlighted = when (selectedSliceId) {
                null -> false
                "__OTHER__" -> index >= 5
                else -> item.name == selectedSliceId
            }
            CategoryBreakdownRow(
                item = item,
                currency = currency,
                isHighlighted = isHighlighted,
                onClick = { onCategoryClick(item) }
            )
            if (index < breakdowns.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 64.dp, end = 14.dp),
                    thickness = 0.75.dp,
                    color = FinancialTheme.financeColors.divider
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategoryBreakdown,
    currency: Currency,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val barColor = Color(item.colorArgb.toInt())
    val fraction = (item.percentage / 100.0).toFloat().coerceIn(0f, 1f)
    val rowBg = if (isHighlighted) barColor.copy(alpha = 0.08f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryMedallion(
            iconKey = item.iconKey,
            colorArgb = item.colorArgb,
            containerSize = 38.dp,
            iconSize = 19.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AmountFormatter.formatCurrency(item.amount, currency),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(4.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                    )
                }
                Text(
                    text = "${item.percentage.roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}
