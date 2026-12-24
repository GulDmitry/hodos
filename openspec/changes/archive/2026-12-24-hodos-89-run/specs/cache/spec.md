## ADDED Requirements

### Requirement: A run is keyed by its reads
A run's cache key SHALL cover all it reads (`RunKey`).
The key SHALL hash the tool key, `hodos.yml` and the index meta, whose sources SHALL hold each `layers.rules` and
`layers.proto` file and each configured source root that exists. Every command reading a tree SHALL take `--no-cache`,
which reads and writes no entry (`CacheAssembly`); a build with no tool key SHALL run uncached. A run SHALL end its
cache once its command printed.
#### Scenario: No cache
- **WHEN** `hodos check --no-cache` runs over a tree with a source file
- **THEN** no file is written under `.hodos/cache/`
#### Scenario: A changed descriptor set
- **WHEN** a configured descriptor set changes
- **THEN** the index is stale

### Requirement: Whole runs are kept
Findings and advice SHALL be kept per run key (`CachedGates`).
A run of every gate SHALL keep each gate's result with each path it asked the tree about and the answer (`AskedTree`),
served only while each answers the same. `leaks` SHALL run on every run and never be kept; no entry SHALL be read for
advice or written while it reports. A run of selected gates SHALL read the entry and never write it. Advice SHALL be
keyed by the run key and the kept findings.
#### Scenario: A file created where a broken link pointed
- **WHEN** a warm run's broken link points outside the tree and that file is created
- **THEN** the link's finding is gone
#### Scenario: A leak term added
- **WHEN** a leak term a page names is added after a warm run
- **THEN** its leak is reported
#### Scenario: A leak reported
- **WHEN** `leaks` reports a page
- **THEN** advice is computed again and not kept
