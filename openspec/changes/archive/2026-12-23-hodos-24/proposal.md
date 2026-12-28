# hodos-24: hodos check duplicates reports a requirement stated twice

## Why

Two copies of one rule drift apart, and close distractors are what a retrieving model confuses most.

## What Changes

- `DuplicatesGate` reports requirements whose normalised clause sets are equal across the tree, and requirements of one
  capability sharing a title; each group is one finding naming every member.
- `Clauses` reads a requirement's own lines outside its heading and code, one clause per sentence, normalised for case,
  spacing and punctuation.

## Impact

`consistency` spec: one requirement modified.
