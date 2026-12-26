# hodos-90-phase4: an unreadable app index fails the gate, a served card is cut

## Why

A stored `app-index.json` that is no app index read as "none stored", so the gate gave a notice and exit 0. A card past the
cap was never cut: `CardText.part` had no caller and `task` served whole files.

## What Changes

- `hodos check app-index` reports a stored file that is no app index as one finding (`AppIndexGate`, `AppIndexFolder`).
- `task` cuts the cards it serves at the index cap with a continuation id (`AppIndexTasks`); `CardText.part` is removed.

## Impact

`app-index` spec: two requirements modified. `mcp` spec: one requirement modified.
