package lk.senevilabs.subztrack.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.features.add_subscription.AddSubscriptionScreen
import lk.senevilabs.subztrack.features.add_subscription.AddSubscriptionViewModel
import lk.senevilabs.subztrack.features.calendar.CalendarScreen
import lk.senevilabs.subztrack.features.calendar.CalendarViewModel
import lk.senevilabs.subztrack.features.dashboard.DashboardScreen
import lk.senevilabs.subztrack.features.dashboard.DashboardViewModel
import lk.senevilabs.subztrack.features.insights.InsightsScreen
import lk.senevilabs.subztrack.features.insights.InsightsViewModel
import lk.senevilabs.subztrack.features.loans.LoanDetailScreen
import lk.senevilabs.subztrack.features.loans.LoanDetailViewModel
import lk.senevilabs.subztrack.features.loans.LoanFormScreen
import lk.senevilabs.subztrack.features.loans.LoanFormViewModel
import lk.senevilabs.subztrack.features.loans.LoansScreen
import lk.senevilabs.subztrack.features.loans.LoansViewModel
import lk.senevilabs.subztrack.features.settings.SettingsScreen
import lk.senevilabs.subztrack.features.settings.SettingsViewModel

/**
 * The only Scaffold in the app. It owns the window insets and the bottom bar; screens
 * below it use ScreenScaffold, which is insets-free.
 */
@Composable
fun AppScaffold(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // Selection is derived from the back stack, not tracked in parallel state, so the
    // highlight stays correct when the user navigates with the system back gesture.
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            // Forms and details get the whole screen; Back returns to the tab.
            if (currentRoute == null || Destination.bottomBarEntries.any { it.route == currentRoute }) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    windowInsets = NavigationBarDefaults.windowInsets,
                ) {
                    Destination.bottomBarEntries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { navController.switchTab(destination) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.contentDescription,
                                )
                            },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .imePadding(), // keeps the focused form field above the keyboard
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val openSettings = { navController.navigateOnce(Destination.SETTINGS.route) }
    val idArgument = listOf(navArgument("id") { type = NavType.LongType })

    NavHost(
        navController = navController,
        startDestination = Destination.START.route,
        modifier = modifier,
    ) {
        composable(Destination.DASHBOARD.route) {
            val viewModel = hiltViewModel<DashboardViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            DashboardScreen(
                state = state,
                onFilterChange = viewModel::setFilter,
                onAddSubscription = { navController.navigateOnce(Destination.ADDSUB.route) },
                onOpenSubscription = { navController.navigateOnce(ItemRoutes.editSubscription(it)) },
                onOpenLoans = { navController.switchTab(Destination.LOANS) },
                onOpenCalendar = { navController.switchTab(Destination.CALENDAR) },
                onOpenSettings = openSettings,
            )
        }
        composable(Destination.ADDSUB.route) {
            SubscriptionForm(onLeave = { navController.popBackStack() })
        }
        composable(ItemRoutes.EDIT_SUBSCRIPTION, idArgument) {
            SubscriptionForm(onLeave = { navController.popBackStack() })
        }
        composable(Destination.LOANS.route) {
            val viewModel = hiltViewModel<LoansViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LoansScreen(
                state = state,
                onAddLoan = { navController.navigateOnce(ItemRoutes.loanForm()) },
                onOpenLoan = { navController.navigateOnce(ItemRoutes.loan(it)) },
                onOpenSettings = openSettings,
            )
        }
        composable(ItemRoutes.LOAN, idArgument) {
            val viewModel = hiltViewModel<LoanDetailViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LoanDetailScreen(
                state = state,
                onExtraInputChange = viewModel::setExtraInput,
                onMarkPaid = viewModel::markPaid,
                onAddExtraPayment = viewModel::addExtraPayment,
                onDeletePayment = viewModel::deletePayment,
                onEdit = { state.loan?.let { navController.navigateOnce(ItemRoutes.loanForm(it.id)) } },
                onBack = { navController.popBackStack() },
            )
        }
        composable(ItemRoutes.LOAN_FORM, idArgument) {
            val viewModel = hiltViewModel<LoanFormViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.isDone) {
                when {
                    !state.isDone -> Unit
                    // Skip the detail screen: there is nothing left to show on it.
                    state.isDeleted -> navController.popBackStack(Destination.LOANS.route, inclusive = false)
                    else -> navController.popBackStack()
                }
            }
            LoanFormScreen(
                state = state,
                onChange = viewModel::update,
                onSave = viewModel::save,
                onDelete = viewModel::delete,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Destination.CALENDAR.route) {
            val viewModel = hiltViewModel<CalendarViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CalendarScreen(
                state = state,
                onSelectDay = viewModel::selectDay,
                onChangeMonth = viewModel::changeMonth,
                onOpenCharge = {
                    navController.navigateOnce(
                        when (val source = it.source) {
                            is Charge.Source.Sub -> ItemRoutes.editSubscription(source.subscription.id)
                            is Charge.Source.Repayment -> ItemRoutes.loan(source.loan.id)
                        }
                    )
                },
                onOpenSettings = openSettings,
            )
        }
        composable(Destination.INSIGHTS.route) {
            val viewModel = hiltViewModel<InsightsViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            InsightsScreen(
                state = state,
                onCurrencyChange = viewModel::setCurrency,
                onOpenSettings = openSettings,
            )
        }
        composable(Destination.SETTINGS.route) {
            val viewModel = hiltViewModel<SettingsViewModel>()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                state = state,
                onNameChange = viewModel::setName,
                onCurrencyChange = viewModel::setCurrency,
                onBudgetChange = viewModel::setBudget,
                onThemeChange = viewModel::setTheme,
                onReplayTour = viewModel::replayTour,
                onRemindersChange = viewModel::setReminders,
                onExport = viewModel::export,
                onImport = viewModel::import,
                onClear = viewModel::clear,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

/** Shared by the add route and the edit route; the ViewModel tells them apart by id. */
@Composable
private fun SubscriptionForm(onLeave: () -> Unit) {
    val viewModel = hiltViewModel<AddSubscriptionViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) { if (state.isDone) onLeave() }
    AddSubscriptionScreen(
        state = state,
        onChange = viewModel::update,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onBack = onLeave,
    )
}

/**
 * Tab switching. Without popUpTo the back stack grew one entry per tab tap; saveState /
 * restoreState preserve each tab's scroll position across switches.
 */
private fun NavHostController.switchTab(destination: Destination) {
    // The start tab is always at the bottom of the stack. Navigating to it would restore
    // whatever was last open above it, such as Settings, so pop back to it instead.
    if (destination == Destination.START) {
        popBackStack(destination.route, inclusive = false, saveState = true)
        return
    }
    // Tapping the current tab from one of its own screens returns to the tab's first screen.
    if (popBackStack(destination.route, inclusive = false)) return
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Push a non-tab screen, ignoring repeat taps that would stack duplicates. */
private fun NavHostController.navigateOnce(route: String) {
    navigate(route) { launchSingleTop = true }
}
