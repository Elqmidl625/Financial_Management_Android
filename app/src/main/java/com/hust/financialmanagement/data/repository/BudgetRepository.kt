package com.hust.financialmanagement.data.repository

import com.hust.financialmanagement.data.local.BudgetDao
import com.hust.financialmanagement.data.local.BudgetEntity
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getAllBudgets(): Flow<List<BudgetEntity>>
    suspend fun upsertBudget(budget: BudgetEntity)
    suspend fun deleteBudget(budget: BudgetEntity)
}

class OfflineBudgetRepository(
    private val budgetDao: BudgetDao
) : BudgetRepository {
    override fun getAllBudgets(): Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()

    override suspend fun upsertBudget(budget: BudgetEntity) = budgetDao.upsert(budget)

    override suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.delete(budget)
}
