## MODIFIED Requirements

### Requirement: The ceiling ranks by each arm that ranks
`hodos nav ceiling --arms` SHALL rank as the named arm, `flat`, `search` or `neighbours`, and call no model; `flat` and
`search` share one lexical ranking. `neighbours` SHALL keep search's list and append the requirements its hits link to,
then those two hops away through a shared code symbol or change, each once. An arm that ranks nothing SHALL exit 2 naming
it (`Rankings`, `NavCeilingCommand`).
#### Scenario: A requirement only a link reaches
- **WHEN** a requirement matches no query word but a hit links to it
- **THEN** `neighbours` ranks it after search's list and `search` does not rank it
#### Scenario: A link of a high hit
- **WHEN** a hit's linked requirement is one `search` ranks below the next hit
- **THEN** `neighbours` keeps it where `search` ranks it
#### Scenario: Two hops through a shared symbol
- **WHEN** a hit and a requirement both link to one code symbol or one change
- **THEN** `neighbours` appends that requirement after search's list, once
#### Scenario: An arm that ranks nothing
- **WHEN** `--arms raw` is given
- **THEN** the command exits 2 naming the arm
