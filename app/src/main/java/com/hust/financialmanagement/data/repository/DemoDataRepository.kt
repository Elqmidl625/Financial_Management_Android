package com.hust.financialmanagement.data.repository

import androidx.room.withTransaction
import com.hust.financialmanagement.data.local.AppDatabase
import com.hust.financialmanagement.data.local.BudgetDao
import com.hust.financialmanagement.data.local.BudgetEntity
import com.hust.financialmanagement.data.local.CustomCategoryDao
import com.hust.financialmanagement.data.local.RecurringTransactionDao
import com.hust.financialmanagement.data.local.RecurringTransactionEntity
import com.hust.financialmanagement.data.local.SampleDataSeeder
import com.hust.financialmanagement.data.local.TransactionDao
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import java.time.YearMonth

interface DemoDataRepository {
    suspend fun seedOnFirstLaunchIfEmpty()
    suspend fun resetAndSeedSampleData(): Int
    suspend fun clearAllUserData()
}

class OfflineDemoDataRepository(
    private val database: AppDatabase,
    private val transactionDao: TransactionDao,
    private val customCategoryDao: CustomCategoryDao,
    private val budgetDao: BudgetDao,
    private val recurringDao: RecurringTransactionDao,
    private val userPreferencesRepository: UserPreferencesRepository
) : DemoDataRepository {

    override suspend fun seedOnFirstLaunchIfEmpty() {
        val alreadySeeded = userPreferencesRepository.hasSeededDemoData.first()
        if (!alreadySeeded) {
            val existingCount = transactionDao.getTransactionCountOnce()
            if (existingCount == 0) {
                val dataset = SampleDataSeeder.generate()
                database.withTransaction {
                    customCategoryDao.insertAll(dataset.customCategories)
                    transactionDao.insertAll(dataset.transactions)
                }
            }
            userPreferencesRepository.setHasSeededDemoData(true)
        }

        // Seed starter budgets & recurring rules on upgrade from v1 -> v2 or fresh install
        if (budgetDao.getBudgetCountOnce() == 0) {
            budgetDao.upsertAll(defaultStarterBudgets())
        }
        if (recurringDao.getCountOnce() == 0) {
            recurringDao.insertAll(defaultStarterRecurring())
        }
    }

    override suspend fun resetAndSeedSampleData(): Int {
        val dataset = SampleDataSeeder.generate()
        database.withTransaction {
            transactionDao.deleteAll()
            customCategoryDao.deleteAll()
            customCategoryDao.insertAll(dataset.customCategories)
            transactionDao.insertAll(dataset.transactions)
        }
        userPreferencesRepository.setHasSeededDemoData(true)
        return dataset.transactions.size
    }

    override suspend fun clearAllUserData() {
        database.withTransaction {
            transactionDao.deleteAll()
            customCategoryDao.deleteAll()
        }
        userPreferencesRepository.setHasSeededDemoData(true)
    }

    private fun defaultStarterBudgets(): List<BudgetEntity> = listOf(
        BudgetEntity(categoryName = "Food", monthlyLimit = 750.0, currencyCode = "USD"),
        BudgetEntity(categoryName = "Shopping", monthlyLimit = 300.0, currencyCode = "USD"),
        BudgetEntity(categoryName = "Travel", monthlyLimit = 250.0, currencyCode = "USD"),
        BudgetEntity(categoryName = "Coffee", monthlyLimit = 100.0, currencyCode = "USD")
    )

    private fun defaultStarterRecurring(): List<RecurringTransactionEntity> {
        val currentYm = YearMonth.now().toString()
        return listOf(
            RecurringTransactionEntity(
                categoryName = "Salary",
                amount = 3200.0,
                currencyCode = "USD",
                note = "Monthly salary",
                isExpense = false,
                dayOfMonth = 1,
                isActive = true,
                lastAppliedYearMonth = currentYm
            ),
            RecurringTransactionEntity(
                categoryName = "House",
                amount = 950.0,
                currencyCode = "USD",
                note = "Apartment rent & utilities",
                isExpense = true,
                dayOfMonth = 2,
                isActive = true,
                lastAppliedYearMonth = currentYm
            ),
            RecurringTransactionEntity(
                categoryName = "Subscriptions",
                amount = 38.0,
                currencyCode = "USD",
                note = "Cloud, Spotify & streaming",
                isExpense = true,
                dayOfMonth = 5,
                isActive = true,
                lastAppliedYearMonth = currentYm
            )
        )
    }
}
