# hodos-83-copy: language catalogs and a route inventory are read into the graph, and a UI state missing a locale is reported

## Why

A UI state with no text in one language reaches its user as a raw key; no single-layer tool reads the spec, the
routes and the catalogs together.

## What Changes

- A catalog layer reads the JSON and properties catalogs of `layers.catalogs` into one copy-key node per key and locale.
- A route inventory reads the YAML files of `layers.routes` into one UI-state node per state, holding its copy key.
- `hodos check copy` reports a UI state a requirement names that lacks its key in a locale of `locales`.
- `hodos check operations` leaves an operation that only a requirement a pending change removes names to `removed`.

## Impact

`consistency` spec: two requirements modified.
