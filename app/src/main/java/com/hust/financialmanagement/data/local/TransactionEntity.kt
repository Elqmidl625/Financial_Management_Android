package com.hust.financialmanagement.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "amount")
    val amount: Double,
    @ColumnInfo(name = "currency_code")
    val currencyCode: String,
    @ColumnInfo(name = "note")
    val note: String,
    @ColumnInfo(name = "date_epoch_millis")
    val dateEpochMillis: Long,
    @ColumnInfo(name = "is_expense")
    val isExpense: Boolean
)
