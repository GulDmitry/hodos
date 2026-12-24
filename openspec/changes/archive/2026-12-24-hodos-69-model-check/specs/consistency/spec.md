## MODIFIED Requirements

### Requirement: A model check advises until its precision is measured
`hodos check meaning` SHALL ask a model only on undecided pairs sharing two resolved nodes or more (`ModelCheck`).
A pair is undecided when no `duplicates` or `outcomes` finding names it (`Pairs`). Its findings SHALL be advisory,
outside `hodos check`; `meaning.gating` under `meaning.floor` SHALL exit 2
([0010](../../../../../../docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
Recall (`Mutants`) and precision SHALL be stored per model and prompt version (`PrecisionFile`).
#### Scenario: A check set gating too early
- **WHEN** the floor is 0.9, the stored precision is 0.62 and the configuration sets the check gating
- **THEN** the run exits 2 naming the check, 0.62 and 0.9
#### Scenario: A prompt changed
- **WHEN** the prompt version differs from the one its stored precision names
- **THEN** the check runs as advisory whatever the configuration says
#### Scenario: A pair sharing too little
- **WHEN** two requirements share fewer than two resolved nodes
- **THEN** the pair is not sent to the model
#### Scenario: A finding of the model check
- **WHEN** the check reports a finding
- **THEN** the finding is marked advisory and the exit code is 0
