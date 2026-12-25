## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: Code is compared as the language prints it
A code symbol SHALL be compared by its text as the language prints it, comments and formatting left out: a member
anchor by its declarations, a type anchor by its signature and its members, sorted (`JavaMembers`).
#### Scenario: Another member changed
- **WHEN** a requirement names `Ledger#post` and only `Ledger#refund` changes
- **THEN** no finding names the requirement
#### Scenario: A type reformatted
- **WHEN** the type a requirement names only gains comments, is wrapped anew or reorders its members
- **THEN** no finding names the requirement
