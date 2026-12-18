package com.hust.financialmanagement.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.ExchangeRateRepository
import com.hust.financialmanagement.model.Currency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CurrencyUiState(
    val selectedCurrency: Currency = Currency.USD,
    val ratesFromUsd: Map<String, Double> = Currency.fallbackRatesMap(),
    val lastUpdatedMillis: Long = 0L,
    val isRefreshing: Boolean = false,
    val hasSyncError: Boolean = false
)

private data class SyncState(
    val isRefreshing: Boolean = false,
    val hasSyncError: Boolean = false
)

class CurrencyViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val _syncState = MutableStateFlow(SyncState())

    val uiState: StateFlow<CurrencyUiState> = combine(
        userPreferencesRepository.selectedCurrency,
        exchangeRateRepository.ratesFromUsd,
        exchangeRateRepository.lastUpdatedMillis,
        _syncState
    ) { selected, rates, updatedAt, sync ->
        CurrencyUiState(
            selectedCurrency = selected,
            ratesFromUsd = rates,
            lastUpdatedMillis = updatedAt,
            isRefreshing = sync.isRefreshing,
            hasSyncError = sync.hasSyncError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CurrencyUiState()
    )

    fun selectCurrency(currency: Currency) {
        viewModelScope.launch {
            userPreferencesRepository.setSelectedCurrency(currency)
        }
    }

    fun refreshExchangeRates() {
        if (_syncState.value.isRefreshing) return
        viewModelScope.launch {
            _syncState.update { it.copy(isRefreshing = true, hasSyncError = false) }
            val result = exchangeRateRepository.refreshRates()
            _syncState.update {
                it.copy(
                    isRefreshing = false,
                    hasSyncError = result.isFailure
                )
            }
        }
    }
}
