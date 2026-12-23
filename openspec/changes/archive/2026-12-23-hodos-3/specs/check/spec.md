## MODIFIED Requirements

### Requirement: A gate reads the graph
A gate SHALL read nodes, edges, spans and diagnostics of the [graph](/openspec/specs/graph/spec.md) and SHALL NOT name a format (`LinksGate`).
A gate needing a fact the profile in use does not give SHALL report nothing and say so once on standard error.
#### Scenario: A links edge to a missing document
- **WHEN** the graph holds a links edge from `docs/README.md`, line 7, written `rules/style.md`, to no document or file
- **THEN** the finding names `docs/README.md`, line 7 and `link `rules/style.md` reaches no file`
#### Scenario: A format without scenarios
- **WHEN** the profile declares no scenario kind and `hodos check shape` runs
- **THEN** no finding is reported and standard error says once that the profile gives no scenarios
