package lk.senevilabs.subztrack.ui.components

import androidx.compose.ui.graphics.Color
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.ui.theme.CategoryEntertainment
import lk.senevilabs.subztrack.ui.theme.CategoryMisc
import lk.senevilabs.subztrack.ui.theme.CategorySoftware
import lk.senevilabs.subztrack.ui.theme.CategoryUtilities
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

val Category.label: String
    get() = when (this) {
        Category.ENTERTAINMENT -> "Entertainment"
        Category.SOFTWARE -> "Software"
        Category.UTILITIES -> "Utilities"
        Category.MISC -> "Misc"
    }

val Category.color: Color
    get() = when (this) {
        Category.ENTERTAINMENT -> CategoryEntertainment
        Category.SOFTWARE -> CategorySoftware
        Category.UTILITIES -> CategoryUtilities
        Category.MISC -> CategoryMisc
    }

val LoanType.label: String
    get() = when (this) {
        LoanType.HOME -> "Home"
        LoanType.VEHICLE -> "Vehicle"
        LoanType.EDUCATION -> "Education"
        LoanType.PERSONAL -> "Personal"
        LoanType.INSTALLMENT -> "Installments"
        LoanType.OTHER -> "Other"
    }

/** "OCT 12" */
fun LocalDate.shortLabel(): String = format(DateTimeFormatter.ofPattern("MMM d")).uppercase()

/** "Today", "Tomorrow", "In 5 days", then "Oct 12", with the year only when it is far off. */
fun LocalDate.relativeLabel(today: LocalDate): String = when (val days = ChronoUnit.DAYS.between(today, this)) {
    0L -> "Today"
    1L -> "Tomorrow"
    in 2L..7L -> "In $days days"
    in 8L..300L -> format(DateTimeFormatter.ofPattern("MMM d"))
    else -> format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}

/** Localised, e.g. "Oct 12, 2026". */
fun LocalDate.fullLabel(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

/** "1 month", "14 months", "2 years 3 months" */
fun durationLabel(months: Int): String {
    fun plural(count: Int, unit: String) = if (count == 1) "1 $unit" else "$count ${unit}s"
    if (months < 24) return plural(months, "month")
    val rest = months % 12
    return plural(months / 12, "year") + if (rest == 0) "" else " " + plural(rest, "month")
}
