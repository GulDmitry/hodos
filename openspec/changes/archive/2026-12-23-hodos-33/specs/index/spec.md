## MODIFIED Requirements

### Requirement: The flat index is one line per requirement
The flat index SHALL hold one line per requirement, sorted by canonical id: the id, a space and its summary, on one level with no
nested page (`FlatIndex`). `hodos index` SHALL print it, and SHALL fail naming the measured size and the cap when it passes its
token cap, `caps.flat-index-tokens`, 8000 by default. A token SHALL count four characters, rounded up (unmeasured).
`./gradlew gate` SHALL index hodos's own specs (`indexOwn`).
#### Scenario: Three requirements
- **WHEN** the tree holds three requirements
- **THEN** the flat index holds three lines, each an id and a summary
#### Scenario: An index past its cap
- **WHEN** the cap is 8000 tokens and the flat index measures 9400
- **THEN** `hodos index` exits 1 naming 9400 and 8000
#### Scenario: A requirement added
- **WHEN** a requirement is added
- **THEN** only its line is new in the flat index
