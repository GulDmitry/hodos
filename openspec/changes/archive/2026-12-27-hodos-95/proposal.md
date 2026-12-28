# hodos-95: one `gating` key, one demotion

## Why

Five keys (`hidden.gating`, `drift.gating`, `navigability.gating`, `meaning.gating`, `org.gating`) set the same thing, and
seven gates each held a flag and called `asAdvisory` themselves.

## What Changes

- `gating` is one top-level list of the advisory gates set gating; the five old keys exit 2 naming it, no alias.
- A gate not named is demoted in one place, the decorator `AdvisoryGate`, built by `Gates` alone.

## Impact

`agent-files`, `change`, `check`, `consistency` and `org` specs: one requirement each, `org` four.
