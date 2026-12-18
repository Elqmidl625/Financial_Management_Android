package com.hust.financialmanagement.ui.navigation

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hust.financialmanagement.ui.budget.BudgetScreen
import com.hust.financialmanagement.ui.budget.BudgetViewModel
import com.hust.financialmanagement.ui.calendar.CalendarScreen
import com.hust.financialmanagement.ui.calendar.CalendarViewModel
import com.hust.financialmanagement.ui.input.InputScreen
import com.hust.financialmanagement.ui.input.InputViewModel
import com.hust.financialmanagement.ui.more.CurrencySelectionScreen
import com.hust.financialmanagement.ui.more.CurrencyViewModel
import com.hust.financialmanagement.ui.more.CustomCategoryManagerScreen
import com.hust.financialmanagement.ui.more.CustomCategoryViewModel
import com.hust.financialmanagement.ui.more.MoreScreen
import com.hust.financialmanagement.ui.more.MoreViewModel
import com.hust.financialmanagement.ui.recurring.RecurringScreen
import com.hust.financialmanagement.ui.recurring.RecurringViewModel
import com.hust.financialmanagement.ui.report.CategoryBarChartScreen
import com.hust.financialmanagement.ui.report.CategoryBarChartViewModel
import com.hust.financialmanagement.ui.report.ReportScreen
import com.hust.financialmanagement.ui.report.ReportViewModel
import com.hust.financialmanagement.ui.shared.AppViewModelProvider
import com.hust.financialmanagement.ui.shared.SharedAppViewModel
import com.hust.financialmanagement.ui.theme.FinancialTheme
import com.hust.financialmanagement.util.CalendarHelper

