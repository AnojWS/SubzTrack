package lk.senevilabs.subztrack.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.GhostButton
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.GhostBorder
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                title = "Settings",
                subtitle = "Manage your account and preferences.",
            )
        }

        item { SettingsSectionLabel("ACCOUNT") }
        item { SettingsCard { AccountSection() } }

        item { SettingsSectionLabel("PREFERENCES") }
        item { SettingsCard { PreferencesSection() } }

        item { SettingsSectionLabel("APP") }
        item { SettingsCard { AppSection() } }

        item {
            Spacer(Modifier.height(32.dp))
            GhostButton(text = "Log Out", onClick = { /* Sign-out is not built yet. */ })
            Spacer(Modifier.height(32.dp))
        }
        item {
            SectionLabel(
                text = "PROUDLY CURATED FOR DIGITAL EFFICIENCY",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
            )
        }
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

@Composable
private fun AccountSection() {
    MediaRow(
        title = "Alex Sterling",
        subtitle = "alex.sterling@example.com",
        titleStyle = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 20.dp),
        leading = {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.onSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.size(40.dp),
                )
            }
        },
        trailing = {},
    )

    SettingsDivider()

    SettingsRow(
        title = "Change Password",
        onClick = { /* Password change is not built yet. */ },
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PreferencesSection() {
    var notificationReminders by rememberSaveable { mutableStateOf(true) }

    SettingsRow(
        title = "Notification Reminders",
        subtitle = "Alerts before subscription renewals",
        modifier = Modifier.padding(bottom = 20.dp),
    ) {
        Switch(
            checked = notificationReminders,
            onCheckedChange = { notificationReminders = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }

    SettingsDivider()

    SettingsRow(
        title = "Default Currency",
        subtitle = "USD ($)",
        onClick = { /* Currency picker is not built yet. */ },
    ) {
        Text(
            text = "↕",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val Themes = listOf("System Default", "Light", "Dark")

@Composable
private fun AppSection() {
    var selectedTheme by rememberSaveable { mutableStateOf("System Default") }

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
                    onClick = { selectedTheme = theme },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    SettingsDivider()

    SettingsRow(title = "Version Information") {
        Text(
            text = "v1.0.4",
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
        SettingsScreen(onBack = {})
    }
}
