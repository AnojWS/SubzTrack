package lk.senevilabs.subztrack.data.model

import java.time.LocalDate

/** Money leaving on a given day: a subscription renewal or a loan payment that is due. */
data class Charge(
    val date: LocalDate,
    val name: String,
    val amountCents: Long,
    val currency: String,
    val source: Source,
) {
    sealed interface Source {
        data class Sub(val subscription: Subscription) : Source
        data class Repayment(val loan: Loan) : Source
    }
}

/** Renewals of active subscriptions from [from] to [to], both included. */
fun Subscription.renewals(from: LocalDate, to: LocalDate): List<LocalDate> =
    if (!isActive) {
        emptyList()
    } else {
        generateSequence(nextRenewal(from)) { nextRenewal(it.plusDays(1)) }
            .takeWhile { !it.isAfter(to) }
            .toList()
    }

/** Everything due from [from] to [to], both included, in date order. */
fun chargesBetween(
    subscriptions: List<Subscription>,
    loans: List<Loan>,
    from: LocalDate,
    to: LocalDate,
): List<Charge> {
    val renewals = subscriptions.flatMap { sub ->
        sub.renewals(from, to).map { Charge(it, sub.name, sub.amountCents, sub.currency, Charge.Source.Sub(sub)) }
    }
    val repayments = loans.flatMap { loan ->
        loan.duePayments(to).filterNot { (date, _) -> date.isBefore(from) }
            .map { (date, cents) -> Charge(date, loan.name, cents, loan.currency, Charge.Source.Repayment(loan)) }
    }
    return (renewals + repayments).sortedWith(compareBy({ it.date }, { it.name }))
}
