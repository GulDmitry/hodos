## MODIFIED Requirements

### Requirement: A requirement and its code move together
For a requirement both revisions hold, a changed fingerprint while no code symbol it names changed, or the reverse,
SHALL be one finding at the requirement; both or neither SHALL be none, as SHALL a requirement naming no code
(`DriftGate`). The finding SHALL be advisory unless `gating` names `drift` (`Gating`).
#### Scenario: A reworded requirement
- **WHEN** a requirement is reworded and the declaration of the code it names is unchanged
- **THEN** one advisory finding names the requirement
#### Scenario: Changed code
- **WHEN** the code a requirement names changes and the requirement's text does not
- **THEN** one advisory finding names the requirement and the code
