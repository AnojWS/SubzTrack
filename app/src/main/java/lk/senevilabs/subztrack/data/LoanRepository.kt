package lk.senevilabs.subztrack.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.senevilabs.subztrack.data.local.LoanDao
import lk.senevilabs.subztrack.data.local.toEntity
import lk.senevilabs.subztrack.data.local.toModel
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanPayment
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoanRepository @Inject constructor(private val dao: LoanDao) {
    val loans: Flow<List<Loan>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    /** Inserts when the id is 0, otherwise updates. Recorded payments are left alone. */
    suspend fun save(loan: Loan) {
        dao.upsert(loan.toEntity())
    }

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun addPayment(payment: LoanPayment) = dao.addPayment(payment.toEntity())

    suspend fun deletePayment(id: Long) = dao.deletePayment(id)
}
