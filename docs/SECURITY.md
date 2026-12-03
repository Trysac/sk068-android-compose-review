# Security notes

## Threat model

`io.github.trysac:android-compose-review` reads `.kt` files from a path given on the command line and writes a report. It does not compile or execute the analysed code, uses no network and reads no environment variables.

Defended:

- **Analysed code is never executed**: the analyzer is textual with its own tokenizer.
- **Resource limits**: at most 5000 `.kt` files, at most 1 MiB per file, folder depth 32; symbolic links are not followed when testing for regular files; folders named `build`, `.git` and `.gradle` are skipped.
- **Bounded error text**: messages echo at most 80 characters of input.
- **Deterministic output**: findings are sorted and de-duplicated, so reports are byte-identical across runs.

Not defended:

- **Heuristic limits**: rules are line and bracket level; they do not resolve types, so false positives and false negatives are possible.
- **Untrusted large inputs**: within the limits, a hostile file can still cost CPU time in the regular-expression and bracket scans.
- **Non-UTF-8 files**: a file that is not valid UTF-8 is reported as an input error, not decoded lossily.
- **Supply chain**: the build depends on Gradle plugins and the Kotlin standard library; they are pinned to exact versions and locked in `gradle.lockfile`, and OSV-Scanner checks the locked dependencies.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
