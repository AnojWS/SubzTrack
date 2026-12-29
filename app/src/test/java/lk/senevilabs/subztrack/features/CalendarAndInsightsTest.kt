package lk.senevilabs.subztrack.features

import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.data.model.chargesBetween
import lk.senevilabs.subztrack.features.calendar.calendarState
import lk.senevilabs.subztrack.features.insights.insightsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalendarAndInsightsTest {
    private fun date(text: String) = LocalDate.parse(text)
    private val today = date("2026-10-10")
    private val usd = UserSettings(currency = "USD")

    private val netflix = Subscription(
        id = 1, name = "Netflix", amountCents = 2000, currency = "USD", cycle = BillingCycle.MONTHLY,
        firstBillingDate = date("2026-08-31"), category = Category.ENTERTAINMENT,
    )
    private val domain = netflix.copy(
        id = 2, name = "Domain", amountCents = 1200, cycle = BillingCycle.ANNUALLY,
        firstBillingDate = date("2025-10-12"), category = Category.SOFTWARE,
    )
    private val phone = Loan(
        id = 1, name = "Phone", type = LoanType.INSTALLMENT, principalCents = 10_000, currency = "USD",
        annualRateBps = 0, termMonths = 3, paymentCents = 3334, firstPaymentDate = date("2026-10-15"),
    )

    @Test
    fun `calendar shows renewals and loan payments of the selected month`() {
        val state = calendarState(listOf(netflix, domain), listOf(phone), today, today)
        assertEquals(setOf(12, 15, 31), state.markedDays)
        assertEquals(listOf("Domain", "Phone"), state.upcoming.map { it.name })
        assertTrue(state.selectedCharges.isEmpty())
    }

    @Test
    fun `calendar skips paused plans, other months and dates before the first bill`() {
        assertTrue(calendarState(listOf(netflix.copy(isActive = false)), emptyList(), today, today).markedDays.isEmpty())
        assertEquals(setOf(30), calendarState(listOf(netflix, domain), emptyList(), date("2026-11-01"), today).markedDays)
        assertTrue(calendarState(listOf(netflix), emptyList(), date("2026-07-01"), today).markedDays.isEmpty())
    }

    @Test
    fun `loan payments stop when the loan ends and the last one is smaller`() {
        val charges = chargesBetween(emptyList(), listOf(phone), today, date("2030-01-01"))
        assertEquals(listOf(3334L, 3334L, 3332L), charges.map { it.amountCents })
        val paid = phone.copy(payments = listOf(LoanPayment(1, 1, today, 3334)))
        assertEquals(date("2026-11-15"), chargesBetween(emptyList(), listOf(paid), today, date("2030-01-01")).first().date)
    }

    @Test
    fun `breakdown shares cover the whole circle and skip empty categories`() {
        val state = insightsState(listOf(netflix, domain), listOf(phone), usd, null, today)
        assertEquals(1.0, state.slices.sumOf { it.share.toDouble() }, 0.0001)
        assertEquals(listOf("Loans", "Entertainment", "Software"), state.slices.map { it.name })
        assertEquals(2000L + 100 + 3334, state.monthlyCents)
    }

    @Test
    fun `history counts what was really charged so far`() {
        val paid = phone.copy(payments = listOf(LoanPayment(1, 1, date("2026-09-20"), 3334)))
        val state = insightsState(listOf(netflix, domain), listOf(paid), usd, null, today)
        // May to October. October's renewals fall after the 10th.
        assertEquals(listOf(0L, 0L, 0L, 2000L, 2000L + 3334, 0L), state.history.map { it.cents })
    }

    @Test
    fun `insights never mix currencies`() {
        val rupees = netflix.copy(id = 3, currency = "LKR", amountCents = 90_000)
        val state = insightsState(listOf(netflix, rupees), emptyList(), usd, null, today)
        assertEquals(listOf("USD", "LKR"), state.currencies)
        assertEquals(2000L, state.monthlyCents)
        assertEquals(90_000L, insightsState(listOf(netflix, rupees), emptyList(), usd, "LKR", today).monthlyCents)
    }

    @Test
    fun `warnings appear only when they apply`() {
        fun titles(subs: List<Subscription>, loans: List<Loan>, budget: Long) =
            insightsState(subs, loans, usd.copy(budgetCents = budget), null, today)
                .insights.filter { it.isWarning }.map { it.title }
        assertTrue(titles(listOf(netflix, domain), listOf(phone), 0).isEmpty())
        assertEquals(
            listOf("Payment overdue", "Over budget", "Paying twice?"),
            titles(listOf(netflix, netflix.copy(id = 9)), listOf(phone.copy(firstPaymentDate = date("2026-10-09"))), 100),
        )
    }

    @Test
    fun `insights are empty without data`() {
        val state = insightsState(emptyList(), emptyList(), usd, null, today)
        assertFalse(state.isLoading)
        assertTrue(state.currencies.isEmpty())
    }
}
