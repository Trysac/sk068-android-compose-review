# Architecture

## Purpose

`io.github.trysac:android-compose-review` is a Kotlin command line tool with no dependencies beyond the standard library. It reviews Jetpack Compose sources for recomposition, state hoisting, side effects, lifecycle-aware collection, lazy lists and accessibility.

## Shape

```text
compose-review check <path>
  SourceFinder  -> reads .kt files (limits applied)
  Sanitizer     -> blanks comments, strings, char literals, import/package lines
  ComposableParser -> finds @Composable functions with bracket matching
  ComposableRules (R01, R02, R05, R06), CallRules (R03, R04, R07, R08)
  Analyzer      -> sorts and de-duplicates findings
  Report        -> renders JSON or Markdown
```

- **Public API**: `Cli`, `Analyzer`, `Report`, `Format`, `Severity`, `Rule`, `Finding`, `ErrorCode`, `ComposeReviewException`, and the `main` entry point.
- **Errors**: invalid input throws `ComposeReviewException` with a stable `code`; the command line maps it to exit code 2 and prints to standard error.
- **Side effects**: reading the input path and writing the report only.

## Quality contract

`scripts/Check.java` is the single definition of the gates. See [TESTING.md](TESTING.md).

## Decisions

Architecture decisions are recorded in [decisions/](decisions/) as numbered ADRs.
