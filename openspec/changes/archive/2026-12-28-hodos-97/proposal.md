# hodos-97: what the gates' speed, the fuzzed readers and the refresh's records do, read off the code

## Why

The first change of this task was written before its integration: `patterns` asks no whole graph, a nested checkout is
left out of both walks, and four build tasks and one CI rule landed with no requirement.

## What Changes

- `A gate is deterministic` gains the permuted-file-order proof and the failing gate's own error.
- `A gate reads the graph and each page once` becomes `A gate reads each page once`: `patterns` asks each page's part,
  never the whole graph.
- `A file that is not text is skipped` names the file gone mid-walk and the nested checkout of both walks.
- A reader of untrusted input refuses, never crashes: the profile, `hodos.yml`, the stored JSON files; the MCP endpoint's
  guard holds for any body.
- The CI installs its Node tools from a committed lockfile.
- `hotSpots`, `testsFor`, `measurementsIndex` and `mutationScore` each get their requirement.

## Impact

`check` spec: three requirements modified, one renamed, two added. `release` spec: one added. `spec-changes` spec: four
added.
