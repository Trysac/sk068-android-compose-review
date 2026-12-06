---
name: android-compose-review
description: "Review Jetpack Compose code: recomposition, state hoisting, side effects, lifecycle-aware collection, lazy lists and accessibility. Use on .kt composables and ViewModels. Use when reviewing Jetpack Compose composables and ViewModels in .kt files."
metadata:
  version: "1.0.0"
---

# android-compose-review (Lite)

Review Jetpack Compose sources with a fixed checklist of eight rules and a small awk scanner. The
scanner is line-based and heuristic: it never compiles anything and needs no other tool.

## When to use

- "Review this Compose screen".
- UI that flickers or recomposes without stopping.
- A slow `LazyColumn`.
- A review of a `ViewModel` and its state.

## When NOT to use

- XML View-based Android UI: the rules target Compose.
- Kotlin server code: use kotlin-server.
- Store submission checks: use mobile-store-release-gate.
- iOS or Flutter apps: use swiftui-ios-review or flutter-app-review.
- Runtime performance profiling: use Android Studio profilers or Macrobenchmark; this review is static.

## Agent flow

1. List the composables and ViewModels in the `.kt` files under review.
2. Run the scanner: `sh scripts/scan.sh <file-or-folder>`.
3. Verify every high finding by reading its context; the scanner can over-report.
4. Propose minimal changes (`remember`, `key`, `@Immutable`, hoisting state).
5. Check the accessibility of every interactive element against `references/checklist.md`.
6. Deliver a prioritized report: errors first, then warnings, then info.

## Run the scripts

`sh scripts/scan.sh <path>` prints `file:line: RULE message` for each finding and exits 0 (none),
1 (findings) or 2 (usage error: no argument, missing path, no `.kt` files).

## Rules covered

SK068-R01 `mutableStateOf` without `remember`; R02 unstable `List`/`Map`/`Set` parameter; R03 lazy
`items` without `key`; R04 `collectAsState`; R05 effect work in the body; R06 public composable
without `Modifier`; R07 missing `contentDescription`; R08 `clickable` under 48.dp.

Only use this on code you own or are allowed to review.
