package lk.senevilabs.subztrack.data.model

import kotlinx.serialization.Serializable

/** The local profile. There is no account: this never leaves the device. */
@Serializable
data class UserSettings(
    val name: String = "",
    val currency: String = "USD",
    /** In [currency]; zero when no budget is set. */
    val budgetCents: Long = 0,
)

/** The user's own currency when they have anything in it, otherwise the most used one. */
fun orderCurrencies(used: List<String>, preferred: String): List<String> {
    val counts = used.groupingBy { it }.eachCount()
    return counts.keys.sortedWith(
        compareByDescending<String> { it == preferred }
            .thenByDescending { counts.getValue(it) }
            .thenBy { it }
    )
}
