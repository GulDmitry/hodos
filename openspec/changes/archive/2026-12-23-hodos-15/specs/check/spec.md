## MODIFIED Requirements

### Requirement: The tree is every Markdown and YAML file under one directory
`hodos check` SHALL read every `.md`, `.yml` and `.yaml` file under the directory it is given, the working directory when none is
given (`DirectoryTree`); a `.md` file is a document, a YAML file only what the profile reads from it.
A file or directory whose name starts with a dot SHALL NOT be read, nor one the repository's gitignore leaves out.
A document SHALL be named by its path from that directory, with `/` between its parts.
#### Scenario: A page in a subdirectory
- **WHEN** the directory holds `specs/check/spec.md`
- **THEN** it is read as the document `specs/check/spec.md`
#### Scenario: A hidden directory
- **WHEN** the directory holds `.git/hooks/README.md` with a broken link
- **THEN** nothing is reported for it
#### Scenario: A file that is not Markdown
- **WHEN** the directory holds `notes.txt` with the text `[gone](missing.md)`
- **THEN** nothing is reported for it

### Requirement: Every document is reachable from a root
`hodos check reachable` SHALL report every document no chain of links or mentions from a root document reaches (`ReachableGate`).
It SHALL report each requirement of such a document; a link to a folder SHALL reach its `README.md`.
The roots SHALL be the key `roots`, `README.md` by default; an `exempt` entry SHALL name its path glob, its reason and only
gates hodos has (`Exemptions`, `ConfigurationReader`).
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

### Requirement: A frozen violation is not reported again
`hodos check` SHALL leave out every finding the baseline file `hodos-baseline.json` holds and SHALL report every other (`Baseline`).
A finding SHALL be matched by its gate, path and message, never its line; `--freeze` SHALL write the baseline, sorted (`BaselineFile`).
A baseline entry of a gate that ran and no finding matches SHALL be reported as stale, on the first line of its entry's path.
#### Scenario: A stored violation recurs
- **WHEN** the baseline holds a broken link and the tree still holds it, three lines lower
- **THEN** nothing is reported and the exit code is 0
#### Scenario: A new violation
- **WHEN** the tree gains a second broken link the baseline does not hold
- **THEN** only that finding is reported and the exit code is 1
#### Scenario: A stored violation is fixed
- **WHEN** the baseline holds a broken link the tree no longer holds
- **THEN** one `baseline` finding names the entry and the exit code is 1
#### Scenario: A baseline written twice
- **WHEN** `--freeze` runs twice over an unchanged tree
- **THEN** both baseline files are equal byte for byte
