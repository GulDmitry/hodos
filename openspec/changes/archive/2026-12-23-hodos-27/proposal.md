# hodos-27: hodos check supersession reports a cited superseded decision and a supersession cycle

## Why

A requirement resting on a replaced decision tells an agent to build what was already overruled.

## What Changes

- `SupersessionGate` reports a resolved mention of a decision a resolved `supersedes` edge points at, unless the mention
  stands in a superseding decision or a node inside its span.
- A cycle of `supersedes` edges is one finding, found by a plain depth-first walk.
- A profile giving no decision node gives one notice and no finding.

## Impact

`consistency` spec: one requirement modified. The gate is registered as `supersession`.
