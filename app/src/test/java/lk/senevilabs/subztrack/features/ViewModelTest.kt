package lk.senevilabs.subztrack.features

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import lk.senevilabs.subztrack.data.LoanRepository
import lk.senevilabs.subztrack.data.SettingsRepository
import lk.senevilabs.subztrack.data.SubscriptionRepository
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import lk.senevilabs.subztrack.features.add_subscription.AddSubscriptionViewModel
import lk.senevilabs.subztrack.features.dashboard.CurrencyTotal
import lk.senevilabs.subztrack.features.dashboard.DashboardViewModel
import lk.senevilabs.subztrack.features.dashboard.dashboardState
import lk.senevilabs.subztrack.features.loans.LoanDetailViewModel
import lk.senevilabs.subztrack.features.loans.LoanFormUiState
import lk.senevilabs.subztrack.features.loans.LoanFormViewModel
import lk.senevilabs.subztrack.features.loans.loanDetailState
import lk.senevilabs.subztrack.features.loans.loansState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val subscriptions = SubscriptionRepository(FakeSubscriptionDao())
    private val loans = LoanRepository(FakeLoanDao())
    private val settings = SettingsRepository(FakeSettingsStore())
    private val usd = UserSettings(currency = "USD")
    private val today = LocalDate.of(2026, 10, 10)

    private val netflix = Subscription(
        name = "Netflix", amountCents = 1999, currency = "USD", cycle = BillingCycle.MONTHLY,
        firstBillingDate = LocalDate.of(2026, 1, 12), category = Category.ENTERTAINMENT,
    )
    private val car = Loan(
        name = "Car", type = LoanType.VEHICLE, principalCents = 1_200_000, currency = "USD",
        annualRateBps = 900, termMonths = 36, paymentCents = 38_160, firstPaymentDate = today,
    )

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun test(body: suspend TestScope.() -> Unit) = runTest(dispatcher) { body() }

    // Dashboard

    @Test
    fun `dashboard adds loans to spend and keeps currencies apart`() {
        val state = dashboardState(
            listOf(netflix, netflix.copy(id = 2, currency = "LKR", amountCents = 50_000)),
            listOf(car), usd, null, today,
        )
        assertEquals(
            listOf(CurrencyTotal("USD", 1999, 38_160), CurrencyTotal("LKR", 50_000, 0)),
            state.totals,
        )
    }

    @Test
    fun `dashboard lists the soonest renewal first and paused plans last`() {
        val state = dashboardState(
            listOf(
                netflix.copy(id = 1, isActive = false),
                netflix.copy(id = 2, firstBillingDate = LocalDate.of(2026, 1, 9)),
                netflix.copy(id = 3),
            ),
            emptyList(), usd, null, today,
        )
        assertEquals(listOf(3L, 2L, 1L), state.subscriptions.map { it.id })
    }

    @Test
    fun `dashboard drops a filter whose category is gone`() {
        val state = dashboardState(listOf(netflix), emptyList(), usd, Category.SOFTWARE, today)
        assertNull(state.filter)
        assertEquals(1, state.subscriptions.size)
    }

    @Test
    fun `dashboard view model reacts to saves and filters`() = test {
        val viewModel = DashboardViewModel(subscriptions, loans, settings)
        backgroundScope.launch { viewModel.uiState.collect {} }
        subscriptions.save(netflix)
        subscriptions.save(netflix.copy(name = "Adobe", category = Category.SOFTWARE))
        viewModel.setFilter(Category.SOFTWARE)
        assertEquals(listOf("Adobe"), viewModel.uiState.value.subscriptions.map { it.name })
    }

    @Test
    fun `dashboard shows the budget only in the profile currency`() {
        fun budget(currency: String) = dashboardState(
            listOf(netflix), emptyList(), UserSettings(currency = currency, budgetCents = 5_000), null, today,
        ).budgetCents
        assertEquals(5_000L, budget("USD"))
        assertNull(budget("LKR"))
    }

    // Settings

    @Test
    fun `changing the currency clears the budget but keeping it does not`() = test {
        settings.setCurrency("USD")
        settings.setBudget(15_000)
        settings.setCurrency("USD")
        assertEquals(15_000L, settings.settings.first().budgetCents)
        settings.setCurrency("LKR")
        assertEquals(UserSettings(currency = "LKR"), settings.settings.first())
    }

    @Test
    fun `the tour saves the name once finished and can be replayed`() = test {
        assertEquals(false, settings.tourDone.first())
        settings.finishTour(" Sam ")
        assertEquals(true, settings.tourDone.first())
        assertEquals("Sam", dashboardState(emptyList(), emptyList(), settings.settings.first(), null, today).name)
        settings.replayTour()
        assertEquals(false, settings.tourDone.first())
        assertEquals("Sam", settings.settings.first().name)
    }

    @Test
    fun `new items start in the profile currency`() = test {
        settings.setCurrency("LKR")
        assertEquals("LKR", AddSubscriptionViewModel(SavedStateHandle(), subscriptions, settings).uiState.value.currency)
        assertEquals("LKR", LoanFormViewModel(SavedStateHandle(), loans, settings).uiState.value.currency)
    }

    // Subscription form

    @Test
    fun `subscription form rejects a blank name and bad amounts`() = test {
        val viewModel = AddSubscriptionViewModel(SavedStateHandle(), subscriptions, settings)
        viewModel.update { copy(name = " ", amount = "5") }
        viewModel.save()
        listOf("", "0", "-1", "abc").forEach {
            viewModel.update { copy(name = "Netflix", amount = it) }
            viewModel.save()
        }
        assertTrue(viewModel.uiState.value.showErrors)
        assertTrue(subscriptions.subscriptions.first().isEmpty())
    }

    @Test
    fun `subscription form saves once even when tapped twice`() = test {
        val viewModel = AddSubscriptionViewModel(SavedStateHandle(), subscriptions, settings)
        viewModel.update { copy(name = " Netflix ", amount = "19.99", currency = "USD") }
        viewModel.save()
        viewModel.save()
        val saved = subscriptions.subscriptions.first().single()
        assertEquals("Netflix", saved.name)
        assertEquals(1999L, saved.amountCents)
        assertTrue(viewModel.uiState.value.isDone)
    }

    @Test
    fun `editing a subscription changes only what was edited`() = test {
        subscriptions.save(netflix.copy(colorArgb = 7, isActive = false))
        val viewModel = AddSubscriptionViewModel(SavedStateHandle(mapOf("id" to 1L)), subscriptions, settings)
        viewModel.update { copy(amount = "25") }
        viewModel.save()
        assertEquals(
            netflix.copy(id = 1, colorArgb = 7, isActive = false, amountCents = 2500),
            subscriptions.subscriptions.first().single(),
        )
    }

    @Test
    fun `subscription can be deleted`() = test {
        subscriptions.save(netflix)
        AddSubscriptionViewModel(SavedStateHandle(mapOf("id" to 1L)), subscriptions, settings).delete()
        assertTrue(subscriptions.subscriptions.first().isEmpty())
    }

    // Loan form

    private val validLoan = LoanFormUiState(name = "Car", amount = "12000", rate = "9", term = "36")

    @Test
    fun `loan form calculates the payment unless one is given`() {
        assertEquals(38_160L, validLoan.toLoan()?.paymentCents)
        assertEquals(900, validLoan.toLoan()?.annualRateBps)
        assertEquals(40_000L, validLoan.copy(payment = "400").toLoan()?.paymentCents)
        assertEquals(0, validLoan.copy(rate = "").toLoan()?.annualRateBps)
    }

    @Test
    fun `loan form rejects invalid input`() {
        listOf(
            validLoan.copy(name = ""), validLoan.copy(amount = "0"), validLoan.copy(rate = "x"),
            validLoan.copy(rate = "5000"), validLoan.copy(term = "0"), validLoan.copy(term = "601"),
            validLoan.copy(payment = "x"),
            validLoan.copy(payment = "90"), // exactly the first month's interest
        ).forEach { assertNull(it.toString(), it.toLoan()) }
    }

    @Test
    fun `editing a loan keeps its payments`() = test {
        loans.save(car)
        LoanDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), loans).addExtraPayment(5_000)
        val viewModel = LoanFormViewModel(SavedStateHandle(mapOf("id" to 1L)), loans, settings)
        viewModel.update { copy(name = "Van") }
        viewModel.save()
        val saved = loans.loans.first().single()
        assertEquals("Van", saved.name)
        assertEquals(38_160L, saved.paymentCents)
        assertEquals(1, saved.payments.size)
    }

    // Loan list and detail

    @Test
    fun `loans list sums what is owed and puts paid-off loans last`() = test {
        loans.save(car)
        LoanDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), loans).addExtraPayment(1_200_000)
        loans.save(car.copy(name = "Phone"))
        val state = loansState(loans.loans.first(), today)
        assertEquals(listOf("Phone", "Car"), state.loans.map { it.name })
        assertEquals(mapOf("USD" to 1_200_000L), state.owed)
    }

    @Test
    fun `marking every payment as paid finishes the loan on time`() = test {
        // The second is a lender that rounds down, which leaves cents over at the end.
        listOf(38_160L, 38_159L).forEachIndexed { index, payment ->
            loans.save(car.copy(paymentCents = payment))
            val id = index + 1L
            val viewModel = LoanDetailViewModel(SavedStateHandle(mapOf("id" to id)), loans)
            backgroundScope.launch { viewModel.uiState.collect {} }
            repeat(40) { viewModel.markPaid() }
            val loan = loans.loans.first().single { it.id == id }
            assertTrue(loan.isPaidOff)
            assertEquals(36, loan.payments.size)
        }
    }

    @Test
    fun `removing a payment restores the balance`() = test {
        loans.save(car)
        val viewModel = LoanDetailViewModel(SavedStateHandle(mapOf("id" to 1L)), loans)
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.markPaid()
        assertEquals(today.plusMonths(1), viewModel.uiState.value.loan?.nextPaymentDate)
        viewModel.deletePayment(1)
        assertEquals(1_200_000L, viewModel.uiState.value.loan?.balanceCents)
    }

    @Test
    fun `paying extra is only compared when a valid amount is typed`() {
        assertNull(loanDetailState(car, "", today).fasterPlan)
        assertNull(loanDetailState(car, "abc", today).fasterPlan)
        val state = loanDetailState(car, "100", today)
        assertNotNull(state.fasterPlan)
        assertTrue(state.fasterPlan!!.months < state.plan!!.months)
    }
}
