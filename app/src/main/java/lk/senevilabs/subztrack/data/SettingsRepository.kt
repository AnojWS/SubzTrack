package lk.senevilabs.subztrack.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.senevilabs.subztrack.data.model.Currencies
import lk.senevilabs.subztrack.data.model.UserSettings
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

    /** Stored, but it changes nothing until a dark palette exists. */
    val theme: Flow<String> = store.data.map { it[Theme] ?: "System Default" }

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

    suspend fun setTheme(theme: String) {
        store.edit { it[Theme] = theme }
    }

    private companion object {
        val Name = stringPreferencesKey("name")
        val Currency = stringPreferencesKey("currency")
        val Budget = longPreferencesKey("budget_cents")
        val Theme = stringPreferencesKey("theme")
    }
}
