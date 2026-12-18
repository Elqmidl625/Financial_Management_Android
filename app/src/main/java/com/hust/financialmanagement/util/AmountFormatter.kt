package com.hust.financialmanagement.util

import com.hust.financialmanagement.model.Currency
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object AmountFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }

    private fun integerFormatter(): DecimalFormat = DecimalFormat("#,##0", symbols)
    private fun decimalFormatter(): DecimalFormat = DecimalFormat("#,##0.##", symbols)
    private fun rateFormatter(): DecimalFormat = DecimalFormat("#,##0.####", symbols)

    fun formatCurrency(
        amount: Double,
        currency: Currency,
        showSign: Boolean = false
    ): String {
        val isNegative = amount < -0.004
        val absValue = abs(amount)
        val formattedNumber = if (currency.isZeroDecimal) {
            integerFormatter().format(absValue.roundToLong())
        } else {
            val rounded = (absValue * 100.0).roundToLong() / 100.0
            if (abs(rounded - rounded.roundToLong()) < 0.005) {
                integerFormatter().format(rounded.roundToLong())
            } else {
                decimalFormatter().format(rounded)
            }
        }
        val sign = when {
            isNegative -> "-"
            showSign && absValue > 0.004 -> "+"
            else -> ""
        }
        return "$sign$formattedNumber${currency.symbol}"
    }

    /**
     * Compact amount representation for dense UI slots such as calendar cells and chart bars.
     */
    fun formatCompact(amount: Double): String {
        val absValue = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absValue >= 1_000_000_000.0 -> "${sign}${trimTrailingZero(absValue / 1_000_000_000.0)}B"
            absValue >= 1_000_000.0 -> "${sign}${trimTrailingZero(absValue / 1_000_000.0)}M"
            absValue >= 10_000.0 -> "${sign}${trimTrailingZero(absValue / 1_000.0)}K"
            absValue >= 1_000.0 -> "${sign}${trimTrailingZero(absValue / 1_000.0)}K"
            else -> "${sign}${integerFormatter().format(absValue.roundToLong())}"
        }
    }

    fun formatInputDigits(rawDigits: String): String {
        val digitsOnly = rawDigits.filter { it.isDigit() }.trimStart('0')
        if (digitsOnly.isEmpty()) return ""
        val value = digitsOnly.toLongOrNull() ?: return digitsOnly
        return integerFormatter().format(value)
    }

    fun formatExchangeRate(rate: Double): String {
        return if (rate >= 100.0) {
            integerFormatter().format(rate.roundToLong())
        } else {
            rateFormatter().format(rate)
        }
    }

    private fun trimTrailingZero(value: Double): String {
        val rounded = (value * 10.0).roundToLong() / 10.0
        return if (abs(rounded - rounded.roundToLong()) < 0.05) {
            rounded.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }
}
