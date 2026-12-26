## MODIFIED Requirements

### Requirement: No edge kind forms a cycle
`hodos check cycles` SHALL report each strongly connected component of resolved edges of one kind, every kind but
`links` and `mentions`, that holds a cycle (`CyclesGate`). The finding names the kind and every id sorted, at the first
id's span; cycles sharing a node are one component. A `depends-on` component of containers only SHALL be advisory.
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names `supersedes`, `D3` and `D7`
#### Scenario: Pages linking each other
- **WHEN** two pages link each other
- **THEN** nothing is reported
#### Scenario: Two containers calling each other
- **WHEN** `Shop/Web` depends on `Shop/Api` and `Shop/Api` on `Shop/Web`
- **THEN** one advisory finding names `depends-on`, `Shop/Api` and `Shop/Web`
#### Scenario: Two cycles sharing a node
- **WHEN** `A` and `B` supersede each other and `A`, `C` and `D` supersede each other in a ring
- **THEN** one finding names `supersedes`, `A`, `B`, `C` and `D`

### Requirement: SHALL against SHALL NOT is a contradiction without a model call
A pair where one requirement says `SHALL` and the other `SHALL NOT`, both followed by the same words up to the end of
the sentence or line, is a contradiction without a model call. A pair whose words differ goes to the model. The
finding of this rule SHALL be advisory whatever `meaning.gating` says (`ModelCheck`; unmeasured: its precision against
the 0010 labels is not yet read).
#### Scenario: SHALL against SHALL NOT
- **WHEN** two undecided requirements on the same two nodes say `SHALL` and `SHALL NOT` before the same words
- **THEN** the pair is reported as an advisory contradiction and the model is not called
#### Scenario: Another verb on the same targets
- **WHEN** two undecided requirements on the same two nodes say `SHALL hold` and `SHALL NOT delete`
- **THEN** the pair goes to the model

### Requirement: No superseded decision is cited
`hodos check supersession` SHALL report a mention of a decision a `supersedes` edge points at (`SupersessionGate`); a
cycle of such edges is the `cycles` gate's.
A mention inside the superseding decision itself, on a line also citing it, or dated by its profile SHALL NOT be reported;
a dated mention is exempt whatever its date, the gate comparing no date with the superseding decision's.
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
