# Measurements: the test suite and the build

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-28 the first whole-run mutation score

- Command: `./gradlew :build-tools:pitest`, then `dev.hodos.buildtools.MutationScore gradle/mutants.tsv
  build-tools/build/reports/pitest/mutations.xml` on `628ab160`, an Apple M4. One module only, since no whole-run report
  of the six other modules exists on this machine (their reports hold changed-line runs of a few mutants), and a whole
  run of one of them is a side check ([0030](../decisions/0030-mutants-are-judged-on-changed-lines-only.md)).
- Result: `build-tools` ran in 21 s of PIT (65 s with Gradle): 305 mutants, 280 killed, 12 without coverage, 13 alive.
  Mutation score 93.3 % (280 of 305, less 5 rows of `gradle/mutants.tsv`); test strength 96 %, line coverage of the mutated
  classes 91 %. The nightly's figure over all modules stays unknown: "no whole-run report yet: the nightly produces it".
- Defect found, not fixed: `:build-tools:mutationScore` throws `UncheckedIOException` when one module has no
  `mutations.xml`, so it prints no score unless every module ran pitest; the run above called the class by hand with the one
  report. A missing report should be skipped with a notice, or named as the reason for no score.
- Led to: the defect fixed, a module with no report is named and left out (`MutationScore`); the figure is one module's,
  the first, and the number for the refresh (gate 10) waits for the nightly.

## 2026-12-27 hot spots: fix commits a class holds in the last 300 commits

- Command: `./gradlew :build-tools:hotSpots` on `hodos-97-int`; its window is a count of commits, not days, so the gate
  reads no clock (a gate is deterministic, [`check`](../../openspec/specs/check/spec.md)).
- Result: the top count is 2 (`AskedTree`), the ratchet `hotSpots.max` is 2, the task exits 0. A class past the ratchet fails
  the gate; one below it asks to lower the ratchet.
- Led to: `hotSpots.max=2` in `gradle.properties`; a class fixed again and again is a design to change, read in gate 15 of the
  [refresh](../refresh.md).

## 2026-12-27 mutation score of the whole run

- Not measured here: a whole-module `pitest` takes hours and is a side check ([0030](../decisions/0030-mutants-are-judged-on-changed-lines-only.md)).
  `./gradlew :build-tools:mutationScore` prints the score of the reports a nightly run leaves: killed over all, less the
  equivalent rows of `gradle/mutants.tsv`. Its first figure is read in the next refresh, gate 10: unknown today.

## 2026-12-27 mutants on changed lines only

- Wall time of `./gradlew pitestDiff -PpitestBase=HEAD -q`, one run each, a one-file diff of `check` (six lines of
  `ArchitectureDriftGate`) on a fresh worktree of `4027d957`. Before, PIT mutated the whole class against every test of
  the module; after, only the changed lines, by `ArchitectureDriftGateTest`.

| before | after |
|--------|-------|
| 69 s | 16 s |

- Build-cache state not controlled, a shared machine; one run each, no error bound. Led to [0030](../decisions/0030-mutants-are-judged-on-changed-lines-only.md).

## 2026-12-25 linters off the test path

- Wall time of `./gradlew :core:test --rerun-tasks -q`, build cache as configured, one run each: before at `0aca460`,
  where every Test task depended on Checkstyle and PMD and was finalized by JaCoCo; after at this section's commit.

| command | before | after |
|---------|--------|-------|
| `:core:test --rerun-tasks -q` | 22 s | 7 s |

