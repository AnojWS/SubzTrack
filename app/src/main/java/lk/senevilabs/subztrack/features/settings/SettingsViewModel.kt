package lk.senevilabs.subztrack.features.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import lk.senevilabs.subztrack.data.BackupRepository
import lk.senevilabs.subztrack.data.SettingsRepository
import lk.senevilabs.subztrack.data.model.Backup
import lk.senevilabs.subztrack.data.model.ThemeMode
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.reminders.Reminders
import java.io.IOException
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val reminders: Boolean = false,
    /** The outcome of the last export, import or clear. */
    val message: String? = null,
)

private const val MaxBackupBytes = 10_000_000

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: SettingsRepository,
    private val backups: BackupRepository,
    private val reminders: Reminders,
) : ViewModel() {
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> =
        combine(repository.settings, repository.theme, repository.reminders, message, ::SettingsUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setName(name: String) = launch { repository.setName(name) }
    fun setCurrency(currency: String) = launch { repository.setCurrency(currency) }
    fun setBudget(cents: Long) = launch { repository.setBudget(cents) }
    fun setTheme(theme: ThemeMode) = launch { repository.setTheme(theme) }
    fun replayTour() = launch { repository.replayTour() }
    fun setReminders(enabled: Boolean) = launch { reminders.setEnabled(enabled) }

    fun export(uri: Uri) = report("Could not save the file.") {
        val json = backups.create().toJson()
        withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException()
            stream.use { it.write(json.toByteArray()) }
        }
        "Your data was exported."
    }

    fun import(uri: Uri) = report("Could not read the file.") {
        val json = withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException()
            stream.use { input ->
                val bytes = input.readBytesUpTo(MaxBackupBytes) ?: throw IOException("Too large")
                bytes.decodeToString()
            }
        }
        val backup = Backup.parse(json)
        if (backup == null) {
            "That is not a SubzTrack backup. Nothing was changed."
        } else {
            backups.restore(backup)
            "Import complete. Subscriptions: ${backup.subscriptions.size}, loans: ${backup.loans.size}."
        }
    }

    fun clear() = report("Could not delete your data.") {
        backups.clear()
        "Your subscriptions and loans were deleted."
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    /** Shows what [block] returns, or [failure] if it throws. */
    private fun report(failure: String, block: suspend () -> String) = launch {
        message.value = try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // A document provider can throw almost anything.
            failure
        }
    }
}

/** Null when there is more than [limit] bytes to read. */
private fun java.io.InputStream.readBytesUpTo(limit: Int): ByteArray? {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = read(buffer)
        if (count < 0) return out.toByteArray()
        out.write(buffer, 0, count)
        if (out.size() > limit) return null
    }
}
