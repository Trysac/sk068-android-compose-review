# Rules

The analyzer is textual: comments, strings and imports are blanked, then brackets are matched. It never
resolves types, so every rule is a heuristic and can miss or over-report. Review each finding in context.

## SK068-R01

**What:** `mutableStateOf` (and the `mutableIntStateOf`, `mutableStateListOf` family) inside a composable
body without `remember`.
**Why:** the state is recreated on every recomposition and resets.
**Fix:** `remember { mutableStateOf(...) }`, `rememberSaveable`, or hoist the state to the caller.
**Caveat:* `remember` is looked up in the 160 characters before the call.

## SK068-R02

**What:** a `List`, `Map`, `Set`, `Collection` (or `Mutable` variant) parameter of a composable without `@Immutable` or `@Stable`.
**Why:** these interfaces are unstable for the compiler, so the composable cannot be skipped.
**Fix:** `ImmutableList` from kotlinx.collections.immutable, or an `@Immutable` wrapper class.
**Caveat:** a strong-skipping build configuration makes this less important.

## SK068-R03

**What:** `items(...)` or `itemsIndexed(...)` inside `LazyColumn`, `LazyRow` or a lazy grid, without a `key =` argument.
**Why:** without a key, item state follows the position and animations break on reordering.
**Fix:** `items(list, key = { it.id })`.
**Caveat:** only the call arguments are searched for `key`.

## SK068-R04

**What:** any use of `collectAsState`.
**Why:** it keeps collecting while the app is in the background.
**Fix:** `collectAsStateWithLifecycle()` from lifecycle-runtime-compose.
**Caveat:** applies to the whole file, also outside composables.

## SK068-R05

**What:** `launch`, `async`, `runBlocking` or a network call (`.newCall`, `.enqueue`, `.execute`, `.openConnection`) directly in a composable body.
**Why:** it runs on every recomposition.
**Fix:** `LaunchedEffect(key) { ... }`, an event handler, or the ViewModel.
**Caveat:** only statements outside any nested lambda or call are checked; calls inside `Column { ... }` content are missed.

## SK068-R06

**What:** a public composable that returns nothing, has an uppercase name, is not `@Preview` and has no `Modifier` parameter.
**Why:** callers cannot size or position it.
**Fix:** `modifier: Modifier = Modifier`, applied to the root element.
**Caveat:** screens that are navigation destinations may intentionally omit it.

## SK068-R07

**What:** `Image(` or `Icon(` without `contentDescription`, or with `contentDescription = null` inside a button, a `clickable` or a similar interactive parent.
**Why:** screen readers cannot announce the element.
**Fix:** a meaningful string; `null` only for decorative elements.
**Caveat:** the interactive parent is detected by name, not by type.

## SK068-R08

**What:** `clickable` or `combinedClickable` on a modifier chain that sets `size`, `width` or `height` below 48.dp without `minimumInteractiveComponentSize()`.
**Why:** touch targets under 48.dp are hard to hit.
**Fix:** `.minimumInteractiveComponentSize()` before `clickable`, or a size of at least 48.dp.
**Caveat:** only literal `N.dp` sizes in the same chain are seen.
