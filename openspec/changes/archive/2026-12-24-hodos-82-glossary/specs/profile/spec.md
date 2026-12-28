## ADDED Requirements

### Requirement: The OpenSpec profile reads a glossary
A file `glossary.md` read by the profile `openspec` SHALL give one term node per table row, in the corpus-wide namespace `term`.
Its id and field `title` SHALL be the column Term, its fields `aliases` and `definition` the columns Aliases and Definition.
No heading of a glossary SHALL be reported as unmatched (`profiles/openspec/profile.yml`).
#### Scenario: A glossary row
- **WHEN** `openspec/glossary.md` holds the row `ledger`, `book, journal`, `The book of all postings.`
- **THEN** the graph holds the term `#term:ledger` with that title, those aliases and that definition, and no diagnostic
