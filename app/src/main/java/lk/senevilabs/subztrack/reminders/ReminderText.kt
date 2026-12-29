package lk.senevilabs.subztrack.reminders

import lk.senevilabs.subztrack.data.model.Charge
import lk.senevilabs.subztrack.data.model.Money
import java.time.LocalDate

data class ReminderText(val title: String, val body: String)

/**
 * The first day not yet covered by a reminder. Today is included, because the phone can
 * delay or miss yesterday's run. A date past tomorrow means the clock was moved back.
 */
fun firstUnreminded(today: LocalDate, remindedThrough: LocalDate?): LocalDate =
    remindedThrough
        ?.takeIf { it.isAfter(today.minusDays(1)) && !it.isAfter(today.plusDays(1)) }
        ?.plusDays(1)
        ?: today

/** Null when there is nothing to say. */
fun reminderText(charges: List<Charge>, today: LocalDate): ReminderText? {
    fun day(charge: Charge) = if (charge.date == today) "today" else "tomorrow"
    fun amount(charge: Charge) = Money.format(charge.amountCents, charge.currency)
    return when (charges.size) {
        0 -> null
        1 -> charges.single().let { ReminderText("${it.name} is due ${day(it)}", amount(it)) }
        else -> ReminderText(
            title = "${charges.size} payments are due",
            body = charges.joinToString("\n") { "${it.name}: ${amount(it)} ${day(it)}" },
        )
    }
}
