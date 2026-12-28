## MODIFIED Requirements

### Requirement: A run is scored per case
Each case SHALL be scored on recall, precision and F1 against its gold (`Scorer`). It SHALL also be
scored on the tokens read, those read up to the first gold, the hops and the share of opened nodes that are gold; a control case
on whether it answered naming nothing. No model SHALL judge a run; one transcript SHALL give one score. `hodos nav run` SHALL
print a row per case and the totals, controls apart (`NavRunCommand`, `Report`).
#### Scenario: Half of the gold found with one extra
- **WHEN** the gold holds two requirements and the model names one of them and one other
- **THEN** recall is 0.5 and precision is 0.5
#### Scenario: Nothing named
- **WHEN** the model ends the run naming no requirement
- **THEN** recall is 0 and precision is 0
#### Scenario: A control case answered
- **WHEN** a control case's run names one requirement
- **THEN** the case is scored as not abstained
#### Scenario: One transcript scored twice
- **WHEN** one transcript is scored twice
- **THEN** both scores are equal
