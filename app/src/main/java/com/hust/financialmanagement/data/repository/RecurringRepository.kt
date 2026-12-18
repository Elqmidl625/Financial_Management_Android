package com.hust.financialmanagement.data.repository

import androidx.room.withTransaction
import com.hust.financialmanagement.data.local.AppDatabase
import com.hust.financialmanagement.data.local.RecurringTransactionDao
import com.hust.financialmanagement.data.local.RecurringTransactionEntity
import com.hust.financialmanagement.data.local.TransactionDao
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.util.CalendarHelper
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

interface RecurringRepository {
    fun getAllRecurring(): Flow<List<RecurringTransactionEntity>>
    suspend fun addRecurring(item: RecurringTransactionEntity): Long
    suspend fun updateRecurring(item: RecurringTransactionEntity)
    suspend fun deleteRecurring(item: RecurringTransactionEntity)
    suspend fun processDueRecurringTransactions(today: LocalDate = LocalDate.now()): Int
}

object RecurringProcessor {
    /**
     * Pure domain check determining which active recurring rules are due for [today]'s month
     * and haven't been applied yet (idempotent via lastAppliedYearMonth).
     */
    fun findDueRules(
        activeRules: List<RecurringTransactionEntity>,
        today: LocalDate
    ): List<RecurringTransactionEntity> {
        val currentYmKey = YearMonth.from(today).toString()
        return activeRules.filter { rule ->
            rule.isActive &&
                rule.dayOfMonth <= today.dayOfMonth &&
                rule.lastAppliedYearMonth != currentYmKey
        }
    }

    fun toTransaction(rule: RecurringTransactionEntity, today: LocalDate): TransactionEntity {
        val ym = YearMonth.from(today)
        val safeDay = rule.dayOfMonth.coerceIn(1, ym.lengthOfMonth())
        val date = ym.atDay(safeDay)
        return TransactionEntity(
            categoryName = rule.categoryName,
            amount = rule.amount,
            currencyCode = rule.currencyCode,
            note = rule.note.ifBlank { "Auto recurring" },
            dateEpochMillis = CalendarHelper.toEpochMillis(date),
            isExpense = rule.isExpense
        )
    }
}

class OfflineRecurringRepository(
    private val database: AppDatabase,
    private val recurringDao: RecurringTransactionDao,
    private val transactionDao: TransactionDao
) : RecurringRepository {

    override fun getAllRecurring(): Flow<List<RecurringTransactionEntity>> =
        recurringDao.getAllRecurring()

    override suspend fun addRecurring(item: RecurringTransactionEntity): Long =
        recurringDao.insert(item)

    override suspend fun updateRecurring(item: RecurringTransactionEntity) =
        recurringDao.update(item)

    override suspend fun deleteRecurring(item: RecurringTransactionEntity) =
        recurringDao.delete(item)

    override suspend fun processDueRecurringTransactions(today: LocalDate): Int {
        val activeRules = recurringDao.getActiveRecurringOnce()
        val due = RecurringProcessor.findDueRules(activeRules, today)
        if (due.isEmpty()) return 0

        val ymKey = YearMonth.from(today).toString()
        database.withTransaction {
            due.forEach { rule ->
                transactionDao.insert(RecurringProcessor.toTransaction(rule, today))
                recurringDao.update(rule.copy(lastAppliedYearMonth = ymKey))
            }
        }
        return due.size
    }
}
