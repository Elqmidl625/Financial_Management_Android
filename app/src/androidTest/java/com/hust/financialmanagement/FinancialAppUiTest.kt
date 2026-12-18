package com.hust.financialmanagement

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FinancialAppUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainTabs_areDisplayedAndNavigable() {
        composeTestRule.onNodeWithText("Input").assertIsDisplayed()
        composeTestRule.onNodeWithText("Calendar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Report").assertIsDisplayed()
        composeTestRule.onNodeWithText("More").assertIsDisplayed()

        composeTestRule.onNodeWithText("Calendar").performClick()
        composeTestRule.onNodeWithText("Net Balance").assertIsDisplayed()

        composeTestRule.onNodeWithText("Report").performClick()
        composeTestRule.onNodeWithText("Monthly").assertIsDisplayed()

        composeTestRule.onNodeWithText("More").performClick()
        composeTestRule.onNodeWithText("Custom Categories").assertIsDisplayed()
        composeTestRule.onNodeWithText("Currency & Exchange Rates").assertIsDisplayed()
    }

    @Test
    fun inputTab_emptySubmitShowsValidationDialog() {
        composeTestRule.onNodeWithText("Add Expense").performClick()
        composeTestRule.onNodeWithText("Lack of information!").assertIsDisplayed()
        composeTestRule.onNodeWithText("OK").performClick()
    }
}
