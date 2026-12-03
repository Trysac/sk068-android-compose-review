# Project record

## Objective

Detect in Jetpack Compose sources (`.kt`) unnecessary recomposition risks, badly hoisted state, effects outside `LaunchedEffect`, lifecycle-unaware collection, lazy list keys and accessibility gaps, before review or release, with concrete fixes.

## Scope

- In scope: the `compose-review check` command line over `.kt` files and folders, JSON and Markdown reports, rules SK068-R01 to SK068-R08, exit codes 0, 1 and 2, and the Lite skill in `skill/`.
- Out of scope: compiling or running the analysed code, measuring real recompositions, Kotlin Multiplatform and classic XML views.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 722281 / 398930 |
| Hours (human) | pending measurement |
| Cost (USD) | 2.4199 |

## Factory run sk068 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4672 | 128000 | 0 | 7259 | 0.6450 |
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4672 | 125776 | 0 | 7259 | 0.6339 |
| 2026-12-03 | fix-1 | claude-sonnet-5-5 | no | 6 | 1028 | 9092 | 45829 | 0.0376 |
| 2026-12-03 | fix-2 | claude-sonnet-5-5 | no | 6 | 1705 | 12631 | 48365 | 0.0535 |
| 2026-12-03 | fix-3 | claude-sonnet-5-5 | no | 6 | 2219 | 12030 | 47255 | 0.0570 |
| 2026-12-03 | fix-4 | claude-sonnet-5-5 | no | 6 | 1038 | 9609 | 46239 | 0.0390 |
| 2026-12-03 | generation | claude-sonnet-5-5 | yes | 4821 | 125917 | 0 | 7259 | 0.6348 |
| 2026-12-03 | fix-1 | claude-sonnet-5-5 | yes | 18 | 4890 | 42467 | 216082 | 0.1202 |
| 2026-12-03 | fix-2 | claude-sonnet-5-5 | yes | 12 | 1810 | 33222 | 103627 | 0.0807 |
| 2026-12-03 | audit | claude-sonnet-5-5 | yes | 12 | 2618 | 47555 | 140747 | 0.1152 |
| 2026-12-03 | docs | claude-haiku-5-5 | yes | 38129 | 3929 | 0 | 0 | 0.0029 |

Total: $2.4199. Prices: Anthropic list prices. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).
