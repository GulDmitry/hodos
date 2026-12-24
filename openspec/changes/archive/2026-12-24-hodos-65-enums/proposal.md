# hodos-65-enums: one concept has one set of values in every layer

## Why

A status added in one layer and not the others is the commonest drift once four layers hold the same list.

## What Changes

- A field node holds its value set: a column's `ENUM`, `CHECK ... IN` or enum type, an entity's Java enum, an API
  schema's `enum`.
- The API layer reads each component schema property as a field node.
- An entity named by no annotation maps to snake_case table and column names, as Spring Boot's default naming does.
- `NUMBER` is a decimal column type, `ENUM` a text one.
- `hodos check enums` compares the `one of` list of a requirement with the value sets of the fields its line names.

## Impact

`consistency` spec: one requirement modified; `graph` spec: one requirement modified.
