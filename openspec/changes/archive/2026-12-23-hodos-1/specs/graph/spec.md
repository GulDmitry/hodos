## MODIFIED Requirements

### Requirement: The node kinds are closed
A node SHALL be a document, section, capability, requirement, scenario, change, decision, rule, term, code symbol, test, entity,
field, state, transition, operation, message, screen, UI state, copy key or component ([0008](../../../../../../docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
A fragment holding another kind SHALL be refused, naming the kind and its source (`NodeKind`).
#### Scenario: A node kind nobody declared
- **WHEN** a fragment holds a node of kind `question`
- **THEN** the build fails naming `question` and the fragment's source

### Requirement: The edge kinds are closed
An edge SHALL be one of links, mentions, defines, governs, tests, supersedes, specifies, realizes, persists, exposes, emits,
consumes, renders and depends-on. A fragment holding another kind SHALL be refused, naming the kind and its source (`EdgeKind`).
#### Scenario: An edge kind nobody declared
- **WHEN** a fragment holds an edge of kind `blocks`
- **THEN** the build fails naming `blocks` and the fragment's source

### Requirement: A node has one canonical id and a source span
Every node SHALL carry a canonical id, its kind, its layer and the span of its source: file, first and last line (`Node`).
A canonical id SHALL be built from the node's scope and its declared id or title slug, never from its position (`CanonicalId`).
Two nodes with one canonical id SHALL give one `duplicate-id` diagnostic naming both sources (`GraphBuilder`).
#### Scenario: A requirement moves inside its file
- **WHEN** a requirement is moved below another one and nothing else changes
- **THEN** its canonical id is unchanged
#### Scenario: Two requirements with one slug
- **WHEN** one capability holds two requirements titled `A link reaches a file`
- **THEN** one `duplicate-id` diagnostic names both spans

### Requirement: The same tree gives the same graph
The graph SHALL hold its nodes sorted by canonical id and its edges by source, kind, target and span (`Graph`).
#### Scenario: Built twice
- **WHEN** the graph is built twice over an unchanged tree
- **THEN** both builds are equal, node for node and edge for edge
