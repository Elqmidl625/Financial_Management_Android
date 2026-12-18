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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hust.financialmanagement.R
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter

@Composable
fun CashflowTrendCard(
    points: List<MonthlyCashflowPoint>,
    currency: Currency,
    modifier: Modifier = Modifier
) {
    val financeColors = FinancialTheme.financeColors
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1.0) ?: 1.0
    }
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    var animTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(points) {
        animTarget = 0f
        animTarget = 1f
    }
    val progress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "cashflowBars"
    )

    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f) }
    val selectedPoint = points.getOrNull(selectedIdx)

    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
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
                    text = stringResource(R.string.report_cashflow_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = financeColors.income, label = stringResource(R.string.income))
                    LegendDot(color = financeColors.expense, label = stringResource(R.string.expense))
                }
            }

            if (selectedPoint != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedPoint.monthLabel} ${selectedPoint.yearMonth.year}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "+${AmountFormatter.formatCurrency(selectedPoint.income, currency)}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = financeColors.income
                            )
                            Text(
                                text = "-${AmountFormatter.formatCurrency(selectedPoint.expense, currency)}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = financeColors.expense
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Y-axis compact labels
                Column(
                    modifier = Modifier
                        .width(38.dp)
                        .height(142.dp)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = AmountFormatter.formatCompact(maxVal),
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = AmountFormatter.formatCompact(maxVal / 2.0),
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(142.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.isNotEmpty()) {
                                    val slot = size.width.toFloat() / points.size
                                    selectedIdx = (offset.x / slot).toInt().coerceIn(0, points.lastIndex)
                                }
                            }
                        }
                ) {
                    for (step in 0..2) {
                        val y = size.height * (step / 2f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.8.dp.toPx(),
                            pathEffect = if (step < 2) dash else null
                        )
                    }

                    if (points.isNotEmpty()) {
                        val slotWidth = size.width / points.size
                        val pairGap = 3.dp.toPx()
                        val barWidth = ((slotWidth * 0.62f - pairGap) / 2f).coerceIn(6.dp.toPx(), 16.dp.toPx())
                        val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())

                        points.forEachIndexed { idx, point ->
                            val isSelected = idx == selectedIdx
                            val groupWidth = barWidth * 2f + pairGap
                            val leftStart = idx * slotWidth + (slotWidth - groupWidth) / 2f

                            val incH = ((point.income / maxVal).toFloat().coerceIn(0f, 1f) * size.height * progress)
                                .coerceAtLeast(if (point.income > 0.0) 4.dp.toPx() else 0f)
                            val expH = ((point.expense / maxVal).toFloat().coerceIn(0f, 1f) * size.height * progress)
                                .coerceAtLeast(if (point.expense > 0.0) 4.dp.toPx() else 0f)

                            val alpha = if (isSelected) 1f else 0.48f

                            if (incH > 0f) {
                                drawRoundRect(
                                    color = financeColors.income.copy(alpha = alpha),
                                    topLeft = Offset(leftStart, size.height - incH),
                                    size = Size(barWidth, incH),
                                    cornerRadius = corner
                                )
                            }
                            if (expH > 0f) {
                                drawRoundRect(
                                    color = financeColors.expense.copy(alpha = alpha),
                                    topLeft = Offset(leftStart + barWidth + pairGap, size.height - expH),
                                    size = Size(barWidth, expH),
                                    cornerRadius = corner
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 38.dp)
            ) {
                points.forEachIndexed { idx, point ->
                    val isSelected = idx == selectedIdx
                    Text(
                        text = point.monthLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
