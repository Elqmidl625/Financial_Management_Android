package com.hust.financialmanagement.model

enum class Currency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val countryCode: String,
    val isZeroDecimal: Boolean,
    val fallbackRateFromUsd: Double
) {
    USD("USD", "$", "US Dollar", "us", false, 1.0),
    VND("VND", "₫", "Vietnamese Dong", "vn", true, 25_400.0),
    EUR("EUR", "€", "Euro", "eu", false, 0.92),
    GBP("GBP", "£", "British Pound", "gb", false, 0.79),
    JPY("JPY", "¥", "Japanese Yen", "jp", true, 154.0),
    CNY("CNY", "¥", "Chinese Yuan", "cn", false, 7.25),
    KRW("KRW", "₩", "South Korean Won", "kr", true, 1_390.0),
    THB("THB", "฿", "Thai Baht", "th", false, 34.5),
    SGD("SGD", "S$", "Singapore Dollar", "sg", false, 1.34),
    AUD("AUD", "A$", "Australian Dollar", "au", false, 1.54),
    CAD("CAD", "C$", "Canadian Dollar", "ca", false, 1.39);

    val flagUrl: String
        get() = "https://flagcdn.com/w80/$countryCode.png"

    companion object {
        fun fromCode(code: String?): Currency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD

        fun fallbackRatesMap(): Map<String, Double> =
            entries.associate { it.code to it.fallbackRateFromUsd }
    }
}
