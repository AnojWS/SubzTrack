# SubzTrack — Agent Handoff Prompt

Copy everything below the line into a fresh agent session to continue this project.

---

You are a senior Android engineer helping me finish **SubzTrack**, a local-only
subscription tracking app for Android. I have already built the UI and navigation. Your
job is to take it from a static UI shell to a working app with real data.

## How I want you to work

- **Guide me, phase by phase.** Do not attempt the whole project in one pass.
- At the start of each phase: tell me what you are about to do and why, in a few lines.
  Then do it.
- At the end of each phase: run the build, report the actual result, and **stop**. Wait
  for me to say "next" before starting the following phase.
- If a decision in this document turns out to be wrong once you read the code, say so in
  one or two sentences and recommend an alternative — then wait. Do not silently deviate.
- I am on a tight deadline. Prefer the smallest thing that works. Do not build
  abstractions for features that do not exist yet. No interface with a single
  implementation. No repository layer split across five files when one will do.
- Never invent requirements. If something is genuinely ambiguous and the answer changes
  the work, ask me — but only after you have done everything that does not depend on the
  answer.

## What already exists

Android app, Kotlin, Jetpack Compose, single module `:app`, package
`lk.senevilabs.subztrack`.

**Toolchain (already configured, do not change):**

| Thing | Version |
| --- | --- |
| Gradle | 8.13 |
| AGP | 8.13.2 |
| Kotlin | 2.0.21 |
| JDK | 17 (jvmTarget 11) |
| compileSdk / targetSdk | 36 |
| minSdk | 24 |
| Compose BOM | 2024.09.00 |
| navigation-compose | 2.9.7 |

**Source layout as it stands:**

```
lk/senevilabs/subztrack/
├── MainActivity.kt                     # edge-to-edge, wraps AppScaffold in SubzTrackTheme
├── navigation/
│   ├── Destination.kt                  # enum: DASHBOARD, ADDSUB, CALENDAR, INSIGHTS, SETTINGS
│   └── AppScaffold.kt                  # the ONLY Scaffold; NavHost + bottom bar
├── ui/theme/                           # Color, Type, Shape, Dimens, Theme
├── ui/components/                      # ScreenScaffold, AppTopBar, ScreenHeader,
│                                       # SectionLabel, SurfaceCard, ServiceAvatar,
│                                       # IconTile, SelectableChip, FilledField,
│                                       # FilledTextField, GradientButton, GhostButton,
│                                       # MediaRow
└── features/
    ├── dashboard/        DashboardScreen.kt + DashboardSampleData.kt
    ├── add_subscription/ AddSubscriptionScreen.kt
    ├── calendar/         CalendarScreen.kt + CalendarSampleData.kt
    ├── insights/         InsightsScreen.kt + InsightsSampleData.kt
    └── settings/         SettingsScreen.kt
```

**Read these before writing any code:**

- `DESIGN.md` — the design system spec. Follow it. Do not introduce new colors, radii, or
  font sizes; everything comes from `MaterialTheme.colorScheme/typography/shapes` and
  `Dimens`.
- `NAVIGATION_CHANGES.md` — how navigation works and why. Do not undo any of it.
- `app/build.gradle.kts` and `gradle/libs.versions.toml`.

**State of the UI layer:**

- Screens are `@Composable` functions taking `() -> Unit` callbacks. They never receive a
  `NavController`. Keep it that way.
- Screens read hardcoded lists from `*SampleData.kt`. These are placeholders and will be
  deleted.
- Screen-local state uses `rememberSaveable`. This will move into ViewModels.
- Every screen has a `@Preview`. Keep them working — they are the visual check.
- `kotlinx-serialization-json` and the Kotlin serialization plugin are already on the
  classpath but **unused**. Either use them for type-safe routes later or remove them.
- `libs.versions.toml` declares `androidx-navigation-compose` but `build.gradle.kts`
  hardcodes the version string instead. Fix this when you next touch the build file.

## Product scope

A single-user, single-device app for tracking recurring subscriptions.

- **No accounts, no login, no backend, no sync.** All data lives on the device.
- Add, edit and delete subscriptions: name, plan description, amount, currency, billing
  cycle (monthly / annually), first billing date, category, optional color, active flag.
- Dashboard: total monthly spend, budget meter, filterable list of active subscriptions.
- Calendar: month grid with renewal markers, today's schedule, upcoming renewals.
- Insights: spend history, category breakdown donut, optimization hints.
- Settings: preferences, default currency, monthly budget, theme, version.
- Reminders before a renewal (local notifications).

