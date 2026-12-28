## ADDED Requirements

### Requirement: SHALL against SHALL NOT is a contradiction without a model call
A pair where one requirement says `SHALL` and the other `SHALL NOT` is reported as a contradiction without a model call
(`ModelCheck`; unmeasured: its precision against the 0010 labels is not yet read).
#### Scenario: SHALL against SHALL NOT
- **WHEN** two undecided requirements on the same two nodes say `SHALL` and `SHALL NOT`
- **THEN** the pair is reported as a contradiction and the model is not called
