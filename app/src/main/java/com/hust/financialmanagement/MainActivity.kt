package com.hust.financialmanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hust.financialmanagement.ui.navigation.FinancialApp
import com.hust.financialmanagement.ui.shared.AppViewModelProvider
import com.hust.financialmanagement.ui.shared.SharedAppViewModel
import com.hust.financialmanagement.ui.theme.FinancialManagementTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val sharedAppViewModel: SharedAppViewModel = viewModel(
                factory = AppViewModelProvider.Factory
            )
            val themeMode by sharedAppViewModel.themeMode.collectAsStateWithLifecycle()

            FinancialManagementTheme(themeMode = themeMode) {
                FinancialApp(
                    widthSizeClass = windowSizeClass.widthSizeClass,
                    sharedAppViewModel = sharedAppViewModel
                )
            }
        }
    }
}
