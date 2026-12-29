package lk.senevilabs.subztrack.features.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.OnSurface
import lk.senevilabs.subztrack.ui.theme.OnSurfaceVariant
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import lk.senevilabs.subztrack.ui.theme.TourGradients

private const val MaxNameLength = 30

private class TourPage(val title: String, val text: String)

private val Pages = listOf(
    TourPage(
        "Every subscription in one place",
        "Add what you pay for and see what it really costs you each month.",
    ),
    TourPage(
        "Never be surprised by a payment",
        "The calendar shows what is due next, and a reminder can reach you the day before.",
    ),
    TourPage(
        "Watch your loans shrink",
        "Mark payments as paid, and see how a little extra could end a loan sooner.",
    ),
    TourPage(
        "What should we call you?",
        "Just a name, so we can say hello. No email, no password, and it stays on this phone.",
    ),
)

/** The first-start tour. It ends with the only thing the app asks for: a name. */
@Composable
fun OnboardingScreen(initialName: String, onFinish: (String) -> Unit, modifier: Modifier = Modifier) {
    val pager = rememberPagerState { Pages.size }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    var name by rememberSaveable { mutableStateOf(initialName) }
    val isLast = pager.currentPage == Pages.lastIndex
    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }
    val finish = { if (name.isNotBlank()) onFinish(name) }

    BackHandler(enabled = pager.currentPage > 0) { goTo(pager.currentPage - 1) }
    LaunchedEffect(isLast) { if (!isLast) focus.clearFocus() }

    Column(
        modifier = modifier
            .fillMaxSize()
            // Read while drawing, so that swiping blends the colours without recomposing.
            .drawBehind {
                val position = (pager.currentPage + pager.currentPageOffsetFraction)
                    .coerceIn(0f, Pages.lastIndex.toFloat())
                val from = position.toInt()
                val to = (from + 1).coerceAtMost(Pages.lastIndex)
                val (fromTop, fromBottom) = TourGradients[from]
                val (toTop, toBottom) = TourGradients[to]
                drawRect(
                    Brush.linearGradient(
                        listOf(lerp(fromTop, toTop, position - from), lerp(fromBottom, toBottom, position - from)),
                    )
                )
            }
            .safeDrawingPadding()
            .imePadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.CenterEnd) {
            if (!isLast) {
                TextButton(onClick = { goTo(Pages.lastIndex) }) {
                    Text("Skip", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val isShown = pager.currentPage == index
                Box(Modifier.clearAndSetSemantics { }) {
                    when (index) {
                        0 -> SubscriptionsArt(isShown)
                        1 -> CalendarArt(isShown)
                        2 -> LoanArt(isShown)
                        else -> HelloArt(name)
                    }
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    text = Pages[index].title,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = Pages[index].text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                if (index == Pages.lastIndex) {
                    Spacer(Modifier.height(Dimens.SectionGap))
                    NameField(name, onChange = { name = it.take(MaxNameLength) }, onDone = finish)
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = Dimens.SectionGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PageDots(pager.currentPage)
            Spacer(Modifier.height(Dimens.SectionGap))
            TourButton(
                text = if (isLast) "Get started" else "Next",
                enabled = !isLast || name.isNotBlank(),
                onClick = { if (isLast) finish() else goTo(pager.currentPage + 1) },
            )
        }
    }
}

@Composable
private fun NameField(name: String, onChange: (String) -> Unit, onDone: () -> Unit) {
    BasicTextField(
        value = name,
        onValueChange = onChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(color = OnSurface, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(OnSurface),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { field ->
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.White)
                    .padding(18.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (name.isEmpty()) {
                    Text("Your name", style = MaterialTheme.typography.titleLarge, color = OnSurfaceVariant)
                }
                field()
            }
        },
    )
}

@Composable
private fun PageDots(current: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = "Page ${current + 1} of ${Pages.size}"
        },
    ) {
        Pages.indices.forEach { index ->
            val width by animateDpAsState(if (index == current) 28.dp else 8.dp, label = "dot")
            Box(
                Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (index == current) 1f else 0.45f)),
            )
        }
    }
}

@Composable
private fun TourButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Color.White.copy(alpha = if (enabled) 1f else 0.5f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = OnSurface)
    }
}

@Preview
@Composable
private fun PreviewOnboarding() {
    SubzTrackTheme { OnboardingScreen(initialName = "", onFinish = {}) }
}
