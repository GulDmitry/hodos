## MODIFIED Requirements

### Requirement: No page names a leak term
`hodos check leaks` SHALL report each line of a page naming a term of the leak terms file, case ignored, at a word's
start when the term starts with a letter or digit (`LeakGate`).
The file SHALL be the key `leak-terms`, `leak-terms.local.txt` by default, beside `hodos.yml`; one term per line (`LeakTerms`).
A file the repository's gitignore does not match SHALL exit 2; an absent one SHALL give a notice and no finding.
#### Scenario: A term in another case, and inside a longer word
- **WHEN** the terms file holds `abc-` and a page names `xabc-7` on one line and `ABC-7` on another
- **THEN** one finding names the page, the line of `ABC-7` and the term
#### Scenario: No terms file
- **WHEN** the terms file the configuration names is absent
- **THEN** nothing is reported and standard error says the gate ran without terms
#### Scenario: A terms file git would track
- **WHEN** the terms file exists and no gitignore rule matches it
- **THEN** the run exits 2 naming the file
