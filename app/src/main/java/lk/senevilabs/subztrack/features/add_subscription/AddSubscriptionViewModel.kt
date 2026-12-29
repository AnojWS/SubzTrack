package lk.senevilabs.subztrack.features.add_subscription

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lk.senevilabs.subztrack.data.SubscriptionRepository
import lk.senevilabs.subztrack.data.model.Currencies
import javax.inject.Inject

/** Adds a subscription, or edits one when the route carries an "id". */
@HiltViewModel
class AddSubscriptionViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: SubscriptionRepository,
) : ViewModel() {
    private val id: Long = savedState["id"] ?: 0L
    private var isSaving = false

    private val _uiState =
        MutableStateFlow(SubscriptionFormUiState(id = id, currency = Currencies.forDevice()))
    val uiState: StateFlow<SubscriptionFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = repository.subscriptions.first()
            if (id != 0L) {
                existing.find { it.id == id }?.let { _uiState.value = it.toForm() }
            } else {
                // Most people pay in one currency, so start from the one used last.
                existing.maxByOrNull { it.id }?.let { last ->
                    _uiState.update { it.copy(currency = last.currency) }
                }
            }
        }
    }

    fun update(change: SubscriptionFormUiState.() -> SubscriptionFormUiState) = _uiState.update(change)

    fun save() {
        val subscription = _uiState.value.toSubscription()
        if (subscription == null) {
            _uiState.update { it.copy(showErrors = true) }
        } else {
            finish { repository.save(subscription) }
        }
    }

    fun delete() = finish { repository.delete(id) }

    /** Guarded so that a double tap cannot insert twice. */
    private fun finish(write: suspend () -> Unit) {
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            write()
            _uiState.update { it.copy(isDone = true) }
        }
    }
}
