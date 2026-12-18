package com.hust.financialmanagement.ui.report

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.EmptyStateCard
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.shared.SignatureHeroSurface
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryBarChartScreen(
    viewModel: CategoryBarChartViewModel,
    categoryName: String,
    isExpense: Boolean,
    isMonthlyMode: Boolean,
    activeYear: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(categoryName, isExpense, isMonthlyMode, activeYear) {
        viewModel.configure(
            categoryName = categoryName,
            isExpense = isExpense,
            isMonthlyMode = isMonthlyMode,
            activeYear = activeYear
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val financeColors = FinancialTheme.financeColors
    val accent = if (uiState.isExpense) financeColors.expense else financeColors.income

    val defaultPeakIndex = remember(uiState.bars) {
        uiState.bars.withIndex()
            .filter { it.value.amount > 0.0 }
            .maxByOrNull { it.value.amount }
            ?.index
    }
    var selectedBarIndex by remember(uiState.bars) { mutableStateOf(defaultPeakIndex) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryMedallion(
                            iconKey = uiState.iconKey,
                            colorArgb = uiState.colorArgb,
                            containerSize = 34.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = uiState.categoryName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(
                                    if (uiState.isExpense) R.string.chart_expense_analysis
                                    else R.string.chart_income_analysis
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Signature KPI Hero Card matching Input, Calendar & More
            item(key = "kpi_strip") {
                SignatureHeroSurface(
                    startColor = if (uiState.isExpense) financeColors.obsidianStart else financeColors.emeraldStart,
                    endColor = if (uiState.isExpense) financeColors.obsidianEnd else financeColors.emeraldEnd,
                    accentGlow = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 8.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KpiMetricCell(
                            label = stringResource(R.string.chart_stat_total),
                            value = AmountFormatter.formatCurrency(uiState.totalAmount, uiState.displayCurrency),
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.68f),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 0.75.dp,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        KpiMetricCell(
                            label = stringResource(R.string.chart_stat_average),
                            value = AmountFormatter.formatCurrency(uiState.averageAmount, uiState.displayCurrency),
                            valueColor = Color.White,
                            labelColor = Color.White.copy(alpha = 0.68f),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            thickness = 0.75.dp,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        KpiMetricCell(
                            label = stringResource(R.string.chart_stat_peak),
                            value = AmountFormatter.formatCurrency(uiState.peakAmount, uiState.displayCurrency),
                            valueColor = financeColors.goldAccent,
                            labelColor = Color.White.copy(alpha = 0.68f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "bar_chart_card") {
                if (uiState.totalAmount <= 0.0) {
                    EmptyStateCard(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.report_no_data_title),
                        subtitle = stringResource(R.string.chart_no_activity)
                    )
                } else {
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uiState.isMonthlyMode) {
                                        stringResource(R.string.chart_monthly_trend, uiState.activeYear)
                                    } else {
                                        stringResource(R.string.chart_yearly_trend)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                selectedBarIndex?.let { idx ->
                                    uiState.bars.getOrNull(idx)?.let { activeBar ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surfaceContainer
                                        ) {
                                            Text(
                                                text = "${activeBar.periodLabel} · ${
                                                    AmountFormatter.formatCurrency(
                                                        activeBar.amount,
                                                        uiState.displayCurrency
                                                    )
                                                }",
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                                fontWeight = FontWeight.SemiBold,
                                                color = accent,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 4.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            AnimatedBarChart(
                                bars = uiState.bars,
                                peakAmount = uiState.peakAmount,
                                barColor = accent,
                                selectedIndex = selectedBarIndex,
                                onSelectIndex = { selectedBarIndex = it }
                            )
                        }
                    }
                }
            }

            item(key = "details_header") {
                Text(
                    text = "Period breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            item(key = "details_unified_card") {
                LuxuryCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large),
                    shape = MaterialTheme.shapes.large
                ) {
                    uiState.bars.forEachIndexed { idx, bar ->
                        val isSelected = selectedBarIndex == idx
                        val ratio = if (uiState.peakAmount > 0.0) {
                            (bar.amount / uiState.peakAmount).toFloat().coerceIn(0f, 1f)
                        } else 0f

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) accent.copy(alpha = 0.06f) else Color.Transparent
                                )
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bar.periodLabel,
                                style = MaterialTheme.typography.titleSmall.tabular(),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(44.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                if (ratio > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (isSelected) accent else accent.copy(alpha = 0.65f)
                                            )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = AmountFormatter.formatCurrency(bar.amount, uiState.displayCurrency),
                                style = MaterialTheme.typography.titleSmall.tabular(),
                                fontWeight = if (bar.amount > 0.0) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (bar.amount > 0.0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        if (idx < uiState.bars.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                thickness = 0.75.dp,
                                color = financeColors.divider
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AnimatedBarChart(
    bars: List<PeriodBarItem>,
    peakAmount: Double,
    barColor: Color,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit
) {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(bars) {
        target = 0f
        target = 1f
    }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "barGrowth"
    )
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant
    val trackColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f)
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(38.dp)
                    .height(172.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = AmountFormatter.formatCompact(peakAmount),
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = AmountFormatter.formatCompact(peakAmount / 2.0),
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp)
                    .pointerInput(bars) {
                        detectTapGestures { offset ->
                            if (bars.isNotEmpty()) {
                                val slotWidth = size.width.toFloat() / bars.size
                                val tapped = (offset.x / slotWidth)
                                    .toInt()
                                    .coerceIn(0, bars.lastIndex)
                                onSelectIndex(tapped)
                            }
                        }
                    }
            ) {
                for (step in 0..2) {
                    val y = size.height * (step / 2f)
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.8.dp.toPx(),
                        pathEffect = if (step < 2) dashEffect else null
                    )
                }

                if (bars.isNotEmpty() && peakAmount > 0.0) {
                    val slotWidth = size.width / bars.size
                    val barWidth = (slotWidth * 0.52f).coerceIn(8.dp.toPx(), 24.dp.toPx())
                    val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                    bars.forEachIndexed { index, item ->
                        val left = index * slotWidth + (slotWidth - barWidth) / 2f

                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = corner
                        )

                        val ratio = (item.amount / peakAmount).toFloat().coerceIn(0f, 1f) * progress
                        val barHeight = (size.height * ratio).coerceAtLeast(
                            if (item.amount > 0.0) 6.dp.toPx() else 0f
                        )
                        if (barHeight > 0f) {
                            val top = size.height - barHeight
                            val isSelected = selectedIndex == index
                            val fill = if (isSelected) barColor else barColor.copy(alpha = 0.32f)

                            drawRoundRect(
                                color = fill,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = corner
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 38.dp)
        ) {
            bars.forEachIndexed { index, bar ->
                val isSelected = selectedIndex == index
                Text(
                    text = bar.periodLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
