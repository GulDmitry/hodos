# hodos-83-neighbours-rank: the neighbours arm ranks as an agent explores

## Why

`nav ceiling` scored `flat`, `search` and `neighbours` identically on every corpus: `neighbours` appended every link after the
complete search list, so its top k equalled `search`'s.

## What Changes

- `neighbours` lists each hit, then at once the requirements linked to it not yet listed.
- `flat` and `search` stay one lexical ranking; the requirement says so.

## Impact

`stand` spec: one requirement modified.
