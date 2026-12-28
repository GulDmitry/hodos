## ADDED Requirements

### Requirement: A run's key covers the SCIP and app index files
The index meta's sources SHALL also hold each `layers.scip` file and the stored `app-index.json` (`ConfigurationAssembly`).
#### Scenario: A changed SCIP index
- **WHEN** only a `layers.scip` file or the stored `app-index.json` changes
- **THEN** the kept run is not served
