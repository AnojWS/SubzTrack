package lk.senevilabs.subztrack.data

import lk.senevilabs.subztrack.data.model.BillingCycle.ANNUALLY
import lk.senevilabs.subztrack.data.model.BillingCycle.MONTHLY
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.monthlySpendByCurrency
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SubscriptionTest {
    private fun date(text: String) = LocalDate.parse(text)

    private val monthly = Subscription(
        name = "Test", amountCents = 1000, currency = "USD", cycle = MONTHLY,
        firstBillingDate = date("2026-01-31"), category = Category.MISC,
    )

    @Test
    fun `a renewal due today is today`() {
        assertEquals(date("2026-03-31"), monthly.nextRenewal(date("2026-03-31")))
    }

    @Test
    fun `a future first billing date is the next renewal`() {
        assertEquals(date("2026-01-31"), monthly.nextRenewal(date("2025-12-01")))
    }

    @Test
    fun `billing on the 31st clamps in February and then recovers`() {
        assertEquals(date("2026-02-28"), monthly.nextRenewal(date("2026-02-01")))
        assertEquals(date("2028-02-29"), monthly.nextRenewal(date("2028-02-01")))
        assertEquals(date("2026-03-31"), monthly.nextRenewal(date("2026-03-01")))
    }

    @Test
    fun `annual renewal from a leap day`() {
        assertEquals(date("2025-02-28"), ANNUALLY.nextRenewal(date("2024-02-29"), date("2024-03-01")))
        assertEquals(date("2028-02-29"), ANNUALLY.nextRenewal(date("2024-02-29"), date("2027-03-01")))
    }

    @Test
    fun `annual price becomes a monthly one with the remainder dropped`() {
        assertEquals(833L, monthly.copy(amountCents = 10_000, cycle = ANNUALLY).monthlyCents)
    }

    @Test
    fun `spend skips inactive plans and never mixes currencies`() {
        val spend = listOf(
            monthly,
            monthly.copy(amountCents = 1200, cycle = ANNUALLY),
            monthly.copy(currency = "LKR", amountCents = 50_000),
            monthly.copy(isActive = false),
        ).monthlySpendByCurrency()
        assertEquals(mapOf("USD" to 1100L, "LKR" to 50_000L), spend)
    }
}
