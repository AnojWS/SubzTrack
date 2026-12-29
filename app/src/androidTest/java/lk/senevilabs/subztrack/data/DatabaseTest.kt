package lk.senevilabs.subztrack.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import lk.senevilabs.subztrack.data.local.SampleData
import lk.senevilabs.subztrack.data.local.SubzTrackDatabase
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanMath
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Subscription
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db = Room.inMemoryDatabaseBuilder(context, SubzTrackDatabase::class.java).build()
    private val subscriptions = SubscriptionRepository(db.subscriptionDao())
    private val loans = LoanRepository(db.loanDao())

    private val subscription = Subscription(
        name = "Netflix", plan = "Basic", amountCents = 1999, currency = "USD",
        cycle = BillingCycle.ANNUALLY, firstBillingDate = LocalDate.of(2024, 2, 29),
        category = Category.ENTERTAINMENT, colorArgb = 0xFF1DB954.toInt(),
    )
    private val loan = Loan(
        name = "Car", lender = "Bank", type = LoanType.VEHICLE, principalCents = 1_200_000,
        currency = "LKR", annualRateBps = 900, termMonths = 36, paymentCents = 38_160,
        firstPaymentDate = LocalDate.of(2026, 1, 31),
    )

    @After
    fun close() = db.close()

    @Test
    fun subscriptionRoundTripsUpdatesAndDeletes() = runBlocking {
        subscriptions.save(subscription)
        val saved = subscriptions.subscriptions.first().single()
        assertEquals(subscription.copy(id = saved.id), saved)

        subscriptions.save(saved.copy(amountCents = 2499, isActive = false))
        assertEquals(
            saved.copy(amountCents = 2499, isActive = false),
            subscriptions.subscriptions.first().single(),
        )

        subscriptions.delete(saved.id)
        assertTrue(subscriptions.subscriptions.first().isEmpty())
    }

    @Test
    fun flowEmitsWhenARowIsAdded() = runBlocking {
        val change = async(Dispatchers.IO) {
            subscriptions.subscriptions.first { it.isNotEmpty() }
        }
        subscriptions.save(subscription)
        assertEquals("Netflix", withTimeout(5_000) { change.await() }.single().name)
    }

    @Test
    fun editingALoanKeepsItsPaymentsAndDeletingRemovesThem() = runBlocking {
        loans.save(loan)
        val saved = loans.loans.first().single()
        loans.addPayment(LoanPayment(loanId = saved.id, paidOn = loan.firstPaymentDate, amountCents = 38_160))

        loans.save(saved.copy(name = "Van"))
        val edited = loans.loans.first().single()
        assertEquals("Van", edited.name)
        assertEquals(1, edited.payments.size)

        loans.delete(saved.id)
        db.query("SELECT COUNT(*) FROM loan_payments", null).use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
    }

    @Test
    fun sampleDataMatchesTheSchema() = runBlocking {
        val seeded = Room.inMemoryDatabaseBuilder(context, SubzTrackDatabase::class.java)
            .addCallback(SampleData)
            .build()
        try {
            assertEquals(4, SubscriptionRepository(seeded.subscriptionDao()).subscriptions.first().size)
            val car = LoanRepository(seeded.loanDao()).loans.first().single()
            assertEquals(
                LoanMath.monthlyPayment(car.principalCents, car.annualRateBps, car.termMonths),
                car.paymentCents,
            )
        } finally {
            seeded.close()
        }
    }
}
