# hodos-85-members: drift compares the members a requirement names

## Why

Drift compared the whole type a requirement names, so 17 of 18 findings over one change were a type changed for another
requirement or a refactoring keeping behaviour: precision 0.06, far under decision 0010's floor.

## What Changes

- A requirement may name a member as `Type#member`; it resolves to the members of that name its type declares.
- A code symbol's text is what the language prints for it, comments and formatting left out: a member's declarations,
  or a type's signature and its members, sorted.

## Impact

`check` and `change` specs. `core`: `port/Symbols`; `adapter`: `java/JavaSymbols`, `java/JavaMembers`.
