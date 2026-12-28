## MODIFIED Requirements

### Requirement: Open returns one node verbatim
`hodos open <id>` SHALL return the node's own source lines by its span as written, for a requirement its scenarios with it,
trailing blank lines dropped, and nothing else (`Open`, `OpenCommand`). An id no node carries SHALL exit 2 naming it (`Lookup`).
#### Scenario: A requirement
- **WHEN** `open` is given a requirement's canonical id
- **THEN** the answer is that requirement and its scenarios as written, with no other requirement's text
#### Scenario: An unknown id
- **WHEN** `open` is given `check#requirement:no-such-requirement`
- **THEN** the exit code is 2 and standard error names the id

### Requirement: Neighbours follow typed edges
`hodos neighbours <id>` SHALL list the nodes one edge away, sorted by kind then id, a line each of the edge kind, the direction,
`out` or `in`, and the node's id (`Neighbours`, `NeighboursCommand`). An edge whose other end is no node SHALL be left out. `--edge`
SHALL limit the list to one edge kind. An id no node carries SHALL exit 2 naming it.
#### Scenario: What a decision governs
- **WHEN** `neighbours D7 --edge governs` runs and `D7` governs two requirements
- **THEN** the answer lists those two requirements and nothing else
