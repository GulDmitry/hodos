## MODIFIED Requirements

### Requirement: A case names a task and its gold requirements
A case SHALL be a YAML file naming a task and its gold (`CaseReader`). It SHALL hold an id, a task of one
sentence and the identifiers of the requirements the task needs. A control case SHALL hold no gold, and a case with no gold
SHALL be a control: the right answer names nothing.
A case naming a requirement the tree does not hold SHALL fail the run before any model is called (`NavRun`).
#### Scenario: A case with a stale requirement
- **WHEN** a case names the requirement `check#Every anchor reaches a heading` and the spec no longer holds it
- **THEN** the run stops naming the case and the requirement, and no model is called
#### Scenario: A control case
- **WHEN** a case holds an empty gold list and `class: control`
- **THEN** it is read as a control case
#### Scenario: No gold and no control mark
- **WHEN** a case holds an empty gold list and another class
- **THEN** reading fails naming the case

## ADDED Requirements

### Requirement: A case says what it tests
A case SHALL say what it tests (`CaseReader`). Its class SHALL be `single`, `several`, `distractor` or `control`, and it SHALL
name either `owes`, the hodos requirement it tests, or `gap`, what the specification lacks. It MAY name its corpus and commit;
it SHALL be a draft unless it says `draft: false`.
#### Scenario: Neither owes nor gap
- **WHEN** a case names neither `owes` nor `gap`
- **THEN** reading fails naming the case
