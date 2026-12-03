# Stack

## Used

| Tool | Why |
|---|---|
| Kotlin 2 (JVM 21) | Language and bytecode target for the CLI and library. |
| Gradle (Kotlin DSL) | Build; the wrapper pins the distribution by SHA-256 and `gradle.lockfile` locks configurations. |
| ktlint (Spotless) | Formatting checks. |
| Kotlin compiler + detekt | Compiler warnings as errors; detekt rules on the code. |
| JUnit 5 + jqwik | Example-based and property-based tests. |
| Kover | Line coverage of the library. |
| Semgrep CE + OSV-Scanner | Rule scanning and advisories over locked dependencies. |
| gitleaks | Secret scanning. |

## Discarded

| Tool | Why not |
|---|---|
| Maven | Gradle is the build the Kotlin tooling is made for. |
| Kotest | JUnit 5 and jqwik cover examples and properties. |
| Dokka | Not needed for a small command line tool. |
| Explicit API mode | KDoc on public declarations is used instead. |
| Shell scripts for gates | Not portable to Windows; the gates are a Java program. |
