@file:UseSerializers(LocalDateSerializer::class)

package lk.senevilabs.subztrack.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.time.LocalDate

/** Persisted by name, so do not rename entries. */
enum class LoanType { HOME, VEHICLE, EDUCATION, PERSONAL, INSTALLMENT, OTHER }

/**
 * Money the user is paying back. The app only records it: it does not offer, broker or
 * recommend loans.
 *
 * [principalCents] is the balance when tracking starts, so a half-paid loan can be added
 * with what is left. [paymentCents] is stored instead of derived because the lender's own
 * figure often differs slightly from [LoanMath.monthlyPayment].
 *
 * Field names are part of the backup format, so do not rename them.
 */
@Serializable
data class Loan(
    val id: Long = 0,
    val name: String,
    val lender: String = "",
    val type: LoanType,
    val principalCents: Long,
    val currency: String,
    /** Yearly rate in hundredths of a percent: 12.5% is 1250. Zero for interest-free plans. */
    val annualRateBps: Int,
    val termMonths: Int,
    val paymentCents: Long,
    val firstPaymentDate: LocalDate,
    val payments: List<LoanPayment> = emptyList(),
) {
    /**
     * Estimated balance. Each regular payment covers one month's interest first; an extra
     * payment comes straight off the balance. Late fees and penalties are not modelled.
     */
    val balanceCents: Long
        get() = payments
            .sortedWith(compareBy({ it.paidOn }, { it.id }))
            .fold(principalCents) { balance, payment ->
                val interest =
                    if (payment.isExtra) 0 else LoanMath.monthlyInterest(balance, annualRateBps)
                (balance + interest - payment.amountCents).coerceAtLeast(0)
            }

    val nextPaymentCents: Long get() = installment(balanceCents)

    /**
     * What a regular payment should be at a given balance. The last one shrinks to what is
     * left, and absorbs the few cents that a lender's own rounding can leave behind.
     */
    private fun installment(balance: Long): Long {
        val due = balance + LoanMath.monthlyInterest(balance, annualRateBps)
        return if (due - paymentCents <= termMonths) due else paymentCents
    }

    /** Every regular payment still to come, up to and including [until]. */
    fun duePayments(until: LocalDate): List<Pair<LocalDate, Long>> = buildList {
        var balance = balanceCents
        var month = payments.count { !it.isExtra }.toLong()
        while (balance > 0) {
            val date = firstPaymentDate.plusMonths(month++)
            if (date.isAfter(until)) break
            val amount = installment(balance)
            add(date to amount)
            balance += LoanMath.monthlyInterest(balance, annualRateBps) - amount
        }
    }

    val isPaidOff: Boolean get() = balanceCents == 0L

    /** Due date of the next regular payment; in the past when overdue, null once paid off. */
    val nextPaymentDate: LocalDate?
        get() = if (isPaidOff) {
            null
        } else {
            firstPaymentDate.plusMonths(payments.count { !it.isExtra }.toLong())
        }

    companion object {
        const val MaxTermMonths = 600
        const val MaxRateBps = 100_000
    }
}

@Serializable
data class LoanPayment(
    val id: Long = 0,
    val loanId: Long,
    val paidOn: LocalDate,
    val amountCents: Long,
    /** A payment on top of the regular installment. */
    val isExtra: Boolean = false,
)

/** How long a balance takes to clear and what it costs. */
data class PayoffPlan(val months: Int, val totalInterestCents: Long)

object LoanMath {
    private const val MaxMonths = 1200
    private val MonthsTimesBps = BigDecimal(12 * 10_000)

    fun monthlyInterest(balanceCents: Long, annualRateBps: Int): Long =
        BigDecimal(balanceCents)
            .multiply(BigDecimal(annualRateBps))
            .divide(MonthsTimesBps, 0, RoundingMode.HALF_UP)
            .longValueExact()

    /**
     * Standard reducing-balance installment (EMI), rounded up: a fraction of a cent short
     * compounds, and on a long high-rate loan the balance would never reach zero.
     */
    fun monthlyPayment(principalCents: Long, annualRateBps: Int, termMonths: Int): Long {
        require(principalCents > 0 && annualRateBps >= 0 && termMonths > 0)
        val principal = BigDecimal(principalCents)
        if (annualRateBps == 0) {
            return principal.divide(BigDecimal(termMonths), 0, RoundingMode.CEILING).longValueExact()
        }
        val context = MathContext.DECIMAL128
        val rate = BigDecimal(annualRateBps).divide(MonthsTimesBps, context)
        val growth = (BigDecimal.ONE + rate).pow(termMonths, context)
        return principal.multiply(rate, context).multiply(growth, context)
            .divide(growth - BigDecimal.ONE, context)
            .setScale(0, RoundingMode.CEILING)
            .longValueExact()
    }

    /**
     * Payoff for a fixed payment, or null if the payment never clears the balance. Compare
     * two calls to see what paying extra each month saves.
     */
    fun payoff(balanceCents: Long, annualRateBps: Int, paymentCents: Long): PayoffPlan? {
        var balance = balanceCents
        var totalInterest = 0L
        var months = 0
        while (balance > 0) {
            val interest = monthlyInterest(balance, annualRateBps)
            if (paymentCents <= interest || months == MaxMonths) return null
            balance += interest - paymentCents
            totalInterest += interest
            months++
            // Rounding can strand a few cents; lenders fold those into the last installment.
            if (balance <= months) balance = 0
        }
        return PayoffPlan(months, totalInterest)
    }
}
