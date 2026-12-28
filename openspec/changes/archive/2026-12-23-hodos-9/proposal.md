# hodos-9: node rules turn headings, rows and list items into typed nodes

## Why

Requirements live in headings in one format and in table rows in another; the rule that finds them must be data.

## What Changes

- `NodeRules` applies each node rule of a file's role through one select per kind: heading, table row, field table,
  front matter, list item, fenced block; each match gives one node of the rule's kind, its id from the named column,
  pattern or heading, its title and fields from the matched text and named cells.
- A rule key its select does not read fails loading (`SelectKeys`).
- A column is named by header or by position, the first of a list that the table has.
- A node carries its fields, sorted; the neutral tree keeps YAML front matter as a block, read by commonmark's
  front-matter extension.
- Until scopes land, a node's canonical id is scoped by its file.

## Impact

`profile` spec: one requirement modified; `graph` spec: two requirements modified. `adapter` gains
`commonmark-ext-yaml-front-matter` 0.32.0 (BSD-2-Clause, the catalog's commonmark version). No command builds typed
nodes yet.
