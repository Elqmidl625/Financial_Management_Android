package com.hust.financialmanagement.di

import android.content.Context
import com.hust.financialmanagement.data.local.AppDatabase
import com.hust.financialmanagement.data.local.DataStoreUserPreferencesRepository
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.local.financialDataStore
import com.hust.financialmanagement.data.remote.ExchangeRateApi
import com.hust.financialmanagement.data.repository.BudgetRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.DemoDataRepository
import com.hust.financialmanagement.data.repository.ExchangeRateRepository
import com.hust.financialmanagement.data.repository.NetworkExchangeRateRepository
import com.hust.financialmanagement.data.repository.OfflineBudgetRepository
import com.hust.financialmanagement.data.repository.OfflineCategoryRepository
import com.hust.financialmanagement.data.repository.OfflineDemoDataRepository
import com.hust.financialmanagement.data.repository.OfflineRecurringRepository
import com.hust.financialmanagement.data.repository.OfflineTransactionRepository
import com.hust.financialmanagement.data.repository.RecurringRepository
import com.hust.financialmanagement.data.repository.TransactionRepository

interface AppContainer {
    val transactionRepository: TransactionRepository
    val categoryRepository: CategoryRepository
    val exchangeRateRepository: ExchangeRateRepository
    val userPreferencesRepository: UserPreferencesRepository
    val budgetRepository: BudgetRepository
    val recurringRepository: RecurringRepository
    val demoDataRepository: DemoDataRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(appContext) }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        DataStoreUserPreferencesRepository(appContext.financialDataStore)
    }

    override val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    override val categoryRepository: CategoryRepository by lazy {
        OfflineCategoryRepository(
            database = database,
            customCategoryDao = database.customCategoryDao(),
            transactionDao = database.transactionDao()
        )
    }

    override val exchangeRateRepository: ExchangeRateRepository by lazy {
        NetworkExchangeRateRepository(
            apiService = ExchangeRateApi.service,
            exchangeRateDao = database.exchangeRateDao(),
            userPreferencesRepository = userPreferencesRepository
        )
    }

    override val budgetRepository: BudgetRepository by lazy {
        OfflineBudgetRepository(database.budgetDao())
    }

    override val recurringRepository: RecurringRepository by lazy {
        OfflineRecurringRepository(
            database = database,
            recurringDao = database.recurringTransactionDao(),
            transactionDao = database.transactionDao()
        )
    }

    override val demoDataRepository: DemoDataRepository by lazy {
        OfflineDemoDataRepository(
            database = database,
            transactionDao = database.transactionDao(),
            customCategoryDao = database.customCategoryDao(),
            budgetDao = database.budgetDao(),
            recurringDao = database.recurringTransactionDao(),
            userPreferencesRepository = userPreferencesRepository
        )
    }
}
