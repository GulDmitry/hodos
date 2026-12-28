# hodos-85-change: drift, review stamps and impact over two revisions

## Why

`hodos diff` lists what a change did to the requirements, but not where a requirement and the code it names moved
apart, which link was reviewed against a text that has since changed, or what a change touches.

## What Changes

- `hodos check --since <revision>` compares the tree with that revision; the gate `drift` reports a requirement
  reworded while the code it names stood still, and the reverse; advisory until `drift.gating`.
- `hodos check --stamp` writes `hodos-stamps.json`; the gate `stamps` reports a link whose requirement changed since.
- `hodos impact` lists the requirements and capabilities a touched file or symbol reaches.

## Impact

`change` gains four requirements. `core`: `change/Revision`, `Stamp`, `Impact`, `port/StampStore`, `port/Symbols.text`;
`check`: `DriftGate`, `StampsGate`; `adapter`: `json/StampsFile`, `filesystem/GitRevisions.touched`; `cli`:
`ChangeGates`, `ImpactCommand`, `--since`, `--stamp`.
