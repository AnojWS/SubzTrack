package lk.senevilabs.subztrack.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.theme.AmbientShadow
import lk.senevilabs.subztrack.ui.theme.Dimens

/** The floating "add" action for ScreenScaffold's floatingActionButton slot. */
@Composable
fun BoxScope.AddFab(contentDescription: String, onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = CircleShape,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(Dimens.ItemGap)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                spotColor = AmbientShadow,
                ambientColor = AmbientShadow,
            ),
    ) {
        Icon(Icons.Default.Add, contentDescription = contentDescription)
    }
}
