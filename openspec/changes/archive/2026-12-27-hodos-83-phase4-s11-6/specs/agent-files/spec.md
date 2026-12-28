## RENAMED Requirements
- FROM: `### Requirement: No linter installed gives one notice`
- TO: `### Requirement: A linter not found or stopped gives one notice`

## MODIFIED Requirements

### Requirement: A pinned linter version is the one that ran
When `agents.version` pins the linter, a version that differs from the one that ran, or no linter at all, SHALL be one
gating finding at `hodos.yml` naming both, and no notice; a run that was stopped SHALL give the one notice of its
requirement and no finding (`AgentsGate`).
#### Scenario: Another version ran
- **WHEN** `agents.version` is `0.66.2` and agnix `0.67.0` ran
- **THEN** one gating finding at `hodos.yml` names both versions
#### Scenario: A pin with no linter
- **WHEN** `agents.version` is `0.66.2` and no agnix is on the PATH
- **THEN** one gating finding at `hodos.yml` names the pin
#### Scenario: A pinned linter past its limit
- **WHEN** `agents.version` is `0.66.2` and agnix passes its time limit
- **THEN** the `agents` gate gives the one notice naming the time limit and no finding
