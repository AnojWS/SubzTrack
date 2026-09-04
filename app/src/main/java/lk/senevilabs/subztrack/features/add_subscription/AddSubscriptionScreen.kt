package lk.senevilabs.subztrack.features.add_subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.FilledField
import lk.senevilabs.subztrack.ui.components.FilledTextField
import lk.senevilabs.subztrack.ui.components.GradientButton
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SelectableChip
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

private val Providers = listOf("Netflix", "Spotify", "Adobe CC")

@Composable
fun AddSubscriptionScreen(
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var enableReminders by rememberSaveable { mutableStateOf(true) }

    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Subscriptions",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navigationContentDescription = "Back",
                onNavigationClick = onBack,
                onProfileClick = onOpenProfile,
            )
        }
        item {
            ScreenHeader(eyebrow = "CURATE YOUR PLAN", title = "Add New Service")
        }
        item { FormCard { ServiceProviderSection() } }
        item { FormCard { AmountSection() } }
        item { FormCard { BillingCycleSection() } }
        item { FormCard { FirstBillingDateSection() } }
        item {
            RemindersToggle(
                checked = enableReminders,
                onCheckedChange = { enableReminders = it },
            )
        }
        item {
            Spacer(Modifier.height(Dimens.ItemGap))
            GradientButton(
                text = "Add Subscription",
                onClick = { /* Persisting a subscription is not built yet. */ },
            )
        }
    }
}

/** Form cards sit on the medium radius and carry their own vertical rhythm. */
@Composable
private fun FormCard(content: @Composable ColumnScope.() -> Unit) {
    SurfaceCard(
        modifier = Modifier.padding(vertical = 12.dp),
        shape = MaterialTheme.shapes.medium,
        content = content,
    )
}

@Composable
private fun ServiceProviderSection() {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedProvider by rememberSaveable { mutableStateOf("Netflix") }

    SectionLabel("SERVICE PROVIDER")
    Spacer(Modifier.height(Dimens.ItemGap))

    FilledTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = "Search Netflix, Spotify, Adobe.",
        leadingIcon = Icons.Default.Search,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(Dimens.ItemGap))

    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Providers) { provider ->
            SelectableChip(
                label = provider,
                selected = provider == selectedProvider,
                onClick = { selectedProvider = provider },
                selectedIcon = Icons.Default.Check,
            )
        }
    }
}

@Composable
private fun AmountSection() {
    var amount by rememberSaveable { mutableStateOf("0.00") }

    SectionLabel("AMOUNT")
    Spacer(Modifier.height(Dimens.ItemGap))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FilledField(onClick = { /* Currency picker is not built yet. */ }) {
            Text(
                text = "USD",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select currency",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FilledTextField(
            value = amount,
            onValueChange = { amount = it },
            textStyle = MaterialTheme.typography.titleMedium,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BillingCycleSection() {
    var isMonthly by rememberSaveable { mutableStateOf(true) }

    SectionLabel("BILLING CYCLE")
    Spacer(Modifier.height(Dimens.ItemGap))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(4.dp),
    ) {
        Segment(
            label = "Monthly",
            selected = isMonthly,
            onClick = { isMonthly = true },
            modifier = Modifier.weight(1f),
        )
        Segment(
            label = "Annually",
            selected = !isMonthly,
            onClick = { isMonthly = false },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Segment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                } else {
                    Color.Transparent
                }
            )
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun FirstBillingDateSection() {
    SectionLabel("FIRST BILLING DATE")
    Spacer(Modifier.height(Dimens.ItemGap))

    FilledField(
        modifier = Modifier.fillMaxWidth(),
        onClick = { /* Date picker is not built yet. */ },
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(Dimens.ItemGap))
            Text(
                text = "11/24/2023",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = "Pick date",
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RemindersToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.ItemGap),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Enable Reminders",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewAddSubscription() {
    SubzTrackTheme {
        AddSubscriptionScreen(onBack = {}, onOpenProfile = {})
    }
}
