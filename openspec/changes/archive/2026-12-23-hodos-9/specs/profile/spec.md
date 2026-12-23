## MODIFIED Requirements

### Requirement: Node rules turn structure into nodes
A node rule SHALL select headings, table rows, field tables, front matter, list items or fenced blocks of one file role and give each
match one node of its declared kind, its id from the named column, pattern or heading, its fields from the named cells (`NodeRules`).
A column SHALL be named by its header text or its position from 1; of a list, the first the table has SHALL be read.
A pattern's group `title` SHALL be the node's title; without a group `id` the id SHALL be the title's slug.
#### Scenario: A requirement row
- **WHEN** a rule selects table rows whose `Id` column matches `^R\d+$` and a row holds `R12`
- **THEN** one requirement node `R12` is built with that row's span and fields
#### Scenario: A row that is no requirement
- **WHEN** a row's `Id` column holds `n/a`
- **THEN** no node is built for it
#### Scenario: A column named by its header
- **WHEN** a rule names the column `Id` and the table has it third
- **THEN** the id is read from the third cell
#### Scenario: A numbered heading
- **WHEN** a heading `## 2. Orders` matches a rule's pattern with groups `id` and `title`
- **THEN** the node `2` carries the title `Orders` and spans its section

## ADDED Requirements

### Requirement: A rule holds only the keys its select reads
A node rule key or `id` key its select does not read SHALL fail loading, naming the key and the select (`SelectKeys`).
#### Scenario: A key the select does not read
- **WHEN** a `table-row` rule holds `pattern`
- **THEN** loading fails naming `pattern` and `table-row`
