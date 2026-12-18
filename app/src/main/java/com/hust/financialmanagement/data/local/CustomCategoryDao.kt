package com.hust.financialmanagement.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY id ASC")
    fun getAllCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_categories WHERE is_income = :isIncome ORDER BY id ASC")
    fun getCustomCategoriesByType(isIncome: Boolean): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CustomCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CustomCategoryEntity>)

    @Update
    suspend fun update(category: CustomCategoryEntity)

    @Delete
    suspend fun delete(category: CustomCategoryEntity)

    @Query("DELETE FROM custom_categories")
    suspend fun deleteAll()
}
