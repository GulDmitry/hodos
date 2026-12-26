## MODIFIED Requirements

### Requirement: The node kinds are closed
A node SHALL be a document, section, capability, requirement, scenario, change, decision, rule, term, code symbol, test, entity,
field, state, transition, operation, message, screen, UI state, copy key, component, system, container, instance,
repository or context ([0008](../../../../../../docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
A fragment holding another kind SHALL be refused, naming the kind and its source (`NodeKind`).
#### Scenario: A node kind nobody declared
- **WHEN** a fragment holds a node of kind `question`
- **THEN** the build fails naming `question` and the fragment's source
#### Scenario: A system of the architecture model
- **WHEN** a fragment holds a node of kind `system`
- **THEN** the graph holds it

### Requirement: The edge kinds are closed
An edge SHALL be one of links, mentions, defines, governs, tests, supersedes, specifies, realizes, persists, exposes, emits,
consumes, renders, depends-on, part-of, runs and owns. A fragment holding another kind SHALL be refused, naming the kind and
its source (`EdgeKind`).
#### Scenario: An edge kind nobody declared
- **WHEN** a fragment holds an edge of kind `blocks`
- **THEN** the build fails naming `blocks` and the fragment's source
#### Scenario: A repository owning a container
- **WHEN** a fragment holds an edge of kind `owns`
- **THEN** the graph holds it
