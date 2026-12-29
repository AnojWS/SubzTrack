package lk.senevilabs.subztrack.features.add_subscription

import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.KnownService
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.ServiceCatalog
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.initialOf
import java.time.LocalDate

data class SubscriptionFormUiState(
    val id: Long = 0,
    val name: String = "",
    val plan: String = "",
    val amount: String = "",
    val currency: String = "USD",
    val cycle: BillingCycle = BillingCycle.MONTHLY,
    val firstBillingDate: LocalDate = LocalDate.now(),
    val category: Category = Category.ENTERTAINMENT,
    val colorArgb: Int? = null,
    val isActive: Boolean = true,
    /** Null shows the logo, or the initial. Empty while the user is replacing the letters. */
    val badge: String? = null,
    /** Errors stay hidden until the first attempt to save. */
    val showErrors: Boolean = false,
    val isDone: Boolean = false,
) {
    val isEditing: Boolean get() = id != 0L

    /** The recognised service, if any. */
    val service: KnownService? get() = ServiceCatalog.find(name)
    val hasLogo: Boolean get() = service?.logoPath != null
    val suggestions: List<KnownService>
        get() = if (service == null) ServiceCatalog.suggest(name) else emptyList()

    /** Typing a name we know also picks its category. */
    fun withName(name: String) =
        copy(name = name, category = ServiceCatalog.find(name)?.category ?: category)

    fun withService(service: KnownService) =
        copy(name = service.name, category = service.category, badge = null, colorArgb = null)

    val nameError: String? get() = if (name.isBlank()) "Enter a name" else null
    val amountError: String?
        get() = if ((Money.parseCents(amount) ?: 0) <= 0) "Enter an amount such as 9.99" else null

    /** The subscription to save, or null while something is invalid. */
    fun toSubscription(): Subscription? {
        if (nameError != null || amountError != null) return null
        return Subscription(
            id = id,
            name = name.trim(),
            plan = plan.trim(),
            amountCents = Money.parseCents(amount) ?: return null,
            currency = currency,
            cycle = cycle,
            firstBillingDate = firstBillingDate,
            category = category,
            colorArgb = colorArgb,
            isActive = isActive,
            badge = badge?.let { it.trim().ifEmpty { if (hasLogo) initialOf(name) else null } },
        )
    }
}

fun Subscription.toForm() = SubscriptionFormUiState(
    id = id,
    name = name,
    plan = plan,
    amount = Money.toInput(amountCents),
    currency = currency,
    cycle = cycle,
    firstBillingDate = firstBillingDate,
    category = category,
    colorArgb = colorArgb,
    isActive = isActive,
    badge = badge,
)
