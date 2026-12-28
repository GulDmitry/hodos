## MODIFIED Requirements

### Requirement: A node has one canonical id and a source span
Every node SHALL carry a canonical id, its kind, its layer, the span of its source: file, first and last line, and the fields
its rule read, sorted by name (`Node`).
A canonical id SHALL be built from the node's scope and its declared id or title slug, never from its position (`CanonicalId`).
Two nodes with one canonical id SHALL give one `duplicate-id` diagnostic naming both sources (`GraphBuilder`).
#### Scenario: A requirement moves inside its file
- **WHEN** a requirement is moved below another one and nothing else changes
- **THEN** its canonical id is unchanged
#### Scenario: Two requirements with one slug
- **WHEN** one capability holds two requirements titled `A link reaches a file`
- **THEN** one `duplicate-id` diagnostic names both spans

### Requirement: A file is parsed to a neutral document tree
A Markdown file SHALL be parsed to blocks, front matter, headings, tables, rows, cells, list items, fenced blocks and inline text,
each with its span (`DocumentTreeBuilder`).
The tree SHALL name no format; a first-line comment SHALL be kept as the file's header (`DocumentTree`).
#### Scenario: A header, a numbered heading and a table
- **WHEN** a file starts with a comment line, then `## 2. Orders` and a pipe table of two rows
- **THEN** the tree holds the header, one heading and two rows of cells, each with its line
#### Scenario: Front matter
- **WHEN** a file opens with YAML front matter holding `id: D4` and a list `tags`
- **THEN** the tree's first block is the front matter holding each key with its values and its lines
#### Scenario: A cell with inline code and a link
- **WHEN** a table cell holds `` `PUT /orders` `` and `[the rule](rules.md#r3)`
- **THEN** the cell holds one code node and one link node with its destination, each with the row's line
#### Scenario: A table inside a fenced block
- **WHEN** a fenced block holds a header row, a delimiter row and a body row
- **THEN** the tree holds one fenced block with its lines and no table
#### Scenario: A list item on two lines
- **WHEN** a list item's text continues on a second line
- **THEN** the tree holds one list item spanning both lines
