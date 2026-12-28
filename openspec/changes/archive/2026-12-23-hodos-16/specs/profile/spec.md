## MODIFIED Requirements

### Requirement: Scopes and namespaces say where an id lives and how far it reaches
A profile SHALL declare its scopes: the corpus, a folder, a file or a file of one role.
Each scope SHALL have one parent and SHALL be private when it does not export.
Per namespace, it SHALL declare the scope an id is declared in and the scope it reaches (`Scopes`).
A namespaced node's canonical id SHALL be `<declared-in scope>#<namespace>:<id>` (`NodeRules`).
#### Scenario: A nested file is in its capability folder
- **WHEN** the namespace `local` is declared in a file scope whose parent is `folder`
- **THEN** an id of `billing/deltas/refund.md` reaches `billing`
#### Scenario: Two namespaces in one folder
- **WHEN** a page of `billing` declares section 7 and requirement 7 in two namespaces
- **THEN** they are two nodes with two canonical ids and no `duplicate-id`
#### Scenario: Sections unique per folder
- **WHEN** the namespace `section` is declared in and reaches `folder`
- **THEN** section 7 of `billing` and section 7 of `shipping` are two nodes with two canonical ids and no `duplicate-id`
#### Scenario: One folder declares a section twice
- **WHEN** two pages of `billing` each declare section 7
- **THEN** one `duplicate-id` diagnostic names both spans

### Requirement: What a profile cannot express is a named hook
A profile SHALL list each Java hook it needs by name under `hooks`; a hook SHALL be found by `ServiceLoader` (`InstalledHooks`),
and a listed hook that is not installed SHALL fail loading, naming it.
A hook (`Hook`) SHALL be given a file, its role and the nodes its rules built, and SHALL return the file's nodes and the edges it
adds (`FileNodes`).
A profile SHALL hold no conditional, variable or loop, and a built-in profile SHALL list three hooks at most.
#### Scenario: A hook that is not installed
- **WHEN** a profile lists the hook `delta-headers` and no such hook is installed
- **THEN** loading fails naming `delta-headers`
#### Scenario: A hook replacing nodes
- **WHEN** a hook returns no node for a file whose heading rule built one
- **THEN** the graph holds no node of that file, and the hook's kinds are kinds of the tree
#### Scenario: The built-in profile's hooks
- **WHEN** the profile `openspec` is loaded
- **THEN** it lists three hooks at most

### Requirement: OpenSpec is a built-in profile
The profile `openspec` SHALL build one capability per spec with the text under its `## Purpose` (`CapabilityPurpose`) and
one requirement per `### Requirement:` heading. It SHALL build one scenario per `#### Scenario:` with its WHEN and THEN clauses
(`ScenarioClauses`), and one change per change folder pointing at each requirement its deltas name (`ChangeDeltas`).
An `AND` line SHALL join the clause before it on a new line.
#### Scenario: A spec with two requirements
- **WHEN** `specs/check/spec.md` holds two requirements with three scenarios between them
- **THEN** the graph holds the capability `check`, two requirements and three scenarios, each with its heading path
#### Scenario: A scenario's clauses
- **WHEN** a scenario holds a WHEN, an AND and a THEN line
- **THEN** its field `when` holds the first two clauses and its field `then` the last
#### Scenario: An archived change
- **WHEN** an archived change modified one requirement and added another
- **THEN** one change node points at both
#### Scenario: A Purpose heading below level two
- **WHEN** a spec has no `## Purpose` and a requirement holds `#### Purpose`
- **THEN** its capability has no field `purpose`

## ADDED Requirements

### Requirement: A heading's node carries its heading path
A node a heading rule builds SHALL carry the field `path`: the heading texts from the top down to its own, joined by ` > `
(`HeadingSelect`).
#### Scenario: A heading path
- **WHEN** `### 2.1 Refunds` stands under `## 2. Orders` under `# 1 Billing`
- **THEN** its node's path is `1 Billing > 2. Orders > 2.1 Refunds`

### Requirement: A folder scope is the first folder below its prefix
A `from: directory` scope SHALL be the first folder below the first of its `under` prefixes the file's path starts with, else
the file's first folder under the tree root (`ScopeIds`).
#### Scenario: A capability folder below a prefix
- **WHEN** a folder scope holds `under: [openspec/specs/]` and a file is `openspec/specs/check/spec.md`
- **THEN** the file is in the scope `check`

### Requirement: OpenSpec ids follow the capability folder
A capability's id SHALL be `<capability>#capability:<capability>`, a requirement's `<capability>#requirement:<title slug>`,
a scenario's `<requirement id>/<title slug>` and a change's `<folder above>#change:<change folder>` (`OpenSpecProfile`).
#### Scenario: A scenario's id
- **WHEN** the capability `check` holds the requirement `A link reaches a file` with the scenario `A broken link`
- **THEN** the scenario's id is `check#requirement:a-link-reaches-a-file/a-broken-link`

### Requirement: A hook's edge joins two nodes
An edge a hook returns whose `from` or `to` is no node of the tree SHALL be unresolved and SHALL give one
`dangling-reference` naming its reference (`TreeNodes`).
#### Scenario: A delta naming no requirement
- **WHEN** a change's delta modifies `A route is gone` and no spec holds that requirement
- **THEN** its edge is unresolved and one `dangling-reference` names `Requirement: A route is gone`
#### Scenario: A change folder without a proposal
- **WHEN** a change folder holds a delta and no `proposal.md`
- **THEN** each edge of the delta is unresolved and gives one `dangling-reference`

### Requirement: A profile test without its fixtures is a usage error
`hodos profile test` SHALL exit 2 naming the missing path when the profile has no `fixtures/` folder or a fixture has no
`expected.graph.yml` (`Fixtures`).
#### Scenario: A fixture without its expected graph
- **WHEN** the fixture `rows` holds no `expected.graph.yml`
- **THEN** the exit code is 2 and the error names `fixtures/rows/expected.graph.yml`
