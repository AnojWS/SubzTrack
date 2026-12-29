package lk.senevilabs.subztrack.features.add_subscription

import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.Subscription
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
    /** Errors stay hidden until the first attempt to save. */
    val showErrors: Boolean = false,
    val isDone: Boolean = false,
) {
    val isEditing: Boolean get() = id != 0L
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
)

/** Shortcuts that fill in the name, category and tile colour. */
enum class Provider(val label: String, val category: Category, val color: Long) {
    NETFLIX("Netflix", Category.ENTERTAINMENT, 0xFF000000),
    SPOTIFY("Spotify", Category.ENTERTAINMENT, 0xFF1DB954),
    YOUTUBE("YouTube Premium", Category.ENTERTAINMENT, 0xFFCC0000),
    DISNEY("Disney+", Category.ENTERTAINMENT, 0xFF113CCF),
    ADOBE("Adobe Creative Cloud", Category.SOFTWARE, 0xFF231F20),
    MICROSOFT("Microsoft 365", Category.SOFTWARE, 0xFFD83B01),
    GOOGLE_ONE("Google One", Category.SOFTWARE, 0xFF1A73E8),
    INTERNET("Internet", Category.UTILITIES, 0xFF0090B4),
    MOBILE("Mobile plan", Category.UTILITIES, 0xFF0090B4),
}
