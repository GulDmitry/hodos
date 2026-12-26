# hodos-83-specs-from-code: what nav and the states gates do, read off their code

## Why

HODOS-83's code and tests pin behaviours no requirement states: the run's JSON report, a turn calling no tool, a case
id held twice, the raw arm's pages, the `claude-cli` keys under another driver, the stand's own rules and a negated
THEN clause. A spec an agent works from says what the code does.

## What Changes

- `nav`: `hodos nav run --format json`; a turn calling no tool is asked for one and counts a hop; two case files holding
  one id fail; `grep` and `read` over the tree's pages; `model.command` and `model.keychain` refused under another
  driver; hodos's own stand held to its rules by rule tests.
- `consistency`: a THEN clause negating a state sets none, so `outcomes` compares it with nothing.

## Impact

`nav` spec: six requirements added; `consistency` spec: one modified. No code changes.
