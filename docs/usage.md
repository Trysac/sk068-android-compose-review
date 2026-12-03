# Usage

## Command

```text
compose-review check <path> [--format json|md] [--min-severity info|warning|error]
```

- `<path>`: a `.kt` file or a folder. Folders are walked up to depth 32 in sorted order; `build`, `.git`
  and `.gradle` folders are skipped; at most 5000 files of at most 1 MiB each are read.
- `--format`: `json` (default, one line) or `md` (Markdown grouped by severity). `--format=md` also works.
- `--min-severity`: hides findings below the level (`info` < `warning` < `error`); default `info`.

## Running

The build files are fixed, so there is no installed launcher. Build the classes and run the entry point
class with the Kotlin standard library on the classpath:

```sh
java scripts/Gradle.java classes
java -cp "build/classes/kotlin/main:$KOTLIN_STDLIB" io.github.trysac.android_compose_review.MainKt check app
```

## JSON output

```text
{"tool":"compose-review","count":1,"findings":[{"file":"Demo.kt","line":3,"rule":"SK068-R01","severity":"error","message":"..."}]}
```

Findings are sorted by file, line, rule and message; the output is byte-identical across runs.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | no findings |
| 1 | findings |
| 2 | usage or input error; the message goes to standard error |

Errors carry a stable code: `usage`, `input` or `limit`.
