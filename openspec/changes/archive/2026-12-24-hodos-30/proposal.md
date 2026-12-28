# hodos-30: one glob matcher for exemptions, governs globs make the index stale, and route lists the top five

## Why

Exemptions matched `**/x/**` unlike every other glob of hodos; a file moved in or out of a governs glob left the index stale;
route listed every capability any task word scored.

## What Changes

- `Exemptions` matches through `Glob`, so a leading `**/` also matches at the root.
- Index meta holds each governs glob's resolved file list.
- `caps.route-capabilities`, 5 by default, cuts the route answer; the number is unmeasured.

## Impact

`check` spec: one requirement modified. `index` spec: two requirements modified.
