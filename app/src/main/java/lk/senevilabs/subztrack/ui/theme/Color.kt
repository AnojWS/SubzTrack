package lk.senevilabs.subztrack.ui.theme

import androidx.compose.ui.graphics.Color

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

/** Outline at 15% — the "ghost border" accessibility fallback (DESIGN.md section 4). */
val GhostBorder = OutlineVariant.copy(alpha = 0.15f)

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
