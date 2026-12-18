package com.hust.financialmanagement.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.DemoDataRepository
import com.hust.financialmanagement.data.repository.ExchangeRateRepository
import com.hust.financialmanagement.data.repository.RecurringRepository
import com.hust.financialmanagement.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * Shared app-level ViewModel synchronizing active month/year across Calendar & Report
 * (matching iOS DateHolder), holding ThemeMode, and triggering initial silent rate sync.
 */
class SharedAppViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
    private val demoDataRepository: DemoDataRepository,
    private val recurringRepository: RecurringRepository
) : ViewModel() {

    private val _activeYearMonth = MutableStateFlow(YearMonth.now())
    val activeYearMonth: StateFlow<YearMonth> = _activeYearMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val themeMode: StateFlow<AppThemeMode> = userPreferencesRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppThemeMode.SYSTEM
        )

    init {
        viewModelScope.launch {
            demoDataRepository.seedOnFirstLaunchIfEmpty()
            recurringRepository.processDueRecurringTransactions()
        }
        viewModelScope.launch {
            exchangeRateRepository.refreshRates()
        }
    }

    fun previousMonth() {
        _activeYearMonth.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        _activeYearMonth.update { it.plusMonths(1) }
    }

    fun previousYear() {
        _activeYearMonth.update { it.minusYears(1) }
    }

    fun nextYear() {
        _activeYearMonth.update { it.plusYears(1) }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _activeYearMonth.value = YearMonth.from(date)
    }

    fun goToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _activeYearMonth.value = YearMonth.from(today)
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }
}
