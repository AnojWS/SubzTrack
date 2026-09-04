package lk.senevilabs.subztrack.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// The radius scale. Every corner in the app snaps to one of these.
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),   // inputs, pills
    small = RoundedCornerShape(12.dp),       // avatars, icon tiles, buttons
    medium = RoundedCornerShape(16.dp),      // nested / muted cards
    large = RoundedCornerShape(24.dp),       // standard content cards
    extraLarge = RoundedCornerShape(32.dp),  // hero cards
)
