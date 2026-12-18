package com.hust.financialmanagement.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val PREFERENCES_NAME = "financial_management_prefs"

val Context.financialDataStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_NAME
)

interface UserPreferencesRepository {
    val selectedCurrency: Flow<Currency>
    val themeMode: Flow<AppThemeMode>
    val ratesLastUpdatedMillis: Flow<Long>
    val hasSeededDemoData: Flow<Boolean>
    val dailyReminderEnabled: Flow<Boolean>
    val dailyReminderHour: Flow<Int>

    suspend fun setSelectedCurrency(currency: Currency)
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setRatesLastUpdatedMillis(epochMillis: Long)
    suspend fun setHasSeededDemoData(seeded: Boolean)
    suspend fun setDailyReminderEnabled(enabled: Boolean)
    suspend fun setDailyReminderHour(hourOfDay: Int)
}

class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    private companion object {
        val SELECTED_CURRENCY_KEY = stringPreferencesKey("selected_currency")
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val RATES_LAST_UPDATED_KEY = longPreferencesKey("rates_last_updated_millis")
        val HAS_SEEDED_DEMO_DATA_KEY = booleanPreferencesKey("has_seeded_demo_data")
        val DAILY_REMINDER_ENABLED_KEY = booleanPreferencesKey("daily_reminder_enabled")
        val DAILY_REMINDER_HOUR_KEY = intPreferencesKey("daily_reminder_hour")
    }

    private val safeData: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    override val selectedCurrency: Flow<Currency> = safeData.map { prefs ->
        Currency.fromCode(prefs[SELECTED_CURRENCY_KEY])
    }

    override val themeMode: Flow<AppThemeMode> = safeData.map { prefs ->
        AppThemeMode.fromKey(prefs[THEME_MODE_KEY])
    }

    override val ratesLastUpdatedMillis: Flow<Long> = safeData.map { prefs ->
        prefs[RATES_LAST_UPDATED_KEY] ?: 0L
    }

    override val hasSeededDemoData: Flow<Boolean> = safeData.map { prefs ->
        prefs[HAS_SEEDED_DEMO_DATA_KEY] ?: false
    }

    override val dailyReminderEnabled: Flow<Boolean> = safeData.map { prefs ->
        prefs[DAILY_REMINDER_ENABLED_KEY] ?: false
    }

    override val dailyReminderHour: Flow<Int> = safeData.map { prefs ->
        prefs[DAILY_REMINDER_HOUR_KEY] ?: 20
    }

    override suspend fun setSelectedCurrency(currency: Currency) {
        dataStore.edit { prefs ->
            prefs[SELECTED_CURRENCY_KEY] = currency.code
        }
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.storageKey
        }
    }

    override suspend fun setRatesLastUpdatedMillis(epochMillis: Long) {
        dataStore.edit { prefs ->
            prefs[RATES_LAST_UPDATED_KEY] = epochMillis
        }
    }

    override suspend fun setHasSeededDemoData(seeded: Boolean) {
        dataStore.edit { prefs ->
            prefs[HAS_SEEDED_DEMO_DATA_KEY] = seeded
        }
    }

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[DAILY_REMINDER_ENABLED_KEY] = enabled
        }
    }

    override suspend fun setDailyReminderHour(hourOfDay: Int) {
        dataStore.edit { prefs ->
            prefs[DAILY_REMINDER_HOUR_KEY] = hourOfDay.coerceIn(0, 23)
        }
    }
}
