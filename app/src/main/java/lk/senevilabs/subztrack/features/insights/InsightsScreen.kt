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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.IconTile
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

@Composable
fun InsightsScreen(
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Insights",
                navigationIcon = Icons.Default.Menu,
                navigationContentDescription = "Menu",
                onNavigationClick = { /* No drawer yet. */ },
                onProfileClick = onOpenProfile,
            )
        }
        item {
            ScreenHeader(
                title = "Spending Insights",
                subtitle = "Analyze your subscriptions and optimize your budget.",
            )
        }
        item { MonthlySpendHistoryCard() }
        item {
            Spacer(Modifier.height(Dimens.SectionGap))
            OptimizationCard()
            Spacer(Modifier.height(Dimens.SectionGap))
        }
        item { SummaryBanner() }
        item {
            Spacer(Modifier.height(Dimens.SectionGap))
            SpendBreakdownCard()
            Spacer(Modifier.height(Dimens.SectionGap))
        }
        item { RecentInsightsSection() }
    }
}

@Composable
private fun MonthlySpendHistoryCard(modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "Monthly Spend\nHistory",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Last 6\nMonths",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(60.dp)) // Reserved for the chart, still a static mock.

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "$428.50",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }

        Spacer(Modifier.height(Dimens.ItemGap))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("OCT", "NOV", "DEC", "JAN", "FEB").forEach { month ->
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "MAR",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun OptimizationCard(modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        IconTile(
            icon = Icons.Default.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            background = MaterialTheme.colorScheme.secondaryContainer,
        )

        Spacer(Modifier.height(Dimens.ItemGap))

        Text(
            text = "Top Optimization Opportunity",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = buildAnnotatedString {
                append("Consider switching ")
                withStyle(
                    SpanStyle(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                ) {
                    append("Adobe Creative Cloud")
                }
                append("\nto an Annual Plan to save ")
                withStyle(
                    SpanStyle(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                ) {
                    append("$120.00/year")
                }
                append(".")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimens.ItemGap))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Learn More",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SummaryBanner(modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SummaryStat(label = "TOTAL MONTHLY", value = "$428.50", modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            )
            SummaryStat(
                label = "SUBSCRIPTIONS",
                value = "14",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Dimens.SectionGap),
            )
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
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SpendBreakdownCard(modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceContainerLow

    SurfaceCard(
        modifier = modifier,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(240.dp)
                .padding(Dimens.ItemGap),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 24.dp.toPx()
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke,
                )

                var startAngle = -90f
                spendBreakdown.forEach { slice ->
                    val sweep = 360f * slice.share
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke,
                    )
                    startAngle += sweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel("MARCH")
                Text(
                    text = "$428",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(Modifier.height(Dimens.SectionGap))

        Text(
            text = "Spend Breakdown by Category",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(Dimens.ItemGap))

        spendBreakdown.forEachIndexed { index, slice ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            BreakdownItem(slice)
        }
    }
}

@Composable
private fun BreakdownItem(slice: CategorySlice, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = Dimens.ItemGap, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(slice.color),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = slice.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "${(slice.share * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RecentInsightsSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Recent Insights",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            SectionLabel("VIEW ALL", color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(Dimens.ItemGap))

        InsightListItem(
            title = "Netflix Price Increase",
            description = "Your monthly plan increased by $2.00 starting Mar 15.",
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            iconBackground = MaterialTheme.colorScheme.errorContainer,
        )

        Spacer(Modifier.height(Dimens.ItemGap))

        InsightListItem(
            title = "Subscription Cancelled",
            description = "Hulu Basic was successfully removed.\nSavings: $7.99/mo.",
            icon = Icons.Default.CheckCircle,
            iconColor = MaterialTheme.colorScheme.primary,
            iconBackground = MaterialTheme.colorScheme.secondaryContainer,
        )
    }
}

@Composable
private fun InsightListItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier,
) {
    SurfaceCard(
        modifier = modifier,
        onClick = { /* Insight detail is not built yet. */ },
        shape = MaterialTheme.shapes.medium,
    ) {
        MediaRow(
            title = title,
            subtitle = description,
            leading = {
                IconTile(
                    icon = icon,
                    contentDescription = null,
                    tint = iconColor,
                    background = iconBackground,
                )
            },
            trailing = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewInsights() {
    SubzTrackTheme {
        InsightsScreen(onOpenProfile = {})
    }
}
