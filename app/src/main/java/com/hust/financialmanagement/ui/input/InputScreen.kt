package com.hust.financialmanagement.ui.input

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hust.financialmanagement.R
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.shared.CategoryIcons
import com.hust.financialmanagement.ui.shared.CategoryMedallion
import com.hust.financialmanagement.ui.shared.GlassSegmentedControl
import com.hust.financialmanagement.ui.shared.LuxuryCard
import com.hust.financialmanagement.ui.shared.SignatureHeroSurface
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CalendarHelper
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    viewModel: InputViewModel,
    initialDateMillis: Long? = null,
    editingTransactionId: Long? = null,
    showBackButton: Boolean = false,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDatePicker by remember { mutableStateOf(false) }

    val savedMsg = stringResource(R.string.input_saved_snackbar)
    val updatedMsg = stringResource(R.string.input_updated_snackbar)

    LaunchedEffect(initialDateMillis) {
        if (initialDateMillis != null) {
            viewModel.initializeForDate(initialDateMillis)
        }
    }

    LaunchedEffect(editingTransactionId) {
        if (editingTransactionId != null && editingTransactionId > 0L) {
            viewModel.loadTransactionForEdit(editingTransactionId)
        }
    }

    LaunchedEffect(uiState.saveSuccessCount) {
        if (uiState.saveSuccessCount > 0 && !showBackButton) {
            snackbarHostState.showSnackbar(if (uiState.isEditMode) updatedMsg else savedMsg)
        }
    }

    InputScreenContent(
        uiState = uiState,
        showBackButton = showBackButton,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onSelectExpense = viewModel::setExpenseMode,
        onAmountChange = viewModel::updateAmountInput,
        onAddQuickAmount = viewModel::addQuickAmount,
        onClearAmount = viewModel::clearAmount,
        onDateClick = { showDatePicker = true },
        onNoteChange = viewModel::updateNote,
        onCategorySelect = viewModel::selectCategory,
        onSubmit = {
            viewModel.saveTransaction {
                if (showBackButton) onNavigateBack()
            }
        },
        modifier = modifier
    )

    if (showDatePicker) {
        val initialUtcMillis = uiState.date
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.updateDate(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (uiState.showValidationDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissValidationDialog,
            title = {
                Text(
                    text = stringResource(R.string.input_validation_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(
                        if (uiState.isExpense) R.string.input_validation_expense_msg
                        else R.string.input_validation_income_msg
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissValidationDialog) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }
}

@Composable
fun InputScreenContent(
    uiState: InputUiState,
    showBackButton: Boolean,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onSelectExpense: (Boolean) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddQuickAmount: (Long) -> Unit,
    onClearAmount: () -> Unit,
    onDateClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = FinancialTheme.financeColors
    val selectedCategory = uiState.categories.firstOrNull {
        it.name.equals(uiState.selectedCategoryName, ignoreCase = true)
    }
    val ctaColor by animateColorAsState(
        targetValue = if (uiState.isExpense) Color(0xFF171C24) else MaterialTheme.colorScheme.primary,
        animationSpec = tween(220),
        label = "ctaBg"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    // Header with tappable Date pill right on top row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (showBackButton) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = stringResource(
                                    if (uiState.isEditMode) R.string.input_title_edit
                                    else R.string.input_title_new
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Tappable ceramic Date Pill
                        Surface(
                            onClick = onDateClick,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, financeColors.subtleBorder),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = stringResource(R.string.input_date_label),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = CalendarHelper.formatShortDate(uiState.date),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Signature Executive Entry Card with integrated Expense/Income toggle
                    ExecutiveEntryCard(
                        rawDigits = uiState.rawAmountDigits,
                        currency = uiState.activeCurrency,
                        isExpense = uiState.isExpense,
                        onSelectExpense = onSelectExpense,
                        onAmountChange = onAmountChange,
                        onAddQuickAmount = onAddQuickAmount,
                        onClearAmount = onClearAmount
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Clean elevated Note capsule
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            BasicTextField(
                                value = uiState.note,
                                onValueChange = onNoteChange,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done
                                ),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    if (uiState.note.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.input_note_placeholder),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Category",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedCategory != null) {
                            val tint = Color(selectedCategory.colorArgb.toInt())
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = CategoryIcons.iconFor(selectedCategory.iconKey),
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedCategory.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tint
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }

            items(
                items = uiState.categories,
                key = { it.key }
            ) { category ->
                CategoryGridTile(
                    category = category,
                    selected = uiState.selectedCategoryName.equals(category.name, ignoreCase = true),
                    onClick = { onCategorySelect(category.name) }
                )
            }

            // Live Budget Alert + Elevated Primary CTA Button
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    AnimatedVisibility(visible = uiState.budgetAlert != null) {
                        uiState.budgetAlert?.let { alert ->
                            val alertTint = if (alert.isOverBudget) {
                                financeColors.expense
                            } else {
                                Color(0xFFD9822B)
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 6.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = alertTint.copy(alpha = 0.12f),
                                border = BorderStroke(0.75.dp, alertTint.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = alertTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (alert.isOverBudget) {
                                            stringResource(
                                                R.string.input_budget_over_warning,
                                                alert.categoryName,
                                                AmountFormatter.formatCurrency(
                                                    alert.overByAmount,
                                                    uiState.activeCurrency
                                                )
                                            )
                                        } else {
                                            stringResource(
                                                R.string.input_budget_near_warning,
                                                alert.categoryName,
                                                alert.projectedPercent,
                                                AmountFormatter.formatCurrency(
                                                    alert.limitAmount,
                                                    uiState.activeCurrency
                                                )
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = alertTint
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = ctaColor.copy(alpha = 0.35f),
                                spotColor = ctaColor.copy(alpha = 0.35f)
                            ),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ctaColor,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                uiState.isEditMode -> stringResource(R.string.input_update_transaction)
                                uiState.isExpense -> stringResource(R.string.input_add_expense)
                                else -> stringResource(R.string.input_add_income)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

private data class QuickAmountPreset(val label: String, val delta: Long)

private fun quickPresetsFor(currency: Currency): List<QuickAmountPreset> = when (currency) {
    Currency.VND -> listOf(
        QuickAmountPreset("+50K", 50_000L),
        QuickAmountPreset("+100K", 100_000L),
        QuickAmountPreset("+200K", 200_000L),
        QuickAmountPreset("+500K", 500_000L)
    )
    Currency.KRW -> listOf(
        QuickAmountPreset("+5K", 5_000L),
        QuickAmountPreset("+10K", 10_000L),
        QuickAmountPreset("+50K", 50_000L),
        QuickAmountPreset("+100K", 100_000L)
    )
    Currency.JPY -> listOf(
        QuickAmountPreset("+500", 500L),
        QuickAmountPreset("+1K", 1_000L),
        QuickAmountPreset("+5K", 5_000L),
        QuickAmountPreset("+10K", 10_000L)
    )
    else -> listOf(
        QuickAmountPreset("+10", 10L),
        QuickAmountPreset("+25", 25L),
        QuickAmountPreset("+50", 50L),
        QuickAmountPreset("+100", 100L)
    )
}

@Composable
private fun ExecutiveEntryCard(
    rawDigits: String,
    currency: Currency,
    isExpense: Boolean,
    onSelectExpense: (Boolean) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddQuickAmount: (Long) -> Unit,
    onClearAmount: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val formatted = AmountFormatter.formatInputDigits(rawDigits)
    val textFieldValue = TextFieldValue(
        text = formatted,
        selection = TextRange(formatted.length)
    )

    val gradStart by animateColorAsState(
        targetValue = if (isExpense) financeColors.obsidianStart else financeColors.emeraldStart,
        animationSpec = tween(280),
        label = "entryStart"
    )
    val gradEnd by animateColorAsState(
        targetValue = if (isExpense) financeColors.obsidianEnd else financeColors.emeraldEnd,
        animationSpec = tween(280),
        label = "entryEnd"
    )
    val signTint by animateColorAsState(
        targetValue = if (isExpense) Color(0xFFFF8A94) else Color(0xFF52D1A6),
        animationSpec = tween(240),
        label = "entrySign"
    )
    val presets = remember(currency) { quickPresetsFor(currency) }

    SignatureHeroSurface(
        startColor = gradStart,
        endColor = gradEnd,
        accentGlow = signTint,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            // Integrated frosted Expense / Income toggle right inside the card
            GlassSegmentedControl(
                leftLabel = stringResource(R.string.expense),
                rightLabel = stringResource(R.string.income),
                isLeftSelected = isExpense,
                onSelectLeft = onSelectExpense
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Currency label + clear icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currency.code} · ${currency.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = financeColors.goldAccent
                )
                if (formatted.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onClearAmount),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear amount",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Expressive Plus Jakarta Sans Amount Entry
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isExpense) "-" else "+",
                    style = MaterialTheme.typography.displaySmall.tabular(),
                    color = signTint,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { updated -> onAmountChange(updated.text) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        textStyle = MaterialTheme.typography.displayMedium.tabular().copy(
                            color = Color.White,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(signTint),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.Center) {
                                if (formatted.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.input_amount_placeholder),
                                        style = MaterialTheme.typography.displayMedium.tabular(),
                                        color = Color.White.copy(alpha = 0.28f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
                Text(
                    text = currency.symbol,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    Surface(
                        onClick = { onAddQuickAmount(preset.delta) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridTile(
    category: CategoryItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val categoryColor = Color(category.colorArgb.toInt())
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            categoryColor.copy(alpha = 0.11f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(160),
        label = "tileBg"
    )
    val shape = RoundedCornerShape(18.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .shadow(
                elevation = if (selected) 0.dp else 2.dp,
                shape = shape,
                ambientColor = financeColors.cardShadow,
                spotColor = financeColors.cardShadow
            )
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 1.75.dp else 0.6.dp,
            color = if (selected) categoryColor else financeColors.subtleBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CategoryMedallion(
                iconKey = category.iconKey,
                colorArgb = category.colorArgb,
                containerSize = 38.dp,
                iconSize = 19.dp
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) categoryColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
