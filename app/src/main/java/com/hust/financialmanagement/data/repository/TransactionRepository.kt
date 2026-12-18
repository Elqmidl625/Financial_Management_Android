package com.hust.financialmanagement.data.repository

import com.hust.financialmanagement.data.local.TransactionDao
import com.hust.financialmanagement.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    fun getTransactionsBetween(startMillis: Long, endMillis: Long): Flow<List<TransactionEntity>>
    fun getTransactionCount(): Flow<Int>
    suspend fun getTransactionById(id: Long): TransactionEntity?
    suspend fun insertTransaction(transaction: TransactionEntity): Long
    suspend fun updateTransaction(transaction: TransactionEntity)
    suspend fun deleteTransaction(transaction: TransactionEntity)
}

class OfflineTransactionRepository(
    private val transactionDao: TransactionDao
) : TransactionRepository {
    override fun getAllTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    override fun getTransactionsBetween(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsBetween(startMillis, endMillis)

    override fun getTransactionCount(): Flow<Int> =
        transactionDao.getTransactionCount()

    override suspend fun getTransactionById(id: Long): TransactionEntity? =
        transactionDao.getById(id)

    override suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    override suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    override suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.delete(transaction)
}
