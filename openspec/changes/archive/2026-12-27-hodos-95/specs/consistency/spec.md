## MODIFIED Requirements

### Requirement: A model check advises until its precision is measured
`hodos check meaning` SHALL ask a model only on undecided pairs sharing two resolved nodes or more (`ModelCheck`,
`Pairs`). Its findings SHALL be advisory, outside `hodos check`; `gating` naming `meaning` under `meaning.floor` SHALL
exit 2 (`Gating`, [0010](../../../../../../docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
Recall and precision SHALL be stored per model and prompt version (`PrecisionFile`).
#### Scenario: A check set gating too early
- **WHEN** the floor is 0.9, the stored precision is 0.62 and the configuration sets the check gating
- **THEN** the run exits 2 naming the check, 0.62 and 0.9
#### Scenario: A prompt changed
- **WHEN** the prompt version differs from the one its stored precision names
- **THEN** the check runs as advisory whatever the configuration says
#### Scenario: A pair sharing too little
- **WHEN** two requirements share fewer than two resolved nodes
- **THEN** the pair is not sent to the model
#### Scenario: A pair already decided
- **WHEN** a `duplicates` or `outcomes` finding names a pair
- **THEN** the pair is not sent to the model

#### Scenario: A finding of the model check
- **WHEN** the check reports a finding
- **THEN** the finding is marked advisory and the exit code is 0

### Requirement: SHALL against SHALL NOT is a contradiction without a model call
A pair where one requirement says `SHALL` and the other `SHALL NOT`, both followed by the same words up to the end of
the sentence or line, is a contradiction without a model call. A pair whose words differ goes to the model. The
finding of this rule SHALL be advisory whatever `gating` says (`ModelCheck`; unmeasured: its precision against
the 0010 labels is not yet read).
#### Scenario: SHALL against SHALL NOT
- **WHEN** two undecided requirements on the same two nodes say `SHALL` and `SHALL NOT` before the same words
- **THEN** the pair is reported as an advisory contradiction and the model is not called
#### Scenario: Another verb on the same targets
- **WHEN** two undecided requirements on the same two nodes say `SHALL hold` and `SHALL NOT delete`
- **THEN** the pair goes to the model
