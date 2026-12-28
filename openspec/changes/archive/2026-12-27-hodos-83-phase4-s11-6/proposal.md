# hodos-83-phase4-s11-6: a stopped pinned linter gives the notice alone, the model CLI keeps no token on disk

## Why

A pinned linter past its limit gave a gating finding and the notice, though each requirement allows one of the two; the
keychain lookup of the model CLI wrote its value to a temporary file, and the lookup and the call each waited the full limit.

## What Changes

- With `agents.version` set and the linter stopped, the `agents` gate gives the one notice and no finding.
- The requirement "No linter installed gives one notice" is renamed to cover a stopped run.
- The keychain value is read from the lookup's output stream, never a file; the CLI call gets the time the lookup left.

## Impact

`agent-files` spec: one requirement renamed, one changed. `nav` spec unchanged: the scenarios hold.
