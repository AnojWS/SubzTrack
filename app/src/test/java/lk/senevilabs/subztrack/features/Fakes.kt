package lk.senevilabs.subztrack.features

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import lk.senevilabs.subztrack.data.local.LoanDao
import lk.senevilabs.subztrack.data.local.LoanEntity
import lk.senevilabs.subztrack.data.local.LoanPaymentEntity
import lk.senevilabs.subztrack.data.local.LoanWithPayments
import lk.senevilabs.subztrack.data.local.SubscriptionDao
import lk.senevilabs.subztrack.data.local.SubscriptionEntity

/** In-memory stand-ins for Room, so ViewModels run against the real repositories. */
class FakeSubscriptionDao : SubscriptionDao {
    val rows = MutableStateFlow(emptyList<SubscriptionEntity>())
    override fun observeAll() = rows
    override suspend fun upsert(subscription: SubscriptionEntity) = rows.update { list ->
        val id = subscription.id.takeIf { it != 0L } ?: ((list.maxOfOrNull { it.id } ?: 0) + 1)
        list.filterNot { it.id == id } + subscription.copy(id = id)
    }
    override suspend fun delete(id: Long) = rows.update { list -> list.filterNot { it.id == id } }
}

class FakeLoanDao : LoanDao {
    val rows = MutableStateFlow(emptyList<LoanWithPayments>())
    private var nextPaymentId = 1L
    override fun observeAll() = rows
    override suspend fun upsert(loan: LoanEntity) = rows.update { list ->
        val id = loan.id.takeIf { it != 0L } ?: ((list.maxOfOrNull { it.loan.id } ?: 0) + 1)
        val payments = list.find { it.loan.id == id }?.payments.orEmpty()
        list.filterNot { it.loan.id == id } + LoanWithPayments(loan.copy(id = id), payments)
    }
    override suspend fun delete(id: Long) = rows.update { list -> list.filterNot { it.loan.id == id } }
    override suspend fun addPayment(payment: LoanPaymentEntity) {
        val saved = payment.copy(id = nextPaymentId++)
        rows.update { list ->
            list.map { if (it.loan.id == saved.loanId) it.copy(payments = it.payments + saved) else it }
        }
    }
    override suspend fun deletePayment(id: Long) = rows.update { list ->
        list.map { row -> row.copy(payments = row.payments.filterNot { it.id == id }) }
    }
}
