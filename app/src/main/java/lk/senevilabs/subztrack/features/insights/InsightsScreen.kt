package lk.senevilabs.subztrack.features.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.EmptyState
import lk.senevilabs.subztrack.ui.components.IconTile
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import lk.senevilabs.subztrack.ui.theme.isDark
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun InsightsScreen(
    state: InsightsUiState,
    onCurrencyChange: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Insights",
                onSettingsClick = onOpenSettings,
            )
        }
        if (state.isLoading) return@ScreenScaffold
        if (state.currencies.isEmpty()) {
            item {
                EmptyState(
                    title = "Nothing to show yet",
                    message = "Add a subscription or a loan and your spending will appear here.",
                )
            }
            return@ScreenScaffold
        }
        if (state.currencies.size > 1) {
            item {
                ChipRow(state.currencies, state.currency, { it }, onCurrencyChange)
                Spacer(Modifier.height(Dimens.ItemGap))
            }
        }
        item { SummaryBanner(state) }
        if (state.slices.isNotEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                BreakdownCard(state)
            }
        }
        if (state.history.any { it.cents > 0 }) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                HistoryCard(state)
            }
        }
        if (state.insights.isNotEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                Text(
                    text = "Worth Knowing",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        items(state.insights) { insight ->
            Spacer(Modifier.height(Dimens.ItemGap))
            InsightCard(insight)
        }
    }
}

@Composable
private fun SummaryBanner(state: InsightsUiState) {
    SurfaceCard(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.ItemGap),
        ) {
            SummaryStat("TOTAL MONTHLY", Money.format(state.monthlyCents, state.currency), Modifier.weight(3f))
            SummaryStat("SUBSCRIPTIONS", state.subscriptionCount.toString(), Modifier.weight(2f))
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun BreakdownCard(state: InsightsUiState) {
    val colors = state.slices.associate { it.name to it.color.onChart() }
    SurfaceCard(contentPadding = PaddingValues(Dimens.SectionGap)) {
        Text(
            text = "Monthly Spend by Category",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(220.dp)
                .padding(Dimens.SectionGap),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Flat ends: rounded ones overlap their neighbours and hide small slices.
                val stroke = Stroke(width = 24.dp.toPx())
                var startAngle = -90f
                state.slices.forEach { slice ->
                    val sweep = 360f * slice.share
                    drawArc(colors.getValue(slice.name), startAngle, sweep, useCenter = false, style = stroke)
                    startAngle += sweep
                }
            }
            Text(
                text = Money.format(state.monthlyCents, state.currency),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        state.slices.forEachIndexed { index, slice ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            BreakdownItem(slice, state.currency)
        }
    }
}

/** The palette is tuned for white cards; on dark ones it needs more light. */
@Composable
private fun Color.onChart(): Color =
    if (MaterialTheme.colorScheme.isDark) lerp(this, Color.White, 0.35f) else this

@Composable
private fun BreakdownItem(slice: CategorySlice, currency: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = Dimens.ItemGap, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(slice.color.onChart()),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = slice.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${Money.format(slice.cents, currency)} • ${(slice.share * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private val BarAreaHeight = 120.dp

@Composable
private fun HistoryCard(state: InsightsUiState) {
    val highest = state.history.maxOf { it.cents }

    SurfaceCard(contentPadding = PaddingValues(Dimens.SectionGap)) {
        Text(
            text = "Last 6 Months",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Highest: ${Money.format(highest, state.currency)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.ItemGap))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            state.history.forEachIndexed { index, month ->
                val isCurrent = index == state.history.lastIndex
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(maxOf(2.dp, BarAreaHeight * (month.cents.toDouble() / highest).toFloat()))
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(
                                if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                            ),
                    )
                    Spacer(Modifier.height(8.dp))
                    SectionLabel(month.month.format(DateTimeFormatter.ofPattern("LLL")).uppercase())
                }
            }
        }
        Spacer(Modifier.height(Dimens.ItemGap))
        Text(
            text = "Renewals so far at today's prices, plus the loan payments you marked as paid.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InsightCard(insight: Insight) {
    SurfaceCard(shape = MaterialTheme.shapes.medium) {
        MediaRow(
            title = insight.title,
            subtitle = insight.text,
            leading = {
                if (insight.isWarning) {
                    IconTile(
                        icon = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        background = MaterialTheme.colorScheme.errorContainer,
                    )
                } else {
                    IconTile(
                        icon = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        background = MaterialTheme.colorScheme.secondaryContainer,
                    )
                }
            },
            subtitleMaxLines = 3,
            trailing = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewInsights() {
    val netflix = Subscription(
        1, "Netflix", "", 1999, "USD", BillingCycle.MONTHLY, LocalDate.of(2026, 8, 12), Category.ENTERTAINMENT,
    )
    SubzTrackTheme {
        InsightsScreen(
            state = insightsState(
                listOf(netflix, netflix.copy(id = 2, name = "Adobe", category = Category.SOFTWARE)),
                emptyList(), UserSettings(), null, LocalDate.of(2026, 10, 20),
            ),
            onCurrencyChange = {}, onOpenSettings = {},
        )
    }
}
