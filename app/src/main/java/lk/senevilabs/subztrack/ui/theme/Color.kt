package lk.senevilabs.subztrack.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Kinetic Minimalist palette. Single source of truth — see DESIGN.md section 2.
// These are wired into the Material 3 color roles in Theme.kt; screens read them
// through MaterialTheme.colorScheme, never directly.

val Primary = Color(0xFF004BE2)
val OnPrimary = Color(0xFFFFFFFF)

/** Spec'd primary_container. Strong enough for gradients and fills, not for text backgrounds. */
val PrimaryContainer = Color(0xFF809BFF)

/** The subtle tint used behind icons and summary banners. Mapped to secondaryContainer. */
val PrimaryTint = Color(0xFFD9E2FF)

val ErrorRed = Color(0xFFB41340)
val ErrorContainerRed = Color(0xFFFFDAD6)

val SurfaceBase = Color(0xFFF5F6F7)
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFEFF1F2)
val SurfaceContainer = Color(0xFFE9EBEC)
val SurfaceContainerHigh = Color(0xFFE2E4E5)
val SurfaceContainerHighest = Color(0xFFDFE1E2)

val OnSurface = Color(0xFF2C2F30)
val OnSurfaceVariant = Color(0xFF595C5D)
val OutlineVariant = Color(0xFFABADAE)

/** End of the button gradient: light enough to see, dark enough for white text. */
val GradientEnd = Color(0xFF3B6FF5)

// Dark palette. The tiers keep their meaning, base, then section, then card, but get lighter
// as they come forward. The blue is paler so that it stays readable as text.
val DarkPrimary = Color(0xFFA9BCFF)
val DarkOnPrimary = Color(0xFF00236E)
val DarkPrimaryContainer = Color(0xFF3A4F8F)
val DarkPrimaryTint = Color(0xFF1F2A4D)
val DarkError = Color(0xFFFFB2BE)
val DarkErrorContainer = Color(0xFF561426)
val DarkSurfaceBase = Color(0xFF111416)
val DarkSurfaceContainerLowest = Color(0xFF1B1F22)
val DarkSurfaceContainerLow = Color(0xFF23282C)
val DarkSurfaceContainer = Color(0xFF282E32)
val DarkSurfaceContainerHigh = Color(0xFF2F363A)
val DarkSurfaceContainerHighest = Color(0xFF3B4348)
val DarkOnSurface = Color(0xFFE7EAEC)
val DarkOnSurfaceVariant = Color(0xFFABB2B7)
val DarkOutlineVariant = Color(0xFF7B8388)

/** Outline at 15% — the "ghost border" accessibility fallback (DESIGN.md section 4). */
val ColorScheme.ghostBorder: Color get() = outlineVariant.copy(alpha = if (isDark) 0.25f else 0.15f)

val ColorScheme.isDark: Boolean get() = surface.luminance() < 0.5f

/** Tile colours the user can pick. All of them are dark enough for a white letter. */
val TileColors = listOf(
    "Blue" to Primary,
    "Purple" to Color(0xFF6E3FF3),
    "Pink" to Color(0xFFC2185B),
    "Red" to Color(0xFFC62828),
    "Orange" to Color(0xFFB8500B),
    "Green" to Color(0xFF2E7D32),
    "Teal" to Color(0xFF00796B),
    "Sky" to Color(0xFF0277A8),
    "Brown" to Color(0xFF6D4C41),
    "Grey" to Color(0xFF546067),
)

/** One pair per page of the first-start tour. All are dark enough for white text. */
val TourGradients = listOf(
    Primary to Color(0xFF6E3FF3),
    Color(0xFF6E3FF3) to Color(0xFFC2185B),
    Color(0xFF00796B) to Color(0xFF0277A8),
    Color(0xFFC2185B) to Color(0xFFB8500B),
)

/** Ambient occlusion shadow: on_surface at 6%, never black (DESIGN.md section 4). */
val AmbientShadow = OnSurface.copy(alpha = 0.06f)

/**
 * Categorical ramp for the spend breakdown, tuned around [Primary] so the chart
 * belongs to the system instead of the stock Material palette.
 */
val CategoryEntertainment = Primary
val CategorySoftware = Color(0xFF6E3FF3)
val CategoryUtilities = Color(0xFF0090B4)
val CategoryMisc = ErrorRed
