package lk.senevilabs.subztrack.data

import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanMath
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LoanTest {
    private val start = LocalDate.of(2026, 1, 31)

    // 100,000.00 at 12% over 12 months: the textbook installment is 8,884.88.
    private val loan = Loan(
        id = 1, name = "Test", type = LoanType.PERSONAL, principalCents = 10_000_000,
        currency = "USD", annualRateBps = 1200, termMonths = 12, paymentCents = 888_488,
        firstPaymentDate = start,
    )

    private fun payment(id: Long, cents: Long, isExtra: Boolean = false) =
        LoanPayment(id, loan.id, start.plusMonths(id - 1), cents, isExtra)

    @Test
    fun `installment matches the standard formula`() {
        assertEquals(888_488L, LoanMath.monthlyPayment(10_000_000, 1200, 12))
    }

    @Test
    fun `interest-free installments always cover the full price`() {
        assertEquals(3334L, LoanMath.monthlyPayment(10_000, 0, 3))
        assertEquals(3, LoanMath.payoff(10_000, 0, 3334)?.months)
    }

    @Test
    fun `paying the installment clears a typical loan exactly on schedule`() {
        for (rate in listOf(0, 1, 499, 1200, 2400)) for (term in listOf(1, 7, 12, 60, 240)) {
            assertEquals("$rate bps, $term months", term, monthsToClear(10_000_000, rate, term))
        }
    }

    @Test
    fun `paying the installment never takes longer than the term`() {
        for (principal in listOf(5_000L, 99_999L, 2_500_000_000L)) {
            for (rate in listOf(0, 900, 1850, 3600)) for (term in listOf(1, 36, 120, 360)) {
                val months = monthsToClear(principal, rate, term)
                assertTrue("$principal at $rate bps, $term months: $months", months != null && months <= term)
            }
        }
    }

    private fun monthsToClear(principal: Long, rate: Int, term: Int): Int? =
        LoanMath.payoff(principal, rate, LoanMath.monthlyPayment(principal, rate, term))?.months

    @Test
    fun `paying extra saves time and interest`() {
        val normal = LoanMath.payoff(10_000_000, 1200, 888_488)!!
        val faster = LoanMath.payoff(10_000_000, 1200, 1_088_488)!!
        assertTrue(faster.months < normal.months)
        assertTrue(faster.totalInterestCents < normal.totalInterestCents)
    }

    @Test
    fun `a payment that only covers interest never pays off`() {
        assertNull(LoanMath.payoff(10_000_000, 1200, 100_000))
    }

    @Test
    fun `regular payments cover interest first and extra ones do not`() {
        // Interest for the first month is 1,000.00.
        assertEquals(9_211_512L, loan.copy(payments = listOf(payment(1, 888_488))).balanceCents)
        assertEquals(9_111_512L, loan.copy(payments = listOf(payment(1, 888_488, isExtra = true))).balanceCents)
    }

    @Test
    fun `next payment date follows regular payments only`() {
        assertEquals(start, loan.nextPaymentDate)
        val paid = loan.copy(payments = listOf(payment(1, 888_488), payment(2, 5_000, isExtra = true)))
        assertEquals(LocalDate.of(2026, 2, 28), paid.nextPaymentDate)
    }

    @Test
    fun `an overpaid loan is paid off, not negative`() {
        val paid = loan.copy(payments = listOf(payment(1, 20_000_000)))
        assertEquals(0L, paid.balanceCents)
        assertNull(paid.nextPaymentDate)
    }
}
