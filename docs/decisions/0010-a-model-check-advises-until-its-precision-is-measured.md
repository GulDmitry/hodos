# 0010 — A model check advises until its precision is measured

[← decisions](README.md) · rule: [`check`](../../openspec/specs/check/spec.md) · evidence: [`consistency`](../research/consistency.md)

## Status

Accepted 2026-12-23.

## Context

- The one measured LLM contradiction check on an open natural-language spec reached 38.5% precision (VeriSpec, arXiv 2610.01847).
- A gate run and judged by the agent it gates is the weak point of gated workflows (arXiv 2611.05094).

## Decision

- Every gating check is deterministic.
- A model check (semantic contradiction, semantic duplicate) runs only on pairs the deterministic checks cannot decide, reports with
  exit 0, and may be set gating only once a labelled corpus shows its precision at or above the configured floor.
- Recall comes from seeded mutants; precision from a human-labelled sample; both are stored per model and prompt version, and a change
  to either reruns them.

## Rejected

- A model as a gate from day one: two in three findings would be wrong.

## Reopen when

- A model check holds its floor on two corpora over three prompt or model versions.
