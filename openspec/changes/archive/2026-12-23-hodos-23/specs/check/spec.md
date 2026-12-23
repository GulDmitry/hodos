## MODIFIED Requirements

### Requirement: Every requirement has a scenario
`hodos check shape` SHALL report a requirement with no scenario, a scenario with no WHEN or no THEN, and a spec with no Purpose (`ShapeGate`).
The shape SHALL be read from the graph the profile built, so another format brings its own: a scenario lies inside its
requirement's span, its clauses are the fields `when` and `then`, a capability's Purpose its field `purpose`.
A profile giving no scenario kind SHALL get no requirement finding and one notice; so SHALL a field no node of its kind carries.
#### Scenario: A requirement without a scenario
- **WHEN** a spec holds `### Requirement: A link reaches a file` followed by no `#### Scenario:`
- **THEN** the finding names the requirement
#### Scenario: A scenario without an outcome
- **WHEN** a scenario holds a WHEN and no THEN
- **THEN** the finding names the scenario
#### Scenario: A spec without a Purpose
- **WHEN** a spec holds no `## Purpose`
- **THEN** the finding names the spec
#### Scenario: A format without scenarios
- **WHEN** the profile gives no scenario kind
- **THEN** nothing is reported and one notice says so
