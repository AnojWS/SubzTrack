package lk.senevilabs.subztrack.features.dashboard

import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.monthlySpendByCurrency
import java.time.LocalDate

/** Monthly outgoings in one currency. */
data class CurrencyTotal(val currency: String, val subscriptionCents: Long, val loanCents: Long) {
    val totalCents: Long get() = subscriptionCents + loanCents
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    /** Most-used currency first. They are never added together: there are no exchange rates. */
    val totals: List<CurrencyTotal> = emptyList(),
    val categories: List<Category> = emptyList(),
    val filter: Category? = null,
    /** Active ones by next renewal, then paused ones. */
    val subscriptions: List<Subscription> = emptyList(),
    val today: LocalDate = LocalDate.now(),
)

fun dashboardState(
    subscriptions: List<Subscription>,
    loans: List<Loan>,
    filter: Category?,
    today: LocalDate,
): DashboardUiState {
    val openLoans = loans.filterNot { it.isPaidOff }
    val spend = subscriptions.monthlySpendByCurrency()
    val repayments = openLoans.groupBy { it.currency }
        .mapValues { (_, group) -> group.sumOf { it.nextPaymentCents } }
    val uses = (subscriptions.filter { it.isActive }.map { it.currency } + openLoans.map { it.currency })
        .groupingBy { it }.eachCount()
    val categories = Category.entries.filter { category -> subscriptions.any { it.category == category } }
    // The filtered category can disappear when its last subscription is deleted.
    val activeFilter = filter?.takeIf { it in categories }

    return DashboardUiState(
        isLoading = false,
        totals = uses.keys
            .sortedWith(compareByDescending<String> { uses.getValue(it) }.thenBy { it })
            .map { CurrencyTotal(it, spend[it] ?: 0, repayments[it] ?: 0) },
        categories = categories,
        filter = activeFilter,
        subscriptions = subscriptions
            .filter { activeFilter == null || it.category == activeFilter }
            .sortedWith(compareByDescending<Subscription> { it.isActive }.thenBy { it.nextRenewal(today) }),
        today = today,
    )
}
