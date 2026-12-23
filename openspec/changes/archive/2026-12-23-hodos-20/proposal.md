# hodos-20: hodos check references reports every dangling and ambiguous reference

## Why

An id that resolves nowhere or twice is the most frequent defect of a spec tied by ids, and the reader cannot see it.

## What Changes

- `ReferencesGate` turns each `dangling-reference` and `ambiguous-reference` of the graph into a finding at the mention's
  span; an ambiguous one names the file of every declaration it sees.
- A mention rule gains `allow`: the written references that need not resolve (`MentionRule`).

## Impact

`consistency` spec: one requirement modified. `profile` spec: the mentions requirement names the `allow` key. The profile
schema gains `allow` on a mention rule.
