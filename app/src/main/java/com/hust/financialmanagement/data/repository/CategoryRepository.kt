package com.hust.financialmanagement.data.repository

import androidx.room.withTransaction
import com.hust.financialmanagement.data.local.AppDatabase
import com.hust.financialmanagement.data.local.CustomCategoryDao
import com.hust.financialmanagement.data.local.CustomCategoryEntity
import com.hust.financialmanagement.data.local.TransactionDao
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.DefaultCategories
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface CategoryRepository {
    fun getAllCustomCategories(): Flow<List<CustomCategoryEntity>>
    fun getAllCategories(isIncome: Boolean): Flow<List<CategoryItem>>
    fun getAllCategoriesCombined(): Flow<List<CategoryItem>>
    suspend fun addCustomCategory(category: CustomCategoryEntity): Long
    suspend fun updateCustomCategory(oldName: String, updated: CustomCategoryEntity)
    suspend fun deleteCustomCategoryWithTransactions(category: CustomCategoryEntity)
}

class OfflineCategoryRepository(
    private val database: AppDatabase,
    private val customCategoryDao: CustomCategoryDao,
    private val transactionDao: TransactionDao
) : CategoryRepository {

    override fun getAllCustomCategories(): Flow<List<CustomCategoryEntity>> =
        customCategoryDao.getAllCustomCategories()

    override fun getAllCategories(isIncome: Boolean): Flow<List<CategoryItem>> {
        val defaults = if (isIncome) {
            DefaultCategories.incomeCategories
        } else {
            DefaultCategories.expenseCategories
        }
        return customCategoryDao.getCustomCategoriesByType(isIncome).map { customList ->
            defaults + customList.map { it.toCategoryItem() }
        }
    }

    override fun getAllCategoriesCombined(): Flow<List<CategoryItem>> =
        customCategoryDao.getAllCustomCategories().map { customList ->
            DefaultCategories.allDefaults + customList.map { it.toCategoryItem() }
        }

    override suspend fun addCustomCategory(category: CustomCategoryEntity): Long =
        customCategoryDao.insert(category)

    override suspend fun updateCustomCategory(oldName: String, updated: CustomCategoryEntity) {
        database.withTransaction {
            customCategoryDao.update(updated)
            if (oldName != updated.name) {
                transactionDao.renameCategoryTransactions(
                    oldName = oldName,
                    newName = updated.name,
                    isExpense = !updated.isIncome
                )
            }
        }
    }

    override suspend fun deleteCustomCategoryWithTransactions(category: CustomCategoryEntity) {
        database.withTransaction {
            transactionDao.deleteByCategoryAndType(
                categoryName = category.name,
                isExpense = !category.isIncome
            )
            customCategoryDao.delete(category)
        }
    }

    private fun CustomCategoryEntity.toCategoryItem(): CategoryItem = CategoryItem(
        key = "custom_$id",
        name = name,
        iconKey = iconKey,
        colorArgb = colorArgb,
        isIncome = isIncome,
        isCustom = true,
        customId = id
    )
}
