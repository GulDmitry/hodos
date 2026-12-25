## ADDED Requirements

### Requirement: A check compares with the revision it is given
`hodos check --since <revision>` SHALL read that revision as its own tree and give it to every gate needing two
revisions (`ChangeGates`); without it each such gate SHALL give one notice and no finding.
#### Scenario: No earlier revision
- **WHEN** `hodos check drift` runs without `--since`
- **THEN** it gives one notice and no finding

### Requirement: A requirement and its code move together
For a requirement both revisions hold, a changed fingerprint while no code symbol it names changed, or the reverse,
SHALL be one finding at the requirement; both or neither SHALL be none, as SHALL a requirement naming no code
(`DriftGate`). The finding SHALL be advisory unless `drift.gating` is true.
#### Scenario: A reworded requirement
- **WHEN** a requirement is reworded and the declaration of the code it names is unchanged
- **THEN** one advisory finding names the requirement
#### Scenario: Changed code
- **WHEN** the code a requirement names changes and the requirement's text does not
- **THEN** one advisory finding names the requirement and the code

### Requirement: A reviewed link turns suspect when its specification changes
`hodos check --stamp` SHALL write `hodos-stamps.json`, sorted, holding each `tests`, `realizes`, `specifies` and code
`mentions` link with the fingerprint of its specification end (`StampsFile`). A stamped link whose specification end
has another fingerprint SHALL be suspect, and a stamp whose link is gone stale (`StampsGate`); an unstamped link SHALL
give no finding, and no stamps file one notice.
#### Scenario: A suspect link
- **WHEN** a requirement is reworded after its link was stamped
- **THEN** the link is reported suspect until `--stamp` runs again

### Requirement: Impact names what a change reaches
`hodos impact <path or symbol>...` or `hodos impact --since <revision>` SHALL list, sorted, each requirement naming a
symbol a touched file declares, each capability whose `governs` glob matches a touched file and each node linking a
touched page, with its reason; `--format json` SHALL print one document (`Impact`, `ImpactCommand`).
#### Scenario: A touched file
- **WHEN** a file declaring a symbol a requirement names is touched
- **THEN** the requirement is listed with that symbol as its reason
