package lk.senevilabs.subztrack.features.dashboard

import androidx.compose.ui.graphics.Color

data class SubItem(
    val id: Int,
    val name: String,
    val plan: String,
    val price: Double,
    val date: String,
    val color: Color,
)

// Placeholder content until a data layer exists.
val sampleSubscriptions = listOf(
    SubItem(1, "Netflix", "Premium 4K Plan", 19.99, "OCT 12", Color.Black),
    SubItem(2, "Spotify", "Family Plan", 15.99, "OCT 15", Color(0xFF1DB954)),
    SubItem(3, "Adobe Creative Cloud", "All Apps Plan", 79.99, "OCT 18", Color(0xFF231F20)),
    SubItem(4, "Disney+", "Monthly Standard", 13.99, "OCT 25", Color(0xFF113CCF)),
)
