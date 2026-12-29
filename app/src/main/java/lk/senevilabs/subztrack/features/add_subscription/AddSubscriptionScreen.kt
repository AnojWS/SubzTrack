package lk.senevilabs.subztrack.features.add_subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.ui.components.AmountField
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.DateField
import lk.senevilabs.subztrack.ui.components.DeleteButton
import lk.senevilabs.subztrack.ui.components.FilledTextField
import lk.senevilabs.subztrack.ui.components.FormCard
import lk.senevilabs.subztrack.ui.components.GradientButton
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

@Composable
fun AddSubscriptionScreen(
    state: SubscriptionFormUiState,
    onChange: (SubscriptionFormUiState.() -> SubscriptionFormUiState) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            ScreenHeader(
                eyebrow = "CURATE YOUR PLAN",
                title = if (state.isEditing) "Edit Service" else "Add New Service",
            )
        }
        item {
            FormCard("SERVICE PROVIDER", error = state.nameError.takeIf { state.showErrors }) {
                FilledTextField(
                    value = state.name,
                    onValueChange = { onChange { copy(name = it) } },
                    placeholder = "Service name",
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                ChipRow(
                    options = Provider.entries,
                    selected = Provider.entries.find { it.label == state.name },
                    label = { it.label },
                    onSelect = {
                        onChange {
                            copy(name = it.label, category = it.category, colorArgb = it.color.toInt())
                        }
                    },
                )
                Spacer(Modifier.height(12.dp))
                FilledTextField(
                    value = state.plan,
                    onValueChange = { onChange { copy(plan = it) } },
                    placeholder = "Plan (optional)",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            FormCard("AMOUNT", error = state.amountError.takeIf { state.showErrors }) {
                AmountField(
                    amount = state.amount,
                    onAmountChange = { onChange { copy(amount = it) } },
                    currency = state.currency,
                    onCurrencyChange = { onChange { copy(currency = it) } },
                )
            }
        }
        item {
            FormCard("BILLING CYCLE") {
                BillingCycleToggle(state.cycle) { onChange { copy(cycle = it) } }
            }
        }
        item {
            FormCard("FIRST BILLING DATE") {
                DateField(state.firstBillingDate, { onChange { copy(firstBillingDate = it) } })
            }
        }
        item {
            FormCard("CATEGORY") {
                ChipRow(
                    options = Category.entries,
                    selected = state.category,
                    label = { it.label },
                    onSelect = { onChange { copy(category = it) } },
                )
            }
        }
        if (state.isEditing) {
            item {
                ActiveToggle(state.isActive) { onChange { copy(isActive = it) } }
            }
        }
        item {
            Spacer(Modifier.height(Dimens.ItemGap))
            GradientButton(
                text = if (state.isEditing) "Save Changes" else "Add Subscription",
                onClick = onSave,
            )
        }
        if (state.isEditing) {
            item {
                Spacer(Modifier.height(8.dp))
                DeleteButton(
                    text = "Delete subscription",
                    warning = "This removes it from SubzTrack. It does not cancel the service itself.",
                    onDelete = onDelete,
                )
            }
        }
    }
}

@Composable
private fun BillingCycleToggle(selected: BillingCycle, onSelect: (BillingCycle) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(4.dp),
    ) {
        Segment(
            label = "Monthly",
            selected = selected == BillingCycle.MONTHLY,
            onClick = { onSelect(BillingCycle.MONTHLY) },
            modifier = Modifier.weight(1f),
        )
        Segment(
            label = "Annually",
            selected = selected == BillingCycle.ANNUALLY,
            onClick = { onSelect(BillingCycle.ANNUALLY) },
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
private fun ActiveToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.ItemGap),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Active (turn off to pause)",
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
        AddSubscriptionScreen(
            state = SubscriptionFormUiState(name = "Netflix", amount = "19.99"),
            onChange = {}, onSave = {}, onDelete = {}, onBack = {}, onOpenProfile = {},
        )
    }
}
