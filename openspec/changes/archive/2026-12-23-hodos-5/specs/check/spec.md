## ADDED Requirements

### Requirement: The tree leaves out what the repository's gitignore leaves out
Inside a repository, `hodos check` SHALL NOT read a path a `.gitignore` of that repository matches, nor anything under a
matched directory; the rules are read as git reads them, a deeper file overriding a higher one (`GitIgnore`).
Only the `.gitignore` files from the repository's root down SHALL decide.
The directory given SHALL be read whatever rule matches it or a directory above it; only such a rule is set aside.
A directory in no repository SHALL be read whole.
#### Scenario: An ignored directory
- **WHEN** the repository's `.gitignore` holds `build/` and `build/report.md` holds a broken link
- **THEN** nothing is reported for it
#### Scenario: A file a nested rule re-includes
- **WHEN** the root `.gitignore` holds `*.md` and `docs/.gitignore` holds `!README.md`
- **THEN** `docs/README.md` is read and no other page is
#### Scenario: A directory in no repository
- **WHEN** no directory at or above the one given holds `.git` and its `.gitignore` holds `build/`
- **THEN** `build/report.md` is read
#### Scenario: A rule above the directory given
- **WHEN** the directory given is `docs` and the repository's `.gitignore` holds `/docs/_build/`
- **THEN** nothing under `docs/_build/` is read
#### Scenario: A directory given that a rule ignores
- **WHEN** the directory given is `build/site` and the repository's `.gitignore` holds `build/`
- **THEN** every Markdown file under `build/site` is read
#### Scenario: A rule beside the one the directory given sets aside
- **WHEN** the directory given is `build/site` and the repository's `.gitignore` holds `build/` and `drafts/`
- **THEN** `build/site/index.md` is read and nothing under `build/site/drafts/` is

## MODIFIED Requirements

### Requirement: The tree is every Markdown file under one directory
`hodos check` SHALL read every `.md` file under the directory it is given, the working directory when none is given (`DirectoryTree`).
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
