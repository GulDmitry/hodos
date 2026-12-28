# hodos-28: hodos check size reports a page, a node and a sentence past its budget

## Why

A small model reads what fits; a page or a table row past its budget is cut off or skipped. A cited line number goes
stale at the next edit, and a leaked name cannot be taken back once pushed.

## What Changes

- `SizeGate` measures pages in lines, nodes in characters and prose sentences in words against three budgets of `hodos.yml`.
- `CitedLinesGate` reports a line cited in prose; `LeakGate` reports a term of the git-ignored leak terms file.
- `SpecTree` gives a page's neutral tree and text, and the node kinds its format can give.
- hodos's own tree is fixed where the gates found it: long sentences split, a scenario no longer cites a line in prose.

## Impact

`check` spec: two requirements modified, two added. `Configuration` gains `budgets` and `leak-terms`; `.gitignore`
gains `*.local.txt`. The default numbers are unmeasured.
