# hodos-90-phase4-s11-12: the app index serves only what its stored index holds, and steers its answers

## Why

`task` served any string that sanitizes to a card's file name, two ids could share one file on write, and the two app
index answers ended with a bare continuation line or an empty text, unlike the five verbs.

## What Changes

- `mcp`: `task` refuses an id the stored index does not hold, by exact id; a cut `tasks` or `task` answer names a
  narrower call, an empty one says so and names the next tool.
- `app-index`: a write refuses two cards whose ids share a file name, naming both, and changes nothing.

## Impact

`mcp` spec: 1 requirement modified, 1 added. `app-index` spec: 1 modified.
