package lk.senevilabs.subztrack.features.insights

import androidx.compose.ui.graphics.Color
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.data.model.chargesBetween
import lk.senevilabs.subztrack.data.model.orderCurrencies
import lk.senevilabs.subztrack.data.model.renewals
import lk.senevilabs.subztrack.ui.components.color
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.theme.OnSurfaceVariant
import java.time.LocalDate
import java.time.YearMonth

/** One wedge of the spend donut. [share] is a fraction of the total, summing to 1.0. */
data class CategorySlice(val name: String, val cents: Long, val share: Float, val color: Color)

data class MonthSpend(val month: YearMonth, val cents: Long)

data class Insight(val title: String, val text: String, val isWarning: Boolean = false)

data class InsightsUiState(
    val isLoading: Boolean = true,
    /** Everything below is in [currency] only; the user can switch between [currencies]. */
    val currencies: List<String> = emptyList(),
    val currency: String = "USD",
    val monthlyCents: Long = 0,
    val subscriptionCount: Int = 0,
    val slices: List<CategorySlice> = emptyList(),
    val history: List<MonthSpend> = emptyList(),
    val insights: List<Insight> = emptyList(),
)

private const val HistoryMonths = 6L

fun insightsState(
    subscriptions: List<Subscription>,
    loans: List<Loan>,
    settings: UserSettings,
    chosenCurrency: String?,
    today: LocalDate,
): InsightsUiState {
    val allActive = subscriptions.filter { it.isActive }
    val currencies = orderCurrencies(
        used = allActive.map { it.currency } + loans.map { it.currency },
        preferred = settings.currency,
    )
    val currency = chosenCurrency?.takeIf { it in currencies }
        ?: currencies.firstOrNull()
        ?: return InsightsUiState(isLoading = false)

    val active = allActive.filter { it.currency == currency }
    val allLoans = loans.filter { it.currency == currency }
    val openLoans = allLoans.filterNot { it.isPaidOff }
    val loanCents = openLoans.sumOf { it.nextPaymentCents }
    val monthly = active.sumOf { it.monthlyCents } + loanCents

    return InsightsUiState(
        isLoading = false,
        currencies = currencies,
        currency = currency,
        monthlyCents = monthly,
        subscriptionCount = active.size,
        slices = slices(active, loanCents, monthly),
        history = history(active, allLoans, today),
        insights = insights(active, openLoans, monthly, settings, currency, today),
    )
}

private fun slices(active: List<Subscription>, loanCents: Long, total: Long): List<CategorySlice> {
    fun slice(name: String, cents: Long, color: Color) =
        CategorySlice(name, cents, (cents.toDouble() / total).toFloat(), color)

    val categories = Category.entries.map { category ->
        slice(
            category.label,
            active.filter { it.category == category }.sumOf { it.monthlyCents },
            category.color,
        )
    }
    return (categories + slice("Loans", loanCents, OnSurfaceVariant))
        .filter { it.cents > 0 }
        .sortedByDescending { it.cents }
}

/**
 * What was charged in each recent month, up to today. Prices are today's prices: past ones
 * are not recorded. Loans count what the user marked as paid.
 */
private fun history(active: List<Subscription>, loans: List<Loan>, today: LocalDate): List<MonthSpend> {
    val thisMonth = YearMonth.from(today)
    return (HistoryMonths - 1 downTo 0).map { ago ->
        val month = thisMonth.minusMonths(ago)
        val end = minOf(month.atEndOfMonth(), today)
        val renewed = active.sumOf { it.renewals(month.atDay(1), end).size * it.amountCents }
        val repaid = loans.flatMap { it.payments }
            .filter { YearMonth.from(it.paidOn) == month }
            .sumOf { it.amountCents }
        MonthSpend(month, renewed + repaid)
    }
}

private fun insights(
    active: List<Subscription>,
    openLoans: List<Loan>,
    monthly: Long,
    settings: UserSettings,
    currency: String,
    today: LocalDate,
): List<Insight> = buildList {
    fun money(cents: Long) = Money.format(cents, currency)
    fun yearly(sub: Subscription) = sub.amountCents * 12 / sub.cycle.months

    val overdue = openLoans.filter { it.nextPaymentDate?.isBefore(today) == true }
    if (overdue.isNotEmpty()) {
        add(Insight("Payment overdue", overdue.joinToString { it.name }, isWarning = true))
    }
    if (settings.budgetCents > 0 && settings.currency == currency && monthly > settings.budgetCents) {
        add(Insight("Over budget", "${money(monthly - settings.budgetCents)} more than you planned each month.", isWarning = true))
    }
    active.groupBy { it.name.trim().lowercase() }.values.filter { it.size > 1 }.forEach {
        add(Insight("Paying twice?", "${it.first().name} is on your list ${it.size} times.", isWarning = true))
    }
    val soon = chargesBetween(active, openLoans, today, today.plusDays(7))
    if (soon.isNotEmpty()) {
        val count = if (soon.size == 1) "1 payment" else "${soon.size} payments"
        add(Insight("Due within 7 days", "$count, ${money(soon.sumOf { it.amountCents })} in total."))
    }
    if (active.isNotEmpty()) {
        add(Insight("Subscriptions per year", "At today's prices you pay ${money(active.sumOf(::yearly))} a year."))
    }
    if (active.size > 1) {
        val top = active.maxBy(::yearly)
        add(Insight("Biggest subscription", "${top.name} costs ${money(yearly(top))} a year."))
    }
}
