package com.hust.financialmanagement.ui.navigation

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.hust.financialmanagement.R

enum class TopLevelDestination(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
) {
    Input(R.string.nav_input, Icons.Rounded.AddCircleOutline),
    Calendar(R.string.nav_calendar, Icons.Rounded.CalendarMonth),
    Report(R.string.nav_report, Icons.Rounded.DonutLarge),
    More(R.string.nav_more, Icons.Rounded.Tune)
}

object DetailRoutes {
    const val ADD_FOR_DATE_ARG = "dateMillis"
    const val ADD_FOR_DATE_PATTERN = "input_for_date/{$ADD_FOR_DATE_ARG}"

    const val EDIT_TX_ARG = "transactionId"
    const val EDIT_TX_PATTERN = "edit_transaction/{$EDIT_TX_ARG}"

    const val CHART_CATEGORY_ARG = "categoryName"
    const val CHART_IS_EXPENSE_ARG = "isExpense"
    const val CHART_IS_MONTHLY_ARG = "isMonthlyMode"
    const val CATEGORY_CHART_PATTERN =
        "category_chart/{$CHART_CATEGORY_ARG}/{$CHART_IS_EXPENSE_ARG}/{$CHART_IS_MONTHLY_ARG}"

    const val CUSTOM_CATEGORIES = "custom_categories"
    const val CURRENCY_SELECTION = "currency_selection"
    const val BUDGETS = "budgets"
    const val RECURRING = "recurring"

    fun addForDate(dateMillis: Long): String = "input_for_date/$dateMillis"

    fun editTransaction(transactionId: Long): String = "edit_transaction/$transactionId"

    fun categoryChart(
        categoryName: String,
        isExpense: Boolean,
        isMonthlyMode: Boolean
    ): String = "category_chart/${Uri.encode(categoryName)}/$isExpense/$isMonthlyMode"
}
