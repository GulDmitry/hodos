# hodos-16: OpenSpec is a built-in profile filling the graph with capabilities, requirements, scenarios and changes

## Why

Shape, index, size and retrieval need requirements and scenarios, and only `adapter` may know OpenSpec's headings.

## What Changes

- The built-in profile `openspec` builds a capability per spec, a requirement per `### Requirement:`, a scenario per
  `#### Scenario:` and a change per change folder, with its fixtures.
- Three hooks: `capability-purpose`, `scenario-clauses`, `change-deltas`.
- A heading node carries its heading `path`; a folder scope reads its `under` prefixes.
- The size gate counts a node's own lines: a scenario's lines are the scenario's, not its requirement's too.
- A hook's edge whose end is no node is unresolved and one `dangling-reference`; a fixture entry whose fields changed is
  named changed once; a profile test without its fixtures exits 2.

## Impact

`profile` and `check` specs: requirements modified and added; one profile resource, its fixtures and three hooks.
