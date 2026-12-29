package lk.senevilabs.subztrack.features.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.SettingsRepository
import lk.senevilabs.subztrack.data.SubscriptionRepository
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    subscriptions: SubscriptionRepository,
    loans: LoanRepository,
    settings: SettingsRepository,
) : ViewModel() {
    private val currency = MutableStateFlow<String?>(null)

    val uiState: StateFlow<InsightsUiState> =
        combine(
            subscriptions.subscriptions, loans.loans, settings.settings, currency,
        ) { subs, loanList, profile, chosen ->
            insightsState(subs, loanList, profile, chosen, LocalDate.now())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState())

    fun setCurrency(code: String) {
        currency.value = code
    }
}
