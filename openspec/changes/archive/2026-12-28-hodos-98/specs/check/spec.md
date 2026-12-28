## ADDED Requirements

### Requirement: A gate reads the tree a page at a time or names why not
A gate SHALL be a `PageGate`, run once a page over what that page holds, or a `TreeGate` reading the whole graph.
A `TreeGate` SHALL carry its reason in its own class; a run's gate descriptions SHALL hold that reason (`GateDescriptions`,
`GateReadsTest`). A page SHALL be every file holding a node, an edge or a diagnostic (`SpecTree`). A page gate's
findings SHALL equal those of its whole-tree run; over a tree of no page it SHALL run once and give its notice.
#### Scenario: A page gate calls the whole graph
- **WHEN** a class implementing `PageGate` asks the tree for its whole graph
- **THEN** a rule test fails naming the class
#### Scenario: A gate reads the whole tree
- **WHEN** a gate asks the tree for its whole graph and is no `TreeGate`
- **THEN** a rule test fails naming the class
#### Scenario: The gate list
- **WHEN** a run's gates are described
- **THEN** each whole-tree gate's description holds its reason
#### Scenario: Page by page
- **WHEN** a page gate runs over each page of a stand tree
- **THEN** its findings equal those of one run over the whole tree
#### Scenario: An empty tree
- **WHEN** a page gate runs over a tree with no page
- **THEN** it gives its tree-level notice once
#### Scenario: A larger tree
- **WHEN** a page gate runs over a generated tree ten times larger
- **THEN** it opens each source once and allocates at most twice the bytes a page
