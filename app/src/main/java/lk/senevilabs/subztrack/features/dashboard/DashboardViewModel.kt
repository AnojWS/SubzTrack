package lk.senevilabs.subztrack.features.dashboard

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
import lk.senevilabs.subztrack.data.model.Category
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    subscriptions: SubscriptionRepository,
    loans: LoanRepository,
    settings: SettingsRepository,
) : ViewModel() {
    private val filter = MutableStateFlow<Category?>(null)

    val uiState: StateFlow<DashboardUiState> =
        combine(
            subscriptions.subscriptions, loans.loans, settings.settings, filter,
        ) { subs, loanList, profile, category ->
            dashboardState(subs, loanList, profile, category, LocalDate.now())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setFilter(category: Category?) {
        filter.value = category
    }
}
