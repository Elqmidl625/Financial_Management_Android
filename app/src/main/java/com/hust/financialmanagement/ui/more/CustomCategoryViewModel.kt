package com.hust.financialmanagement.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.financialmanagement.data.local.CustomCategoryEntity
import com.hust.financialmanagement.data.repository.CategoryRepository
import com.hust.financialmanagement.model.DefaultCategories
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomCategoryUiState(
    val isExpenseTab: Boolean = true,
    val categories: List<CustomCategoryEntity> = emptyList(),
    val allExistingNamesInType: Set<String> = emptySet(),
    val editingCategory: CustomCategoryEntity? = null,
    val showEditorDialog: Boolean = false,
    val pendingDeleteCategory: CustomCategoryEntity? = null
)

private data class CategoryManagerDialogState(
    val isExpenseTab: Boolean = true,
    val editingCategory: CustomCategoryEntity? = null,
    val showEditorDialog: Boolean = false,
    val pendingDeleteCategory: CustomCategoryEntity? = null
)

class CustomCategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _dialogState = MutableStateFlow(CategoryManagerDialogState())

    val uiState: StateFlow<CustomCategoryUiState> = combine(
        _dialogState,
        categoryRepository.getAllCustomCategories()
    ) { dialog, allCustom ->
        val targetIsIncome = !dialog.isExpenseTab
        val filtered = allCustom.filter { it.isIncome == targetIsIncome }
        val defaultNames = (if (targetIsIncome) DefaultCategories.incomeCategories else DefaultCategories.expenseCategories)
            .map { it.name.lowercase() }
        val customNames = filtered.map { it.name.lowercase() }
        CustomCategoryUiState(
            isExpenseTab = dialog.isExpenseTab,
            categories = filtered,
            allExistingNamesInType = (defaultNames + customNames).toSet(),
            editingCategory = dialog.editingCategory,
            showEditorDialog = dialog.showEditorDialog,
            pendingDeleteCategory = dialog.pendingDeleteCategory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomCategoryUiState()
    )

    fun setExpenseTab(isExpense: Boolean) {
        _dialogState.update { it.copy(isExpenseTab = isExpense) }
    }

    fun openAddDialog() {
        _dialogState.update { it.copy(editingCategory = null, showEditorDialog = true) }
    }

    fun openEditDialog(category: CustomCategoryEntity) {
        _dialogState.update { it.copy(editingCategory = category, showEditorDialog = true) }
    }

    fun dismissEditorDialog() {
        _dialogState.update { it.copy(editingCategory = null, showEditorDialog = false) }
    }

    fun requestDelete(category: CustomCategoryEntity) {
        _dialogState.update { it.copy(pendingDeleteCategory = category) }
    }

    fun dismissDeleteDialog() {
        _dialogState.update { it.copy(pendingDeleteCategory = null) }
    }

    fun confirmDelete() {
        val target = _dialogState.value.pendingDeleteCategory ?: return
        _dialogState.update { it.copy(pendingDeleteCategory = null) }
        viewModelScope.launch {
            categoryRepository.deleteCustomCategoryWithTransactions(target)
        }
    }

    fun saveCategory(name: String, iconKey: String, colorArgb: Long) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val current = _dialogState.value
        val editing = current.editingCategory

        viewModelScope.launch {
            if (editing == null) {
                categoryRepository.addCustomCategory(
                    CustomCategoryEntity(
                        name = trimmed,
                        iconKey = iconKey,
                        colorArgb = colorArgb,
                        isIncome = !current.isExpenseTab
                    )
                )
            } else {
                categoryRepository.updateCustomCategory(
                    oldName = editing.name,
                    updated = editing.copy(
                        name = trimmed,
                        iconKey = iconKey,
                        colorArgb = colorArgb
                    )
                )
            }
            dismissEditorDialog()
        }
    }
}
