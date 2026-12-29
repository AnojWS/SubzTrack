package lk.senevilabs.subztrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {
    @Transaction
    @Query("SELECT * FROM loans ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<LoanWithPayments>>

    /** The new row's id, or -1 when an existing loan was updated. */
    // Not @Insert(REPLACE): replacing the row would cascade and wipe its payments.
    @Upsert
    suspend fun upsert(loan: LoanEntity): Long

    @Query("DELETE FROM loans WHERE id = :id")
    suspend fun delete(id: Long)

    /** Payments go with their loans. */
    @Query("DELETE FROM loans")
    suspend fun deleteAll()

    @Insert
    suspend fun addPayment(payment: LoanPaymentEntity)

    @Query("DELETE FROM loan_payments WHERE id = :id")
    suspend fun deletePayment(id: Long)
}
