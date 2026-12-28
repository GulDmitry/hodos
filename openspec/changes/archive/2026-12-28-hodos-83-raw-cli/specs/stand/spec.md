## MODIFIED Requirements

### Requirement: A comparison reports three metrics
A comparison SHALL pair one hodos arm's runs with the baseline `raw` by case (`Comparison`) and report three metrics.
Precision holds when f1 and precision are not lower. Tokens hold when billed tokens are lower. The weaker model holds
when the arm's f1 and precision are not lower than a stronger baseline's. hodos wins when the first two hold. Under 20 cases with gold a row says
`few cases`.
#### Scenario: Equal f1 and lower tokens
- **WHEN** the hodos arm's f1 equals the baseline's and its billed tokens are lower
- **THEN** the report reads precision `holds`, tokens `holds`
#### Scenario: Controls among the cases
- **WHEN** the arm holds 20 cases, 2 of them controls
- **THEN** the report reads 18 with gold and `few cases`
#### Scenario: No stronger model
- **WHEN** no stronger-model run is given
- **THEN** the weaker-model row reads `unmeasured`
#### Scenario: Different case sets
- **WHEN** the baseline and the arm hold different case sets, one case twice, or more than one arm in a folder
- **THEN** `hodos nav score` exits 2 naming them
