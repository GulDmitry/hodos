## ADDED Requirements

### Requirement: A class fixed again and again holds a falling maximum
`./gradlew gate` SHALL count, per main class, the commits carrying a `Class` trailer among the last 300 commits, fixups
left out, and rank the classes most first with their count and lines (`HotSpots`, `hotSpots`). It SHALL fail when the top
count is above `hotSpots.max` naming the class, and when it is below asking to lower the maximum. A shallow checkout SHALL
fail naming the missing history. The window is a count of commits, so the check reads no clock.
#### Scenario: The most fixed class
- **WHEN** `Alpha` holds two fix commits in the window and `Beta` one
- **THEN** the ranking starts with `Alpha: 2 fix commits in the window, 3 lines`
#### Scenario: Above the maximum
- **WHEN** the top count is 2 and `hotSpots.max` is 1
- **THEN** the check fails saying `Alpha has 2 fix commits`, above `hotSpots.max` 1
#### Scenario: Below the maximum
- **WHEN** the top count is below `hotSpots.max` 3
- **THEN** the check fails asking to lower it
#### Scenario: A shallow checkout
- **WHEN** the checkout is shallow
- **THEN** the check fails saying the history of the window is missing

### Requirement: The edit loop names the tests a change reaches
`./gradlew :build-tools:testsFor` SHALL print one `./gradlew` line running the tests the files changed since the fork
point and the untracked ones reach, module by module (`TestsFor`, `testsFor`). A changed main class SHALL select the tests
of its own and dependent modules importing it or naming it from its package. A changed test SHALL select itself. A file a
test names by its path SHALL select that test, a bare file name SHALL NOT. A changed main class no test reaches SHALL be
named.
#### Scenario: A main class changes
- **WHEN** `core`'s `Alpha` changes, a test of its package names it and a test of `check` imports it
- **THEN** the line is `./gradlew :core:test --tests 'dev.hodos.SamePackageTest' :check:test --tests 'dev.hodos.check.ImportingTest'`
#### Scenario: A file named only by its bare name
- **WHEN** a test's string holds only a changed file's bare name
- **THEN** that test is not selected
#### Scenario: A class no test reaches
- **WHEN** a changed main class is reached by no test
- **THEN** its path is named

### Requirement: The measurements index is rendered from its pages
`docs/measurements.md` SHALL hold one row per dated section `## <date> <what>` of the pages under `docs/measurements/`,
newest first, then by page, then by place on the page (`MeasurementsIndex`, `measurementsIndex`). `./gradlew gate` SHALL
fail on a missing or stale row or a row out of order; `--write` SHALL render the table in place.
#### Scenario: A page gains a section
- **WHEN** `nav.md` gains `## 2026-12-26 the nav arms (M1)`
- **THEN** the rendered index holds its row above those of older dates, linking the section's anchor
#### Scenario: The committed index differs
- **WHEN** the committed index lacks a page's row and holds a row no page has
- **THEN** the check names the missing row and the stale row

### Requirement: A whole mutation run gives one score
`./gradlew :build-tools:mutationScore` SHALL print the detected mutants over all viable ones, less the equivalent rows of
`gradle/mutants.tsv`, from every module's `mutations.xml` (`MutationScore`, `mutationScore`). A module with no report SHALL
be named and left out; with no report in any module it SHALL give no score.
#### Scenario: Killed and surviving mutants
- **WHEN** the report holds one killed, one timed-out, one non-viable, one uncovered mutant and one survivor that is a
  row of `gradle/mutants.tsv`
- **THEN** it prints `mutation score 66.7%: 2 killed of 4, less 1 equivalent`
#### Scenario: No report anywhere
- **WHEN** no module has a report
- **THEN** it prints `no mutation report in any module: no score`
