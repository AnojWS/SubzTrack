package lk.senevilabs.subztrack.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.ui.components.AddFab
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.EmptyState
import lk.senevilabs.subztrack.ui.components.IconTile
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ProgressMeter
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SubscriptionAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.color
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.components.relativeLabel
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import java.time.LocalDate

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onFilterChange: (Category?) -> Unit,
    onAddSubscription: () -> Unit,
    onOpenSubscription: (Long) -> Unit,
    onOpenLoans: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = Dimens.ScreenGutter,
            end = Dimens.ScreenGutter,
            top = Dimens.ItemGap,
            bottom = 96.dp, // clears the floating action button
        ),
        floatingActionButton = { AddFab("Add Subscription", onAddSubscription) },
    ) {
        item {
            AppTopBar(
                title = if (state.name.isBlank()) "Your month" else "Hi, ${state.name}",
                onSettingsClick = onOpenSettings,
            )
        }
        if (state.isLoading) return@ScreenScaffold

        if (state.totals.isNotEmpty()) {
            item {
                TotalSpendCard(state.totals, state.budgetCents, onOpenLoans)
            }
        }
        if (state.overdueLoans.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                OverdueCard(state.overdueLoans, onOpenLoans)
            }
        }
        if (state.upcoming.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                UpcomingCard(state.upcoming, state.today, onOpenCalendar)
            }
        }
        item {
            Spacer(Modifier.height(if (state.totals.isEmpty()) 0.dp else Dimens.SectionGap))
            Text(
                text = "Subscriptions",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (state.categories.size > 1) {
            item {
                Spacer(Modifier.height(12.dp))
                ChipRow(
                    options = listOf(null) + state.categories,
                    selected = state.filter,
                    label = { it?.label ?: "All" },
                    onSelect = onFilterChange,
                )
            }
        }
        if (state.subscriptions.isEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.ItemGap))
                EmptyState(
                    title = "Nothing here yet",
                    message = "Tap + to add your first subscription and see what it costs you each month.",
                )
            }
        }
        items(state.subscriptions, key = { it.id }) { subscription ->
            Spacer(Modifier.height(8.dp))
            SubscriptionCard(
                subscription = subscription,
                today = state.today,
                onClick = { onOpenSubscription(subscription.id) },
            )
        }
    }
}

@Composable
private fun TotalSpendCard(
    totals: List<CurrencyTotal>,
    budgetCents: Long?,
    onOpenLoans: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val main = totals.first()
    val amount = Money.format(main.totalCents, main.currency)

    SurfaceCard(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(Dimens.CardPadding),
    ) {
        SectionLabel("TOTAL PER MONTH")
        Spacer(Modifier.height(4.dp))
        Text(
            text = amount,
            // The hero size only has room for short amounts such as "$124.50".
            style = if (amount.length <= 7) {
                MaterialTheme.typography.displayLarge
            } else {
                MaterialTheme.typography.displaySmall
            },
            color = MaterialTheme.colorScheme.onSurface,
        )
        totals.drop(1).forEach {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "+ ${Money.format(it.totalCents, it.currency)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (budgetCents != null) {
            Spacer(Modifier.height(12.dp))
            BudgetMeter(main.totalCents, budgetCents, main.currency)
        }

        // Without loans the split would only repeat the total.
        if (totals.any { it.loanCents > 0 }) {
            Spacer(Modifier.height(Dimens.ItemGap))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SpendPart("SUBSCRIPTIONS", totals.map { it.currency to it.subscriptionCents }, Modifier.weight(1f))
                SpendPart("LOANS", totals.map { it.currency to it.loanCents }, Modifier.weight(1f), onOpenLoans)
            }
        }
    }
}

@Composable
private fun BudgetMeter(spentCents: Long, budgetCents: Long, currency: String) {
    val left = budgetCents - spentCents
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SectionLabel("BUDGET ${Money.format(budgetCents, currency)}")
        SectionLabel(
            text = if (left >= 0) {
                "${Money.format(left, currency)} LEFT"
            } else {
                "${Money.format(-left, currency)} OVER"
            },
            color = if (left >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
    }
    Spacer(Modifier.height(8.dp))
    ProgressMeter((spentCents.toDouble() / budgetCents).toFloat())
}

@Composable
private fun SpendPart(
    label: String,
    amounts: List<Pair<String, Long>>,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    SurfaceCard(
        modifier = modifier,
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        SectionLabel(label)
        val spent = amounts.filter { (_, cents) -> cents > 0 }.ifEmpty { amounts.take(1) }
        spent.forEach { (currency, cents) ->
            Spacer(Modifier.height(4.dp))
            Text(
                text = Money.format(cents, currency),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** The week ahead in one line; the calendar has the rest. */
@Composable
private fun UpcomingCard(charges: List<Charge>, today: LocalDate, onClick: () -> Unit) {
    val next = charges.first()
    val totals = charges.groupBy { it.currency }
        .map { (currency, group) -> Money.format(group.sumOf { it.amountCents }, currency) }
    SurfaceCard(
        onClick = onClick,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentPadding = PaddingValues(14.dp),
    ) {
        MediaRow(
            title = if (charges.size == 1) "1 payment in 7 days" else "${charges.size} payments in 7 days",
            subtitle = "Next: ${next.name}, ${next.date.relativeLabel(today).lowercase()}",
            leading = {
                IconTile(
                    icon = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    background = MaterialTheme.colorScheme.surfaceContainerLowest,
                )
            },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    totals.forEach {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun OverdueCard(loans: List<Loan>, onClick: () -> Unit) {
    SurfaceCard(
        onClick = onClick,
        color = MaterialTheme.colorScheme.errorContainer,
        contentPadding = PaddingValues(14.dp),
    ) {
        Text(
            text = if (loans.size == 1) "${loans.single().name} payment is overdue" else "${loans.size} loan payments are overdue",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun SubscriptionCard(
    subscription: Subscription,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val renewal = subscription.nextRenewal(today)
    SurfaceCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        MediaRow(
            title = subscription.name,
            subtitle = subscription.plan.ifBlank { subscription.category.label },
            titleColor = if (subscription.isActive) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            leading = { SubscriptionAvatar(subscription) },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Money.format(subscription.amountCents, subscription.currency) +
                            if (subscription.cycle == BillingCycle.ANNUALLY) "/yr" else "",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (subscription.isActive) renewal.relativeLabel(today) else "Paused",
                        style = MaterialTheme.typography.bodySmall,
                        // Only what is close stands out.
                        color = if (subscription.isActive && renewal.isBefore(today.plusDays(4))) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDashboard() {
    val today = LocalDate.of(2026, 10, 1)
    val netflix = Subscription(
        1, "Netflix", "Premium 4K Plan", 1999, "USD", BillingCycle.MONTHLY, today, Category.ENTERTAINMENT,
    )
    SubzTrackTheme {
        DashboardScreen(
            state = dashboardState(
                listOf(netflix, netflix.copy(id = 2, name = "Adobe", category = Category.SOFTWARE)),
                emptyList(), UserSettings(budgetCents = 5000), null, today,
            ),
            onFilterChange = {}, onAddSubscription = {}, onOpenSubscription = {},
            onOpenLoans = {}, onOpenCalendar = {}, onOpenSettings = {},
        )
    }
}
