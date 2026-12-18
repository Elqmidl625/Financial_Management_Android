package com.hust.financialmanagement.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey
    @ColumnInfo(name = "currency_code")
    val currencyCode: String,
    @ColumnInfo(name = "rate_from_usd")
    val rateFromUsd: Double,
    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long
)
