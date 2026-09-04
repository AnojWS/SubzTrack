# Step 5 — Navigation Fixes

Full account of the navigation-behaviour changes made after the design-system refactor
(Steps 1–4). Steps 1–4 were deliberately behaviour-preserving; everything in this
document *changes what the app does* at runtime.

**Files touched:** `navigation/Destination.kt` (new), `navigation/AppScaffold.kt` (new,
replaces `features/navigation/Navigation.kt`), plus the screen signatures that now accept
navigation callbacks.

**Route strings are unchanged.** `dashboard`, `addsub`, `calendar`, `insights` are
byte-identical to before. One route was added: `settings`.

---

## 1. Tab selection is derived from the back stack

### Before

```kotlin
var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

NavigationBarItem(
    selected = selectedDestination == index,
    onClick = {
        navController.navigate(route = destination.route)
        selectedDestination = index          // <-- second source of truth
    },
    ...
)
```

### After

```kotlin
val currentEntry by navController.currentBackStackEntryAsState()
val currentRoute = currentEntry?.destination?.route

NavigationBarItem(
    selected = currentRoute == destination.route,
    onClick = { navController.switchTab(destination) },
    ...
)
```

### What was wrong

There were two sources of truth for "which tab am I on": the NavController's back stack,
and a separate `mutableIntStateOf`. They were only kept in sync inside `onClick`, so any
navigation that did *not* go through a tab tap desynchronised them.

Concretely, the reproducible bug: open Dashboard → tap Calendar → press the system back
button. The NavHost pops back to Dashboard and shows the Dashboard content, but
`selectedDestination` was never updated, so the bottom bar keeps Calendar highlighted.
The user is looking at Dashboard with Calendar lit up.

The same desync happened on process death restore, and would have happened on any
programmatic navigation added later.

### What changed for the user

- System back / predictive back now moves the highlight correctly.
- The highlight is correct for *any* navigation, including the new ones added below,
  with no extra bookkeeping at each call site.

### Why this approach

`currentBackStackEntryAsState()` is the NavController's own observable state. Deriving
from it makes the desync unrepresentable, rather than something every future `navigate()`
call has to remember to fix up. The parallel `mutableIntStateOf` is gone entirely — this
is a deletion, not an addition.

### Note on comparison

`selected` compares `route` strings rather than enum ordinals. That is what makes it
possible for a non-tab destination (`settings`) to be current without any tab appearing
selected — with ordinals, an out-of-range index would have to be invented.

---

## 2. Tab switching no longer grows the back stack

### Before

```kotlin
navController.navigate(route = destination.route)
```

### After

```kotlin
private fun NavHostController.switchTab(destination: Destination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
```

### What was wrong

A bare `navigate()` pushes a new entry every single time. Tapping
Dashboard → Calendar → Dashboard → Calendar built a four-entry back stack. Tapping the
same tab five times in a row built five identical entries.

The user-visible consequence: to leave the app with the back button you had to press it
once per tap you had ever made. There was no bound on this. It also leaked memory — every
entry retains its own `ViewModelStore` and saved state.

### What each option does

| Option | Effect |
| --- | --- |
| `popUpTo(startDestination) { saveState = true }` | Pops back to Dashboard before pushing, so the stack never holds more than start + current. `saveState` snapshots the popped tab's state instead of discarding it. |
| `launchSingleTop = true` | Re-tapping the current tab reuses the existing entry instead of stacking a duplicate. |
| `restoreState = true` | When you return to a tab, its previously saved state is restored. |

### What changed for the user

- Back from any tab goes to Dashboard; back from Dashboard exits the app. That is the
  standard Android bottom-navigation contract.
- Scroll position and in-screen state now survive a tab switch. Previously, switching to
  Insights and back re-created Dashboard from scratch, resetting its scroll position and
  its "All / Streaming / Work" filter chip.

The state that survives is the state held in `rememberSaveable`. During Step 3 the screen
state was moved from `remember` to `rememberSaveable` (the filter chip, the reminders
toggle, the billing cycle, the form fields, the theme selector), so this restoration
actually has something to restore. With plain `remember` the flag would have been inert.

### Trade-off worth knowing

