package lk.senevilabs.subztrack.features.insights

import androidx.compose.ui.graphics.Color
import lk.senevilabs.subztrack.ui.theme.CategoryEntertainment
import lk.senevilabs.subztrack.ui.theme.CategoryMisc
import lk.senevilabs.subztrack.ui.theme.CategorySoftware
import lk.senevilabs.subztrack.ui.theme.CategoryUtilities

/** One wedge of the spend donut. [share] is a fraction of the total, summing to 1.0. */
data class CategorySlice(
    val name: String,
    val share: Float,
    val color: Color,
)

val spendBreakdown = listOf(
    CategorySlice("Entertainment", 0.45f, CategoryEntertainment),
    CategorySlice("Software", 0.30f, CategorySoftware),
    CategorySlice("Utilities", 0.15f, CategoryUtilities),
    CategorySlice("Misc", 0.10f, CategoryMisc),
)