- One run each, so the numbers are unmeasured for spread; the gate was not timed, since it runs every task either way.
- Led to: the linters run in `check` only ([the build](../../ARCHITECTURE.md#the-build)); an agent's inner loop is a
  module's `test`.

## 2026-12-24 the data hodos's tests arrange inline

- `TestData`, the JavaParser scanner of `TestDataBudgetTest`, its literals counted once by size, at this section's commit:
  593 test methods over every test source set.
- Duplicates: no two test bodies equal but for layout, comments and local names; one parameter row twice, a false
  positive of a multi-line row that the scanner then read as one.

| measure | literals | over 5 | max |
|---------|----------|--------|-----|
| elements of one `List.of`, `Set.of`, `Map.of`, `Map.ofEntries`, `Stream.of`, `Arrays.asList` or array | 1117 | 5 | 11 |
| rows of one `@CsvSource`, `@ValueSource` or `@MethodSource` | 73 | 18 | 80 |
| lines of one text block | 170 | 97 | 45 |

- Read: every literal over 5 elements, every source over 11 rows, every text block over 16 lines; each holds an expected
  value, a schema's every key, or one item per distinct case, so none was shrunk.
- Budgets set from it: 5 elements, the rule's small bound, 5 read rows over it registered; 11 rows, the largest table but
  the one of planted defects; 16 lines, the largest text block but 7 read ones. Sources of 6 to 11 rows and text
  blocks of 6 to 16 lines were sampled, not each read: unverified that every row and line is needed.
- Led to: `TestDataBudgetTest` and its 13 rows of `gradle/test-data.tsv`.

## 2026-12-23 test wall time with every infrastructure rule in

- `./gradlew test --rerun-tasks`, concurrency on, 235 tests, on this section's commit: 31 s, 49 s, 26 s.
- Not clean: other projects' Gradle builds ran beside it, load average about 50 to 95 on one laptop.
- Led to: concurrency stays for isolation; its speed is unmeasured until a run on a quiet machine.

## 2026-12-23 a flaky test reproduced within a bound

- `./gradlew :check:reproduce -PtestClass=dev.hodos.check.LinksGateTest -Pruns=3 -PtimeoutSeconds=60` on `eae08b1`:
  3 of 3 runs, 0 failed.
- Led to: `reproduce` kept as the step of [`flaky-tests`](../rules/flaky-tests.md); its run count of 50 stays unmeasured.

## 2026-12-23 test wall time before and after concurrent tests

- `./gradlew test --rerun-tasks` before, on `f3710b0`, 182 tests: 17 s, 15 s.
- After, on `951a7ef`, 191 tests, methods and classes concurrent: 27 s, 24 s, 17 s.
- Not clean: both shared the machine with other builds of the same task. No speed-up measured.
- Led to: concurrency kept for isolation, not speed; measured again above.

## 2026-12-23 the gate with PIT on the diff

- `./gradlew gate --rerun-tasks` on a dirty tree touching `build-tools` alone, on `e3dd62d`: 24 s with `pitestDiff`,
  24 s without, one laptop.
- CI-shaped, `CI=true`, merge base with `origin/main` `7816ae8`, every module changed: 45 s, red with 8 survivors in
  code written since `main`.
- Seeded checks: an assertion dropped in `SurvivorsTest` failed the gate naming `Survivors`, line and mutator; a clean
  tree printed that no main line changed; `CI=true ./gradlew :build-tools:pitestDiff` named the merge base.
- Led to: 7 survivors killed by tests and 1 equivalent one removed with its loop bound, before the release pull request.
  CI runner minutes unmeasured.

## 2026-12-23 findings of the testing rule tests

- `./gradlew :cli:test --tests 'dev.hodos.rules.*'` on `96dbf5b`: assertion 0 (PMD's rule already on), constructors 2,
  test methods 0, test names 0, timing 0.
- Led to: the two constructors built before their production caller (`DocumentTreeBuilder`, `ProfileLoader`) exempt by
  name in `ConstructorsTest`, which fails once production calls them.

## 2026-12-23 duplicates and untested classes

- `./gradlew cpdCheck` at 74 tokens on `ebd6eec`: 2 duplicates, one in main (`EdgeKind` and `NodeKind`), one in a test.
- `./gradlew build` with the class branch rule on `ebd6eec`: 0 classes named.
- Led to: `KindNames` for the main duplicate, one parameterized test for the test one; the floor stays 74.
