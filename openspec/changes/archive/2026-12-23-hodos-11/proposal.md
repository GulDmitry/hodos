# hodos-11: mentions are scanned in one pass per namespace

## Why

A custom format ties its parts by thousands of bare ids; those ids are the edges.

## What Changes

- The mention patterns of one namespace merge into one RE2/J alternation, run once over each text inline outside code and
  front matter (`MentionScan`); a match inside a longer word is dropped.
- A match gives one reference per id, from the innermost node holding its line, with the span of its text; a range with
  `range: expand` gives every id it spans, and a backwards range or one wider than 1000 ids only its two ends (`Ranges`).
- A `by-prefix` match takes its namespace from the manifest's prefixes.
- A mention of the node it stands in is no mention.
- A mention pattern matching empty text fails loading (`PatternPlace`).

## Impact

`profile` spec: one requirement modified. No command scans mentions yet.
