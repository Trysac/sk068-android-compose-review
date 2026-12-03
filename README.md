# android-compose-review

Deterministic reviewer for Jetpack Compose sources (`.kt`): recomposition, state hoisting, side effects, lifecycle-aware collection, lazy lists and accessibility. The analyzer is textual (its own tokenizer, no type resolution); it never compiles or runs your code, uses no network and reads no environment. Findings carry a rule id and a concrete fix.

See [docs/SECURITY.md](docs/SECURITY.md) for the threat model and limits.

## Install

Requires JDK 21. Build the classes with the Gradle wrapper:

```sh
java scripts/Gradle.java classes
```

The entry point is `io.github.trysac.android_compose_review.MainKt`. Put `build/classes/kotlin/main` and the `kotlin-stdlib` jar (from your Gradle cache; `KOTLIN_STDLIB` below) on the classpath. Use `;` instead of `:` on Windows.

## Usage

```sh
java -cp "build/classes/kotlin/main:$KOTLIN_STDLIB" io.github.trysac.android_compose_review.MainKt \
  check app --format md
```

`compose-review check <path> [--format json|md] [--min-severity info|warning|error]`, where `<path>` is a `.kt` file or a folder (folders named `build`, `.git` and `.gradle` are skipped).

With `app/Demo.kt` containing a composable with `val x = mutableStateOf(0)` on line 3:

```text
# Compose review

Findings: 1

## error (1)

- `Demo.kt:3` **SK068-R01** mutableStateOf in a composable without remember. Fix: wrap it in remember { mutableStateOf(...) } or rememberSaveable, or hoist the state to the caller.
```

Rules: SK068-R01 state without `remember`, R02 unstable collection parameter, R03 lazy `items` without `key`, R04 `collectAsState`, R05 effect in the body, R06 public composable without `Modifier`, R07 missing `contentDescription`, R08 `clickable` under 48.dp. See `docs/rules.md` and `docs/usage.md`.

Limits: 5000 files, 1 MiB per file, folder depth 32.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | no findings (after `--min-severity`) |
| 1 | at least one finding |
| 2 | usage or input error (bad flag, missing path, no `.kt` files, unreadable or oversized file) |
