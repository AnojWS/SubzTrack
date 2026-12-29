package lk.senevilabs.subztrack.features.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import lk.senevilabs.subztrack.data.model.initialOf
import lk.senevilabs.subztrack.ui.components.AppIcons
import lk.senevilabs.subztrack.ui.theme.OnSurface
import lk.senevilabs.subztrack.ui.theme.OnSurfaceVariant
import lk.senevilabs.subztrack.ui.theme.TileColors
import lk.senevilabs.subztrack.ui.theme.TourGradients

// Animated values are read inside graphicsLayer and Canvas wherever possible: that redraws
// a frame without recomposing it, which is what keeps this smooth on slow phones.

private val ArtSize = 260.dp

/** Tiles circling a wallet. */
@Composable
internal fun SubscriptionsArt(isShown: Boolean) {
    val turn = loop(from = 0f, to = 2 * PI.toFloat(), millis = 24_000, mode = RepeatMode.Restart)
    val pulse = loop(from = 1f, to = 1.08f, millis = 1_400)
    val tiles = listOf("🎬", "🎵", "🎮", "📱", "💪", "📚")

    Box(Modifier.size(ArtSize), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                }
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AppIcons.Wallet, contentDescription = null, tint = TourGradients[0].first, modifier = Modifier.size(44.dp))
        }
        tiles.forEachIndexed { index, emoji ->
            val pop = popIn(isShown, index)
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val angle = turn.value + index * 2 * PI.toFloat() / tiles.size
                        val radius = 100.dp.toPx() * pop.value
                        translationX = cos(angle) * radius
                        translationY = sin(angle) * radius
                        scaleX = pop.value
                        scaleY = pop.value
                    }
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

/** A month whose payment days light up, and a swinging bell. */
@Composable
internal fun CalendarArt(isShown: Boolean) {
    val swing = loop(from = -14f, to = 14f, millis = 500)
    val paymentDays = listOf(3, 8, 12, 17, 22, 26)

    Box(Modifier.size(ArtSize), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .background(Color.White)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(4) { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(7) { weekday ->
                        val order = paymentDays.indexOf(week * 7 + weekday)
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(OnSurface.copy(alpha = 0.10f)),
                        ) {
                            if (order >= 0) {
                                val pop = popIn(isShown, order)
                                Box(
                                    Modifier
                                        .matchParentSize()
                                        .graphicsLayer {
                                            scaleX = pop.value
                                            scaleY = pop.value
                                        }
                                        .clip(CircleShape)
                                        .background(TileColors[order].second),
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = "🔔",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .graphicsLayer {
                    rotationZ = swing.value
                    transformOrigin = TransformOrigin(0.5f, 0f)
                },
        )
    }
}

/** A loan being paid off, with the things loans pay for floating around it. */
@Composable
internal fun LoanArt(isShown: Boolean) {
    val paid by animateFloatAsState(
        targetValue = if (isShown) 0.75f else 0f,
        animationSpec = tween(1_800, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "paid",
    )
    Box(Modifier.size(ArtSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(190.dp)) {
            val width = 24.dp.toPx()
            val topLeft = Offset(width / 2, width / 2)
            val arc = Size(size.width - width, size.height - width)
            drawArc(Color.White.copy(alpha = 0.25f), 0f, 360f, false, topLeft, arc, style = Stroke(width))
            if (paid > 0f) {
                drawArc(
                    Color.White, -90f, 360f * paid, false, topLeft, arc,
                    style = Stroke(width, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(paid * 100).roundToInt()}%", style = MaterialTheme.typography.displayMedium, color = Color.White)
            Text("paid off", style = MaterialTheme.typography.bodyMedium, color = Color.White)
        }
        FloatingEmoji("🚗", Alignment.TopStart, millis = 1_700)
        FloatingEmoji("🏠", Alignment.TopEnd, millis = 2_100)
        FloatingEmoji("🎓", Alignment.BottomEnd, millis = 1_900)
    }
}

@Composable
private fun BoxScope.FloatingEmoji(emoji: String, alignment: Alignment, millis: Int) {
    val lift = loop(from = -6f, to = 6f, millis = millis)
    Text(
        text = emoji,
        style = MaterialTheme.typography.displayMedium,
        modifier = Modifier
            .align(alignment)
            .graphicsLayer { translationY = lift.value.dp.toPx() },
    )
}

/** The user's initial appears as they type. */
@Composable
internal fun HelloArt(name: String, size: Dp = 128.dp) {
    val wave = loop(from = -12f, to = 18f, millis = 450)
    Box(Modifier.size(size + 32.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initialOf(name).ifEmpty { "?" },
                style = MaterialTheme.typography.displayLarge,
                color = if (name.isBlank()) OnSurfaceVariant else TourGradients.last().first,
            )
        }
        Text(
            text = "👋",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .graphicsLayer {
                    rotationZ = wave.value
                    transformOrigin = TransformOrigin(0.7f, 0.9f)
                },
        )
    }
}

@Composable
private fun loop(from: Float, to: Float, millis: Int, mode: RepeatMode = RepeatMode.Reverse): State<Float> =
    rememberInfiniteTransition(label = "loop").animateFloat(
        initialValue = from,
        targetValue = to,
        animationSpec = infiniteRepeatable(
            tween(millis, easing = if (mode == RepeatMode.Restart) LinearEasing else FastOutSlowInEasing),
            mode,
        ),
        label = "loop",
    )

/** Grows from nothing with a small bounce, later items being slower to arrive. */
@Composable
private fun popIn(isShown: Boolean, order: Int): State<Float> = animateFloatAsState(
    targetValue = if (isShown) 1f else 0f,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow / (1 + order * 0.5f),
    ),
    label = "pop",
)
