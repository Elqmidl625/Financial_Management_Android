package com.hust.financialmanagement.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExchangeRateResponseDto(
    @param:Json(name = "result")
    val result: String,
    @param:Json(name = "base_code")
    val baseCode: String,
    @param:Json(name = "time_last_update_unix")
    val timeLastUpdateUnix: Long = 0L,
    @param:Json(name = "rates")
    val rates: Map<String, Double> = emptyMap()
)
