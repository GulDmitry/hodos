# 0017 — Advise is a ring that sees core alone

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-rings) · on [0001](0001-the-rings-are-modules.md), [0010](0010-a-model-check-advises-until-its-precision-is-measured.md)

## Status

Accepted 2026-12-24.

## Context

- A recommendation reads the findings of the gates and counts over the graph ([`advise`](../../openspec/specs/advise/spec.md)).
- The gates live in `check`; a recommender that called them would tie advice to gating, which 0010 keeps apart.
- Advice must stay deterministic and write nothing, as a gate does.

## Decision

- The kind is `core/advise/Recommender`: a tree and its findings in, recommendations out; its value
  `Recommendation` names kind, targets, change, clears and `Evidence`.
- Its implementations live in the module `advise`, which sees `core` alone (`RingsTest`); `cli` runs the gates and hands
  their findings, after the exemptions of `hodos.yml`, to `Advice`.
- The baseline is not applied: a frozen finding is debt, and advice on clearing it is what it lacks.
- What a kind and a gate both need from text, such as `Sentences`, lives in `core/tree`.

## Rejected

- Recommenders in `check`: a recommender is no gate, and `check`'s gates would see advice they must not depend on.
- Recommenders calling the gates themselves: each would rerun them, and `advise` would see `check`.

## Reopen when

- A recommender needs a fact only a gate computes and no finding carries.
