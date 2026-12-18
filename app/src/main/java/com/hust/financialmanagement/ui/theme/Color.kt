package com.hust.financialmanagement.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Theme — Warm Alabaster, Deep Forest Emerald & Brushed Champagne Gold
val LightPrimary = Color(0xFF0E4D3B)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD9F2E7)
val LightOnPrimaryContainer = Color(0xFF062C21)

val LightSecondary = Color(0xFFB5853A)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFF9EEDB)
val LightOnSecondaryContainer = Color(0xFF3E2908)

val LightTertiary = Color(0xFF2B5B84)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFDCEBFA)
val LightOnTertiaryContainer = Color(0xFF0B253D)

val LightError = Color(0xFFD13A49)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFDECEE)
val LightOnErrorContainer = Color(0xFF5D1119)

val LightBackground = Color(0xFFF5F3EE) // Warm Alabaster
val LightOnBackground = Color(0xFF14181C)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF14181C)
val LightSurfaceVariant = Color(0xFFECE9E2)
val LightOnSurfaceVariant = Color(0xFF636B75)
val LightOutline = Color(0xFFD6D1C7)
val LightOutlineVariant = Color(0xFFE9E5DC)

val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFAF9F6)
val LightSurfaceContainer = Color(0xFFF1EFE9)
val LightSurfaceContainerHigh = Color(0xFFE8E5DD)
val LightSurfaceContainerHighest = Color(0xFFDFDBD2)

// Dark Theme — Deep Obsidian Onyx, Soft Mint Emerald & Warm Champagne
val DarkPrimary = Color(0xFF4FD1A5)
val DarkOnPrimary = Color(0xFF042D20)
val DarkPrimaryContainer = Color(0xFF103F31)
val DarkOnPrimaryContainer = Color(0xFFC8F7E6)

val DarkSecondary = Color(0xFFE5C185)
val DarkOnSecondary = Color(0xFF3A2606)
val DarkSecondaryContainer = Color(0xFF4A3514)
val DarkOnSecondaryContainer = Color(0xFFFBEDD4)

val DarkTertiary = Color(0xFF8AB8E6)
val DarkOnTertiary = Color(0xFF0A243D)
val DarkTertiaryContainer = Color(0xFF1A3A57)
val DarkOnTertiaryContainer = Color(0xFFD8EBFF)

val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF4E0C13)
val DarkErrorContainer = Color(0xFF3E161B)
val DarkOnErrorContainer = Color(0xFFFFD8DC)

val DarkBackground = Color(0xFF0B0E11)
val DarkOnBackground = Color(0xFFF2F4F7)
val DarkSurface = Color(0xFF14191F)
val DarkOnSurface = Color(0xFFF2F4F7)
val DarkSurfaceVariant = Color(0xFF1E252D)
val DarkOnSurfaceVariant = Color(0xFF939DA8)
val DarkOutline = Color(0xFF2E3742)
val DarkOutlineVariant = Color(0xFF222932)

val DarkSurfaceContainerLowest = Color(0xFF0F1318)
val DarkSurfaceContainerLow = Color(0xFF161C23)
val DarkSurfaceContainer = Color(0xFF1B222A)
val DarkSurfaceContainerHigh = Color(0xFF232B35)
val DarkSurfaceContainerHighest = Color(0xFF2B3542)

@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val emeraldStart: Color,
    val emeraldEnd: Color,
    val obsidianStart: Color,
    val obsidianEnd: Color,
    val goldAccent: Color,
    val divider: Color,
    val subtleBorder: Color,
    val cardShadow: Color,
)

val LightFinanceColors = FinanceColors(
    income = Color(0xFF0D9468),
    incomeContainer = Color(0xFFE6F7F0),
    onIncomeContainer = Color(0xFF064E37),
    expense = Color(0xFFD44350),
    expenseContainer = Color(0xFFFDEEEF),
    onExpenseContainer = Color(0xFF7A1923),
    emeraldStart = Color(0xFF0B2D24),
    emeraldEnd = Color(0xFF165645),
    obsidianStart = Color(0xFF171C24),
    obsidianEnd = Color(0xFF283140),
    goldAccent = Color(0xFFE5C185),
    divider = Color(0xFFECE9E1),
    subtleBorder = Color(0xFFE7E3DA),
    cardShadow = Color(0x1A0B2D24),
)

val DarkFinanceColors = FinanceColors(
    income = Color(0xFF3AD89F),
    incomeContainer = Color(0xFF103126),
    onIncomeContainer = Color(0xFFA8F3D8),
    expense = Color(0xFFFB7185),
    expenseContainer = Color(0xFF39171E),
    onExpenseContainer = Color(0xFFFFCCD4),
    emeraldStart = Color(0xFF0E2922),
    emeraldEnd = Color(0xFF184539),
    obsidianStart = Color(0xFF171D25),
    obsidianEnd = Color(0xFF232C39),
    goldAccent = Color(0xFFE8C68D),
    divider = Color(0xFF222A33),
    subtleBorder = Color(0xFF252E38),
    cardShadow = Color(0x55000000),
)
