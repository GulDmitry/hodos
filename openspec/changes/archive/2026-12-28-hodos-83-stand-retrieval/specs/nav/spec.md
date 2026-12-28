## ADDED Requirements

### Requirement: The ceiling reports the reciprocal rank
`hodos nav ceiling` SHALL print, after its lines for each k, the mean reciprocal rank of the cases with gold: the inverse of
the rank of a case's first gold requirement, zero when none is ranked (`Ceiling`).
#### Scenario: Gold ranked third
- **WHEN** a case's one gold ranks third
- **THEN** its reciprocal rank is 0.33
#### Scenario: Gold not ranked
- **WHEN** a case's gold is absent from the ranking
- **THEN** its reciprocal rank is 0

### Requirement: The ceiling ranks by each arm that ranks
`hodos nav ceiling --arms` SHALL rank requirements as the named arm does, from `flat`, `search` and `neighbours`, and call no
model; the arm `neighbours` SHALL place the requirements linked to a hit after every hit. An arm that ranks nothing SHALL
exit 2 naming it (`Rankings`, `NavCeilingCommand`).
#### Scenario: A requirement only a link reaches
- **WHEN** a requirement matches no query word but a hit links to it
- **THEN** `neighbours` ranks it after the hit and `search` does not rank it
#### Scenario: An arm that ranks nothing
- **WHEN** `--arms raw` is given
- **THEN** the command exits 2 naming the arm

### Requirement: The ceiling writes one row a case and arm
`hodos nav ceiling --format tsv` SHALL write a header, then one row for each case with gold and each arm (`Ceiling`). A
row holds the case's corpus (the tree's folder when the case names none), the arm, the case and its reciprocal rank. For
each k it then holds 1 when all the case's gold is in the top k, else 0.
#### Scenario: Gold ranked third under search
- **WHEN** a case's one gold ranks third under `search` with k 5 and 2
- **THEN** its row reads reciprocal rank 0.33, found 1 at k 5 and 0 at k 2

### Requirement: Cases are drafted from edges
`hodos nav draft --edges <kinds>` SHALL write, besides one case per archived change, one draft case for each node that is
not a requirement and has edges of those kinds to requirements. The case's task SHALL be the node's title, holding no
title or id of a target, and its gold SHALL be the targets. A removed target and a node with no title SHALL draft nothing;
an unknown edge kind SHALL exit 2 naming it (`EdgeCases`).
#### Scenario: A decision governing two requirements
- **WHEN** a decision has `governs` edges to two requirements and `--edges governs` is given
- **THEN** one draft case holds both as gold
#### Scenario: An edge of another kind
- **WHEN** the only edge is `links` and `--edges governs` is given
- **THEN** no case is drafted
#### Scenario: A title naming its gold
- **WHEN** a decision's title holds the title of a requirement it governs
- **THEN** the drafted task holds the title without it
