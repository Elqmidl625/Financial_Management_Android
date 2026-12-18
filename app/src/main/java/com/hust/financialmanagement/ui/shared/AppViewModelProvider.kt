package com.hust.financialmanagement.ui.shared

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hust.financialmanagement.FinancialManagementApplication
import com.hust.financialmanagement.ui.budget.BudgetViewModel
import com.hust.financialmanagement.ui.calendar.CalendarViewModel
import com.hust.financialmanagement.ui.input.InputViewModel
import com.hust.financialmanagement.ui.more.CurrencyViewModel
import com.hust.financialmanagement.ui.more.CustomCategoryViewModel
import com.hust.financialmanagement.ui.more.MoreViewModel
import com.hust.financialmanagement.ui.recurring.RecurringViewModel
import com.hust.financialmanagement.ui.report.CategoryBarChartViewModel
import com.hust.financialmanagement.ui.report.ReportViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val container = financialApp().container
            SharedAppViewModel(
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository,
                demoDataRepository = container.demoDataRepository,
                recurringRepository = container.recurringRepository
            )
        }
        initializer {
            val container = financialApp().container
            InputViewModel(
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository,
                budgetRepository = container.budgetRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            CalendarViewModel(
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            ReportViewModel(
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            CategoryBarChartViewModel(
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            MoreViewModel(
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                budgetRepository = container.budgetRepository,
                recurringRepository = container.recurringRepository,
                userPreferencesRepository = container.userPreferencesRepository
            )
        }
        initializer {
            val container = financialApp().container
            CustomCategoryViewModel(
                categoryRepository = container.categoryRepository
            )
        }
        initializer {
            val container = financialApp().container
            CurrencyViewModel(
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            BudgetViewModel(
                budgetRepository = container.budgetRepository,
                transactionRepository = container.transactionRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository,
                exchangeRateRepository = container.exchangeRateRepository
            )
        }
        initializer {
            val container = financialApp().container
            RecurringViewModel(
                recurringRepository = container.recurringRepository,
                categoryRepository = container.categoryRepository,
                userPreferencesRepository = container.userPreferencesRepository
            )
        }
    }
}

private fun CreationExtras.financialApp(): FinancialManagementApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as FinancialManagementApplication
