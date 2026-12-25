## MODIFIED Requirements

### Requirement: Whole runs are kept
Results SHALL be kept by run key (`CachedGates`).
A run of every gate SHALL keep each gate's result with each path it asked the tree about and the answer (`AskedTree`),
served only while each answers the same. No entry SHALL be read for advice or written while `leaks` reports. A run of
selected gates SHALL read the entry and never write it. Advice SHALL be keyed by the run key and the kept findings.
#### Scenario: A file created where a broken link pointed
- **WHEN** a warm run's broken link points outside the tree and that file is created
- **THEN** the link's finding is gone
#### Scenario: A leak term added
- **WHEN** a leak term a page names is added after a warm run
- **THEN** its leak is reported
#### Scenario: A leak reported
- **WHEN** `leaks` reports a page
- **THEN** advice is computed again and not kept

## ADDED Requirements

### Requirement: A gate reading files outside the sources runs live
`leaks`, `hidden` and `agents` read files outside the tree's sources: the terms file, the entry files, the linter's
result. Each SHALL run on every run and never be kept (`CachedGates`).
#### Scenario: An entry file or a linter report changed
- **WHEN** an entry file gains an invisible character, or the recorded linter report gains an error, after a warm run
- **THEN** its finding is reported
