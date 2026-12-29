package lk.senevilabs.subztrack.features.dashboard

import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.data.model.chargesBetween
import lk.senevilabs.subztrack.data.model.monthlySpendByCurrency
import lk.senevilabs.subztrack.data.model.orderCurrencies
import java.time.LocalDate

/** Monthly outgoings in one currency. */
data class CurrencyTotal(val currency: String, val subscriptionCents: Long, val loanCents: Long) {
    val totalCents: Long get() = subscriptionCents + loanCents
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    /** Blank when the user has not given one. */
    val name: String = "",
    /** The profile currency first. They are never added together: there are no exchange rates. */
    val totals: List<CurrencyTotal> = emptyList(),
    /** Null when no budget is set, or nothing is paid in the profile currency. */
    val budgetCents: Long? = null,
    val categories: List<Category> = emptyList(),
    val filter: Category? = null,
    /** Active ones by next renewal, then paused ones. */
    val subscriptions: List<Subscription> = emptyList(),
    /** Everything due from today to a week from now, loans included. */
    val upcoming: List<Charge> = emptyList(),
    /** Loans with a payment that should have been made already. */
    val overdueLoans: List<Loan> = emptyList(),
    val today: LocalDate = LocalDate.now(),
)

fun dashboardState(
    subscriptions: List<Subscription>,
    loans: List<Loan>,
    settings: UserSettings,
    filter: Category?,
    today: LocalDate,
): DashboardUiState {
    val openLoans = loans.filterNot { it.isPaidOff }
    val spend = subscriptions.monthlySpendByCurrency()
    val repayments = openLoans.groupBy { it.currency }
        .mapValues { (_, group) -> group.sumOf { it.nextPaymentCents } }
    val currencies = orderCurrencies(
        used = subscriptions.filter { it.isActive }.map { it.currency } + openLoans.map { it.currency },
        preferred = settings.currency,
    )
    val categories = Category.entries.filter { category -> subscriptions.any { it.category == category } }
    // The filtered category can disappear when its last subscription is deleted.
    val activeFilter = filter?.takeIf { it in categories }

    return DashboardUiState(
        isLoading = false,
        name = settings.name,
        totals = currencies.map { CurrencyTotal(it, spend[it] ?: 0, repayments[it] ?: 0) },
        budgetCents = settings.budgetCents.takeIf { it > 0 && settings.currency in currencies },
        categories = categories,
        filter = activeFilter,
        subscriptions = subscriptions
            .filter { activeFilter == null || it.category == activeFilter }
            .sortedWith(compareByDescending<Subscription> { it.isActive }.thenBy { it.nextRenewal(today) }),
        upcoming = chargesBetween(subscriptions, openLoans, today, today.plusDays(7)),
        overdueLoans = openLoans.filter { it.nextPaymentDate?.isBefore(today) == true },
        today = today,
    )
}
