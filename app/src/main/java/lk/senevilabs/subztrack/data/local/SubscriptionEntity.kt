package lk.senevilabs.subztrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Subscription
import java.time.LocalDate

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val plan: String,
    val amountCents: Long,
    val currency: String,
    val cycle: BillingCycle,
    val firstBillingDate: LocalDate,
    val category: Category,
    val colorArgb: Int?,
    val isActive: Boolean,
    val badge: String?,
)

fun SubscriptionEntity.toModel() = Subscription(
    id, name, plan, amountCents, currency, cycle, firstBillingDate, category, colorArgb, isActive, badge,
)

fun Subscription.toEntity() = SubscriptionEntity(
    id, name, plan, amountCents, currency, cycle, firstBillingDate, category, colorArgb, isActive, badge,
)
