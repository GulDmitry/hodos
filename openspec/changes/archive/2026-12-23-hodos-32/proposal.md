# hodos-32: A requirement's summary is its first normative sentence, prefixed by its capability

## Why

The index line is all a model sees before it decides what to open, and a generated line would need a model at build time.

## What Changes

- A summariser in `core`: the first sentence holding `SHALL` or `MUST` in a requirement's own text, cut on a word border at
  `caps.summary-chars`, prefixed by its capability; the title when no sentence is normative.

## Impact

`index` spec: one requirement modified; `hodos.yml` gains `caps.summary-chars`.
