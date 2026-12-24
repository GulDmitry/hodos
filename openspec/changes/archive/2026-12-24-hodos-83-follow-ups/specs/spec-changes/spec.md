## MODIFIED Requirements

### Requirement: A behaviour change carries its change
A commit changing what hodos does SHALL carry `openspec/changes/archive/<date>-<task>/`, its delta already folded into the specs.
The change SHALL be named after its backlog task, hold a `proposal.md` and validate strictly before it is archived.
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
