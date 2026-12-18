package com.hust.financialmanagement.model

data class CategoryItem(
    val key: String,
    val name: String,
    val iconKey: String,
    val colorArgb: Long,
    val isIncome: Boolean,
    val isCustom: Boolean = false,
    val customId: Long? = null
)

object DefaultCategories {
    // Curated Editorial Jewel-Tone Palette — harmonious on warm alabaster & obsidian dark
    val expenseCategories: List<CategoryItem> = listOf(
        CategoryItem("default_exp_food", "Food", "restaurant", 0xFFD97B38, isIncome = false),
        CategoryItem("default_exp_shopping", "Shopping", "shopping_bag", 0xFFC84664, isIncome = false),
        CategoryItem("default_exp_clothes", "Clothes", "checkroom", 0xFF7B57AD, isIncome = false),
        CategoryItem("default_exp_coffee", "Coffee", "local_cafe", 0xFF8F6240, isIncome = false),
        CategoryItem("default_exp_medicine", "Medicine", "medication", 0xFFD9534F, isIncome = false),
        CategoryItem("default_exp_education", "Education", "school", 0xFF3A6FA5, isIncome = false),
        CategoryItem("default_exp_sport", "Sport", "fitness_center", 0xFF2B8A6E, isIncome = false),
        CategoryItem("default_exp_travel", "Travel", "flight", 0xFF3B82A6, isIncome = false),
        CategoryItem("default_exp_contact", "Contact fee", "phone", 0xFF5A67A8, isIncome = false),
        CategoryItem("default_exp_house", "House", "home", 0xFF0F6B5B, isIncome = false),
        CategoryItem("default_exp_gift", "Gift", "card_giftcard", 0xFFC78F32, isIncome = false),
        CategoryItem("default_exp_trash", "Trash", "delete_outline", 0xFF707C88, isIncome = false)
    )

    val incomeCategories: List<CategoryItem> = listOf(
        CategoryItem("default_inc_salary", "Salary", "payments", 0xFF0F6B5B, isIncome = true),
        CategoryItem("default_inc_allowance", "Allowance", "account_balance_wallet", 0xFF2B8A6E, isIncome = true),
        CategoryItem("default_inc_bonus", "Bonus", "stars", 0xFFC78F32, isIncome = true),
        CategoryItem("default_inc_overtime", "Overtime", "schedule", 0xFFD97B38, isIncome = true),
        CategoryItem("default_inc_invest", "Invest", "trending_up", 0xFF3A6FA5, isIncome = true),
        CategoryItem("default_inc_temporary", "Temporary", "work_outline", 0xFF5A67A8, isIncome = true)
    )

    val allDefaults: List<CategoryItem> = expenseCategories + incomeCategories

    fun findDefault(name: String, isIncome: Boolean? = null): CategoryItem? =
        allDefaults.firstOrNull { item ->
            item.name.equals(name, ignoreCase = true) && (isIncome == null || item.isIncome == isIncome)
        }
}
