## MODIFIED Requirements

### Requirement: Every document is reachable from a root
`hodos check reachable` SHALL report every document no chain of links or mentions from a root document reaches (`ReachableGate`).
It SHALL report each requirement of such a document; a link to a folder SHALL reach its `README.md`.
The roots SHALL be the key `roots`, `README.md` by default; an `exempt` entry SHALL name its path glob, its reason and only
gates hodos has (`Exemptions`, `ConfigurationReader`); a glob's leading `**/` SHALL also match at the root (`Glob`).
#### Scenario: An orphan document
- **WHEN** `docs/notes.md` is linked from no document reachable from the root `AGENTS.md`
- **THEN** the finding names `docs/notes.md`
#### Scenario: A document reached only through another
- **WHEN** the root links `docs/README.md` and that page links `docs/rules/style.md`
- **THEN** nothing is reported for either
#### Scenario: An exempt path
- **WHEN** `hodos.yml` exempts `backlog/**` from `reachable` with a reason and nothing links `backlog/tasks/abc-42.md`
- **THEN** nothing is reported for it
#### Scenario: An exemption without a reason
- **WHEN** an `exempt` entry names a path and no reason
- **THEN** the run exits 2 naming the path and `hodos.yml`
#### Scenario: An exemption naming an unknown gate
- **WHEN** an `exempt` entry names the gate `reachble`
- **THEN** the run exits 2 naming `reachble` and `hodos.yml`
#### Scenario: An exemption glob at the root
- **WHEN** an `exempt` entry names `**/fixtures/**` and a finding names `fixtures/abc/spec.md`
- **THEN** nothing is reported for it