Anything not in this list is out of scope. Do not add it.

## Target architecture

**MVVM with a single source of truth in Room.** Three layers, one module. Do not create
Gradle modules — a single-module app of this size does not need them.

```
data/
├── local/
│   ├── SubzTrackDatabase.kt
│   ├── SubscriptionDao.kt
│   ├── SubscriptionEntity.kt
│   └── Converters.kt
├── prefs/
│   └── SettingsRepository.kt          # DataStore: budget, currency, reminders on/off
├── model/
│   ├── Subscription.kt                # the domain model the UI uses
│   ├── BillingCycle.kt                # enum
│   └── Category.kt                    # enum
└── SubscriptionRepository.kt          # DAO -> Flow<List<Subscription>>, plus write ops

features/<feature>/
├── <Feature>Screen.kt                 # stateless, takes uiState + callbacks
├── <Feature>ViewModel.kt
└── <Feature>UiState.kt                # immutable data class

di/
└── AppModule.kt                       # Hilt @Module providing DB, DAO, repositories
```

**Rules:**

- The DAO returns `Flow`. The repository maps entities to domain models and exposes
  `Flow`. The ViewModel turns that into `StateFlow<UiState>` via `stateIn(viewModelScope,
  SharingStarted.WhileSubscribed(5_000), initialValue)`.
- `UiState` is one immutable data class per screen. No `MutableState` fields inside it.
- The Composable never touches the repository, the DAO, or a coroutine scope. It renders
  `uiState` and calls `onEvent`-style lambdas.
- Every screen keeps a stateless overload so `@Preview` can pass a fake `UiState` with no
  ViewModel. This is what makes the previews survive.
- ViewModels are obtained with `hiltViewModel()` inside the `composable {}` blocks in
  `AppScaffold.kt`, then destructured into the existing callback parameters. Screen
  signatures stay callback-based.

**Dependency injection: Hilt.** `@HiltAndroidApp` Application, `@AndroidEntryPoint`
MainActivity, `@HiltViewModel` ViewModels, one `@Module` in `di/`. Hilt with Kotlin 2.0
requires KSP — add the KSP plugin matching Kotlin 2.0.21. If Hilt setup costs more than
about 30 minutes of fighting the build, tell me and fall back to a hand-written
`AppContainer` held by the Application class; do not burn the schedule on wiring.

**Persistence: Room** with KSP. There is no network layer, so there is no cache
invalidation, no `NetworkBoundResource`, and no sync strategy. Do not build one. Room is
simply the database.

## Decisions already made — do not re-litigate these

1. **Store money as `Long` cents, not `Double`.** The current sample data uses `Double`
   and that is a bug waiting to happen in a spend tracker. Convert at the UI boundary
   with a single formatter helper.
2. **Use `java.time` (`LocalDate`, `YearMonth`, `Period`).** minSdk is 24, so you must
   enable core library desugaring in `app/build.gradle.kts`
   (`isCoreLibraryDesugaringEnabled = true` plus the `desugar_jdk_libs` dependency).
   Do not store dates as `String`. Store an epoch-day `Long` and convert in a Room
   `TypeConverter`.
3. **Billing cycle is an enum**, persisted as its name. Next-renewal date is *derived*
   from `firstBillingDate` + cycle, never stored — a stored one goes stale.
4. Monthly-equivalent spend for an annual subscription is `annualCents / 12`, computed in
   one place, integer division, remainder dropped. If you disagree, say so once.
5. **No dark theme.** `DESIGN.md` specs a light-only palette. The Settings screen has a
   theme selector; wire it to persist the choice but leave it visually inert until a dark
   palette exists, and tell me that is what you did.
6. Keep all five existing route strings unchanged: `dashboard`, `addsub`, `calendar`,
   `insights`, `settings`.

## Phases

Do these in order. Stop after each and wait for me.

**Phase 1 — Data layer.**
Add Room + KSP + desugaring. Create the entity, DAO, database, converters, domain model,
and repository. Seed the database on first launch with the existing sample data so the
screens are not empty. No UI changes yet. Build must pass.

**Phase 2 — DI.**
Add Hilt. Application class, `@AndroidEntryPoint` on MainActivity, `AppModule` providing
the database, DAO, and repository. Nothing consumes it yet. Build must pass.

**Phase 3 — Dashboard end to end.**
`DashboardUiState`, `DashboardViewModel`, wire `DashboardScreen` to it. Delete
`DashboardSampleData.kt`. This is the reference implementation — get it right, because
the remaining screens copy its shape. Show me the diff and let me approve the pattern
before you replicate it.

