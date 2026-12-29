package lk.senevilabs.subztrack.features.loans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanMath
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.PayoffPlan
import java.time.LocalDate
import javax.inject.Inject

data class LoanDetailUiState(
    /** Null while loading, and after the loan is deleted. */
    val loan: Loan? = null,
    val plan: PayoffPlan? = null,
    /** What the user typed into "what if I pay extra?". */
    val extraInput: String = "",
    /** The plan with that extra added every month; null when there is nothing to compare. */
    val fasterPlan: PayoffPlan? = null,
    val today: LocalDate = LocalDate.now(),
)

fun loanDetailState(loan: Loan?, extraInput: String, today: LocalDate): LoanDetailUiState {
    if (loan == null || loan.isPaidOff) return LoanDetailUiState(loan = loan, today = today)
    fun payoff(monthly: Long) = LoanMath.payoff(loan.balanceCents, loan.annualRateBps, monthly)
    val extra = Money.parseCents(extraInput) ?: 0
    return LoanDetailUiState(
        loan = loan,
        plan = payoff(loan.paymentCents),
        extraInput = extraInput,
        fasterPlan = if (extra > 0) payoff(loan.paymentCents + extra) else null,
        today = today,
    )
}

@HiltViewModel
class LoanDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: LoanRepository,
) : ViewModel() {
    private val id: Long = savedState["id"] ?: 0L
    private val extraInput = MutableStateFlow("")

    val uiState: StateFlow<LoanDetailUiState> =
        combine(repository.loans, extraInput) { loans, extra ->
            loanDetailState(loans.find { it.id == id }, extra, LocalDate.now())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoanDetailUiState())

    fun setExtraInput(text: String) {
        extraInput.value = text
    }

    fun markPaid() {
        val loan = uiState.value.loan ?: return
        if (!loan.isPaidOff) addPayment(loan.nextPaymentCents, isExtra = false)
    }

    fun addExtraPayment(cents: Long) = addPayment(cents, isExtra = true)

    fun deletePayment(paymentId: Long) {
        viewModelScope.launch { repository.deletePayment(paymentId) }
    }

    private fun addPayment(cents: Long, isExtra: Boolean) {
        viewModelScope.launch {
            repository.addPayment(
                LoanPayment(loanId = id, paidOn = LocalDate.now(), amountCents = cents, isExtra = isExtra)
            )
        }
    }
}
