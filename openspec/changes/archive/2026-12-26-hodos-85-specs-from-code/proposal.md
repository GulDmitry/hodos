# hodos-85-specs-from-code: what HODOS-85's code does that no requirement stated

## Why

HODOS-85's code and tests hold behaviour its spec deltas left out, and one requirement outlived its code: the smells
gate was removed once its ablation showed no cost.

## What Changes

- `change`: the paths touched since a revision, as `hodos impact --since` reads them.
- `consistency`: what declares a build target when a cited command is checked.
- `nav`: the `vague-word` defect class the injectors hold.
- `check`: the smells requirement is removed with its gate.

## Impact

Specs only; every requirement added names the class its tests already pin. A consumer's baseline entry of gate
`smells` is stale.
