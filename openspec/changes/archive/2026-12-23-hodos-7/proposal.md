# hodos-7: a profile loads against its schema and every pattern compiles on RE2/J

## Why

A format described as data must fail loudly when it loads, or a typo becomes a silent gap in every gate that reads the graph.

## What Changes

- `ProfileLoader` reads a profile file and validates it against the JSON Schema 2020-12 `hodos-profile/1`, owned by hodos.
- A key outside the schema, a repeated key, a kind outside the graph's kinds, a named group the pattern's place does not read,
  a namespace a rule names and none declares, and a declared namespace no rule names fail loading, naming it and the file.
- Every pattern of a profile is compiled by RE2/J; one it refuses fails loading, naming the pattern and what RE2/J refused.
- The example profile of the research note is a file the loader holds to the same rules.

## Impact

`profile` spec: two requirements gain their scenarios and anchor. `core` gains `profile/` with the record and its failure;
`adapter` gains RE2/J 1.9 (BSD-3-Clause text) and json-schema-validator 3.0.9 (Apache-2.0). No command loads a profile yet.
