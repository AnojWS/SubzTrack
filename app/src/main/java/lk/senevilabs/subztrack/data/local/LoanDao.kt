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

    // Not @Insert(REPLACE): replacing the row would cascade and wipe its payments.
    @Upsert
    suspend fun upsert(loan: LoanEntity)

    @Query("DELETE FROM loans WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert
    suspend fun addPayment(payment: LoanPaymentEntity)

    @Query("DELETE FROM loan_payments WHERE id = :id")
    suspend fun deletePayment(id: Long)
}
