package com.hust.financialmanagement.ui.shared

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

data class IconOption(
    val key: String,
    val label: String,
    val vector: ImageVector
)

object CategoryIcons {
    val allOptions: List<IconOption> = listOf(
        IconOption("restaurant", "Food", Icons.Rounded.Restaurant),
        IconOption("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        IconOption("checkroom", "Clothes", Icons.Rounded.Checkroom),
        IconOption("local_cafe", "Coffee", Icons.Rounded.LocalCafe),
        IconOption("medication", "Medicine", Icons.Rounded.Medication),
        IconOption("school", "Education", Icons.Rounded.School),
        IconOption("fitness_center", "Sport", Icons.Rounded.FitnessCenter),
        IconOption("flight", "Travel", Icons.Rounded.Flight),
        IconOption("phone", "Contact", Icons.Rounded.Phone),
        IconOption("home", "Home", Icons.Rounded.Home),
        IconOption("card_giftcard", "Gift", Icons.Rounded.CardGiftcard),
        IconOption("delete_outline", "Other", Icons.Rounded.DeleteOutline),
        IconOption("payments", "Salary", Icons.Rounded.Payments),
        IconOption("account_balance_wallet", "Wallet", Icons.Rounded.AccountBalanceWallet),
        IconOption("stars", "Bonus", Icons.Rounded.Stars),
        IconOption("schedule", "Overtime", Icons.Rounded.Schedule),
        IconOption("trending_up", "Invest", Icons.AutoMirrored.Rounded.TrendingUp),
        IconOption("work_outline", "Work", Icons.Rounded.WorkOutline),
        IconOption("local_grocery_store", "Grocery", Icons.Rounded.LocalGroceryStore),
        IconOption("directions_car", "Car", Icons.Rounded.DirectionsCar),
        IconOption("directions_bus", "Transit", Icons.Rounded.DirectionsBus),
        IconOption("local_gas_station", "Fuel", Icons.Rounded.LocalGasStation),
        IconOption("electric_bolt", "Electricity", Icons.Rounded.ElectricBolt),
        IconOption("water_drop", "Water", Icons.Rounded.WaterDrop),
        IconOption("wifi", "Internet", Icons.Rounded.Wifi),
        IconOption("movie", "Movies", Icons.Rounded.Movie),
        IconOption("music_note", "Music", Icons.Rounded.MusicNote),
        IconOption("sports_esports", "Gaming", Icons.Rounded.SportsEsports),
        IconOption("pets", "Pets", Icons.Rounded.Pets),
        IconOption("child_care", "Family", Icons.Rounded.ChildCare),
        IconOption("local_hospital", "Health", Icons.Rounded.LocalHospital),
        IconOption("spa", "Wellness", Icons.Rounded.Spa),
        IconOption("favorite", "Charity", Icons.Rounded.Favorite),
        IconOption("auto_stories", "Books", Icons.Rounded.AutoStories),
        IconOption("computer", "Tech", Icons.Rounded.Computer),
        IconOption("build", "Repair", Icons.Rounded.Build),
        IconOption("savings", "Savings", Icons.Rounded.Savings),
        IconOption("account_balance", "Bank", Icons.Rounded.AccountBalance),
        IconOption("credit_card", "Card", Icons.Rounded.CreditCard),
        IconOption("attach_money", "Cash", Icons.Rounded.AttachMoney)
    )

    private val lookupMap: Map<String, ImageVector> = allOptions.associate { it.key to it.vector }

    fun iconFor(key: String?): ImageVector = lookupMap[key] ?: Icons.Rounded.Category

    val colorPalette: List<Long> = listOf(
        0xFF0F513E, // Deep Emerald
        0xFF0D9668, // Mint Jade
        0xFF0891B2, // Cyan Teal
        0xFF2563EB, // Sapphire Blue
        0xFF4F46E5, // Royal Indigo
        0xFF7C3AED, // Amethyst Violet
        0xFF8E44AD, // Orchid Purple
        0xFFD81B60, // Ruby Rose
        0xFFD63848, // Coral Crimson
        0xFFEA580C, // Burnt Orange
        0xFFE67E22, // Amber Tangerine
        0xFFD97706, // Champagne Gold
        0xFF65A30D, // Olive Lime
        0xFF8D5524, // Espresso Brown
        0xFF475569, // Slate Steel
        0xFF1E293B  // Midnight Ink
    )
}
