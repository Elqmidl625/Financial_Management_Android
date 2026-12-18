package com.hust.financialmanagement.util

import com.hust.financialmanagement.model.Currency

object CurrencyConverter {
    /**
     * Converts [amount] from [fromCode] to [toCode] using USD-based [ratesFromUsd].
     * Returns [amount] unchanged when [fromCode] equals [toCode] to prevent rounding drift.
     */
    fun convert(
        amount: Double,
        fromCode: String,
        toCode: String,
        ratesFromUsd: Map<String, Double>
    ): Double {
        if (amount == 0.0) return 0.0
        if (fromCode.equals(toCode, ignoreCase = true)) return amount

        val fallback = Currency.fallbackRatesMap()
        val fromRate = ratesFromUsd[fromCode.uppercase()]?.takeIf { it > 0.0 }
            ?: fallback[fromCode.uppercase()]
            ?: 1.0
        val toRate = ratesFromUsd[toCode.uppercase()]?.takeIf { it > 0.0 }
            ?: fallback[toCode.uppercase()]
            ?: 1.0

        return (amount / fromRate) * toRate
    }
}
