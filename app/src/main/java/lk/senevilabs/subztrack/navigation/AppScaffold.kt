package lk.senevilabs.subztrack.navigation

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import lk.senevilabs.subztrack.features.add_subscription.AddSubscriptionScreen
import lk.senevilabs.subztrack.features.calendar.CalendarScreen
import lk.senevilabs.subztrack.features.dashboard.DashboardScreen
import lk.senevilabs.subztrack.features.insights.InsightsScreen
import lk.senevilabs.subztrack.features.settings.SettingsScreen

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
        },
    ) { contentPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(contentPadding),
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val openSettings = { navController.navigateOnce(Destination.SETTINGS) }

    NavHost(
        navController = navController,
        startDestination = Destination.START.route,
        modifier = modifier,
    ) {
        composable(Destination.DASHBOARD.route) {
            DashboardScreen(
                onAddSubscription = { navController.switchTab(Destination.ADDSUB) },
                onOpenProfile = openSettings,
            )
        }
        composable(Destination.ADDSUB.route) {
            AddSubscriptionScreen(
                onBack = { navController.popBackStack() },
                onOpenProfile = openSettings,
            )
        }
        composable(Destination.CALENDAR.route) {
            CalendarScreen(onOpenProfile = openSettings)
        }
        composable(Destination.INSIGHTS.route) {
            InsightsScreen(onOpenProfile = openSettings)
        }
        composable(Destination.SETTINGS.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

/**
 * Tab switching. Without popUpTo the back stack grew one entry per tab tap; saveState /
 * restoreState preserve each tab's scroll position across switches.
 */
private fun NavHostController.switchTab(destination: Destination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Push a non-tab screen, ignoring repeat taps that would stack duplicates. */
private fun NavHostController.navigateOnce(destination: Destination) {
    navigate(destination.route) { launchSingleTop = true }
}
