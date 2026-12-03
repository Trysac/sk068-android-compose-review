# Textual analysis with an own tokenizer and per-rule heuristics

Status: accepted (generated, pending human review)

## Context

The review must run deterministically on .kt sources with no compiler, no type resolution, no network and no environment reads, and it must ship as a CLI plus a Lite skill that works with sh and awk only.

## Decision

A Sanitizer blanks comments, strings, character literals and imports while keeping offsets. A bracket-matching parser then finds @Composable functions, and each rule (SK068-R01..R08) is a small regex plus bracket-depth heuristic over the cleaned text. Findings are deduplicated and sorted by file, line, rule and message, so the output is byte-identical. All errors are ComposeReviewException with a stable code. The entry point is MainKt, because the build files are fixed and provide no launcher.

## Consequences

Fast, dependency-free and deterministic, and every rule has a positive and negative fixture. The rules are heuristics: types are not resolved, so some cases are missed or over-reported, and the docs state each caveat. The Lite awk scanner is a looser, single-line approximation of the same rules. Running the CLI needs the kotlin-stdlib jar on the classpath.
