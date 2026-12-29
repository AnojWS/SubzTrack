package lk.senevilabs.subztrack.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.senevilabs.subztrack.data.local.SubscriptionDao
import lk.senevilabs.subztrack.data.local.toEntity
import lk.senevilabs.subztrack.data.local.toModel
import lk.senevilabs.subztrack.data.model.Subscription
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepository @Inject constructor(private val dao: SubscriptionDao) {
    val subscriptions: Flow<List<Subscription>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    /** Inserts when the id is 0, otherwise updates. */
    suspend fun save(subscription: Subscription) = dao.upsert(subscription.toEntity())

    suspend fun delete(id: Long) = dao.delete(id)
}
