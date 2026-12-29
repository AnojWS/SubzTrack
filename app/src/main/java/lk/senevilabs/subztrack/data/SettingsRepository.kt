package lk.senevilabs.subztrack.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.senevilabs.subztrack.data.model.Currencies
import lk.senevilabs.subztrack.data.model.ThemeMode
import lk.senevilabs.subztrack.data.model.UserSettings
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(private val store: DataStore<Preferences>) {
    val settings: Flow<UserSettings> = store.data.map { prefs ->
        UserSettings(
            name = prefs[Name].orEmpty(),
            currency = prefs[Currency] ?: Currencies.forDevice(),
            budgetCents = prefs[Budget] ?: 0,
        )
    }

    val theme: Flow<ThemeMode> = store.data.map { prefs ->
        ThemeMode.entries.find { it.name == prefs[Theme] } ?: ThemeMode.SYSTEM
    }

    /** False until the first-start tour is finished, and again when the user replays it. */
    val tourDone: Flow<Boolean> = store.data.map { it[TourDone] ?: false }

    // Not part of UserSettings, and so not of backups: they belong to this phone.
    val reminders: Flow<Boolean> = store.data.map { it[RemindersOn] ?: false }

    /** The last due date the user has been reminded about. */
    val remindedThrough: Flow<LocalDate?> =
        store.data.map { prefs -> prefs[RemindedThrough]?.let(LocalDate::ofEpochDay) }

    suspend fun save(settings: UserSettings) {
        store.edit {
            it[Name] = settings.name
            it[Currency] = settings.currency
            it[Budget] = settings.budgetCents
        }
    }

    suspend fun setName(name: String) {
        store.edit { it[Name] = name.trim() }
    }

    /** Clears the budget too: 150 dollars must not turn into 150 rupees. */
    suspend fun setCurrency(currency: String) {
        store.edit {
            if ((it[Currency] ?: Currencies.forDevice()) != currency) it.remove(Budget)
            it[Currency] = currency
        }
    }

    suspend fun setBudget(cents: Long) {
        store.edit { it[Budget] = cents }
    }

    suspend fun finishTour(name: String) {
        store.edit {
            it[Name] = name.trim()
            it[TourDone] = true
        }
    }

    suspend fun replayTour() {
        store.edit { it[TourDone] = false }
    }

    suspend fun setTheme(theme: ThemeMode) {
        store.edit { it[Theme] = theme.name }
    }

    suspend fun setReminders(enabled: Boolean) {
        store.edit { it[RemindersOn] = enabled }
    }

    suspend fun setRemindedThrough(date: LocalDate) {
        store.edit { it[RemindedThrough] = date.toEpochDay() }
    }

    private companion object {
        val Name = stringPreferencesKey("name")
        val Currency = stringPreferencesKey("currency")
        val Budget = longPreferencesKey("budget_cents")
        val Theme = stringPreferencesKey("theme")
        val TourDone = booleanPreferencesKey("tour_done")
        val RemindersOn = booleanPreferencesKey("reminders")
        val RemindedThrough = longPreferencesKey("reminded_through")
    }
}
