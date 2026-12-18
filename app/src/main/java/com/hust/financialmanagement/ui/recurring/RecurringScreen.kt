package com.hust.financialmanagement.ui.recurring

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.data.local.RecurringTransactionEntity
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.model.DefaultCategories
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.EmptyStateCard
import com.hust.financialmanagement.ui.shared.ExpenseIncomeSegmentedToggle
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.work.FinanceWorkScheduler
import com.hust.financialmanagement.work.ReminderNotificationHelper
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringScreen(
    viewModel: RecurringViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val processedTemplate = stringResource(R.string.recurring_processed_snackbar)
    val noneDueMsg = stringResource(R.string.recurring_none_due_snackbar)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setReminderEnabled(true)
            FinanceWorkScheduler.scheduleDailyReminder(context, uiState.reminderHour)
        }
    }

    val testPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderNotificationHelper.showDailyReminder(context)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.recurring_title),
                        style = MaterialTheme.typography.titleLarge
                    )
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
                    contentDescription = stringResource(R.string.recurring_add)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "daily_reminder_card") {
                DailyReminderCard(
                    enabled = uiState.reminderEnabled,
                    selectedHour = uiState.reminderHour,
                    onToggle = { checked ->
                        if (checked) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setReminderEnabled(true)
                                FinanceWorkScheduler.scheduleDailyReminder(context, uiState.reminderHour)
                            }
                        } else {
                            viewModel.setReminderEnabled(false)
                            FinanceWorkScheduler.cancelDailyReminder(context)
                        }
                    },
                    onSelectHour = { hour ->
                        viewModel.setReminderHour(hour)
                        if (uiState.reminderEnabled) {
                            FinanceWorkScheduler.scheduleDailyReminder(context, hour)
                        }
                    },
                    onTestReminder = {
                        val shown = ReminderNotificationHelper.showDailyReminder(context)
                        if (!shown && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            testPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }

            item(key = "recurring_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recurring_rules_header),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = {
                            viewModel.processDueNow { count ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (count > 0) String.format(processedTemplate, count)
                                        else noneDueMsg
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.recurring_run_due),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (uiState.rules.isEmpty()) {
                item(key = "recurring_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.Repeat,
                        title = stringResource(R.string.recurring_empty_title),
                        subtitle = stringResource(R.string.recurring_empty_subtitle)
                    )
                }
            } else {
                item(key = "recurring_sheet") {
                    val catLookup = uiState.allCategories.associateBy { "${it.isIncome}_${it.name.lowercase()}" }
                    LuxuryCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        uiState.rules.forEachIndexed { idx, rule ->
                            val isIncome = !rule.isExpense
                            val matched = catLookup["${isIncome}_${rule.categoryName.lowercase()}"]
                                ?: DefaultCategories.findDefault(rule.categoryName, isIncome)
                            RecurringRuleRow(
                                rule = rule,
                                iconKey = matched?.iconKey ?: "repeat",
                                colorArgb = matched?.colorArgb ?: if (rule.isExpense) 0xFFD44350 else 0xFF0D9468,
                                onToggle = { active -> viewModel.toggleRuleActive(rule, active) },
                                onClick = { viewModel.openEditDialog(rule) },
                                onDelete = { viewModel.deleteRule(rule) }
                            )
                            if (idx < uiState.rules.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 66.dp, end = 14.dp),
                                    thickness = 0.75.dp,
                                    color = FinancialTheme.financeColors.divider
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEditorDialog) {
        RecurringRuleEditorDialog(
            editing = uiState.editingRule,
            allCategories = uiState.allCategories,
            currency = uiState.displayCurrency,
            onDismiss = viewModel::dismissDialog,
            onSave = viewModel::saveRule
        )
    }
}

@Composable
private fun DailyReminderCard(
    enabled: Boolean,
    selectedHour: Int,
    onToggle: (Boolean) -> Unit,
    onSelectHour: (Int) -> Unit,
    onTestReminder: () -> Unit
) {
    val presetHours = listOf(19, 20, 21, 22)

    LuxuryCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.recurring_reminder_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.recurring_reminder_sub, selectedHour),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                presetHours.forEach { hour ->
                    val isSelected = selectedHour == hour
                    Surface(
                        onClick = { onSelectHour(hour) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${hour}:00",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
                TextButton(onClick = onTestReminder) {
                    Text(
                        text = stringResource(R.string.recurring_test_notification),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun RecurringRuleRow(
    rule: RecurringTransactionEntity,
    iconKey: String,
    colorArgb: Long,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val currency = Currency.fromCode(rule.currencyCode)
    val amountColor = if (rule.isExpense) financeColors.expense else financeColors.income
    val signed = if (rule.isExpense) -rule.amount else rule.amount

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryMedallion(
            iconKey = iconKey,
            colorArgb = colorArgb,
            containerSize = 40.dp,
            iconSize = 20.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rule.categoryName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.recurring_day_of_month, rule.dayOfMonth),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = AmountFormatter.formatCurrency(signed, currency, showSign = true),
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
        Switch(
            checked = rule.isActive,
            onCheckedChange = onToggle
        )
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
}

@Composable
private fun RecurringRuleEditorDialog(
    editing: RecurringTransactionEntity?,
    allCategories: List<CategoryItem>,
    currency: Currency,
    onDismiss: () -> Unit,
    onSave: (categoryName: String, amount: Double, note: String, isExpense: Boolean, dayOfMonth: Int) -> Unit
) {
    var isExpense by remember(editing) { mutableStateOf(editing?.isExpense ?: true) }
    val filteredCategories = remember(isExpense, allCategories) {
        allCategories.filter { it.isIncome == !isExpense }
    }
    var selectedCategory by remember(editing, isExpense) {
        val initial = editing?.categoryName?.takeIf { name ->
            filteredCategories.any { it.name.equals(name, ignoreCase = true) }
        } ?: filteredCategories.firstOrNull()?.name.orEmpty()
        mutableStateOf(initial)
    }
    var amountText by remember(editing) {
        mutableStateOf(editing?.amount?.roundToLong()?.toString().orEmpty())
    }
    var dayText by remember(editing) {
        mutableStateOf((editing?.dayOfMonth ?: 1).toString())
    }
    var noteText by remember(editing) {
        mutableStateOf(editing?.note.orEmpty())
    }

    val parsedAmount = amountText.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
    val parsedDay = dayText.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 28) ?: 1

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(if (editing == null) R.string.recurring_add else R.string.recurring_edit),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExpenseIncomeSegmentedToggle(
                    isExpense = isExpense,
                    onSelectExpense = { isExpense = it }
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 130.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredCategories, key = { it.key }) { cat ->
                        val selected = selectedCategory.equals(cat.name, ignoreCase = true)
                        Surface(
                            onClick = { selectedCategory = cat.name },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryMedallion(
                                    iconKey = cat.iconKey,
                                    colorArgb = cat.colorArgb,
                                    containerSize = 28.dp,
                                    iconSize = 15.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("${stringResource(R.string.input_amount_label)} (${currency.code})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text(stringResource(R.string.recurring_day_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.input_note_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCategory, parsedAmount, noteText, isExpense, parsedDay) },
                enabled = selectedCategory.isNotBlank() && parsedAmount > 0.0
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
