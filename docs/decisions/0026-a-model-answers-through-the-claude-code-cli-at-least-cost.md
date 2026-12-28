# 0026 — A model answers through the Claude Code CLI at least cost

[← decisions](README.md) · rule: [`nav`](../../openspec/specs/nav/spec.md#requirement-a-model-answers-through-the-claude-code-cli-at-least-cost) · keeps [0004](0004-model-calls-go-through-a-port.md)

## Status

Accepted 2026-12-25, by the owner.

## Context

- hodos's model runs (`nav`, ablations, the meaning check, `proof`, the app-index score) move to Claude Haiku on the
  owner's Claude Code subscription, with no API key; the local llama-server stays a second configuration.
- jagt, the sibling project, asks Claude headless the same way: `claude -p --tools ""`, an answer constrained by
  `--json-schema`, no MCP server, compact labelled input.
  Its structured-text research found `key=value` input as
  accurate as prose at no more tokens, and a regex on prose not deterministic.
- `claude -p --output-format json` 2.1.352 returns the schema's object as `structured_output` and the call's tokens
  under `usage` (read 2026-12-25).
- A probe call of 2026-12-25 cost about 3600 input tokens with the user's setting sources, about 2200 with none.

## Decision

- Driver `claude-cli`: each turn one tool-less `claude -p` call; hodos holds the loop, sends the conversation as
  labelled lines (`task:`, `you: tool=open link=…`, `result:`); the system prompt is the caller's line, one reply
  rule and one `tool= params= desc=` line per tool.
- The answer is the object `--json-schema` asks for: `tool` plus one string per parameter, each described by the tools
  taking it, or `text` when no tool is offered; parsed from `structured_output`, never from prose. `tool` is a free string, so a wrong-tool call stays
  countable as with the http drivers.
- Least cost: `--effort low`, `--setting-sources ""`, no MCP server, no session kept, the dynamic system prompt
  sections left out, five-minute prompt caching, the 4096-token output cap and two retries set in the child's
  environment.
- Tokens per call are the CLI's `usage`: input counts fresh, cache-written and cache-read tokens.
- A keychain item named by `model.keychain` is read per call by `security` into `CLAUDE_CODE_OAUTH_TOKEN` of the child
  alone. The driver is hosted, never local, yet a private corpus may go to it: Claude or a local model may read one,
  no other hosted provider.

## Rejected

- `hodos mcp` as the CLI's only tool, scored from its transcript: the CLI would hold the loop, so hop, token and time
  limits, per-arm tool sets and wrong-tool counts would no longer be hodos's, and scores not comparable across drivers.
- The user's setting sources, as jagt passes them: jagt needs them for MCP servers hodos does not use, and they cost
  about 1400 input tokens a call.

## Reopen when

- The CLI gains a way to pass tool definitions natively in `-p` without its own loop.
- A measurement shows the labelled-line input loses recall against the http drivers on the same cases.
