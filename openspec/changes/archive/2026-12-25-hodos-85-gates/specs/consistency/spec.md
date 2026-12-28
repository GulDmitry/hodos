## MODIFIED Requirements

### Requirement: No superseded decision is cited
`hodos check supersession` SHALL report a mention of a decision a `supersedes` edge points at (`SupersessionGate`); a
cycle of such edges is the `cycles` gate's.
A mention inside the superseding decision itself, on a line also citing it, or dated by its profile SHALL NOT be reported.
A profile giving no decision node SHALL give one notice and no finding.
#### Scenario: A citation of a replaced decision
- **WHEN** decision `D7` supersedes `D3` and a requirement cites `D3`
- **THEN** the finding names the requirement, `D3` and `D7`
#### Scenario: The successor names its predecessor
- **WHEN** `D7` supersedes `D3` and `D7` itself mentions `D3`
- **THEN** nothing is reported
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** nothing is reported by this gate: the `cycles` gate names the cycle
#### Scenario: Beside its successor
- **WHEN** `D7` supersedes `D3` and one line of a requirement cites both
- **THEN** nothing is reported for that line
#### Scenario: A dated answer
- **WHEN** `D7` supersedes `D3` and a line reads `answered on 2026-11-02 (D3)` under a pattern dating it
- **THEN** nothing is reported: the line states what held at its date
