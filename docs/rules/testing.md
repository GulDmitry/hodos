# Testing

[← AGENTS.md](../../AGENTS.md)

## Every test pins a business case

- A test pins what a spec scenario promises, and is named as that case: `aLinkToMissingFileIsReportedWithItsLine`.
  No one-letter word before a capital (`whenATree`): Checkstyle's `AbbreviationAsWordInName` reads it as an abbreviation.
- A test changes only for a reason its commit names: its scenario changed, or it asserted what nothing promised.
- Code that only forwards or holds gets no test; the business case through it covers it.
- A test is a straight line: arrange, act, assert. No branch, loop or computed expectation.
- A test's data is necessary and sufficient: each item it arranges changes the outcome if removed, and a wrong
  implementation fails on it; two codes that pin the case, never fifty. The same holds for a fixture tree, a planted
  defect (`CheckRunTest`: each file it removes changes the output or the exit code) and a `nav` case. Necessary, its
  measurable part: a collection or array literal, a parameter source and a text block stay within the budgets of
  `TestDataBudgetTest`, set from [their measurement](../measurements.md); one over them is a row of
  `gradle/test-data.tsv` with its reason. Sufficient: the mutants of the changed main lines
  ([the build](../../ARCHITECTURE.md#the-build)); a change touching tests alone runs none.
- No case is pinned twice: two tests, fixtures or `nav` cases asserting one case are one; a case a lower ring pins is not
  repeated above it, the one command test through the real rings aside. `TestCasesOnceTest` fails on two test methods
  of one file equal but for layout, comments and local names, and on one row twice in a `@CsvSource`, `@ValueSource` or
  `@MethodSource`. CPD fails on a copied block of 74 tokens inside tests that differ elsewhere.
- Three cases differing only in data are one parameterized test.
- A test's data stays inline in the test.
- A test asserts: PMD's `UnitTestShouldIncludeAssert`, kept on by `LintersTest`; a jqwik property asserts or returns
  its law as a `boolean` (`TestMethodsTest`).
- A test never sleeps, waits, times out or starts a thread, timer, executor or parallel stream (`TestTimingTest`).

## What a test may share

- A fake of a port (`FakeSpecTree`), a `Test<Thing>Builder`, a file scanner (`CodeBase`): nothing else; a test class
  holds only tests (`TestMethodsTest`).
- A fake holds no branch beyond the port's own answer.
- A rule test takes the run's one `CodeBase` through `SharedCodeBase`, never builds its own: JUnit builds a test class
  per method, and an ArchUnit import of every module per instance filled the test heap (`ConcurrentTestsTest`).
- A test builds a class through the constructor production uses (`ConstructorsTest`).
- Tests share no state: every module runs methods and classes concurrently (`junit-platform.properties`), and no test
  opts out (`@ResourceLock`, `@Isolated`, `@Execution(SAME_THREAD)`, `@BeforeAll`, `@TestInstance`, `@TestMethodOrder`).
  A file a test writes is under its `@TempDir` (`ConcurrentTestsTest`: a test class that writes declares one, a static
  approximation).
- A jqwik property gets no `@TempDir`: one that writes takes a folder of its own from `TestCacheTreeBuilder.temporary()`,
  deleted when the try closes it. Only a shared builder calls `Files.createTempDirectory`; it is owner-only.

## Where a test lives

| the unit | its test |
|----------|----------|
| a gate | in `check`, over a fake tree: no file is written |
| a format reader | in `adapter`, over text in the test |
| the filesystem | in `adapter`, over JUnit's `@TempDir` |
| a command | in `cli`, through `Hodos.commandLine()` over a `@TempDir`: the real rings, its output and exit code asserted |
| a rule about the code | in `rules`, package `dev.hodos.rules`, over every source set of every module |

- A unit test is `<MainClass>Test` in its class's package (`TestNamesTest`).
- A property test (jqwik) is for a law over many inputs: a slug, a resolved path, a score.
  It runs 50 tries per push; the nightly runs 1000 (`-PjqwikTries`, [`ARCHITECTURE`](../../ARCHITECTURE.md#the-build)).
- A fuzz test is a jqwik property with a fixed seed, never Jazzer: jqwik is already locked on every test path, and a
  fixed seed keeps a gate deterministic.

## The gates around the tests

- JaCoCo fails a module under 0.80 line coverage of its own main code by its own tests, and a class with a branch
  none of them reaches.
- A block CPD finds copied in a test is fixed as in main: by the shared builder, fake or parameterized test.
- A mutant surviving on a line you changed is killed by a test, one named after the changed class ([the build](../../ARCHITECTURE.md#the-build)).
- The edit loop runs the tests a change reaches, not the module: `./gradlew :build-tools:testsFor` prints the line. It takes a test
  that imports a changed class, names it from its own package, names a changed file by its path in a string, or is itself changed
  (`TestsFor`). A bare file name in a string selects nothing. A changed main class no test reaches is named on stderr.
- A new test's result is predicted before its first run; a run that differs is understood before anything changes.
- A test never calls a model or the network; a model is a fake of its port. The stand calls one: it runs before a
  release, as gate 9 of [the refresh](../refresh.md), never in `gate` or CI (`GateReachTest`).
- A flaky test is a defect, fixed when first seen; one that does not reproduce follows [`flaky-tests`](flaky-tests.md),
  and `@Disabled` is only its quarantine (`FlakyRegisterTest`).
- Every fixed bug gets a regression test, verified red by reverting the fix and running it; its commit carries the
  trailers of [`A fix carries its postmortem`](../../openspec/specs/spec-changes/spec.md) (`checkFixTrailers`).
