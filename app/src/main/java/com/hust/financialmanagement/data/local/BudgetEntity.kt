package com.hust.financialmanagement.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "monthly_limit")
    val monthlyLimit: Double,
    @ColumnInfo(name = "currency_code")
    val currencyCode: String
)
