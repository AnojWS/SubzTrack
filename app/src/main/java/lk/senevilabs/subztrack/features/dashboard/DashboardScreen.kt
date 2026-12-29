package lk.senevilabs.subztrack.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.ui.components.AddFab
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.EmptyState
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ProgressMeter
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.color
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.components.shortLabel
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
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = Dimens.ScreenGutter,
            end = Dimens.ScreenGutter,
            top = 40.dp,
            bottom = 96.dp, // clears the floating action button
        ),
        floatingActionButton = { AddFab("Add Subscription", onAddSubscription) },
    ) {
        item {
            AppTopBar(
                title = "Subscriptions",
                navigationIcon = Icons.Default.Menu,
                navigationContentDescription = "Menu",
                onNavigationClick = { /* No drawer yet. */ },
                onProfileClick = onOpenProfile,
            )
        }
        if (state.isLoading) return@ScreenScaffold

        if (state.totals.isNotEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                TotalSpendCard(state.totals, state.budgetCents, onOpenLoans)
            }
        }
        item {
            Spacer(Modifier.height(40.dp))
            Text(
                text = "Your Subscriptions",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (state.categories.size > 1) {
            item {
                Spacer(Modifier.height(Dimens.ItemGap))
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
            Spacer(Modifier.height(Dimens.ItemGap))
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
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        SectionLabel("TOTAL MONTHLY SPEND")
        Spacer(Modifier.height(8.dp))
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
            Spacer(Modifier.height(Dimens.SectionGap))
            BudgetMeter(main.totalCents, budgetCents, main.currency)
        }

        Spacer(Modifier.height(Dimens.SectionGap))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SpendPart("SUBSCRIPTIONS", totals.map { it.currency to it.subscriptionCents }, Modifier.weight(1f))
            SpendPart("LOANS", totals.map { it.currency to it.loanCents }, Modifier.weight(1f), onOpenLoans)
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
    Spacer(Modifier.height(12.dp))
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
        contentPadding = PaddingValues(Dimens.ItemGap),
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

@Composable
private fun SubscriptionCard(
    subscription: Subscription,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SurfaceCard(modifier = modifier, onClick = onClick) {
        MediaRow(
            title = subscription.name,
            subtitle = subscription.plan.ifBlank { subscription.category.label },
            titleStyle = MaterialTheme.typography.titleMedium,
            titleColor = if (subscription.isActive) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            leading = {
                ServiceAvatar(
                    name = subscription.name,
                    color = subscription.colorArgb?.let { Color(it) } ?: subscription.category.color,
                    size = 56.dp,
                )
            },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Money.format(subscription.amountCents, subscription.currency) +
                            if (subscription.cycle == BillingCycle.ANNUALLY) "/yr" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        SectionLabel(
                            if (subscription.isActive) {
                                subscription.nextRenewal(today).shortLabel()
                            } else {
                                "PAUSED"
                            }
                        )
                    }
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
            onOpenLoans = {}, onOpenProfile = {},
        )
    }
}
