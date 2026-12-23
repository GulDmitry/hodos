## MODIFIED Requirements

### Requirement: Every answer stays under its token cap
Each verb SHALL cut its answer at its token cap, `caps.<verb>-tokens`, 2000 by default (unmeasured), on a line border, inside a
line only when that line alone passes the cap (`Capped`). A cut answer SHALL end with a blank line and `continuation: <id>`.
Asking with `--continue <id>` SHALL return the rest, and the parts together SHALL equal the uncut answer.
#### Scenario: A long result
- **WHEN** a search result measures 5200 tokens and the cap is 2000
- **THEN** the answer holds at most 2000 tokens and one continuation id
#### Scenario: The rest
- **WHEN** the continuation id is asked until none is returned
- **THEN** the parts joined equal the uncut result

## ADDED Requirements

### Requirement: A continuation id holds its whole question
A continuation id SHALL encode the verb, its arguments, the offset and the index's hash, so no state is kept between calls
(`Continuation`). An id asked after the index changed, or of another verb, SHALL exit 2 saying so and print no part (`Answering`).
#### Scenario: The index changed
- **WHEN** a continuation id is asked after the index changed
- **THEN** the answer says the index changed and names no partial result
