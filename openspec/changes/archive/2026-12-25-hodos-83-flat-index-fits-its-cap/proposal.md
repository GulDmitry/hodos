# hodos-83-flat-index-fits-its-cap: the flat index fits its token cap by cutting its longest lines

## Why

The flat index stood at its cap of 8000 tokens, so every new requirement forced someone to shorten other requirements'
first sentences by hand, and `caps.summary-chars` was lowered for room. The cap stays; the index adapts to it.

## What Changes

- A flat-index line is the id and its sentence, without the capability prefix the id already holds.
- Every sentence keeps whole up to one length, the longest that lets the index fit its cap; longer ones are cut there on a
  word border, a code span one word. A new requirement shortens only the longest lines.
- `hodos index` fails only when the ids alone pass the cap.

## Impact

`index` spec: one requirement and its scenarios. `core`: `FlatIndex`. hodos.yml drops `caps.summary-chars`.
