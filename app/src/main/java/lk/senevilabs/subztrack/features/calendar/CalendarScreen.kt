package lk.senevilabs.subztrack.features.calendar

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.SubscriptionAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.color
import lk.senevilabs.subztrack.ui.components.fullLabel
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.components.relativeLabel
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onSelectDay: (LocalDate) -> Unit,
    onChangeMonth: (Long) -> Unit,
    onOpenCharge: (Charge) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Calendar",
                onSettingsClick = onOpenSettings,
            )
        }
        item {
            val count = state.monthCharges.size
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.month.format(DateTimeFormatter.ofPattern("LLLL yyyy")),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (count == 1) "1 payment this month" else "$count payments this month",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MonthButton(isNext = false) { onChangeMonth(-1) }
                MonthButton(isNext = true) { onChangeMonth(1) }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
            MonthGrid(state, onSelectDay)
        }
        item {
            Spacer(Modifier.height(Dimens.SectionGap))
            DayHeader(state)
        }
        if (state.selectedCharges.isEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Nothing due on this day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(state.selectedCharges) { charge ->
            Spacer(Modifier.height(8.dp))
            ChargeCard(charge, onClick = { onOpenCharge(charge) })
        }
        if (state.upcoming.isNotEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                SectionLabel("NEXT 7 DAYS")
            }
            items(state.upcoming) { charge ->
                Spacer(Modifier.height(8.dp))
                ChargeCard(charge, onClick = { onOpenCharge(charge) }, today = state.today)
            }
        }
    }
}

@Composable
private fun MonthButton(isNext: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isNext) {
                Icons.AutoMirrored.Filled.KeyboardArrowRight
            } else {
                Icons.AutoMirrored.Filled.KeyboardArrowLeft
            },
            contentDescription = if (isNext) "Next month" else "Previous month",
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private val DaysOfWeek = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")

@Composable
private fun MonthGrid(state: CalendarUiState, onSelectDay: (LocalDate) -> Unit) {
    val month = state.month
    val blanks = List<LocalDate?>(month.atDay(1).dayOfWeek.value - 1) { null }
    val cells = blanks + (1..month.lengthOfMonth()).map { month.atDay(it) }
    val marked = state.markedDays

    SurfaceCard(contentPadding = PaddingValues(Dimens.ItemGap)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            DaysOfWeek.forEach { day ->
                SectionLabel(text = day, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        cells.chunked(DaysOfWeek.size).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                DaysOfWeek.indices.forEach { index ->
                    val day = week.getOrNull(index)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp),
                    ) {
                        if (day != null) {
                            DayCell(
                                day = day,
                                isSelected = day == state.selected,
                                isToday = day == state.today,
                                hasCharge = day.dayOfMonth in marked,
                                onClick = { onSelectDay(day) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    hasCharge: Boolean,
    onClick: () -> Unit,
) {
    val description = day.fullLabel() + if (hasCharge) ", payment due" else ""
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .selectable(selected = isSelected, onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = day.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                isSelected -> MaterialTheme.colorScheme.onPrimary
                isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
        // Reserved either way so the day number does not shift vertically.
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(
                    when {
                        !hasCharge -> Color.Transparent
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.primary
                    }
                ),
        )
    }
}

@Composable
private fun DayHeader(state: CalendarUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = if (state.selected == state.today) "Today" else state.selected.fullLabel(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Column(horizontalAlignment = Alignment.End) {
            state.selectedCharges.groupBy { it.currency }.forEach { (currency, charges) ->
                Text(
                    text = Money.format(charges.sumOf { it.amountCents }, currency),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ChargeCard(charge: Charge, onClick: () -> Unit, today: LocalDate? = null) {
    val subscription = (charge.source as? Charge.Source.Sub)?.subscription
    SurfaceCard(onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        MediaRow(
            title = charge.name,
            subtitle = when {
                subscription == null -> "Loan payment"
                else -> subscription.plan.ifBlank { subscription.category.label }
            },
            leading = {
                if (subscription == null) ServiceAvatar(charge.name) else SubscriptionAvatar(subscription)
            },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Money.format(charge.amountCents, charge.currency),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (today != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = charge.date.relativeLabel(today),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewCalendar() {
    val today = LocalDate.of(2026, 10, 12)
    val netflix = Subscription(
        1, "Netflix", "Premium 4K Plan", 1999, "USD", BillingCycle.MONTHLY, today, Category.ENTERTAINMENT,
    )
    SubzTrackTheme {
        CalendarScreen(
            state = calendarState(listOf(netflix), emptyList(), today, today),
            onSelectDay = {}, onChangeMonth = {}, onOpenCharge = {}, onOpenSettings = {},
        )
    }
}
