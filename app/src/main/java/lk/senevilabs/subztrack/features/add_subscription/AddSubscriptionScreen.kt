package lk.senevilabs.subztrack.features.add_subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.ServiceCatalog
import lk.senevilabs.subztrack.data.model.initialOf
import lk.senevilabs.subztrack.data.model.takeBadge
import lk.senevilabs.subztrack.ui.components.AmountField
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.DateField
import lk.senevilabs.subztrack.ui.components.DeleteButton
import lk.senevilabs.subztrack.ui.components.FilledTextField
import lk.senevilabs.subztrack.ui.components.FormCard
import lk.senevilabs.subztrack.ui.components.GradientButton
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SegmentedToggle
import lk.senevilabs.subztrack.ui.components.SelectableChip
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import lk.senevilabs.subztrack.ui.theme.TileColors

@Composable
fun AddSubscriptionScreen(
    state: SubscriptionFormUiState,
    onChange: (SubscriptionFormUiState.() -> SubscriptionFormUiState) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = if (state.isEditing) "Edit subscription" else "Add subscription",
                onBack = onBack,
            )
        }
        item {
            FormCard("SERVICE", error = state.nameError.takeIf { state.showErrors }) {
                ServiceFields(state, onChange)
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
                SegmentedToggle(
                    options = BillingCycle.entries,
                    selected = state.cycle,
                    label = { if (it == BillingCycle.MONTHLY) "Monthly" else "Yearly" },
                    onSelect = { onChange { copy(cycle = it) } },
                )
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
private fun ServiceFields(
    state: SubscriptionFormUiState,
    onChange: (SubscriptionFormUiState.() -> SubscriptionFormUiState) -> Unit,
) {
    var customising by rememberSaveable { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        ServiceAvatar(
            name = state.name,
            badge = state.badge?.ifBlank { null },
            colorArgb = state.colorArgb,
            category = state.category,
            size = 56.dp,
            modifier = Modifier.clickable(onClickLabel = "Customise icon") { customising = !customising },
        )
        Spacer(Modifier.width(12.dp))
        FilledTextField(
            value = state.name,
            onValueChange = { onChange { withName(it) } },
            placeholder = "Service name",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.weight(1f),
        )
    }
    state.suggestions.forEach { service ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable { onChange { withService(service) } }
                .padding(8.dp),
        ) {
            MediaRow(
                title = service.name,
                subtitle = service.category.label,
                leading = { ServiceAvatar(service.name, size = 40.dp) },
                trailing = {},
            )
        }
    }
    if (state.name.isBlank()) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ServiceCatalog.popular) { service ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(64.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onChange { withService(service) } }
                        .padding(vertical = 4.dp),
                ) {
                    ServiceAvatar(service.name, size = 48.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    FilledTextField(
        value = state.plan,
        onValueChange = { onChange { copy(plan = it) } },
        placeholder = "Plan (optional)",
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    TextButton(onClick = { customising = !customising }) {
        Text(
            text = if (customising) "Done with icon" else "Customise icon",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    if (customising) IconFields(state, onChange)
}

@Composable
private fun IconFields(
    state: SubscriptionFormUiState,
    onChange: (SubscriptionFormUiState.() -> SubscriptionFormUiState) -> Unit,
) {
    if (state.hasLogo) {
        SegmentedToggle(
            options = listOf(true, false),
            selected = state.badge == null,
            label = { showLogo -> if (showLogo) "Logo" else "Letters" },
            onSelect = { showLogo ->
                onChange { copy(badge = if (showLogo) null else badge ?: initialOf(name)) }
            },
        )
        Spacer(Modifier.height(12.dp))
    }
    if (!state.hasLogo || state.badge != null) {
        FilledTextField(
            value = state.badge.orEmpty(),
            onValueChange = { onChange { copy(badge = it.takeBadge()) } },
            placeholder = "1 or 2 letters, or an emoji",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        item {
            SelectableChip(
                label = "Auto",
                selected = state.colorArgb == null,
                onClick = { onChange { copy(colorArgb = null) } },
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        items(TileColors) { (name, color) ->
            Swatch(name, color, state.colorArgb == color.toArgb()) {
                onChange { copy(colorArgb = color.toArgb()) }
            }
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = name }
            .padding(6.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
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
                uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant,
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
            onChange = {}, onSave = {}, onDelete = {}, onBack = {},
        )
    }
}
