package lk.senevilabs.subztrack.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Spacing values that repeat across screens. Material 3 has no spacing slot, so this
 * is the one token set we own. Anything used once stays inline at its call site.
 */
object Dimens {
    /** Horizontal page margin. Applied once by ScreenScaffold's contentPadding. */
    val ScreenGutter = 24.dp

    /** Internal padding of a SurfaceCard. */
    val CardPadding = 20.dp

    /** Vertical rhythm between major sections. */
    val SectionGap = 24.dp

    /** Vertical rhythm between sibling list items. */
    val ItemGap = 16.dp
}
