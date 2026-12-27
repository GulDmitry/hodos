## MODIFIED Requirements

### Requirement: A run is keyed by its reads
A run's cache key SHALL cover all it reads (`RunKey`).
The key SHALL hash the tool key, `hodos.yml`, the commit `--since` names and the index meta, whose sources SHALL hold
`hodos-stamps.json`, the stored `app-index.json`, each `layers.rules`, `layers.proto` and `layers.scip` file and each
configured source root that exists. Every
command reading a tree SHALL take `--no-cache`, which reads and writes no entry (`CacheAssembly`); a build with no tool
key SHALL run uncached. A run SHALL end its cache once its command printed.
#### Scenario: No cache
- **WHEN** `hodos check --no-cache` runs over a tree with a source file
- **THEN** no file is written under `.hodos/cache/`
#### Scenario: A changed descriptor set
- **WHEN** a configured descriptor set changes
- **THEN** the index is stale
#### Scenario: A changed SCIP index
- **WHEN** only a `layers.scip` file or the stored `app-index.json` changes
- **THEN** the kept run is not served
#### Scenario: Another earlier revision
- **WHEN** `hodos check --since` names another commit over an unchanged tree
- **THEN** the kept run is not served
