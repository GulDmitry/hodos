## MODIFIED Requirements

### Requirement: Scopes and namespaces say where an id lives and how far it reaches
A profile SHALL declare its scopes: the corpus, a folder, a file or a file of one role.
Each scope SHALL have one parent and SHALL be private when it does not export.
Per namespace, it SHALL declare the scope an id is declared in and the scope it reaches (`Scopes`).
A namespaced node's canonical id SHALL be `<declared-in scope>#<namespace>:<id>` (`NodeRules`).
A node's field `aliases`, split at commas, SHALL declare each alias as a further name of that node in its namespace (`Declaration`).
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
#### Scenario: A mention of an alias
- **WHEN** the term `ledger` holds the field `aliases` with `book, journal` and a page mentions `journal` in the namespace `term`
- **THEN** the mention binds to `ledger`
