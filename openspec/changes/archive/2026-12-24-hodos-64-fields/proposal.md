# hodos-64-fields: a schema and the entities are read into the graph and compared with the requirements

## Why

A field optional in the specification and required in the table is found today by a failed insert; no single-layer
tool reads the requirement beside the migrations and the entities.

## What Changes

- A schema layer reads the migrations of `layers.migrations` with JSqlParser, in version order, into field nodes.
- An entity layer reads the `@Entity` classes of `layers.entities` with JavaParser into field nodes.
- A requirement naming `<table>.<column>` in a code span specifies that field in each layer holding the table.
- `hodos check fields` reports a named field a layer lacks, a nullability the requirement contradicts, and two type families.

## Impact

`consistency` spec: one requirement modified; `graph` spec: one requirement added.
