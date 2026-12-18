package com.hust.financialmanagement.data.local

import com.hust.financialmanagement.util.CalendarHelper
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

data class SampleDataset(
    val customCategories: List<CustomCategoryEntity>,
    val transactions: List<TransactionEntity>
)

object SampleDataSeeder {

    private val foodNotes = listOf(
        "Breakfast & bakery",
        "Office lunch bowl",
        "Supermarket groceries",
        "Dinner with friends",
        "Fresh fruit & veggies",
        "Ramen & sushi dinner",
        "Home cooking ingredients",
        "Weekend brunch"
    )

    private val coffeeNotes = listOf(
        "Morning espresso",
        "Iced americano",
        "Matcha latte",
        "Cafe coworking session",
        "Afternoon cold brew",
        "Specialty pour-over"
    )

    private val shoppingNotes = listOf(
        "Household essentials",
        "Desk & tech accessories",
        "Skincare & toiletries",
        "Kitchen utensils",
        "Online flash sale",
        "Gadget cables & charger"
    )

    private val travelNotes = listOf(
        "Daily commute pass",
        "Airport taxi ride",
        "Ride-hailing trip",
        "Fuel & parking",
        "Weekend train ticket",
        "City metro top-up"
    )

    private val clothesNotes = listOf(
        "Casual shirt",
        "Running sneakers",
        "Winter jacket",
        "Basic tees",
        "Work trousers"
    )

    private val sportNotes = listOf(
        "Gym membership",
        "Badminton court",
        "Swimming pool pass",
        "Protein & recovery",
        "Yoga studio drop-in"
    )

    private val educationNotes = listOf(
        "Technical e-book",
        "Online course module",
        "Workshop registration",
        "Study stationery"
    )

    private val medicineNotes = listOf(
        "Daily vitamins",
        "Pharmacy essentials",
        "Dental checkup",
        "Eye drops & care"
    )

    private val petNotes = listOf(
        "Premium pet food",
        "Grooming spa",
        "Pet toys & treats",
        "Vet wellness visit"
    )

    private val giftNotes = listOf(
        "Birthday present",
        "Family dinner treat",
        "Anniversary bouquet",
        "Holiday gift box"
    )

