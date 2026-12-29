package lk.senevilabs.subztrack.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import lk.senevilabs.subztrack.ui.components.AppIcons

/**
 * Every reachable screen. Route strings are load-bearing and must not change.
 *
 * [inBottomBar] is false for screens opened from a tab: ADDSUB from the add button and
 * SETTINGS from the profile avatar.
 */
enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String,
    val inBottomBar: Boolean = true,
) {
    DASHBOARD("dashboard", "Home", Icons.Default.Home, "Home"),
    ADDSUB("addsub", "Add", Icons.Default.Add, "Add subscription", inBottomBar = false),
    LOANS("loans", "Loans", AppIcons.Wallet, "Loans"),
    CALENDAR("calendar", "Calendar", Icons.Default.DateRange, "Calendar"),
    INSIGHTS("insights", "Insights", AppIcons.BarChart, "Insights"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings", inBottomBar = false),
    ;

    companion object {
        val START = DASHBOARD
        val bottomBarEntries = entries.filter { it.inBottomBar }
    }
}

/**
 * Pushed screens that take an id. They are separate from the tabs so that editing one item
 * never disturbs a tab's saved state.
 */
object ItemRoutes {
    const val EDIT_SUBSCRIPTION = "subscription/{id}/edit"
    const val LOAN = "loan/{id}"
    const val LOAN_FORM = "loan/{id}/edit"

    fun editSubscription(id: Long) = "subscription/$id/edit"
    fun loan(id: Long) = "loan/$id"

    /** An [id] of 0 adds a new loan. */
    fun loanForm(id: Long = 0) = "loan/$id/edit"
}
