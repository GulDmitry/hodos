## MODIFIED Requirements

### Requirement: An OpenSpec scenario's clauses are read from its lines
A `GIVEN`, `WHEN` or `THEN` line SHALL give its field. An `AND` line SHALL join the clause before it on a new line.
A `WHEN`, `THEN` or `AND` inside a clause's line SHALL start a clause of its own, one inside a code span never; a code
span SHALL keep its backticks (`ScenarioClauses`).
#### Scenario: A THEN on the line of its WHEN
- **WHEN** a scenario's one line is `**WHEN** a page links a folder **THEN** nothing is reported`
- **THEN** its field `when` holds `a page links a folder` and its field `then` `nothing is reported`
#### Scenario: An AND inside a code span
- **WHEN** a WHEN line holds `` `A AND B` ``
- **THEN** its field `when` holds `` `A AND B` `` in one clause
#### Scenario: A GIVEN line
- **WHEN** a scenario holds a GIVEN and an AND line, then one line holding a WHEN and a THEN
- **THEN** its field `given` holds the first two clauses, its fields `when` and `then` one each
