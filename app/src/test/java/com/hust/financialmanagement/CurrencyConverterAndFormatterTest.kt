package com.hust.financialmanagement

import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.util.AmountFormatter
import com.hust.financialmanagement.util.CurrencyConverter
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyConverterAndFormatterTest {

    @Test
    fun convert_sameCurrency_hasZeroRoundingDrift() {
        val rates = mapOf("USD" to 1.0, "VND" to 25_123.45)
        val converted = CurrencyConverter.convert(250_000.0, "VND", "VND", rates)
        assertEquals(250_000.0, converted, 0.0)
    }

    @Test
    fun convert_crossCurrency_usesRatesCorrectly() {
        val rates = mapOf("USD" to 1.0, "VND" to 25_000.0, "EUR" to 0.90)
        val vndToUsd = CurrencyConverter.convert(250_000.0, "VND", "USD", rates)
        assertEquals(10.0, vndToUsd, 0.0001)

        val usdToEur = CurrencyConverter.convert(100.0, "USD", "EUR", rates)
        assertEquals(90.0, usdToEur, 0.0001)
    }

    @Test
    fun convert_missingRate_usesFallbackWithoutThrowing() {
        val result = CurrencyConverter.convert(100.0, "USD", "VND", emptyMap())
        assertEquals(Currency.VND.fallbackRateFromUsd * 100.0, result, 0.001)
    }

    @Test
    fun formatCurrency_handlesZeroDecimalAndDecimalCurrencies() {
        assertEquals("250,000₫", AmountFormatter.formatCurrency(250_000.4, Currency.VND))
        assertEquals("100$", AmountFormatter.formatCurrency(100.0, Currency.USD))
        assertEquals("10.5$", AmountFormatter.formatCurrency(10.5, Currency.USD))
        assertEquals("-45.25€", AmountFormatter.formatCurrency(-45.25, Currency.EUR))
        assertEquals("+500$", AmountFormatter.formatCurrency(500.0, Currency.USD, showSign = true))
    }

    @Test
    fun formatCompact_formatsLargeValuesCleanly() {
        assertEquals("950", AmountFormatter.formatCompact(950.0))
        assertEquals("12.5K", AmountFormatter.formatCompact(12_500.0))
        assertEquals("1.5M", AmountFormatter.formatCompact(1_500_000.0))
    }

    @Test
    fun formatInputDigits_stripsNonDigitsAndLeadingZeros() {
        assertEquals("1,000,000", AmountFormatter.formatInputDigits("001,000a000"))
        assertEquals("", AmountFormatter.formatInputDigits("000"))
    }
}
