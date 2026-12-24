# Testing

[← AGENTS.md](../../AGENTS.md)

## Every test pins a business case

- A test pins what a spec scenario promises, and is named as that case: `aLinkToMissingFileIsReportedWithItsLine`.
- A test changes only for a reason its commit names: its scenario changed, or it asserted what nothing promised.
- Code that only forwards or holds gets no test; the business case through it covers it.
- A test is a straight line: arrange, act, assert. No branch, loop or computed expectation.
- A test's data is necessary and sufficient: each item it arranges changes the outcome if removed, and a wrong
  implementation fails on it; two codes that pin the case, never fifty. The same holds for a fixture tree, a planted
  defect and a `nav` case.
- No case is pinned twice: two tests, fixtures or `nav` cases asserting one case are one; a case a lower ring pins is not
  repeated above it, the one command test through the real rings aside.
- Three cases differing only in data are one parameterized test.
- A test's data stays inline in the test.
- A test asserts: PMD's `UnitTestShouldIncludeAssert`, kept on by `LintersTest`; a jqwik property asserts or returns
  its law as a `boolean` (`TestMethodsTest`).
- A test never sleeps, waits, times out or starts a thread, timer, executor or parallel stream (`TestTimingTest`).

## What a test may share

- A fake of a port (`FakeSpecTree`), a `Test<Thing>Builder`, a file scanner (`CodeBase`): nothing else; a test class
  holds only tests (`TestMethodsTest`).
- A fake holds no branch beyond the port's own answer.
- A test builds a class through the constructor production uses (`ConstructorsTest`).
- Tests share no state: every module runs methods and classes concurrently (`junit-platform.properties`), and no test
  opts out (`@ResourceLock`, `@Isolated`, `@Execution(SAME_THREAD)`, `@BeforeAll`, `@TestInstance`, `@TestMethodOrder`).
  A file a test writes is under its `@TempDir` (`ConcurrentTestsTest`: a test class that writes declares one, a static
  approximation).

## Where a test lives

| the unit | its test |
|----------|----------|
| a gate | in `check`, over a fake tree: no file is written |
| a format reader | in `adapter`, over text in the test |
| the filesystem | in `adapter`, over JUnit's `@TempDir` |
| a command | in `cli`, through `Hodos.commandLine()` over a `@TempDir`: the real rings, its output and exit code asserted |
| a rule about the code | in `cli`, package `dev.hodos.rules`, over every source set of every module |

- A unit test is `<MainClass>Test` in its class's package (`TestNamesTest`).
- A property test (jqwik) is for a law over many inputs: a slug, a resolved path, a score.

## The gates around the tests

- JaCoCo fails a module under 0.80 line coverage of its own main code by its own tests, and a class with a branch
  none of them reaches.
- A block CPD finds copied in a test is fixed as in main: by the shared builder, fake or parameterized test.
- A mutant surviving on a line you changed is killed by a test ([the build](../../ARCHITECTURE.md#the-build)).
- A test never calls a model or the network; a model is a fake of its port.
- A flaky test is a defect, fixed when first seen; one that does not reproduce follows [`flaky-tests`](flaky-tests.md),
  and `@Disabled` is only its quarantine (`FlakyRegisterTest`).
- Every fixed bug gets a regression test, verified red by reverting the fix and running it; its commit carries the
  trailers of [`A fix carries its postmortem`](../../openspec/specs/spec-changes/spec.md) (`checkFixTrailers`).
