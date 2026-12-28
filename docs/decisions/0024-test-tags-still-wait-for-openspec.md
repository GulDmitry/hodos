# 0024 — Test tags still wait for OpenSpec

[← decisions](README.md) · rule: [`check`](../../openspec/specs/check/spec.md#requirement-static-identifiers-use-the-formats-own-syntax) · evidence: [`sources`](../sources.md#peers-and-upstream) · reopens [0005](0005-static-id-checks-go-upstream-first.md), which holds

## Status

Accepted 2026-12-25, by the refresh's gate 2.

## Context

- OpenSpec issue 2446, the test-tag request 0005 and 0019 watch, closed on 2026-12-23 as completed, folded into
  issue 900; no syntax was accepted (its thread, read 2026-12-25).
- A maintainer set the direction there: the link lives in the test, specs carry no link metadata, the first version only
  reports. The comment form `@openspec <capability>#<scenario>` came from pull request 2029, closed unmerged.
- Another maintainer would let each workflow define what can be referenced, through CLI extensions (issue 900, 2026-12-23),
  part of decoupling OpenSpec from its default workflow (issue 2458, open).
- Stable requirement identifiers stay open in pull request 1979 and issue 2167.

## Decision

- 0005 holds: hodos defines no identifier or tag syntax; `proof`'s `tests` edges follow the syntax OpenSpec releases.
- The watch moves from issue 2446 to issue 900 and issue 2458 in [`sources`](../sources.md#peers-and-upstream).

## Rejected

- Reading `@openspec <capability>#<scenario>` now: a closed proposal, and the maintainers may make it per workflow.
- A hodos syntax: the reason of 0005 stands, and upstream is moving, not stalled.

## Reopen when

- Issue 900 or 2458 closes, or an OpenSpec release carries a scenario reference syntax.
- 2027-06-23 passes, six months after 0005, with neither.
