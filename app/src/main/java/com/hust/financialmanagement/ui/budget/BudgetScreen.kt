package com.hust.financialmanagement.ui.budget

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.data.local.BudgetEntity
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.EmptyStateCard
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.shared.SharedAppViewModel
import com.hust.financialmanagement.ui.shared.SignatureHeroSurface
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CalendarHelper
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel,
    sharedAppViewModel: SharedAppViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeYearMonth by sharedAppViewModel.activeYearMonth.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(activeYearMonth) {
        viewModel.syncYearMonth(activeYearMonth)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.budgets_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = CalendarHelper.formatMonthYear(uiState.yearMonth),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openAddDialog,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.budgets_add)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "budget_overview") {
                BudgetOverviewHeroCard(uiState = uiState)
            }

            if (uiState.items.isEmpty()) {
                item(key = "budget_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = stringResource(R.string.budgets_empty_title),
                        subtitle = stringResource(R.string.budgets_empty_subtitle)
                    )
                }
            } else {
                items(uiState.items, key = { it.entity.categoryName }) { item ->
                    BudgetCategoryCard(
                        item = item,
                        currency = uiState.displayCurrency,
                        onEdit = { viewModel.openEditDialog(item.entity) },
                        onDelete = { viewModel.deleteBudget(item.entity) }
                    )
                }
            }
        }
    }

    if (uiState.showEditorDialog) {
        BudgetEditorDialog(
            editing = uiState.editingBudget,
            expenseCategories = uiState.availableExpenseCategories,
            existingBudgetedNames = uiState.items.map { it.entity.categoryName.lowercase() }.toSet(),
            currency = uiState.displayCurrency,
            onDismiss = viewModel::dismissDialog,
            onSave = viewModel::saveBudget
        )
    }
}

@Composable
private fun BudgetOverviewHeroCard(uiState: BudgetUiState) {
    val financeColors = FinancialTheme.financeColors
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.overallRatio,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "overallBudget"
    )
    val barColor = when {
        uiState.totalBudgeted > 0.0 && uiState.totalSpent >= uiState.totalBudgeted -> Color(0xFFFF8A94)
        uiState.overallRatio >= 0.75f -> financeColors.goldAccent
        else -> Color(0xFF52D1A6)
    }

    SignatureHeroSurface(
        startColor = financeColors.emeraldStart,
        endColor = financeColors.emeraldEnd,
        accentGlow = financeColors.goldAccent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.budgets_total_budgeted).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = financeColors.goldAccent
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stringResource(
                            R.string.budgets_safe_per_day,
                            AmountFormatter.formatCurrency(
                                uiState.safeToSpendPerDay,
                                uiState.displayCurrency
                            )
                        ),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = AmountFormatter.formatCurrency(uiState.totalBudgeted, uiState.displayCurrency),
                style = MaterialTheme.typography.displaySmall.tabular(),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${stringResource(R.string.budgets_spent)}: ${
                        AmountFormatter.formatCurrency(uiState.totalSpent, uiState.displayCurrency)
                    }",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = "${stringResource(R.string.budgets_remaining)}: ${
                        AmountFormatter.formatCurrency(
                            uiState.totalRemaining,
                            uiState.displayCurrency,
                            showSign = uiState.totalRemaining < 0
                        )
                    }",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }
        }
    }
}

@Composable
private fun BudgetCategoryCard(
    item: BudgetItemUi,
    currency: Currency,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val statusColor = when (item.status) {
        BudgetStatus.ON_TRACK -> financeColors.income
        BudgetStatus.NEAR_LIMIT -> Color(0xFFD9822B)
        BudgetStatus.OVER_BUDGET -> financeColors.expense
    }
    val statusLabel = when (item.status) {
        BudgetStatus.ON_TRACK -> stringResource(R.string.budgets_status_on_track)
        BudgetStatus.NEAR_LIMIT -> stringResource(R.string.budgets_status_near)
        BudgetStatus.OVER_BUDGET -> stringResource(
            R.string.budgets_status_over,
            AmountFormatter.formatCurrency(item.overAmount, currency)
        )
    }
    val progress by animateFloatAsState(
        targetValue = item.ratio.toFloat().coerceIn(0f, 1f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "catBudgetBar"
    )

    LuxuryCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = AmountFormatter.formatCurrency(item.spentAmount, currency),
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "/ ${AmountFormatter.formatCurrency(item.limitAmount, currency)}",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(statusColor)
                    )
                }
                Text(
                    text = "${(item.ratio * 100.0).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
private fun BudgetEditorDialog(
    editing: BudgetEntity?,
    expenseCategories: List<CategoryItem>,
    existingBudgetedNames: Set<String>,
    currency: Currency,
    onDismiss: () -> Unit,
    onSave: (categoryName: String, limitAmount: Double) -> Unit
) {
    val selectable = remember(editing, expenseCategories, existingBudgetedNames) {
        if (editing != null) {
            expenseCategories.filter { it.name.equals(editing.categoryName, ignoreCase = true) }
        } else {
            expenseCategories.filter { it.name.lowercase() !in existingBudgetedNames }
                .ifEmpty { expenseCategories }
        }
    }
    var selectedCategory by remember(editing) {
        mutableStateOf(editing?.categoryName ?: selectable.firstOrNull()?.name.orEmpty())
    }
    var limitText by remember(editing) {
        mutableStateOf(
            editing?.monthlyLimit?.roundToLong()?.toString().orEmpty()
        )
    }

    val parsedLimit = limitText.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(if (editing == null) R.string.budgets_add else R.string.budgets_edit),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (editing == null) {
                    Text(
                        text = stringResource(R.string.budgets_select_category),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(selectable, key = { it.key }) { cat ->
                            val isSelected = selectedCategory.equals(cat.name, ignoreCase = true)
                            Surface(
                                onClick = { selectedCategory = cat.name },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryMedallion(
                                        iconKey = cat.iconKey,
                                        colorArgb = cat.colorArgb,
                                        containerSize = 32.dp,
                                        iconSize = 16.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = editing.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { ch -> ch.isDigit() }.take(12) },
                    label = { Text(stringResource(R.string.budgets_limit_label, currency.code)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCategory, parsedLimit) },
                enabled = selectedCategory.isNotBlank() && parsedLimit > 0.0
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
