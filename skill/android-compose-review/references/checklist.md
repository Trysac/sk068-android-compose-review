# Compose review checklist

Work through the list per composable. Each item names the rule the scanner uses.

- [ ] **R01** Every `mutableStateOf` in a composable is wrapped in `remember` or `rememberSaveable`, or hoisted.
- [ ] **R02** Parameters are not plain `List`, `Map` or `Set`; use `ImmutableList` or an `@Immutable` holder.
- [ ] **R03** Every `items(...)` in a `LazyColumn` or `LazyRow` passes `key = { it.id }`.
- [ ] **R04** Flows are collected with `collectAsStateWithLifecycle()`.
- [ ] **R05** `launch`, `async` and network calls are not in the composable body; they live in `LaunchedEffect`, event handlers or the ViewModel.
- [ ] **R06** Public composables take `modifier: Modifier = Modifier` and apply it to the root.
- [ ] **R07** Every `Image` and `Icon` has a `contentDescription`; `null` only when decorative.
- [ ] **R08** Clickable elements are at least 48.dp, or use `minimumInteractiveComponentSize()`.

## Manual checks beyond the scanner

- State is owned by the lowest common parent and passed down as values plus callbacks.
- Lambdas that capture unstable values are remembered when passed to lazy items.
- Heavy computation in the body uses `remember(key)` or `derivedStateOf`.
- Touch targets have a visible label or a semantic role for screen readers.
