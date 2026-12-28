# hodos-15: hodos profile test diffs each fixture's graph against its expected graph

## Why

A profile is code written as data; without fixtures a changed convention fails far from its rule. The units that turn a
file into nodes, scopes and edges had no caller: a run read pages through the Markdown reader alone.

## What Changes

- `ProfileReader` runs the stages over a tree: roles, manifests, scope chains, node rules, hooks, declarations, one scope
  graph, mentions, field tables, range owners. It keeps the page facts apart from the profile's facts and names the rules
  that fired. `DirectoryTree` reads `.md`, `.yml` and `.yaml` files through it.
- `Profiles` finds a profile by its name: `profiles/<name>/profile.yml` beside `hodos.yml`, else the built-in resource.
- A profile lists its `hooks`; a hook is found by `ServiceLoader`, and one not installed fails loading.
- `hodos profile test <name>` builds each folder under the profile's `fixtures/` and compares its graph with
  `expected.graph.yml` (`GraphYaml`); `--coverage` lists every rule no fixture fires, by JSON Pointer.
- An `exempt` entry naming a gate hodos does not have exits 2; a stale baseline entry is reported on the first line of its path.
- A qualified reference binds only declarations whose reach holds the reference.
- A namespace a rule names whose scopes are outside the chain of the rule's role fails loading; so does a manifest entry
  that is neither a prefix nor a mapping with `prefix`.

## Impact

`profile`, `check` and `graph` specs: requirements modified and one added. A new command, `hodos profile test`, and a gate
step, `profileTestOwn`.
