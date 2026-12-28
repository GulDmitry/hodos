# hodos-83-phase4-s11-5: the change and consistency gates keep their word

## Why

A `specifies` link from a requirement to an operation was stamped on the operation, so a reworded requirement never
turned it suspect; archived changes made 354 stamps that only gave noise; two cycles sharing a node gave one finding
whatever the text said; a submodule link broke `--since`; `.hodos/revisions` counted as touched; `SHALL` against
`SHALL NOT` was a contradiction whatever the words and gated; a dated mention was exempt without the spec saying so.

## What Changes

- A `specifies` link is stamped on its requirement, whichever end it is.
- A link whose source file `exempt` holds out of `stamps` gets no stamp, a new requirement; the archived changes are exempt.
- `cycles` reports each strongly connected component.
- A revision skips a submodule link and leaves no temporary folder on a failed write; `touched` names no path under `.hodos/`.
- The `SHALL` rule needs the same words after both verbs, else the model decides; its finding is always advisory.
- The SARIF refusal names `check`, a gate and `check meaning` as the commands that report.
- The supersession requirement says a dated mention is exempt whatever its date.

## Impact

`consistency` spec: three requirements changed. `check` spec: one. `change` spec: two requirements changed, one added.
