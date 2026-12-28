## MODIFIED Requirements

### Requirement: The tree is every Markdown and YAML file under one directory
`hodos check` SHALL read every `.md`, `.yml` and `.yaml` file under the directory it is given, the working directory when none is
given (`DirectoryTree`); a `.md` file is a document, a YAML file only what the profile reads from it.
A file or directory whose name starts with a dot SHALL NOT be read.
A document SHALL be named by its path from that directory, with `/` between its parts.
A run SHALL read each file and build its graph once, its gates reading that one snapshot (`KeptTree`).
#### Scenario: A page in a subdirectory
- **WHEN** the directory holds `specs/check/spec.md`
- **THEN** it is read as the document `specs/check/spec.md`
#### Scenario: A hidden directory
- **WHEN** the directory holds `.git/hooks/README.md` with a broken link
- **THEN** nothing is reported for it
#### Scenario: A file that is not Markdown
- **WHEN** the directory holds `notes.txt` with the text `[gone](missing.md)`
- **THEN** nothing is reported for it
#### Scenario: A page edited during a run
- **WHEN** a page changes after the run first read it
- **THEN** every later gate of that run reads the page as it was first read
