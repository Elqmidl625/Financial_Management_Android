package com.hust.financialmanagement.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions ORDER BY day_of_month ASC, id ASC")
    fun getAllRecurring(): Flow<List<RecurringTransactionEntity>>

    @Query("SELECT * FROM recurring_transactions WHERE is_active = 1")
    suspend fun getActiveRecurringOnce(): List<RecurringTransactionEntity>

    @Query("SELECT COUNT(*) FROM recurring_transactions")
    suspend fun getCountOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RecurringTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RecurringTransactionEntity>)

    @Update
    suspend fun update(item: RecurringTransactionEntity)

    @Delete
    suspend fun delete(item: RecurringTransactionEntity)
}
