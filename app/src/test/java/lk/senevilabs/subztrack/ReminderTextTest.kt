package lk.senevilabs.subztrack

import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.chargesBetween
import lk.senevilabs.subztrack.reminders.firstUnreminded
import lk.senevilabs.subztrack.reminders.reminderText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReminderTextTest {
    private val today = LocalDate.of(2026, 10, 10)
    private val tomorrow = today.plusDays(1)
    private val music = Subscription(
        name = "Music", amountCents = 999, currency = "USD", cycle = BillingCycle.MONTHLY,
        firstBillingDate = tomorrow.minusMonths(3), category = Category.ENTERTAINMENT,
    )
    private val car = Loan(
        name = "Car", type = LoanType.VEHICLE, principalCents = 30_000, currency = "USD",
        annualRateBps = 0, termMonths = 3, paymentCents = 10_000, firstPaymentDate = today,
    )

    private fun remind(subs: List<Subscription>, loans: List<Loan>, reminded: LocalDate? = null) =
        reminderText(chargesBetween(subs, loans, firstUnreminded(today, reminded), tomorrow), today)

    @Test
    fun `one payment is named and several are listed`() {
        assertEquals("Music is due tomorrow", remind(listOf(music), emptyList())?.title)
        assertEquals("Car is due today", remind(emptyList(), listOf(car))?.title)
        val both = remind(listOf(music), listOf(car))!!
        assertEquals("2 payments are due", both.title)
        assertEquals(listOf("Car", "Music"), both.body.lines().map { it.substringBefore(":") })
    }

    @Test
    fun `nothing due, paused or already reminded says nothing`() {
        assertNull(remind(emptyList(), emptyList()))
        assertNull(remind(listOf(music.copy(isActive = false)), emptyList()))
        assertNull(remind(emptyList(), listOf(car), reminded = today))
        assertNull(remind(listOf(music), listOf(car), reminded = tomorrow))
    }

    @Test
    fun `a missed day or a clock moved back starts again from today`() {
        assertEquals(tomorrow, firstUnreminded(today, today))
        listOf(null, today.minusDays(1), today.minusDays(9), today.plusDays(2)).forEach {
            assertEquals(today, firstUnreminded(today, it))
        }
    }
}
