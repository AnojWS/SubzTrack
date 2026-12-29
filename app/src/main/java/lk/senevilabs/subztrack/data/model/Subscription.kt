@file:UseSerializers(LocalDateSerializer::class)

package lk.senevilabs.subztrack.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

/** Field names are part of the backup format, so do not rename them. */
@Serializable
data class Subscription(
    val id: Long = 0,
    val name: String,
    val plan: String = "",
    val amountCents: Long,
    val currency: String,
    val cycle: BillingCycle,
    val firstBillingDate: LocalDate,
    val category: Category,
    /** The user's choice; null follows the brand or the category. */
    val colorArgb: Int? = null,
    val isActive: Boolean = true,
    /** Letters the user wants on the tile instead of the logo or the initial. */
    val badge: String? = null,
) {
    /** The one place an annual price becomes a monthly one. The remainder is dropped. */
    val monthlyCents: Long get() = amountCents / cycle.months

    fun nextRenewal(from: LocalDate): LocalDate = cycle.nextRenewal(firstBillingDate, from)
}

/**
 * Active monthly spend per currency. There is no network layer and so no exchange rates,
 * which means different currencies must never be added together.
 */
fun List<Subscription>.monthlySpendByCurrency(): Map<String, Long> =
    filter { it.isActive }
        .groupBy { it.currency }
        .mapValues { (_, subs) -> subs.sumOf { it.monthlyCents } }
