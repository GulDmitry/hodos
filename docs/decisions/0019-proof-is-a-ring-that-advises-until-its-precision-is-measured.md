# 0019 — Proof is a ring that advises until its precision is measured

[← decisions](README.md) · rule: [`proof`](../../openspec/specs/proof/spec.md) · on [0004](0004-model-calls-go-through-a-port.md), [0010](0010-a-model-check-advises-until-its-precision-is-measured.md)

## Status

Accepted 2026-12-24.

## Context

- Hand-kept requirement-to-test links are absent in practice (arXiv 2206.04462); a tag on a test says nothing about
  whether the test would notice the scenario breaking.
- Model-written mutants found more real faults than rule-based ones but compiled less often and held more equivalent
  and duplicate mutants (arXiv 2406.09843 v5, abstract, checked 2026-12-24).
- At industrial scale, a model wrote few mutants per class, and a model agent judged equivalent mutants with precision
  0.79 and recall 0.47, 0.95 and 0.96 after pre-processing (arXiv 2501.12862 v1, abstract, checked 2026-12-24).
- An equivalent mutant gives a false `unpinned`; how often on a scenario-scoped mutant is unmeasured.

## Decision

- `proof` is a module that sees `core` alone (`RingsTest`), as `nav` does. The model is called through the port of 0004.
- The tests run through a port `core/port/TestRun`: a copy of the tree in, each test's identity and outcome or a compile
  failure out. Its driver `adapter/process/CommandTestRun` runs `proof.command` and reads the JUnit XML reports it
  writes, the report shape StrictDoc reads ([peer features](../research/peer-features.md)); the format has no normative
  schema (unverified).
- A test belongs to a scenario by a `tests` edge, in the tag syntax the profile declares (0005); hodos invents none.
- A mutant is a unified diff over the anchored source files only, so a verdict judges the scenario's own code.
- `hodos proof` exits 0 whatever the verdicts and runs outside `hodos check` and `gate`, as 0010 rules for a model
  check.
- An accepted mutant is stored under `hodos-proof/`: replayed, it gives the same verdict without a model, and a human's
  acceptance is the label a precision measurement needs.

## Rejected

- Rule-based mutation (PIT): its operators know no scenario; a survivor names a line, not a promise.
- Running the tests in the working tree: a crash would leave the mutant in the user's code.
- Proof as a gate: an equivalent mutant would fail a build for a promise that is kept.

## Reopen when

- A labelled sample of accepted mutants measures the verdicts' precision: at or above 0010's floor, `unpinned` may gate.
- OpenSpec settles a test-tag syntax (issue 2446): the profile reads it and `tests` edges follow it.