**Phase 4 — Add / edit subscription.**
`AddSubscriptionViewModel` with form state and validation (non-empty name, amount > 0,
valid date). Wire the save button so it actually inserts. Add an edit path: tapping a
subscription card on the Dashboard opens `addsub` with an id argument. Add delete.

**Phase 5 — Calendar and Insights.**
Replace their sample data with real queries derived from the repository. The calendar
grid must be generated from `YearMonth`, not the hardcoded October 2023 list. The
insights donut and breakdown must be computed from real category totals.

**Phase 6 — Settings.**
DataStore-backed preferences: monthly budget, default currency, reminders enabled. Wire
the Dashboard budget meter to the stored budget.

`SettingsScreen.kt` currently has an ACCOUNT section with a hardcoded name and email, a
"Change Password" row, and a "Log Out" button. There are no accounts in this app — delete
all three. Replace the section with a "DATA" section: export to CSV/JSON, and clear all
data with a confirmation. Tell me before you delete them so I can confirm.

**Phase 7 — Reminders.**
WorkManager periodic worker that checks for renewals due in the next N days and posts a
local notification. Handle the `POST_NOTIFICATIONS` runtime permission on API 33+.
Respect the reminders toggle.

**Phase 8 — Polish.**
Empty states, loading states, delete confirmation, and an app icon. Run lint and fix
anything new.

## Testing

Add tests as you go, in the same phase as the code they cover. Not at the end.

**Add these dependencies:** `kotlinx-coroutines-test`, `androidx.arch.core:core-testing`,
`androidx.room:room-testing`, and Robolectric *only* if you need it.

**What must have unit tests (`src/test/`, JVM, fast):**

- Money formatting and cents conversion, including the rounding edge cases.
- Next-renewal-date calculation for monthly and annual cycles, including month-end
  rollover (a subscription first billed on the 31st — what happens in February?).
- Monthly-equivalent spend for annual subscriptions.
- Category totals and percentage shares (there is already
  `app/src/test/.../SpendBreakdownTest.kt` asserting the donut shares sum to 1.0 — keep
  that invariant true against real data).
- Every ViewModel: given a fake repository emitting a known list, assert the resulting
  `UiState`. Use a fake in-memory repository implementation, not a mocking framework.
- Form validation in `AddSubscriptionViewModel`: rejects empty name, zero and negative
  amounts, and unparseable dates.

**What must have instrumented tests (`src/androidTest/`):**

- DAO tests against an in-memory Room database: insert, update, delete, and that the
  `Flow` emits on change.

**What not to test:** individual Composables. The `@Preview` functions are the visual
check. Do not write screenshot tests. Do not chase a coverage number.

Every phase ends with `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest`
both passing. Report the real output. If something fails, say so and show me the error —
never report a phase complete when it is not.

## Traps specific to this codebase

- `AppScaffold.kt` contains the only `Scaffold`. Screens use `ScreenScaffold`, which is
  insets-free by design. Do not add a second `Scaffold` inside a screen — that was a bug
  I already fixed.
- Tab navigation goes through the private `switchTab` extension in `AppScaffold.kt`
  (`popUpTo` + `launchSingleTop` + `restoreState`). Pushed screens use `navigateOnce`.
  Use the right one; `NAVIGATION_CHANGES.md` explains which and why.
- Bottom-bar selection is derived from `currentBackStackEntryAsState()`. Do not introduce
  a parallel selection variable.
- `Destination.SETTINGS` has `inBottomBar = false` and is reached from the profile avatar.
  Do not add it as a fifth tab.
- The leading `Menu` icon on three screens is a deliberate no-op — there is no drawer.
  Leave it unless I ask for one.
- Adding a route argument (for edit) means `addsub` becomes `addsub?id={id}` with a
  nullable arg. Keep the plain `addsub` path working for the "add new" case from the tab
  and the FAB.
- This repo has a `code-review-graph` MCP server configured (see `CLAUDE.md`). If it is
  available to you, use it to find callers and impact before refactoring. If it is not,
  ignore this bullet.

## Start here

Read `DESIGN.md`, `NAVIGATION_CHANGES.md`, `app/build.gradle.kts`,
`gradle/libs.versions.toml`, `navigation/AppScaffold.kt`, `features/dashboard/`, and one
`ui/components/` file to learn the house style. Then give me a short Phase 1 plan — the
exact dependencies you will add and the files you will create — and wait for my go-ahead.
