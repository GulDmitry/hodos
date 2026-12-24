## MODIFIED Requirements

### Requirement: Neighbours follow typed edges
`hodos neighbours <id>` SHALL list the nodes one edge away, sorted by kind then id, a line each of the edge kind, the direction,
`out` or `in`, and the node's id (`Neighbours`, `NeighboursCommand`). An edge whose other end is no node SHALL be left out. `--edge`
SHALL limit the list to one edge kind, in both directions. An id no node carries SHALL exit 2 naming it.
#### Scenario: What a decision governs
- **WHEN** `neighbours D7 --edge governs` runs and `D7` governs two requirements
- **THEN** the answer lists those two requirements and nothing else
#### Scenario: Both directions
- **WHEN** `neighbours D7 --edge mentions` runs, `D7` mentions `R1` and `R2` mentions `D7`
- **THEN** the answer is `mentions out R1` and `mentions in R2`

### Requirement: Every answer stays under its token cap
Each verb SHALL cut its answer at its token cap, `caps.<verb>-tokens`, 2000 by default (unmeasured), on a line border, inside a
line only when that line alone passes the cap (`Capped`). A cut answer SHALL end with a blank line and `continuation: <id>`.
Asking with `--continue <id>` SHALL return the rest, and the parts together SHALL equal the uncut answer.
A cap SHALL be a positive integer; zero or less SHALL exit 2 naming its key (`ConfigurationReader`).
#### Scenario: A long result
- **WHEN** a search result measures 5200 tokens and the cap is 2000
- **THEN** the answer holds at most 2000 tokens and one continuation id
#### Scenario: The rest
- **WHEN** the continuation id is asked until none is returned
- **THEN** the parts joined equal the uncut result
#### Scenario: A cap of zero
- **WHEN** `caps.route-tokens` is 0
- **THEN** a verb exits 2 naming `caps.route-tokens`
