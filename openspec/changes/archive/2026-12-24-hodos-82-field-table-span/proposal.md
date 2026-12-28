# hodos-82-field-table-span: a field-table node spans its heading's section

## Why

A field-table node ended at its table, so the paragraphs after the table, the decision's own text, belonged to no node:
their mentions and symbols were read as the file's.

## What Changes

- A field-table node spans from its heading to the next heading of its level or higher, as a heading node does (`Placed`).
- A field-table rule claims, and its fields read, the first table of its node's span (`Built`).

## Impact

`profile` spec: one requirement modified, one added. Fixture graphs whose decisions hold text after their table change span.
