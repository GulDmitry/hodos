# hodos-83-claude-cli: a model answers through the Claude Code CLI

## Why

hodos's model runs move to Claude Haiku on a Claude Code subscription, with no API key
([0026](../../../../docs/decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)).

## What Changes

- Driver `claude-cli`: one tool-less `claude -p` call a turn, its answer an object a `--json-schema` asks for, nav's
  loop kept in hodos.
- Keys `model.command` (default `claude`) and `model.keychain`, whose value reaches the child's environment alone.
- A private corpus may go to `claude-cli`, Anthropic's own; every other hosted driver stays refused.
- `model.endpoint` is needed only by a driver that reaches its model over http.

## Impact

`nav` spec: one requirement added, two modified. `core/config`: `ModelSettings`; `adapter`: `claudecli`, `ModelDrivers`,
`ModelKey`; `hodos.yml` names the driver.
