package lk.senevilabs.subztrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.KnownService
import lk.senevilabs.subztrack.data.model.ServiceCatalog
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.initialOf
import lk.senevilabs.subztrack.ui.theme.OnSurface
import lk.senevilabs.subztrack.ui.theme.isDark

@Composable
fun SubscriptionAvatar(subscription: Subscription, modifier: Modifier = Modifier, size: Dp = 44.dp) =
    ServiceAvatar(
        name = subscription.name,
        modifier = modifier,
        badge = subscription.badge,
        colorArgb = subscription.colorArgb,
        category = subscription.category,
        size = size,
    )

/**
 * Tile for a service. The user's own letters come first, then the logo when the name is
 * one we know, then the initial. The user's colour wins over the brand's.
 */
@Composable
fun ServiceAvatar(
    name: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    colorArgb: Int? = null,
    category: Category? = null,
    size: Dp = 44.dp,
) {
    val service = remember(name) { ServiceCatalog.find(name) }
    val color = colorArgb?.let { Color(it) }
        ?: service?.let { Color(it.color) }
        ?: category?.color
        ?: MaterialTheme.colorScheme.primary
    val logo = service?.takeIf { badge == null }?.logo()
    val isEmpty = name.isBlank() && badge == null
    val tile = when {
        // Nothing to show yet on a new form.
        isEmpty -> MaterialTheme.colorScheme.surfaceContainerHigh
        // A black tile would vanish on a dark card.
        MaterialTheme.colorScheme.isDark && color.luminance() < 0.03f ->
            MaterialTheme.colorScheme.surfaceContainerHighest
        else -> color
    }
    val content = if (tile.luminance() > 0.45f) OnSurface else Color.White

    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .background(tile),
        contentAlignment = Alignment.Center,
    ) {
        if (logo != null) {
            Icon(logo, contentDescription = null, tint = content, modifier = Modifier.size(size * 0.55f))
        } else {
            val text = if (isEmpty) "?" else badge ?: initialOf(name)
            Text(
                text = text,
                color = content,
                maxLines = 1,
                style = if (text.length > 1) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
            )
        }
    }
}

// Parsing a path is slow enough to notice while scrolling, so each is done once. Only the
// main thread composes, and there are about a hundred logos at most.
private val Logos = HashMap<String, ImageVector>()

private fun KnownService.logo(): ImageVector? = logoPath?.let { path ->
    Logos.getOrPut(name) {
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black)).build()
    }
}

/** The same tile shape, carrying an icon on a tinted background. */
@Composable
fun IconTile(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = tint)
    }
}
