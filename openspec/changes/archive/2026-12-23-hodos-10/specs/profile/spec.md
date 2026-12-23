## MODIFIED Requirements

### Requirement: Scopes and namespaces say where an id lives and how far it reaches
A profile SHALL declare its scopes: the corpus, a folder, a file or a file of one role.
Each scope SHALL have one parent and SHALL be private when it does not export.
Per namespace, it SHALL declare the scope an id is declared in and the scope it reaches (`Scopes`).
A namespaced node's canonical id SHALL be `<declared-in scope>#<namespace>:<id>` (`NodeRules`).
A folder scope SHALL be the file's first folder under the tree root, as OpenSpec's `specs/<capability>/` (`ScopeIds`).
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

## ADDED Requirements

### Requirement: A scope a rule names is declared
Loading SHALL fail, naming the scope or file id and its place (`ScopeLint`), on:
- a scope a rule names and none declares;
- a `reach` that holds no `declared-in`, a scope that is its own ancestor, or one with a parent and no `from`;
- a `from` that is no directory, file or file of one role, or a source file id none declares.
#### Scenario: A scope nothing declares
- **WHEN** a namespace is `declared-in: folde` and the profile declares only `corpus` and `folder`
- **THEN** loading fails naming `folde`
#### Scenario: A reach below its declaration
- **WHEN** a namespace is declared in `corpus` and reaches `folder`
- **THEN** loading fails naming `folder`
