package lk.senevilabs.subztrack.features.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.BuildConfig
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ConfirmDialog
import lk.senevilabs.subztrack.ui.components.CurrencyDialog
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.TextInputDialog
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.GhostBorder
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import java.time.LocalDate

private enum class OpenDialog { NAME, CURRENCY, BUDGET, IMPORT, CLEAR }

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onNameChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onBudgetChange: (Long) -> Unit,
    onThemeChange: (String) -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dialog by rememberSaveable { mutableStateOf<OpenDialog?>(null) }
    val close = { dialog = null }
    val exportFile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { it?.let(onExport) }
    // Some file managers do not recognise JSON, so accept anything and check the contents.
    val importFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { it?.let(onImport) }

    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Settings",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navigationContentDescription = "Back",
                onNavigationClick = onBack,
                onProfileClick = { /* Already on the profile screen. */ },
            )
        }
        item {
            ScreenHeader(
                title = state.settings.name.ifBlank { "Settings" },
                subtitle = "Everything stays on this device. No account needed.",
            )
        }

        item { SettingsSectionLabel("PROFILE") }
        item {
            SettingsCard {
                ActionRow("Name", state.settings.name.ifBlank { "Not set" }) { dialog = OpenDialog.NAME }
                SettingsDivider()
                ActionRow("Main currency", state.settings.currency) { dialog = OpenDialog.CURRENCY }
                SettingsDivider()
                ActionRow(
                    title = "Monthly budget",
                    subtitle = if (state.settings.budgetCents > 0) {
                        Money.format(state.settings.budgetCents, state.settings.currency)
                    } else {
                        "Not set"
                    },
                ) { dialog = OpenDialog.BUDGET }
            }
        }

        item { SettingsSectionLabel("DATA") }
        item {
            SettingsCard {
                ActionRow("Export", "Save a copy of everything to a file") {
                    exportFile.launch("subztrack-${LocalDate.now()}.json")
                }
                SettingsDivider()
                ActionRow("Import", "Restore from an exported file") { dialog = OpenDialog.IMPORT }
                SettingsDivider()
                ActionRow("Delete all data", "Subscriptions, loans and payments") {
                    dialog = OpenDialog.CLEAR
                }
                if (state.message != null) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item { SettingsSectionLabel("APP") }
        item { SettingsCard { AppSection(state.theme, onThemeChange) } }

        item {
            SectionLabel(
                text = "PROUDLY CURATED FOR DIGITAL EFFICIENCY",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
            )
        }
    }

    when (dialog) {
        null -> Unit
        OpenDialog.NAME -> TextInputDialog(
            title = "Your name",
            placeholder = "Name",
            confirmLabel = "Save",
            initial = state.settings.name,
            onConfirm = {
                close()
                onNameChange(it)
            },
            onDismiss = close,
        )
        OpenDialog.CURRENCY -> CurrencyDialog(
            selected = state.settings.currency,
            onSelect = {
                close()
                onCurrencyChange(it)
            },
            onDismiss = close,
        )
        OpenDialog.BUDGET -> TextInputDialog(
            title = "Monthly budget (${state.settings.currency})",
            placeholder = "Leave blank for none",
            confirmLabel = "Save",
            initial = state.settings.budgetCents.takeIf { it > 0 }?.let(Money::toInput).orEmpty(),
            keyboardType = KeyboardType.Decimal,
            isValid = { it.isBlank() || Money.parseCents(it) != null },
            onConfirm = {
                close()
                onBudgetChange(Money.parseCents(it) ?: 0)
            },
            onDismiss = close,
        )
        OpenDialog.IMPORT -> ConfirmDialog(
            title = "Import a backup?",
            message = "This replaces everything in the app with what is in the file.",
            confirmLabel = "Choose file",
            onConfirm = { importFile.launch(arrayOf("*/*")) },
            onDismiss = close,
        )
        OpenDialog.CLEAR -> ConfirmDialog(
            title = "Delete all data?",
            message = "This cannot be undone. Export a copy first if you might need it.",
            confirmLabel = "Delete",
            onConfirm = onClear,
            onDismiss = close,
        )
    }
}

@Composable
private fun ActionRow(title: String, subtitle: String, onClick: () -> Unit) {
    SettingsRow(title = title, subtitle = subtitle, onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    SectionLabel(text = text, modifier = Modifier.padding(vertical = Dimens.ItemGap))
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    SurfaceCard(shape = MaterialTheme.shapes.medium, content = content)
}

/** Ghost border, the only sanctioned line in the system (DESIGN.md section 4). */
@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = GhostBorder, thickness = 1.dp)
}

@Composable
private fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
    }
}

private val Themes = listOf("System Default", "Light", "Dark")

@Composable
private fun AppSection(selectedTheme: String, onThemeChange: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
    ) {
        Text(
            text = "Theme",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(Dimens.ItemGap))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Themes.forEach { theme ->
                ThemeOption(
                    label = theme,
                    selected = theme == selectedTheme,
                    onClick = { onThemeChange(theme) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    SettingsDivider()

    SettingsRow(title = "Version Information") {
        Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else GhostBorder,
                ),
                shape = MaterialTheme.shapes.small,
            )
            .selectable(selected = selected, onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            minLines = 2, // keeps the three options the same height
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettings() {
    SubzTrackTheme {
        SettingsScreen(
            state = SettingsUiState(UserSettings(name = "Sam", budgetCents = 15000)),
            onNameChange = {}, onCurrencyChange = {}, onBudgetChange = {}, onThemeChange = {},
            onExport = {}, onImport = {}, onClear = {}, onBack = {},
        )
    }
}
