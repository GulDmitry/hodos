# 0030 — Mutants are judged on changed lines only

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build) · on [0013](0013-build-checks-with-logic-are-a-module-outside-the-rings.md), [0028](0028-the-loop-is-a-module-beside-the-rings.md)

## Status

Accepted 2026-12-27. Follows the jagt records 0125, 0127, 0139, 0151, 0196, 0258, 0259 and 0293.

## Context

- `pitestDiff` mutated every line of a changed class against every test of the module, then kept the survivors on changed
  lines: most mutants ran for nothing.
- A mutation run is a side check; no step may wait on it.

## Decision

- A PIT filter in the module `mutation-scope` (`+CHANGEDLINES`, 0196) drops each mutant off the diff before it runs.
  `build-tools` writes the rows it reads; an untracked file is whole.
- Each mutant runs the tests named after its changed classes only (`*Name*`).
- The diff run is a chain of task inputs (the rows, the target classes, the reports, `gradle/mutants.tsv`): one diff
  mutates once and a pass is served up to date (0151).
- Every `test` task ends in `pitestDiff`, except a `--tests` run or `-Pquick` (0127); no changed main line mutates nothing.
- A `pitest` task stops at three times its measured run (0259); a module with no measured run takes 30 minutes, an
  estimate the first measured run replaces.
- A register row fails only when its mutant ran and was killed: a diff run never mutated the row's line.
- CI runs the diff in its own non-required `mutation` job, never in the required `gate` job (`-PnoMutation`), against the change only; `nightly.yml` keeps the whole `pitest` as a report that fails nothing.
  A release judges `pitestDiff` against `main`; no whole-module survivor sweep (0125).
- `-Pquick` (0293) is the turbo pace's: no property tests, no JaCoCo, no `pitestDiff`. The turbo commit gate is
  `gate -Pquick` (`gate.commit.suites.turbo`); the end gate and the release gate never take it.
- Balanced saves tokens first: an early hand-off, the cheapest model that fits, no repeated run. Turbo saves wall time
  first: large contexts, `-Pquick` builds, more agents at once. Both run streams in parallel; both keep every safety rule.

## Reopens when

- A diff run is slower than the whole run it replaced, or a bug reaches `release` that a whole-module run would have caught
  (measure the nightly report's survivors on changed-then-untouched lines).
- PIT's interceptor API changes, or `-Pquick` lets a red reach the end gate.
