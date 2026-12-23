# hodos-25-reach: a term matches whatever the case of its first letter, and a term out of its reach is a finding

## Why

A term opening a sentence is written capitalised and was reported as undefined; a term defined only in another folder was
reported by `references` alone, though its meaning cannot be found from where it is used.

## What Changes

- A name in the namespace `term` matches a declaration whatever the case of its first letter, and only of that letter, so
  acronyms stay exact (`TermName`, `ScopeGraph`); two term names differing only so are one word for two terms.
- `TermsGate` reports a marked term that a term node defines outside the mention's reach, naming the defining files; an
  ambiguous one stays with `references`.

## Impact

`consistency` spec: two requirements modified.
