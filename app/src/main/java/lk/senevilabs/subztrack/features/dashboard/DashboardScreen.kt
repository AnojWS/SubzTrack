package lk.senevilabs.subztrack.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SelectableChip
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.AmbientShadow
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

private const val MonthlyBudget = 150.00
private const val MonthlySpend = 124.50

@Composable
fun DashboardScreen(
    onAddSubscription: () -> Unit,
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSubscription,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Dimens.ItemGap)
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        spotColor = AmbientShadow,
                        ambientColor = AmbientShadow,
                    ),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Subscription")
            }
        },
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
        item {
            Spacer(Modifier.height(Dimens.SectionGap))
            TotalSpendCard()
        }
        item {
            Spacer(Modifier.height(40.dp))
            ActiveSubscriptionsHeader()
        }
        items(sampleSubscriptions, key = { it.id }) { sub ->
            Spacer(Modifier.height(Dimens.ItemGap))
            SubscriptionCard(sub)
        }
    }
}

@Composable
private fun TotalSpendCard(modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        SectionLabel("TOTAL MONTHLY SPEND")
        Spacer(Modifier.height(8.dp))
        Text(
            text = "$%.2f".format(MonthlySpend),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "↗ 4% from last month",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(Modifier.height(Dimens.SectionGap))

        SpendMeter(spend = MonthlySpend, budget = MonthlyBudget)
    }
}

/**
 * The spend meter: a thick primary line on a surfaceContainerHighest track
 * (DESIGN.md section 5).
 */
@Composable
private fun SpendMeter(
    spend: Double,
    budget: Double,
    modifier: Modifier = Modifier,
) {
    SurfaceCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(Dimens.ItemGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionLabel("MONTHLY BUDGET")
            Text(
                text = "$%.2f".format(budget),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((spend / budget).toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

@Composable
private fun ActiveSubscriptionsHeader(modifier: Modifier = Modifier) {
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    val filters = listOf("All", "Streaming", "Work")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Active\nSubscriptions",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                SelectableChip(
                    label = filter,
                    selected = filter == selectedFilter,
                    onClick = { selectedFilter = filter },
                )
            }
        }
    }
}

@Composable
private fun SubscriptionCard(sub: SubItem, modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        onClick = { /* Subscription details are not built yet. */ },
    ) {
        MediaRow(
            title = sub.name,
            subtitle = sub.plan,
            titleStyle = MaterialTheme.typography.titleMedium,
            leading = { ServiceAvatar(name = sub.name, color = sub.color, size = 56.dp) },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$%.2f".format(sub.price),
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
                        SectionLabel("📅 ${sub.date}")
                    }
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDashboard() {
    SubzTrackTheme {
        DashboardScreen(onAddSubscription = {}, onOpenProfile = {})
    }
}
