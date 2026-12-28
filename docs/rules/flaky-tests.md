# Flaky tests

[← AGENTS.md](../../AGENTS.md)

A flaky test is a defect ([`testing`](testing.md)); this page is what to do when it does not reproduce on demand.
The requirement: [`A flaky test is reproduced within a bound and registered`](../../openspec/specs/spec-changes/spec.md).

## The steps

| step | what | why |
|------|------|-----|
| 1. save | copy the red run's `build/test-results/test/*.xml` before any re-run | a re-run overwrites the only failure text |
| 2. scan | read the test and its subject for shared state, order, time, the file system, `System.out`, the locale | most flakes have one of these causes |
| 3. reproduce | `./gradlew :<module>:reproduce -PtestClass=<class> -Pruns=50 -PtimeoutSeconds=600`, alone, then again while `./gradlew test --rerun-tasks` runs in a second shell | the bound ends the hunt; the suite is the load |
| 4. fix | a cause found is a bug: its regression test verified red, its commit carrying `Case` | a flake is a defect, never retried |
| 5. register | no cause found: one row in `gradle/flaky-tests.tsv` | the second sighting finds the first |
| 6. quarantine | the registered test fails again with its files unchanged since the row's sha: `count` rises, `bug` names a high-priority bug, and the test is `@Disabled("<bug>")` | a repeat is no accident; the bug keeps it from being forgotten |

- The register's columns: test (`<class>#<method>`, or the class), first seen date, first seen sha, failure text, runs done,
  suspects, last seen, count, bug (`-` until a repeat); every cell is filled (`FlakyRegisterTest`).
- `@Disabled` is the quarantine and nothing else: each one names the bug of a row whose count is above one
  (`FlakyRegisterTest`).
- `reproduce` repeats the class in one JVM through the JUnit Platform Launcher (`Reproduction`): a flake of a cold start
  may not show.
- The run count 50 and the timeout of 600 seconds are another project's, unmeasured here.