    fun generate(today: LocalDate = LocalDate.now()): SampleDataset {
        val customCategories = listOf(
            CustomCategoryEntity(
                name = "Subscriptions",
                iconKey = "wifi",
                colorArgb = 0xFF4338CA,
                isIncome = false
            ),
            CustomCategoryEntity(
                name = "Pet Care",
                iconKey = "pets",
                colorArgb = 0xFF14B8A6,
                isIncome = false
            ),
            CustomCategoryEntity(
                name = "Freelance",
                iconKey = "computer",
                colorArgb = 0xFF0F513E,
                isIncome = true
            )
        )

        val transactions = mutableListOf<TransactionEntity>()
        val currentYm = YearMonth.from(today)

        fun addTx(
            date: LocalDate,
            category: String,
            amount: Double,
            currency: String = "USD",
            note: String = "",
            isExpense: Boolean = true
        ) {
            transactions.add(
                TransactionEntity(
                    categoryName = category,
                    amount = amount,
                    currencyCode = currency,
                    note = note,
                    dateEpochMillis = CalendarHelper.toEpochMillis(date),
                    isExpense = isExpense
                )
            )
        }

        // 1. Dense daily entries for current month + previous 5 months (6 full active months)
        for (monthOffset in 0..5) {
            val ym = currentYm.minusMonths(monthOffset.toLong())
            val rng = Random(ym.year * 100 + ym.monthValue)
            val lastDay = if (monthOffset == 0) {
                today.dayOfMonth.coerceAtLeast(1)
            } else {
                ym.lengthOfMonth()
            }

            // Monthly recurring anchor transactions
            addTx(
                date = ym.atDay(1),
                category = "Salary",
                amount = (3100 + rng.nextInt(0, 4) * 100).toDouble(),
                note = "Monthly salary",
                isExpense = false
            )
            if (lastDay >= 2) {
                addTx(ym.atDay(2), "House", 950.0, note = "Apartment rent & utilities")
            }
            if (lastDay >= 5) {
                addTx(ym.atDay(5), "Subscriptions", 38.0, note = "Cloud, Spotify & streaming")
            }
            if (lastDay >= 8) {
                addTx(ym.atDay(8), "Contact fee", 25.0, note = "Mobile 5G & fiber plan")
            }

            // Populate every single day from day 1..lastDay with realistic daily activity
            for (day in 1..lastDay) {
                val date = ym.atDay(day)

                // Almost every day has Food (mix in occasional VND entries for multi-currency demo)
                if (day % 7 == 6) {
                    val vndAmount = (180_000 + rng.nextInt(0, 12) * 35_000).toDouble()
                    addTx(
                        date = date,
                        category = "Food",
                        amount = vndAmount,
                        currency = "VND",
                        note = foodNotes[rng.nextInt(foodNotes.size)]
                    )
                } else {
                    val mealCost = (14 + rng.nextInt(0, 44)).toDouble()
                    addTx(
                        date = date,
                        category = "Food",
                        amount = mealCost,
                        note = foodNotes[rng.nextInt(foodNotes.size)]
                    )
                }

                // Frequent second daily item: Coffee or Travel
                if (rng.nextInt(100) < 70) {
                    val isCoffee = rng.nextBoolean()
                    if (isCoffee) {
                        addTx(
                            date = date,
                            category = "Coffee",
                            amount = (5 + rng.nextInt(0, 14)).toDouble(),
                            note = coffeeNotes[rng.nextInt(coffeeNotes.size)]
                        )
                    } else {
                        addTx(
                            date = date,
                            category = "Travel",
                            amount = (8 + rng.nextInt(0, 28)).toDouble(),
                            note = travelNotes[rng.nextInt(travelNotes.size)]
                        )
                    }
                }

                // Rotating lifestyle expenses every 2–4 days
                when (day % 11) {
                    2 -> addTx(date, "Shopping", (45 + rng.nextInt(0, 140)).toDouble(), note = shoppingNotes[rng.nextInt(shoppingNotes.size)])
                    4 -> addTx(date, "Sport", (20 + rng.nextInt(0, 45)).toDouble(), note = sportNotes[rng.nextInt(sportNotes.size)])
                    6 -> addTx(date, "Pet Care", (25 + rng.nextInt(0, 45)).toDouble(), note = petNotes[rng.nextInt(petNotes.size)])
                    8 -> addTx(date, "Clothes", (40 + rng.nextInt(0, 110)).toDouble(), note = clothesNotes[rng.nextInt(clothesNotes.size)])
                    9 -> addTx(date, "Education", (18 + rng.nextInt(0, 65)).toDouble(), note = educationNotes[rng.nextInt(educationNotes.size)])
                    10 -> addTx(date, "Medicine", (15 + rng.nextInt(0, 40)).toDouble(), note = medicineNotes[rng.nextInt(medicineNotes.size)])
                    0 -> addTx(date, "Gift", (35 + rng.nextInt(0, 75)).toDouble(), note = giftNotes[rng.nextInt(giftNotes.size)])
                }

                // Extra weekend dining / travel burst
                if (date.dayOfWeek.value >= 6 && rng.nextInt(100) < 60) {
                    addTx(
                        date = date,
                        category = if (rng.nextBoolean()) "Food" else "Shopping",
                        amount = (30 + rng.nextInt(0, 85)).toDouble(),
                        note = if (date.dayOfWeek.value == 6) "Saturday outing" else "Sunday family meal"
                    )
                }

                // Periodic secondary incomes distributed throughout the month
                when (day) {
                    7 -> addTx(date, "Allowance", (120 + rng.nextInt(0, 80)).toDouble(), note = "Monthly meal & transit stipend", isExpense = false)
                    10 -> addTx(date, "Freelance", (280 + rng.nextInt(0, 320)).toDouble(), note = "Design & mobile consulting", isExpense = false)
                    15 -> addTx(date, "Bonus", (180 + rng.nextInt(0, 220)).toDouble(), note = "Performance milestone", isExpense = false)
                    18 -> addTx(date, "Invest", (110 + rng.nextInt(0, 160)).toDouble(), note = "ETF dividend payout", isExpense = false)
                    22 -> addTx(date, "Overtime", (140 + rng.nextInt(0, 140)).toDouble(), note = "Release sprint overtime", isExpense = false)
                    26 -> addTx(date, "Temporary", (95 + rng.nextInt(0, 120)).toDouble(), note = "Weekend mentoring session", isExpense = false)
                }
            }
        }

        // 2. Prior 2 years (8 sampled months per year so Yearly Report & Multi-Year Bar Charts look rich)
        for (yearOffset in 1..2) {
            val targetYear = today.year - yearOffset
            val scale = if (yearOffset == 1) 0.92 else 0.84
            val rng = Random(targetYear * 73)

            for (month in listOf(1, 3, 5, 6, 8, 9, 11, 12)) {
                val ym = YearMonth.of(targetYear, month)
                addTx(ym.atDay(1), "Salary", (3000 * scale).toInt().toDouble(), note = "Monthly salary", isExpense = false)
                addTx(ym.atDay(2), "House", (900 * scale).toInt().toDouble(), note = "Apartment rent")
                addTx(ym.atDay(6), "Food", ((280 + rng.nextInt(0, 140)) * scale).toInt().toDouble(), note = "Monthly dining & groceries")
                addTx(ym.atDay(10), "Coffee", ((55 + rng.nextInt(0, 35)) * scale).toInt().toDouble(), note = "Coffee & cafes")
                addTx(ym.atDay(13), "Shopping", ((150 + rng.nextInt(0, 160)) * scale).toInt().toDouble(), note = "Shopping & gear")
                addTx(ym.atDay(16), "Freelance", ((320 + rng.nextInt(0, 260)) * scale).toInt().toDouble(), note = "Client engagement", isExpense = false)
                addTx(ym.atDay(19), "Travel", ((140 + rng.nextInt(0, 220)) * scale).toInt().toDouble(), note = "Commute & trips")
                addTx(ym.atDay(22), "Subscriptions", 35.0, note = "Monthly subscriptions")
                addTx(ym.atDay(24), "Pet Care", (50 + rng.nextInt(0, 35)).toDouble(), note = "Pet essentials")
                addTx(ym.atDay(27), "Invest", ((150 + rng.nextInt(0, 150)) * scale).toInt().toDouble(), note = "Investment return", isExpense = false)
            }
        }

        return SampleDataset(
            customCategories = customCategories,
            transactions = transactions
        )
    }
}
