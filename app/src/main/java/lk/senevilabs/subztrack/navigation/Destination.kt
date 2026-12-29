package lk.senevilabs.subztrack.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Every reachable screen. Route strings are load-bearing and must not change.
 *
 * [inBottomBar] keeps SETTINGS out of the five-tab bar while still giving it a real
 * route — it is reached from the profile avatar in the top bar.
 */
enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String,
    val inBottomBar: Boolean = true,
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Info, "Dashboard"),
    ADDSUB("addsub", "AddSub", Icons.Default.Add, "Add Subscription"),
    LOANS("loans", "Loans", Icons.AutoMirrored.Filled.List, "Loans"),
    CALENDAR("calendar", "Calendar", Icons.Default.DateRange, "Calendar"),
    INSIGHTS("insights", "Insights", Icons.Default.CheckCircle, "Insights"),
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
