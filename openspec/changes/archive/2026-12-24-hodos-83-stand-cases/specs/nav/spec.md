## MODIFIED Requirements

### Requirement: A case says what it tests
A case SHALL say what it tests (`CaseReader`). Its class SHALL be `single`, `several`, `distractor` or `control`, and it SHALL
name either `owes`, the hodos requirement it tests, or `gap`, what the specification lacks. It MAY name its corpus and commit,
and `row`, the read-first row it stands for, which no run reads; it SHALL be a draft unless it says `draft: false`.
#### Scenario: Neither owes nor gap
- **WHEN** a case names neither `owes` nor `gap`
- **THEN** reading fails naming the case
#### Scenario: A read-first row
- **WHEN** a case names `row` beside its other keys
- **THEN** it is read as the same case without it
