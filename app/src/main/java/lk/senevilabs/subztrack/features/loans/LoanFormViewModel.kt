package lk.senevilabs.subztrack.features.loans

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
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.model.Currencies
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanMath
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Money
import java.time.LocalDate
import javax.inject.Inject

private const val MaxTermMonths = 600
private const val MaxRateBps = 100_000L

data class LoanFormUiState(
    val id: Long = 0,
    val name: String = "",
    val lender: String = "",
    val type: LoanType = LoanType.PERSONAL,
    val amount: String = "",
    val currency: String = "USD",
    val rate: String = "",
    val term: String = "",
    /** Left blank to use the calculated installment. */
    val payment: String = "",
    val firstPaymentDate: LocalDate = LocalDate.now().plusMonths(1),
    /** Errors stay hidden until the first attempt to save. */
    val showErrors: Boolean = false,
    val isDone: Boolean = false,
    val isDeleted: Boolean = false,
) {
    val isEditing: Boolean get() = id != 0L

    private val principalCents: Long? get() = Money.parseCents(amount)?.takeIf { it > 0 }

    // A percentage with two decimals is a whole number of basis points, just like cents.
    private val rateBps: Int?
        get() = if (rate.isBlank()) 0 else Money.parseCents(rate)?.takeIf { it <= MaxRateBps }?.toInt()
    private val termMonths: Int? get() = term.trim().toIntOrNull()?.takeIf { it in 1..MaxTermMonths }

    /** The standard installment for what has been entered so far. */
    val calculatedPaymentCents: Long?
        get() {
            val principal = principalCents ?: return null
            val rate = rateBps ?: return null
            val term = termMonths ?: return null
            return LoanMath.monthlyPayment(principal, rate, term)
        }

    val nameError: String? get() = if (name.isBlank()) "Enter a name" else null
    val amountError: String? get() = if (principalCents == null) "Enter an amount such as 5000" else null
    val rateError: String? get() = if (rateBps == null) "Enter a yearly rate such as 12.5" else null
    val termError: String?
        get() = if (termMonths == null) "Enter the months left, from 1 to $MaxTermMonths" else null
    val paymentError: String?
        get() {
            if (payment.isBlank()) return null
            val cents = Money.parseCents(payment)?.takeIf { it > 0 } ?: return "Enter an amount such as 250"
            val interest = LoanMath.monthlyInterest(principalCents ?: return null, rateBps ?: return null)
            return if (cents <= interest) "This does not cover the monthly interest" else null
        }

    /** The loan to save, or null while something is invalid. */
    fun toLoan(): Loan? {
        if (listOf(nameError, amountError, rateError, termError, paymentError).any { it != null }) return null
        return Loan(
            id = id,
            name = name.trim(),
            lender = lender.trim(),
            type = type,
            principalCents = principalCents ?: return null,
            currency = currency,
            annualRateBps = rateBps ?: return null,
            termMonths = termMonths ?: return null,
            paymentCents = Money.parseCents(payment) ?: calculatedPaymentCents ?: return null,
            firstPaymentDate = firstPaymentDate,
        )
    }
}

fun Loan.toForm() = LoanFormUiState(
    id = id,
    name = name,
    lender = lender,
    type = type,
    amount = Money.toInput(principalCents),
    currency = currency,
    rate = Money.toInput(annualRateBps.toLong()),
    term = termMonths.toString(),
    // Blank keeps following the calculation if the amount, rate or term is edited.
    payment = if (paymentCents == LoanMath.monthlyPayment(principalCents, annualRateBps, termMonths)) {
        ""
    } else {
        Money.toInput(paymentCents)
    },
    firstPaymentDate = firstPaymentDate,
)

/** Adds a loan, or edits one when the route carries an "id". */
@HiltViewModel
class LoanFormViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: LoanRepository,
) : ViewModel() {
    private val id: Long = savedState["id"] ?: 0L
    private var isSaving = false

    private val _uiState = MutableStateFlow(LoanFormUiState(id = id, currency = Currencies.forDevice()))
    val uiState: StateFlow<LoanFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = repository.loans.first()
            if (id != 0L) {
                existing.find { it.id == id }?.let { _uiState.value = it.toForm() }
            } else {
                existing.maxByOrNull { it.id }?.let { last ->
                    _uiState.update { it.copy(currency = last.currency) }
                }
            }
        }
    }

    fun update(change: LoanFormUiState.() -> LoanFormUiState) = _uiState.update(change)

    fun save() {
        val loan = _uiState.value.toLoan()
        if (loan == null) {
            _uiState.update { it.copy(showErrors = true) }
        } else {
            finish(deleted = false) { repository.save(loan) }
        }
    }

    fun delete() = finish(deleted = true) { repository.delete(id) }

    /** Guarded so that a double tap cannot insert twice. */
    private fun finish(deleted: Boolean, write: suspend () -> Unit) {
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            write()
            _uiState.update { it.copy(isDone = true, isDeleted = deleted) }
        }
    }
}
