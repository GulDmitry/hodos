# hodos-31: hodos index compiles the graph into one file, byte-identical on rebuild

## Why

Every verb and the MCP server answer from one compiled structure, and a diff of it must mean the specification changed.

## What Changes

- `hodos index` writes `.hodos/index.json`: the graph's nodes with anchor, tokens and summary, its edges, and meta.
- Meta holds the schema version, the profile's name with hodos's version and each source file's hash.
- A verb answers from the stored index while every hash matches, else rebuilds it.

## Impact

`index` spec: one requirement modified. New: `core/index/`, `adapter/index/`, `hodos index`.
