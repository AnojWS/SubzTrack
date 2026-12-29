package lk.senevilabs.subztrack.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Persisted by name, so do not rename entries. */
enum class BillingCycle(val months: Int) {
    MONTHLY(1),
    ANNUALLY(12),
    ;

    /**
     * First billing date on or after [from]. Always counted from [first] rather than from
     * the previous renewal, so a plan billed on the 31st returns to the 31st after February.
     */
    fun nextRenewal(first: LocalDate, from: LocalDate): LocalDate {
        if (!first.isBefore(from)) return first
        var cycles = ChronoUnit.MONTHS.between(first, from) / months
        while (first.plusMonths(cycles * months).isBefore(from)) cycles++
        return first.plusMonths(cycles * months)
    }
}
