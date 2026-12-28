# hodos-88-p4-mutants-on-changed-lines: mutants run on changed lines only, and the paces are defined

## Why

`pitestDiff` mutated whole classes against every test, and the two paces differed in context limits alone.

## What Changes

- `loop`: a pace states what it saves first; the turbo commit gate runs `gate -Pquick`, the end gate never does.

## Impact

`loop` spec: 1 requirement added. Build behaviour: [0030](../../../../docs/decisions/0030-mutants-are-judged-on-changed-lines-only.md).
