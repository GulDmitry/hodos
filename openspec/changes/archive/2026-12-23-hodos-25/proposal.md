# hodos-25: hodos check terms reports a marked term no glossary defines

## Why

A term the reader cannot look up is read with whatever meaning the reader brings.

## What Changes

- `TermsGate` reports a mention into the namespace `term` that resolves to no term node, naming the node holding it.
- A node's `aliases` field declares each alias as a further name of the node in its namespace, so a marked alias resolves.
- A term is marked, never inferred: the profile's mention rule into `term` is the marking. The built-in `openspec` profile
  declares no glossary, so the gate gives one notice there.

## Impact

`consistency` spec: one requirement modified; `profile` spec: the scopes requirement gains the alias rule.
`Declaration` gains an optional alias. The gate is registered as `terms`.
