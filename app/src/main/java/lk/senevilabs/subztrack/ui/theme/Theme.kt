package lk.senevilabs.subztrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Kinetic Minimalist is a light-only system — DESIGN.md defines no dark palette, and the
 * screens were already hardcoded light. Dynamic color is deliberately off: it was tinting
 * the bottom navigation bar with the user's wallpaper while every screen above it stayed
 * electric blue. Add a darkColorScheme here once a dark palette is specced.
 */
private val KineticColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimary,

    // secondaryContainer carries the subtle blue tint used behind icons and banners.
    secondary = Primary,
    onSecondary = OnPrimary,
    secondaryContainer = PrimaryTint,
    onSecondaryContainer = Primary,

    error = ErrorRed,
    onError = OnPrimary,
    errorContainer = ErrorContainerRed,
    onErrorContainer = ErrorRed,

    background = SurfaceBase,
    onBackground = OnSurface,
    surface = SurfaceBase,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = OnSurfaceVariant,

    // The tonal layering tiers that replace borders and shadows (DESIGN.md section 4).
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = OutlineVariant,
    outlineVariant = OutlineVariant,
)

@Composable
fun SubzTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KineticColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
