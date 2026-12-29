package lk.senevilabs.subztrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.ui.theme.GradientEnd
import lk.senevilabs.subztrack.ui.theme.OnPrimary
import lk.senevilabs.subztrack.ui.theme.Primary

private val ButtonVerticalPadding = 18.dp

/** Primary CTA: the signature primary-to-primaryContainer gradient (DESIGN.md section 2). */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(Brush.linearGradient(listOf(Primary, GradientEnd)))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = ButtonVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = OnPrimary, // the gradient is the same in both themes
        )
    }
}

/** Secondary action: no fill, ghost border, primary text (DESIGN.md section 5). */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .border(
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = MaterialTheme.shapes.small,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = ButtonVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
