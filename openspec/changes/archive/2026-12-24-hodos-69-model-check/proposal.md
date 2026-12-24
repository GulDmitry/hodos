# hodos-69-model-check: a model check for contradictions and duplicates advises under its precision floor

## Why

Meaning-level contradictions escape every deterministic gate, and the one measured model check was wrong three times
in five; so it may only advise until a labelled sample shows its precision.

## What Changes

- `hodos check meaning` asks the configured model about requirement pairs the `duplicates` and `outcomes` gates leave
  undecided that share two resolved nodes or more; its findings are advisory.
- `meaning.gating` and `meaning.floor` (0.9) in `hodos.yml`; gating under the stored precision exits 2; a prompt or
  model with no stored precision runs advisory.
- `hodos-model-check.json` stores recall and precision per model and prompt version; `--recall` counts the seeded
  mutants (negated outcome, swapped state, changed number) the model finds.

## Impact

`consistency` spec: one requirement modified.
