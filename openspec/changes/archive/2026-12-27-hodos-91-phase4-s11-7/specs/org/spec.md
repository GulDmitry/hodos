## ADDED Requirements

### Requirement: A code fact id carries its mount
A fact read from a mount's code SHALL carry the mount id after its layer, so two mounts never give one id (`MountedLayer`).
A word SHALL name the fact whole or with the mount as a prefix; a request matching an operation of two mounts SHALL stay one
`ambiguous-call`.
#### Scenario: Two mounts serving one path
- **WHEN** the mounts `shop` and `billing` both serve `GET /health`
- **THEN** the pages list `#operation:spring:billing/GET /health` and `#operation:spring:shop/GET /health`, and no `duplicate-id`
#### Scenario: A request matching both
- **WHEN** a third mount sends `GET /health`
- **THEN** no edge is added and one `ambiguous-call` names the request

## MODIFIED Requirements

### Requirement: A field two layers name is two facts
A table column read by two layers of one mount SHALL give one fact id a layer, never one merged or duplicated id (`FieldFact`).
#### Scenario: A column in SQL and in an entity
- **WHEN** the layers `schema` and `jpa` of the mount `shop` both read `orders.total`
- **THEN** the page lists `#field:jpa:shop/orders.total` and `#field:schema:orders.total`

### Requirement: A mount's files are read under its id
A mount's files SHALL be read under its id as a path prefix, beside the tree's own (`MountedTree`). It SHALL leave out
what the mount's gitignore and `org.ignore` leave out, binary files and test sources, and never read a path or link
leaving the mount. A mount naming no directory SHALL fail naming its key, two mounts of one remote naming both.
#### Scenario: A file of a mount
- **WHEN** the mount `web` holds `src/App.java`
- **THEN** the tree reads it as `web/src/App.java`
#### Scenario: A test source
- **WHEN** the mount holds `src/test/java/AppTest.java`
- **THEN** no layer reads its text
#### Scenario: A test source of another stack
- **WHEN** the mount holds `AppTest.php`, `test/Module.php`, `app.test.ts`, `src/integrationTest/X.java` and `src/testFixtures/Y.java`
- **THEN** no layer reads their text
#### Scenario: A missing directory
- **WHEN** `org.mounts.web.path` names `../missing`
- **THEN** reading fails with `key `org.mounts.web.path` names no directory: ../missing`
