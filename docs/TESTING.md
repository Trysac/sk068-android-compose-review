# Testing

## Running

```sh
java scripts/Gradle.java test   # JUnit 5 and jqwik tests
java scripts/Check.java         # every gate
```

## Test files

- `AnalyzerTest.kt`: one positive and one negative fixture per rule, comment and string neighbours, lazy list variants, effect detection, modifier exemptions, image descriptions, click target sizes and unbalanced input.
- `CliTest.kt`: end-to-end runs over temporary folders: exit codes 0, 1 and 2, Markdown and JSON output, `--min-severity`, usage errors, build-folder skipping, unreadable and oversized files, and the file count limit.
- `ReportTest.kt`: JSON escaping, empty reports, Markdown grouping and value parsers.
- `PropertiesTest.kt`: jqwik properties of the sanitizer (length and line breaks preserved) and of the analyzer (determinism, sorted output, no exceptions on arbitrary text).
- `DocsTest.kt`: checks of the README sections and line limit, the documented files, the Lite skill `Use when` clause and the `--format` parsing.
- `Samples.kt`: inert sample sources (never executed) shared by the tests.

## Policy

- Tests exercise the public API and assert returned values, exit codes and exception codes.
- Property tests state invariants.
- Tests are deterministic: no network, no wall clock, no dependence on test order.

## Layout

Tests live in `src/test/kotlin/` in the library's package.
