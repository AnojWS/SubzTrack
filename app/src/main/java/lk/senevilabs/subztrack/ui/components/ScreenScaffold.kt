package lk.senevilabs.subztrack.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.theme.Dimens

/**
 * The content shell every screen sits in.
 *
 * There is exactly one Scaffold in the app (AppScaffold) and it already applies the
 * window insets, so this is a plain Box + LazyColumn. The horizontal page gutter is
 * applied once here as contentPadding rather than by every individual item.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        start = Dimens.ScreenGutter,
        end = Dimens.ScreenGutter,
        top = 40.dp, // spacing-12, the "Digital Curator" top margin
        bottom = Dimens.SectionGap,
    ),
    floatingActionButton: (@Composable BoxScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            content = content,
        )
        floatingActionButton?.invoke(this)
    }
}
