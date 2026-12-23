# 0004 — Model calls go through a port

[← decisions](README.md) · rule: [`nav`](../../openspec/specs/nav/spec.md#requirement-a-model-is-called-through-a-port)

## Status

Accepted 2026-12-23.

## Context

- `nav` and later `proof` call a language model; `check` never does.
- The models worth measuring change every few months, and a local model must be a first-class choice.
- A scorer tested against a live model is slow, paid and not repeatable.

## Decision

- One port in `core` takes a conversation with tool definitions and returns the model's next turn with its token counts.
- A vendor's driver lives in `adapter/<vendor>/`; a local model is reached by the OpenAI-compatible driver and an endpoint.
- The driver and the model are named by configuration; nothing is inferred from a model's name or a URL.
- A credential is read from the environment variable the configuration names, never stored or logged.
- Every test of `nav` uses a fake of the port; a real model runs only in a measurement someone starts.

## Rejected

- A vendor SDK used directly in `nav`: the scorer would then compile against one vendor.
- A multi-vendor client library as the port: its types would become the model of `core`.

## Reopen when

- Two drivers need a capability the port cannot express without a vendor's word.
