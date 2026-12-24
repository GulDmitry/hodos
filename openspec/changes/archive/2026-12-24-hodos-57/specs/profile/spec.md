## MODIFIED Requirements

### Requirement: A profile is drafted from a tree and nothing is written
`hodos profile suggest` SHALL count id shapes, table headers, heading numbering and first-line headers of a tree's
Markdown and print a draft profile with the hit count of each rule (`Counts`, `Draft`, `ProfileSuggestCommand`). It SHALL
write no file, and one tree SHALL give one draft.
#### Scenario: A tree of requirement tables
- **WHEN** forty table rows of a tree start with a cell matching `R<number>`
- **THEN** the draft holds a table-row node rule for that pattern with the count 40, and the tree is unchanged
