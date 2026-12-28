# hodos-37: hodos route names the capabilities a task touches

## Why

A task often names a file, and the path already says which capability governs it.

## What Changes

- The index reads the graph `hodos check` reads, code symbols and `governs` edges included, and compiles routes from them.
- `hodos route <task>`: capabilities whose `governs` glob matches a path the task names first, then by search over its words.

## Impact

`index` spec: two requirements modified; `cli` gains `route`; an unknown `governs` key fails `hodos index` as it fails `hodos check`.
