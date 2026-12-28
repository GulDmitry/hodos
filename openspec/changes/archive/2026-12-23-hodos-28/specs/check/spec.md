## MODIFIED Requirements

### Requirement: Every relative link reaches a file
`hodos check links` SHALL report every link and image whose destination is relative and names no file or directory (`LinksGate`).
A destination is resolved from the directory of the document holding it; one starting with `/` from the tree's root.
A destination with a scheme or a host SHALL NOT be followed. A destination written as code is no link (`MarkdownReader`).
A destination outside the tree SHALL be looked up on the filesystem beside it.
#### Scenario: A link to a missing file
- **WHEN** the seventh line of `docs/README.md` links `rules/style.md` and `docs/rules/style.md` does not exist
- **THEN** the finding names `docs/README.md:7` and `link `rules/style.md` reaches no file`
#### Scenario: A link out of the repository
- **WHEN** a document links `https://example.com/missing.md` or `mailto:someone@example.com`
- **THEN** nothing is reported for it
#### Scenario: A link from the tree's root
- **WHEN** `specs/check/spec.md` links `/specs/README.md` and `specs/README.md` exists
- **THEN** nothing is reported for it
#### Scenario: A link leaving the tree
- **WHEN** the tree is `openspec/specs`, a document links `../../LICENSE` and that file exists beside the tree
- **THEN** nothing is reported for it
#### Scenario: A destination no reader can follow
- **WHEN** a document links `read me.md`, a destination with a bare space
- **THEN** the finding says `link `read me.md` is not a link a reader can follow`
#### Scenario: An escaped destination
- **WHEN** a document links `read%20me.md` and the file `read me.md` exists beside it
- **THEN** nothing is reported for it

### Requirement: Pages, requirements and sentences stay within their budgets
`hodos check size` SHALL report a page over its line budget, a node over its character budget and a sentence over its word budget (`SizeGate`).
The budgets SHALL be the keys `page-lines`, 500 by default, `node-chars`, 1200, and `sentence-words`, 40; a finding SHALL name
the measured value and the budget. A sentence SHALL be read from prose outside code blocks.
#### Scenario: A page past its budget
- **WHEN** the page budget is 200 lines and a spec holds 231
- **THEN** the finding names the spec, 231 and 200
#### Scenario: A table row past the node budget
- **WHEN** the node budget is 1200 characters and a requirement row holds 3400
- **THEN** the finding names the requirement, 3400 and 1200
#### Scenario: A long sentence in a fenced block
- **WHEN** a sentence past the word budget stands inside a fenced block
- **THEN** nothing is reported

## ADDED Requirements

### Requirement: No prose cites a line number
`hodos check lines` SHALL report each citation of a line in prose outside code: a source file with its line, as `Main.java:12`
or `Main.java#L12`, or the word line with a number (`CitedLinesGate`). A finding SHALL name the page, its line and the citation.
#### Scenario: A source file cited by its line
- **WHEN** a page's prose says the rule sits in `src/Main.java:12`, written as plain text
- **THEN** the finding names the page, its line and `src/Main.java:12`
#### Scenario: A citation written as code
- **WHEN** the same citation stands in backticks or a fenced block
- **THEN** nothing is reported

### Requirement: No page names a leak term
`hodos check leaks` SHALL report each line of a page naming a term of the leak terms file, case ignored (`LeakGate`).
The file SHALL be the key `leak-terms`, `leak-terms.local.txt` by default, beside `hodos.yml`; one term per line (`LeakTerms`).
A file the repository's gitignore does not match SHALL exit 2; an absent one SHALL give a notice and no finding.
#### Scenario: A term in another case
- **WHEN** the terms file holds `ACME` and a page names `acme`
- **THEN** the finding names the page, its line and the term
#### Scenario: No terms file
- **WHEN** the terms file the configuration names is absent
- **THEN** nothing is reported and standard error says the gate ran without terms
#### Scenario: A terms file git would track
- **WHEN** the terms file exists and no gitignore rule matches it
- **THEN** the run exits 2 naming the file
