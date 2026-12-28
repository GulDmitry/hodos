# hodos-48: hodos check navigability reports depth, fan-out and ambiguous link text without gating

## Why

Three shapes are believed to mislead a model reading a spec tree: a requirement deep below the index, an index page
linking too many pages, and one link text leading to two files. Nothing has measured them on specifications
([retrieval](../../../../docs/research/retrieval.md#navigability-lints-hypotheses-until-the-ablation-runs)), so the lint
reports them and leaves the exit code alone until its ablation settles each.

## What Changes

- `hodos check navigability` reports a requirement more than one link from the index, an index page past its fan-out
  budget, and a link text two links of one page share with different target files.
- Links are followed as `reachable` follows them, from the configured index page or else the roots.
- Keys `navigability.gating`, false by default, and `navigability.fan-out`, 50 by default, unmeasured.
- A finding of a gate not set gating is advisory: marked in the report and in JSON; the exit code and `--freeze` ignore it.

## Impact

`check` spec: two requirements modified.
