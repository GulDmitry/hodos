# spec-changes Specification

## Purpose
Holds how a behaviour change lands in these specs and what a task must name; read it before changing a spec.

## Requirements

### Requirement: A behaviour change carries its change
A commit changing what hodos does SHALL carry `openspec/changes/archive/<date>-<task>/`, its delta already folded into the specs.
The change SHALL be named after its task, hold a `proposal.md` and validate strictly before it is archived.
A change of the build, the docs or a refactoring owes none.
An open change SHALL break the shape of `openspec/rules/changes.ttl`, which `checkOwn` runs (`RulesGate`).
#### Scenario: A new gate
- **WHEN** the task `hodos-2` adds a gate
- **THEN** its commit holds `openspec/changes/archive/<date>-hodos-2/` and the `check` spec carries the gate's requirement
#### Scenario: A build change
- **WHEN** a commit only bumps a dependency
- **THEN** it holds no change
#### Scenario: A change left open
- **WHEN** the tree holds `openspec/changes/add-note/` outside the archive
- **THEN** `hodos check rules` reports the change breaking `own:ChangeIsArchived`

### Requirement: The specs validate strictly
`./gradlew gate` SHALL fail on a spec or an open change that `openspec validate --all --strict` refuses (`openspecValidate`).
The CLI SHALL run with `OPENSPEC_TELEMETRY=0`.
#### Scenario: A requirement without a scenario
- **WHEN** a spec holds a requirement with no scenario
- **THEN** the gate fails with what the CLI said

### Requirement: One entry point leads to every part by links
`AGENTS.md` SHALL link one index, `openspec/specs/README.md`, holding one row per capability: its link, then its Purpose character for character.
Each level SHALL link the next: index, spec, requirement, then decision or symbol.
`./gradlew gate` SHALL run every gate of `hodos check` over hodos's own tree (`checkOwn`).
#### Scenario: A broken link in hodos's own docs
- **WHEN** a tracked page of hodos links a file that does not exist
- **THEN** the gate fails naming the page and the link
#### Scenario: A capability is added
- **WHEN** a spec is added
- **THEN** the index gains its row in the same commit

### Requirement: A built requirement names its code anchor
A requirement whose behaviour is built SHALL name, in backticks, the class or task that enforces it.
A requirement naming none is planned, and a task names it.
#### Scenario: A planned gate is built
- **WHEN** a task builds a planned requirement
- **THEN** its change modifies the requirement to name the enforcing class

### Requirement: A task names the requirement it continues
A task SHALL hold `Why`, `What`, acceptance criteria as WHEN and THEN, and `Spec`.
`Spec` SHALL be `openspec/specs/<capability>/spec.md#<Requirement title>` or a `docs/decisions/NNNN-<name>.md`.
A task needing a new pattern, decision or term SHALL stop with a question to the owner before it is built.
#### Scenario: A task naming only a capability
- **WHEN** a task's `Spec` names a capability without a requirement
- **THEN** it is not built until it names the requirement or the decision it continues

### Requirement: A fixed bug names its case
A fixed bug SHALL be written as one WHEN and THEN from what happened, then matched against the capability's scenarios.
Its commit SHALL say `Case: existing <scenario>`, `Case: new <scenario>` or `Case: none`, and carry a regression test verified red.
Its commit SHALL also carry its postmortem: see `A fix carries its postmortem`.
#### Scenario: A state the spec does not name
- **WHEN** a defect lies in a state no scenario names
- **THEN** the change adds the scenario before the code, and the commit says `Case: new`
#### Scenario: A fix to the build
- **WHEN** a defect lies in a Gradle file or the CI workflow
- **THEN** the commit says `Case: none` and owes no scenario

### Requirement: A fix carries its postmortem
A commit carrying any of `Case`, `Class`, `Uncaught` or `Prevents` SHALL carry all four. `Class` is a name from
`fix-classes.txt` then free text, `Uncaught` a layer of `UncaughtLayer` then why, `Prevents` `rule-test`, `linter`,
`type` or `scenario` then its name.
A `Class` a fix of the 14 days before carries SHALL be prevented by a rule test, a linter row or a type.
`./gradlew gate` SHALL judge each commit since the merge base with `main` in CI (`FixTrailers`, `checkFixTrailers`).
#### Scenario: A fix without its postmortem
- **WHEN** a commit carries any of the four trailers but not all
- **THEN** the gate fails naming the commit and the missing trailer
#### Scenario: A class outside the vocabulary
- **WHEN** `Class` names a word outside `fix-classes.txt`
- **THEN** the gate fails naming the vocabulary
#### Scenario: A repeated class prevented by a scenario alone
- **WHEN** a fix's `Class` matches a fix of the 14 days before it and its `Prevents` names only a scenario
- **THEN** the gate fails asking for a rule test, a linter row or a type
#### Scenario: A fix of a red an earlier commit left
- **WHEN** a fix's `Class` is `left-red` and its `Prevents` names only a scenario
- **THEN** the gate fails asking for a rule test, a linter row or a type, with no 14-day wait
#### Scenario: A commit that is no fix
- **WHEN** a commit carries none of the four trailers
- **THEN** no postmortem trailer is asked
#### Scenario: A layer outside the list
- **WHEN** `Uncaught` names a layer outside the list
- **THEN** the gate fails naming the list: `no-scenario`, `scenario-unpinned`, `test-faked-seam`, `rule-blind`,
  `gate-blind`, `review-missed`

### Requirement: A flaky test is reproduced within a bound and registered
A flaky test SHALL be reproduced by `reproduce`, which runs one class up to a run count and stops at its timeout
(`Reproduction`).
A flake with no cause found SHALL be a row of `gradle/flaky-tests.tsv`, every column filled (`FlakyRegisterTest`).
A test SHALL be `@Disabled` only as the quarantine of a repeated row, naming that row's bug (`FlakyRegisterTest`).
The procedure is `docs/rules/flaky-tests.md`.
#### Scenario: A reproduction past its timeout
- **WHEN** the reproduction runs a class N times and the timeout passes first
- **THEN** it stops and reports the runs done and the failures
#### Scenario: A row with a column missing
- **WHEN** a register row lacks one of its columns
- **THEN** a rule test fails naming the row
#### Scenario: A registered flake fails again
- **WHEN** a registered test fails again and its files are unchanged since the row's sha
- **THEN** it is quarantined by a `@Disabled` naming the high bug its row names, and any other `@Disabled` fails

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
