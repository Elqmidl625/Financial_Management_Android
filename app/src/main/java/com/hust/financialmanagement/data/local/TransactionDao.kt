package com.hust.financialmanagement.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date_epoch_millis DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions " +
            "WHERE date_epoch_millis >= :startMillis AND date_epoch_millis < :endMillis " +
            "ORDER BY date_epoch_millis DESC, id DESC"
    )
    fun getTransactionsBetween(startMillis: Long, endMillis: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions")
    fun getTransactionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCountOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("DELETE FROM transactions WHERE category_name = :categoryName AND is_expense = :isExpense")
    suspend fun deleteByCategoryAndType(categoryName: String, isExpense: Boolean)

    @Query(
        "UPDATE transactions SET category_name = :newName " +
            "WHERE category_name = :oldName AND is_expense = :isExpense"
    )
    suspend fun renameCategoryTransactions(oldName: String, newName: String, isExpense: Boolean)
}
