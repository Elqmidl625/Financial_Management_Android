package com.hust.financialmanagement.data.repository

import com.hust.financialmanagement.data.local.ExchangeRateDao
import com.hust.financialmanagement.data.local.ExchangeRateEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.remote.ExchangeRateApiService
import com.hust.financialmanagement.model.Currency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface ExchangeRateRepository {
    val ratesFromUsd: Flow<Map<String, Double>>
    val lastUpdatedMillis: Flow<Long>
    suspend fun refreshRates(): Result<Long>
}

class NetworkExchangeRateRepository(
    private val apiService: ExchangeRateApiService,
    private val exchangeRateDao: ExchangeRateDao,
    private val userPreferencesRepository: UserPreferencesRepository
) : ExchangeRateRepository {

    override val ratesFromUsd: Flow<Map<String, Double>> =
        exchangeRateDao.getAllRates().map { entities ->
            val merged = Currency.fallbackRatesMap().toMutableMap()
            entities.forEach { entity ->
                if (entity.rateFromUsd > 0.0) {
                    merged[entity.currencyCode] = entity.rateFromUsd
                }
            }
            merged["USD"] = 1.0
            merged
        }

    override val lastUpdatedMillis: Flow<Long> =
        userPreferencesRepository.ratesLastUpdatedMillis

    override suspend fun refreshRates(): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val response = apiService.getLatestRates(base = "USD")
            require(response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                "Invalid exchange rate response"
            }
            val nowMillis = System.currentTimeMillis()
            val supportedCodes = Currency.entries.map { it.code }.toSet()
            val entities = response.rates
                .filterKeys { it in supportedCodes }
                .filterValues { it > 0.0 }
                .map { (code, rate) ->
                    ExchangeRateEntity(
                        currencyCode = code,
                        rateFromUsd = rate,
                        updatedAtMillis = nowMillis
                    )
                }
            require(entities.isNotEmpty()) { "No supported currency rates returned" }
            exchangeRateDao.upsertAll(entities)
            userPreferencesRepository.setRatesLastUpdatedMillis(nowMillis)
            nowMillis
        }
    }
}
