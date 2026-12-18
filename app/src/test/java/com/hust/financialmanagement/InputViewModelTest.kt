package com.hust.financialmanagement

import com.hust.financialmanagement.data.local.CustomCategoryEntity
import com.hust.financialmanagement.data.local.TransactionEntity
import com.hust.financialmanagement.data.local.UserPreferencesRepository
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.data.repository.TransactionRepository
import com.hust.financialmanagement.model.CategoryItem
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.model.DefaultCategories
import com.hust.financialmanagement.ui.input.InputViewModel
import com.hust.financialmanagement.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InputViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveTransaction_whenMissingFields_showsValidationDialog() = runTest {
        val txRepo = FakeTransactionRepository()
        val vm = InputViewModel(txRepo, FakeCategoryRepository(), FakeUserPreferencesRepository())
        val job = launch(testDispatcher) { vm.uiState.collect {} }

        vm.saveTransaction()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.showValidationDialog)
        assertTrue(txRepo.inserted.isEmpty())
        job.cancel()
    }

    @Test
    fun saveTransaction_whenValid_insertsAndClearsDraft() = runTest {
        val txRepo = FakeTransactionRepository()
        val vm = InputViewModel(txRepo, FakeCategoryRepository(), FakeUserPreferencesRepository())
        val job = launch(testDispatcher) { vm.uiState.collect {} }

        vm.updateAmountInput("250000")
        vm.updateNote("Lunch")
        vm.selectCategory("Food")
        vm.saveTransaction()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.showValidationDialog)
        assertEquals(1, txRepo.inserted.size)
        assertEquals("Food", txRepo.inserted.first().categoryName)
        assertEquals(250_000.0, txRepo.inserted.first().amount, 0.001)
        assertEquals("", vm.uiState.value.rawAmountDigits)
        assertEquals("", vm.uiState.value.note)
        job.cancel()
    }

    private class FakeTransactionRepository : TransactionRepository {
        val inserted = mutableListOf<TransactionEntity>()
        private val flow = MutableStateFlow<List<TransactionEntity>>(emptyList())

        override fun getAllTransactions(): Flow<List<TransactionEntity>> = flow
        override fun getTransactionsBetween(startMillis: Long, endMillis: Long) = flow
        override fun getTransactionCount(): Flow<Int> = flow.map { it.size }
        override suspend fun getTransactionById(id: Long): TransactionEntity? =
            inserted.firstOrNull { it.id == id }

        override suspend fun insertTransaction(transaction: TransactionEntity): Long {
            val saved = transaction.copy(id = (inserted.size + 1).toLong())
            inserted.add(saved)
            flow.value = inserted.toList()
            return saved.id
        }

        override suspend fun updateTransaction(transaction: TransactionEntity) {
            val idx = inserted.indexOfFirst { it.id == transaction.id }
            if (idx >= 0) inserted[idx] = transaction
            flow.value = inserted.toList()
        }

        override suspend fun deleteTransaction(transaction: TransactionEntity) {
            inserted.removeAll { it.id == transaction.id }
            flow.value = inserted.toList()
        }
    }

    private class FakeCategoryRepository : CategoryRepository {
        private val custom = MutableStateFlow<List<CustomCategoryEntity>>(emptyList())
        override fun getAllCustomCategories(): Flow<List<CustomCategoryEntity>> = custom
        override fun getAllCategories(isIncome: Boolean): Flow<List<CategoryItem>> =
            MutableStateFlow(
                if (isIncome) DefaultCategories.incomeCategories else DefaultCategories.expenseCategories
            )

        override fun getAllCategoriesCombined(): Flow<List<CategoryItem>> =
            MutableStateFlow(DefaultCategories.allDefaults)

        override suspend fun addCustomCategory(category: CustomCategoryEntity): Long = 1L
        override suspend fun updateCustomCategory(oldName: String, updated: CustomCategoryEntity) = Unit
        override suspend fun deleteCustomCategoryWithTransactions(category: CustomCategoryEntity) = Unit
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        override val selectedCurrency = MutableStateFlow(Currency.USD)
        override val themeMode = MutableStateFlow(AppThemeMode.SYSTEM)
        override val ratesLastUpdatedMillis = MutableStateFlow(0L)
        override val hasSeededDemoData = MutableStateFlow(true)
        override val dailyReminderEnabled = MutableStateFlow(false)
        override val dailyReminderHour = MutableStateFlow(20)
        override suspend fun setSelectedCurrency(currency: Currency) {
            selectedCurrency.value = currency
        }
        override suspend fun setThemeMode(mode: AppThemeMode) {
            themeMode.value = mode
        }
        override suspend fun setRatesLastUpdatedMillis(epochMillis: Long) {
            ratesLastUpdatedMillis.value = epochMillis
        }
        override suspend fun setHasSeededDemoData(seeded: Boolean) {
            hasSeededDemoData.value = seeded
        }
        override suspend fun setDailyReminderEnabled(enabled: Boolean) {
            dailyReminderEnabled.value = enabled
        }
        override suspend fun setDailyReminderHour(hourOfDay: Int) {
            dailyReminderHour.value = hourOfDay
        }
    }
}
