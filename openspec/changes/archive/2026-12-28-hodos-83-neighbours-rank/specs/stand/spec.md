## MODIFIED Requirements

### Requirement: The ceiling ranks by each arm that ranks
`hodos nav ceiling --arms` SHALL rank requirements as the named arm does, from `flat`, `search` and `neighbours`, and call no
model. The arms `flat` and `search` SHALL share one lexical ranking, `flat` differing in what the model reads; the arm
`neighbours` SHALL follow each hit at once with the requirements linked to it, so a link can enter the top k. An arm that
ranks nothing SHALL exit 2 naming it (`Rankings`, `NavCeilingCommand`).
#### Scenario: A requirement only a link reaches
- **WHEN** a requirement matches no query word but a hit links to it
- **THEN** `neighbours` ranks it after the hit and `search` does not rank it
#### Scenario: A link of a high hit
- **WHEN** a hit's linked requirement is one `search` ranks below the next hit
- **THEN** `neighbours` ranks it right after that hit
#### Scenario: An arm that ranks nothing
- **WHEN** `--arms raw` is given
- **THEN** the command exits 2 naming the arm
