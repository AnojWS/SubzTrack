package lk.senevilabs.subztrack.features.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

@Composable
fun CalendarScreen(
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(modifier = modifier) {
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
            ScreenHeader(
                title = "October 2023",
                subtitle = "3 renewals scheduled this month",
            )
        }
        item { CalendarGrid() }
        item {
            Spacer(Modifier.height(32.dp))
            ScheduleSection()
        }
        item {
            Spacer(Modifier.height(32.dp))
            UpcomingSection()
        }
    }
}

private val DaysOfWeek = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")

@Composable
private fun CalendarGrid(modifier: Modifier = Modifier) {
    SurfaceCard(
        modifier = modifier,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            DaysOfWeek.forEach { day ->
                SectionLabel(
                    text = day,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(Dimens.ItemGap))

        october2023Days.chunked(DaysOfWeek.size).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Trailing days of the next month stay blank, matching the mockup.
                        if (day.isCurrentMonth || day.dayOfMonth in 25..31) {
                            CalendarCell(day)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(day: CalendarDay, modifier: Modifier = Modifier) {
    val selectedModifier = if (day.isSelected) {
        Modifier
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            )
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
    } else {
        Modifier.clip(CircleShape)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(selectedModifier)
            .clickable { /* Day selection is not wired up yet. */ },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = when {
                    day.isSelected -> MaterialTheme.colorScheme.onPrimary
                    !day.isCurrentMonth -> MaterialTheme.colorScheme.outlineVariant
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
            // Reserved either way so the day number does not shift vertically.
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .then(
                        if (day.hasRenewal && !day.isSelected) {
                            Modifier.background(MaterialTheme.colorScheme.primary)
                        } else {
                            Modifier
                        }
                    ),
            )
        }
    }
}

@Composable
private fun ScheduleSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = "Today's Schedule",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Thursday, October 12",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "$%.2f".format(todaysSchedule.sumOf { it.price }),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        todaysSchedule.forEach { sub ->
            Spacer(Modifier.height(Dimens.ItemGap))
            ScheduleItemCard(sub)
        }
    }
}

@Composable
private fun ScheduleItemCard(sub: ScheduledSub, modifier: Modifier = Modifier) {
    SurfaceCard(modifier = modifier) {
        MediaRow(
            title = sub.name,
            subtitle = sub.plan,
            leading = { ServiceAvatar(name = sub.name, color = sub.color) },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$%.2f".format(sub.price),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = sub.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )
    }
}

@Composable
private fun UpcomingSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SectionLabel("COMING UP TOMORROW")
        Spacer(Modifier.height(Dimens.ItemGap))

        // A lower surface tier marks this as inactive — no dividers, no outlines.
        SurfaceCard(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
        ) {
            MediaRow(
                title = "Adobe Creative Cloud",
                titleStyle = MaterialTheme.typography.bodyMedium,
                titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                leading = {
                    ServiceAvatar(
                        name = "Adobe Creative Cloud",
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailing = {
                    Text(
                        text = "$54.99",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewCalendar() {
    SubzTrackTheme {
        CalendarScreen(onOpenProfile = {})
    }
}
