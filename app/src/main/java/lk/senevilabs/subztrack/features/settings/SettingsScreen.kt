package lk.senevilabs.subztrack.features.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import lk.senevilabs.subztrack.BuildConfig
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.ThemeMode
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.data.model.initialOf
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ConfirmDialog
import lk.senevilabs.subztrack.ui.components.CurrencyDialog
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SegmentedToggle
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.TextInputDialog
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import lk.senevilabs.subztrack.ui.theme.ghostBorder
import java.time.LocalDate

private enum class OpenDialog { NAME, CURRENCY, BUDGET, IMPORT, CLEAR, PRIVACY }

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onNameChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onBudgetChange: (Long) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onReplayTour: () -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dialog by rememberSaveable { mutableStateOf<OpenDialog?>(null) }
    val close = { dialog = null }
    val uriHandler = LocalUriHandler.current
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
                onBack = onBack,
            )
        }
        item { ProfileCard(state.settings.name) { dialog = OpenDialog.NAME } }

        item { SettingsSectionLabel("APPEARANCE") }
        item { SegmentedToggle(ThemeMode.entries, state.theme, { it.label }, onThemeChange) }

        item { SettingsSectionLabel("MONEY") }
        item {
            SettingsCard {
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
        item {
            SettingsCard {
                RemindersRow(state.reminders, onRemindersChange)
                SettingsDivider()
                ActionRow("App tour", "See the introduction again", onReplayTour)
                SettingsDivider()
                ActionRow("Privacy", "What the app does with your data") { dialog = OpenDialog.PRIVACY }
                SettingsDivider()
                SettingsRow(title = "Version Information") {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(Dimens.SectionGap)) }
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
        OpenDialog.PRIVACY -> AlertDialog(
            onDismissRequest = close,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = { Text("Privacy") },
            text = { Text(PrivacyText, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = close) { Text("Close") } },
            dismissButton = {
                // Throws when the phone has no browser.
                TextButton(onClick = { runCatching { uriHandler.openUri(PrivacyPolicyUrl) } }) {
                    Text("Full policy")
                }
            },
        )
    }
}

/** The whole profile: a name. There is no account behind it. */
@Composable
private fun ProfileCard(name: String, onClick: () -> Unit) {
    SurfaceCard(onClick = onClick) {
        MediaRow(
            title = name.ifBlank { "Add your name" },
            subtitle = "No account. Everything stays on this phone.",
            subtitleMaxLines = 2,
            titleStyle = MaterialTheme.typography.titleLarge,
            leading = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initialOf(name).ifEmpty { "?" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            },
            trailing = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Change name",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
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
    SectionLabel(text = text, modifier = Modifier.padding(top = Dimens.SectionGap, bottom = 12.dp))
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    SurfaceCard(contentPadding = PaddingValues(horizontal = Dimens.CardPadding, vertical = 6.dp), content = content)
}

/** Ghost border, the only sanctioned line in the system (DESIGN.md section 4). */
@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.ghostBorder, thickness = 1.dp)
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
            .padding(vertical = 14.dp),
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

/** Off, on, or on but silenced by the phone, which only the phone's settings can undo. */
@Composable
private fun RemindersRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    fun isAllowed() = NotificationManagerCompat.from(context).areNotificationsEnabled()
    var allowed by remember { mutableStateOf(isAllowed()) }
    LifecycleResumeEffect(Unit) {
        allowed = isAllowed()
        onPauseOrDispose { }
    }
    val askPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { allowed = isAllowed() }

    val onClick = {
        when {
            !enabled -> {
                onChange(true)
                if (!allowed && Build.VERSION.SDK_INT >= 33) {
                    askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            allowed -> onChange(false)
            else -> context.openNotificationSettings()
        }
    }
    SettingsRow(
        title = "Payment reminders",
        subtitle = if (enabled && !allowed) {
            "Blocked. Tap to allow notifications."
        } else {
            "The day before a renewal or loan payment"
        },
        onClick = onClick,
    ) {
        Switch(checked = enabled && allowed, onCheckedChange = { onClick() })
    }
}

private fun Context.openNotificationSettings() {
    val intent = if (Build.VERSION.SDK_INT >= 26) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    }
    startActivity(intent)
}

private val ThemeMode.label: String
    get() = when (this) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }

private const val PrivacyPolicyUrl =
    "https://github.com/AnojWS/SubzTrack/blob/dev/anoj/create-ui/store/privacy-policy.md"

private const val PrivacyText =
    "SubzTrack has no accounts, no ads and no tracking, and it cannot access the internet.\n\n" +
        "What you enter is stored only on this device. It leaves the device only if you export " +
        "a file or move your apps to a new phone.\n\n" +
        "Use Delete all data, or uninstall the app, to remove your subscriptions and loans.\n\n" +
        "Loan figures are estimates. Your lender's figures are the ones that count.\n\n" +
        "Service names belong to their owners. SubzTrack is not connected to them."

@Preview(showBackground = true)
@Composable
private fun PreviewSettings() {
    SubzTrackTheme {
        SettingsScreen(
            state = SettingsUiState(UserSettings(name = "Sam", budgetCents = 15000)),
            onNameChange = {}, onCurrencyChange = {}, onBudgetChange = {}, onThemeChange = {}, onReplayTour = {}, onRemindersChange = {},
            onExport = {}, onImport = {}, onClear = {}, onBack = {},
        )
    }
}
