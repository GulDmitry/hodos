# proof Specification

## Purpose
Holds how a model's code mutant per scenario and the tests it breaks say whether each scenario is pinned; read it before changing proof.

## Requirements

### Requirement: A mutant breaks one scenario
`hodos proof` SHALL ask the model port for one mutant per scenario, a unified diff breaking that scenario alone. Only a
scenario whose requirement names a resolved code anchor SHALL get one (`Proof`); the diff is in git's format. The diff
SHALL change only the source files of those anchors, never a test; any other diff is refused. A mutant stored under
`hodos-proof/` for the scenario's current text SHALL be replayed without calling the model (`MutantFile`).
#### Scenario: A planned requirement
- **WHEN** a scenario's requirement names no code anchor
- **THEN** no model is called for it, and it is counted as planned
#### Scenario: A stored mutant
- **WHEN** `hodos-proof/` holds a mutant for a scenario whose text is unchanged since it was stored
- **THEN** that mutant runs and no model is called for the scenario
#### Scenario: A mutant editing a test
- **WHEN** the model's diff changes a test file
- **THEN** the diff is refused, and the scenario's verdict is inconclusive

### Requirement: A verdict comes from the configured tests
The tests SHALL run by `proof.command` in a mutated copy of the tree (`CommandTestRun`). A test, `Class#method` as its
JUnit XML report names it, is tagged for the scenarios its `tests` edges name. The verdict SHALL be `pinned` when a test
of the scenario fails, `mislinked` when only other tests fail, `unpinned` when none fails, and `inconclusive` when the
mutant does not apply or compile or the run passes `proof.time-limit`. A test failing on the unmutated copy SHALL stop
the run with exit 2.
#### Scenario: A surviving mutant
- **WHEN** a scenario's mutant survives every test
- **THEN** the verdict is unpinned
#### Scenario: Killed by another scenario's test
- **WHEN** the mutant is killed only by a test tagged for another scenario
- **THEN** the verdict is mislinked
#### Scenario: A mutant that does not compile
- **WHEN** the model writes a mutant that does not compile
- **THEN** the verdict is inconclusive
#### Scenario: Killed by its own test
- **WHEN** the mutant is killed by a test tagged for its scenario
- **THEN** the verdict is pinned
#### Scenario: A tree failing before any mutant
- **WHEN** a test fails on the unmutated copy
- **THEN** the run stops with exit 2 naming the test, and no model is called

### Requirement: Proof advises
`hodos proof` SHALL exit 0 whatever the verdicts, 2 when it could not run. It SHALL print each verdict with its mutant
and the tests that failed. It SHALL write only `.hodos/proof/` (`ProofCommand`); `hodos proof accept <scenario>` SHALL
copy that scenario's last mutant into `hodos-proof/` (`ProofAcceptCommand`). It runs neither in `hodos check` nor in
`gate`: its precision is unmeasured
([0019](../../../docs/decisions/0019-proof-is-a-ring-that-advises-until-its-precision-is-measured.md)).
#### Scenario: Unpinned scenarios
- **WHEN** a run gives two scenarios the verdict unpinned
- **THEN** both are printed with their mutants, no tracked file has changed and the exit code is 0
#### Scenario: An accepted mutant
- **WHEN** `hodos proof accept` names a scenario of the last run
- **THEN** its mutant is written under `hodos-proof/` and the next run replays it
