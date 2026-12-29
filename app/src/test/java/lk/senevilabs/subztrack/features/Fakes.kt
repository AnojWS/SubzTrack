package lk.senevilabs.subztrack.features

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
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
    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}

class FakeLoanDao : LoanDao {
    val rows = MutableStateFlow(emptyList<LoanWithPayments>())
    private var nextPaymentId = 1L
    override fun observeAll() = rows
    override suspend fun upsert(loan: LoanEntity): Long {
        val id = loan.id.takeIf { it != 0L } ?: ((rows.value.maxOfOrNull { it.loan.id } ?: 0) + 1)
        rows.update { list ->
            val payments = list.find { it.loan.id == id }?.payments.orEmpty()
            list.filterNot { it.loan.id == id } + LoanWithPayments(loan.copy(id = id), payments)
        }
        return id
    }
    override suspend fun deleteAll() {
        rows.value = emptyList()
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

class FakeSettingsStore : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}