@Composable
fun FinancialApp(
    widthSizeClass: WindowWidthSizeClass,
    sharedAppViewModel: SharedAppViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevelNames = TopLevelDestination.entries.map { it.name }.toSet()
    val showTopLevelChrome = currentRoute == null || currentRoute in topLevelNames
    val useNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact
    val isWideScreen = widthSizeClass != WindowWidthSizeClass.Compact

    val activeYearMonth by sharedAppViewModel.activeYearMonth.collectAsStateWithLifecycle()

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
        navController.navigate(destination.name) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navHostContent: @Composable (Modifier) -> Unit = { contentModifier ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Input.name,
            modifier = contentModifier
        ) {
            composable(TopLevelDestination.Input.name) {
                val vm: InputViewModel = viewModel(factory = AppViewModelProvider.Factory)
                InputScreen(viewModel = vm)
            }

            composable(TopLevelDestination.Calendar.name) {
                val vm: CalendarViewModel = viewModel(factory = AppViewModelProvider.Factory)
                CalendarScreen(
                    viewModel = vm,
                    sharedAppViewModel = sharedAppViewModel,
                    isWideScreen = isWideScreen,
                    onAddTransactionForDate = { date ->
                        navController.navigate(
                            DetailRoutes.addForDate(CalendarHelper.toEpochMillis(date))
                        )
                    },
                    onEditTransaction = { txId ->
                        navController.navigate(DetailRoutes.editTransaction(txId))
                    }
                )
            }

            composable(TopLevelDestination.Report.name) {
                val vm: ReportViewModel = viewModel(factory = AppViewModelProvider.Factory)
                ReportScreen(
                    viewModel = vm,
                    sharedAppViewModel = sharedAppViewModel,
                    isWideScreen = isWideScreen,
                    onCategoryClick = { categoryName, isExpense, isMonthlyMode ->
                        navController.navigate(
                            DetailRoutes.categoryChart(categoryName, isExpense, isMonthlyMode)
                        )
                    },
                    onOpenBudgets = {
                        navController.navigate(DetailRoutes.BUDGETS)
                    }
                )
            }

            composable(TopLevelDestination.More.name) {
                val vm: MoreViewModel = viewModel(factory = AppViewModelProvider.Factory)
                MoreScreen(
                    viewModel = vm,
                    onOpenBudgets = {
                        navController.navigate(DetailRoutes.BUDGETS)
                    },
                    onOpenRecurring = {
                        navController.navigate(DetailRoutes.RECURRING)
                    },
                    onOpenCustomCategories = {
                        navController.navigate(DetailRoutes.CUSTOM_CATEGORIES)
                    },
                    onOpenCurrencySelection = {
                        navController.navigate(DetailRoutes.CURRENCY_SELECTION)
                    }
                )
            }

            composable(
                route = DetailRoutes.ADD_FOR_DATE_PATTERN,
                arguments = listOf(
                    navArgument(DetailRoutes.ADD_FOR_DATE_ARG) { type = NavType.LongType }
                )
            ) { entry ->
                val dateMillis = entry.arguments?.getLong(DetailRoutes.ADD_FOR_DATE_ARG)
                val vm: InputViewModel = viewModel(factory = AppViewModelProvider.Factory)
                InputScreen(
                    viewModel = vm,
                    initialDateMillis = dateMillis,
                    showBackButton = true,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DetailRoutes.EDIT_TX_PATTERN,
                arguments = listOf(
                    navArgument(DetailRoutes.EDIT_TX_ARG) { type = NavType.LongType }
                )
            ) { entry ->
                val txId = entry.arguments?.getLong(DetailRoutes.EDIT_TX_ARG)
                val vm: InputViewModel = viewModel(factory = AppViewModelProvider.Factory)
                InputScreen(
                    viewModel = vm,
                    editingTransactionId = txId,
                    showBackButton = true,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DetailRoutes.CATEGORY_CHART_PATTERN,
                arguments = listOf(
                    navArgument(DetailRoutes.CHART_CATEGORY_ARG) { type = NavType.StringType },
                    navArgument(DetailRoutes.CHART_IS_EXPENSE_ARG) { type = NavType.BoolType },
                    navArgument(DetailRoutes.CHART_IS_MONTHLY_ARG) { type = NavType.BoolType }
                )
            ) { entry ->
                val encodedCategory = entry.arguments?.getString(DetailRoutes.CHART_CATEGORY_ARG).orEmpty()
                val categoryName = Uri.decode(encodedCategory)
                val isExpense = entry.arguments?.getBoolean(DetailRoutes.CHART_IS_EXPENSE_ARG) ?: true
                val isMonthlyMode = entry.arguments?.getBoolean(DetailRoutes.CHART_IS_MONTHLY_ARG) ?: true
                val vm: CategoryBarChartViewModel = viewModel(factory = AppViewModelProvider.Factory)
                CategoryBarChartScreen(
                    viewModel = vm,
                    categoryName = categoryName,
                    isExpense = isExpense,
                    isMonthlyMode = isMonthlyMode,
                    activeYear = activeYearMonth.year,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DetailRoutes.CUSTOM_CATEGORIES) {
                val vm: CustomCategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
                CustomCategoryManagerScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DetailRoutes.CURRENCY_SELECTION) {
                val vm: CurrencyViewModel = viewModel(factory = AppViewModelProvider.Factory)
                CurrencySelectionScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DetailRoutes.BUDGETS) {
                val vm: BudgetViewModel = viewModel(factory = AppViewModelProvider.Factory)
                BudgetScreen(
                    viewModel = vm,
                    sharedAppViewModel = sharedAppViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DetailRoutes.RECURRING) {
                val vm: RecurringViewModel = viewModel(factory = AppViewModelProvider.Factory)
                RecurringScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }

    if (useNavigationRail) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (showTopLevelChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.name
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(destination) },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = stringResource(destination.labelRes)
                                    )
                                },
                                label = { Text(stringResource(destination.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    VerticalDivider(thickness = 0.75.dp, color = FinancialTheme.financeColors.divider)
                }
                navHostContent(Modifier.weight(1f).fillMaxHeight())
            }
        }
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showTopLevelChrome) {
                    FloatingPillNavDock(
                        currentRoute = currentRoute,
                        onSelect = navigateToTopLevel
                    )
                }
            }
        ) { innerPadding ->
            navHostContent(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun FloatingPillNavDock(
    currentRoute: String?,
    onSelect: (TopLevelDestination) -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    val dockShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = dockShape,
                    ambientColor = financeColors.cardShadow,
                    spotColor = financeColors.cardShadow
                ),
            shape = dockShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, financeColors.subtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.name ||
                        (currentRoute == null && destination == TopLevelDestination.Input)
                    DockNavItem(
                        destination = destination,
                        selected = selected,
                        onClick = { onSelect(destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockNavItem(
    destination: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(200),
        label = "dockBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "dockContent"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(pillBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = stringResource(destination.labelRes),
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(destination.labelRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}