`popUpTo(startDestination)` means back from a tab does **not** retrace your tab history —
it jumps straight to Dashboard. This is intentional and matches the platform convention
(and Google's own navigation samples). If you would rather have back retrace the visited
tabs, remove the `popUpTo` block; the stack will then grow, but `launchSingleTop` will at
least stop consecutive duplicates.

---

## 3. Settings is reachable

### Before

`Settings.kt` was 445 lines of finished UI with **no route and no entry point**. It was
not in the `Destination` enum, not in the `NavHost`, and not referenced from any screen.
The code graph confirmed this independently: the `settings-card` community had zero edges
to `navigation-app`, while every other feature screen had exactly one.

It was dead code that no user could ever see.

### After

`Destination` gained a fifth entry and an `inBottomBar` flag:

```kotlin
enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String,
    val inBottomBar: Boolean = true,
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Info, "Dashboard"),
    ADDSUB("addsub", "AddSub", Icons.Default.Add, "Add Subscription"),
    CALENDAR("calendar", "Calendar", Icons.Default.DateRange, "Calendar"),
    INSIGHTS("insights", "Insights", Icons.Default.CheckCircle, "Insights"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings", inBottomBar = false),
    ;

    companion object {
        val START = DASHBOARD
        val bottomBarEntries = entries.filter { it.inBottomBar }
    }
}
```

The bottom bar iterates `bottomBarEntries`, so it still renders exactly four tabs. The
`NavHost` iterates all entries, so Settings gets a real route.

### Why not a fifth tab

The mockups (`dashboard.png`, `calendar.png`, `insight.png`, `add_subscription.png`) all
show a four-item bar, and Material guidance caps bottom navigation at five items with
three-to-five as the comfortable range. Adding Settings as a tab would have changed the
approved visual design, which was outside the scope you approved.

### The entry point: the profile avatar

Every screen's top bar already had a profile avatar that did nothing. It is now the
Settings entry:

```kotlin
val openSettings = { navController.navigateOnce(Destination.SETTINGS) }

composable(Destination.CALENDAR.route) {
    CalendarScreen(onOpenProfile = openSettings)
}
```

```kotlin
private fun NavHostController.navigateOnce(destination: Destination) {
    navigate(destination.route) { launchSingleTop = true }
}
```

Settings uses `navigateOnce`, **not** `switchTab`. It is a pushed detail screen, not a
tab: it should sit on top of wherever you were, and its back arrow should return you
there. `launchSingleTop` guards against a double-tap on the avatar stacking two copies.

`SettingsScreen` receives `onBack = { navController.popBackStack() }` and wires it to the
top bar's back arrow. Its own profile avatar is a no-op — you are already there.

### The menu icon

The leading `Icons.Default.Menu` on Dashboard, Calendar and Insights is still a no-op,
with a comment saying so. There is no navigation drawer in this codebase and building one
was not in scope. It is a placeholder, now an explicit one rather than an empty lambda.

---

## 4. The Dashboard FAB navigates

### Before

```kotlin
FloatingActionButton(
    onClick = { /* TODO: Implement Add Navigation */ },
    ...
)
```

The primary call-to-action on the app's main screen did nothing. It *could not* do
anything: `Dashboard()` took no parameters and had no access to the `NavController`.

### After

```kotlin
@Composable
fun DashboardScreen(
    onAddSubscription: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddSubscription, ...)
        },
    ) { ... }
}
```

```kotlin
composable(Destination.DASHBOARD.route) {
    DashboardScreen(
        onAddSubscription = { navController.switchTab(Destination.ADDSUB) },
        onOpenProfile = openSettings,
    )
}
```

### Why callbacks instead of passing the NavController

Screens take `() -> Unit` callbacks; they never receive the `NavController`. This keeps
the navigation graph as the single place that knows how screens connect, and it keeps
every screen previewable and testable without a NavController — which is exactly what the
`@Preview` functions now do (`DashboardScreen(onAddSubscription = {}, onOpenProfile = {})`).
This was the coupling problem identified in the Phase 1 audit; the callbacks are the fix.

### Why `switchTab` and not `navigateOnce`

Add Subscription is also a bottom-bar tab. Reaching it via the FAB must land on the same
back-stack entry as reaching it via the tab, otherwise the two paths produce different
back behaviour and the tab highlight would disagree with the content. Using `switchTab`
for both means the bar correctly highlights "AddSub" whichever way you got there.

---

## Resulting navigation map

```
                    ┌──────────────────────────────────────┐
                    │  bottom bar (switchTab)              │
                    │                                      │
  dashboard ◄───────┼──► addsub ◄──► calendar ◄──► insights│
      │             └──────────────────────────────────────┘
      │  FAB (switchTab)                    │
      └────────────► addsub                 │
                                            │
  any screen ──── profile avatar ──────► settings
       ▲          (navigateOnce)             │
       └───────────── back arrow ────────────┘
                     (popBackStack)
```

| Route | Screen | Entered by | Leaves via |
| --- | --- | --- | --- |
| `dashboard` | `DashboardScreen` | start destination, tab | system back exits app |
| `addsub` | `AddSubscriptionScreen` | tab, Dashboard FAB | tab, back arrow, system back |
| `calendar` | `CalendarScreen` | tab | tab, system back |
| `insights` | `InsightsScreen` | tab | tab, system back |
| `settings` | `SettingsScreen` | profile avatar on any screen | back arrow, system back |

---

## Verification

- `./gradlew :app:assembleDebug` — BUILD SUCCESSFUL, zero Kotlin warnings.
- `./gradlew :app:lintDebug` — no new issues; the remaining findings are pre-existing
  dependency-version and unused-resource warnings.
- `./gradlew :app:testDebugUnitTest` — passing.

The navigation behaviour itself is **not** covered by an automated test. Verifying it
needs `androidx.navigation:navigation-testing` plus an instrumented test on a device or
emulator, neither of which is set up in this project. The four behaviours to check by
hand on a device:

1. Tab to Calendar, press system back → Dashboard content **and** Dashboard tab highlighted.
2. Tap between tabs ten times, then press back once → app exits.
3. Scroll Dashboard down, switch to Insights, switch back → scroll position preserved.
4. Tap the profile avatar on any screen → Settings opens; back arrow returns to that screen.

---

## Known gaps

- **The menu icon does nothing.** No drawer exists. Either build one or replace the icon.
- **No deep links.** Routes are plain strings with no arguments. When subscription detail
  screens arrive, consider moving to type-safe routes — `kotlinx-serialization` and the
  Kotlin serialization plugin are already on the classpath in `app/build.gradle.kts`,
  apparently added for exactly this, but unused so far.
- **Back from `addsub`** reached via the tab pops to Dashboard rather than to the tab you
  came from. That is the `popUpTo` trade-off described in section 2, not a separate bug.
- **No navigation test coverage.** See above.
