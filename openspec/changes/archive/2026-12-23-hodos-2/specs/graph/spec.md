## MODIFIED Requirements

### Requirement: A file is parsed to a neutral document tree
A Markdown file SHALL be parsed to blocks, headings, tables, rows, cells, list items, fenced blocks and inline text, each with its span
(`DocumentTreeBuilder`).
The tree SHALL name no format; a first-line comment SHALL be kept as the file's header (`DocumentTree`).
#### Scenario: A header, a numbered heading and a table
- **WHEN** a file starts with a comment line, then `## 2. Orders` and a pipe table of two rows
- **THEN** the tree holds the header, one heading and two rows of cells, each with its line
#### Scenario: A cell with inline code and a link
- **WHEN** a table cell holds `` `PUT /orders` `` and `[the rule](rules.md#r3)`
- **THEN** the cell holds one code node and one link node with its destination, each with the row's line
#### Scenario: A table inside a fenced block
- **WHEN** a fenced block holds a header row, a delimiter row and a body row
- **THEN** the tree holds one fenced block with its lines and no table
#### Scenario: A list item on two lines
- **WHEN** a list item's text continues on a second line
- **THEN** the tree holds one list item spanning both lines
