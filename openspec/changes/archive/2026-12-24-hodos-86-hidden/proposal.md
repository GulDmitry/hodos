# hodos-86-hidden: content hidden from a reader is a finding

## Why

Rule and skill files steer every agent session, and an invisible character or an HTML comment can carry an instruction
a reviewer never sees ([agent files](../../../../docs/research/agent-files.md)).

## What Changes

- `hodos check hidden` reports each run of invisible characters in a page or an entry file, gating.
- It reports each comment that reads as an instruction, advisory until `hidden.gating`; `hidden.cues` replaces the cues.
- Entry files in dot folders, matched by `hidden.files`, are read for hidden content alone.

## Impact

`check` spec: three requirements added. `core`: `Comment`, `EntryFile`, `Hidden`, `SpecTree.comments`; `adapter`:
`Comments`, `EntryFiles`, the key `hidden`; `check`: `HiddenGate`, `Invisible`, `Cues`; `cli`: `Gates`.
