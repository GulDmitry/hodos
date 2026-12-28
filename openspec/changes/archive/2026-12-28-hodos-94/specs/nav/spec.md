## MODIFIED Requirements

### Requirement: A two-level arm opens a capability's lines on demand
The variant `two-level` SHALL give the `flat` arm one line per capability, its name and purpose, and list `open` and
`index`; `index` SHALL take `capability` and answer that capability's lines alone, an unknown name refused naming it
(`CapabilityLines`, `VerbTools`). A capability's name SHALL be the folder its id starts with, its purpose its summary or
else its `purpose` field.
#### Scenario: A capability asked
- **WHEN** the arm is `flat+two-level` and the model calls `index` with `check`
- **THEN** it receives the lines of `check`'s requirements and no other's
#### Scenario: An unknown capability
- **WHEN** `index` is called with `zebra` and no capability is named so
- **THEN** it receives a refusal naming `zebra`
#### Scenario: A capability as the compiler writes it
- **WHEN** `check#capability:check` holds no `title` field, no summary and the `purpose` `Holds the gates.`
- **THEN** its line is `check Holds the gates.`, and `index` with `check` is answered, not refused
