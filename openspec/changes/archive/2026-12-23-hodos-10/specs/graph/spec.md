## MODIFIED Requirements

### Requirement: A private scope hides its ids
An id declared in a scope that does not export SHALL be visible only inside that scope (`ScopeGraph`).
#### Scenario: A local id mentioned from outside
- **WHEN** a change file declares the local id `T3` and another file mentions `T3`
- **THEN** that mention is a `dangling-reference`
#### Scenario: A private file seen from its folder
- **WHEN** a private file scope declares `T3` in a namespace reaching its folder
- **THEN** `T3` is not visible from the folder
#### Scenario: A private file's id qualified from outside
- **WHEN** a page of the folder mentions `T3` qualified by the private file's alias
- **THEN** the mention is a `dangling-reference`
