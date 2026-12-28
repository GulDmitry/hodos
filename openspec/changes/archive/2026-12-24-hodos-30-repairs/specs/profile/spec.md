## MODIFIED Requirements

### Requirement: OpenSpec is a built-in profile
The profile `openspec` SHALL build one capability per spec, whatever its level-one heading says, with the text under its
`## Purpose` (`CapabilityPurpose`), one requirement per `### Requirement:` heading and one scenario per `#### Scenario:`
with its WHEN and THEN clauses (`ScenarioClauses`). It SHALL build one change per change folder holding a `proposal.md`,
whatever its headings, pointing at each requirement its deltas name (`ChangeDeltas`).
#### Scenario: A spec with two requirements
- **WHEN** `specs/check/spec.md` holds two requirements with three scenarios between them
- **THEN** the graph holds the capability `check`, two requirements and three scenarios, each with its heading path
#### Scenario: A scenario's clauses
- **WHEN** a scenario holds a WHEN, an AND and a THEN line
- **THEN** its field `when` holds the first two clauses and its field `then` the last
#### Scenario: A spec titled in words
- **WHEN** `openspec/specs/cli-init/spec.md` opens with `# CLI Init Specification`
- **THEN** its capability is `cli-init#capability:cli-init` and no `unmatched-structure` names the heading
#### Scenario: An archived change
- **WHEN** an archived change modified one requirement and added another
- **THEN** one change node points at both
#### Scenario: A proposal without a title
- **WHEN** a change's `proposal.md` opens with `## Why` and its delta modifies a requirement a spec holds
- **THEN** the change node exists and its edge is resolved
#### Scenario: A Purpose heading below level two
- **WHEN** a spec has no `## Purpose` and a requirement holds `#### Purpose`
- **THEN** its capability has no field `purpose`

### Requirement: A hook's edge joins two nodes
An edge a hook returns whose `from` or `to` is no node of the tree SHALL be unresolved and SHALL give one
`dangling-reference` naming its reference (`TreeNodes`). An edge whose attribute `declares` is `true` names the node it
creates, as an OpenSpec ADDED delta does: unresolved, it SHALL give no diagnostic.
#### Scenario: A delta naming no requirement
- **WHEN** a change's delta modifies `A route is gone` and no spec holds that requirement
- **THEN** its edge is unresolved and one `dangling-reference` names `Requirement: A route is gone`
#### Scenario: A change folder without a proposal
- **WHEN** a change folder holds a delta and no `proposal.md`
- **THEN** each edge of the delta is unresolved and gives one `dangling-reference`
#### Scenario: A requirement a change adds
- **WHEN** an active change's delta adds `A route is new` and no spec holds it yet
- **THEN** its edge is unresolved and no `dangling-reference` names it

## ADDED Requirements

### Requirement: A profile gives its format's default roots and exemptions
A profile's `defaults` SHALL give the roots and the exemptions a tree of its format starts from (`ProfileDefaults`); the key
`roots` or `exempt` of `hodos.yml`, when written, SHALL replace that default, and with neither the roots SHALL be `README.md`
(`ConfigurationReader`). The profile `openspec` SHALL root `README.md`, every spec and every active change, and SHALL exempt
archived changes from every gate: OpenSpec finds a spec by its folder, and an archive is never edited.
#### Scenario: An active change nothing links
- **WHEN** a tree has no `hodos.yml` and nothing links `openspec/changes/abc-42/proposal.md`
- **THEN** `reachable` reports nothing for it
#### Scenario: A finding in an archived change
- **WHEN** a tree has no `hodos.yml` and an archived change's delta names a requirement no spec holds
- **THEN** nothing is reported for it
#### Scenario: Roots written in the configuration
- **WHEN** `hodos.yml` names the roots `[AGENTS.md]`
- **THEN** the roots are `AGENTS.md` alone

### Requirement: An OpenSpec scenario's clauses are read from its lines
An `AND` line SHALL join the clause before it on a new line; a `THEN` or `AND` inside a clause's line SHALL start a clause
of its own, one inside a code span never (`ScenarioClauses`).
#### Scenario: A THEN on the line of its WHEN
- **WHEN** a scenario's one line is `**WHEN** a page links a folder **THEN** nothing is reported`
- **THEN** its field `when` holds `a page links a folder` and its field `then` `nothing is reported`
#### Scenario: An AND inside a code span
- **WHEN** a WHEN line holds `` `A AND B` ``
- **THEN** its field `when` holds `A AND B` in one clause
