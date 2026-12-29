package lk.senevilabs.subztrack.features.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.SubscriptionRepository
import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.chargesBetween
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val today: LocalDate = LocalDate.now(),
    val selected: LocalDate = today,
    /** Everything due in the month being shown. */
    val monthCharges: List<Charge> = emptyList(),
    /** The seven days after today, whichever month is being shown. */
    val upcoming: List<Charge> = emptyList(),
) {
    /** The month being shown is always the one the selected day is in. */
    val month: YearMonth get() = YearMonth.from(selected)
    val selectedCharges: List<Charge> get() = monthCharges.filter { it.date == selected }
    val markedDays: Set<Int> get() = monthCharges.mapTo(mutableSetOf()) { it.date.dayOfMonth }
}

fun calendarState(
    subscriptions: List<Subscription>,
    loans: List<Loan>,
    selected: LocalDate,
    today: LocalDate,
): CalendarUiState {
    val month = YearMonth.from(selected)
    return CalendarUiState(
        today = today,
        selected = selected,
        monthCharges = chargesBetween(subscriptions, loans, month.atDay(1), month.atEndOfMonth()),
        upcoming = chargesBetween(subscriptions, loans, today.plusDays(1), today.plusDays(7)),
    )
}

@HiltViewModel
class CalendarViewModel @Inject constructor(
    subscriptions: SubscriptionRepository,
    loans: LoanRepository,
) : ViewModel() {
    private val selected = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<CalendarUiState> =
        combine(subscriptions.subscriptions, loans.loans, selected) { subs, loanList, day ->
            calendarState(subs, loanList, day, LocalDate.now())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun selectDay(day: LocalDate) {
        selected.value = day
    }

    /** Moves by whole months, landing on today or on the first. */
    fun changeMonth(by: Long) {
        val today = LocalDate.now()
        val month = YearMonth.from(selected.value).plusMonths(by)
        selected.value = if (month == YearMonth.from(today)) today else month.atDay(1)
    }
}
