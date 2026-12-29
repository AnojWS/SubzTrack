package lk.senevilabs.subztrack.features.loans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.model.Loan
import java.time.LocalDate
import javax.inject.Inject

data class LoansUiState(
    val isLoading: Boolean = true,
    /** Open loans by due date, then paid-off ones. */
    val loans: List<Loan> = emptyList(),
    /** Still owed, per currency. */
    val owed: Map<String, Long> = emptyMap(),
    val today: LocalDate = LocalDate.now(),
)

fun loansState(loans: List<Loan>, today: LocalDate) = LoansUiState(
    isLoading = false,
    loans = loans.sortedBy { it.nextPaymentDate ?: LocalDate.MAX },
    owed = loans.filterNot { it.isPaidOff }
        .groupBy { it.currency }
        .mapValues { (_, group) -> group.sumOf { it.balanceCents } },
    today = today,
)

@HiltViewModel
class LoansViewModel @Inject constructor(repository: LoanRepository) : ViewModel() {
    val uiState: StateFlow<LoansUiState> = repository.loans
        .map { loansState(it, LocalDate.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoansUiState())
}
