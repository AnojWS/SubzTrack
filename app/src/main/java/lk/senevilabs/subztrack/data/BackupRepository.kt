package lk.senevilabs.subztrack.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import lk.senevilabs.subztrack.data.local.SubzTrackDatabase
import lk.senevilabs.subztrack.data.local.toEntity
import lk.senevilabs.subztrack.data.model.Backup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val database: SubzTrackDatabase,
    private val subscriptions: SubscriptionRepository,
    private val loans: LoanRepository,
    private val settings: SettingsRepository,
) {
    suspend fun create() = Backup(
        settings = settings.settings.first(),
        subscriptions = subscriptions.subscriptions.first(),
        loans = loans.loans.first(),
    )

    /** Replaces everything. All or nothing: a failure leaves the current data untouched. */
    suspend fun restore(backup: Backup) {
        database.withTransaction {
            clear()
            backup.subscriptions.forEach { database.subscriptionDao().upsert(it.toEntity().copy(id = 0)) }
            backup.loans.forEach { loan ->
                val id = database.loanDao().upsert(loan.toEntity().copy(id = 0))
                // Same order as before, since ids break ties between same-day payments.
                loan.payments.sortedBy { it.id }.forEach {
                    database.loanDao().addPayment(it.toEntity().copy(id = 0, loanId = id))
                }
            }
        }
        settings.save(backup.settings)
    }

    /** Deletes subscriptions and loans; the profile stays. */
    suspend fun clear() = database.withTransaction {
        database.subscriptionDao().deleteAll()
        database.loanDao().deleteAll()
    }
}
